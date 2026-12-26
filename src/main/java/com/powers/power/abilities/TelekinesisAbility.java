package com.powers.power.abilities;

import com.powers.companion.ShadowGuard;
import com.powers.PowersParticles;
import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.state.PowerEntityState;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.mind.BodyProxyManager;
import com.powers.util.PowerMessages;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * telekinesis - psychically seize every living thing around you, yank it
 * into the air and fling it away, the way scarlet witch throws enemies
 * around
 */
public class TelekinesisAbility extends Ability {
	public TelekinesisAbility() {
		super(PowersMod.id("telekinesis"),
				Component.translatable("ability.powers.telekinesis"),
				240, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = (ServerLevel) player.level();
		double range = scaledRange(player, 8.0);
		double force = Math.min(1.35, scaling(player).potencyMultiplier());
		AABB area = AABB.ofSize(player.position(), range * 2, range * 1.5, range * 2);
		// A centered finite volume bounds candidate inspection in every direction.
		Vec3 center = player.position();
		int moved = 0;
		for (LivingEntity target : BoundedEntityCandidates.living(level, area, 160,
				e -> mayMove(level, player, e))) {
			Vec3 fling = TelekinesisRules.outwardFling(
					center, target.position(), 2.2 * force, 0.7 * force);
			fling = ControlResistance.adjustImpulse(fling, ControlResistance.outcome(target));
			// Right on top of the player the radial direction is undefined, so the
			// target remains available for a later cast after either entity moves.
			if (fling.lengthSqr() == 0.0 || ShadowGuard.intercept(player, target, ShadowGuard.Threat.GRIP)) continue;
			target.setDeltaMovement(target.getDeltaMovement().add(fling));
			// flag the velocity change so the client replays it and the throw looks instant
			target.syncVelocity = true;
			moved++;
			if (moved <= 3) {
				PowerFx.burst(level, target.position(), PowersParticles.MOTE, 2, 0.16, 0.02);
			}
		}
		int intercepted = 0;
		for (Projectile projectile : BoundedEntityCandidates.collect(level,
				EntityTypeTest.forClass(Projectile.class), area, 64,
				x -> x.isAlive() && x.getOwner() != player)) {
			if (intercepted >= 16) break;
			if (!PowerEntityState.tryReflect(projectile, 1)) continue;
			intercepted++;
			projectile.setOwner(player);
			projectile.setDeltaMovement(player.getLookAngle().normalize().scale(1.8 * force));
			projectile.syncVelocity = true;
			if (intercepted <= 3) {
				PowerFx.beam(level, center.add(0, 1.2, 0), projectile.position(),
						ParticleTypes.ELECTRIC_SPARK, 6);
			}
		}
		if (!TelekinesisRules.resolved(moved, intercepted)) {
			PowerMessages.send(player, "ability.powers.telekinesis.empty", 3);
			return false;
		}
		float pitch = 0.84F + Math.min(0.22F, (moved + intercepted) * 0.015F);
		PowerFx.sound(level, center, net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL, 1.0F, pitch);
		return true;
	}

	private static boolean mayMove(ServerLevel level, ServerPlayer caster, LivingEntity target) {
		return target.isAlive() && target != caster && !AmethystDampening.isDampened(target)
				&& !BodyProxyManager.isProxy(target) && !EntityFreezeController.isFrozen(target)
				&& PowerProtection.mayForceMove(caster, target)
				&& !SpellFieldManager.blocksForcedMovement(level, target, caster.getUUID())
				&& !MagicShieldManager.global().active(
						target.getUUID(), level.getServer().getTickCount());
	}
}
