package com.powers.power.rites;

import com.powers.PowersParticles;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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

/** One well and one volley per bearer. No persistent entities, chunk tickets, AI or gravity flag changes. */
public final class OrbitArts {
	private static final Map<UUID, Field> WELLS = new HashMap<>();
	private static final Map<UUID, Field> VOLLEYS = new HashMap<>();
	private static final int LIMIT = 32;
	private static final double RANGE = 42;

	private OrbitArts() {}

	public static boolean active(ServerPlayer player, Rite rite) {
		Field field = rite == Rite.HORIZON ? WELLS.get(player.getUUID())
				: rite == Rite.CHOIR ? VOLLEYS.get(player.getUUID()) : null;
		return field != null && field.player == player && field.level == player.level();
	}

	public static boolean cast(ServerPlayer player, Rite rite, boolean dark) {
		if ((rite != Rite.HORIZON && rite != Rite.CHOIR) || player.isSpectator()
				|| !MagicUseGate.ongoingAllowed(player)) return false;
		UUID id = player.getUUID();
		Field well = WELLS.get(id);
		if (well != null && (well.player != player || !well.valid())) {
			WELLS.remove(id);
			well.finish();
			well = null;
		}
		if (well != null && rite == Rite.HORIZON) {
			WELLS.remove(id);
			well.release(true);
			return true;
		}
		var fields = rite == Rite.HORIZON ? WELLS : VOLLEYS;
		if (fields.containsKey(id) || fields.size() >= LIMIT) return false;
		Vec3 center = well == null ? aim(player) : well.center;
		if (center == null || !CometTrace.permitted(player.level(), player, center)
				|| SpellFieldManager.firstHarmfulRayIntercept(player.level(), id, player.getEyePosition(), center).isPresent())
			return false;
		if (rite == Rite.CHOIR && center.y + 54 >= player.level().getMaxY()) return false;
		Field field = new Field(player, rite, center, dark);
		fields.put(id, field);
		OrbitCue.send(player, rite, center, dark, 0);
		PowerFx.sound(field.level, center, rite == Rite.HORIZON ? PowersSounds.RIFT_OPEN : PowersSounds.HEAVENFALL_OMEN,
				2.1f, dark ? .61f : .93f);
		PowerMessages.overlay(player, Component.literal(rite == Rite.HORIZON
				? "Recast to eject. Wait for collapse or call the Choir."
				: well == null ? "Six voices descend." : "Six voices answer the well."));
		return true;
	}

	private static Vec3 aim(ServerPlayer player) {
		Vec3 from = player.getEyePosition(), axis = player.getLookAngle();
		double reach = RANGE;
		while (reach > 2 && !CometTrace.loaded(player.level(), from, from.add(axis.scale(reach)))) reach -= 4;
		if (reach <= 2) return null;
		var hit = PowerTargeting.raycast(player, reach);
		if (hit instanceof EntityHitResult body) return body.getEntity().getBoundingBox().getCenter().add(0, .55, 0);
		if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK)
			return hit.getLocation().add(Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i()).scale(1.25));
		return from.add(axis.scale(Math.min(20, reach)));
	}

	public static void tick(MinecraftServer server) {
		advance(server, WELLS);
		advance(server, VOLLEYS);
	}

	private static void advance(MinecraftServer server, Map<UUID, Field> fields) {
		if (fields.isEmpty()) return;
		for (var field : List.copyOf(fields.values())) {
			UUID id = field.player.getUUID();
			if (fields.get(id) != field) continue;
			if (server.getPlayerList().getPlayer(id) != field.player || !field.valid()) {
				fields.remove(id);
				field.finish();
				continue;
			}
			field.age++;
			if (field.rite == Rite.HORIZON && field.age == OrbitMotion.WELL_TICKS) {
				fields.remove(id);
				field.release(false);
				continue;
			}
			if (field.rite == Rite.HORIZON) {
				if (field.age % 2 == 1) field.pulse(Mode.PULL, field.center, OrbitMotion.PULL_RADIUS);
			} else {
				field.volley();
				if (field.age == OrbitMotion.CHOIR_TICKS || field.finished == (1 << OrbitMotion.COUNT) - 1) {
					fields.remove(id, field);
					field.finish();
					continue;
				}
			}
			if (field.age % 20 == 0 && fields.get(id) == field)
				OrbitCue.send(field.player, field.rite, field.center, field.dark, field.age);
		}
	}

	private enum Mode { PULL, EJECT, CRUSH, STRIKE }

	private static final class Field {
		final ServerPlayer player;
		final ServerLevel level;
		final Rite rite;
		final Vec3 center;
		final boolean dark;
		int age, finished;

		Field(ServerPlayer player, Rite rite, Vec3 center, boolean dark) {
			this.player = player;
			this.level = player.level();
			this.rite = rite;
			this.center = center;
			this.dark = dark;
		}

		boolean valid() {
			return player.level() == level && !player.isSpectator() && MagicUseGate.ongoingAllowed(player)
					&& player.distanceToSqr(center) <= 96 * 96 && !PowerProtection.isSafeZone(level, player.position())
					&& CometTrace.permitted(level, player, center);
		}

		void finish() {
			if (player.level() == level && !player.isRemoved()) OrbitCue.send(player, rite, center, dark, -1);
		}

		void release(boolean eject) {
			if (eject) pulse(Mode.EJECT, center, OrbitMotion.PULL_RADIUS);
			else pulse(Mode.CRUSH, center, OrbitMotion.CRUSH_RADIUS);
			PowerFx.sound(level, center, eject ? PowersSounds.RIFT_CLOSE : PowersSounds.BOSS_IMPACT_RING, 2.4f, .73f);
			PowerFx.ring(level, center, eject ? 8 : 4, dark ? 0x101014 : 0x89e7ff, 48, 0);
			finish();
		}

		void volley() {
			for (int i = 0; i < OrbitMotion.COUNT; i++) {
				if ((finished & (1 << i)) != 0 || age <= OrbitMotion.launchTick(i)) continue;
				Vec3 from = OrbitMotion.comet(center, i, age - 1);
				Vec3 to = OrbitMotion.comet(center, i, age);
				var hit = CometTrace.trace(level, player, from, to, 18f);
				if (hit == null && age < OrbitMotion.impactTick(i)) continue;
				finished |= 1 << i;
				Vec3 point = hit == null ? to : hit.point();
				if (hit != null) OrbitCue.send(player, rite, point, dark, -2 - i);
				if ((hit != null && hit.stopped()) || !CometTrace.permitted(level, player, point)) continue;
				pulse(Mode.STRIKE, point, OrbitMotion.COMET_RADIUS);
				PowerFx.sound(level, point, SoundEvents.GENERIC_EXPLODE.value(), 1.8f, .62f + i * .13f);
				PowerFx.sound(level, point, PowersSounds.CRYSTAL_RESONATE, 1.5f, .73f + i * .16f);
				PowerFx.burst(level, point, dark ? PowersParticles.ECLIPSE : PowersParticles.SPARK, 14, .55, .18);
				PowerFx.ring(level, point.add(0, .12, 0), OrbitMotion.COMET_RADIUS, dark ? 0x0c0d10 : 0xffd891, 36, age);
			}
		}

		void pulse(Mode mode, Vec3 origin, double radius) {
			int count = 0;
			var nearby = BoundedEntityCandidates.living(level, AABB.ofSize(origin, radius * 2, radius * 2, radius * 2),
					64, t -> t.isAlive() && t != player && (mode == Mode.STRIKE || ordinary(t)),
					Comparator.comparingDouble(t -> t.distanceToSqr(origin)));
			for (var t : nearby) {
				if (!MagicUseGate.ongoingAllowed(player) || player.level() != level) return;
				Vec3 point = t.getBoundingBox().getCenter();
				Vec3 radial = point.subtract(origin);
				if (radial.lengthSqr() > radius * radius || !CometTrace.loaded(level, origin, point)
						|| !CombatImpact.allowed(player, t) || !visible(origin, point, t)) continue;
				if (++count > 20) break;
				if (mode == Mode.STRIKE || mode == Mode.CRUSH) {
					double falloff = 1 - .58 * radial.length() / radius;
					if (!t.hurtServer(level, PowerDamage.source(player),
							(float) ((mode == Mode.STRIKE ? 18 : 36) * falloff)) || !t.isAlive()) continue;
				}
				if (mode == Mode.CRUSH || !ordinary(t)
						|| ForcefieldAbility.wardOwner(t, level.getServer().getTickCount()) != null
						|| SpellFieldManager.blocksForcedMovement(level, t, player.getUUID())
						|| !PowerProtection.mayForceMove(player, t)) continue;
				Vec3 motion = force(mode, radial, t);
				if (!CometTrace.loaded(level, point, point.add(motion))
						|| !level.noBlockCollision(t, t.getBoundingBox().move(motion))) continue;
				t.setDeltaMovement(motion);
				t.syncVelocity = true;
				if (mode == Mode.PULL) t.resetFallDistance();
			}
		}

		boolean visible(Vec3 from, Vec3 to, LivingEntity target) {
			return SpellFieldManager.firstHarmfulRayIntercept(level, player.getUUID(), from, to).isEmpty()
					&& level.clip(new ClipContext(from.lerp(to, .01), to, ClipContext.Block.COLLIDER,
							ClipContext.Fluid.NONE, target)).getType() == HitResult.Type.MISS;
		}

		Vec3 force(Mode mode, Vec3 radial, LivingEntity target) {
			Vec3 direction = radial.multiply(1, 0, 1).normalize();
			if (direction.lengthSqr() < .01) {
				double a = target.getId() * 2.399963229728653;
				direction = new Vec3(Math.cos(a), 0, Math.sin(a));
			}
			if (mode == Mode.EJECT) return direction.scale(2.45).add(0, 1.25, 0);
			if (mode == Mode.STRIKE) return direction.scale(.67).add(0, .49, 0);
			double distance = radial.horizontalDistance();
			double spin = dark ? -.28 : .28;
			return direction.scale(Math.clamp((1.1 - distance) * .23, -.93, .25))
					.add(-direction.z * spin, Math.clamp(.17 - radial.y * .22, -.4, .72), direction.x * spin);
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
		var well = WELLS.remove(id);
		if (well != null) well.finish();
		var choir = VOLLEYS.remove(id);
		if (choir != null) choir.finish();
	}

	public static void reset() {
		WELLS.clear();
		VOLLEYS.clear();
	}
}
