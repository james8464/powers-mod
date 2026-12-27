package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.entity.KingdomDefender;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayList;
import java.util.List;

/** Found each gate watch and market once. A resident can leave its post without being duplicated. */
public final class KingdomDefenderPosts {
	private static final ResourceKey<Level> MIDDLEWORLD = ResourceKey.create(Registries.DIMENSION,
			PowersMod.id("middleworld"));
	private static final List<Post> POSTS = posts();

	private record Hearth(BlockPos feet, boolean sheep, String id) {
		Hearth(int x,int z,boolean sheep) {
			this(new BlockPos(ColourKingdom.HUB_X+x,65,ColourKingdom.HUB_Z+z),sheep,"hearth_"+x+"_"+z);
		}
	}
	private static final List<Hearth> HEARTHS = List.of(
			new Hearth(14,23,false), new Hearth(-13,23,false), new Hearth(24,-15,false),
			new Hearth(14,-24,false), new Hearth(-24,14,false), new Hearth(-14,-23,false),
			new Hearth(-61,21,true), new Hearth(-63,19,true));

	private KingdomDefenderPosts() {}

	record Post(ColourKingdom kingdom, BlockPos feet, boolean guard, String id) {}

	static List<Post> posts() {
		var posts = new ArrayList<Post>();
		for (var kingdom : ColourKingdom.ALL) {
			// Four streets rotated around the keep. Each has two watches and two trading posts.
			for (int side = 0; side < 4; side++) {
				add(posts, kingdom, side, 6, 135, true);
				add(posts, kingdom, side, -6, 124, false);
				add(posts, kingdom, side, 5, 218, true);
				add(posts, kingdom, side, 6, 201, false);
			}
		}
		return List.copyOf(posts);
	}

	private static void add(List<Post> posts, ColourKingdom kingdom, int side, int x, int z, boolean guard) {
		for (int n = 0; n < side; n++) {
			int oldX = x;
			x = -z;
			z = oldX;
		}
		posts.add(new Post(kingdom, new BlockPos(kingdom.x() + x, 65, kingdom.z() + z),
				guard, "kingdom_" + kingdom.id() + "_" + x + "_" + z));
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) return;
		var level = server.getLevel(MIDDLEWORLD);
		if (level == null || level.players().isEmpty() || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		int budget = 4;
		for (var home : HEARTHS) {
			var pos = home.feet();
			if (!LoadedChunks.contains(level,pos) || !vacant(level,progress,home.id(),pos)) continue;
			Mob mob = home.sheep() ? EntityTypes.SHEEP.create(level,EntitySpawnReason.STRUCTURE)
					: EntityTypes.VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
			if (place(level,pos,mob) && level.addFreshEntity(mob)) {
				progress.complete(level.dimension().identifier().toString(),home.id());
				if (--budget==0) return;
			}
		}
		for (var post : POSTS) {
			if (LoadedChunks.contains(level, post.feet()) && settle(level, post, progress) && --budget == 0) return;
		}
	}

	static boolean settle(ServerLevel level, Post post, RealmLandmarkSavedData progress) {
		String dimension = level.dimension().identifier().toString();
		BlockPos pos = post.feet();
		if (!vacant(level,progress,post.id(),pos)) return false;
		Mob resident = post.guard() ? PowersEntities.KINGDOM_DEFENDER.create(level, EntitySpawnReason.STRUCTURE)
				: EntityTypes.VILLAGER.create(level, EntitySpawnReason.STRUCTURE);
		if (!place(level,pos,resident)) return false;
		if (resident instanceof KingdomDefender guard) {
			guard.setKingdom(post.kingdom());
			guard.setHomeTo(pos, 22);
		} else if (resident instanceof Villager trader) {
			var craft = switch (post.kingdom()) {
				case RED -> VillagerProfession.WEAPONSMITH;
				case ORANGE -> VillagerProfession.SHEPHERD;
				case YELLOW -> VillagerProfession.FARMER;
				case GREEN -> VillagerProfession.FLETCHER;
				case BLUE -> VillagerProfession.FISHERMAN;
				case INDIGO -> VillagerProfession.CARTOGRAPHER;
				case VIOLET -> VillagerProfession.CLERIC;
			};
			trader.setVillagerData(trader.getVillagerData().withProfession(level.registryAccess(), craft));
			// An established vendor keeps its trade while it looks for an available workstation.
			trader.setVillagerXp(1);
		}
		if (!level.addFreshEntity(resident)) return false;
		progress.complete(dimension, post.id());
		return true;
	}

	private static boolean vacant(ServerLevel level, RealmLandmarkSavedData progress, String id, BlockPos pos) {
		return !progress.isComplete(level.dimension().identifier().toString(),id)
				&& level.getBlockState(pos.below()).isSolidRender()
				&& level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
	}

	private static boolean place(ServerLevel level, BlockPos pos, Mob resident) {
		if (resident == null) return false;
		resident.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
		if (!level.noCollision(resident)) return false;
		resident.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		resident.setPersistenceRequired();
		return true;
	}
}
