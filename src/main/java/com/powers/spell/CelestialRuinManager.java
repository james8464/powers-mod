package com.powers.spell;

import com.powers.audit.OperatorAudit;
import com.powers.audit.OperatorAuditAction;
import com.powers.audit.OperatorAuditResult;
import com.powers.config.ResolvedPowerPolicy;
import com.powers.fx.CastPalette;
import com.powers.fx.CelestialRuinFx;
import com.powers.mind.PersistentDimensionDiagnostics;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtection;
import com.powers.power.PowerDamage;
import com.powers.time.TemporalClocks;
import com.powers.time.TemporalSubsystem;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.BoundedSphereCursor;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** Owns persistent, unloaded-chunk-safe Heavenfall countdowns and ruin waves. */
public final class CelestialRuinManager {
	private static final int MAX_ACTIVE_RITUALS = 2;
	private static final int JOURNAL_WINDOW_TICKS = 20;
	private static final int TICKET_TICKS = 4_000;
	private static final int TICKET_RADIUS = CelestialRuinRules.BLAST_RADIUS / 16 + 2;
	private static final Map<MinecraftServer, List<Ritual>> ACTIVE = new WeakHashMap<>();
	private static final Map<MinecraftServer, List<CelestialRuinSavedData.Snapshot>> ORPHANED =
			new WeakHashMap<>();
	private static final Set<MinecraftServer> LOADED = java.util.Collections.newSetFromMap(new WeakHashMap<>());

	private static final class TicketHolder {
		private static final TicketType CELESTIAL_RUIN = new TicketType(TICKET_TICKS,
				TicketType.FLAG_LOADING | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);
	}

	private CelestialRuinManager() {
	}

	/** Builds a bounded staging report from current loaded state and configured regions. */
	public static CelestialRuinPreview preview(ServerLevel level, BlockPos center) {
		return CelestialRuinPreviewService.preview(level, center);
	}

	/** Cancels the nearest staged event only while its commit boundary is still open. */
	public static CelestialRuinCancellation cancelNearest(ServerLevel level, Vec3 position) {
		loadPersisted(level.getServer());
		List<Ritual> rituals = ACTIVE.getOrDefault(level.getServer(), List.of());
		Ritual nearest = rituals.stream().filter(ritual -> ritual.level == level)
				.min(Comparator.comparingDouble(ritual -> Vec3.atCenterOf(ritual.center)
						.distanceToSqr(position))).orElse(null);
		if (nearest == null) return CelestialRuinCancellation.NONE;
		if (!CelestialRuinStagingRules.mayCancel(nearest.countdownRemaining, nearest.detonated)) {
			return CelestialRuinCancellation.LOCKED;
		}
		nearest.cancelWarning();
		nearest.removeTicket();
		rituals.remove(nearest);
		if (rituals.isEmpty()) ACTIVE.remove(level.getServer());
		persist(level.getServer());
		return CelestialRuinCancellation.CANCELLED;
	}

	/** Refuses overlap abuse while allowing a second catastrophe elsewhere. */
	public static boolean canBegin(ServerLevel level, BlockPos center) {
		if (!level.getWorldBorder().isWithinBounds(center)) return false;
		loadPersisted(level.getServer());
		List<Ritual> rituals = ACTIVE.getOrDefault(level.getServer(), List.of());
		if (rituals.size() >= MAX_ACTIVE_RITUALS) return false;
		long exclusion = (long) CelestialRuinRules.craterRadius(10) * CelestialRuinRules.craterRadius(10) * 4L;
		return rituals.stream().noneMatch(ritual -> ritual.level == level
				&& ritual.center.distSqr(center) <= exclusion);
	}

	/** Starts an irreversible one-minute warning; chunk loading begins only near impact. */
	public static boolean begin(ServerPlayer caster, BlockPos center) {
		ServerLevel level = caster.level();
		if (!canBegin(level, center) || PowerProtection.isSafeZone(level, Vec3.atCenterOf(center))
				|| !PowerProtection.mayRitual(caster, level, center)) {
			OperatorAudit.record(OperatorAuditAction.CATASTROPHIC_RITUAL,
					OperatorAuditResult.DENIED, caster.getScoreboardName(), "world", "begin");
			return false;
		}
		Ritual ritual = new Ritual(level, center.immutable(), caster.getUUID(),
				SkillSystem.hasDarknessTag(caster), true,
				CelestialRuinRules.COUNTDOWN_TICKS, false, null, 0,
				"", null, 0, -1, 0, Math.max(1, SkillSystem.effectiveLevel(caster)));
		ACTIVE.computeIfAbsent(level.getServer(), ignored -> new ArrayList<>()).add(ritual);
		persist(level.getServer());
		CastPalette.run(ritual.dark, () -> CelestialRuinFx.begins(
				level, Vec3.atCenterOf(center), CelestialRuinRules.BEAM_RADIUS, ritual.rank));
		PowerMessages.sendImportant(caster, "spell.powers.celestial_ruin_begins", 3);
		OperatorAudit.record(OperatorAuditAction.CATASTROPHIC_RITUAL,
				OperatorAuditResult.SUCCESS, caster.getScoreboardName(), "world", "begin");
		return true;
	}

	/** Advances countdowns independently of players and persists every state transition. */
	public static void tick(MinecraftServer server) {
		if (!TemporalClocks.worldAdvances(server, TemporalSubsystem.CELESTIAL_RUIN)) return;
		loadPersisted(server);
		List<Ritual> rituals = ACTIVE.get(server);
		if (rituals == null) return;
		boolean completed = false;
		Iterator<Ritual> iterator = rituals.iterator();
		while (iterator.hasNext()) {
			if (iterator.next().tick()) {
				iterator.remove();
				completed = true;
			}
		}
		if (rituals.isEmpty()) ACTIVE.remove(server);
		if (completed || TemporalClocks.worldPulse(server, server.overworld(), JOURNAL_WINDOW_TICKS,
				TemporalSubsystem.CELESTIAL_RUIN)) {
			persist(server);
		}
	}

	/** Clears only process-local references; SavedData remains authoritative across restarts. */
	public static void clearAll() {
		ACTIVE.clear();
		ORPHANED.clear();
		LOADED.clear();
	}

	/** Active persisted countdowns/detonations for administrative diagnostics. */
	public static int activeRitualCount(MinecraftServer server) {
		loadPersisted(server);
		return ACTIVE.getOrDefault(server, List.of()).size();
	}

	/** Persisted events awaiting restoration of a removed datapack dimension. */
	public static int orphanedRitualCount(MinecraftServer server) {
		loadPersisted(server);
		return ORPHANED.getOrDefault(server, List.of()).size();
	}

	/** Sum of currently held square ticket footprints; zero during the distant countdown. */
	public static int forcedChunkCount(MinecraftServer server) {
		loadPersisted(server);
		return ACTIVE.getOrDefault(server, List.of()).stream()
				.mapToInt(ritual -> ritual.ticketRadius < 0 ? 0
						: (ritual.ticketRadius * 2 + 1) * (ritual.ticketRadius * 2 + 1))
				.sum();
	}

	private static void loadPersisted(MinecraftServer server) {
		if (!LOADED.add(server)) return;
		List<Ritual> restored = new ArrayList<>();
		List<CelestialRuinSavedData.Snapshot> orphaned = new ArrayList<>();
		for (CelestialRuinSavedData.Snapshot snapshot : data(server).snapshots()) {
			Identifier dimension = Identifier.tryParse(snapshot.dimension());
			if (dimension == null) continue;
			ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, dimension);
			ServerLevel level = server.getLevel(key);
			if (level == null) {
				orphaned.add(snapshot);
				PersistentDimensionDiagnostics.record("celestial_ruin", snapshot.dimension());
				continue;
			}
			UUID caster;
			try {
				caster = UUID.fromString(snapshot.caster());
			} catch (IllegalArgumentException malformed) {
				continue;
			}
			BlockPos center = new BlockPos(snapshot.x(), snapshot.y(), snapshot.z());
			BoundedSphereCursor cursor = snapshot.detonated()
					? new BoundedSphereCursor(snapshot.cursor()) : null;
			restored.add(new Ritual(level, center, caster, snapshot.dark(), snapshot.expanded(),
					Math.clamp(snapshot.countdownRemaining(), 0, CelestialRuinRules.COUNTDOWN_TICKS),
					snapshot.detonated(), cursor, Math.clamp(snapshot.aftershockStep(), 0,
							CelestialRuinRules.aftershockTotalSteps()), snapshot.pendingPhase(),
					snapshot.pendingCursor(), Math.clamp(snapshot.pendingAftershockEnd(), 0,
							CelestialRuinRules.aftershockTotalSteps()), snapshot.bowlStep(), snapshot.pendingBowlEnd(), snapshot.rank()));
		}
		if (!restored.isEmpty()) ACTIVE.put(server, restored);
		if (!orphaned.isEmpty()) ORPHANED.put(server, List.copyOf(orphaned));
		persist(server);
	}

	private static CelestialRuinSavedData data(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(CelestialRuinSavedData.TYPE);
	}

	private static void persist(MinecraftServer server) {
		List<CelestialRuinSavedData.Snapshot> snapshots = new ArrayList<>(
				ORPHANED.getOrDefault(server, List.of()));
		snapshots.addAll(ACTIVE.getOrDefault(server, List.of()).stream().map(Ritual::snapshot).toList());
		data(server).replace(snapshots);
	}

	/** Durably records the next destructive window before any world mutation. */
	private static void checkpoint(MinecraftServer server) {
		persist(server);
		server.overworld().getDataStorage().saveAndJoin();
	}

	private static final class Ritual {
		private final ServerLevel level;
		private final BlockPos center;
		private final UUID caster;
		private final boolean dark;
		private final boolean expanded;
		private final int rank;
		private int countdownRemaining;
		private boolean detonated;
		private BoundedSphereCursor destruction;
		private int aftershockStep;
		private String pendingPhase;
		private BoundedSphereCursor.Snapshot pendingCursor;
		private int pendingAftershockEnd;
		// -1 keeps an already detonated sphere from an older save on its original cursor.
		private int bowlStep;
		private int pendingBowlEnd;
		private int ticketRadius = -1;
		private long lastTicketRefresh;

		private Ritual(ServerLevel level, BlockPos center, UUID caster, boolean dark, boolean expanded,
				int countdownRemaining,
				boolean detonated, BoundedSphereCursor destruction, int aftershockStep,
				String pendingPhase, BoundedSphereCursor.Snapshot pendingCursor,
				int pendingAftershockEnd, int bowlStep, int pendingBowlEnd, int rank) {
			this.rank = Math.clamp(rank, 0, 10);
			this.level = level;
			this.center = center;
			this.caster = caster;
			this.dark = dark;
			this.expanded = expanded;
			this.countdownRemaining = countdownRemaining;
			this.detonated = detonated;
			this.destruction = destruction;
			this.aftershockStep = aftershockStep;
			this.pendingPhase = pendingPhase == null ? "" : pendingPhase;
			this.pendingCursor = pendingCursor;
			this.pendingAftershockEnd = Math.max(aftershockStep, pendingAftershockEnd);
			this.bowlStep = Math.clamp(bowlStep, -1, CelestialRuinFront.CORE_COLUMNS);
			this.pendingBowlEnd = Math.clamp(pendingBowlEnd, 0, CelestialRuinFront.CORE_COLUMNS);
		}

		private void cancelWarning() {
			CelestialRuinFx.cancel(level, Vec3.atCenterOf(center), dark, rank);
		}

		private boolean tick() {
			ensureTicket();
			var borderDecision = com.powers.power.travel.WorldBoundaryRules.eventDecision(
					detonated, level.getWorldBorder().isWithinBounds(center));
			if (borderDecision == com.powers.power.travel.WorldBoundaryRules.EventDecision.CANCEL) {
				cancelWarning();
				removeTicket();
				return true;
			}
			if (countdownRemaining > 0) {
				int elapsed = CelestialRuinRules.COUNTDOWN_TICKS - countdownRemaining;
				if (elapsed % 10 == 0) {
					CastPalette.run(dark, () -> CelestialRuinFx.beam(level, Vec3.atCenterOf(center),
							CelestialRuinRules.BEAM_RADIUS, elapsed, rank));
				}
				CelestialRuinWarningRuntime.warnCaster(level, caster, elapsed);
				if (HeavenfallInfall.active(countdownRemaining)) {
					if (countdownRemaining == 100) checkpoint(level.getServer());
					var owner = level.getServer().getPlayerList().getPlayer(caster);
					if (owner != null && owner.level() == level && owner.isAlive() && !owner.isSpectator()) {
						HeavenfallInfall.pull(owner, center, countdownRemaining, rank, dark);
					}
				}
				countdownRemaining--;
				if (countdownRemaining > 0) return false;
			}
			if (CelestialRuinWarningRuntime.awaitingChunks(
					level, center, countdownRemaining, detonated, TICKET_RADIUS, dark, rank)) return false;
			if (!detonated) {
				pendingPhase = "detonation";
				checkpoint(level.getServer());
				detonate();
				destruction = new BoundedSphereCursor(CelestialRuinRules.BLAST_RADIUS);
				if (expanded) {
					destruction = new BoundedSphereCursor(destruction.preview(Integer.MAX_VALUE));
					bowlStep = 0;
					pendingBowlEnd = 0;
				}
				detonated = true;
				pendingPhase = "";
				pendingCursor = destruction.snapshot();
				checkpoint(level.getServer());
			}
			var policy = ResolvedPowerPolicy.resolve(level);
			if (!policy.allowTerrainDamage()) {
				CelestialRuinFx.cancel(level, Vec3.atCenterOf(center), dark, rank);
				removeTicket();
				return true;
			}
			destroyBatch(policy);
			if (!destruction.finished() || bowlStep >= 0 && bowlStep < CelestialRuinFront.CORE_COLUMNS
					|| aftershockStep < CelestialRuinRules.aftershockTotalSteps()) return false;
			CastPalette.run(dark, () -> CelestialRuinFx.finished(
					level, Vec3.atCenterOf(center), CelestialRuinRules.craterRadius(rank), rank));
			removeTicket();
			return true;
		}

		private void ensureTicket() {
			int requested = CelestialRuinTicketRules.radiusForCountdown(
					countdownRemaining, detonated, TICKET_RADIUS);
			long now = level.getGameTime();
			if (requested == ticketRadius && (requested < 0 || now - lastTicketRefresh < TICKET_TICKS / 2)) return;
			lastTicketRefresh = now;
			removeTicket();
			if (requested >= 0) {
				level.getChunkSource().addTicketWithRadius(TicketHolder.CELESTIAL_RUIN,
						ChunkPos.containing(center), requested);
				ticketRadius = requested;
			}
		}

		private void removeTicket() {
			if (ticketRadius < 0) return;
			level.getChunkSource().removeTicketWithRadius(TicketHolder.CELESTIAL_RUIN,
					ChunkPos.containing(center), ticketRadius);
			ticketRadius = -1;
		}

		private CelestialRuinSavedData.Snapshot snapshot() {
			BoundedSphereCursor.Snapshot cursor = destruction == null
					? new BoundedSphereCursor(CelestialRuinRules.BLAST_RADIUS).snapshot()
					: destruction.snapshot();
			return new CelestialRuinSavedData.Snapshot(level.dimension().identifier().toString(),
					center.getX(), center.getY(), center.getZ(), caster.toString(), countdownRemaining,
					detonated, cursor, aftershockStep, pendingPhase,
					pendingCursor == null ? cursor : pendingCursor, pendingAftershockEnd, dark, expanded,
					bowlStep, pendingBowlEnd, rank);
		}

		private void detonate() {
			Vec3 epicenter = Vec3.atCenterOf(center);
			CastPalette.run(dark, () -> CelestialRuinFx.detonates(
					level, epicenter, CelestialRuinRules.craterRadius(rank), rank));
			AABB bounds = CelestialRuinRules.damageBounds(
					epicenter, level.getMinY(), level.getMaxY()).inflate(300.0 * rank, 0, 300.0 * rank);
			List<LivingEntity> entities = BoundedEntityCandidates.living(level, bounds,
					CelestialRuinRules.ENTITY_LIMIT, Entity::isAlive,
						Comparator.comparingDouble((LivingEntity entity) -> entity.distanceToSqr(epicenter))
								.thenComparing(entity -> entity.getStringUUID()));
			for (LivingEntity entity : entities) {
				if (entity.isSpectator() || !PowerProtection.mayPowerDamage(null, entity)) continue;
				double distance = entity.position().distanceTo(epicenter)
						* CelestialRuinRules.DAMAGE_RADIUS / CelestialRuinRules.damageRadius(rank);
				float damage = CelestialRuinRules.damage(distance);
				// A ward may shatter on this hit. Checking for the ward afterwards would launch its owner.
				if (damage <= 0 || !entity.hurtServer(level, PowerDamage.celestialRuin(level), damage)) continue;
				if (!entity.isAlive() || SpellFieldManager.blocksForcedMovement(level, entity, caster)) continue;
				double force = CelestialRuinRules.impactImpulse(distance, entity instanceof ServerPlayer);
				if (force > 0.0) {
					Vec3 direction = entity.position().subtract(epicenter);
					double horizontal = Math.hypot(direction.x, direction.z);
					double x = horizontal < 1.0E-6 ? 0.0 : direction.x / horizontal;
					double z = horizontal < 1.0E-6 ? 0.0 : direction.z / horizontal;
					entity.push(x * force, Math.min(4.0, 0.6 + force * 0.18), z * force);
					entity.syncVelocity = true;
				}
			}
		}

		private void destroyBatch(ResolvedPowerPolicy policy) {
			// One write-ahead checkpoint covers both excavation streams. No preview volume allocation.
			boolean prepareCore = !destruction.finished() && (!"crater".equals(pendingPhase)
					|| pendingCursor == null || pendingCursor.equals(destruction.snapshot()));
			boolean prepareWave = aftershockStep < CelestialRuinRules.aftershockTotalSteps()
					&& pendingAftershockEnd <= aftershockStep;
			if (prepareCore) {
				pendingCursor = destruction.preview(CelestialRuinRules.BLOCKS_PER_TICK * JOURNAL_WINDOW_TICKS);
				pendingPhase = "crater";
			}
			if (prepareWave) {
				pendingAftershockEnd = Math.min(CelestialRuinRules.aftershockTotalSteps(),
						aftershockStep + CelestialRuinRules.AFTERSHOCK_WORK_PER_TICK * JOURNAL_WINDOW_TICKS);
			}
			boolean prepareBowl = bowlStep >= 0 && bowlStep < CelestialRuinFront.CORE_COLUMNS
					&& pendingBowlEnd <= bowlStep;
			if (prepareBowl) {
				pendingBowlEnd = Math.min(CelestialRuinFront.CORE_COLUMNS,
						bowlStep + CelestialRuinTerrain.COLUMNS_PER_TICK * JOURNAL_WINDOW_TICKS);
				pendingPhase = "bowl";
			}
			if (prepareCore || prepareWave || prepareBowl) checkpoint(level.getServer());
			var terrain = new CelestialRuinTerrain(level, center, expanded, policy, rank);
			if (aftershockStep < pendingAftershockEnd) {
				aftershockStep = terrain.shock(aftershockStep, pendingAftershockEnd, bowlStep);
			}
			if (bowlStep >= 0 && bowlStep < pendingBowlEnd) {
				bowlStep = terrain.bowl(bowlStep, pendingBowlEnd);
			}
			if (!destruction.finished()) terrain.crater(destruction, pendingCursor);
		}
	}
}
