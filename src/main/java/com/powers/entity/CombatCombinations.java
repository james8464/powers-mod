package com.powers.entity;

import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Single-target follow-ups. Vanilla frozen ticks let a player's ice supply the setup too. */
public final class CombatCombinations {
	private CombatCombinations() {}

	/** Ward expenditure counts as a cast, even when no health damage passes through. */
	public static float wardIntegrity(ServerLevel level, LivingEntity target) {
		if (target == null || MagicShieldManager.global().isEmpty()) return 0;
		return MagicShieldManager.global().snapshot(BodyProxyManager.mindIdentity(target), level.getServer().getTickCount())
				.map(MagicShieldManager.ShieldSnapshot::integrity).orElse(0.0F);
	}

	public static void chill(LivingEntity target) {
		chill(target, 160);
	}

	public static void chill(LivingEntity target, int duration) {
		if (duration > 0 && target.isAlive() && target.canFreeze() && !target.isOnFire()) {
			target.setTicksFrozen(Math.max(target.getTicksFrozen(), duration));
		}
	}

	public static boolean chilled(LivingEntity target) {
		return target.getTicksFrozen() >= 10 && !target.isOnFire();
	}

	public static void shatter(ServerLevel level, LivingEntity caster, LivingEntity target) {
		if (!chilled(target) || !impulse(level, caster, target, 1.25)) return;
		breakFrost(level, target);
	}

	/** Shared by guardian combos and a player striking an ice-locked creature. */
	public static void breakFrost(ServerLevel level, LivingEntity target) {
		target.setTicksFrozen(0);
		PowerFx.burst(level, target.getEyePosition(), ParticleTypes.SNOWFLAKE, 9, 0.3, 0.08);
		PowerFx.sound(level, target.position(), SoundEvents.GLASS.breakSound().orElseThrow().value(),
				0.75F, 1.35F);
	}

	/** A negative speed draws the target inward. Never convert a blocked hit into free control. */
	public static boolean impulse(ServerLevel level, LivingEntity caster, LivingEntity target, double speed) {
		if (!target.isAlive() || target.level() != level || AmethystDampening.isDampened(target)
				|| PowerProtection.isSafeZone(level, target.position())
				|| MagicShieldManager.global().active(target.getUUID(), level.getServer().getTickCount())
				|| SpellFieldManager.blocksForcedMovement(level, target, caster.getUUID())) return false;
		Vec3 away = target.position().subtract(caster.position()).multiply(1.0, 0.0, 1.0);
		if (away.lengthSqr() < 1.0E-6) return false;
		Vec3 force = ControlResistance.adjustImpulse(away.normalize().scale(speed).add(0, 0.35, 0),
				ControlResistance.outcome(target));
		if (force.lengthSqr() < 1.0E-6) return false;
		target.setDeltaMovement(force);
		target.syncVelocity = true;
		return true;
	}
}
