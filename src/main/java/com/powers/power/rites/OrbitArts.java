package com.powers.power.rites;

import com.powers.config.ResolvedPowerPolicy;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.abilities.VoidBeamRules;
import com.powers.protection.ConsentKind;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.fx.VisualLightning;
import com.powers.magic.participant.MagicParticipants;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerDamage;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One growing singularity per bearer. No chunk tickets, AI edits or permanent gravity flags. */
public final class OrbitArts {
	private static final Map<UUID, Field> WELLS = new HashMap<>();
	private static final Map<UUID, Integer> LAST_HIT = new HashMap<>();
	private static final int LIMIT = 32;
	private static final double RANGE = 42;

	private OrbitArts() {}

	public static boolean active(ServerPlayer player, Rite rite) {
		Field field = WELLS.get(player.getUUID());
		return rite == Rite.HORIZON && field != null && field.owner == player && field.level == player.level();
	}

	public static boolean cast(ServerPlayer player, Rite rite, boolean dark) {
		return rite == Rite.HORIZON && open(player, null, dark);
	}

	public static boolean castAt(ServerPlayer player, Vec3 ground, boolean dark) {
		return ground != null && ground.distanceToSqr(player.position()) <= 256 * 256
				&& open(player, ground.add(0, 1.25, 0), dark);
	}

	private static boolean open(ServerPlayer player, Vec3 lockedPoint, boolean dark) {
		if (player.isSpectator() || !MagicUseGate.ongoingAllowed(player)
				|| PowerProtection.isSafeZone(player.level(), player.position())) return false;
		UUID id = player.getUUID();
		if (WELLS.containsKey(id)) {
			PowerMessages.overlay(player, Component.literal("The singularity holds. Aim Lightning Strike at its core."));
			return false;
		}
		if (WELLS.size() >= LIMIT) return false;
		Vec3 center = lockedPoint == null ? aim(player) : lockedPoint;
		if (center == null || !SingularityBounds.permitted(player.level(), player, center)
				|| !visible(player, player.getEyePosition(), center)) return false;
		center = lift(player, center);
		var field = new Field(player, center, dark);
		WELLS.put(id, field);
		field.send(0);
		PowerFx.sound(field.level, center, PowersSounds.RIFT_OPEN, 2.1f, dark ? .61f : .93f);
		PowerMessages.overlay(player, Component.literal("The singularity grows. Aim Lightning Strike at its core."));
		return true;
	}

	private static Vec3 aim(ServerPlayer player) {
		Vec3 from = player.getEyePosition(), axis = player.getLookAngle();
		double reach = RANGE;
		while (reach > 2 && !SingularityBounds.loaded(player.level(), from, from.add(axis.scale(reach)))) reach -= 4;
		if (reach <= 2) return null;
		var hit = PowerTargeting.raycast(player, reach);
		if (hit instanceof EntityHitResult body) return body.getEntity().getBoundingBox().getCenter().add(0, .55, 0);
		if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK)
			return hit.getLocation().add(Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i()).scale(1.25));
		return from.add(axis.scale(Math.min(20, reach)));
	}

	/** Keep the disk clear of the ground without moving the focus through a roof or a ward. */
	private static Vec3 lift(ServerPlayer player, Vec3 point) {
		var level = player.level();
		var raised = point.add(0, 2.5, 0);
		if (!SingularityBounds.loaded(level, point, raised) || !SingularityBounds.permitted(level, player, raised)) return point;
		for (Vec3 from : List.of(point, player.getEyePosition())) {
			if (!SingularityBounds.loaded(level, from, raised)
					|| SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), from, raised).isPresent()
					|| level.clip(new ClipContext(from, raised, ClipContext.Block.COLLIDER,
							ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) return point;
		}
		return raised;
	}

	private static boolean visible(ServerPlayer source, Vec3 from, Vec3 to) {
		var level = source.level();
		return SingularityBounds.loaded(level, from, to)
				&& SpellFieldManager.firstHarmfulRayIntercept(level, source.getUUID(), from, to).isEmpty()
				&& level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
						ClipContext.Fluid.NONE, source)).getType() == HitResult.Type.MISS;
	}

	/** A lightning bolt may contribute once, to the nearest unobstructed horizon along its ray. */
	public static boolean strike(ServerPlayer player, Vec3 origin, Vec3 direction, double reach) {
		if (WELLS.isEmpty() || player.isSpectator() || !MagicUseGate.ongoingAllowed(player)
				|| !Double.isFinite(reach) || reach <= 0 || !(direction.lengthSqr() > 1e-8)
				|| PowerProtection.isSafeZone(player.level(), player.position())) return false;
		Vec3 end = origin.add(direction.normalize().scale(Math.min(256, reach)));
		Field nearest = null;
		double best = Double.POSITIVE_INFINITY;
		for (Field field : WELLS.values()) {
			if (field.level != player.level()) continue;
			Vec3 c = field.center;
			double distance = VoidBeamRules.segmentSphereEntry(origin.x, origin.y, origin.z, end.x, end.y, end.z,
					c.x, c.y, c.z, OrbitMotion.radius(field.age) + .85);
			if (distance < best && field.enabled() && visible(player, origin, c)) {
				nearest = field;
				best = distance;
			}
		}
		if (nearest == null) return false;
		int tick = player.level().getServer().getTickCount();
		Integer previous = LAST_HIT.get(player.getUUID());
		if (previous != null && tick == previous) return true;
		LAST_HIT.put(player.getUUID(), tick);
		nearest.hit(player);
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (WELLS.isEmpty()) return;
		for (var field : List.copyOf(WELLS.values())) {
			var p = field.owner;
			if (WELLS.get(p.getUUID()) != field) continue;
			if (server.getPlayerList().getPlayer(p.getUUID()) != p || !p.isAlive() || p.level() != field.level) {
				clear(p.getUUID());
			} else if (field.enabled()) {
				field.advance();
			}
		}
	}

	private static final class Field {
		final ServerPlayer owner;
		final ServerLevel level;
		final Vec3 center;
		final boolean dark;
		int age, disruption, phase, units;

		Field(ServerPlayer owner, Vec3 center, boolean dark) {
			this.owner = owner;
			this.level = owner.level();
			this.center = center;
			this.dark = dark;
		}

		// Suspended during suppression or unload. Leaving the area never resets the disruption ledger.
		boolean enabled() {
			return owner.level() == level && !owner.isSpectator() && MagicUseGate.ongoingAllowed(owner)
					&& !PowerProtection.isSafeZone(level, owner.position())
					&& SingularityBounds.permitted(level, owner, center);
		}

		void send(int event) {
			if (owner.level() == level && !owner.isRemoved())
				OrbitCue.send(owner, Rite.HORIZON, center, dark, event);
		}

		void hit(ServerPlayer source) {
			int strength = OrbitMotion.disruption(SkillSystem.effectiveLevel(source));
			int required = OrbitMotion.disruptionRequired(age);
			int contribution = Math.min(required - disruption, strength);
			disruption += contribution;
			int left = required - disruption;
			send(OrbitCue.HIT);
			VisualLightning.spawn(level, center);
			PowerMessages.overlay(source, Component.literal(left == 0 ? "Event Horizon collapsed"
					: "Event Horizon  ·  " + ((left + strength - 1) / strength) + " more strikes at your power"));
			if (left > 0) {
				PowerFx.sound(level, center, PowersSounds.AMETHYST_FRACTURE, 2.1f, .7f + .8f * disruption / required);
				return;
			}
			WELLS.remove(owner.getUUID(), this);
			send(OrbitCue.IMPLODE);
			PowerFx.sound(level, center, PowersSounds.BOSS_IMPACT_RING, 2.4f, .73f);
			PowerFx.sound(level, center, PowersSounds.RIFT_CLOSE, 1.7f, .56f);
		}

		void advance() {
			int old = OrbitMotion.stage(age);
			double power = OrbitMotion.growth(SkillSystem.effectiveLevel(owner));
			units = Math.min(OrbitMotion.MAX_AGE * 20, units + (int) Math.round(20 * power));
			age = units / 20;
			phase = (phase + 1) % 120;
			boolean changed = old != OrbitMotion.stage(age);
			if (changed || phase % 20 == 0) send(age);
			if (changed) {
				PowerFx.sound(level, center, PowersSounds.HEAVENFALL_OMEN, 2.4f, 1.25f - .17f * OrbitMotion.stage(age));
				PowerMessages.overlay(owner, Component.literal("Singularity stage " + (OrbitMotion.stage(age) + 1)
						+ "  ·  " + (OrbitMotion.disruptionRequired(age) - disruption) + " resistance left"));
			} else if (phase == 20) {
				PowerFx.sound(level, center, dark ? PowersSounds.DARK_WHISPER : PowersSounds.RUNE_HUM,
						1.7f, 1.1f - .12f * OrbitMotion.stage(age));
			}
			SingularityTerrain.consume(owner, center, age, dark);
			if (phase % 2 == 1) pull(power);
		}

		void pull(double power) {
			double radius = OrbitMotion.pullRadius(age);
			double core = OrbitMotion.radius(age);
			int count = 0;
			var nearby = BoundedEntityCandidates.living(level, AABB.ofSize(center, radius * 2, radius * 2, radius * 2),
					64, t -> t.isAlive() && t != owner && (t instanceof ServerPlayer || ordinary(t)),
					Comparator.comparingDouble(t -> t.distanceToSqr(center)));
			for (var t : nearby) {
				if (WELLS.get(owner.getUUID()) != this || !MagicUseGate.ongoingAllowed(owner) || owner.level() != level) return;
				Vec3 point = t.getBoundingBox().getCenter();
				Vec3 radial = point.subtract(center);
				if (radial.lengthSqr() > radius * radius || !CombatImpact.allowed(owner, t)
						|| !visible(owner, center, point)
						|| ForcefieldAbility.wardOwner(t, level.getServer().getTickCount()) != null
						|| SpellFieldManager.blocksForcedMovement(level, t, owner.getUUID())
						|| (t instanceof ServerPlayer p && !consents(p))
						|| !PowerProtection.mayForceMove(owner, t)) continue;
				if (++count > 20) break;
				if (radial.lengthSqr() <= core * core && phase % 10 == 1) {
					t.hurtServer(level, PowerDamage.source(owner), (float) (power * (8 + 8 * OrbitMotion.stage(age))));
					if (!t.isAlive() || t.level() != level) continue;
				}
				Vec3 motion = OrbitMotion.pull(radial, age, dark).scale(power);
				if (!SingularityBounds.loaded(level, t.getBoundingBox().expandTowards(motion).inflate(.01))
						|| !level.noBlockCollision(t, t.getBoundingBox().move(motion))) continue;
				t.setDeltaMovement(motion);
				t.syncVelocity = true;
				t.resetFallDistance();
			}
		}

		// Never bill a consent override repeatedly for a continuous pull.
		boolean consents(ServerPlayer target) {
			var policy = ResolvedPowerPolicy.resolve(level);
			return !policy.requireTeleportConsent() || policy.hostileForcedMovement()
					|| PlayerPowers.get(target).allowsConsent(ConsentKind.TELEPORT);
		}
	}

	private static boolean ordinary(LivingEntity t) {
		return t instanceof Mob && t.getMaxHealth() < 100 && !(t instanceof Villager)
				&& !t.isVehicle() && !t.isPassenger() && !t.hasCustomName()
				&& !(t instanceof OwnableEntity pet && pet.getOwnerReference() != null)
				&& !(t instanceof TamableAnimal animal && animal.isTame())
				&& !(t instanceof AbstractHorse horse && horse.isTamed())
				&& ControlResistance.outcome(t) == ControlResistance.Outcome.FULL
				&& MagicParticipants.resolve(t).map(p -> p.consentAuthority().permitsAutomatedTarget()).orElse(true);
	}

	public static void clear(UUID id) {
		LAST_HIT.remove(id);
		var field = WELLS.remove(id);
		if (field != null) field.send(-1);
	}

	public static void reset() {
		WELLS.clear();
		LAST_HIT.clear();
	}
}
