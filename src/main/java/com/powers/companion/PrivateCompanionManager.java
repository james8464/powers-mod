package com.powers.companion;
import com.powers.testing.TestingOverrides;
import com.powers.PowersEntities;
import com.powers.PowersSounds;
import com.powers.fx.PowerFx;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.magic.runtime.MagicLifecycleRules;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.companion.combat.ShadowPowerRuntime;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowLearningState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
/** Owns one real Shadow body and its private-apparition presentation per eligible player. */
public final class PrivateCompanionManager {
	private static final AtomicLong NEXT_SESSION = new AtomicLong(1L);
	private static final Set<UUID> REQUESTED = new HashSet<>();
	private static final Set<UUID> REVEALED = new HashSet<>();
	private static final Map<UUID, PrivateCompanionSession> SESSIONS = new HashMap<>();
	private static final Map<UUID, UUID> BODY_OWNERS = new HashMap<>();
	private PrivateCompanionManager() {
	}
	public static void tickPlayer(ServerPlayer player, int serverTick) {
		UUID ownerId = player.getUUID();
		if (!REQUESTED.contains(ownerId)) {
			despawn(player);
			return;
		}
		if (!eligible(player)) {
			REQUESTED.remove(ownerId);
			REVEALED.remove(ownerId);
			despawn(player);
			return;
		}
		ShadowCompanionData data = ShadowCompanionStore.get(player);
		if (!ShadowStatusSync.mayProceed(player, data)) return;

		PrivateCompanionSession session = ensureSession(player, data);
		if (session == null) return;
		if (ShadowTravelRuntime.unloaded(session.body)
				&& !ShadowTravelRuntime.rejoin(player, session)) return;
		if (session.orders != null && session.orders.tick(player, session, serverTick)) return;
		ShadowSight.tick(player, session);
		if (!CompanionSyncRules.shouldUpdate(serverTick, session.id)) return;
		if (session.body == null || !session.body.isAlive() || session.body.isRemoved()) {
			dismissBrokenBody(player, session,
					session.body == null ? player.position() : session.body.position());
			return;
		}

		boolean revealed = REVEALED.contains(ownerId);
		if (session.body.revealed() != revealed) session.body.setRevealed(revealed);
		ShadowCompanionEntity body = session.body;
		ShadowCompanionStore.update(player, current ->
				current.sampleBody(body.energy(), revealed, body.getStringUUID()));
		ShadowMagicState.tick(player, body);
		ShadowPowerRuntime.tick(player, body, player.level().getServer().getTickCount());
		ShadowSenses.tick(player, body, serverTick);
		if (session.watch != null) session.watch.tick(player, session, serverTick);
		if (!ShadowConjurationManager.active(ownerId) && !ShadowSenses.scouting(body) && session.watch == null) {
			ShadowCompanionData combatData = ShadowCompanionStore.get(player);
			var combat = ShadowCombatController.tick((ServerLevel) body.level(), body, player,
					serverTick, session.id, combatData.preferredCombatRange(),
					combatData.learnedCombat());
			if (combat.acted()) session.battle.cast(combat.decision().action(), serverTick);
			if (!combat.learnedState().isEmpty()) {
				ShadowCompanionStore.update(player, state -> state.withLearnedCombat(
						combat.learnedState()));
			}
		}
		LivingEntity combatTarget = body.getTarget();
		ShadowCalloutRuntime.observe(player, body, serverTick,
				combatTarget != null && combatTarget.isAlive());
		ShadowTask.Result taskState = session.tasks.tick(player.level().getGameTime());
		if (taskState.state() == ShadowTask.State.FAILED) {
			session.orders = null;
			ShadowCompanionMessaging.rememberFailure(player, taskState.reason());
			ShadowCompanionMessaging.replyAndRemember(
					player, "", ShadowCommandRuntime.failure(taskState.reason()));
		}
		if (ShadowConjurationManager.active(ownerId)) {
			ShadowCommandRuntime.tickConjuration(player, session);
		}
		ShadowStatusSync.active(player, body);
		boolean dimensionMismatch = body.level() != player.level();
		boolean teleported = (dimensionMismatch
				|| session.watch == null && !ShadowSenses.scouting(body) && ShadowCompanionStore.get(player).stance() == ShadowStance.FOLLOW)
				&& followOwner(player, session);
		if (dimensionMismatch && session.body.level() != player.level()) {
			session.dimensionTransferFailures++;
			if (session.dimensionTransferFailures >= 3) {
				ShadowCompanionMessaging.replyPrivate(player,
						"The path between dimensions failed safely; call me again once it is stable.");
				despawn(player);
				return;
			}
		} else {
			session.dimensionTransferFailures = 0;
		}
		PrivateCompanionSession.syncApparition(player, session, teleported);
	}

	/** Item/body/death eligibility is reconciled even while the global clock is frozen. */
	public static void reconcileEligibility(ServerPlayer player) {
		if (eligible(player)) return;
		REQUESTED.remove(player.getUUID());
		REVEALED.remove(player.getUUID());
		despawn(player);
	}

	/** Consumes explicit Shadow-addressed chat and leaves unrelated signed chat untouched. */
	public static boolean handleChat(ServerPlayer owner, String rawMessage) {
		return ShadowCommandRuntime.handle(owner, rawMessage);
	}

	static void request(ServerPlayer owner) {
		if (REQUESTED.add(owner.getUUID())) ShadowLocalDialogue.prepare();
	}

	static boolean requested(UUID owner) {
		return REQUESTED.contains(owner);
	}

	static PrivateCompanionSession session(UUID owner) {
		return SESSIONS.get(owner);
	}

	static void dismiss(ServerPlayer owner) {
		REQUESTED.remove(owner.getUUID());
		REVEALED.remove(owner.getUUID());
		despawn(owner);
	}

	static void setVisibility(ServerPlayer owner, boolean revealed) {
		ShadowLocalDialogue.forget(owner.getUUID());
		request(owner);
		if (revealed) REVEALED.add(owner.getUUID());
		else REVEALED.remove(owner.getUUID());
		setRevealed(owner, revealed);
	}

	/** G-key compatibility: summon or dismiss without creating a chat message. */
	public static void interact(ServerPlayer owner, long request) {
		if (!eligible(owner)) return;
		if (request == -3L) ShadowSight.close(owner, session(owner.getUUID()));
		else if (request == -1L) summon(owner);
		else if (request == -2L) {
			REQUESTED.remove(owner.getUUID());
			REVEALED.remove(owner.getUUID());
			despawn(owner);
			ShadowCompanionMessaging.replyPrivate(owner, "I return to the blade.");
		}
	}

	static void summon(ServerPlayer owner) {
		ShadowCompanionData data = ShadowCompanionStore.get(owner);
		if (!ShadowStatusSync.mayProceed(owner, data)) {
			ShadowCompanionMessaging.replyPrivate(owner,
					"The blade is still rebuilding what was broken.");
			return;
		}
		request(owner);
		if (data.revealed()) REVEALED.add(owner.getUUID());
		ShadowOrders.recall(owner);
	}

	/** A direct order can draw Shadow from the sword without a second chat command. */
	static void answerOrder(ServerPlayer owner) {
		if (SESSIONS.containsKey(owner.getUUID()) || !eligible(owner)) return;
		var data = ShadowCompanionStore.get(owner);
		if (!ShadowStatusSync.mayProceed(owner, data)) return;
		request(owner);
		if (data.revealed()) REVEALED.add(owner.getUUID());
		ensureSession(owner, data);
	}

	private static PrivateCompanionSession ensureSession(ServerPlayer owner, ShadowCompanionData data) {
		var current = SESSIONS.get(owner.getUUID());
		if (current != null) return current;
		var body = ensureBody(owner, data);
		if (body == null) return null;
		var session = new PrivateCompanionSession(NEXT_SESSION.getAndIncrement(), body);
		SESSIONS.put(owner.getUUID(), session);
		return session;
	}

	private static ShadowCompanionEntity ensureBody(ServerPlayer owner,
			ShadowCompanionData data) {
		ShadowCompanionEntity body = data.bodyUuid().flatMap(id -> findBody(owner, id)).orElse(null);
		if (body == null) {
			ServerLevel level = (ServerLevel) owner.level();
			body = PowersEntities.SHADOW_COMPANION.create(level, EntitySpawnReason.TRIGGERED);
			if (body == null) return null;
			body.setPos(PrivateCompanionRules.followPoint(owner.position(), owner.getLookAngle()));
			body.configure(owner, data.withRevealed(REVEALED.contains(owner.getUUID())));
			if (!level.addFreshEntity(body)) return null;
			ShadowBodyPresentation.manifestBody(level, body.position());
		} else {
			body.configure(owner, data.withRevealed(REVEALED.contains(owner.getUUID())));
		}
		BODY_OWNERS.put(body.getUUID(), owner.getUUID());
		ShadowCompanionEntity resolved = body;
		ShadowCompanionStore.update(owner, current -> current.withBodyId(resolved.getUUID()));
		return body;
	}

	private static Optional<ShadowCompanionEntity> findBody(ServerPlayer owner, UUID bodyId) {
		for (ServerLevel level : owner.level().getServer().getAllLevels()) {
			Entity entity = level.getEntity(bodyId);
			if (entity instanceof ShadowCompanionEntity body
					&& owner.getUUID().equals(body.ownerId()) && body.isAlive()) return Optional.of(body);
		}
		return Optional.empty();
	}

	private static boolean followOwner(ServerPlayer owner, PrivateCompanionSession session) {
		ShadowCompanionEntity previous = session.body;
		ShadowTravelRuntime.FollowResult result = ShadowTravelRuntime.follow(owner, previous);
		if (result.body() == null) return false;
		if (result.body() != previous) {
			BODY_OWNERS.remove(previous.getUUID());
			session.body = result.body();
			BODY_OWNERS.put(result.body().getUUID(), owner.getUUID());
		}
		if (result.moved()) session.completedRealmTravel(previous, (ServerLevel) owner.level());
		return result.moved();
	}

	/**
	 * Moves Shadow through a travel route while preserving the authoritative session reference.
	 * Minecraft replaces cross-dimensional entities, so callers must not teleport Shadow directly.
	 */
	public static boolean travelBody(ShadowCompanionEntity body, ServerLevel targetLevel, Vec3 destination) {
		if (body == null) return false;
		UUID ownerId = BODY_OWNERS.getOrDefault(body.getUUID(), body.ownerId());
		PrivateCompanionSession session = ownerId == null ? null : SESSIONS.get(ownerId);
		if (session == null || session.body != body) return false;
		ShadowCompanionEntity movedShadow = ShadowTravelRuntime.move(body, targetLevel,
				destination, body.getYRot(), body.getXRot());
		if (movedShadow == null) return false;
		if (movedShadow != body) {
			BODY_OWNERS.remove(body.getUUID());
			session.body = movedShadow;
			BODY_OWNERS.put(movedShadow.getUUID(), ownerId);
		}
		session.completedRealmTravel(body, targetLevel);
		return true;
	}

	private static void setRevealed(ServerPlayer owner, boolean revealed) {
		PrivateCompanionSession session = SESSIONS.get(owner.getUUID());
		if (session != null && session.body != null) {
			ShadowManifestationRules.visibility(session.body.getUUID(),
					session.body.revealed(), revealed);
			session.body.setRevealed(revealed);
			PrivateCompanionSession.syncApparition(owner, session, true);
		}
		ShadowCompanionStore.update(owner, state -> state.withRevealed(revealed));
	}

	/** Called by the common death hook; memories remain on the sword owner. */
	public static boolean afterDeath(LivingEntity entity) {
		if (!(entity instanceof ShadowCompanionEntity body)) return false;
		UUID ownerId = BODY_OWNERS.getOrDefault(body.getUUID(), body.ownerId());
		if (ownerId == null) return false;
		if (MagicLifecycleRules.resolve(MagicLifecycleRules.Form.SHADOW_REVEALED,
				MagicLifecycleRules.Source.SHADOW_SWORD,
				MagicLifecycleRules.Event.AVATAR_FATAL).outcome()
				!= MagicLifecycleRules.Outcome.DISMISS_SHADOW) return false;
		BODY_OWNERS.remove(body.getUUID());
		ShadowCombatController.clearBody(body.getUUID());
		ShadowConjurationManager.abandon(ownerId);
		PrivateCompanionSession session = SESSIONS.remove(ownerId);
		if (session != null) session.releaseRealmParticipation();
		REQUESTED.remove(ownerId);
		REVEALED.remove(ownerId);
		ServerPlayer owner = entity.level().getServer().getPlayerList().getPlayer(ownerId);
		if (owner != null) {
			ShadowSight.close(owner, session);
			if (session != null) PrivateCompanionSession.removeClientViewers(owner, session);
			ShadowPowerRuntime.clearOwner(owner, body);
			ShadowCompanionStore.set(owner, ShadowManifestationRules.afterDeath(
					ShadowCompanionStore.get(owner), owner.level().getGameTime()));
			ShadowBodyPresentation.collapse((ServerLevel) entity.level(), entity.position());
			ShadowCompanionMessaging.replyPrivate(owner,
					"This vessel is broken. Call me from the blade, and I will remember.");
		}
		return true;
	}

	private static void dismissBrokenBody(ServerPlayer owner, PrivateCompanionSession session, Vec3 position) {
		REQUESTED.remove(owner.getUUID());
		REVEALED.remove(owner.getUUID());
		SESSIONS.remove(owner.getUUID(), session);
		ShadowSight.close(owner, session);
		session.releaseRealmParticipation();
		PrivateCompanionSession.removeClientViewers(owner, session);
		if (session.body != null) BODY_OWNERS.remove(session.body.getUUID());
		if (session.body != null) ShadowCombatController.clearBody(session.body.getUUID());
		if (session.body != null) ShadowPowerRuntime.clearOwner(owner, session.body);
		ShadowConjurationManager.abandon(owner.getUUID());
		ShadowCompanionStore.set(owner, ShadowManifestationRules.afterDeath(
				ShadowCompanionStore.get(owner), owner.level().getGameTime()));
		ShadowBodyPresentation.collapse((ServerLevel) owner.level(), position);
		ShadowCompanionMessaging.replyPrivate(owner,
				"This vessel is broken. Call me from the blade, and I will remember.");
	}

	static boolean eligible(ServerPlayer player) {
		if (TestingOverrides.unrestricted(player.getUUID())) return player.isAlive() && !player.isRemoved();
		return PrivateCompanionRules.eligible(
				SkillSystem.hasDarknessTag(player),
				ArtifactWeaponManager.carries(player, ArtifactAlignment.DARKNESS),
				player.isAlive() && !player.isRemoved(),
				PlayerPowers.get(player).mindBody() != null, true);
	}

	/** Bounded diagnostics for GameTests and {@code /powers diagnose}. */
	public static int activeSessionCount() {
		return SESSIONS.size();
	}

	public static int activeRevealedBodyCount() {
		return (int) SESSIONS.values().stream().filter(session -> session.body != null
				&& session.body.isAlive() && session.body.revealed()).count();
	}

	public static Optional<UUID> bodyId(UUID owner) {
		PrivateCompanionSession session = SESSIONS.get(owner);
		return session == null || session.body == null ? Optional.empty()
				: Optional.of(session.body.getUUID());
	}

	public static Optional<ShadowCompanionEntity> body(UUID owner) {
		PrivateCompanionSession session = SESSIONS.get(owner);
		return session == null || session.body == null ? Optional.empty()
				: Optional.of(session.body);
	}

	public static Optional<UUID> revealedBodyId(UUID owner) {
		PrivateCompanionSession session = SESSIONS.get(owner);
		return session == null || session.body == null || !session.body.revealed()
				? Optional.empty() : Optional.of(session.body.getUUID());
	}

	public static boolean isRevealed(UUID owner) {
		return REVEALED.contains(owner);
	}

	public static void resetLearning(ServerPlayer owner) {
		ShadowCompanionStore.update(owner, state -> state.withLearnedCombat(""));
		body(owner.getUUID()).ifPresent(shadow -> ShadowCombatController.clearBody(shadow.getUUID()));
	}

	public static boolean applyFeedback(ServerPlayer owner, boolean positive) {
		ShadowLearningState learning = ShadowLearningState.decode(
				ShadowCompanionStore.get(owner).learnedCombat());
		if (!learning.applyExplicitFeedback(positive)) return false;
		ShadowCompanionStore.update(owner, state -> state.withLearnedCombat(learning.encode()));
		body(owner.getUUID()).ifPresent(shadow -> ShadowCombatController.clearBody(shadow.getUUID()));
		return true;
	}

	public static ShadowDiagnostics diagnostics() {
		return ShadowDiagnostics.collect(SESSIONS.values(), BODY_OWNERS.keySet());
	}

	public static void forget(ServerPlayer player) {
		REQUESTED.remove(player.getUUID());
		REVEALED.remove(player.getUUID());
		despawn(player);
		com.powers.knowledge.KnowledgeRemoteProviderRuntime.forget(player.getUUID());
		com.powers.knowledge.MagicAttemptJournal.global().forget(player.getUUID());
		ShadowChatContext.forget(player.getUUID());
	}

	private static void despawn(ServerPlayer owner) {
		ShadowLocalDialogue.forget(owner.getUUID());
		ShadowCalloutRuntime.clearOwner(owner.getUUID());
		PrivateCompanionSession removed = SESSIONS.remove(owner.getUUID());
		if (removed == null) {
			ShadowCompanionStore.clearBody(owner);
			ShadowStatusSync.inactive(owner);
			return;
		}
		ShadowSight.close(owner, removed);
		removed.releaseRealmParticipation();
		PrivateCompanionSession.removeClientViewers(owner, removed);
		if (removed.body != null) {
			if (ShadowConjurationManager.active(owner.getUUID())) {
				ShadowConjurationManager.interrupt(owner, removed.body, "source_lost");
			}
			ShadowPowerRuntime.clearOwner(owner, removed.body);
			BODY_OWNERS.remove(removed.body.getUUID());
			ShadowCombatController.clearBody(removed.body.getUUID());
			ShadowCompanionStore.update(owner, state -> state.withEnergy(removed.body.energy())
					.withRevealed(false).withoutBody());
			if (!removed.body.isRemoved()) removed.body.discard();
		}
		ShadowStatusSync.inactive(owner);
	}

	public static void clear() {
		for (Map.Entry<UUID, PrivateCompanionSession> entry : Map.copyOf(SESSIONS).entrySet()) {
			PrivateCompanionSession session = entry.getValue();
			session.releaseRealmParticipation();
			ServerPlayer owner = session.body == null ? null : session.body.level().getServer()
					.getPlayerList().getPlayer(entry.getKey());
			if (session.body != null && ShadowConjurationManager.active(entry.getKey())) {
				if (owner != null) ShadowConjurationManager.interrupt(owner, session.body,
						"server_stopping");
			}
			if (owner != null) ShadowSight.close(owner, session);
			if (owner != null && session.body != null) ShadowPowerRuntime.clearOwner(owner, session.body);
			if (session.body != null && !session.body.isRemoved()) session.body.discard();
		}
		REQUESTED.clear();
		REVEALED.clear();
		SESSIONS.clear();
		BODY_OWNERS.clear();
		ShadowConjurationManager.clear();
		ShadowPowerRuntime.clear();
		ShadowCombatController.clear();
		ShadowCommandRuntime.clear();
		ShadowStatusSync.clear();
		ShadowChatContext.clear();
		ShadowLocalDialogue.stop();
		ShadowCalloutRuntime.clear();
		com.powers.knowledge.KnowledgeRemoteProviderRuntime.clear();
		com.powers.knowledge.MagicAttemptJournal.global().clear();
	}

}
