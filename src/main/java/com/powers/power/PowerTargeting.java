package com.powers.power;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import java.util.function.Predicate;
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
		return raycast(player, range, false);
	}

	private static HitResult raycast(ServerPlayer player, double range, boolean livingAim) {
		Vec3 start = player.getEyePosition();
		Vec3 ray = player.getLookAngle().scale(range);
		Vec3 end = start.add(ray);
		HitResult block = blockRay(player, start, end);
		Vec3 stop = block.getLocation();
		var candidates = new Candidates(player, start, stop, livingAim);
		EntityHitResult entity = ProjectileUtil.getEntityHitResult(
				player, start, stop, new AABB(start, stop).inflate(2.0),
				candidates, maxDistanceSquared(range));
		entity = candidates.nearest(entity);
		if (entity != null && entity.getEntity() instanceof EnderDragonPart part && part.parentMob.isAlive()) {
			entity = new EntityHitResult(part.parentMob, entity.getLocation());
		}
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

	/** Vanilla's narrow Wither collision box excludes both visible side heads.
	 * Test those volumes during the same entity query, keeping the nearest obstruction. */
	private static final class Candidates implements Predicate<Entity> {
		private final ServerPlayer caster;
		private final Vec3 from;
		private final Vec3 to;
		private final boolean livingAim;
		private EntityHitResult head;

		Candidates(ServerPlayer caster, Vec3 from, Vec3 to, boolean livingAim) {
			this.livingAim = livingAim;
			this.caster = caster;
			this.from = from;
			this.to = to;
		}

		@Override
		public boolean test(Entity entity) {
			if (entity == caster || !entity.isAlive() || !entity.isPickable() || entity.isSpectator()) return false;
			// A newly released fireball can still overlap the caster's eye on the next input.
			// Keep ordinary projectile picking available to spells that redirect or ground shots.
			if (livingAim && entity instanceof Projectile shot && shot.getOwner() == caster) return false;
			if (entity instanceof WitherBoss boss) {
				double scale = boss.getScale();
				double yaw = Math.toRadians(boss.yBodyRot);
				Vec3 span = new Vec3(Math.cos(yaw), 0, Math.sin(yaw)).scale(1.3 * scale);
				Vec3 centre = boss.position().add(0, 2.2 * scale, 0);
				check(boss, centre.add(span), .8 * scale);
				check(boss, centre.subtract(span), .8 * scale);
				check(boss, boss.position().add(0, 3 * scale, 0), scale);
			}
			return true;
		}

		private void check(WitherBoss boss, Vec3 centre, double size) {
			AABB bounds = AABB.ofSize(centre, size, size, size);
			Vec3 hit = bounds.contains(from) ? from : bounds.clip(from, to).orElse(null);
			if (hit != null && (head == null || from.distanceToSqr(hit) < from.distanceToSqr(head.getLocation()))) {
				head = new EntityHitResult(boss, hit);
			}
		}

		EntityHitResult nearest(EntityHitResult body) {
			if (head == null) return body;
			return body == null || from.distanceToSqr(head.getLocation()) < from.distanceToSqr(body.getLocation())
					? head : body;
		}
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
		HitResult hit = raycast(player, range, true);
		if (hit.getType() != HitResult.Type.ENTITY || !(hit instanceof EntityHitResult entityHit)) {
			return null;
		}
		return entityHit.getEntity() instanceof LivingEntity living ? living : null;
	}
}
