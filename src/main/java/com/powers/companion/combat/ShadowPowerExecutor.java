package com.powers.companion.combat;

import com.powers.companion.ShadowGuard;
import com.powers.fx.VisualLightning;
import com.powers.entity.CombatCombinations;
import com.powers.PowerStatusEffects;
import com.powers.animation.CastingPoseMapping;
import com.powers.animation.CastingPoseService;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.companion.ShadowMagicState;
import com.powers.entity.DarknessFireballProjectile;
import com.powers.fx.PowerFx;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.magic.participant.MagicParticipants;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.mind.BodyProxyManager;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.abilities.CombatTerrainImpact;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.artifact.ArtifactGuardianSummons;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Entity-safe max-Darkness executors for the complete non-crystal arsenal. */
public final class ShadowPowerExecutor {
	public enum Handler {
		MOBILITY, PROJECTILE, BEAM, AREA, CONTROL, DEFENSE, RECOVERY, TOGGLE,
		MIND, SUMMON, TERRAIN, APOTHEOSIS, UNSUPPORTED
	}

	public record ExecutionContext(ServerPlayer owner, boolean allowTerrain, long serverTick,
			boolean explicitOrder) {
		public ExecutionContext(ServerPlayer owner, boolean allowTerrain, long serverTick) {
			this(owner, allowTerrain, serverTick, false);
		}
	}
	public record ExecutionResult(boolean success, String reason, int energySpent,
			Handler handler, List<UUID> ownedEntities) {
		public ExecutionResult {
			reason = reason == null ? "" : reason;
			ownedEntities = List.copyOf(ownedEntities);
		}
	}

	private ShadowPowerExecutor() {
	}

	public static Handler handler(String id) {
		return switch (id) {
			case "time_shift", "speed_burst", "super_speed", "flight" -> Handler.MOBILITY;
			case "fireball", "lightning_strike" -> Handler.PROJECTILE;
			case "void_beam", "energy_beam", "ice_manipulation" -> Handler.BEAM;
			case "starfall", "thunderclap" -> Handler.AREA;
			case "telekinesis", "breezy_bash", "time_freeze" -> Handler.CONTROL;
			case "forcefield", "double_health" -> Handler.DEFENSE;
			case "plant_healing_acceleration", "energy_drain" -> Handler.RECOVERY;
			case "size_shift", "invisibility" -> Handler.TOGGLE;
			case "vessel_possession", "astral_projection" -> Handler.MIND;
			case "call_hollowed" -> Handler.SUMMON;
			case "blight_ground" -> Handler.TERRAIN;
			case "nightfall_dominion" -> Handler.APOTHEOSIS;
			default -> Handler.UNSUPPORTED;
		};
	}

	public static ExecutionResult execute(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, ShadowPowerAction action, ExecutionContext context) {
		Handler handler = handler(action.id());
		if (handler == Handler.UNSUPPORTED) return failed("unsupported", handler);
		if (ShadowMagicState.blockedNow(context.owner(), shadow)) {
			AmethystDampening.punish(shadow);
			return failed("amethyst_suppressed", handler);
		}
		if (context.explicitOrder() && action.id().equals("forcefield") && target == context.owner()) {
			if (shadow.level() != level || !target.getUUID().equals(shadow.ownerId())) return failed("no_target", handler);
			if (MagicShieldManager.global().active(target.getUUID(), context.serverTick())) return failed("owner_warded", handler);
			if (shadow.energy() < action.cost()) return failed("insufficient_energy", handler);
			if (!protectOwner(level, shadow, context.owner(), context.serverTick())) return failed("ward_unreachable", handler);
			return new ExecutionResult(true, "owner_ward", action.cost(), handler, List.of());
		}
		if (requiresTarget(action.id()) && (target == null || !target.isAlive()
				|| target == shadow || target == context.owner())) return failed("no_target", handler);
		if (shadow.level() != level || context.owner().level() != level) return failed("no_target", handler);
		boolean directed = context.explicitOrder() || target != null
				&& shadow.getTarget() == target && shadow.followingAttackOrder();
		if (target != null && !(directed ? ShadowCombatController.orderable(context.owner(), shadow, target)
				: ShadowCombatController.opponent(context.owner(), shadow, target))) {
			if (requiresTarget(action.id())) return failed("friendly_target", handler);
			target = null;
		}
		if (target != null && (!PowerProtection.mayHarm(context.owner(), target)
				|| SpellFieldManager.isSanctuaryProtected(level, target))) {
			if (requiresTarget(action.id())) return failed("protected_target", handler);
			target = null;
		}
		if (shadow.energy() < action.cost()) return failed("insufficient_energy", handler);
		if (!ShadowPowerRuntime.tryReserve(action.workClass(), context.serverTick())) {
			return failed("server_work_budget", handler);
		}

		float beforeWard = CombatCombinations.wardIntegrity(level, target);
		boolean success = switch (handler) {
			case MOBILITY -> mobility(level, shadow, target, action.id());
			case PROJECTILE -> projectile(level, shadow, target, action.id(), directed);
			case BEAM -> beam(level, shadow, target, action.id(), context);
			case AREA -> area(level, shadow, target, action.id(), context);
			case CONTROL -> control(level, shadow, target, action.id(), context);
			case DEFENSE -> defense(level, shadow, action.id());
			case RECOVERY -> recovery(level, shadow, target, action.id(), context.owner());
			case TOGGLE -> toggle(level, shadow, action.id(), context);
			case MIND -> mind(level, shadow, target, action.id(), context.owner());
			case SUMMON -> summon(shadow, target, context.owner());
			case TERRAIN -> terrain(level, shadow, context.allowTerrain());
			case APOTHEOSIS -> apotheosis(level, shadow, context);
			case UNSUPPORTED -> false;
		};
		if (!success && beforeWard > 0) {
			success = CombatCombinations.wardIntegrity(level, target) < beforeWard;
		}
		if (!success) return failed("countered_or_blocked", handler);
		if (action.toggle()) ShadowPowerRuntime.activate(context.owner().getUUID(), shadow.getUUID(),
				action.id(), action.id().equals("time_freeze") || action.id().equals("forcefield")
						? Long.MAX_VALUE : context.serverTick() + 1_200L);
		shadow.setEnergy(shadow.energy() - action.cost());
		ShadowPowerFx.cast(level, shadow, target, action);
		ShadowPowerRuntime.recordCast();
		CastingPoseService.start(shadow, CastingPoseMapping.forShadow(handler),
				CastingPoseMapping.style(shadow), CastingPoseMapping.hand(action.id()),
				CastingPoseMapping.duration(handler));
		return new ExecutionResult(true, "cast", action.cost(), handler, List.of());
	}

	private static boolean mobility(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id) {
		if (id.equals("time_shift")) {
			if (target == null) return false;
			Vec3 direction = target.position().subtract(shadow.position());
			Vec3 destination = target.position().subtract(direction.normalize().scale(3.5));
			return shadow.randomTeleport(destination.x, destination.y, destination.z, true, net.minecraft.tags.BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO);
		}
		Vec3 direction = target == null ? shadow.getLookAngle()
				: target.getEyePosition().subtract(shadow.getEyePosition());
		if (direction.lengthSqr() < 1.0E-6) return false;
		double speed = id.equals("flight") ? 1.25 : 2.15;
		shadow.setNoGravity(id.equals("flight"));
		shadow.setDeltaMovement(direction.normalize().scale(speed).add(0.0, 0.25, 0.0));
		return true;
	}

	private static boolean projectile(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, boolean directed) {
		if (id.equals("lightning_strike")) {
			VisualLightning.spawn(level, target.position());
			return harm(level, shadow, target, directDamage(id, target.getMaxHealth()), new PowerDamage.Lightning(shadow));
		}
		Vec3 direction = target.getEyePosition().subtract(shadow.getEyePosition()).normalize();
		DarknessFireballProjectile fireball = new DarknessFireballProjectile(level, shadow, direction,
				directed ? target.getUUID() : null);
		fireball.setPos(shadow.getEyePosition().add(direction.scale(1.4)));
		level.addFreshEntity(fireball);
		return true;
	}

	private static boolean beam(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, ExecutionContext context) {
		if (!shadow.hasLineOfSight(target) || !PowerProtection.mayHarm(context.owner(), target)) return false;
		int color = id.equals("void_beam") ? com.powers.fx.CastPalette.DARK
				: id.equals("ice_manipulation") ? 0x8BE9FF : 0xA1222C;
		boolean protectedBody = preventsMotion(level, context.owner(), target);
		boolean hit = harm(level, shadow, target, directDamage(id, target.getMaxHealth()));
		if (hit && !protectedBody && target.isAlive() && mayControl(level, shadow, target)) {
			if (id.equals("ice_manipulation")) {
				int duration = ControlResistance.adjustDuration(160, ControlResistance.outcome(target));
				if (duration > 0) {
					CombatCombinations.chill(target, duration);
					target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, duration, 5, false, true));
				}
			} else if (id.equals("energy_beam") && CombatCombinations.chilled(target)) {
				Vec3 away = target.position().subtract(shadow.position()).multiply(1, 0, 1);
				if (away.lengthSqr() > 1.0E-6 && displace(context.owner(), target,
						away.normalize().scale(1.25).add(0, .35, 0), 0)) CombatCombinations.breakFrost(level, target);
			}
		}
		PowerFx.beam(level, shadow.getEyePosition(), target.getEyePosition(),
				id.equals("ice_manipulation") ? ParticleTypes.SNOWFLAKE : PowerFx.dust(color, 1.4F), 36);
		if (hit && context.allowTerrain()) CombatTerrainImpact.rayScarLiving(level, shadow, shadow.getEyePosition(),
				target.position(), 10, color);
		return hit;
	}

	private static boolean area(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, ExecutionContext context) {
		Vec3 center = id.equals("thunderclap") ? shadow.position() : target.position();
		double radius = id.equals("thunderclap") ? 14.0 : 11.0;
		int hits = 0;
		for (LivingEntity affected : nearby(level, shadow, context.owner(), center, radius, target)) {
			boolean blocked = preventsMotion(level, context.owner(), affected);
			if (!harm(level, shadow, affected, bossDamage(affected, 68.0F, 0.16F))) continue;
			Vec3 away = affected.position().subtract(center);
			if (!blocked && away.lengthSqr() > 1.0E-6 && mayControl(level, shadow, affected)) {
				displace(context.owner(), affected,
						away.normalize().scale(1.7).add(0.0, id.equals("starfall") ? 1.3 : 0.45, 0.0), 0);
			}
			hits++;
		}
		if (hits > 0 && context.allowTerrain()) CombatTerrainImpact.craterLiving(level, shadow, center, 10);
		return hits > 0;
	}

	private static boolean control(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, ExecutionContext context) {
		if (id.equals("time_freeze")) return GlobalTimeStopManager.startShadow(context.owner(), shadow);
		if (!mayControl(level, shadow, target)) return false;
		boolean blocked = preventsMotion(level, context.owner(), target);
		boolean grip = id.equals("telekinesis");
		if (!blocked && grip && ShadowGuard.intercept(context.owner(), target, ShadowGuard.Threat.GRIP)) return false;
		Vec3 delta = target.position().subtract(shadow.position());
		boolean hit = harm(level, shadow, target, bossDamage(target, 54.0F, 0.12F));
		if (hit && !blocked && delta.lengthSqr() > 1.0E-6) {
			double speed = grip ? (delta.lengthSqr() > 64 ? -1.25 : 1.2) : 2.1;
			displace(context.owner(), target,
					delta.normalize().scale(speed).add(0, grip ? .7 : 1, 0), grip ? 100 : 0);
		}
		return hit;
	}

	/** Snapshot the shell before damage so even its last point absorbs the entire shove. */
	private static boolean preventsMotion(ServerLevel level, ServerPlayer owner, LivingEntity target) {
		return target.isPassenger() || BodyProxyManager.isProxy(target) || EntityFreezeController.isFrozen(target)
				|| ForcefieldAbility.wardOwner(target, level.getServer().getTickCount()) != null
				|| SpellFieldManager.blocksForcedMovement(level, target, owner.getUUID());
	}

	private static boolean displace(ServerPlayer owner, LivingEntity target, Vec3 impulse, int slowTicks) {
		if (!target.isAlive() || target.level() != owner.level()) return false;
		var resistance = ControlResistance.outcome(target);
		Vec3 force = ControlResistance.adjustImpulse(impulse, resistance);
		if (force.lengthSqr() < 1.0E-6 || !PowerProtection.maySteer(owner, target, target.position().add(force))
				|| !PowerProtection.mayForceMove(owner, target)) return false;
		target.setDeltaMovement(force);
		target.syncVelocity = true;
		int duration = ControlResistance.adjustDuration(slowTicks, resistance);
		if (duration > 0) target.addEffect(PowerStatusEffects.hidden(MobEffects.SLOWNESS, duration, 5, false, true));
		return true;
	}

	/** An independent gift to the owner, paid for by Shadow rather than a self-toggle. */
	static boolean protectOwner(ServerLevel level, ShadowCompanionEntity shadow, ServerPlayer owner, long tick) {
		if (owner.level() != level || !owner.isAlive() || owner.isSpectator()
				|| shadow.distanceToSqr(owner) > 16 * 16 || MagicShieldManager.global().active(owner.getUUID(), tick)
				|| ShadowMagicState.blockedNow(owner, shadow)
				|| !shadow.hasLineOfSight(owner)) return false;
		ShadowPowerAction ward = ShadowPowerCatalogue.find("forcefield");
		if (ward == null || shadow.energy() < ward.cost() || !ShadowPowerRuntime.tryReserve(ward.workClass(), tick)
				|| !ForcefieldAbility.grantWard(owner, owner, 60.0F, true)) return false;
		shadow.setEnergy(shadow.energy() - ward.cost());
		ShadowPowerRuntime.recordCast();
		PowerFx.beam(level, shadow.getEyePosition(), owner.getEyePosition(), PowerFx.dust(0x101114, 1.3F), 16);
		CastingPoseService.start(shadow, CastingPoseMapping.forShadow(Handler.DEFENSE),
				CastingPoseMapping.style(shadow), CastingPoseMapping.hand(ward.id()),
				CastingPoseMapping.duration(Handler.DEFENSE));
		return true;
	}

	private static boolean defense(ServerLevel level, ShadowCompanionEntity shadow, String id) {
		if (id.equals("forcefield")) {
			return MagicShieldManager.global().raise(shadow.getUUID(), shadow.getUUID(),
					500.0F, Long.MAX_VALUE, true, true);
		} else {
			shadow.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION, 1_200, 9, false, true), shadow);
			shadow.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE, 1_200, 2, false, true), shadow);
		}
		return true;
	}

	static final int DRAIN_LIMIT = 160;

	private static boolean recovery(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, ServerPlayer caster) {
		if (id.equals("plant_healing_acceleration")) {
			shadow.heal(Math.max(30.0F, shadow.getMaxHealth() * 0.65F));
			shadow.removeEffect(MobEffects.WITHER);
			return true;
		}
		if (target == null || !target.isAlive()
				|| ShadowGuard.intercept(caster, target, ShadowGuard.Threat.DRAIN)) return false;
		int drained = MagicParticipants.resolve(target).map(participant -> {
			int before = participant.energy();
			participant.consume(Math.min(DRAIN_LIMIT, before));
			return before - participant.energy();
		}).orElseGet(() -> harm(level, shadow, target,
				directDamage(id, target.getMaxHealth())) ? 80 : 0);
		if (drained <= 0) return false;
		shadow.setEnergy(shadow.energy() + drained);
		shadow.heal(Math.max(4.0F, drained * 0.18F));
		return true;
	}

	private static boolean toggle(ServerLevel level, ShadowCompanionEntity shadow,
			String id, ExecutionContext context) {
		if (id.equals("size_shift")) {
			shadow.getAttribute(Attributes.SCALE).setBaseValue(1.75);
		} else {
			shadow.addEffect(PowerStatusEffects.hidden(MobEffects.INVISIBILITY, 1_200, 0, false, true), shadow);
		}
		ShadowPowerRuntime.activate(context.owner().getUUID(), shadow.getUUID(), id,
				context.serverTick() + 1_200L);
		return true;
	}

	private static boolean mind(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, String id, ServerPlayer caster) {
		if (!mayControl(level, shadow, target)
				|| ShadowGuard.intercept(caster, target, id.equals("vessel_possession")
						? ShadowGuard.Threat.POSSESSION : ShadowGuard.Threat.DREAMWALK)) return false;
		Vec3 destination = id.equals("vessel_possession") ? target.position()
				: target.position().subtract(target.getLookAngle().scale(3.0));
		boolean moved = shadow.randomTeleport(destination.x, destination.y, destination.z, true, net.minecraft.tags.BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO);
		if (moved) {
			target.addEffect(PowerStatusEffects.hidden(MobEffects.DARKNESS, 80, 0, false, true));
			harm(level, shadow, target, bossDamage(target, 48.0F, 0.1F));
		}
		return moved;
	}

	private static boolean summon(ShadowCompanionEntity shadow, LivingEntity target,
			ServerPlayer owner) {
		return ArtifactGuardianSummons.summonLiving(shadow, owner, ArtifactAlignment.DARKNESS,
				3, false, target, true) > 0;
	}

	private static boolean terrain(ServerLevel level, ShadowCompanionEntity shadow,
			boolean allowTerrain) {
		return allowTerrain && CombatTerrainImpact.blightDisc(level, shadow, 8, 96) > 0;
	}

	private static boolean apotheosis(ServerLevel level, ShadowCompanionEntity shadow,
			ExecutionContext context) {
		shadow.addEffect(PowerStatusEffects.hidden(MobEffects.STRENGTH, 1_200, 5, false, true), shadow);
		shadow.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE, 1_200, 3, false, true), shadow);
		shadow.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED, 1_200, 4, false, true), shadow);
		shadow.addEffect(PowerStatusEffects.hidden(MobEffects.REGENERATION, 1_200, 2, false, true), shadow);
		ShadowPowerRuntime.activate(context.owner().getUUID(), shadow.getUUID(),
				"nightfall_dominion", context.serverTick() + 1_200L);
		return true;
	}

	private static boolean harm(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target, float damage) {
		return harm(level, shadow, target, damage, PowerDamage.source(shadow));
	}

	private static boolean harm(ServerLevel level, ShadowCompanionEntity shadow, LivingEntity target,
			float damage, net.minecraft.world.damagesource.DamageSource source) {
		if (target == null || PowerProtection.isSafeZone(level, target.position())
				|| shadow.isAlliedTo(target)
				|| SpellFieldManager.isSanctuaryProtected(level, target)) return false;
		float adjusted = AmethystDampening.isDampened(target) ? damage * 0.35F : damage;
		return target.hurtServer(level, source, adjusted);
	}

	private static boolean mayControl(ServerLevel level, ShadowCompanionEntity shadow,
			LivingEntity target) {
		return target != null
				&& !shadow.isAlliedTo(target)
				&& !PowerProtection.isSafeZone(level, target.position())
				&& !SpellFieldManager.isSanctuaryProtected(level, target)
				&& !AmethystDampening.isDampened(target);
	}

	// The planner and executor price exactly the same unmitigated hit.
	static float directDamage(String id, double maximum) {
		double damage = switch (id) {
			case "lightning_strike" -> Math.max(72, maximum * .18);
			case "energy_drain" -> Math.max(64, maximum * .14);
			case "void_beam" -> Math.max(92, maximum * .2);
			case "energy_beam" -> Math.max(82, maximum * .2);
			case "ice_manipulation" -> Math.max(66, maximum * .2);
			default -> 0;
		};
		return (float) Math.min(240, damage);
	}

	private static float bossDamage(LivingEntity target, float base, float healthFraction) {
		return Math.min(Math.max(base, target.getMaxHealth() * healthFraction), 240.0F);
	}

	private static List<LivingEntity> nearby(ServerLevel level, ShadowCompanionEntity shadow,
			ServerPlayer owner, Vec3 center, double radius, LivingEntity approvedTarget) {
		return BoundedEntityCandidates.living(level,
				AABB.ofSize(center, radius * 2.0, radius * 2.0, radius * 2.0), 96,
				entity -> (entity == approvedTarget || ShadowCombatController.opponent(owner, shadow, entity))
						&& entity.distanceToSqr(center) <= radius * radius
						&& PowerProtection.mayHarm(owner, entity),
				Comparator.comparingDouble(entity -> entity.distanceToSqr(center)));
	}

	/** Only committed, targeted powers may replace the owner's last combat mark. */
	public static boolean requiresTarget(String id) {
		return !java.util.Set.of("size_shift", "flight", "speed_burst", "super_speed",
				"invisibility", "time_freeze", "forcefield", "double_health",
				"plant_healing_acceleration", "call_hollowed", "blight_ground",
				"nightfall_dominion").contains(id);
	}

	private static ExecutionResult failed(String reason, Handler handler) {
		return new ExecutionResult(false, reason, 0, handler, List.of());
	}
}
