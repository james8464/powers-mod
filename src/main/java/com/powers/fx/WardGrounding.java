package com.powers.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Drains intercepted lightning along the shell, without placing fire or activating blocks. */
public final class WardGrounding {
	private WardGrounding() {}

	/** Two surface paths end at the first loaded floor or dissipate in open air. */
	public static void discharge(ServerLevel level, Vec3 center) {
		double start = Math.floorMod(level.getGameTime(), 16) * Math.PI / 8;
		for (int side = 0; side < 2; side++) {
			Vec3 last = center.add(0, 1.32, 0);
			for (int step = 1; step <= 4; step++) {
				double arc = step * 0.54, azimuth = start + side * Math.PI + 0.28 * step;
				double radius = 1.34 * Math.sin(arc);
				Vec3 next = center.add(radius * Math.cos(azimuth), 1.34 * Math.cos(arc),
						radius * Math.sin(azimuth));
				PowerFx.beam(level, last, next, ParticleTypes.ELECTRIC_SPARK, 6);
				last = next;
			}
			BlockPos origin = BlockPos.containing(last);
			for (int depth = 0; depth <= 5; depth++) {
				BlockPos pos = origin.below(depth);
				if (!com.powers.util.LoadedChunks.contains(level, pos) || level.isOutsideBuildHeight(pos)) break;
				var shape = level.getBlockState(pos).getCollisionShape(level, pos);
				if (shape.isEmpty() && level.getFluidState(pos).isEmpty()) continue;
				double top = shape.isEmpty() ? 1 : shape.max(net.minecraft.core.Direction.Axis.Y);
				Vec3 end = new Vec3(last.x, Math.min(last.y, pos.getY() + top + 0.03), last.z);
				PowerFx.beam(level, last, end, ParticleTypes.ELECTRIC_SPARK, 9);
				PowerFx.rune(level, end, 0.52, 0x99EDFF, 8, start);
				PowerFx.burst(level, end, ParticleTypes.ELECTRIC_SPARK, 7, 0.15, 0.08);
				break;
			}
		}
	}
}
