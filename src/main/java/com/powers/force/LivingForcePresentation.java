package com.powers.force;

import com.powers.fx.CastPalette;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Bounded force-spread presentation, separate from frontier and collision ownership. */
final class LivingForcePresentation {
	private LivingForcePresentation() { }

	static void emitSpreadCue(ServerLevel level, BlockPos target, Direction face,
			LivingForceKind kind, BlockState original, RandomSource random) {
		// Emit the old material from an open face. Underground growth is silent.
		Vec3 center = Vec3.atCenterOf(target).add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(.56));
		int color = kind == LivingForceKind.DARKNESS ? CastPalette.INK : 0xFFF4C7;
		PowerFx.burst(level, center, new BlockParticleOption(ParticleTypes.BLOCK, original), 5, .18, .04);
		PowerFx.burst(level, center, PowerFx.dust(color, .7F), 4, .26, .01);
		if (random.nextInt(4) == 0) {
			PowerFx.sound(level, center, kind == LivingForceKind.DARKNESS
					? PowersSounds.DARK_WHISPER : PowersSounds.LIGHT_CHORUS, 0.35F, 0.72F);
		}
	}
}
