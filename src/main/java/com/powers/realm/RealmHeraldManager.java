package com.powers.realm;

import com.powers.fx.VisualLightning;
import com.powers.PowersEntities;
import com.powers.PowersSounds;
import com.powers.entity.RealmHerald;
import com.powers.fx.PowerFx;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import com.powers.time.TemporalClocks;
import com.powers.time.TemporalSubsystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;

/** Spawns at most one persistent Herald in each completed, loaded realm court. */
public final class RealmHeraldManager {
	/** Bounded cadence outcome used by diagnostics and live acceptance. */
	public enum TickResult {
		PARKED,
		NOT_DUE,
		LANDMARK_INCOMPLETE,
		CHUNK_UNLOADED,
		ALREADY_PRESENT,
		COOLDOWN,
		CREATION_FAILED,
		SPAWN_FAILED,
		SPAWNED
	}

	private RealmHeraldManager() {
	}

	public static TickResult tick(ServerLevel level, RealmKind kind) {
		if (!TemporalClocks.worldAdvances(level.getServer(), TemporalSubsystem.REALM_CYCLES)) {
			return TickResult.PARKED;
		}
		if (!TemporalClocks.worldPulse(level.getServer(), level, 20L,
				TemporalSubsystem.REALM_CYCLES)) return TickResult.NOT_DUE;
		MemorySite court = RealmLayout.sites(kind).stream()
				.filter(site -> site.landmarkType() == RealmLandmarkType.HERALD_COURT)
				.findFirst().orElseThrow();
		String dimension = level.dimension().identifier().toString();
		// No construction checkpoint is needed. Only a fully loaded court can host a herald.
		BlockPos center = new BlockPos(court.x(), RealmTerrain.arrivalY(level, court.x(), court.z()), court.z());
		if (!LoadedChunks.contains(level, center)) return TickResult.CHUNK_UNLOADED;
		var nearby = BoundedEntityCandidates.ofClass(level, RealmHerald.class,
				new net.minecraft.world.phys.AABB(center).inflate(96.0), 1, RealmHerald::isAlive);
		if (!nearby.isEmpty()) return TickResult.ALREADY_PRESENT;
		RealmHeraldSavedData heralds = level.getServer().overworld().getDataStorage()
				.computeIfAbsent(RealmHeraldSavedData.TYPE);
		if (!heralds.maySpawn(dimension, level.getGameTime())) return TickResult.COOLDOWN;
		// Older saves left a persistent Herald on the bedrock under the
		// force floor, below the ordinary 96-block presence check.
		if (center.getY() > level.getMinY() + 97
				&& RealmTerrain.hasForceFloor(level, center)) {
			var bedrock = new net.minecraft.world.phys.AABB(center.atY(level.getMinY() + 1)).inflate(96, 1, 96);
			var stranded = BoundedEntityCandidates.ofClass(level, RealmHerald.class, bedrock, 8,
					boss -> boss.isAlive() && boss.isCourtEncounter() && boss.realmKind() == kind);
			if (!stranded.isEmpty()) {
				var boss = stranded.getFirst();
				boss.getNavigation().stop();
				boss.teleportTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
				return TickResult.ALREADY_PRESENT;
			}
		}
		RealmHerald herald = (kind == RealmKind.LIGHT
				? PowersEntities.LIGHT_HERALD : PowersEntities.DARK_HERALD)
				.create(level, EntitySpawnReason.EVENT);
		if (herald == null) return TickResult.CREATION_FAILED;
		herald.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
		herald.finalizeSpawn(level, level.getCurrentDifficultyAt(center),
				EntitySpawnReason.EVENT, null);
		herald.beginCourtEncounter();
		if (!level.addFreshEntity(herald)) return TickResult.SPAWN_FAILED;
		VisualLightning.spawn(level, herald.position());
		int color = kind == RealmKind.LIGHT ? 0xFFF2A8 : com.powers.fx.CastPalette.THORN;
		PowerFx.eventRune(level, herald.position(), 7.0, color, 64, 0.0);
		PowerFx.eventSpiral(level, herald.position(), 2.0, 9.0, color, 54, 0.0);
		PowerFx.sound(level, herald.position(), kind == RealmKind.LIGHT
				? PowersSounds.LIGHT_CHORUS : PowersSounds.DARK_WHISPER, 3.0F,
				kind == RealmKind.LIGHT ? 0.65F : 0.35F);
		return TickResult.SPAWNED;
	}
}
