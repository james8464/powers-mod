package com.powers.power.abilities;

import com.powers.companion.ShadowCalloutRuntime;
import com.powers.companion.ShadowGuard;
import com.powers.fx.CastPalette;
import com.powers.PowersMod;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionFeedback;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.util.PowerMessages;
import com.powers.network.VesselControlPackets;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Vessel Possession controls a consenting player or suitable mob for a
 * bounded interval while the caster's vulnerable body remains behind.
 */
public class VesselPossessionAbility extends Ability {
	private static final net.minecraft.resources.Identifier POWER_ID = PowersMod.id("vessel_possession");
	// A finite ten-second lease prevents abandoned control ownership.
	private static final int POSSESS_TICKS = 200;
	private record Possession(UUID sessionId, ServerPlayer owner, LivingEntity target,
			boolean targetOriginallyNoAi, PossessionRules.SessionKind kind,
			CastSource castSource, boolean dark, long endsAt,
			UUID overrideRecipient, VesselCombat.State combat, VesselStrain strain) {}
	// one possession per owner uuid, cleaned up on disconnect and server stop so it can't leak
	private static final Map<UUID, Possession> POSSESSING = new ConcurrentHashMap<>();
	// Index by host for input suppression, damage checks and emergency returns.
	private static final Map<UUID, Possession> HOSTS = new ConcurrentHashMap<>();

	public VesselPossessionAbility() {
		super(POWER_ID,
				Component.translatable("ability.powers.vessel_possession"),
				600, false);
	}

	@Override
	public boolean activate(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		// already possessing someone - a second cast would strand the first target's camera
		if (POSSESSING.containsKey(player.getUUID())) return false;

		LivingEntity target = PowerTargeting.findLivingTarget(player, scaledRange(player, 32.0));
		PossessionRules.TargetKind targetKind = target instanceof ServerPlayer
				? PossessionRules.TargetKind.PLAYER
				: target instanceof Mob ? PossessionRules.TargetKind.MOB : PossessionRules.TargetKind.OTHER;
		if (target == null || !PossessionRules.isSuitable(targetKind, target == player,
				target.isAlive(), target.isRemoved(), BodyProxyManager.isProxy(target))) {
			com.powers.knowledge.MagicAttemptReporter.failure(player, "vessel_possession",
					com.powers.knowledge.MagicFailureReason.NO_TARGET);
			PowerMessages.send(player, "ability.powers.no_living_target", 4);
			return false;
		}
		// Amethyst and consent remain player-only protections; mobs are still
		// subject to safe zones through the entity overload below.
		if (AmethystDampening.isDampened(target)) {
			if (target instanceof ServerPlayer host) ShadowCalloutRuntime.dreamAttempt(host);
			com.powers.knowledge.MagicAttemptReporter.failure(player, "vessel_possession",
					com.powers.knowledge.MagicFailureReason.AMETHYST);
			PowerMessages.send(player, "amethyst.powers.target_protected", 4);
			return false;
		}
		if (!rankAllowsControl(player, target, PossessionRules.SessionKind.POSSESSION)) {
			if (target instanceof ServerPlayer host) ShadowCalloutRuntime.dreamAttempt(host);
			com.powers.knowledge.MagicAttemptReporter.failure(player, "vessel_possession",
					com.powers.knowledge.MagicFailureReason.RANK_LOCK,
					java.util.Map.of("current_rank", (long) SkillSystem.effectiveLevel(player),
							"required_rank", target instanceof ServerPlayer targetPlayer
									? (long) SkillSystem.effectiveLevel(targetPlayer) + 1L : 0L));
			PowerMessages.overlay(player, Component.translatable("ability.powers.possession_higher_rank"));
			return false;
		}
		return beginControlledSession(player, target, scaledDuration(player, POSSESS_TICKS),
				PossessionRules.SessionKind.POSSESSION, CastScalingContext.currentSource());
	}

	/** Starts the Blue Crystal's bounded full-control Dreamwalking session. */
	public static boolean beginDreamwalk(ServerPlayer player, LivingEntity target,
			int durationTicks, CastSource castSource) {
		return beginControlledSession(player, target, durationTicks,
				PossessionRules.SessionKind.DREAMWALK, castSource);
	}

	private static boolean beginControlledSession(ServerPlayer player, LivingEntity target,
			int durationTicks, PossessionRules.SessionKind kind, CastSource castSource) {
		if (player == null || target == null || kind == null || castSource == null
				|| player.isSpectator() || target.isSpectator() || !player.isAlive() || player.isRemoved()
				|| HOSTS.containsKey(target.getUUID()) || POSSESSING.containsKey(player.getUUID())) return false;
		PossessionRules.TargetKind targetKind = target instanceof ServerPlayer
				? PossessionRules.TargetKind.PLAYER
				: target instanceof Mob ? PossessionRules.TargetKind.MOB : PossessionRules.TargetKind.OTHER;
		if (!PossessionRules.isSuitable(targetKind, target == player, target.isAlive(),
				target.isRemoved(), BodyProxyManager.isProxy(target))
				|| AmethystDampening.isDampened(target)
				|| !rankAllowsControl(player, target, kind)) return false;
		if (!mayControl(player, target, kind)) {
			if (target instanceof ServerPlayer host) ShadowCalloutRuntime.dreamAttempt(host);
			com.powers.knowledge.MagicAttemptReporter.failure(player, kind == PossessionRules.SessionKind.DREAMWALK ? "dreamwalking" : "vessel_possession",
					target instanceof ServerPlayer
							? com.powers.knowledge.MagicFailureReason.CONSENT
							: com.powers.knowledge.MagicFailureReason.SAFE_ZONE);
			if (target instanceof ServerPlayer targetPlayer) {
				PowerMessages.sendImportant(player, "powers.packet.consent_denied", 1,
						targetPlayer.getName().getString());
			}
			return false;
		}

		ServerLevel sourceLevel = (ServerLevel) player.level();
		ServerLevel targetLevel = (ServerLevel) target.level();
		boolean crossDimension = sourceLevel != targetLevel;
		if (crossDimension && (!PossessionRules.allowsCrossDimension(kind)
				|| !SafeDestinationResolver.validatePreload(player, targetLevel,
						target.position(), TravelKind.PROJECTION).allowed()
				|| !SafeDestinationResolver.validate(player, targetLevel,
						target.position(), TravelKind.PROJECTION).allowed())) return false;

		UUID sessionId = UUID.randomUUID();
		Vec3 bodyPosition = player.position();
		MindSessionManager.Kind sessionKind = kind == PossessionRules.SessionKind.DREAMWALK
				? MindSessionManager.Kind.DREAMWALK : MindSessionManager.Kind.POSSESSION;
		if (ShadowGuard.intercept(player, target, kind == PossessionRules.SessionKind.DREAMWALK
				? ShadowGuard.Threat.DREAMWALK : ShadowGuard.Threat.POSSESSION)) return false;
		MindSessionManager.Admission admission = MindSessionManager.acquire(sessionId, sessionKind,
				player.getUUID(), java.util.List.of(
						new MindSessionManager.Participant(player.getUUID(), MindSessionManager.Role.OWNER),
						new MindSessionManager.Participant(target.getUUID(), target instanceof com.powers.companion.ShadowCompanionEntity
								? MindSessionManager.Role.SHADOW : MindSessionManager.Role.HOST)));
		if (!admission.accepted()) {
			MindSessionFeedback.refuse(player, kind == PossessionRules.SessionKind.DREAMWALK
					? "dreamwalking" : "vessel_possession", sessionKind, admission,
					java.util.List.of(player, target));
			return false;
		}
		BodyProxyKind bodyKind = kind == PossessionRules.SessionKind.DREAMWALK
				? BodyProxyKind.DREAMWALK : BodyProxyKind.POSSESSION;
		if (!BodyProxyManager.startAttached(player, bodyKind, sessionId, true)) {
			MindSessionManager.release(sessionId);
			return false;
		}
		if (crossDimension) {
			player.teleport(new TeleportTransition(targetLevel, target.position(), Vec3.ZERO,
					target.getYRot(), target.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND));
			if (player.level() != targetLevel) {
				MindSessionManager.release(sessionId);
				BodyProxyManager.returnToBody(player);
				return false;
			}
		}

		MinecraftServer server = targetLevel.getServer();
		boolean targetOriginallyNoAi = target instanceof Mob mob && mob.isNoAi();
		if (target instanceof Mob mob) mob.setNoAi(true);
		long now = server.getTickCount();
		Possession possession = new Possession(sessionId, player, target,
				targetOriginallyNoAi, kind, castSource, CastPalette.corrupted(),
				now + ControlResistance.adjustDuration(
						PossessionRules.durationTicks(durationTicks), ControlResistance.outcome(target)),
				PowerProtection.paidControlOverride(player, target, kind == PossessionRules.SessionKind.DREAMWALK),
				new VesselCombat.State(target), new VesselStrain(now));
		POSSESSING.put(player.getUUID(), possession);
		HOSTS.put(target.getUUID(), possession);
		player.setShiftKeyDown(false);
		player.setLastClientInput(net.minecraft.world.entity.player.Input.EMPTY);
		player.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
		player.setCamera(target);
		VesselControlPackets.sendState(player, sessionId, target);
		com.powers.fx.PowerFx.beam(targetLevel, player.getEyePosition(), target.getEyePosition(),
				com.powers.fx.PowerFx.dust(kind == PossessionRules.SessionKind.DREAMWALK
						? 0x7986CB : 0x393939, 0.9F), 14);
		com.powers.fx.PowerFx.clarityBurst(targetLevel, target.position().add(0, target.getBbHeight() * .16, 0),
				com.powers.PowersParticles.ECLIPSE, 14, Math.min(.32, target.getBbHeight() * .12), 0.01);
		com.powers.fx.PowerFx.sound(targetLevel, target.position(),
				com.powers.PowersSounds.SOUL_TETHER, .72F, kind == PossessionRules.SessionKind.DREAMWALK ? 1.16F : .84F);
		com.powers.fx.PowerFx.rune(sourceLevel, bodyPosition, 1.5, kind == PossessionRules.SessionKind.DREAMWALK ? 0x7986CB : 0x393939, 22, 0.0);
		com.powers.fx.PowerFx.rune(targetLevel, target.position(), 1.5, 0x8FE9FF, 22, Math.PI);
		return true;
	}

	public static void tickAll(MinecraftServer server) {
		long now = server.getTickCount();
		for (Possession possession : POSSESSING.values()) {
			ServerPlayer owner = possession.owner();
			LivingEntity host = possession.target();
			PossessionEndRules.Reason reason = check(possession, server, now);
			if (reason != PossessionEndRules.Reason.NONE) {
				end(possession, reason);
				continue;
			}
			VesselCombat.tick(host, possession.combat(), now);
			possession.strain().tick(owner, host, possession.sessionId(), now);
			// Fatal feedback can synchronously return the owner and remove the session.
			if (HOSTS.get(host.getUUID()) != possession) continue;
			if (now % 5 == 0 && host instanceof ServerPlayer controlled) {
				VesselControlPackets.syncLoadout(owner, controlled);
			}
			if (now % 20 == 0) {
				com.powers.fx.PowerFx.clash((ServerLevel) owner.level(), owner.getEyePosition(),
						host.getEyePosition(), possession.dark() ? CastPalette.DARK : 0xC27CFF,
						possession.dark() ? CastPalette.THORN : 0x8FE9FF);
			}
		}
	}

	private static PossessionEndRules.Reason check(Possession possession, MinecraftServer server, long now) {
		ServerPlayer owner = possession.owner();
		LivingEntity target = possession.target();
		if (target.isDeadOrDying() || target.getRemovalReason() == Entity.RemovalReason.KILLED)
			return PossessionEndRules.Reason.VESSEL_FATAL;
		if (!target.isAlive() || target.isRemoved() || target.isSpectator()
				|| target instanceof ServerPlayer player && server.getPlayerList().getPlayer(player.getUUID()) != player)
			return PossessionEndRules.Reason.TARGET_UNAVAILABLE;
		if (server.getPlayerList().getPlayer(owner.getUUID()) != owner
				|| owner.gameMode.getGameModeForPlayer() != net.minecraft.world.level.GameType.SPECTATOR
				|| !MagicUseGate.ongoingAllowed(owner) || owner.getCamera() != target)
			return PossessionEndRules.Reason.OWNER_INVALID;
		if (owner.level() != target.level()) return PossessionEndRules.Reason.LOCATION_INVALID;
		if (now >= possession.endsAt()) return PossessionEndRules.Reason.EXPIRED;
		if (!ServerCastLifecycle.mayContinue(owner, possession.castSource(), POWER_ID))
			return PossessionEndRules.Reason.SOURCE_LOST;
		if (MindSessionManager.activeFor(target.getUUID())
				.filter(s -> s.id().equals(possession.sessionId())).isEmpty()
				|| !BodyProxyManager.hasSession(owner, possession.kind() == PossessionRules.SessionKind.DREAMWALK
						? BodyProxyKind.DREAMWALK : BodyProxyKind.POSSESSION)
				|| AmethystDampening.isDampened(target) || !rankAllowsControl(owner, target, possession.kind())
				|| !PowerProtection.mayContinueControl(owner, target,
						possession.kind() == PossessionRules.SessionKind.DREAMWALK, possession.overrideRecipient()))
			return PossessionEndRules.Reason.PROTECTION_LOST;
		return PossessionEndRules.Reason.NONE;
	}

	/** Ends only sessions attached to this exact entity, even during a same-UUID reconnect. */
	public static void clear(ServerPlayer player) {
		Possession owned = POSSESSING.get(player.getUUID());
		if (owned != null && owned.owner() == player) end(owned, PossessionEndRules.Reason.OWNER_INVALID);
		Possession hosted = HOSTS.get(player.getUUID());
		if (hosted != null && hosted.target() == player) end(hosted, player.isDeadOrDying()
				? PossessionEndRules.Reason.VESSEL_FATAL : PossessionEndRules.Reason.TARGET_UNAVAILABLE);
	}

	/** Retires input and equipment when another path already returned the physical body. */
	public static void bodyReturned(UUID ownerId, UUID sessionId) {
		Possession p = POSSESSING.get(ownerId);
		if (p != null && p.sessionId().equals(sessionId)) detach(p);
	}

	private static boolean detach(Possession possession) {
		ServerPlayer owner = possession.owner();
		if (!POSSESSING.remove(owner.getUUID(), possession)) return false;
		HOSTS.remove(possession.target().getUUID(), possession);
		MindSessionManager.release(possession.sessionId());
		VesselCombat.end(possession.target(), possession.combat());
		if (possession.target() instanceof Mob mob) mob.setNoAi(possession.targetOriginallyNoAi());
		VesselControlPackets.clearState(owner);
		if (!owner.isRemoved()) owner.setCamera(null);
		return true;
	}

	private static void end(Possession possession, PossessionEndRules.Reason reason) {
		if (!detach(possession)) return;
		ServerPlayer owner = possession.owner();
		if (owner.isRemoved()) return;
		if (reason == PossessionEndRules.Reason.VESSEL_FATAL) {
			BodyProxyManager.returnAfterVesselDeath(owner);
		} else {
			BodyProxyManager.returnToBody(owner);
		}
	}

	/** True only for the remote player whose vanilla input must be suppressed. */
	public static boolean isControlledPlayer(UUID playerId) {
		Possession p = playerId == null ? null : HOSTS.get(playerId);
		return p != null && p.target() instanceof ServerPlayer;
	}

	public static UUID controllerId(UUID host) {
		Possession p = host == null ? null : HOSTS.get(host);
		return p == null ? null : p.owner().getUUID();
	}

	/** Authoritative controller for damage attribution and participant return. */
	public static ServerPlayer controllerOf(LivingEntity host) {
		Possession p = host == null ? null : HOSTS.get(host.getUUID());
		return p != null && p.target() == host ? p.owner() : null;
	}

	/** True only while the player owns a Blue Crystal control session. */
	public static boolean isDreamwalking(UUID playerId) {
		Possession possession = playerId == null ? null : POSSESSING.get(playerId);
		return possession != null && possession.kind() == PossessionRules.SessionKind.DREAMWALK;
	}

	/** Ends a Blue Crystal control session without disturbing ordinary possession. */
	public static boolean stopDreamwalking(ServerPlayer owner) {
		Possession possession = owner == null ? null : POSSESSING.get(owner.getUUID());
		if (possession == null || possession.owner() != owner
				|| possession.kind() != PossessionRules.SessionKind.DREAMWALK) return false;
		end(possession, PossessionEndRules.Reason.NONE);
		return true;
	}

	/** Ends any remote-control session when its authenticated owner requests an emergency return. */
	public static boolean releaseControlledSession(ServerPlayer owner) {
		Possession possession = owner == null ? null : POSSESSING.get(owner.getUUID());
		if (possession == null || possession.owner() != owner) return false;
		end(possession, PossessionEndRules.Reason.NONE);
		return true;
	}

	/** Applies one rate-limited input frame to the exact server-owned host. */
	public static void applyControl(ServerPlayer owner, VesselControlPackets.InputPayload input) {
		Possession possession = owner == null ? null : POSSESSING.get(owner.getUUID());
		if (possession == null || input == null || possession.owner() != owner
				|| !possession.sessionId().equals(input.sessionId())) return;
		MinecraftServer server = owner.level().getServer();
		PossessionEndRules.Reason reason = check(possession, server, server.getTickCount());
		if (reason != PossessionEndRules.Reason.NONE) {
			end(possession, reason);
			return;
		}
		LivingEntity host = possession.target();
		if (!Float.isFinite(input.yaw()) || !Float.isFinite(input.pitch())
				|| !Float.isFinite(input.forward()) || !Float.isFinite(input.strafe())
				|| com.powers.power.state.EntityFreezeController.isFrozen(host)
				|| host instanceof ServerPlayer player && MagicUseGate.timeLocked(player)) return;

		float yaw = net.minecraft.util.Mth.wrapDegrees(input.yaw());
		float pitch = Math.clamp(input.pitch(), -90.0F, 90.0F);
		boolean turned = yaw != host.getYRot() || pitch != host.getXRot();
		host.setYRot(yaw);
		host.setYHeadRot(yaw);
		host.setXRot(pitch);
		VesselControlRules.Movement movement = VesselControlRules.movement(
				yaw, input.forward(), input.strafe(), input.jump(), input.crouch());
		Vec3 step = new Vec3(movement.x(), movement.y(), movement.z());
		if (step.lengthSqr() > 0) {
			if (!PowerProtection.maySteer(owner, host, host.position().add(step))) return;
			host.move(MoverType.SELF, step);
		}
		if (host instanceof ServerPlayer controlled && (turned || step.lengthSqr() > 0)) {
			// Move packets from the host are suppressed. Send its own client the authoritative pose.
			controlled.connection.teleport(net.minecraft.world.entity.PositionMoveRotation.of(host), java.util.Set.of());
		}
		if (HOSTS.get(host.getUUID()) != possession || !host.isAlive() || host.level() != owner.level()
				|| step.lengthSqr() > 0 && AmethystDampening.isDampened(host)) return;
		VesselCombat.apply(owner, host, input, possession.combat());
	}

	private static boolean mayControl(ServerPlayer owner, LivingEntity target,
			PossessionRules.SessionKind kind) {
		if (PossessionRules.usesDreamwalkProtection(kind)) {
			boolean permitted = target instanceof ServerPlayer playerTarget
					? PowerProtection.mayDreamwalk(owner, playerTarget)
					: PowerProtection.mayDreamwalk(owner, target);
			if (!permitted) return false;
			// Full host control is stricter than the separate view-only camera route.
			ControlResistance.Outcome outcome = ControlResistance.evaluate(owner, target, "dreamwalking");
			return outcome == ControlResistance.Outcome.FULL || outcome == ControlResistance.Outcome.RESISTED;
		}
		return target instanceof ServerPlayer playerTarget
				? PowerProtection.mayPossess(owner, playerTarget)
				: PowerProtection.mayPossess(owner, target);
	}

	private static boolean rankAllowsControl(ServerPlayer owner, LivingEntity target,
			PossessionRules.SessionKind kind) {
		return com.powers.testing.TestingOverrides.unrestricted(owner.getUUID())
				|| !PossessionRules.requiresRankCheck(kind) || !(target instanceof ServerPlayer playerTarget)
				|| PossessionRules.rankAllows(
						SkillSystem.effectiveLevel(owner), SkillSystem.effectiveLevel(playerTarget));
	}

	public static void clearAll() {
		for (Possession possession : POSSESSING.values()) {
			end(possession, PossessionEndRules.Reason.OWNER_INVALID);
		}
		POSSESSING.clear();
		HOSTS.clear();
	}
}
