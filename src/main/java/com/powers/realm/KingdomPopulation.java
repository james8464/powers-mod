package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.realm.worldgen.InnerTerraces;
import com.powers.realm.worldgen.OuterWards;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.List;

/** Permanent street addresses. The same household is never founded twice, even after moving. */
final class KingdomPopulation {
	private static final int RADIUS = 80;
	private static final int BUDGET = 8;
	private static final int MAX_TRIES = 24;

	sealed interface Job permits Workshop, Station {
		Item goods();
	}

	record Station(BlockPos marker, Block fixture, Item goods) implements Job {
		boolean present(BlockState block, BlockState above) {
			return block.is(fixture) && (!(fixture instanceof DoorBlock)
					|| block.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
					&& block.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER).equals(above));
		}
	}

	record Workshop(BlockPos door, Item goods, boolean market) implements Job {
		boolean present(BlockState sill, BlockState lower, BlockState upper, BlockState lintel) {
			return (market ? sill.isSolidRender() && lintel.is(Blocks.STAINED_GLASS.yellow()) : sill.is(Blocks.SMOOTH_STONE))
					&& DoorBlock.isWoodenDoor(lower)
					&& lower.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
					&& lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER).equals(upper);
		}
	}

	record Home(ColourKingdom kingdom, BlockPos feet, boolean eastWest, boolean terrace, String id, int cargo,
				Job job) {
		Home(ColourKingdom kingdom, BlockPos feet, boolean eastWest, boolean terrace, String id, int cargo) {
			this(kingdom, feet, eastWest, terrace, id, cargo, null);
		}

		boolean near(BlockPos player) {
			return feet.distSqr(player) <= RADIUS * RADIUS;
		}

		Workshop workshop() { return job instanceof Workshop shop ? shop : null; }
	}

	private static final List<Home> AVENUE = List.of(
			workshop("weaver", 894, 77, -4526, Items.WOOL.orange()),
			workshop("grower", 894, 77, -4506, Items.APPLE),
			workshop("clockmaker", 860, 79, -4526, Items.CLOCK),
			workshop("apothecary", 860, 79, -4506, Items.GLASS_BOTTLE),
			workshop("painter", 828, 79, -4526, Items.BRUSH),
			workshop("baker", 828, 79, -4506, Items.BREAD));
	private static final List<Home> COUNCIL = List.of(
			station(ColourKingdom.ORANGE, "twig", CouncilFavours.PORCH, Direction.NORTH, -1,0,3, Blocks.ACACIA_DOOR, Items.STICK),
			station(ColourKingdom.ORANGE, "flowers", CouncilFavours.STALL, Direction.SOUTH, -1,0,-6, Blocks.CRAFTING_TABLE, Items.ORANGE_TULIP),
			station(ColourKingdom.ORANGE, "listener", CouncilFavours.OAK, Direction.EAST, -3,0,0, Blocks.OAK_STAIRS, Items.WOOL.orange()),
			station(ColourKingdom.ORANGE, "scribe", CouncilFavours.BENCH, Direction.WEST, -8,-1,-3, Blocks.LODESTONE, Items.PAPER));
	private static final BlockPos MILL = new BlockPos(962, 95, -3454);
	private static final Home SCOUT = new Home(ColourKingdom.YELLOW, new BlockPos(948, 94, -3454),
			false, false, "neighbour_yellow_scout", 1, new Workshop(MILL, Items.SPYGLASS, true));
	private static final List<Home> MARKET = List.of(
			shop("chandler", new BlockPos(931, 83, -3397), Items.HONEYCOMB),
			shop("innkeeper", new BlockPos(961, 86, -3413), Items.BREAD),
			shop("florist", new BlockPos(930, 90, -3437), Items.CORNFLOWER),
			shop("miller", MILL, Items.WHEAT), SCOUT);
	// Each marker is inside its resident's chunk. Leave the market aisle,
	// reading desks and both ends of the telescope unobstructed.
	private static final List<Home> VALLEY = List.of(
			station("clerk", -309,102,-4651, Direction.SOUTH, -4,0,2, Blocks.CARTOGRAPHY_TABLE, Items.PAPER),
			station("florist", -301,102,-4623, Direction.WEST, 1,0,-1, Blocks.COMPOSTER, Items.POPPY),
			station("greengrocer", -321,102,-4604, Direction.EAST, 0,0,-1, Blocks.COMPOSTER, Items.CARROT),
			station("ironmonger", -290,102,-4629, Direction.WEST, 0,0,2, Blocks.ANVIL, Items.IRON_INGOT),
			station("surveyor", -421,128,-4578, Direction.SOUTH, 1,0,-2, Blocks.CARTOGRAPHY_TABLE, Items.SPYGLASS),
			station("miller", -375,97,-4483, Direction.NORTH, 3,0,2, Blocks.LECTERN, Items.WHEAT),
			station("dyer", -235,107,-4593, Direction.EAST, -5,1,0, Blocks.SPRUCE_DOOR, Items.WOOL.red()),
			station("baker", -224,108,-4589, Direction.WEST, 2,0,-1, Blocks.DARK_OAK_DOOR, Items.BREAD));
	private static final List<Home> RIVER = List.of(
			station(ColourKingdom.GREEN, "fisher", new BlockPos(1480,69,-1594), Direction.SOUTH, 0,0,-2, Blocks.SPRUCE_DOOR, Items.FISHING_ROD),
			station(ColourKingdom.GREEN, "boatwright", new BlockPos(1506,69,-1598), Direction.WEST, 2,0,-1, Blocks.SPRUCE_DOOR, Items.OAK_BOAT),
			station(ColourKingdom.GREEN, "archivist", new BlockPos(1435,109,-1642), Direction.EAST, -1,0,1, Blocks.LECTERN, Items.WRITABLE_BOOK));
	private static final List<List<Home>> STREETS = ColourKingdom.ALL.stream().map(KingdomPopulation::plan).toList();

	private KingdomPopulation() {}

	static List<Home> streets(ColourKingdom k) { return STREETS.get(k.ordinal()); }

	private static Home workshop(String trade, int x, int y, int z, Item goods) {
		var door = new BlockPos(x, y, z);
		// Stand at the edge of the crossing, five blocks from the knock and in its chunk.
		var feet = door.offset(-1, 0, z == -4526 ? 5 : -5);
		return new Home(ColourKingdom.ORANGE, feet, true, false, "neighbour_orange_" + trade, 0,
				new Workshop(door, goods, false));
	}

	private static Home station(String trade, int x, int y, int z, Direction face, int dx, int dy, int dz,
			Block fixture, Item goods) {
		return station(ColourKingdom.RED, trade, new BlockPos(x, y, z), face, dx, dy, dz, fixture, goods);
	}

	private static Home station(ColourKingdom k, String trade, BlockPos feet, Direction face, int dx, int dy, int dz,
			Block fixture, Item goods) {
		return new Home(k, feet, face.getAxis() == Direction.Axis.X, false,
				"neighbour_" + k.id() + "_" + trade, face == Direction.EAST || face == Direction.NORTH ? 0 : 1,
				new Station(feet.offset(dx,dy,dz), fixture, goods));
	}

	// The porches stand a step above the market lane. Keep the centre of each stair open.
	private static Home shop(String trade, BlockPos door, Item goods) {
		boolean west = door.getX() < 946;
		return new Home(ColourKingdom.YELLOW, door.offset(west ? 3 : -3, -1, 1), true, false,
				"neighbour_yellow_" + trade, west ? 0 : 1, new Workshop(door, goods, true));
	}

	static BlockPos avenueDoor(BlockPos home) {
		for (var resident : AVENUE) if (resident.feet().equals(home)) return resident.workshop().door();
		return null;
	}

	private static List<Home> plan(ColourKingdom k) {
		var homes = new ArrayList<Home>();
		// Both walks are clear at two blocks from centre. Step out towards open shopfronts.
		int[][] avenue = {{2, 89}, {-2, 96}, {3, 107}, {-2, 109}, {2, 117}, {-3, 122}, {2, 129},
				{-3, 135}, {2, 143}, {-3, 171}, {3, 176}, {2, 184}, {-3, 191}, {3, 199}, {-3, 209}, {3, 217}};
		int[] ward = {393, 400, 408, 419, 430, 439, 451, 462};
		int[] lane = {28, 43, 67, 112, 133, 173, 199};
		for (int side = 0; side < 4; side++) {
			for (var pair : avenue) add(homes, k, side, pair[0], pair[1], false);
			for (int z : ward) add(homes, k, side, homes.size() % 2 == 0 ? -3 : 3, z, false);
			for (int x : lane) {
				add(homes, k, side, x, 91, true);
				add(homes, k, side, -x, 91, true);
				add(homes, k, side, x, 155, true);
				add(homes, k, side, -x, 155, true);
			}
		}
		if (k == ColourKingdom.GREEN) homes.addAll(RIVER);
		if (k == ColourKingdom.RED) homes.addAll(VALLEY);
		if (k == ColourKingdom.ORANGE) {
			homes.addAll(AVENUE);
			homes.addAll(COUNCIL);
		}
		if (k == ColourKingdom.YELLOW) homes.addAll(MARKET);
		return List.copyOf(homes);
	}

	private static void add(List<Home> homes, ColourKingdom k, int side, int x, int z, boolean lane) {
		for (int i = 0; i < side; i++) {
			int oldX = x;
			x = -z;
			z = oldX;
		}
		int distance = Math.max(Math.abs(x), Math.abs(z));
		int grade = distance > 380 ? OuterWards.streetHeight(k.ordinal(), side, distance)
				: InnerTerraces.height(k.ordinal(), x, z);
		BlockPos pos = new BlockPos(k.x() + x, 65 + grade, k.z() + z);
		int cargo = Math.floorMod(x * 31 + z * 17 + k.ordinal(), 13);
		homes.add(new Home(k, pos, lane != (side % 2 == 1), lane, "neighbour_" + k.id() + "_" + x + "_" + z, cargo));
	}

	// Called once per second. Rotate both queues so busy or obstructed streets cannot starve other wards.
	static void tick(ServerLevel level, RealmLandmarkSavedData progress) {
		var players = level.players();
		if (players.isEmpty()) return;
		int second = (int) (level.getGameTime() / 20);
		int remaining = BUDGET;
		int tries = MAX_TRIES;
		String dimension = level.dimension().identifier().toString();
		for (int n = 0; n < players.size(); n++) {
			var player = players.get(Math.floorMod(second + n, players.size())).blockPosition();
			for (var k : ColourKingdom.ALL) {
				if (Math.abs(player.getX() - k.x()) > 462 + RADIUS || Math.abs(player.getZ() - k.z()) > 462 + RADIUS) continue;
				var homes = streets(k);
				for (int i = 0; i < homes.size(); i++) {
					var home = homes.get(Math.floorMod(second * 17 + i, homes.size()));
					if (!home.near(player) || progress.isComplete(dimension, home.id())
							|| !level.isPositionEntityTicking(home.feet())) continue;
					if (settle(level, home, progress) && --remaining == 0) return;
					if (--tries == 0) return;
				}
			}
		}
	}

	static boolean settle(ServerLevel level, Home home, RealmLandmarkSavedData progress) {
		String dimension = level.dimension().identifier().toString();
		if (progress.isComplete(dimension, home.id()) || !LoadedChunks.contains(level, home.feet())) return false;
		// A house may be newer than the neighbouring street. Read only loaded, intact doorways.
		if (home.job() instanceof Station station) {
			var marker = station.marker();
			if (!LoadedChunks.contains(level, marker)
					|| !station.present(level.getBlockState(marker), level.getBlockState(marker.above()))) return false;
		} else if (home.job() instanceof Workshop shop) {
			var door = shop.door();
			if (!LoadedChunks.contains(level, door) || !shop.present(level.getBlockState(door.below()),
					level.getBlockState(door), level.getBlockState(door.above()), level.getBlockState(door.above(2)))) return false;
			if (shop.market()) {
				var ground = level.getBlockState(home.feet().below());
				if (!ground.is(Blocks.ANDESITE) && !(home.id().equals(SCOUT.id())
						&& (ground.is(Blocks.COBBLESTONE) || ground.is(Blocks.MOSSY_COBBLESTONE)))) return false;
			}
		}
		BlockPos pos = streetLevel(level, home);
		if (pos == null || level.getNearestPlayer(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 3, false) != null)
			return false;
		var citizen = PowersEntities.KINGDOM_CITIZEN.create(level, EntitySpawnReason.STRUCTURE);
		if (!KingdomDefenderPosts.place(level, pos, citizen)) return false;
		citizen.settle(home.kingdom(), pos, home.eastWest());
		if (home.job() instanceof Station) citizen.setHomeTo(pos, 5);
		citizen.setYRot((home.eastWest() ? 90 : 0) + (home.cargo() % 2 == 0 ? 180 : 0));
		var item = cargo(home);
		if (item != Items.AIR) {
			citizen.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
			citizen.setDropChance(EquipmentSlot.MAINHAND, 0);
		}
		if (home.id().equals(SCOUT.id())) {
			citizen.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
			citizen.setDropChance(EquipmentSlot.CHEST, 0);
		}
		if (!level.addFreshEntity(citizen)) return false;
		progress.complete(dimension, home.id());
		return true;
	}

	// Old saves can retain the previous cross-street shelf below the surveyed grade.
	private static BlockPos streetLevel(ServerLevel level, Home home) {
		for (int i = 0; i <= (home.terrace() ? 14 : 0); i++) {
			var pos = home.feet().above(i % 2 == 0 ? i / 2 : -(i + 1) / 2);
			if (level.getBlockState(pos.below()).isSolidRender()
					&& level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) return pos;
		}
		return null;
	}

	static Item cargo(Home home) {
		if (home.job() != null) return home.job().goods();
		return switch (home.cargo()) {
			case 0, 1, 2 -> Items.AIR;
			case 3 -> Items.BREAD;
			case 4 -> Items.PAPER;
			case 5 -> Items.APPLE;
			case 6 -> Items.BOOK;
			case 7 -> Items.LANTERN;
			default -> switch (home.kingdom()) {
				case RED -> home.cargo() % 2 == 0 ? Items.IRON_PICKAXE : Items.IRON_INGOT;
				case ORANGE -> home.cargo() % 2 == 0 ? Items.SHEARS : Items.WOOL.orange();
				case YELLOW -> home.cargo() % 2 == 0 ? Items.WHEAT : Items.CARROT;
				case GREEN -> home.cargo() % 2 == 0 ? Items.OAK_SAPLING : Items.FEATHER;
				case BLUE -> home.cargo() % 2 == 0 ? Items.COD : Items.FISHING_ROD;
				case INDIGO -> home.cargo() % 2 == 0 ? Items.SPYGLASS : Items.COMPASS;
				case VIOLET -> home.cargo() % 2 == 0 ? Items.ALLIUM : Items.GLASS_BOTTLE;
			};
		};
	}
}
