package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.entity.KingdomDefender;
import com.powers.entity.KingdomMerchant;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Found each gate watch and market once. A resident can leave its post without being duplicated. */
public final class KingdomDefenderPosts {
	private static final ResourceKey<Level> MIDDLEWORLD = ResourceKey.create(Registries.DIMENSION,
			PowersMod.id("middleworld"));
	private static final List<Post> POSTS = posts();

	// Keep the original foundation ids. Loading an old square must never duplicate a trader.
	static final List<Post> ENVOYS = List.of(
			envoy(ColourKingdom.RED, -5, -23), envoy(ColourKingdom.ORANGE, 14, -24),
			envoy(ColourKingdom.YELLOW, 24, -15), envoy(ColourKingdom.GREEN, 14, 23),
			envoy(ColourKingdom.BLUE, -13, 23), envoy(ColourKingdom.INDIGO, -24, 14),
			envoy(ColourKingdom.VIOLET, -14, -23));

	private static Post envoy(ColourKingdom kingdom, int x, int z) {
		return new Post(kingdom, new BlockPos(ColourKingdom.HUB_X+x,65,ColourKingdom.HUB_Z+z),
				false, "hearth_"+x+"_"+z);
	}

	private static final List<BlockPos> FOLD = List.of(
			new BlockPos(ColourKingdom.HUB_X-61,65,ColourKingdom.HUB_Z+21),
			new BlockPos(ColourKingdom.HUB_X-63,65,ColourKingdom.HUB_Z+19));
	static final BlockPos BIRCH_GATE = new BlockPos(ColourKingdom.HUB_X+75,65,ColourKingdom.HUB_Z-25);
	private static final String WEST_PIG = "hearth_orange_pig_west", EAST_PIG = "hearth_orange_pig_east";

	private KingdomDefenderPosts() {}

	record Post(ColourKingdom kingdom, BlockPos feet, boolean guard, String id, boolean sentry) {
		Post(ColourKingdom kingdom, BlockPos feet, boolean guard, String id) {
			this(kingdom, feet, guard, id, false);
		}
	}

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
		for (int sign : new int[]{-1, 1}) {
			String side = sign < 0 ? "_west" : "_east";
			posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(946 + 3 * sign, 99, -3474),
					true, "larkspur_gate" + side, true));
			posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(946 + 14 * sign, 116, -3488),
					true, "larkspur_wall" + side, true));
			posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(946 + 4 * sign, 99, -3533),
					true, "larkspur_dais" + side, true));
		}
		posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(831, 86, -3106),
				true, "yellow_border_west", true));
		posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(837, 86, -3106),
				true, "yellow_border_east", true));
		posts.add(new Post(ColourKingdom.YELLOW, new BlockPos(832, 86, -3141),
				true, "yellow_border_map", true));
		posts.add(new Post(ColourKingdom.GREEN, new BlockPos(1492,69,-1599), true, "canopy_float_west", true));
		posts.add(new Post(ColourKingdom.GREEN, new BlockPos(1500,69,-1599), true, "canopy_float_east", true));
		posts.add(new Post(ColourKingdom.VIOLET, new BlockPos(-1024,87,-3900), true, "irisfall_fault_west", true));
		posts.add(new Post(ColourKingdom.VIOLET, new BlockPos(-1000,87,-3922), true, "irisfall_fault_east", true));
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
		if (level == null) return;
		KingdomDistress.tick(level);
		KeepersEscape.trace(level);
		if (level.players().isEmpty() || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		KingdomPopulation.tick(level, progress);
		int budget = 4 - RefugeResidents.found(level, progress);
		budget-=IrisfallPromise.settle(level,progress,budget);
		if (budget<=0) return;
		for (var envoy : ENVOYS) {
			if (settle(level,envoy,progress) && --budget==0) return;
		}
		for (var pos : FOLD) {
			if (!LoadedChunks.contains(level,pos)) continue;
			String id="hearth_"+(pos.getX()-ColourKingdom.HUB_X)+"_"+(pos.getZ()-ColourKingdom.HUB_Z);
			if (!vacant(level,progress,id,pos)) continue;
			var sheep=EntityTypes.SHEEP.create(level,EntitySpawnReason.STRUCTURE);
			if (place(level,pos,sheep) && level.addFreshEntity(sheep)) {
				progress.complete(level.dimension().identifier().toString(),id);
				if (--budget==0) return;
			}
		}
		if (level.isPositionEntityTicking(BIRCH_GATE)) {
			budget -= pigs(level, progress, BIRCH_GATE, budget);
			if (budget == 0) return;
		}
		for (var post : POSTS) {
			if (settle(level, post, progress) && --budget == 0) return;
		}
	}

	// The gate, trough, bedding and entire rail run fit in a single Hub chunk.
	// Only a successfully placed pig earns a marker. A lost one stays lost.
	static int pigs(ServerLevel level, RealmLandmarkSavedData progress, BlockPos gate, int budget) {
		String dimension = level.dimension().identifier().toString();
		if (budget < 1 || progress.isComplete(dimension, WEST_PIG) && progress.isComplete(dimension, EAST_PIG)
				|| !LoadedChunks.contains(level, gate)) return 0;
		var state = level.getBlockState(gate);
		if (!state.is(Blocks.BIRCH_FENCE_GATE) || state.getValue(BlockStateProperties.OPEN)
				|| state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()!=Direction.Axis.Z
				|| !LoadedChunks.insideWorld(level, new AABB(gate.offset(-3,-1,-5)).expandTowards(6,2,5).deflate(.01))
				|| !level.getBlockState(gate.offset(0,-1,-4)).is(Blocks.WATER_CAULDRON)
				|| !level.getBlockState(gate.offset(-1,-1,-4)).is(Blocks.HAY_BLOCK)) return 0;
		for (int x=-3; x<=3; x++) for (int z=-5; z<=0; z++) {
			if (Math.abs(x)<3 && z!=-5 && (z!=0 || x==0)) continue;
			if (!level.getBlockState(gate.offset(x,0,z)).is(Blocks.BIRCH_FENCE)) return 0;
		}
		int added = 0;
		for (int i=0; i<2 && added<budget; i++) {
			var pos = gate.offset(i==0 ? -1 : 1, 0, i-3);
			String id = i==0 ? WEST_PIG : EAST_PIG;
			if (!vacant(level, progress, id, pos) || !level.getEntitiesOfClass(LivingEntity.class,
					new AABB(pos), e -> e.isAlive() && !e.isSpectator()).isEmpty()) continue;
			var pig = EntityTypes.PIG.create(level, EntitySpawnReason.STRUCTURE);
			if (!place(level, pos, pig)) continue;
			pig.setAge(0);
			if (!level.addFreshEntity(pig)) continue;
			progress.complete(dimension, id);
			added++;
		}
		return added;
	}

	static boolean settle(ServerLevel level, Post post, RealmLandmarkSavedData progress) {
		String dimension = level.dimension().identifier().toString();
		BlockPos pos = post.feet();
		if (!LoadedChunks.contains(level, pos) || !vacant(level,progress,post.id(),pos)) return false;
		// A copper socket under each sentry's footing identifies the keep in mixed-age worlds.
		if (post.sentry() && !level.getBlockState(pos.below(2)).is(Blocks.CUT_COPPER.waxed().exposed())) return false;
		Mob resident = post.guard() ? PowersEntities.KINGDOM_DEFENDER.create(level, EntitySpawnReason.STRUCTURE)
				: PowersEntities.KINGDOM_MERCHANT.create(level, EntitySpawnReason.STRUCTURE);
		if (!place(level,pos,resident)) return false;
		if (resident instanceof KingdomDefender guard) {
			guard.setKingdom(post.kingdom());
			guard.setHomeTo(pos, post.sentry() ? 6 : 22);
			if (post.sentry()) {
				guard.setYRot(0);
				guard.setYBodyRot(0);
				guard.setYHeadRot(0);
				guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(post.kingdom() == ColourKingdom.GREEN ? Items.TRIDENT : Items.GOLDEN_SWORD));
				guard.setDropChance(EquipmentSlot.MAINHAND, 0);
				if (post.kingdom() == ColourKingdom.VIOLET) {
					var shield = new ItemStack(Items.SHIELD);
					shield.set(DataComponents.BASE_COLOR, DyeColor.MAGENTA);
					guard.setItemSlot(EquipmentSlot.OFFHAND, shield);
					guard.setDropChance(EquipmentSlot.OFFHAND, 0);
				}
			}
		} else if (resident instanceof KingdomMerchant trader) {
			trader.setKingdom(post.kingdom());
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
			// A visible trade cue without covering any of the local skin.
			trader.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.EMERALD));
			trader.setDropChance(EquipmentSlot.OFFHAND, 0);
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

	static boolean place(ServerLevel level, BlockPos pos, Mob resident) {
		if (resident == null) return false;
		resident.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
		if (!level.noCollision(resident)) return false;
		resident.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		resident.setPersistenceRequired();
		return true;
	}
}
