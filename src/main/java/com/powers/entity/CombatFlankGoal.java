package com.powers.entity;

import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Walk around cover to regain sight. Six probes and at most one path request per search. */
final class CombatFlankGoal extends Goal {
	private final PathfinderMob mob;
	private int nextTry;
	private int until;
	private Vec3 flank;

	CombatFlankGoal(PathfinderMob mob) {
		this.mob = mob;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override public boolean canUse() {
		if (mob.tickCount < nextTry || !(mob.level() instanceof ServerLevel level)) return false;
		nextTry = mob.tickCount + 20;
		var target = mob.getTarget();
		if (target == null || !target.isAlive() || !mob.canAttack(target) || !mob.onGround()
				|| mob.distanceToSqr(target) > 24 * 24 || mob.distanceToSqr(target) < 5 * 5
				|| mob.getSensing().hasLineOfSight(target) || PowerProtection.isSafeZone(level, target.position())
				|| (!(mob instanceof AbstractPlayerLikeMob caster) || caster.usesSharedRangedCombat())
						&& mob.getHealth() < mob.getMaxHealth() * .5f) return false;
		flank = find(level, mob, target);
		return flank != null;
	}

	@Override public void start() {
		until = mob.tickCount + 32;
		mob.getNavigation().moveTo(flank.x, flank.y, flank.z, 1.2);
	}

	@Override public boolean canContinueToUse() {
		var target = mob.getTarget();
		return target != null && target.isAlive() && mob.canAttack(target) && mob.tickCount < until
				&& !mob.getNavigation().isDone() && !mob.getSensing().hasLineOfSight(target);
	}

	@Override public void tick() {
		var target = mob.getTarget();
		if (target != null) mob.getLookControl().setLookAt(target, 30, 30);
	}

	@Override public void stop() {
		mob.getNavigation().stop();
	}

	static Vec3 find(ServerLevel level, PathfinderMob mob, LivingEntity target) {
		Vec3 delta = target.position().subtract(mob.position());
		if (delta.horizontalDistanceSqr() < 1 || delta.lengthSqr() > 24 * 24) return null;
		Vec3 side = new Vec3(-delta.z, 0, delta.x).normalize();
		int preference = (mob.getId() & 1) == 0 ? 1 : -1;
		for (int i = 0; i < 6; i++) {
			double offset = preference * (i % 2 == 0 ? 1 : -1) * (3 + 2 * (i / 2));
			BlockPos cell = BlockPos.containing(mob.position().add(side.scale(offset)));
			Vec3 center = Vec3.atBottomCenterOf(cell);
			if (!loaded(level, center, target.position()) || !loaded(level, center, mob.position())
					|| !level.getWorldBorder().isWithinBounds(cell)
					|| !level.getBlockState(cell.below()).isSolidRender()
					|| PowerProtection.isSafeZone(level, center)
					|| !level.noBlockCollision(mob, mob.getBoundingBox().move(center.subtract(mob.position())))) continue;
			Vec3 eye = center.add(0, mob.getEyeHeight(), 0);
			if (clear(level, mob, mob.getEyePosition(), eye) && clear(level, mob, eye, target.getEyePosition()))
				return center;
		}
		return null;
	}

	static boolean loaded(ServerLevel level, Vec3 a, Vec3 b) {
		int x0 = (int) Math.floor(Math.min(a.x, b.x) - 1) >> 4;
		int x1 = (int) Math.floor(Math.max(a.x, b.x) + 1) >> 4;
		int z0 = (int) Math.floor(Math.min(a.z, b.z) - 1) >> 4;
		int z1 = (int) Math.floor(Math.max(a.z, b.z) + 1) >> 4;
		if (x1 - x0 > 4 || z1 - z0 > 4) return false;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
			if (level.getChunkSource().getChunkNow(x, z) == null) return false;
		return true;
	}

	private static boolean clear(ServerLevel level, PathfinderMob mob, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
	}
}
