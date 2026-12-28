package com.powers.magic.runtime;

import com.powers.fx.VisualLightning;
import com.powers.PowerStatusEffects;
import com.powers.PowersEffects;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.InvisibilityToggleAbility;
import com.powers.power.crystals.SoulLinkAbility;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellCastingManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Applies bounded, server-authoritative mechanics for named collision motifs. */
final class MagicReactionEffects {
	private static final int MAX_AFFECTED_ENTITIES = 32;

	private MagicReactionEffects() {
	}

	static void apply(ServerLevel level, MagicReactionEvent event, Vec3 midpoint, boolean showEffects) {
		String motif = event.resolution().cue().motif();
		double radius = Math.min(8.0, 2.0 + event.resolution().cue().intensity() * 0.8);
		switch (motif) {
			case "steam" -> steam(level, midpoint, radius, showEffects);
			case "eclipse", "revealed_veil" -> reveal(level, midpoint, radius, showEffects);
			case "star_rift" -> consumeProjectiles(level, midpoint, radius, showEffects);
			case "return_seal" -> banishSummons(level, midpoint, radius * 2.0, showEffects);
			case "purifying_severance" -> severSoulLinks(level, event, midpoint, radius, showEffects);
			case "cleansing_rain" -> cleanse(level, midpoint, radius, showEffects);
			case "ward_clash" -> fractureExistingWard(level, event);
			case "grounded_storm" -> { if (showEffects) groundStorm(level, midpoint); }
			case "violent_interference" -> pressureWave(level, midpoint, radius, showEffects);
			case "concordant_bloom" -> concordantBloom(level, midpoint, radius, showEffects);
			default -> {
				// Multipliers are the mechanics for the remaining exhaustive cases;
				// their deterministic rune/clash presentation is emitted by the adapter.
			}
		}
	}

	/** Applies the authored no-grief consequence for crossing Sunfire and Void rays. */
	static void annihilatingBeamClash(ServerLevel level, MagicRaySegment first,
			MagicRaySegment second, Vec3 midpoint) {
		ServerPlayer firstCaster = level.getServer().getPlayerList().getPlayer(first.owner());
		ServerPlayer secondCaster = level.getServer().getPlayerList().getPlayer(second.owner());
		ServerPlayer source = firstCaster != null && firstCaster.level() == level
				? firstCaster : secondCaster != null && secondCaster.level() == level ? secondCaster : null;
		for (LivingEntity entity : living(level, midpoint, 3.5)) {
			if (!mayContest(level, entity)
					|| source != null && !PowerProtection.mayHarm(source, entity)) continue;
			entity.hurtServer(level, source == null ? entity.damageSources().magic()
					: com.powers.power.PowerDamage.source(source), 12.0F);
			Vec3 away = entity.position().subtract(midpoint);
			if (away.lengthSqr() > 0.01 && !BodyProxyManager.isProxy(entity)
					&& (source == null || PowerProtection.mayForceMove(source, entity))) {
				away = away.normalize().scale(0.65);
				entity.push(away.x, Math.max(0.18, away.y + 0.12), away.z);
			}
		}
		lightningOmen(level, firstCaster);
		lightningOmen(level, secondCaster);
		PowerFx.burst(level, midpoint, ParticleTypes.EXPLOSION, 5, 0.8, 0.04);
		PowerFx.ring(level, midpoint, 3.8, 0xF7E9FF, 34, 0.0);
		PowerFx.ring(level, midpoint, 2.4, 0x6D32A8, 26, Math.PI / 2.0);
		PowerFx.sound(level, midpoint, PowersSounds.BEAM_RING, 1.8F, 1.35F);
	}

	private static void lightningOmen(ServerLevel level, ServerPlayer caster) {
		if (caster == null || caster.level() != level || caster.isRemoved()) return;
		VisualLightning.spawn(level, caster.position());
	}

	private static void steam(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		for (LivingEntity entity : living(level, midpoint, radius)) {
			if (!mayContest(level, entity)) continue;
			entity.clearFire();
			entity.addEffect(PowerStatusEffects.hidden(MobEffects.BLINDNESS, 30, 0, true, true));
		}
		if (showEffects) PowerFx.burst(level, midpoint, com.powers.PowersParticles.RIBBON, 42, radius * 0.45, 0.025);
	}

	private static void reveal(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		for (LivingEntity entity : living(level, midpoint, radius)) {
			if (!mayContest(level, entity)) continue;
			entity.addEffect(PowerStatusEffects.hidden(MobEffects.GLOWING, 60, 0, true, true));
			if (entity instanceof ServerPlayer player) {
				InvisibilityToggleAbility.reveal(player);
			}
		}
		if (showEffects) PowerFx.ring(level, midpoint, radius, 0xFFF2B0, 28, Math.PI / 2);
	}

	private static void consumeProjectiles(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		int removed = 0;
		for (Projectile projectile : BoundedEntityCandidates.ofClass(level, Projectile.class,
				bounds(midpoint, radius), MAX_AFFECTED_ENTITIES * 4, Projectile::isAlive)) {
			if (!PowerEntityState.isPowerProjectile(projectile) || !ProjectileControl.available(projectile)) continue;
			if (showEffects) PowerFx.burst(level, projectile.position(), com.powers.PowersParticles.ECLIPSE, 8, 0.2, 0.02);
			projectile.discard();
			if (++removed >= MAX_AFFECTED_ENTITIES) break;
		}
		if (showEffects) PowerFx.spiral(level, midpoint.add(0, -0.6, 0), radius * 0.45, 1.2,
				0xFFF2B0, 30, Math.PI / 4);
	}

	private static void banishSummons(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		int removed = 0;
		for (Entity entity : BoundedEntityCandidates.ofClass(level, Entity.class,
				bounds(midpoint, radius), MAX_AFFECTED_ENTITIES * 4, Entity::isAlive)) {
			if (!PowerEntityState.isBanishableSummon(entity)) continue;
			if (showEffects) PowerFx.burst(level, entity.position().add(0, 0.8, 0), ParticleTypes.POOF, 16, 0.6, 0.12);
			entity.discard();
			if (++removed >= MAX_AFFECTED_ENTITIES) break;
		}
	}

	private static void severSoulLinks(ServerLevel level, MagicReactionEvent event,
			Vec3 midpoint, double radius, boolean showEffects) {
		SoulLinkAbility.clear(event.cast().owner());
		SoulLinkAbility.clear(event.existing().owner());
		for (LivingEntity entity : living(level, midpoint, radius)) {
			SoulLinkAbility.clearLinksTouching(entity.getUUID());
		}
		if (showEffects) PowerFx.burst(level, midpoint, com.powers.PowersParticles.MOTE, 30, radius * 0.35, 0.08);
	}

	private static void cleanse(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		for (LivingEntity entity : living(level, midpoint, radius)) {
			entity.clearFire();
			for (MobEffectInstance effect : List.copyOf(entity.getActiveEffects())) {
				if (effect.getEffect().equals(PowersEffects.AMETHYST_POISONING)) continue;
				if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
					entity.removeEffect(effect.getEffect());
				}
			}
			if (entity instanceof ServerPlayer player) PlayerPowers.get(player).clearDimensionalAnchor();
			SoulLinkAbility.clearLinksTouching(entity.getUUID());
			if (showEffects) PowerFx.burst(level, entity.position().add(0, 1, 0),
					PowerFx.dust(0xD8FFF1, 0.85F), 5, 0.35, 0.0);
		}
	}

	private static void fractureExistingWard(ServerLevel level, MagicReactionEvent event) {
		if (!event.existing().action().value().equals("forcefield")) return;
		MagicShieldManager.global().absorb(event.existing().owner(),
				4.0f + event.resolution().cue().intensity() * 2.0f,
				level.getServer().getTickCount());
	}

	private static void groundStorm(ServerLevel level, Vec3 midpoint) {
		PowerFx.beam(level, midpoint.add(0, 3.0, 0), midpoint,
				ParticleTypes.ELECTRIC_SPARK, 14);
		PowerFx.ring(level, midpoint, 2.4, 0xFFF59D, 22, 0.0);
	}

	private static void pressureWave(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		for (LivingEntity entity : living(level, midpoint, radius)) {
			if (!mayContest(level, entity)) continue;
			Vec3 direction = entity.position().subtract(midpoint);
			if (direction.lengthSqr() < 0.01) direction = new Vec3(0, 1, 0);
			direction = direction.normalize().scale(0.45);
			entity.push(direction.x, Math.max(0.12, direction.y), direction.z);
		}
		if (showEffects) PowerFx.burst(level, midpoint, ParticleTypes.GUST, 22, radius * 0.35, 0.1);
	}

	private static void concordantBloom(ServerLevel level, Vec3 midpoint, double radius, boolean showEffects) {
		for (LivingEntity entity : living(level, midpoint, radius)) {
			if (!entity.isAlive()) continue;
			entity.heal(1.0f);
		}
		if (showEffects) PowerFx.burst(level, midpoint, PowerFx.dust(0xB9FFB1, 1.0F),
				18, radius * 0.35, 0.0);
	}

	private static List<LivingEntity> living(ServerLevel level, Vec3 midpoint, double radius) {
		List<LivingEntity> entities = BoundedEntityCandidates.living(level,
				bounds(midpoint, radius), MAX_AFFECTED_ENTITIES, LivingEntity::isAlive);
		return entities;
	}

	private static AABB bounds(Vec3 midpoint, double radius) {
		return AABB.ofSize(midpoint, radius * 2.0, radius * 2.0, radius * 2.0);
	}

	private static boolean mayContest(ServerLevel level, LivingEntity entity) {
		return !AmethystDampening.isDampened(entity) && !PowerProtection.isSafeZone(level, entity.position());
	}
}
