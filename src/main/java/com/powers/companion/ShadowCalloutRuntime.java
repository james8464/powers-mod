package com.powers.companion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Owner-keyed bounded callout state; observes only facts already held by the session. */
public final class ShadowCalloutRuntime {
	private static final Map<UUID, State> STATES = new HashMap<>();
	private static long criticalWarnings;
	private static long chatterCallouts;
	private static long privateCallouts;
	private static long globalCallouts;

	private static final class State {
		private final EnumMap<ShadowCalloutPolicy.Kind, Long> lastByKind =
				new EnumMap<>(ShadowCalloutPolicy.Kind.class);
		private long lastChatterAt = Long.MIN_VALUE / 4L;
		private boolean combatActive;
		private int observerCursor;
		private ShadowCalloutPolicy.Kind ongoing;
	}

	private ShadowCalloutRuntime() { }

	/** Warns active hosts only after the destination has passed travel checks. */
	public static void incomingTeleport(net.minecraft.server.level.ServerLevel level,
			net.minecraft.world.phys.Vec3 destination, LivingEntity traveller) {
		if (!(traveller instanceof ServerPlayer) || PrivateCompanionManager.activeSessionCount() == 0) return;
		for (ServerPlayer host : level.players()) {
			if (host != traveller && host.distanceToSqr(destination) <= 16 * 16) {
				alert(host, ShadowCalloutPolicy.Kind.ARRIVAL);
			}
		}
	}

	/** Warns the intended host even when consent prevents control. */
	public static void dreamAttempt(ServerPlayer host) {
		alert(host, ShadowCalloutPolicy.Kind.DREAM);
	}

	/** A blocked cast still exposes the intent, without spending the owner's guard. */
	public static void anchorAttempt(ServerPlayer host) {
		alert(host, ShadowCalloutPolicy.Kind.ANCHOR);
	}

	static void observe(ServerPlayer owner, ShadowCompanionEntity shadow, long tick,
			boolean combatActive) {
		State state = STATES.computeIfAbsent(owner.getUUID(), ignored -> new State());
		ShadowCalloutMode mode = ShadowCompanionStore.get(owner).preferredCalloutMode();
		ShadowCalloutPolicy.Kind critical = critical(owner, shadow);
		// A hunt already acknowledges the order and reports its own result, including lost targets.
		boolean directed = combatActive && shadow.followingAttackOrder();
		boolean transition = !directed && combatActive != state.combatActive;
		state.combatActive = combatActive && !directed;
		if (state.ongoing != critical && critical != null && emit(owner, state, mode, critical, tick)) {
			state.ongoing = critical;
			return;
		}
		if (critical == null) state.ongoing = null;
		// One private warning takes the place of the ordinary engagement chatter.
		if (combatActive && emit(owner, state, mode, ShadowCalloutPolicy.Kind.AMBUSH, tick, shadow)) return;
		if (critical == null && watched(owner, state)) {
			emit(owner, state, mode, ShadowCalloutPolicy.Kind.WATCHED, tick);
		}
		if (transition) emit(owner, state, mode, combatActive
				? ShadowCalloutPolicy.Kind.ENGAGE : ShadowCalloutPolicy.Kind.DISENGAGE, tick);
	}

	// Rotate through at most four players per scheduled update. No chunk or entity search.
	private static boolean watched(ServerPlayer owner, State state) {
		var players = ((net.minecraft.server.level.ServerLevel) owner.level()).players();
		for (int i = 0; i < Math.min(4, players.size()); i++) {
			state.observerCursor %= players.size();
			ServerPlayer other = players.get(state.observerCursor++);
			if (other == owner || !other.isAlive() || other.distanceToSqr(owner) > 24 * 24) continue;
			boolean spirit = com.powers.power.abilities.AstralProjectionAbility.isActive(other.getUUID());
			if (!spirit && (!other.isInvisible() || other.isSpectator())) continue;
			var direction = owner.getEyePosition().subtract(other.getEyePosition()).normalize();
			if (other.getLookAngle().dot(direction) >= 0.985 && other.hasLineOfSight(owner)) return true;
		}
		return false;
	}

	/** An awakened Shadow can still warn its owner after the blade, and its body, are gone. */
	static void purification(ServerPlayer owner, boolean blocked) {
		State state = STATES.computeIfAbsent(owner.getUUID(), ignored -> new State());
		emit(owner, state, ShadowCalloutMode.CRITICAL_ONLY, blocked
				? ShadowCalloutPolicy.Kind.PURIFICATION_BLOCKED : ShadowCalloutPolicy.Kind.PURIFICATION_EXPOSED,
				owner.level().getServer().getTickCount());
	}

	static void alert(ServerPlayer owner, ShadowCalloutPolicy.Kind kind) {
		var body = PrivateCompanionManager.body(owner.getUUID()).orElse(null);
		if (body == null || !body.isAlive() || body.level() != owner.level()
				|| !PrivateCompanionManager.eligible(owner)) return;
		State state = STATES.computeIfAbsent(owner.getUUID(), ignored -> new State());
		emit(owner, state, ShadowCompanionStore.get(owner).preferredCalloutMode(),
				kind, owner.level().getServer().getTickCount());
	}

	private static ShadowCalloutPolicy.Kind critical(ServerPlayer owner,
			ShadowCompanionEntity shadow) {
		if (owner.getMaxHealth() > 0.0F && owner.getHealth() / owner.getMaxHealth() <= 0.30F) {
			return ShadowCalloutPolicy.Kind.OWNER_DANGER;
		}
		LivingEntity attacker = owner.getLastAttacker();
		if (attacker != null && attacker.isAlive() && attacker.level() == owner.level()
				&& owner.tickCount - owner.getLastHurtByMobTimestamp() < 100 && attacker.distanceToSqr(owner) <= 8.0 * 8.0) {
			return ShadowCalloutPolicy.Kind.INTRUSION;
		}
		if (ShadowMagicState.actionsSuppressed(shadow)) return ShadowCalloutPolicy.Kind.SUPPRESSED;
		return null;
	}

	private static boolean emit(ServerPlayer owner, State state, ShadowCalloutMode mode,
			ShadowCalloutPolicy.Kind kind, long tick) {
		return emit(owner, state, mode, kind, tick, null);
	}

	private static boolean emit(ServerPlayer owner, State state, ShadowCalloutMode mode,
			ShadowCalloutPolicy.Kind kind, long tick, ShadowCompanionEntity observer) {
		long previous = state.lastByKind.getOrDefault(kind, Long.MIN_VALUE / 4L);
		if (!ShadowCalloutPolicy.shouldEmit(kind, mode, tick, previous, state.lastChatterAt)) {
			return false;
		}
		String ambush = observer == null ? null : ShadowAmbush.warning(owner, observer);
		if (kind == ShadowCalloutPolicy.Kind.AMBUSH && ambush == null) return false;
		state.lastByKind.put(kind, tick);
		if (kind.critical()) criticalWarnings++;
		else {
			state.lastChatterAt = tick;
			chatterCallouts++;
		}
		if (kind.privateOnly()) {
			privateCallouts++;
			String line = ShadowCalloutPolicy.spoken(kind);
			ShadowCompanionMessaging.replyPrivate(owner, ambush == null ? line : ambush + " " + line);
			owner.sendSystemMessage(net.minecraft.network.chat.Component.literal(
					ambush == null ? ShadowCalloutPolicy.visual(kind) : ambush)
					.withStyle(net.minecraft.ChatFormatting.RED), true);
			return true;
		}
		if (PrivateCompanionManager.isRevealed(owner.getUUID())) globalCallouts++;
		else privateCallouts++;
		String voice = ShadowCalloutPolicy.spoken(kind);
		if (!PrivateCompanionManager.isRevealed(owner.getUUID())) {
			var shadow = PrivateCompanionManager.body(owner.getUUID()).orElse(null);
			var target = shadow == null ? null : shadow.getTarget();
			if (kind == ShadowCalloutPolicy.Kind.OWNER_DANGER) {
				if (owner.isOnFire()) voice = "You’re burning. Get to water, now.";
				else if (owner.getAirSupply() < 60) voice = "Up. You’re running out of air.";
				else if (com.powers.power.state.MagicShieldManager.global().active(owner.getUUID(), tick))
					voice = "You’ve got a ward. Use the time to heal.";
			} else if (kind == ShadowCalloutPolicy.Kind.ENGAGE && target != null && shadow.hasLineOfSight(target)
					&& ShadowSenses.observable(owner, target)) {
				voice = "I’ve got the " + ShadowScene.label(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
						.getKey(target.getType())).replace('_', ' ') + ". " + ShadowSenses.bearing(shadow, target.position());
			}
		}
		ShadowCompanionMessaging.callout(owner, voice,
				ShadowCalloutPolicy.visual(kind), kind.critical());
		return true;
	}

	static void bodyGone(UUID owner) {
		State state = STATES.get(owner);
		if (state == null) return;
		state.ongoing = null;
		state.combatActive = false;
		state.lastByKind.keySet().removeIf(kind -> !kind.purification());
		if (state.lastByKind.isEmpty()) STATES.remove(owner);
	}

	static void clearOwner(UUID owner) { STATES.remove(owner); }

	record Diagnostics(long criticalWarnings, long chatterCallouts,
			long privateCallouts, long globalCallouts) { }

	static Diagnostics diagnostics() {
		return new Diagnostics(criticalWarnings, chatterCallouts, privateCallouts, globalCallouts);
	}

	static void clear() {
		STATES.clear();
		criticalWarnings = 0L;
		chatterCallouts = 0L;
		privateCallouts = 0L;
		globalCallouts = 0L;
	}
}
