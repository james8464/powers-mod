package com.powers.fx;

import com.powers.PowersSounds;
import com.powers.power.abilities.ThunderclapRules;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** One close shock front, followed by displaced air and grit from the actual surface. */
public final class ThunderclapFx {
	private ThunderclapFx() { }

	public static void release(ServerLevel level, Vec3 origin, Vec3 direction, double range,
			ThunderclapRules.Echo echo, Vec3 echoPoint) {
		boolean cave = echo == ThunderclapRules.Echo.CAVE;
		PowerFx.sound(level, origin, PowersSounds.THUNDERCLAP, 2.2F, cave ? .87F : 1F);
		PowerFx.sound(level, origin, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, .78F);
		PowerFx.clarityBurst(level, origin, ParticleTypes.GUST, 2, .28, .035);
		Vec3 side = new Vec3(-direction.z, 0, direction.x).normalize();
		for (double d = 2; d < Math.min(range - 1.5, 18); d += 3) {
			Vec3 center = origin.add(direction.scale(d));
			PowerFx.clarityBurst(level, center, ParticleTypes.POOF, 5, .35 + d * .10, .09);
			for (int sign : new int[]{-1, 1}) {
				BlockPos start = BlockPos.containing(center.add(side.scale(sign * d * .32)));
				if (!LoadedChunks.contains(level, start)) continue;
				for (int depth = 0; depth <= 3; depth++) {
					BlockPos below = start.below(depth);
					var state = level.getBlockState(below);
					if (state.isAir()) continue;
					if (state.isSolidRender()) {
						PowerFx.burst(level, Vec3.atBottomCenterOf(below.above()),
								new BlockParticleOption(ParticleTypes.BLOCK, state), 6, .33, .10);
					}
					break;
				}
			}
		}
		if (cave) PowerFx.sound(level, echoPoint, SoundEvents.GENERIC_EXPLODE.value(), .5F, .52F);
	}
}
