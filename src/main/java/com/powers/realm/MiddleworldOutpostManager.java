package com.powers.realm;

import com.powers.PowersMod;
import com.powers.PowersBlocks;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Builds compact loaded Middleworld libraries and their neutral non-trading Archivists. */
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
		int remaining = MiddleworldOutpostRules.maxBlocksPerPulse();
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		if (server.getTickCount() % 20 == 0) {
			RealmResidents.tick(level, progress);
			FirstVesselArchive.visit(level, progress);
		}
		String dimension = level.dimension().identifier().toString();
		for (MiddleworldOutpostRules.Outpost outpost : MiddleworldOutpostRules.outposts()) {
			BlockPos center = new BlockPos(outpost.x(), RealmTerrain.provisionalArrivalY(level), outpost.z());
			if (!LoadedChunks.contains(level, center)) continue;
			if (!progress.isComplete(dimension, outpost.id())
					&& routeLoaded(level, outpost)) {
				remaining -= buildLibrary(level, outpost, remaining, progress);
				remaining -= buildRoad(level, outpost, remaining);
				if (remaining > 0) progress.complete(dimension, outpost.id());
			}
			ensureArchivist(level, outpost);
			if (remaining <= 0) break;
		}
		if (server.getTickCount() % 40 == 0) dreamWeather(level);
	}

	private static boolean routeLoaded(ServerLevel level, MiddleworldOutpostRules.Outpost outpost) {
		int entryX = (int) RealmLayout.ENTRY_X, entryZ = (int) RealmLayout.ENTRY_Z;
		for (int x = (Math.min(entryX, outpost.x()) - 8) >> 4; x <= (Math.max(entryX, outpost.x()) + 8) >> 4; x++) {
			for (int z = (Math.min(entryZ, outpost.z()) - 8) >> 4; z <= (Math.max(entryZ, outpost.z()) + 8) >> 4; z++) {
				if (!level.hasChunk(x, z)) return false;
			}
		}
		return true;
	}

	private static int floor(ServerLevel level) {
		return level.getChunkSource().getGenerator() instanceof com.powers.realm.worldgen.RealmGenerator
				? 64 : level.getMinY();
	}

	private static int buildLibrary(ServerLevel level, MiddleworldOutpostRules.Outpost outpost, int remaining,
			RealmLandmarkSavedData progress) {
		int edits = 0;
		// The atlas and legacy flat world have different road levels. Player builds must never move this anchor upward.
		BlockPos origin = new BlockPos(outpost.x(), floor(level), outpost.z());
		var plan = MiddleworldLibrary.plan(outpost.id());
		int next = progress.libraryOffset(outpost.id());
		int firstBlocked = plan.size();
		while (next < plan.size() && edits < remaining) {
			var tile = plan.get(next++);
			BlockPos pos = origin.offset(tile.offset());
			var existing = level.getBlockState(pos);
			if (tile.offset().getY() == 0 ? !existing.is(PowersBlocks.PURE_LIGHT) : !existing.isAir()) continue;
			var state = tile.material().defaultBlockState();
			if (level.isUnobstructed(state, pos, net.minecraft.world.phys.shapes.CollisionContext.empty())
					&& level.setBlock(pos, state, 3)) {
				edits++;
			} else {
				// Give moving occupants a chance to clear their tile on the next pulse.
				firstBlocked = Math.min(firstBlocked, next - 1);
			}
		}
		progress.libraryOffset(outpost.id(), Math.min(next, firstBlocked));
		return edits;
	}

	private static int buildRoad(ServerLevel level, MiddleworldOutpostRules.Outpost outpost, int remaining) {
		int edits = 0;
		int y = floor(level);
		int x = (int) RealmLayout.ENTRY_X;
		int z = (int) RealmLayout.ENTRY_Z;
		while (x != outpost.x() && edits < remaining) {
			x += Integer.signum(outpost.x() - x);
			edits += placeRoadBlock(level, new BlockPos(x, y, z));
		}
		while (z != outpost.z() && edits < remaining) {
			z += Integer.signum(outpost.z() - z);
			edits += placeRoadBlock(level, new BlockPos(x, y, z));
		}
		return edits;
	}

	private static int placeRoadBlock(ServerLevel level, BlockPos position) {
		if (!LoadedChunks.contains(level, position) || !level.getBlockState(position).is(PowersBlocks.PURE_LIGHT)) return 0;
		// The old amethyst path disabled travel magic at the shared arrival point.
		level.setBlock(position, Blocks.DARK_PRISMARINE.defaultBlockState(), 3);
		return 1;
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
			Vec3 position = player.position().add(0.0, 1.0, 0.0);
			switch (weather) {
				case STILL -> PowerFx.coloredBurst(level, position, 0xBCDFFF, 1, 4.0);
				case MOTES -> PowerFx.coloredBurst(level, position, 0x7CDCC9, 4, 5.0);
				case ECHOES -> PowerFx.rune(level, position, 1.6, 0xF6DA9A, 8, 0.0);
			}
		}
	}
}
