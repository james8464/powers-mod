package com.powers.realm;

import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Maintains Archivists and dream weather. Libraries and roads belong to the terrain generator. */
public final class MiddleworldOutpostManager {
	private static final ResourceKey<Level> MIDDLEWORLD = ResourceKey.create(Registries.DIMENSION,
			PowersMod.id("middleworld"));

	public static boolean protects(Level level) {
		return level.dimension().equals(MIDDLEWORLD);
	}

	private MiddleworldOutpostManager() {
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 2 != 0) return;
		ServerLevel level = server.getLevel(MIDDLEWORLD);
		if (level == null || level.players().isEmpty()) return;
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		if (server.getTickCount() % 20 == 0) {
			RealmResidents.tick(level, progress);
			FirstVesselArchive.visit(level, progress);
		}
		String dimension = level.dimension().identifier().toString();
		for (MiddleworldOutpostRules.Outpost outpost : MiddleworldOutpostRules.outposts()) {
			BlockPos center = new BlockPos(outpost.x(), RealmTerrain.provisionalArrivalY(level), outpost.z());
			if (!LoadedChunks.contains(level, center)) continue;
			if (!progress.isComplete(dimension, outpost.id())) progress.complete(dimension, outpost.id());
			ensureArchivist(level, outpost);
		}
		if (server.getTickCount() % 40 == 0) dreamWeather(level);
	}

	private static void ensureArchivist(ServerLevel level, MiddleworldOutpostRules.Outpost outpost) {
		if (ArchivistLifecycle.data(level).occupied(outpost.id())) return;
		BlockPos center = new BlockPos(outpost.x(), RealmTerrain.arrivalY(level, outpost.x(), outpost.z()), outpost.z());
		Villager archivist = EntityTypes.VILLAGER.create(level, EntitySpawnReason.EVENT);
		if (archivist == null) return;
		archivist.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
		archivist.setCustomName(Component.translatable("entity.powers.archivist"));
		archivist.setCustomNameVisible(true);
		archivist.setNoAi(true);
		archivist.setPersistenceRequired();
		archivist.addTag(ArchivistLifecycle.TAG_PREFIX + outpost.id());
		if (level.addFreshEntity(archivist)) ArchivistLifecycle.loaded(archivist, level);
	}

	private static void dreamWeather(ServerLevel level) {
		MiddleworldOutpostRules.DreamWeather weather = MiddleworldOutpostRules.weatherAt(level.getGameTime());
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || player.isInvisible() || !player.isAlive()
					|| !MiddleworldOutpostRules.inWeather(player.getX(),player.getY(),player.getZ())) continue;
			Vec3 position = player.position().add(0.0, 1.0, 0.0);
			switch (weather) {
				case STILL -> PowerFx.coloredBurst(level, position, 0xBCDFFF, 1, 4.0);
				case MOTES -> PowerFx.coloredBurst(level, position, 0x7CDCC9, 4, 5.0);
				case ECHOES -> PowerFx.rune(level, position, 1.6, 0xF6DA9A, 8, 0.0);
			}
		}
	}
}
