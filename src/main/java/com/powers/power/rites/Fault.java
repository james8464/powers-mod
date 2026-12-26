package com.powers.power.rites;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** A travelling fracture follows exposed soil up and down steps, stopping at masonry. */
final class Fault extends EarthRites.Working {
	private final Vec3 from, forward, side;
	private int distance, remaining, y;
	private BlockPos last;

	Fault(ServerPlayer p) {
		super(p, Rite.SUNDERING, p.blockPosition().below(), 80);
		from = p.position();
		forward = Vec3.directionFromRotation(0, p.getYRot());
		side = new Vec3(-forward.z, 0, forward.x);
		y = origin.getY();
		remaining = ScarMemory.budget(24 + 12 * rank);
	}

	@Override boolean step(ServerPlayer p) {
		if (remaining <= 0 || distance >= 10 + rank * 3 || !ResolvedPowerPolicy.resolve(level).allowTerrainDamage()
				|| !PowerProtection.mayRitual(p, level, origin)) return false;
		if (distance == 0 && !ScarMemory.natural(level.getBlockState(origin))) return false;
		// Follow a slightly wandering seam. Keep the nose at most one step from the last surface.
		Vec3 head;
		BlockPos pos;
		// A diagonal first step near a corner can still land under the caster.
		do {
			++distance;
			head = from.add(forward.scale(distance)).add(side.scale(.86 * Math.sin(distance * .48)));
			pos = BlockPos.containing(head.x, y, head.z);
		} while (distance == 1 && pos.equals(origin));
		if (pos.equals(last)) return true;
		if (!ScarMemory.permitted(p, pos)) return false;
		if (!level.getBlockState(pos.above()).isAir()) pos = pos.above();
		else if (level.getBlockState(pos).isAir()) pos = pos.below();
		if (last != null && last.getX() == pos.getX() && last.getZ() == pos.getZ()) return true;
		if (!level.getBlockState(pos.above()).isAir()) return false;
		last = pos;
		y = pos.getY();
		if (!cut(p, pos, 2 + rank / 4)) return false;
		if (rank >= 6 && distance % 3 == 0) {
			BlockPos spur = BlockPos.containing(head.add(side.scale(distance % 2 == 0 ? 1.1 : -1.1)));
			var top = new BlockPos(spur.getX(), y, spur.getZ());
			if (ScarMemory.permitted(p, top) && level.getBlockState(top.above()).isAir()) cut(p, top, 1);
		}
		return true;
	}

	private boolean cut(ServerPlayer caster, BlockPos top, int depth) {
		int removed = 0;
		for (int i = 0; i < depth && remaining > 0; i++) {
			var pos = top.below(i);
			if (!ScarMemory.permitted(caster, pos)) break;
			var state = level.getBlockState(pos);
			if (!ScarMemory.natural(state) || state.getDestroySpeed(level, pos) < 0
					|| !level.destroyBlock(pos, false, caster)) break;
			ScarMemory.record(level, pos, state);
			remaining--;
			if (removed++ == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
						pos.getX() + .5, y + 1, pos.getZ() + .5, 7, .3, .15, .3, .22);
				if (distance % 6 == 1) PowerFx.sound(level, Vec3.atCenterOf(top),
						state.getSounds(level).breakSound().map(net.minecraft.core.Holder::value).orElse(SoundEvents.SCULK_CLICKING), 1.6f, .55f);
			}
		}
		return removed > 0;
	}
}
