package com.powers.power.rites;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.PowerFx;
import com.powers.protection.PowerProtection;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** A travelling fracture follows exposed soil up and down steps, stopping at masonry. */
final class Fault extends EarthRites.Working {
	private final Vec3 from, forward, side;
	private int distance, remaining, y;
	private final Random grain;
	private double drift;
	private BlockPos last, pending;

	Fault(ServerPlayer p) {
		super(p, Rite.SUNDERING, p.blockPosition().below(), 80);
		from = p.position();
		grain = new Random(origin.asLong() ^ Long.rotateLeft(level.getGameTime(), 13));
		forward = Vec3.directionFromRotation(0, p.getYRot());
		side = new Vec3(-forward.z, 0, forward.x);
		y = origin.getY();
		remaining = ScarMemory.budget(24 + 12 * rank);
	}

	@Override boolean step(ServerPlayer p) {
		if (remaining <= 0 || (pending == null && distance >= 10 + rank * 3) || !ResolvedPowerPolicy.resolve(level).allowTerrainDamage()
				|| !PowerProtection.mayRitual(p, level, origin)) return false;
		if (distance == 0 && !ScarMemory.natural(level.getBlockState(origin))) return false;
		// A bounded walk follows the cast bearing. Fill the elbow of each diagonal
		// step first, so a fracture cannot skip over the corner of a wall.
		BlockPos pos = pending;
		if (pos == null) do {
			distance++;
			drift = distance == 1 ? 0 : distance == 2 ? .75
					: Math.clamp(drift * .83 + (grain.nextDouble() - .5) * 1.35, -1.65, 1.65);
			var head = from.add(forward.scale(distance)).add(side.scale(drift));
			pos = BlockPos.containing(head.x, y, head.z);
		} while (distance == 1 && pos.equals(origin));
		var prev = last == null ? origin : last;
		int dx = pos.getX() - prev.getX(), dz = pos.getZ() - prev.getZ();
		if (dx == 0 && dz == 0) return true;
		if (Math.abs(dx) + Math.abs(dz) > 1) {
			boolean xFirst = Math.abs(dx) > Math.abs(dz)
					|| Math.abs(dx) == Math.abs(dz) && Math.abs(forward.x) > Math.abs(forward.z);
			var elbow = prev.offset(xFirst ? Integer.signum(dx) : 0, 0, xFirst ? 0 : Integer.signum(dz));
			// A paid first step must never be reported as failed if the next cell is blocked.
			pending = pos;
			return advance(p, elbow, 1 + rank / 6);
		}
		pending = null;
		if (!advance(p, pos.atY(y), 2 + rank / 4)) return false;
		if (rank >= 6 && distance > 2 && grain.nextInt(4) == 0) {
			int n = grain.nextBoolean() ? 1 : -1;
			var top = Math.abs(side.x) >= Math.abs(side.z) ? last.offset(n, 0, 0) : last.offset(0, 0, n);
			if (LoadedChunks.contains(level, top) && level.getBlockState(top.above()).isAir()) cut(p, top, 1);
		}
		return true;
	}

	private boolean advance(ServerPlayer caster, BlockPos pos, int depth) {
		if (pos.getX() == origin.getX() && pos.getZ() == origin.getZ()
				|| !LoadedChunks.contains(level, pos)) return false;
		if (!level.getBlockState(pos.above()).isAir()) pos = pos.above();
		else if (level.getBlockState(pos).isAir()) pos = pos.below();
		if (!level.getBlockState(pos.above()).isAir() || !cut(caster, pos, depth)) return false;
		last = pos;
		y = pos.getY();
		return true;
	}

	private boolean cut(ServerPlayer caster, BlockPos top, int depth) {
		int removed = 0;
		for (int i = 0; i < depth && remaining > 0; i++) {
			var pos = top.below(i);
			if (!ScarMemory.permitted(caster, pos)) break;
			var state = level.getBlockState(pos);
			if (!ScarMemory.natural(state) || state.getDestroySpeed(level, pos) < 0) break;
			// One surface crumble per step. Buried layers still notify neighbours and
			// sculk, without broadcasting a full break sound and 64 fragments per cell.
			if (!level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())) break;
			level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(caster, state));
			ScarMemory.record(level, pos, state);
			remaining--;
			if (removed++ == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
						pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, 13, .36, .15, .36, .22);
				if (distance % 3 == 1 && depth > 2) PowerFx.sound(level, Vec3.atCenterOf(top),
						state.getSounds(level).breakSound().map(net.minecraft.core.Holder::value).orElse(SoundEvents.SCULK_CLICKING), 1.35f, .56f + grain.nextFloat() * .22f);
			}
		}
		return removed > 0;
	}
}
