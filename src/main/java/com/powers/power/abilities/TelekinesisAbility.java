package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.PowersItems;
import com.powers.PowersSounds;
import com.powers.companion.ShadowGuard;
import com.powers.fx.CastPalette;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.SwordWatch;
import com.powers.spell.SpellFieldManager;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lift one target along the look ray, or catch an approaching volley in empty air. */
public final class TelekinesisAbility extends Ability {
	private static final Identifier ID = PowersMod.id("telekinesis");
	private static final int MAX_GRIPS = 64;
	private static final int MAX_SHOTS = 8;
	private static final int CATCH_RADIUS = 7;
	private static final Map<UUID, Grip> ACTIVE = new HashMap<>();
	private static final Map<UUID, UUID> HELD = new HashMap<>();

	private record Shot(Projectile entity, Entity shooter, double speed) { }

	private record Grip(ServerLevel level, CastSource source, boolean borrowed, int color,
			double strength, double range, int end, LivingEntity target, UUID paid, List<Shot> shots) {
		boolean valid(ServerPlayer owner, int tick) {
			return tick < end && MagicUseGate.ongoingAllowed(owner) && owner.level() == level
					&& !owner.isSpectator() && !owner.isSleeping()
					&& borrowed == VesselPossessionAbility.isControlledPlayer(owner.getUUID())
					&& ServerCastLifecycle.mayContinue(owner, source, ID)
					&& !PowerProtection.isSafeZone(level, owner.position())
					&& (target == null || (available(owner, target) && owner.distanceToSqr(target) <= range * range
					&& PowerProtection.mayContinueForceMove(owner, target, paid)
					&& ControlResistance.outcome(target) == ControlResistance.Outcome.FULL
					&& visible(owner, target.getBoundingBox().getCenter())));
		}
	}

	public TelekinesisAbility() {
		super(ID, Component.translatable("ability.powers.telekinesis"), 120, false);
	}

	/** Release is always free, even while recovery from the initial seizure is running. */
	@Override
	public boolean isSelectionAction(ServerPlayer player) {
		// A second press during Last Bell must never roll back the volley already in flight.
		return player != null && (ACTIVE.containsKey(player.getUUID()) || LastBell.ringing(player));
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		ServerLevel level = player.level();
		int now = level.getServer().getTickCount();
		UUID owner = player.getUUID();
		Grip active = ACTIVE.remove(owner);
		if (active != null) {
			ServerPlayer thrower = !player.isShiftKeyDown() && active.valid(player, now) ? player : null;
			boolean held = active.target != null || !active.shots.isEmpty();
			release(active, thrower);
			if (held && thrower != null) {
				PowerFx.sound(level, player.getEyePosition(), PowersSounds.GRIP_RELEASE, .78F, 1F);
			}
			return true;
		}
		// An existing grip owns its release, even if Orange was equipped after the catch.
		if (LastBell.ringing(player) || player.isShiftKeyDown() && player.getOffhandItem().is(PowersItems.ORANGE_CRYSTAL)
				&& data.realmMemories().contains(SwordWatch.COMPLETE)) return LastBell.ring(player);
		if (ACTIVE.size() >= MAX_GRIPS || player.isSpectator()
				|| PowerProtection.isSafeZone(level, player.position())) return false;
		double range = Math.min(32, scaledRange(player, 18));
		double strength = Math.min(1.35, scaling(player).potencyMultiplier());
		LivingEntity target = PowerTargeting.findLivingTarget(player, range);
		UUID paid = null;
		if (target != null) {
			if (HELD.containsKey(target.getUUID()) || !available(player, target)
					|| !visible(player, target.getBoundingBox().getCenter())
					|| !PowerProtection.mayForceMove(player, target)
					|| ShadowGuard.intercept(player, target, ShadowGuard.Threat.GRIP)) return false;
			// Large bosses take the resisted impulse once. They cannot be pinned in a loop.
			var resistance = ControlResistance.outcome(target);
			if (resistance == ControlResistance.Outcome.RESISTED) {
				Vec3 impulse = TelekinesisRules.outwardFling(player.position(), target.position(),
						2.2 * strength, .7 * strength);
				impulse = ControlResistance.adjustImpulse(impulse, resistance);
				if (!PowerProtection.maySteer(player, target, target.position().add(impulse))) return false;
				target.setDeltaMovement(impulse);
				target.syncVelocity = true;
				return true;
			}
			paid = PowerProtection.paidMovementOverride(player, target);
		}
		int duration = target == null ? 100 : target instanceof ServerPlayer ? 60 : Math.min(200, scaledDuration(player, 120));
		var grip = new Grip(level, CastScalingContext.currentSource(), VesselCombat.castingAs(player),
				CastPalette.corrupted() ? CastPalette.INK : 0xE54747, strength, range, now + duration,
				target, paid, new ArrayList<>());
		if (target != null) {
			if (!steer(player, grip)) return false;
			HELD.put(target.getUUID(), owner);
		} else {
			catchShots(player, grip);
		}
		ACTIVE.put(owner, grip);
		player.sendSystemMessage(Component.translatable(target == null ? "ability.powers.telekinesis.catch"
				: "ability.powers.telekinesis.hold"), true);
		PowerFx.sound(level, player.getEyePosition(), PowersSounds.GRIP, .85F, target == null ? 1.21F : 1F);
		return true;
	}

	/** Suppress projectile simulation only while this exact missile is in a live grip. */
	public static boolean suspended(Projectile shot) {
		return !HELD.isEmpty() && HELD.containsKey(shot.getUUID()) || LastBell.suspended(shot);
	}

	public static void tickAll(MinecraftServer server) {
		LastBell.tick(server);
		if (ACTIVE.isEmpty()) return;
		int now = server.getTickCount();
		var iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			var entry = iterator.next();
			var owner = server.getPlayerList().getPlayer(entry.getKey());
			Grip grip = entry.getValue();
			if (!grip.valid(owner, now) || grip.target != null && !steer(owner, grip)) {
				iterator.remove();
				release(grip, null);
				if (owner != null && !owner.isRemoved()) PowersPackets.syncTo(owner);
				continue;
			}
			if (grip.target == null) {
				grip.shots.removeIf(shot -> {
					if (shot.entity.getOwner() != shot.shooter || !canRedirect(owner, shot.entity)
							|| owner.distanceToSqr(shot.entity) >= 144) {
						releaseShot(shot, null, null);
						return true;
					}
					// Correct client prediction without writing a persistent NoGravity flag on chunk unload.
					if (now % 3 == 0) {
						shot.entity.setDeltaMovement(Vec3.ZERO);
						shot.entity.syncVelocity = true;
						shot.entity.syncPosition = true;
					}
					return false;
				});
				catchShots(owner, grip);
			}
			if (now % 4 == 0) {
				if (grip.target != null) cue(grip, grip.target);
				else if (grip.shots.isEmpty()) cue(grip, owner);
				else for (Shot shot : grip.shots) cue(grip, shot.entity);
			}
		}
	}

	private static void cue(Grip grip, Entity entity) {
		PowerFx.clarityBurst(grip.level, entity.getBoundingBox().getCenter(),
				PowerFx.dust(grip.color, .87f), entity instanceof Projectile ? 2 : 5,
				Math.max(.1, entity.getBbWidth() * .47), .018);
	}

	private static boolean available(ServerPlayer owner, LivingEntity target) {
		return target.level() == owner.level() && target.isAlive() && !target.isRemoved() && target != owner
				&& !target.isSpectator() && target.isPushable() && !target.isPassenger() && !target.isVehicle()
				&& !AmethystDampening.isDampened(target) && !BodyProxyManager.isProxy(target)
				&& !EntityFreezeController.isFrozen(target) && !VesselPossessionAbility.isControlledPlayer(target.getUUID())
				&& !SpellFieldManager.blocksForcedMovement(owner.level(), target, owner.getUUID())
				&& ForcefieldAbility.wardOwner(target, owner.level().getServer().getTickCount()) == null;
	}

	static boolean visible(ServerPlayer owner, Vec3 to) {
		Vec3 from = owner.getEyePosition();
		return owner.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS
				&& SpellFieldManager.firstHarmfulRayIntercept(owner.level(), owner.getUUID(), from, to).isEmpty();
	}

	private static boolean steer(ServerPlayer owner, Grip grip) {
		LivingEntity body = grip.target;
		double reach = owner.isShiftKeyDown() ? 3 : owner.isSprinting() ? 10 : 5.5;
		Vec3 goal = PowerTargeting.blockRay(owner, reach).getLocation()
				.subtract(owner.getLookAngle().scale(Math.max(.45, body.getBbWidth() * .55)));
		Vec3 motion = TelekinesisRules.pull(body.getBoundingBox().getCenter(), goal);
		Vec3 next = body.position().add(motion);
		if (!LoadedChunks.contains(grip.level, BlockPos.containing(next))
				|| !PowerProtection.maySteer(owner, body, next)) return false;
		// Let vanilla sweep the hitbox rather than teleporting bodies through walls or ceilings.
		body.setDeltaMovement(motion);
		body.resetFallDistance();
		body.syncVelocity = true;
		return true;
	}

	private static void catchShots(ServerPlayer owner, Grip grip) {
		if (grip.shots.size() == MAX_SHOTS) return;
		var bounds = owner.getBoundingBox().inflate(CATCH_RADIUS);
		for (var shot : BoundedEntityCandidates.ofClass(grip.level, Projectile.class, bounds, 48, candidate ->
				!suspended(candidate) && candidate.getOwner() != owner
						&& candidate.getDeltaMovement().dot(owner.getEyePosition().subtract(candidate.position())) > .01)) {
			if (!canRedirect(owner, shot) || !visible(owner, shot.position())) continue;
			grip.shots.add(new Shot(shot, shot.getOwner(), shot.getDeltaMovement().length()));
			HELD.put(shot.getUUID(), owner.getUUID());
			shot.setDeltaMovement(Vec3.ZERO);
			shot.syncVelocity = true;
			cue(grip, shot);
			if (grip.shots.size() >= MAX_SHOTS) break;
		}
	}

	static boolean canRedirect(ServerPlayer owner, Projectile shot) {
		return shot.level() == owner.level() && ProjectileControl.eligible(shot)
				&& !EntityFreezeController.isFrozen(shot) && !PowerProtection.isSafeZone(owner.level(), shot.position())
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.MOVEMENT,
						owner.level(), shot.blockPosition(), owner.getUUID(), shot.getUUID()));
	}

	private static void release(Grip grip, ServerPlayer thrower) {
		LivingEntity body = grip.target;
		if (body != null) {
			HELD.remove(body.getUUID());
			if (body.level() == grip.level && body.isAlive() && !body.isRemoved()
					&& !EntityFreezeController.neutralizeReleaseMotion(body)) {
				Vec3 impulse = thrower == null ? Vec3.ZERO :
						thrower.getLookAngle().scale(2.05 * grip.strength).add(0, .22, 0);
				if (thrower != null && !PowerProtection.maySteer(thrower, body, body.position().add(impulse))) {
					impulse = Vec3.ZERO;
				}
				body.setDeltaMovement(impulse);
				body.syncVelocity = true;
				body.resetFallDistance();
			}
		}
		if (grip.shots.isEmpty()) return;
		Vec3 aim = thrower != null ? PowerTargeting.raycast(thrower, grip.range).getLocation() : null;
		for (Shot shot : grip.shots) releaseShot(shot, thrower, aim);
	}

	private static void releaseShot(Shot held, ServerPlayer thrower, Vec3 aim) {
		Projectile shot = held.entity;
		HELD.remove(shot.getUUID());
		// Another deflection or a mod may have claimed the shot while it was held.
		if (shot.getOwner() != held.shooter || !ProjectileControl.available(shot)) return;
		Vec3 launch = new Vec3(0, -.12, 0);
		if (thrower != null && thrower.distanceToSqr(shot) < 144
				&& canRedirect(thrower, shot) && visible(thrower, shot.position())
				&& PowerEntityState.tryReflect(shot, 1)) {
			Vec3 direction = aim.subtract(shot.position());
			if (direction.lengthSqr() < .25) direction = thrower.getLookAngle();
			ProjectileControl.transferOwner(shot, thrower);
			launch = direction.normalize().scale(Math.clamp(held.speed, 1.8, 3.5));
		}
		shot.setDeltaMovement(launch);
		shot.syncPosition = true;
		shot.syncVelocity = true;
	}

	public static void clear(UUID owner) {
		LastBell.clear(owner);
		var grip = ACTIVE.remove(owner);
		if (grip != null) release(grip, null);
	}

	public static void clearAll() {
		LastBell.clearAll();
		ACTIVE.values().forEach(grip -> release(grip, null));
		ACTIVE.clear();
		HELD.clear();
	}
}
