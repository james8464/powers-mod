package com.powers.power.rites;

import com.powers.fx.PowerFx;
import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Paints actual 26.4 block-resolution biome palettes. No block or inventory is rewritten. */
final class RealityBloom {
	private static final int RADIUS = 14;
	private static final int HEIGHT = 4;
	private static int budget;
	private final ArrayDeque<Section> queue = new ArrayDeque<>();
	private final ArrayDeque<Patch> history = new ArrayDeque<>();
	private final Holder<Biome> replacement;
	private final BlockPos center;
	private final boolean dark;
	private final boolean seasonal;
	private int undoTicks;
	private int age;
	private boolean reverting;

	private record Section(int x, int y, int z) {
		double distance(BlockPos center) {
			return center.distSqr(new BlockPos(x * 16 + 8, y * 16 + 8, z * 16 + 8));
		}
	}

	private record Patch(Section section, List<Holder<Biome>> old) {}

	static void beginTick() {
		budget = 2;
	}

	static RealityBloom start(ServerPlayer player, boolean dark) {
		var level = player.level();
		BlockPos center = player.blockPosition();
		if (!PowerProtection.mayAffectBlock(player, level, center)
				|| !PowerProtection.mayRitual(player, level, center)) return null;
		var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
		boolean seasonal = player.isShiftKeyDown();
		var key = seasonal ? (dark ? Biomes.DESERT : Biomes.SNOWY_PLAINS)
				: (dark ? Biomes.PALE_GARDEN : Biomes.CHERRY_GROVE);
		if (!registry.containsKey(key)) return null;
		String biome = seasonal ? (dark ? "Desert" : "Snowy Plains") : (dark ? "Pale Garden" : "Cherry Grove");
		TemporalRites.note(player, biome + " · Cast again within 60s to mend.");
		PowerFx.sound(level, player.position(), SoundEvents.BEACON_ACTIVATE, 0.68f, dark ? 0.55f : 1.6f);
		return new RealityBloom(player, center, dark, registry.getOrThrow(key));
	}

	private RealityBloom(ServerPlayer player, BlockPos center, boolean dark, Holder<Biome> replacement) {
		this.center = center;
		this.dark = dark;
		this.seasonal = player.isShiftKeyDown();
		this.replacement = replacement;
		var level = player.level();
		List<Section> parts = new ArrayList<>();
		for (int x = (center.getX() - RADIUS) >> 4; x <= (center.getX() + RADIUS) >> 4; x++) {
			for (int z = (center.getZ() - RADIUS) >> 4; z <= (center.getZ() + RADIUS) >> 4; z++) {
				if (level.getChunkSource().getChunkNow(x, z) == null) continue;
				for (int y = (center.getY() - HEIGHT) >> 4; y <= (center.getY() + HEIGHT) >> 4; y++) {
					if (y >= level.getMinSectionY() && y <= level.getMaxSectionY()) parts.add(new Section(x, y, z));
				}
			}
		}
		parts.sort(Comparator.comparingDouble(part -> part.distance(center)));
		queue.addAll(parts);
	}

	boolean undo(ServerPlayer player) {
		if (reverting) return false;
		queue.clear();
		reverting = true;
		age = 0;
		PowerFx.sound(player.level(), Vec3.atCenterOf(center), SoundEvents.BEACON_DEACTIVATE, 0.66f, 0.75f);
		TemporalRites.note(player, "Mending the land.");
		return true;
	}

	boolean tick(ServerPlayer player) {
		if (age < 32) petals(player, ++age);
		if (reverting) {
			if (!history.isEmpty() && budget > 0) {
				budget--;
				Patch patch = history.removeLast();
				paint(player, patch.section(), patch.old());
			}
			return !history.isEmpty() || age < 32;
		}
		if (!queue.isEmpty()) {
			if (budget > 0) {
				budget--;
				paint(player, queue.removeFirst(), null);
			}
			return true;
		}
		return age < 32 || (!history.isEmpty() && ++undoTicks < 1200);
	}

	private void paint(ServerPlayer player, Section part, List<Holder<Biome>> undo) {
		var level = player.level();
		var chunk = level.getChunkSource().getChunkNow(part.x(), part.z());
		if (chunk == null) return;
		var section = chunk.getSection(level.getSectionIndexFromSectionY(part.y()));
		List<Holder<Biome>> before = undo == null ? new ArrayList<>(Collections.nCopies(4096, null)) : null;
		boolean[] changed = {false};
		section.fillBiome((x, y, z) -> {
			var current = section.getBiome(x & 15, y & 15, z & 15);
			int dx = x - center.getX(), dz = z - center.getZ();
			if (dx * dx + dz * dz > RADIUS * RADIUS || Math.abs(y - center.getY()) > HEIGHT) return current;
			int index = ((x & 15) << 8) | ((y & 15) << 4) | (z & 15);
			if (undo == null ? current.equals(replacement) : undo.get(index) == null || !current.equals(replacement))
				return current;
			BlockPos pos = new BlockPos(x, y, z);
			if (!level.getWorldBorder().isWithinBounds(pos) || !PowerProtection.mayAffectBlock(player, level, pos))
				return current;
			changed[0] = true;
			if (before != null) before.set(index, current);
			return undo == null ? replacement : undo.get(index);
		}, part.x() * 16, part.y() * 16, part.z() * 16);
		if (!changed[0]) return;
		if (before != null) history.addLast(new Patch(part, before));
		chunk.markUnsaved();
		level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
	}

	private void petals(ServerPlayer player, int tick) {
		if (tick % 2 != 0) return;
		double t = reverting ? 1 - tick / 32.0 : tick / 32.0;
		double radius = 0.7 + (RADIUS - 0.7) * Math.sin(t * Math.PI / 2);
		Vec3 origin = Vec3.atBottomCenterOf(center);
		var level = player.level();
		int ink = seasonal ? (dark ? 0x2C241C : 0x95EBFF) : (dark ? 0x141414 : 0xFFA6C7);
		var flakes = seasonal ? (dark ? ParticleTypes.ASH : ParticleTypes.SNOWFLAKE)
				: (dark ? ParticleTypes.PALE_OAK_LEAVES : ParticleTypes.CHERRY_LEAVES);
		PowerFx.ring(level, origin.add(0, 0.15, 0), radius, ink, 42, t * Math.PI);
		for (int n = 0; n < 4; n++) {
			double a = t * Math.PI + n * Math.PI * 0.5;
			double lift = Math.sin(t * Math.PI) * 2.8;
			Vec3 point = origin.add(radius * Math.sin(a), 0.5 + lift, radius * Math.cos(a));
			PowerFx.burst(level, point, flakes, 7, 1.15, 0.05);
			if (tick % 6 == 0) PowerFx.spiral(level, point.add(0, -lift, 0), 0.8, lift + 2, ink, 18, a);
		}
		if (tick % 8 == 0) PowerFx.sound(level, origin, dark ? SoundEvents.PALE_HANGING_MOSS_IDLE :
				SoundEvents.AMETHYST_BLOCK_CHIME, 0.8f, (float) (0.7 + t));
	}
}
