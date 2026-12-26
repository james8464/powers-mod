package com.powers.power.abilities;

import com.powers.power.AmethystDampening;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.protection.PowerProtection;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Only hostile ammunition. Never convert utility shots (pearls, tridents), transfer ownership
 * or launch a hovering Cinderheart. Use the ward interception path to release controlled shots. */
public final class HorizonProjectiles {
	private HorizonProjectiles() {}

	public static List<Projectile> nearby(ServerPlayer owner, AABB bounds) {
		if (GlobalTimeStopManager.isStopped(owner.level().getServer())) return List.of();
		return BoundedEntityCandidates.ofClass(owner.level(), Projectile.class, bounds, 16,
				shot -> eligible(owner, shot));
	}

	private static boolean eligible(ServerPlayer owner, Projectile shot) {
		if (shot.isRemoved() || shot.isPassenger() || shot.isVehicle() || EntityFreezeController.isFrozen(shot)
				|| !(shot instanceof Arrow || shot instanceof SpectralArrow
				|| shot instanceof LargeFireball || shot instanceof SmallFireball)) return false;
		double speed = shot.getDeltaMovement().lengthSqr();
		if (!(speed >= .0025 && speed <= 32 * 32)) return false;
		if (shot instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow && arrow.isNoPhysics())
			return false;
		LivingEntity shooter = shot instanceof LargeFireball ball ? FireballAbility.wardController(ball) : null;
		if (shooter == null && shot.getOwner() instanceof LivingEntity actor) shooter = actor;
		if (shooter == null || shooter == owner || shooter.level() != owner.level()
				|| owner.isAlliedTo(shooter) || shooter.isAlliedTo(owner)) return false;
		if (shooter instanceof ServerPlayer player) {
			if (player.isSpectator() || !owner.canHarmPlayer(player) || !PowerProtection.mayHarm(owner, player))
				return false;
		} else if (shooter.getType().getCategory() != MobCategory.MONSTER) return false;
		return !PowerProtection.isSafeZone(owner.level(), shot.position())
				&& PowerProtection.mayRitual(owner, owner.level(), shot.blockPosition())
				&& !AmethystDampening.isDampenedAt(owner.level(), shot.blockPosition());
	}

	public static void swallow(Projectile shot) {
		if (shot instanceof LargeFireball ball) FireballAbility.intercepted(ball);
		else shot.discard();
	}
}
