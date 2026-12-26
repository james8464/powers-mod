package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.config.PowersConfigLoader;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Short-lived record of successful drop-free excavation, partitioned by level.
 * Never retain inventories, ores, magic sources, fluids or arbitrary mod states. */
public final class ScarMemory {
	private static final TagKey<Block> EARTH = TagKey.create(Registries.BLOCK, PowersMod.id("restorable_earth"));
	private static final int LIMIT = 8192;
	private static final Map<ServerLevel, LinkedHashMap<BlockPos, Scar>> BOOKS = new WeakHashMap<>();
	private record Scar(BlockState state, long expires) {}

	private ScarMemory() {}

	public static boolean natural(BlockState state) {
		return state.is(EARTH) && state.getFluidState().isEmpty() && !state.hasBlockEntity();
	}

	public static void record(ServerLevel level, BlockPos pos, BlockState state) {
		if (!natural(state) || !level.getBlockState(pos).isAir()) return;
		var book = BOOKS.computeIfAbsent(level, key -> new LinkedHashMap<>());
		book.putLast(pos.immutable(), new Scar(state, level.getGameTime() + 2400));
		if (book.size() > LIMIT) book.pollFirstEntry();
	}

	static int budget(int desired) {
		return Math.min(desired, PowersConfigLoader.get().terrainScars().maxBlocksPerCast());
	}

	static boolean permitted(ServerPlayer caster, BlockPos pos) {
		var level = caster.level();
		return pos.getY() >= level.getMinY() && pos.getY() < level.getMaxY()
				&& LoadedChunks.contains(level, pos) && level.getWorldBorder().isWithinBounds(pos)
				&& PowerProtection.mayAffectBlock(caster, level, pos)
				&& !AmethystDampening.isDampenedAt(level, pos)
				&& SpellFieldManager.firstHarmfulRayIntercept(level, caster.getUUID(),
				caster.getEyePosition(), Vec3.atCenterOf(pos)).isEmpty();
	}

	private static final Map<UUID, Wave> WAVES = new HashMap<>();
	private record Cell(BlockPos pos, Scar scar, int band) {}

	static int restore(ServerPlayer player) {
		ServerLevel level = player.level();
		var book = BOOKS.get(level);
		if (book == null || WAVES.size() >= 32 || WAVES.containsKey(player.getUUID())
				|| !ResolvedPowerPolicy.resolve(level).allowTerrainDamage()) return 0;
		long now = level.getGameTime();
		while (!book.isEmpty() && book.firstEntry().getValue().expires <= now) book.pollFirstEntry();
		int rank = SkillSystem.effectiveLevel(player);
		int limit = budget(32 + rank * 12);
		if (limit <= 0 || book.isEmpty()) return 0;
		double radius = 8 + rank * 2;
		var center = player.position();
		// Keep only a short list, even after a large impact. Order by horizontal distance
		// so the bottom of a column always closes before its surface.
		Comparator<BlockPos> order = Comparator.comparingDouble((BlockPos pos) -> horizontal(pos, center))
				.thenComparingInt(BlockPos::getY).thenComparingLong(BlockPos::asLong);
		int capacity = limit * 3;
		var nearest = new PriorityQueue<BlockPos>(capacity, order.reversed());
		for (var pos : book.keySet()) {
			if (pos.distToCenterSqr(center) > radius * radius) continue;
			if (nearest.size() == capacity) {
				if (order.compare(pos, nearest.peek()) >= 0) continue;
				nearest.poll();
			}
			nearest.add(pos);
		}
		var wave = new Wave(level, limit);
		while (!nearest.isEmpty()) {
			var pos = nearest.poll();
			if (!LoadedChunks.contains(level, pos)) continue;
			if (!level.getBlockState(pos).isAir()) {
				book.remove(pos);
				continue;
			}
			wave.cells.addFirst(new Cell(pos, book.get(pos), (int) Math.sqrt(horizontal(pos, center))));
		}
		// A paid cast must actually change the world, even if the closest cell was blocked.
		wave.step(player, true);
		if (wave.remaining == limit) return 0;
		if (wave.pending()) WAVES.put(player.getUUID(), wave);
		return limit - wave.remaining;
	}

	private static double horizontal(BlockPos pos, Vec3 center) {
		double x = pos.getX() + .5 - center.x, z = pos.getZ() + .5 - center.z;
		return x * x + z * z;
	}

	private static final class Wave {
		final ServerLevel level;
		final ArrayDeque<Cell> cells = new ArrayDeque<>();
		int remaining, age;

		Wave(ServerLevel level, int limit) {
			this.level = level;
			remaining = limit;
		}

		boolean pending() { return remaining > 0 && !cells.isEmpty(); }

		void step(ServerPlayer player, boolean first) {
			var book = BOOKS.get(level);
			int placed = 0, inspected = 0, band = -1;
			while (pending() && placed < 8 && inspected++ < (first ? 48 : 16)) {
				if (band >= 0 && cells.peek().band != band) break;
				var cell = cells.remove();
				var pos = cell.pos;
				var scar = cell.scar;
				// A second caster can mend or re-excavate this location between ticks.
				if (book.get(pos) != scar || !LoadedChunks.contains(level, pos)) continue;
				if (scar.expires <= level.getGameTime() || !level.getBlockState(pos).isAir() || !natural(scar.state)) {
					book.remove(pos);
					continue;
				}
				var box = new AABB(pos);
				if (!permitted(player, pos) || !level.noCollision(box) || !scar.state.canSurvive(level, pos)
						|| !BoundedEntityCandidates.living(level, box, 1, entity -> true).isEmpty()
						|| !level.setBlockAndUpdate(pos, scar.state)) continue;
				if (book.get(pos) == scar) book.remove(pos);
				remaining--;
				band = cell.band;
				if (placed++ == 0 && age % 3 == 0) {
					PowerFx.sound(level, Vec3.atCenterOf(pos), scar.state.getSounds(level).placeSound()
							.map(net.minecraft.core.Holder::value).orElse(SoundEvents.SCULK_CLICKING), .82f, .76f + .018f * band);
				}
				if (level.getBlockState(pos.above()).isAir() && placed % 3 == 1) {
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, scar.state),
							pos.getX() + .5, pos.getY() + 1.06, pos.getZ() + .5, 5, .27, .05, .27, .08);
					if (age % 5 == 0) PowerFx.sound(level, Vec3.atCenterOf(pos),
							SoundEvents.AMETHYST_BLOCK_CHIME, .8f, .76f + .03f * band);
				}
			}
			age++;
		}
	}

	static void tick(MinecraftServer server) {
		if (WAVES.isEmpty()) return;
		for (var id : List.copyOf(WAVES.keySet())) {
			var wave = WAVES.get(id);
			if (wave == null) continue;
			var player = server.getPlayerList().getPlayer(id);
			if (player != null && player.level() == wave.level && player.isAlive() && !player.isSpectator()
					&& MagicUseGate.ongoingAllowed(player) && !PowerProtection.isSafeZone(wave.level, player.position())
					&& ResolvedPowerPolicy.resolve(wave.level).allowTerrainDamage()) {
				wave.step(player, false);
				if (wave.pending()) continue;
			}
			WAVES.remove(id, wave);
		}
	}

	static void clear(UUID id) { WAVES.remove(id); }
	static void reset() { BOOKS.clear(); WAVES.clear(); }
}
