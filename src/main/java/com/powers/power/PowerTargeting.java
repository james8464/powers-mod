package com.powers.power;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Line-of-sight aiming shared by powers that need a target. Plain block
 * picking misses creatures, so this casts a real ray as well and takes
 * whichever hit is closer, keeping walls able to block your aim
 */
public final class PowerTargeting {
	public enum TargetKind { BLOCK, ENTITY, MISS }

	private PowerTargeting() {
	}

	/**
	 * The nearest thing on the player's look line: a block, a creature,
	 * or a miss when nothing is in range
	 */
	public static HitResult raycast(ServerPlayer player, double range) {
		Vec3 start = player.getEyePosition();
		Vec3 ray = player.getLookAngle().scale(range);
		Vec3 end = start.add(ray);
		HitResult block = blockRay(player, start, end);
		EntityHitResult entity = ProjectileUtil.getEntityHitResult(
				player, start, end,
				player.getBoundingBox().expandTowards(ray).inflate(1.0),
				e -> e.isAlive() && e.isPickable() && !e.isSpectator() && e != player,
				maxDistanceSquared(range));
		double blockDistance = block.getType() == HitResult.Type.MISS
				? 0.0 : start.distanceToSqr(block.getLocation());
		double entityDistance = entity == null ? 0.0 : start.distanceToSqr(entity.getLocation());
		return switch (nearestKind(block.getType() != HitResult.Type.MISS, blockDistance,
				entity != null, entityDistance)) {
			case BLOCK -> block;
			case ENTITY -> entity;
			case MISS -> block;
		};
	}

	/** Entity.pick uses animated head yaw, which can trail the player's aim during a turn. */
	public static HitResult blockRay(ServerPlayer player, double range) {
		Vec3 start = player.getEyePosition();
		return blockRay(player, start, start.add(player.getLookAngle().scale(range)));
	}

	private static HitResult blockRay(ServerPlayer player, Vec3 start, Vec3 end) {
		return player.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
	}

	static double maxDistanceSquared(double range) {
		return range * range;
	}

	static TargetKind nearestKind(boolean hasBlock, double blockDistanceSquared,
			boolean hasEntity, double entityDistanceSquared) {
		if (!hasBlock) return hasEntity ? TargetKind.ENTITY : TargetKind.MISS;
		if (!hasEntity) return TargetKind.BLOCK;
		return entityDistanceSquared < blockDistanceSquared ? TargetKind.ENTITY : TargetKind.BLOCK;
	}

	/**
	 * The living creature the player is aiming at, or null when the line
	 * stops at a block or empty air. Never the caster themselves
	 */
	public static LivingEntity findLivingTarget(ServerPlayer player, double range) {
		HitResult hit = raycast(player, range);
		if (hit.getType() != HitResult.Type.ENTITY || !(hit instanceof EntityHitResult entityHit)) {
			return null;
		}
		return entityHit.getEntity() instanceof LivingEntity living ? living : null;
	}
}
