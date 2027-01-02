package com.powers.boss;

import com.powers.fx.CastPalette;

import com.powers.fx.VisualLightning;
import com.powers.PowerStatusEffects;
import com.powers.PowersSounds;
import com.powers.animation.CastingPoseMapping;
import com.powers.animation.CastingPoseService;
import com.powers.animation.CastingHand;
import com.powers.boss.FirstVesselPowerAction.Kind;
import com.powers.entity.FirstVessel;
import com.powers.entity.CombatCombinations;
import com.powers.fx.PowerFx;
import com.powers.magic.fx.MagicFxEvent;
import com.powers.network.MagicFxPackets;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.abilities.ThunderclapRules;
import com.powers.power.PowerDamage;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Entity-safe, terrain-safe combat adapters for the complete innate catalogue. */
public final class FirstVesselCombat {
	private FirstVesselCombat() {
	}

	public static void sevenfoldStep(ServerLevel level, FirstVessel boss) {
		LivingEntity target = boss.getTarget();
		if (target == null) return;
		for (int step = 0; step < 7; step++) {
			double angle = step * Math.PI * 2.0 / 7.0;
			PowerFx.spiral(level, target.position().add(Math.cos(angle) * 5.0, 0,
					Math.sin(angle) * 5.0), 0.65, 3.0, CastPalette.DARK, 12, angle);
		}
		double angle = (boss.tickCount % 7) * Math.PI * 2.0 / 7.0;
		boss.randomTeleport(target.getX() + Math.cos(angle) * 5.0, target.getY(),
				target.getZ() + Math.sin(angle) * 5.0, false, net.minecraft.tags.BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO);
	}

	public static boolean cast(ServerLevel level, FirstVessel boss, LivingEntity target,
			FirstVesselPowerAction action, FirstVesselPhase phase) {
		if (!target.isAlive() || target.level() != level || target.isSpectator()
				|| target instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) return false;
		if (action.kind() != Kind.RECOVERY && action.kind() != Kind.DEFENSE
				&& !boss.hasLineOfSight(target)) return false;
		float beforeWard = CombatCombinations.wardIntegrity(level, target);
		boolean committed = switch (action.powerId()) {
			case "size_shift" -> ward(level, boss, 1.35F, 100);
			case "time_shift", "astral_projection" -> step(level, boss, target, 5.0);
			case "flight", "speed_burst", "super_speed" -> rush(level, boss, target);
			case "starfall" -> area(level, boss, target.position(), 10.0, 72.0F, true);
			case "void_beam" -> beam(level, boss, target, 82.0F, 0x6D32A8);
			case "fireball" -> projectile(level, boss, target, 62.0F, 0x8A1F14);
			case "lightning_strike" -> lightning(level, boss, target, beforeWard);
			case "thunderclap" -> thunderclap(level, boss);
			case "telekinesis", "breezy_bash" -> throwTarget(level, boss, target);
			case "energy_beam" -> {
				boolean hit = beam(level, boss, target, 76.0F, 0xFF6A20);
				if (hit) CombatCombinations.shatter(level, boss, target);
				yield hit;
			}
			case "plant_healing_acceleration" -> recover(level, boss, 260.0F);
			case "invisibility" -> veil(level, boss);
			case "time_freeze" -> freeze(level, boss, target);
			case "forcefield", "double_health" -> ward(level, boss, 1.0F, 180);
			case "vessel_possession" -> crush(level, boss, target);
			case "energy_drain" -> drain(level, boss, target);
			case "ice_manipulation" -> iceLance(level, boss, target);
			default -> fallback(level, boss, target, action.kind());
		};
		if (!committed && beforeWard > 0) {
			committed = CombatCombinations.wardIntegrity(level, target) < beforeWard;
		}
		if (committed && phase == FirstVesselPhase.LAST_COVENANT) {
			PowerFx.ring(level, boss.position().add(0.0, 0.08, 0.0), 2.2,
					CastPalette.THORN, 18, level.getGameTime() * 0.13);
		}
		if (committed) {
			CastingPoseService.start(boss, CastingPoseMapping.forFirstVessel(action.kind()),
					CastingPoseMapping.style(boss), CastingPoseMapping.hand(action.powerId()),
					CastingPoseMapping.duration(action.kind()));
		}
		return committed;
	}

	private static void front(ServerLevel level, FirstVessel boss, String motif, int primary, int secondary) {
		long id = Integer.toUnsignedLong(java.util.Objects.hash(boss.getUUID(), level.getGameTime(), motif));
		MagicFxPackets.broadcast(level, MagicFxEvent.interaction(id, motif, "celestial_ring",
				boss.getX(), boss.getY(), boss.getZ(), primary, secondary, (int) id, 5));
	}

	/** Unique phase technique: pull every bounded opponent into one collapsing seal. */
	public static void worldSuture(ServerLevel level, FirstVessel boss) {
		Vec3 center = boss.position();
		for (Projectile projectile : BoundedEntityCandidates.ofClass(level, Projectile.class,
				AABB.ofSize(center, 48.0, 48.0, 48.0), FirstVesselRules.MAX_CANDIDATES,
				projectile -> ProjectileControl.available(projectile) && projectile.getOwner() != boss
						&& projectile.distanceToSqr(center) <= 24.0 * 24.0
						&& !PowerProtection.isSafeZone(level, projectile.position()))) {
			if (!boss.hasLineOfSight(projectile)) continue;
			projectile.discard();
			PowerFx.burst(level, projectile.position(), com.powers.PowersParticles.ECLIPSE,
					3, 0.2, 0.03);
		}
		for (LivingEntity target : candidates(level, boss, center, 24.0)) {
			if (!boss.hasLineOfSight(target) || !mayControl(level, target)) continue;
			Vec3 pull = center.subtract(target.position());
			if (pull.lengthSqr() > 1.0E-6) target.setDeltaMovement(
					target.getDeltaMovement().scale(0.25).add(pull.normalize().scale(1.15)));
			harm(level, boss, target, 42.0F);
		}
		front(level, boss, "world_suture", CastPalette.THORN, CastPalette.DARK);
		PowerFx.sound(level, center, PowersSounds.DARK_WHISPER, 2.2F, 0.42F);
		CastingPoseService.start(boss, com.powers.animation.CastingPose.RELEASE,
				com.powers.animation.CastingStyle.FIRST_VESSEL, CastingHand.BOTH, 20);
	}

	/** Unique last-phase arena strike; enormous presentation, bounded living damage, no terrain. */
	public static void lastFirmament(ServerLevel level, FirstVessel boss) {
		Vec3 center = boss.position();
		for (LivingEntity target : candidates(level, boss, center, 32.0)) {
			if (!boss.hasLineOfSight(target)) continue;
			if (!harm(level, boss, target, Math.min(180.0F, target.getMaxHealth() * 0.32F))) continue;
			if (!mayControl(level, target)) continue;
			Vec3 away = target.position().subtract(center);
			if (away.lengthSqr() > 1.0E-6) target.setDeltaMovement(away.normalize().scale(2.2).add(0, 1.1, 0));
		}
		front(level, boss, "last_firmament", 0xECE2FF, CastPalette.THORN);
		PowerFx.sound(level, center, SoundEvents.END_PORTAL_SPAWN, 4.0F, 0.45F);
		PowerFx.sound(level, center, SoundEvents.GENERIC_EXPLODE.value(), 4.0F, 0.6F);
		CastingPoseService.start(boss, com.powers.animation.CastingPose.RELEASE,
				com.powers.animation.CastingStyle.FIRST_VESSEL, CastingHand.BOTH, 20);
	}

	private static boolean lightning(ServerLevel level, FirstVessel boss, LivingEntity target, float beforeWard) {
		if (!harm(level, boss, target, 70.0F, new PowerDamage.Lightning(boss))
				&& (beforeWard <= 0 || CombatCombinations.wardIntegrity(level, target) >= beforeWard)) return false;
		VisualLightning.spawn(level, target.position());
		return true;
	}

	private static boolean projectile(ServerLevel level, FirstVessel boss, LivingEntity target,
			float damage, int color) {
		if (!harm(level, boss, target, damage)) return false;
		PowerFx.beam(level, boss.getEyePosition(), target.getEyePosition(),
				ParticleTypes.SOUL_FIRE_FLAME, 24);
		PowerFx.rune(level, target.position(), 2.4, color, 24, 0.0);
		PowerFx.sound(level, target.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.72F);
		return true;
	}

	private static boolean beam(ServerLevel level, FirstVessel boss, LivingEntity target,
			float damage, int color) {
		if (!harm(level, boss, target, damage)) return false;
		PowerFx.beam(level, boss.getEyePosition(), target.getEyePosition(),
				com.powers.PowersParticles.GLYPH, 34);
		PowerFx.rune(level, target.position(), 1.7, color, 26, 0.0);
		PowerFx.sound(level, boss.position(), SoundEvents.WARDEN_SONIC_BOOM, 1.4F, 0.62F);
		return true;
	}

	private static boolean area(ServerLevel level, FirstVessel boss, Vec3 center,
			double radius, float damage, boolean vertical) {
		boolean committed = false;
		for (LivingEntity target : candidates(level, boss, center, radius)) {
			if (!boss.hasLineOfSight(target) || !harm(level, boss, target, damage)) continue;
			committed = true;
			if (!mayControl(level, target)) continue;
			Vec3 push = target.position().subtract(center);
			if (push.lengthSqr() > 1.0E-6) target.setDeltaMovement(push.normalize().scale(1.1)
					.add(0.0, vertical ? 1.3 : 0.55, 0.0));
		}
		if (!committed) return false;
		PowerFx.rune(level, center, radius, CastPalette.THORN, 44, 0.0);
		PowerFx.burst(level, center, ParticleTypes.EXPLOSION, 5, 1.5, 0.06);
		return true;
	}

	private static boolean thunderclap(ServerLevel level, FirstVessel boss) {
		if (!area(level, boss, boss.position(), 12.0, 58.0F, false)) return false;
		PowerFx.sound(level, boss.position(), SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 1.4F);
		return true;
	}

	private static boolean throwTarget(ServerLevel level, FirstVessel boss, LivingEntity target) {
		if (!mayControl(level, target) || !harm(level, boss, target, 46.0F)) return false;
		Vec3 away = target.position().subtract(boss.position()).normalize();
		target.setDeltaMovement(away.scale(2.0).add(0.0, 1.4, 0.0));
		target.syncVelocity = true;
		PowerFx.spiral(level, target.position(), 1.2, 4.0, CastPalette.THORN, 24, 0.0);
		return true;
	}

	private static boolean crush(ServerLevel level, FirstVessel boss, LivingEntity target) {
		if (!mayControl(level, target) || !harm(level, boss, target, 68.0F)) return false;
		if (com.powers.realm.HeartStaff.ward(target)) return true;
		target.setDeltaMovement(Vec3.ZERO);
		target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, 80, 6, false, true));
		PowerFx.rune(level, target.position(), 2.8, CastPalette.INK, 32, 0.0);
		return true;
	}

	private static boolean freeze(ServerLevel level, FirstVessel boss, LivingEntity target) {
		boolean committed = false;
		for (LivingEntity affected : candidates(level, boss, target.position(), 10.0)) {
			if (!boss.hasLineOfSight(affected) || !mayControl(level, affected)) continue;
			if (com.powers.realm.HeartStaff.ward(affected)) {
				committed=true;
				continue;
			}
			affected.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, 80, 8, false, true));
			affected.addEffect(PowerStatusEffects.hidden(MobEffects.MINING_FATIGUE, 80, 4, false, true));
			committed = true;
		}
		if (!committed) return false;
		PowerFx.rune(level, target.position(), 10.0, 0xA8F4FF, 48, 0.0);
		return true;
	}

	private static boolean drain(ServerLevel level, FirstVessel boss, LivingEntity target) {
		if (!harm(level, boss, target, 56.0F)) return false;
		recover(level, boss, 160.0F);
		PowerFx.beam(level, target.getEyePosition(), boss.getEyePosition(),
				com.powers.PowersParticles.ECLIPSE, 28);
		return true;
	}

	private static boolean iceLance(ServerLevel level, FirstVessel boss, LivingEntity target) {
		if (!harm(level, boss, target, 60.0F)) return false;
		if (mayControl(level, target) && !com.powers.realm.HeartStaff.ward(target)) {
			CombatCombinations.chill(target);
			target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, 120, 3, false, true));
		}
		PowerFx.beam(level, boss.getEyePosition(), target.getEyePosition(),
				ParticleTypes.SNOWFLAKE, 26);
		return true;
	}

	private static boolean recover(ServerLevel level, FirstVessel boss, float amount) {
		float before = boss.effectiveHealth();
		boss.heal(amount);
		if (boss.effectiveHealth() <= before) return false;
		PowerFx.spiral(level, boss.position(), 2.0, 5.5, 0x8B4E9F, 30, 0.0);
		PowerFx.sound(level, boss.position(), SoundEvents.BEACON_POWER_SELECT, 1.0F, 0.55F);
		return true;
	}

	private static boolean ward(ServerLevel level, FirstVessel boss, float scale, int absorptionTicks) {
		boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(scale);
		boss.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION, absorptionTicks, 5, false, true));
		boss.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE, absorptionTicks, 2, false, true));
		PowerFx.rune(level, boss.position(), 3.0, 0xB979D0, 32, 0.0);
		return true;
	}

	private static boolean veil(ServerLevel level, FirstVessel boss) {
		if (!boss.addEffect(PowerStatusEffects.hidden(MobEffects.INVISIBILITY,
				100, 0, false, true))) return false;
		PowerFx.burst(level, boss.position(), com.powers.PowersParticles.ECLIPSE, 18, 0.7, 0.06);
		return true;
	}

	private static boolean rush(ServerLevel level, FirstVessel boss, LivingEntity target) {
		Vec3 direction = target.position().subtract(boss.position());
		if (direction.lengthSqr() <= 1.0E-6) return false;
		boss.setDeltaMovement(direction.normalize().scale(2.2).add(0, 0.35, 0));
		PowerFx.beam(level, boss.position(), target.position(), com.powers.PowersParticles.RIBBON, 18);
		return true;
	}

	private static boolean step(ServerLevel level, FirstVessel boss, LivingEntity target, double radius) {
		Vec3 look = target.getLookAngle();
		ThunderclapRules.HorizontalDirection forward = ThunderclapRules.horizontalDirection(
				look.x, look.z, target.getYRot());
		Vec3 destination = target.position().subtract(
				new Vec3(forward.x(), 0.0, forward.z()).scale(radius));
		if (boss.randomTeleport(destination.x, destination.y, destination.z, true, net.minecraft.tags.BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
			PowerFx.spiral(level, destination, 1.2, 3.5, 0x54206B, 22, 0.0);
			return true;
		}
		return false;
	}

	private static boolean fallback(ServerLevel level, FirstVessel boss, LivingEntity target, Kind kind) {
		if (kind == Kind.MOBILITY) return rush(level, boss, target);
		if (kind == Kind.RECOVERY || kind == Kind.DEFENSE) return recover(level, boss, 120.0F);
		return projectile(level, boss, target, 48.0F, 0x6B2A79);
	}

	private static boolean harm(ServerLevel level, FirstVessel boss, LivingEntity target, float damage) {
		return harm(level, boss, target, damage, PowerDamage.source(boss));
	}

	private static boolean harm(ServerLevel level, FirstVessel boss, LivingEntity target, float damage,
			net.minecraft.world.damagesource.DamageSource source) {
		if (!mayHarm(level, target)) {
			PowerFx.cancelled(level, target.getEyePosition(), 0xE7D7FF);
			return false;
		}
		float adjusted = AmethystDampening.isDampened(target) ? damage * 0.35F : damage;
		float capped = Math.min(adjusted, Math.max(24.0F, target.getMaxHealth() * 0.32F));
		return target.hurtServer(level, source, capped);
	}

	/** Avoid spending a defender's crystal on an attack that the field already rejects. */
	public static boolean canReachWithGift(ServerLevel level, LivingEntity target, String power) {
		return switch (power) {
			case "plant_healing_acceleration" -> true;
			case "telekinesis", "breezy_bash" -> mayControl(level,target);
			default -> mayHarm(level,target);
		};
	}

	private static boolean mayHarm(ServerLevel level, LivingEntity target) {
		return !PowerProtection.isSafeZone(level,target.position())
				&& !SpellFieldManager.isSanctuaryProtected(level,target);
	}

	private static boolean mayControl(ServerLevel level, LivingEntity target) {
		return FirstVesselRules.mayControl(PowerProtection.isSafeZone(level, target.position()),
				SpellFieldManager.isSanctuaryProtected(level, target),
				AmethystDampening.blocksPowerImpact(target));
	}

	private static java.util.List<LivingEntity> candidates(ServerLevel level,
			FirstVessel boss, Vec3 center, double radius) {
		return BoundedEntityCandidates.living(level, AABB.ofSize(center,
				radius * 2.0, radius * 2.0, radius * 2.0), FirstVesselRules.MAX_CANDIDATES,
				candidate -> candidate != boss && !(candidate instanceof FirstVessel)
						&& candidate.isAlive() && !candidate.isSpectator()
						&& !(candidate instanceof net.minecraft.world.entity.player.Player player && player.isCreative())
						&& candidate.distanceToSqr(center) <= radius * radius,
				Comparator.comparingDouble(candidate -> candidate.distanceToSqr(center)));
	}
}
