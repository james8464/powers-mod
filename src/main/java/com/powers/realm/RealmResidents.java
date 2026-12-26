package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayList;
import java.util.List;

/** Founding villagers and road patrols. A persistent post is filled only once, even if its resident moves. */
final class RealmResidents {
	private static final List<Post> VILLAGERS = homes();
	private static final List<Post> GUARDS = patrols();

	private RealmResidents() {}

	private record Post(int x, int z, String name) {
		Post(int x, int z) {
			this(x, z, "resident_" + x + "_" + z);
		}
	}

	private static List<Post> homes() {
		var posts = new ArrayList<Post>();
		for (int sign : new int[]{-1, 1}) {
			for (int z : new int[]{-11, 21, 36, 68, 95, 136, 152}) posts.add(new Post(8 + sign * 3, z));
			for (int z : new int[]{-11, 30, 43}) posts.add(new Post(8 + sign * 25, z));
			for (int x : new int[]{61, 114, 185, 306}) posts.add(new Post(8 + sign * x, 10));
			posts.add(new Post(8 + sign * 8, -85));
		}
		return List.copyOf(posts);
	}

	private static List<Post> patrols() {
		var posts = new ArrayList<Post>();
		for (int sign : new int[]{-1, 1}) for (int r = 36; r <= 1000; r += 76) {
			for (int offset : new int[]{-3, 3}) {
				posts.add(new Post(8 + sign * r, 8 + offset));
				posts.add(new Post(8 + offset, 8 + sign * r));
			}
		}
		return List.copyOf(posts);
	}

	static void tick(ServerLevel level, RealmLandmarkSavedData progress) {
		if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
		var realm = RealmAtlas.of(level);
		boolean village = realm == RealmAtlas.BETWEEN;
		if (realm == null || !village && (level.getDifficulty() == Difficulty.PEACEFUL
				|| !level.getGameRules().get(GameRules.SPAWN_MONSTERS))) return;
		String dimension = level.dimension().identifier().toString();
		int budget = 4;
		for (var site : village ? VILLAGERS : GUARDS) {
			if (progress.isComplete(dimension, site.name())) continue;
			int y = level.getChunkSource().getGenerator() instanceof RealmGenerator ? 65 : level.getMinY() + 1;
			var pos = new BlockPos(site.x(), y, site.z());
			if (!LoadedChunks.contains(level, pos) || !level.getBlockState(pos.below()).isSolidRender()
					|| !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) continue;
			Mob resident = switch (realm) {
				case BETWEEN -> EntityTypes.VILLAGER.create(level, EntitySpawnReason.STRUCTURE);
				case LIGHT -> PowersEntities.RADIANT_SENTINEL.create(level, EntitySpawnReason.STRUCTURE);
				case DARK -> PowersEntities.DARKNESS_CREATURE.create(level, EntitySpawnReason.STRUCTURE);
			};
			if (resident == null) continue;
			resident.setPos(site.x() + .5, y, site.z() + .5);
			if (!level.noCollision(resident)) continue;
			resident.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			resident.setPersistenceRequired();
			if (level.addFreshEntity(resident)) progress.complete(dimension, site.name());
			if (--budget == 0) return;
		}
	}
}
