package com.powers.power.abilities;

import com.powers.fx.SuperSpeedFx;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Projectile wake of a mastered Overdrive. The cast owns the set of shots already deflected. */
final class OverdriveDeflection {
	private static final double PROJECTILE_RADIUS = 5.0;
	private static final double PROJECTILE_CURVE = 0.35;
	private static final double MAX_PROJECTILE_SPEED = 2.2;

	private OverdriveDeflection() {}

	/** Curves at most sixteen approaching non-owner projectiles once per cast. */
	static void apply(ServerLevel level, ServerPlayer owner, Set<UUID> touched) {
		int limit = SuperSpeedRules.projectileLimit(true);
		if (limit <= 0 || touched.size() >= limit
				|| GlobalTimeStopManager.isStopped(level.getServer())) return;
		Vec3 center = owner.position().add(0.0, 0.8, 0.0);
		AABB area = AABB.ofSize(center, PROJECTILE_RADIUS * 2.0,
				PROJECTILE_RADIUS * 2.0, PROJECTILE_RADIUS * 2.0);
		List<Projectile> projectiles = BoundedEntityCandidates.ofClass(level, Projectile.class,
				area, 128,
				projectile -> projectile.isAlive()
						&& !touched.contains(projectile.getUUID())
						&& (projectile.getOwner() == null
								|| (!projectile.getOwner().getUUID().equals(owner.getUUID())
										&& !owner.isAlliedTo(projectile.getOwner())))
						&& !TelekinesisAbility.suspended(projectile)
						&& projectile.position().distanceToSqr(center)
								<= PROJECTILE_RADIUS * PROJECTILE_RADIUS
						&& projectile.getDeltaMovement().dot(
								center.subtract(projectile.position())) > 0.0);
		projectiles.sort(Comparator.comparingDouble(
				projectile -> projectile.position().distanceToSqr(center)));
		for (Projectile projectile : projectiles) {
			if (touched.size() >= limit) break;
			if (!TelekinesisAbility.canRedirect(owner, projectile) || !owner.hasLineOfSight(projectile)) continue;
			Vec3 curved = SuperSpeedRules.curveProjectile(projectile.position(),
					projectile.getDeltaMovement(), center,
					PROJECTILE_CURVE, MAX_PROJECTILE_SPEED);
			if (curved.equals(Vec3.ZERO)
					|| !LoadedChunks.insideWorld(level, projectile.getBoundingBox().expandTowards(curved))
					|| PowerProtection.isSafeZone(level, projectile.position().add(curved))
					|| !level.noBlockCollision(projectile, projectile.getBoundingBox().move(curved))) continue;
			projectile.setDeltaMovement(curved);
			projectile.syncVelocity = true;
			touched.add(projectile.getUUID());
			SuperSpeedFx.projectileCurve(level, projectile.position(), curved,
					touched.size() - 1);
		}
	}
}
