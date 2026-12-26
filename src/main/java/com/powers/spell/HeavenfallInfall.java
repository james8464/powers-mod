package com.powers.spell;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.power.rites.OrbitCue;
import com.powers.power.rites.SingularityTerrain;
import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** The final, irreversible charge lifts real surface blocks into the storm. */
final class HeavenfallInfall {
	private HeavenfallInfall() {}

	static boolean active(int remaining) {
		return remaining > 24 && !CelestialRuinStagingRules.mayCancel(remaining, false);
	}

	static void pull(ServerPlayer owner, BlockPos center, int remaining, int rank, boolean dark) {
		if (!active(remaining)) return;
		var level = owner.level();
		var policy = ResolvedPowerPolicy.resolve(level);
		if (!policy.allowTerrainDamage() || !policy.celestialRuinTerrainDamage()
				|| PowerProtection.isSafeZone(level, Vec3.atCenterOf(center))
				|| !PowerProtection.mayRitual(owner, level, center)) return;
		// Aim at the funnel height on the arrival tick, matching HeavenfallMesh.
		double progress = Math.clamp(1.0 - (remaining - 24) / 170.0, 0, 1);
		double pressure = progress * progress * (3 - 2 * progress);
		var destination = Vec3.atCenterOf(center).add(0, 87 + 32 * pressure, 0);
		int amount = 1 + rank / 4 + (100 - remaining) / 30;
		for (int i = 0; i < 12 && amount > 0; i++) {
			var column = sample(center, remaining, rank, i);
			int x = column.getX(), z = column.getZ();
			var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
			if (chunk == null) continue;
			int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
			if (y < level.getMinY() || y >= level.getMaxY() || Math.abs(y - center.getY()) > 64) continue;
			var pos = new BlockPos(x, y, z);
			var state = SingularityTerrain.extract(owner, destination, pos);
			if (state == null) continue;
			OrbitCue.debrisTo(owner, destination, dark, pos, state);
			amount--;
		}
	}

	static BlockPos sample(BlockPos center, int remaining, int rank, int index) {
		int step = remaining * 12 + index;
		double angle = step * 2.399963229728653;
		double radius = 6 + (14 + 2 * rank + (100 - remaining) * .3) * ((step * 37 % 101) / 100.0);
		return center.offset((int) Math.round(Math.cos(angle) * radius), 0, (int) Math.round(Math.sin(angle) * radius));
	}
}
