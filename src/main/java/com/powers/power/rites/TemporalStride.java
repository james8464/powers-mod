package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.PowersParticles;
import com.powers.fx.PowerFx;
import com.powers.mind.BodyProxyManager;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.abilities.TelekinesisAbility;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** A moving shutter of still time, never a change to the server tick rate. */
final class TemporalStride {
	private static final Identifier SPEED = PowersMod.id("stillstride");
	private static final int LIMIT = 32;
	private static final int RADIUS = 15;
	private static int runners;
	private final Map<UUID, Entity> held = new HashMap<>();
	private final ServerPlayer owner;
	private final boolean dark;
	private Vec3 previous;
	private int age;

	static boolean suspended(Entity entity) {
		return runners != 0 && (entity instanceof Mob || entity instanceof Projectile)
				&& !entity.isVehicle() && entity.isAlive() && EntityFreezeController.isFrozen(entity);
	}

	static TemporalStride start(ServerPlayer player, boolean dark) {
		var movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movement == null || movement.hasModifier(SPEED) || player.isPassenger()) return null;
		movement.addTransientModifier(new AttributeModifier(SPEED, 3.2, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		return new TemporalStride(player, dark);
	}

	private TemporalStride(ServerPlayer player, boolean dark) {
		this.owner = player;
		this.dark = dark;
		previous = player.position();
		runners++;
		PowerFx.eventRune(player.level(), previous, 5, TemporalRites.tint(dark), 56, 0);
		PowerFx.sound(player.level(), previous, SoundEvents.BREEZE_SHOOT, 0.85F, 0.65F);
		TemporalRites.note(player, "Stillstride · 10s · Cast again to release time.");
		scan();
	}

	boolean tick() {
		if (++age >= 200 || owner.isPassenger()) return false;
		var level = owner.level();
		if (age % 2 == 0) {
			scan();
			Vec3 now = owner.position();
			double distance = now.distanceToSqr(previous);
			if (distance > 0.05 && distance < 100) {
				Vec3 side = now.subtract(previous).cross(new Vec3(0, 1, 0)).normalize().scale(0.34);
				for (int i : new int[] {-1, 1}) {
					Vec3 offset = side.scale(i).add(0, i == 1 ? 1.13 : 0.34, 0);
					PowerFx.beam(level, previous.add(offset), now.add(offset),
							PowerFx.dust(dark ? 0x101014 : i == 1 ? 0x63E6FF : 0xFFE4AC, 0.85f), 9);
				}
				if (age % 6 == 0) {
					PowerFx.burst(level, previous.add(0, 0.7, 0),
							dark ? PowersParticles.ECLIPSE : PowersParticles.RIBBON, 4, 0.33, 0.04);
				}
			}
			previous = now;
		}
		if (age % 12 == 0) {
			PowerFx.ring(level, owner.position().add(0, 0.08, 0), RADIUS, TemporalRites.tint(dark), 42, -age * 0.05);
		}
		return true;
	}

	private boolean eligible(Mob mob) {
		var level = owner.level();
		return mob.isAlive() && !mob.isPassenger() && !mob.isVehicle() && mob.distanceToSqr(owner) <= RADIUS * RADIUS
				&& !BodyProxyManager.isProxy(mob) && ControlResistance.outcome(mob) == ControlResistance.Outcome.FULL
				&& !MagicShieldManager.global().active(mob.getUUID(), level.getServer().getTickCount())
				&& !AmethystDampening.isDampened(mob)
				&& !SpellFieldManager.blocksForcedMovement(level, mob, owner.getUUID())
				&& PowerProtection.mayForceMove(owner, mob);
	}

	private void scan() {
		var level = owner.level();
		var area = owner.getBoundingBox().inflate(RADIUS);
		Set<UUID> found = new HashSet<>();
		for (var shot : BoundedEntityCandidates.ofClass(level, Projectile.class, area, LIMIT,
				p -> p.getOwner() != owner && ProjectileControl.eligible(p) && !TelekinesisAbility.suspended(p)
						&& p.distanceToSqr(owner) <= RADIUS * RADIUS && !PowerProtection.isSafeZone(level, p.position()))) {
			freeze(shot, found);
		}
		if (found.size() < LIMIT) {
			for (var mob : BoundedEntityCandidates.ofClass(level, Mob.class, area, LIMIT, this::eligible)) {
				if (found.size() >= LIMIT) break;
				freeze(mob, found);
			}
		}
		if (held.size() != found.size()) {
			var departed = new HashSet<>(held.keySet());
			departed.removeAll(found);
			thaw(departed);
		}
	}

	private void freeze(Entity entity, Set<UUID> found) {
		UUID id = entity.getUUID();
		if (held.get(id) != null && held.get(id) != entity) thaw(Set.of(id));
		if (!held.containsKey(id)) {
			EntityFreezeController.claim(entity, owner.getUUID());
			if (found.size() < 4) {
				PowerFx.ring(owner.level(), entity.position().add(0, 0.3, 0),
						Math.min(2.0, entity.getBbWidth() + 0.4), TemporalRites.tint(dark), 16, age);
			}
			held.put(id, entity);
			entity.syncVelocity = true;
		}
		found.add(id);
		entity.setDeltaMovement(Vec3.ZERO);
		if (age % 12 == 0 && found.size() <= 5 && !entity.isInvisible()) {
			double phase = age * .04 + entity.getId();
			Vec3 pivot = entity.getBoundingBox().getCenter();
			Vec3 side = new Vec3(Math.cos(phase), .25, Math.sin(phase)).scale(entity.getBbWidth() * .8 + .28);
			PowerFx.beam(owner.level(), pivot.subtract(side), pivot.add(side),
					PowerFx.dust(dark ? 0x0D0D0D : 0x80F8FF, .57f), 6);
		}
		if (entity instanceof Projectile && age % 4 == 0) {
			// Correct client prediction without writing a persistent no-gravity flag.
			entity.syncVelocity = true;
			entity.syncPosition = true;
		}
	}

	private void thaw(Set<UUID> ids) {
		if (ids.isEmpty()) return;
		EntityFreezeController.release(owner.getUUID(), ids);
		for (UUID id : ids) {
			Entity entity = held.remove(id);
			if (entity != null && !entity.isRemoved() && !EntityFreezeController.isFrozen(entity)) {
				entity.syncVelocity = true;
				entity.syncPosition = true;
			}
		}
	}

	void close() {
		runners--;
		thaw(Set.copyOf(held.keySet()));
		var movement = owner.getAttribute(Attributes.MOVEMENT_SPEED);
		if (movement != null) movement.removeModifier(SPEED);
		if (owner.isAlive() && !owner.isRemoved()) {
			PowerFx.sound(owner.level(), owner.position(), SoundEvents.BREEZE_SHOOT, 0.58f, 1.75f);
			PowerFx.eventSpiral(owner.level(), owner.position(), 1.2, 2.2, TemporalRites.tint(dark), 32, 0);
		}
	}
}
