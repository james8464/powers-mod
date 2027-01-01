package com.powers.power.crystals;

import com.powers.companion.ShadowGuard;
import com.powers.PowersMod;
import com.powers.companion.PrivateCompanionManager;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastScalingContext;
import com.powers.magic.runtime.CastSource;
import com.powers.magic.runtime.ServerCastLifecycle;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionFeedback;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.AsyncAbilityTransaction;
import com.powers.power.MagicUseGate;
import com.powers.power.travel.MindscapeMobReturnTracker;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelCohort;
import com.powers.power.travel.TravelCohortRules;
import com.powers.power.travel.TravelKind;
import com.powers.realm.RealmTerrain;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Shared, consent-free group journey for all fixed-destination realm crystals. */
public abstract class MindscapeCrystalAbility extends Ability {
	private static final int STORM_TICKS = 80;
	private static final int TELEPORT_DELAY = 30;

	private final ResourceKey<Level> destination;
	private final PowersMod.StormTheme departureTheme;
	private final int color;
	private final float pitch;
	private record Journey(LivingEntity subject, Vec3 arrival) { }
	private record SubjectArrival(UUID subjectId, Vec3 arrival) { }
	private record PendingJourney(UUID casterId, List<UUID> subjectIds,
			ResourceKey<Level> source, ResourceKey<Level> destination, Vec3 requested,
			Vec3 sourceOrigin, List<SubjectArrival> arrivals, CastSource castSource,
			AsyncAbilityTransaction transaction, PowersMod.StormTheme departureTheme,
			int color, UUID mindSessionId) {
		PendingJourney withPrepared(Vec3 origin, List<Vec3> positions) {
			List<SubjectArrival> prepared = new ArrayList<>(subjectIds.size());
			for (int index = 0; index < subjectIds.size(); index++) {
				prepared.add(new SubjectArrival(subjectIds.get(index), positions.get(index)));
			}
			return new PendingJourney(casterId, subjectIds, source, destination, requested,
					origin, List.copyOf(prepared), castSource, transaction, departureTheme, color,
					mindSessionId);
		}
	}
	private static final Map<UUID, PendingJourney> PENDING = new HashMap<>();

	protected MindscapeCrystalAbility(String actionId, String realmId, PowersMod.StormTheme departureTheme,
			int color, float pitch) {
		this(actionId, ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
				PowersMod.id(realmId)), departureTheme, color, pitch);
	}

	/** Test/compatibility constructor for a server-advertised destination key. */
	protected MindscapeCrystalAbility(String actionId, ResourceKey<Level> destination,
			PowersMod.StormTheme departureTheme, int color, float pitch) {
		super(PowersMod.id(actionId), Component.translatable("ability.powers." + actionId),
				2400, false, false);
		this.destination = destination;
		this.departureTheme = departureTheme;
		this.color = color;
		this.pitch = pitch;
	}

	@Override
	public final boolean isSelectionAction(ServerPlayer player) {
		return BodyProxyManager.hasSession(player, BodyProxyKind.REALM)
				|| player.level().dimension().equals(destination);
	}

	@Override
	public final boolean activate(ServerPlayer caster, PlayerPowers.PlayerPowersData data) {
		if (BodyProxyManager.hasSession(caster, BodyProxyKind.REALM)) return returnNearby(caster);
		if (caster.level().dimension().equals(destination)) return RealmReturn.returnHome(caster);
		if (!DarkCrystalAbility.mayOpen(caster, destination)) {
			caster.sendSystemMessage(Component.translatable("realm.powers.dark_guide"));
			return false;
		}
		ServerLevel destinationLevel = ((ServerLevel) caster.level()).getServer().getLevel(destination);
		if (destinationLevel == null) {
			PowerMessages.sendImportant(caster, "ability.powers.realm_unavailable", 3,
					destination.identifier().toString());
			return false;
		}

		ServerLevel sourceLevel = (ServerLevel) caster.level();
		TravelCohort.Snapshot cohort = TravelCohort.capture(sourceLevel, caster, caster);
		return beginJourney(caster, cohort.travellers(), sourceLevel, destinationLevel, data,
				CastScalingContext.currentSource());
	}

	private boolean returnNearby(ServerPlayer caster) {
		// Separate journeys share one arrival square. Capture membership before the first
		// return releases its participant so independent parties cannot pull each other out.
		var journey = MindSessionManager.activeFor(caster.getUUID())
				.filter(session -> session.kind() == MindSessionManager.Kind.REALM).orElse(null);
		if (journey == null) return RealmReturn.returnHome(caster);
		TravelCohort.Snapshot cohort = TravelCohort.capture((ServerLevel) caster.level(), caster, caster);
		for (TravelCohort.Member member : cohort.companions()) {
			LivingEntity subject = member.entity();
			UUID identity = BodyProxyManager.mindIdentity(subject);
			if (journey.participants().stream().noneMatch(p -> p.id().equals(identity))) continue;
			if (subject instanceof ServerPlayer player
					&& BodyProxyManager.hasSession(player, BodyProxyKind.REALM)) {
				BodyProxyManager.returnToBody(player);
			} else if (!(subject instanceof ShadowCompanionEntity)
					&& MindscapeMobReturnTracker.tracked(subject)) {
				MindscapeMobReturnTracker.returnToOrigin(subject);
			}
		}
		MindscapeMobReturnTracker.returnOwned(caster.level().getServer(), caster.getUUID());
		return RealmReturn.returnHome(caster);
	}

	private boolean beginJourney(ServerPlayer caster, List<LivingEntity> subjects,
			ServerLevel sourceLevel, ServerLevel destinationLevel,
			PlayerPowers.PlayerPowersData data, CastSource castSource) {
		if (subjects.isEmpty()) return false;
		Vec3 requested = new Vec3(8.5,
				RealmTerrain.provisionalArrivalY(destinationLevel), 8.5);
		for (LivingEntity subject : subjects) {
			SafeDestinationResolver.Result preflight = SafeDestinationResolver.validatePreload(
					subject, destinationLevel, requested, TravelKind.CRYSTAL);
			if (!preflight.allowed()) {
				PowerMessages.overlay(caster, Component.translatable(
						"ability.powers.realm_route_blocked",
						preflight.failure().name().toLowerCase(java.util.Locale.ROOT)));
				return false;
			}
		}
		UUID sessionId = UUID.randomUUID();
		List<MindSessionManager.Participant> participants = new ArrayList<>(subjects.size());
		for (LivingEntity subject : subjects) {
			UUID participantId = BodyProxyManager.mindIdentity(subject);
			MindSessionManager.Role role = participantId.equals(caster.getUUID())
					? MindSessionManager.Role.OWNER
					: subject instanceof ShadowCompanionEntity
							? MindSessionManager.Role.SHADOW : MindSessionManager.Role.TARGET;
			participants.add(new MindSessionManager.Participant(participantId, role));
		}
		MindSessionManager.Admission admission = MindSessionManager.acquire(sessionId,
				MindSessionManager.Kind.REALM, caster.getUUID(), participants);
		if (!admission.accepted()) {
			MindSessionFeedback.refuse(caster, id().getPath(), MindSessionManager.Kind.REALM,
					admission, subjects);
			return false;
		}
		for (LivingEntity subject : subjects) {
			PowerFx.beam(sourceLevel, caster.getEyePosition(), subject.getEyePosition(), particle(), 12);
		}
		AsyncAbilityTransaction transaction = new AsyncAbilityTransaction(caster, data, this);
		PowerMessages.overlay(caster, Component.translatable("ability.powers.realm_focusing",
				destination.identifier().toString()));
		UUID ownerId = caster.getUUID();
		PENDING.put(ownerId, new PendingJourney(ownerId,
				subjects.stream().map(Entity::getUUID).toList(), sourceLevel.dimension(),
				destinationLevel.dimension(), requested, caster.position(), List.of(), castSource,
				transaction, departureTheme, color, sessionId));
		boolean accepted = TravelChunkLoader.request(ownerId, destinationLevel,
				BlockPos.containing(requested), "mindscape_crystal",
				MindscapeCrystalAbility::prepareLoadedJourney,
				MindscapeCrystalAbility::failLoadedJourney);
		if (!accepted) {
			PENDING.remove(ownerId);
			MindSessionManager.release(sessionId);
		}
		return accepted;
	}

	private static void prepareLoadedJourney(MinecraftServer server, UUID ownerId) {
		PendingJourney pending = PENDING.get(ownerId);
		ServerPlayer caster = server.getPlayerList().getPlayer(ownerId);
		ServerLevel sourceLevel = pending == null ? null : server.getLevel(pending.source());
		ServerLevel destinationLevel = pending == null ? null : server.getLevel(pending.destination());
		List<LivingEntity> subjects = pending == null ? List.of()
				: resolveSubjects(server, pending.subjectIds());
		if (pending == null || caster == null || sourceLevel == null || destinationLevel == null
				|| subjects.size() != pending.subjectIds().size()) {
			failJourney(server, ownerId, "ability.powers.realm_journey_interrupted");
			return;
		}
		List<Vec3> arrivals = findArrivals(subjects, destinationLevel, pending.requested());
		if (arrivals.size() != subjects.size()) {
			pending.transaction().fail(server);
			PENDING.remove(ownerId, pending);
			MindSessionManager.release(pending.mindSessionId());
			PowerMessages.send(caster, "ability.powers.no_room", 3);
			return;
		}
		Vec3 sourceOrigin = caster.position();
		if (eligibilityFailure(caster, caster, sourceOrigin, sourceLevel, destinationLevel,
				arrivals.getFirst(), pending.castSource()) != null) {
			failJourney(server, ownerId, "ability.powers.realm_journey_interrupted");
			return;
		}
		PowersMod.startStorm(sourceLevel, sourceOrigin, STORM_TICKS, pending.departureTheme());
		PowersMod.startStorm(destinationLevel, arrivals.getFirst(), STORM_TICKS);
		PowerFx.rune(sourceLevel, sourceOrigin, 2.2, pending.color(), 36, 0.0);
		PowerFx.spiral(sourceLevel, sourceOrigin, 1.6, 2.8, pending.color(), 30, Math.PI / 8);
		PENDING.put(ownerId, pending.withPrepared(sourceOrigin, arrivals));
		PowersMod.scheduleDelayed(server, TELEPORT_DELAY, ownerId, sourceLevel.dimension(), ownerId,
				"mindscape_commit", MindscapeCrystalAbility::completeDelayedJourney);
	}

	private static void completeDelayedJourney(MinecraftServer server,
			com.powers.util.ScheduledTaskQueue.TaskDescriptor task) {
		UUID ownerId = task.subjectId();
		PendingJourney pending = PENDING.get(ownerId);
		ServerPlayer caster = server.getPlayerList().getPlayer(ownerId);
		ServerLevel sourceLevel = pending == null ? null : server.getLevel(pending.source());
		ServerLevel destinationLevel = pending == null ? null : server.getLevel(pending.destination());
		List<LivingEntity> subjects = pending == null ? List.of()
				: resolveSubjects(server, pending.subjectIds());
		if (pending == null || caster == null || sourceLevel == null || destinationLevel == null
				|| subjects.size() != pending.subjectIds().size() || pending.arrivals().isEmpty()) {
			failJourney(server, ownerId, "ability.powers.realm_journey_interrupted");
			return;
		}
		List<Vec3> arrivals = pending.arrivals().stream().map(SubjectArrival::arrival).toList();
		String casterFailure = eligibilityFailure(caster, caster, pending.sourceOrigin(), sourceLevel,
				destinationLevel, arrivals.getFirst(), pending.castSource());
		if (casterFailure != null) {
			PowersMod.LOGGER.warn("Mindscape group journey interrupted: caster={}, reason={}",
					ownerId, casterFailure);
			failJourney(server, ownerId, "ability.powers.realm_journey_interrupted");
			return;
		}
		List<Journey> journeys = eligibleJourneys(caster, subjects, arrivals, pending.sourceOrigin(),
				sourceLevel, destinationLevel, pending.castSource(), pending.mindSessionId());
		List<ServerPlayer> startedPlayers = new ArrayList<>();
		List<LivingEntity> trackedMobs = new ArrayList<>();
		for (Journey journey : journeys) {
			LivingEntity subject = journey.subject();
			if (subject instanceof ServerPlayer player) {
				if (!BodyProxyManager.startAttached(player, BodyProxyKind.REALM,
						pending.mindSessionId(), player.getUUID().equals(ownerId))) {
					rollback(startedPlayers, trackedMobs, pending.mindSessionId());
					failJourney(server, ownerId, "ability.powers.realm_body_occupied");
					return;
				}
				startedPlayers.add(player);
			} else if (MindscapeMobReturnTracker.track(ownerId, subject)) {
				trackedMobs.add(subject);
			}
		}
		for (Journey journey : journeys) {
			LivingEntity subject = journey.subject();
			Vec3 arrival = journey.arrival();
			Entity moved = move(subject, destinationLevel, arrival);
			if (!(moved instanceof LivingEntity living) || living.level() != destinationLevel) {
				rollback(startedPlayers, trackedMobs, pending.mindSessionId());
				failJourney(server, ownerId, "ability.powers.realm_journey_interrupted");
				return;
			}
			if (living instanceof ServerPlayer player) PowersPackets.syncTo(player);
			PowerFx.rune(destinationLevel, arrival, 2.2, pending.color(), 36, Math.PI);
			PowerFx.spiral(destinationLevel, arrival, 1.6, 2.8, pending.color(), 30, Math.PI);
		}
		pending.transaction().succeed();
		PENDING.remove(ownerId, pending);
	}

	private static Entity move(LivingEntity subject, ServerLevel destinationLevel, Vec3 arrival) {
		if (subject instanceof ShadowCompanionEntity shadow) {
			return PrivateCompanionManager.travelBody(shadow, destinationLevel, arrival)
					? PrivateCompanionManager.body(shadow.ownerId()).orElse(null) : null;
		}
		return subject.teleport(new TeleportTransition(destinationLevel, arrival, Vec3.ZERO,
				subject.getYRot(), subject.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND));
	}

	private static void rollback(List<ServerPlayer> players, List<LivingEntity> mobs,
			UUID mindSessionId) {
		for (ServerPlayer player : players) {
			if (!BodyProxyManager.recoverToBody(player)) BodyProxyManager.finish(player);
		}
		for (LivingEntity mob : mobs) MindscapeMobReturnTracker.returnToOrigin(mob);
		MindSessionManager.release(mindSessionId);
	}

	private static List<Journey> eligibleJourneys(ServerPlayer caster, List<LivingEntity> subjects,
			List<Vec3> arrivals, Vec3 sourceOrigin,
			ServerLevel sourceLevel, ServerLevel destinationLevel,
			CastSource castSource, UUID mindSessionId) {
		List<Journey> eligible = new ArrayList<>(subjects.size());
		Set<UUID> guarded = new HashSet<>();
		for (int index = 0; index < subjects.size(); index++) {
			String failure = eligibilityFailure(caster, subjects.get(index), sourceOrigin, sourceLevel,
					destinationLevel, arrivals.get(index), castSource);
			if (failure == null && ShadowGuard.intercept(caster, subjects.get(index), ShadowGuard.Threat.PASSAGE)) {
				guarded.add(subjects.get(index).getUUID());
				failure = "shadow_guard";
			}
			if (failure != null) {
				PowersMod.LOGGER.info("Mindscape companion skipped: caster={}, subject={}, reason={}",
						caster.getUUID(), subjects.get(index).getUUID(), failure);
				MindSessionManager.removeParticipant(mindSessionId,
						BodyProxyManager.mindIdentity(subjects.get(index)));
				continue;
			}
			eligible.add(new Journey(subjects.get(index), arrivals.get(index)));
		}
		if (!guarded.isEmpty()) eligible.removeIf(journey -> {
			if (!(journey.subject() instanceof ShadowCompanionEntity shadow)
					|| !guarded.contains(shadow.ownerId())) return false;
			MindSessionManager.removeParticipant(mindSessionId, BodyProxyManager.mindIdentity(shadow));
			return true;
		});
		return List.copyOf(eligible);
	}

	private static String eligibilityFailure(ServerPlayer caster, LivingEntity subject, Vec3 sourceOrigin,
			ServerLevel sourceLevel, ServerLevel destinationLevel, Vec3 destinationPosition,
			CastSource castSource) {
		if (subject.isRemoved() || caster.isRemoved() || !subject.isAlive() || !caster.isAlive()
				|| !MagicUseGate.ongoingAllowed(caster)
				|| !DarkCrystalAbility.mayOpen(caster, destinationLevel.dimension())
				|| !ServerCastLifecycle.mayContinue(caster, castSource, false)
				|| subject.level() != sourceLevel || caster.level() != sourceLevel
				|| AmethystDampening.isDampened(caster)) return "caster_or_source_invalid";
		if (subject instanceof ServerPlayer player
				&& (!MagicUseGate.ongoingAllowed(player)
				|| sourceLevel.getServer().getPlayerList().getPlayer(player.getUUID()) != player)) {
			return "player_unavailable";
		}
		if (!(subject instanceof ShadowCompanionEntity) && AmethystDampening.isDampened(subject)) {
			return "amethyst";
		}
		if (subject != caster && !(subject instanceof ShadowCompanionEntity)
				&& !TravelCohortRules.mayCommit(true, true,
				subject.position().distanceToSqr(sourceOrigin))) return "left_cohort";
		SafeDestinationResolver.Result destination = SafeDestinationResolver.validate(
				subject, destinationLevel, destinationPosition, TravelKind.CRYSTAL);
		return destination.allowed() ? null : "destination_" + destination.failure().name().toLowerCase();
	}

	private static List<LivingEntity> resolveSubjects(MinecraftServer server, List<UUID> subjectIds) {
		List<LivingEntity> resolved = new ArrayList<>(subjectIds.size());
		for (UUID subjectId : subjectIds) {
			LivingEntity subject = findLiving(server, subjectId);
			if (subject == null) return List.of();
			resolved.add(subject);
		}
		return List.copyOf(resolved);
	}

	private static LivingEntity findLiving(MinecraftServer server, UUID subjectId) {
		ServerPlayer player = server.getPlayerList().getPlayer(subjectId);
		if (player != null) return player;
		for (ServerLevel level : server.getAllLevels()) {
			if (level.getEntity(subjectId) instanceof LivingEntity living) return living;
		}
		return null;
	}

	private static void failLoadedJourney(MinecraftServer server, UUID ownerId) {
		failJourney(server, ownerId, "ability.powers.realm_load_timeout");
	}

	private static void failJourney(MinecraftServer server, UUID ownerId, String messageKey) {
		PendingJourney pending = PENDING.remove(ownerId);
		if (pending != null) {
			pending.transaction().fail(server);
			MindSessionManager.release(pending.mindSessionId());
		}
		ServerPlayer caster = server.getPlayerList().getPlayer(ownerId);
		if (caster != null) PowerMessages.overlay(caster, Component.translatable(messageKey));
	}

	/** Lifecycle cancellation releases a paid journey without retaining player or level objects. */
	public static void cancel(MinecraftServer server, UUID ownerId) {
		RealmWaystep.clear(ownerId);
		PendingJourney pending = PENDING.remove(ownerId);
		if (pending != null) {
			pending.transaction().fail(server);
			MindSessionManager.release(pending.mindSessionId());
		}
	}

	public static void clearAll(MinecraftServer server) {
		for (UUID ownerId : new ArrayList<>(PENDING.keySet())) cancel(server, ownerId);
	}

	private static List<Vec3> findArrivals(List<LivingEntity> subjects, ServerLevel level,
			Vec3 requested) {
		List<Vec3> arrivals = new ArrayList<>();
		Set<BlockPos> reserved = new HashSet<>();
		for (LivingEntity subject : subjects) {
			Vec3 arrival = findArrival(subject, level, requested, reserved);
			if (arrival == null) return List.of();
			arrivals.add(arrival);
			reserved.add(BlockPos.containing(arrival));
		}
		return List.copyOf(arrivals);
	}

	private static Vec3 findArrival(LivingEntity subject, ServerLevel level, Vec3 requested,
			Set<BlockPos> reserved) {
		BlockPos origin = BlockPos.containing(requested);
		for (MindscapeArrivalRules.Offset offset : MindscapeArrivalRules.horizontalOffsets()) {
			int x = origin.getX() + offset.x();
			int z = origin.getZ() + offset.z();
			if (!LoadedChunks.contains(level, new BlockPos(x, origin.getY(), z))) continue;
			int surface = RealmTerrain.arrivalY(level, x, z);
			for (int dy = 0; dy <= 3; dy++) {
				BlockPos feet = new BlockPos(x, surface + dy, z);
				if (reserved.contains(feet)) continue;
				Vec3 candidate = Vec3.atBottomCenterOf(feet);
				if (SafeDestinationResolver.validate(subject, level, candidate,
						TravelKind.CRYSTAL).allowed()) return candidate;
			}
		}
		return null;
	}

	private DustParticleOptions particle() {
		return PowerFx.dust(color, 1.2F);
	}
}
