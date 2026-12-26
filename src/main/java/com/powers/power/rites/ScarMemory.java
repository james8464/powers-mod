package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.config.PowersConfigLoader;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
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

	static int restore(ServerPlayer player) {
		ServerLevel level = player.level();
		var book = BOOKS.get(level);
		if (book == null || !ResolvedPowerPolicy.resolve(level).allowTerrainDamage()) return 0;
		long now = level.getGameTime();
		while (!book.isEmpty() && book.firstEntry().getValue().expires <= now) book.pollFirstEntry();
		int rank = SkillSystem.effectiveLevel(player);
		int limit = budget(32 + rank * 12);
		double radius = 8 + rank * 2;
		var center = player.position();
		// Build from the floor up. Snapshot before writes because neighbouring blocks can react.
		var cells = book.keySet().stream().filter(p -> p.distToCenterSqr(center) <= radius * radius)
				.sorted(Comparator.comparingInt((BlockPos p) -> p.getY()).thenComparingDouble(p -> p.distToCenterSqr(center)))
				.limit(limit * 3L).toList();
		int count = 0;
		for (var pos : cells) {
			var scar = book.get(pos);
			if (scar == null || !LoadedChunks.contains(level, pos)) continue;
			if (!level.getBlockState(pos).isAir() || !natural(scar.state)) {
				book.remove(pos);
				continue;
			}
			if (!permitted(player, pos) || !level.noCollision(new AABB(pos)) || !scar.state.canSurvive(level, pos)
					|| !BoundedEntityCandidates.living(level, new AABB(pos), 1, entity -> true).isEmpty()) continue;
			if (!level.setBlockAndUpdate(pos, scar.state)) continue;
			book.remove(pos);
			if (count % 6 == 0) PowerFx.burst(level, Vec3.atCenterOf(pos).add(0, .55, 0),
					ParticleTypes.HAPPY_VILLAGER, 3, .24, .03);
			if (++count == limit) break;
		}
		if (count > 0) PowerFx.sound(level, center, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4f, .64f);
		return count;
	}

	static void reset() { BOOKS.clear(); }
}
