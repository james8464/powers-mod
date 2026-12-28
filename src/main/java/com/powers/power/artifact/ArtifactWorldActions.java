package com.powers.power.artifact;

import com.powers.PowersEffects;
import com.powers.entity.AbstractPlayerLikeMob;
import com.powers.fx.AstralSign;
import com.powers.fx.CastPalette;
import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ProjectileControl;
import com.powers.protection.PowerProtection;
import com.powers.spell.PurificationModeRules;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Server-authoritative implementations for the retained artifact dominion rites. */
public final class ArtifactWorldActions {
	private static final double TARGET_RANGE = 96.0;

	private ArtifactWorldActions() {
	}

	public static boolean activate(ServerPlayer player, ArtifactActionDefinition action) {
		if (action == null || !action.equals(ArtifactActionCatalogue.find(action.alignment(), action.key()))
				|| !ArtifactWeaponManager.holds(player, action.alignment())
				|| !ArtifactWeaponManager.authorized(player, action.alignment())
				|| ArtifactWeaponManager.rank(player, action.alignment()) < action.requiredRank()) return false;
		var binding = ArtifactDominionRules.Binding.of(action);
		boolean cast = switch (action.abilityId()) {
			case "call_hollowed", "call_radiant" -> ArtifactGuardianSummons.summon(
					player, binding, 4, false) > 0;
			case "blight_ground", "consecrate_ground" -> ground(player, binding);
			case "covenant_chain" -> chain(player, binding);
			case "daybreak_wave" -> wave(player, binding.effect());
			case "heaven_gate" -> ArtifactGateManager.open(player, action.alignment());
			case "solar_firmament" -> field(player, binding);
			case "second_dawn" -> ArtifactDeathWardManager.arm(player, binding);
			case "host_heaven" -> host(player, binding);
			default -> false;
		};
		if (cast) {
			// Targeted rites emit from their resolved location. An unsuccessful cast emits no sky.
			switch (action.abilityId()) {
				case "call_hollowed", "call_radiant" -> AstralSign.HERALD.release(player, player.position());
				case "blight_ground", "consecrate_ground" -> AstralSign.SEAL.release(player, player.position());
				case "daybreak_wave" -> AstralSign.DAWN.release(player, player.position());
				case "second_dawn" -> AstralSign.PHOENIX.release(player, player.position());
				case "host_heaven" -> AstralSign.HOST.release(player, player.position());
			}
		}
		return cast;
	}

	private static boolean ground(ServerPlayer player, ArtifactDominionRules.Binding binding) {
		var alignment = binding.effect();
		int queued = ArtifactGroundWorkQueue.enqueueDisc(player, binding, 6);
		if (queued <= 0) return false;
		ServerLevel level = (ServerLevel) player.level();
		int color = alignment == ArtifactAlignment.DARKNESS ? CastPalette.DARK : 0xFFF2B2;
		PowerFx.rune(level, player.position(), 6.0, color, 40, 0.0);
		PowerFx.spiral(level, player.position(), 1.5, 4.0, color, 30, Math.PI / 8.0);
		PowerFx.sound(level, player.position(), alignment == ArtifactAlignment.DARKNESS
				? SoundEvents.RESPAWN_ANCHOR_CHARGE : SoundEvents.BEACON_POWER_SELECT,
				1.2F, alignment == ArtifactAlignment.DARKNESS ? 0.6F : 1.45F);
		return true;
	}

	private static boolean chain(ServerPlayer player, ArtifactDominionRules.Binding binding) {
		var alignment = binding.effect();
		LivingEntity target = PowerTargeting.findLivingTarget(player, 64.0);
		if (!eligible(player, target)) return false;
		ServerLevel level = (ServerLevel) player.level();
		boolean ally = allied(player, target);
		if (alignment == ArtifactAlignment.LIGHT && ally) {
			if (!ArtifactCovenantManager.link(player, target, 600, binding.source())) return false;
			target.addEffect(PowerStatusEffects.hidden(MobEffects.REGENERATION, 600, 2, false, true));
			target.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION, 600, 3, false, true));
		} else {
			if (!PowerProtection.mayForceMove(player, target) || !PowerProtection.mayHarm(player, target)) return false;
			if (!ArtifactChainManager.bind(player, target, binding.source())) return false;
		}
		AstralSign.BOND.release(player, target.position());
		PowerFx.beam(level, player.getEyePosition(), target.getEyePosition(),
				alignment == ArtifactAlignment.DARKNESS ? PowerFx.dust(CastPalette.DARK, 1.0F)
						: com.powers.PowersParticles.GLYPH, 36);
		PowerFx.rune(level, target.position(), 2.2,
				alignment == ArtifactAlignment.DARKNESS ? CastPalette.DARK : 0xFFF2B2, 32, 0.0);
		return true;
	}

	static boolean allied(ServerPlayer caster, LivingEntity target) {
		return caster.isAlliedTo(target) || target instanceof AbstractPlayerLikeMob guardian
				&& caster.getUUID().equals(guardian.guardianOwner());
	}

	enum Response { SUPPORT, HOSTILE, IGNORE }

	/** Preserve the heralds' alignment rules without blessing a zombie or an opposing PvP player. */
	static Response response(ServerPlayer caster, LivingEntity target, ArtifactAlignment alignment) {
		if (target.isSpectator()) return Response.IGNORE;
		boolean dark = target.entityTags().contains(SkillSystem.DARKNESS_TAG);
		if (allied(caster, target)) return alignment == ArtifactAlignment.LIGHT ? Response.SUPPORT : Response.IGNORE;
		boolean hostile = alignment == ArtifactAlignment.DARKNESS ? !dark
				: dark || target.getType().getCategory() == MobCategory.MONSTER
						&& !(target instanceof AbstractPlayerLikeMob);
		if (hostile) {
			if (target instanceof ServerPlayer other && (other.isCreative()
					|| !caster.canHarmPlayer(other))) return Response.IGNORE;
			return Response.HOSTILE;
		}
		if (alignment != ArtifactAlignment.LIGHT || target instanceof ServerPlayer other
				&& caster.canHarmPlayer(other)) return Response.IGNORE;
		return Response.SUPPORT;
	}

	private static boolean wave(ServerPlayer player, ArtifactAlignment alignment) {
		ServerLevel level = (ServerLevel) player.level();
		Vec3 origin = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		AABB bounds = player.getBoundingBox().inflate(32.0);
		List<LivingEntity> targets = BoundedEntityCandidates.living(level, bounds, 192,
				target -> target != player && target.isAlive() && inCone(origin, look, target.getEyePosition()),
				Comparator.comparingDouble(player::distanceToSqr));
		boolean affected = false;
		for (LivingEntity target : targets) {
			Response response = response(player, target, alignment);
			if (response == Response.IGNORE || !player.hasLineOfSight(target)) continue;
			if (response == Response.SUPPORT) {
				affected = true;
				target.heal(allied(player, target) ? 16.0F : 5.0F);
				for (MobEffectInstance effect : List.copyOf(target.getActiveEffects())) {
					if (PurificationModeRules.removesEffect(PurificationModeRules.Mode.CLEANSE,
							effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL,
							effect.getEffect().equals(PowersEffects.AMETHYST_POISONING),
							effect.getEffect().equals(PowersEffects.EXHAUSTION))) {
						target.removeEffect(effect.getEffect());
					}
				}
			} else {
				if (SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(),
						origin, target.getEyePosition()).isPresent()) continue;
				ArtifactImpactRules.Decision decision = ArtifactImpactRules.decide(true,
						AmethystDampening.isDampened(target),
						PowerProtection.mayHarm(player, target)
								&& !SpellFieldManager.isSanctuaryProtected(level, target),
						PowerProtection.mayForceMove(player, target),
						SpellFieldManager.blocksForcedMovement(level, target, player.getUUID()));
				affected |= decision.damage() || decision.move();
				if (decision.damage()) {
					target.hurtServer(level, PowerDamage.source(player),
							alignment == ArtifactAlignment.DARKNESS ? 85.0F : 70.0F);
				}
				if (decision.move()) {
					target.setDeltaMovement(target.getDeltaMovement().add(
							look.x * 3.5, 0.5, look.z * 3.5));
					target.syncVelocity = true;
				}
			}
		}
		List<Projectile> projectiles = BoundedEntityCandidates.collect(level,
				EntityTypeTest.forClass(Projectile.class), bounds, 128,
				projectile -> ProjectileControl.available(projectile) && inCone(origin, look, projectile.position())
						&& !PowerProtection.isSafeZone(level, projectile.position()),
				Comparator.comparingDouble(player::distanceToSqr));
		for (Projectile projectile : projectiles) {
			if (!player.hasLineOfSight(projectile)) continue;
			projectile.discard();
			affected = true;
		}
		if (!affected) return false;
		int color = alignment == ArtifactAlignment.DARKNESS ? CastPalette.DARK : 0xFFFFFF;
		for (int distance = 4; distance <= 32; distance += 4) {
			PowerFx.ring(level, origin.add(look.scale(distance)), distance * 0.22,
					color, 28, distance * 0.12);
		}
		PowerFx.sound(level, origin, SoundEvents.WARDEN_SONIC_BOOM, 2.0F,
				alignment == ArtifactAlignment.DARKNESS ? 0.55F : 1.45F);
		return true;
	}

	private static boolean field(ServerPlayer player, ArtifactDominionRules.Binding binding) {
		Vec3 start = player.getEyePosition();
		Vec3 center = start.add(player.getLookAngle().scale(12.0));
		var hit = player.level().clip(new ClipContext(start, center, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, player));
		if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
			center = hit.getLocation().subtract(player.getLookAngle().scale(0.05));
		}
		if (!ArtifactFieldManager.start(player, center, binding)) return false;
		AstralSign.DOME.release(player, center);
		return true;
	}

	private static boolean host(ServerPlayer player, ArtifactDominionRules.Binding binding) {
		var alignment = binding.effect();
		int spawned = ArtifactGuardianSummons.summon(player, binding, 2, true);
		if (spawned == 0) return false;
		ArtifactGroundWorkQueue.enqueueDisc(player, binding, 10);
		ArtifactFieldManager.start(player, player.position(), binding);
		ServerLevel level = (ServerLevel) player.level();
		PowerFx.beam(level, player.position(), player.position().add(0.0, 72.0, 0.0),
				alignment == ArtifactAlignment.DARKNESS ? PowerFx.dust(CastPalette.DARK, 1.0F)
						: com.powers.PowersParticles.GLYPH, 64);
		PowerFx.rune(level, player.position(), 14.0,
				alignment == ArtifactAlignment.DARKNESS ? CastPalette.INK : 0xFFFFFF, 64, 0.0);
		PowerFx.sound(level, player.position(), alignment == ArtifactAlignment.DARKNESS
				? SoundEvents.WITHER_SPAWN : SoundEvents.END_PORTAL_SPAWN, 4.0F,
				alignment == ArtifactAlignment.DARKNESS ? 0.45F : 1.55F);
		return true;
	}

	private static boolean eligible(ServerPlayer player, LivingEntity target) {
		return target != null && target != player && target.isAlive() && player.level() == target.level()
				&& player.distanceToSqr(target) <= TARGET_RANGE * TARGET_RANGE
				&& !AmethystDampening.isDampened(target)
				&& !SpellFieldManager.isSanctuaryProtected((ServerLevel) target.level(), target);
	}

	private static boolean inCone(Vec3 origin, Vec3 look, Vec3 point) {
		Vec3 offset = point.subtract(origin);
		if (offset.lengthSqr() > 32.0 * 32.0 || offset.lengthSqr() <= 1.0E-6) return false;
		return offset.normalize().dot(look) >= 0.72;
	}
}
