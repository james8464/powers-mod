package com.powers.power.artifact;

import com.powers.fx.CastPalette;
import com.powers.fx.VisualLightning;
import com.powers.PowersEntities;
import com.powers.entity.AbstractPlayerLikeMob;
import com.powers.entity.LongLivedSummonRecord;
import com.powers.fx.PowerFx;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.protection.PowerProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Creates and indexes bounded owner-aware darkness and radiant guardians. */
public final class ArtifactGuardianSummons {
	private static final int NORMAL_LIFETIME = 20 * 60 * 3;
	private static final int ELITE_LIFETIME = 20 * 60;
	private static final Map<UUID, Set<UUID>> NORMAL_BY_OWNER = new HashMap<>();
	private static final Map<UUID, Set<UUID>> ELITE_BY_OWNER = new HashMap<>();
	private static final Set<UUID> LOADED = new HashSet<>();
	private static long lifecycleIndexRebuilds;
	private static long runtimeRebinds;

	private ArtifactGuardianSummons() {
	}

	public static int summon(ServerPlayer caster, ArtifactAlignment alignment,
			int requested, boolean elite, LivingEntity forcedTarget, boolean owned) {
		return summonLiving(caster, caster, alignment, requested, elite, forcedTarget, owned);
	}

	static int summon(ServerPlayer caster, ArtifactDominionRules.Binding binding, int requested, boolean elite) {
		return summonLiving(caster, caster, binding, requested, elite, null, true);
	}

	/** Entity-safe entry retaining the authoritative owner for external ritual protection. */
	public static int summonLiving(LivingEntity caster, ServerPlayer actor, ArtifactAlignment alignment,
			int requested, boolean elite, LivingEntity forcedTarget, boolean owned) {
		return summonLiving(caster, actor, ArtifactDominionRules.Binding.direct(alignment),
				requested, elite, forcedTarget, owned);
	}

	private static int summonLiving(LivingEntity caster, ServerPlayer actor, ArtifactDominionRules.Binding binding,
			int requested, boolean elite, LivingEntity forcedTarget, boolean owned) {
		var alignment = binding.effect();
		ServerLevel level = (ServerLevel) caster.level();
		if (com.powers.realm.MiddleworldOutpostManager.protects(level)
				|| PowerProtection.isSafeZone(level, caster.position())
				|| !PowerProtection.mayRitual(actor, level, caster.blockPosition())) return 0;
		Map<UUID, Set<UUID>> index = elite ? ELITE_BY_OWNER : NORMAL_BY_OWNER;
		UUID ownerId = owned ? caster.getUUID() : null;
		Set<UUID> existing = ownerId == null ? Set.of()
				: index.computeIfAbsent(ownerId, ignored -> new HashSet<>());
		int allowed = ArtifactDominionRules.guardiansToSpawn(requested, existing.size(), elite);
		allowed = Math.min(allowed, Math.max(0,
				ArtifactDominionRules.MAX_LOADED_GUARDIANS - LOADED.size()));
		int spawned = 0;
		for (int attempt = 0; attempt < allowed * 4 && spawned < allowed; attempt++) {
			BlockPos spawnPos = radialSpawn(level, caster, attempt, allowed);
			if (spawnPos == null || PowerProtection.isSafeZone(level, net.minecraft.world.phys.Vec3.atBottomCenterOf(spawnPos))
					|| !PowerProtection.mayRitual(actor, level, spawnPos)) continue;
			AbstractPlayerLikeMob guardian = alignment == ArtifactAlignment.DARKNESS
					? PowersEntities.DARKNESS_CREATURE.create(level, EntitySpawnReason.MOB_SUMMONED)
					: PowersEntities.RADIANT_SENTINEL.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (guardian == null) continue;
			guardian.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
			guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos),
					EntitySpawnReason.MOB_SUMMONED, null);
			guardian.configureGuardian(ownerId,
					elite ? ELITE_LIFETIME : NORMAL_LIFETIME, elite, binding.source());
			if (forcedTarget != null) guardian.setTarget(forcedTarget);
			if (!level.addFreshEntity(guardian) || guardian.isRemoved()) continue;
			// A chunk can accept pending entity data before tracking starts. Only
			// the lifecycle callback may reserve global and per-owner capacity.
			if (!isIndexed(guardian.getUUID())) {
				guardian.discard();
				continue;
			}
			VisualLightning.spawn(level, guardian.position());
			arrival(level, guardian, alignment, elite);
			spawned++;
		}
		if (ownerId != null && existing.isEmpty()) index.remove(ownerId);
		return spawned;
	}

	private static void arrival(ServerLevel level, AbstractPlayerLikeMob guardian,
			ArtifactAlignment alignment, boolean elite) {
		int color = alignment == ArtifactAlignment.DARKNESS ? CastPalette.DARK : 0xFFE89B;
		PowerFx.rune(level, guardian.position(), elite ? 3.0 : 1.7, color, elite ? 44 : 26, 0.0);
		PowerFx.spiral(level, guardian.position(), elite ? 1.8 : 0.8, elite ? 5.0 : 2.5,
				alignment == ArtifactAlignment.DARKNESS ? CastPalette.THORN : 0xFFFFFF,
				elite ? 42 : 22, Math.PI / 8.0);
	}

	private static BlockPos radialSpawn(ServerLevel level, LivingEntity caster, int attempt, int requested) {
		double angle = (attempt + level.getRandom().nextDouble()) * Math.PI * 2.0
				/ Math.max(1, requested);
		int x = caster.getBlockX() + (int) Math.round(Math.cos(angle) * (3.0 + attempt % 3));
		int z = caster.getBlockZ() + (int) Math.round(Math.sin(angle) * (3.0 + attempt % 3));
		BlockPos around = new BlockPos(x, caster.getBlockY(), z);
		if (!level.isPositionEntityTicking(around)) return null;
		for (int offset = 3; offset >= -5; offset--) {
			BlockPos feet = around.offset(0, offset, 0);
			BlockPos floor = feet.below();
			if (level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir()
					&& level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) return feet;
		}
		return null;
	}

	/** Atomically replaces derived membership when a loaded guardian changes owner or tier. */
	public static void rebindLoaded(AbstractPlayerLikeMob guardian, Runnable authoritativeMutation) {
		boolean loaded = guardian.level() instanceof ServerLevel level
				&& level.getEntity(guardian.getUUID()) == guardian;
		if (loaded) untrackLoaded(guardian);
		authoritativeMutation.run();
		if (loaded && !guardian.isRemoved()) trackLoaded(guardian, false);
	}

	/** Rebuilds loaded-session caps after chunk loads and server restarts. */
	public static void trackLoaded(AbstractPlayerLikeMob guardian) {
		trackLoaded(guardian, true);
	}

	private static void trackLoaded(AbstractPlayerLikeMob guardian, boolean lifecycleLoad) {
		LongLivedSummonRecord record = guardian.summonRecord();
		if (record == null || LOADED.contains(guardian.getUUID())) return;
		if (record.expiredAt(guardian.level().getGameTime())) {
			guardian.discard();
			return;
		}
		UUID owner = guardian.guardianOwner();
		Map<UUID, Set<UUID>> index = guardian.eliteGuardian() ? ELITE_BY_OWNER : NORMAL_BY_OWNER;
		Set<UUID> owned = owner == null ? null : index.computeIfAbsent(owner, ignored -> new HashSet<>());
		int ownedCount = owned == null ? 0 : owned.size();
		if (!ArtifactDominionRules.guardianCanLoad(LOADED.size(), ownedCount,
				guardian.eliteGuardian())) {
			if (owned != null && owned.isEmpty()) index.remove(owner);
			guardian.discard();
			return;
		}
		LOADED.add(guardian.getUUID());
		if (lifecycleLoad) lifecycleIndexRebuilds++;
		else runtimeRebinds++;
		if (owned != null) owned.add(guardian.getUUID());
	}

	/** Chunk unloads release active-work capacity; a later load is revalidated. */
	public static void untrackLoaded(AbstractPlayerLikeMob guardian) {
		UUID id = guardian.getUUID();
		if (!LOADED.remove(id)) return;
		UUID owner = guardian.guardianOwner();
		if (owner == null) return;
		Map<UUID, Set<UUID>> index = guardian.eliteGuardian() ? ELITE_BY_OWNER : NORMAL_BY_OWNER;
		Set<UUID> owned = index.get(owner);
		if (owned != null && owned.remove(id) && owned.isEmpty()) index.remove(owner);
	}

	public static void clear() {
		NORMAL_BY_OWNER.clear();
		ELITE_BY_OWNER.clear();
		LOADED.clear();
		lifecycleIndexRebuilds = 0;
		runtimeRebinds = 0;
	}

	/** Revokes loaded owned guardians immediately; unloaded ones fail closed on their next AI tick. */
	public static void revokeOwner(MinecraftServer server, UUID ownerId, ArtifactAlignment alignment) {
		revokeTier(server, ownerId, alignment, NORMAL_BY_OWNER.get(ownerId));
		revokeTier(server, ownerId, alignment, ELITE_BY_OWNER.get(ownerId));
	}

	private static void revokeTier(MinecraftServer server, UUID ownerId, ArtifactAlignment alignment,
			Set<UUID> owned) {
		if (owned == null || owned.isEmpty()) return;
		// Discard can synchronously untrack the guardian. Snapshot only this owner's tier.
		for (UUID entityId : Set.copyOf(owned)) {
			for (ServerLevel level : server.getAllLevels()) {
				if (!(level.getEntity(entityId) instanceof AbstractPlayerLikeMob guardian)) continue;
				if (ownerId.equals(guardian.guardianOwner()) && guardian.guardianSource() == alignment) {
					guardian.discard();
					untrackLoaded(guardian);
				}
				break;
			}
		}
	}

	public static int indexedGuardianCount() {
		return LOADED.size();
	}

	/** Read-only diagnostic for one finite summon without exposing mutable index state. */
	public static boolean isIndexed(UUID guardianId) {
		return LOADED.contains(guardianId);
	}

	/** Read-only owner-tier count used by diagnostics and live cap verification. */
	public static int ownedGuardianCount(UUID ownerId, boolean elite) {
		Set<UUID> owned = (elite ? ELITE_BY_OWNER : NORMAL_BY_OWNER).get(ownerId);
		return owned == null ? 0 : owned.size();
	}

	/** Monotonic session diagnostic proving one derived-index insert per accepted entity load. */
	public static long lifecycleIndexRebuildCount() {
		return lifecycleIndexRebuilds;
	}

	/** Runtime natural conversion or owner/tier rebinds, separate from load reconstruction. */
	public static long runtimeRebindCount() {
		return runtimeRebinds;
	}
}
