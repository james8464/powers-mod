package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KingdomPopulationTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void theBirchFoldHasTwoDryBedsAClosedGateAndAClearApproachInTheFinishedHub() {
		var gate = KingdomDefenderPosts.BIRCH_GATE;
		assertEquals(new BlockPos(83,65,-3089),gate);
		var pen = KingdomPopulationTerrain.doorways(gate.offset(-3,0,-5),gate.east(3));
		for (int x=-3;x<=3;x++) for (int z=-5;z<=0;z++) {
			var point = gate.offset(x,0,z);
			assertEquals(gate.getX()>>4,point.getX()>>4);
			assertEquals(gate.getZ()>>4,point.getZ()>>4);
			var row = pen.get(point);
			if (point.equals(gate)) {
				assertTrue(row[1].is(Blocks.BIRCH_FENCE_GATE));
				assertFalse(row[1].getValue(BlockStateProperties.OPEN));
				assertTrue(row[2].isAir());
			} else if (Math.abs(x)==3 || z==-5 || z==0) {
				assertTrue(row[1].is(Blocks.BIRCH_FENCE),point::toString);
			} else {
				if (x==0 && z==-4) assertTrue(row[0].is(Blocks.WATER_CAULDRON));
				else assertTrue(row[0].isSolidRender() || row[0].is(Blocks.MUD),point::toString);
				if (x==-1 && z==-4) assertTrue(row[0].is(Blocks.HAY_BLOCK));
				assertTrue(row[1].isAir() && row[2].isAir(),point::toString);
			}
		}
		var lane = new HashMap<BlockPos,String>();
		for (int i=1;i<=4;i++) lane.put(gate.south(i),"pen entrance");
		for (int i=1;i<=10;i++) lane.put(gate.south(4).west(i),"path to the sail loft");
		KingdomPopulationTerrain.check(lane);
	}

	@Test
	void theReliefWatchAndHorseOccupyIntactSitesInTheirOwnChunks() {
		assertTrue(KingdomDistress.covers(ColourKingdom.YELLOW,RefugeResidents.LOOKOUT));
		assertFalse(KingdomDistress.covers(ColourKingdom.YELLOW,RefugeResidents.LOOKOUT.north()));
		assertFalse(KingdomDistress.covers(ColourKingdom.RED,RefugeResidents.LOOKOUT));
		var bell = KeepersEscape.REFUGE;
		var lookout = RefugeResidents.LOOKOUT;
		var horse = RefugeResidents.HORSE;
		var hitch = RefugeResidents.HITCH;
		assertEquals(new BlockPos(935, 93, -3570), lookout);
		assertEquals(new BlockPos(923, 93, -3571), horse);
		var signal = KingdomPopulationTerrain.doorway(bell);
		assertTrue(signal[0].is(Blocks.GOLD_BLOCK) && signal[1].is(Blocks.BELL));
		var cover = lookout.east();
		assertTrue(KingdomPopulationTerrain.doorway(cover)[1].is(Blocks.COBBLESTONE_SLAB));
		assertTrue(KingdomPopulationTerrain.doorway(hitch)[1].is(Blocks.DARK_OAK_FENCE));
		assertTrue(KingdomPopulationTerrain.doorway(horse)[0].is(Blocks.ROOTED_DIRT));
		// The two marker reads and every block touched by the horse stay in the checked chunks.
		assertEquals(lookout.getX() >> 4, cover.getX() >> 4);
		assertEquals(horse.getX() >> 4, hitch.getX() >> 4);
		assertEquals(horse.getZ() >> 4, hitch.getZ() >> 4);
		var addresses = new HashMap<BlockPos, String>();
		addresses.put(lookout, "relief");
		for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
			var stall = horse.offset(x, 0, z);
			assertEquals(horse.getX() >> 4, stall.getX() >> 4);
			assertEquals(horse.getZ() >> 4, stall.getZ() >> 4);
			assertNull(addresses.put(stall, "stall"));
		}
		KingdomPopulationTerrain.check(addresses);
	}

	@Test
	void allCitizensGuardsMerchantsAndHubEnvoysHaveStandingRoomOnTheFinishedStreets() {
		var addresses = new HashMap<BlockPos, String>();
		for (var city : ColourKingdom.ALL) {
			var crossStreets = new IntSummaryStatistics();
			var outerWards = new IntSummaryStatistics();
			for (var home : KingdomPopulation.streets(city)) {
				var feet = home.feet();
				assertNull(addresses.put(feet, home.id()), home.id());
				if (home.terrace()) crossStreets.accept(feet.getY());
				if (Math.abs(feet.getX() - city.x()) > 380 || Math.abs(feet.getZ() - city.z()) > 380)
					outerWards.accept(feet.getY());
			}
			assertTrue(crossStreets.getMin() < crossStreets.getMax(), city.id() + " inner streets are flat");
			assertTrue(outerWards.getMin() < outerWards.getMax(), city.id() + " outer wards are flat");
		}
		assertEquals(7 * 208 + 8 + 10 + 5 + 3, addresses.size());
		for (var post : KingdomDefenderPosts.posts()) {
			assertNull(addresses.put(post.feet(), post.id()), post.id());
		}
		var delegations = new HashSet<ColourKingdom>();
		for (var envoy : KingdomDefenderPosts.ENVOYS) {
			assertFalse(envoy.guard());
			assertTrue(delegations.add(envoy.kingdom()), envoy.id());
			assertNull(addresses.put(envoy.feet(), envoy.id()), envoy.id());
		}
		assertEquals(ColourKingdom.ALL.size(), delegations.size());
		KingdomPopulationTerrain.check(addresses);
	}

	@Test
	void everyQuarterHasDistinctAddressesAwayFromPortalAndFoundingPosts() {
		var ids = new HashSet<String>();
		var occupied = new HashSet<BlockPos>();
		for (var post : KingdomDefenderPosts.posts()) {
			assertTrue(ids.add(post.id()), post.id());
			assertTrue(occupied.add(post.feet()), post.id());
		}
		for (var k : ColourKingdom.ALL) {
			var cargo = new HashSet<Item>();
			var roads = new int[4];
			var wards = new int[4];
			int lanes = 0, workshops = 0;
			for (var home : KingdomPopulation.streets(k)) {
				assertSame(k, home.kingdom());
				assertTrue(ids.add(home.id()), home.id());
				assertTrue(occupied.add(home.feet()), home.id());
				int x = home.feet().getX() - k.x(), z = home.feet().getZ() - k.z();
				assertTrue(Math.abs(x) > 8 || Math.abs(z - ColourKingdom.RETURN_Z) > 12, home.id());
				cargo.add(KingdomPopulation.cargo(home));
				if (home.job() instanceof KingdomPopulation.Station) {
					assertTrue(k == ColourKingdom.RED || k == ColourKingdom.ORANGE || k == ColourKingdom.GREEN, home.id());
					assertFalse(home.terrace(), home.id());
					workshops++;
				} else if (home.workshop() != null) {
					assertSame(home.workshop().market() ? ColourKingdom.YELLOW : ColourKingdom.ORANGE, k);
					assertFalse(home.terrace(), home.id());
					assertEquals(!home.id().equals("neighbour_yellow_scout"), home.eastWest(), home.id());
					workshops++;
				} else if (home.terrace()) {
					int cross = Math.abs(home.eastWest() ? z : x);
					assertTrue(cross == 91 || cross == 155, home.id());
					lanes++;
				} else {
					int side = Math.abs(x) > Math.abs(z) ? x < 0 ? 1 : 3 : z > 0 ? 0 : 2;
					int verge = Math.abs(home.eastWest() ? z : x);
					assertTrue(verge == 2 || verge == 3, home.id());
					int distance = Math.max(Math.abs(x), Math.abs(z));
					if (distance >= 391 && distance <= 465) wards[side]++;
					if (distance >= 86 && distance <= 240) roads[side]++;
				}
			}
			assertTrue(cargo.size() >= 8, k.id());
			assertEquals(112, lanes, k.id());
			assertEquals(trades(k), workshops, k.id());
			for (int i = 0; i < 4; i++) {
				assertEquals(16, roads[i]);
				assertEquals(8, wards[i]);
			}
		}
	}

	private static int trades(ColourKingdom k) {
		return switch (k) {
			case RED -> 8;
			case ORANGE -> 10;
			case YELLOW -> 5;
			case GREEN -> 3;
			default -> 0;
		};
	}

	@Test
	void eachRedResidentHasARealWorkplaceAndStandingRoomInOneFinishedChunk() {
		var expected = new HashMap<>(Map.of(
				"clerk", Items.PAPER, "florist", Items.POPPY, "greengrocer", Items.CARROT, "ironmonger", Items.IRON_INGOT,
				"surveyor", Items.SPYGLASS, "miller", Items.WHEAT, "dyer", Items.WOOL.red(), "baker", Items.BREAD));
		var air = Blocks.AIR.defaultBlockState();
		for (var home : KingdomPopulation.streets(ColourKingdom.RED)) {
			if (!(home.job() instanceof KingdomPopulation.Station station)) continue;
			assertSame(expected.remove(home.id().replace("neighbour_red_", "")), KingdomPopulation.cargo(home), home.id());
			assertTrue(KingdomDistress.covers(ColourKingdom.RED, home.feet()));
			var marker = station.marker();
			assertEquals(home.feet().getX() >> 4, marker.getX() >> 4, home.id());
			assertEquals(home.feet().getZ() >> 4, marker.getZ() >> 4, home.id());
			var made = KingdomPopulationTerrain.doorway(marker);
			assertTrue(station.present(made[1], made[2]), () -> home.id() + " missing " + marker + " found " + made[1]);
			assertFalse(station.present(air, made[2]));
			if (station.fixture() instanceof DoorBlock) {
				assertTrue(station.present(made[1].cycle(DoorBlock.OPEN), made[2].cycle(DoorBlock.OPEN)));
				assertFalse(station.present(made[1], air));
			}
			var position = KingdomPopulationTerrain.doorway(home.feet());
			assertTrue(position[0].isSolidRender() && position[1].isAir() && position[2].isAir(), home.id());
		}
		assertTrue(expected.isEmpty(), expected::toString);
	}

	@Test
	void fourCouncilNeighboursNeedTheirOwnFixtureInTheSameChunk() {
		record Visitor(BlockPos home, Item held) {}
		var seats = new HashMap<>(Map.of(
				"twig", new Visitor(CouncilFavours.PORCH, Items.STICK),
				"flowers", new Visitor(CouncilFavours.STALL, Items.ORANGE_TULIP),
				"listener", new Visitor(CouncilFavours.OAK, Items.WOOL.orange()),
				"scribe", new Visitor(CouncilFavours.BENCH, Items.PAPER)));
		var air = Blocks.AIR.defaultBlockState();
		for (var home : KingdomPopulation.streets(ColourKingdom.ORANGE)) {
			if (!(home.job() instanceof KingdomPopulation.Station station)) continue;
			assertEquals(seats.remove(home.id().replace("neighbour_orange_", "")),
					new Visitor(home.feet(), KingdomPopulation.cargo(home)), home.id());
			var marker = station.marker();
			assertEquals(home.feet().getX() >> 4, marker.getX() >> 4);
			assertEquals(home.feet().getZ() >> 4, marker.getZ() >> 4);
			var made = KingdomPopulationTerrain.doorway(marker);
			assertTrue(station.present(made[1], made[2]), () -> home.id() + " missing " + marker + " found " + made[1]);
			assertFalse(station.present(air, made[2]));
			if (station.fixture() instanceof DoorBlock) {
				assertTrue(station.present(made[1].cycle(DoorBlock.OPEN), made[2].cycle(DoorBlock.OPEN)));
				assertFalse(station.present(made[1], air));
			}
			var floor = KingdomPopulationTerrain.doorway(home.feet());
			assertTrue(floor[0].isSolidRender() && floor[1].isAir() && floor[2].isAir(), home.id());
		}
		assertTrue(seats.isEmpty(), seats::toString);
	}

	@Test
	void avenueTradesStayBesideTheirOwnDoorAndIgnoreMissingOrIncompleteHouses() {
		record Trade(BlockPos door, Item item) {}
		var expected = new HashMap<>(Map.of(
				"neighbour_orange_weaver", new Trade(new BlockPos(894,77,-4526), Items.WOOL.orange()),
				"neighbour_orange_grower", new Trade(new BlockPos(894,77,-4506), Items.APPLE),
				"neighbour_orange_clockmaker", new Trade(new BlockPos(860,79,-4526), Items.CLOCK),
				"neighbour_orange_apothecary", new Trade(new BlockPos(860,79,-4506), Items.GLASS_BOTTLE),
				"neighbour_orange_painter", new Trade(new BlockPos(828,79,-4526), Items.BRUSH),
				"neighbour_orange_baker", new Trade(new BlockPos(828,79,-4506), Items.BREAD)));
		var air = Blocks.AIR.defaultBlockState();
		for (var home : KingdomPopulation.streets(ColourKingdom.ORANGE)) {
			var shop = home.workshop();
			if (shop == null) {
				assertNull(KingdomPopulation.avenueDoor(home.feet()), home.id());
				continue;
			}
			var door = shop.door();
			assertEquals(expected.remove(home.id()), new Trade(door, KingdomPopulation.cargo(home)), home.id());
			assertEquals(door, KingdomPopulation.avenueDoor(home.feet()));
			assertEquals(door.getX() >> 4, home.feet().getX() >> 4);
			assertEquals(door.getZ() >> 4, home.feet().getZ() >> 4);
			assertEquals(door.getY(), home.feet().getY());
			assertEquals(5, Math.abs(home.feet().getZ() - door.getZ()));
			assertEquals(1, Math.abs(home.feet().getX() - door.getX()));
			var s = KingdomPopulationTerrain.doorway(door);
			assertTrue(shop.present(s[0], s[1], s[2], s[3]), home.id());
			assertTrue(shop.present(s[0], s[1].cycle(DoorBlock.OPEN), s[2].cycle(DoorBlock.OPEN), s[3]), home.id());
			assertFalse(shop.present(air, air, air, s[3]), home.id());
			assertFalse(shop.present(air, s[1], s[2], s[3]), home.id());
			assertFalse(shop.present(s[0], air, s[2], s[3]), home.id());
			assertFalse(shop.present(s[0], s[1], air, s[3]), home.id());
			assertFalse(shop.present(s[0], s[1], s[2].cycle(DoorBlock.OPEN), s[3]), home.id());
		}
		assertTrue(expected.isEmpty(), expected::toString);
	}

	@Test
	void theRiverTradesLineUpWithRealDoorsAndTheirStandingRoom() {
		var goods = new HashSet<>(java.util.List.of(Items.OAK_BOAT, Items.FISHING_ROD, Items.WRITABLE_BOOK));
		for (var home : KingdomPopulation.streets(ColourKingdom.GREEN)) {
			if (!(home.job() instanceof KingdomPopulation.Station station)) continue;
			assertTrue(goods.remove(KingdomPopulation.cargo(home)), home.id());
			var marker = station.marker();
			var made = KingdomPopulationTerrain.doorway(marker);
			assertTrue(station.present(made[1], made[2]), () -> home.id() + " missing " + marker + " found " + made[1]);
			assertFalse(station.present(Blocks.AIR.defaultBlockState(), made[2]));
			var floor = KingdomPopulationTerrain.doorway(home.feet());
			assertTrue(floor[0].isSolidRender() && floor[1].isAir() && floor[2].isAir(),
					() -> home.id() + " " + java.util.Arrays.toString(floor));
		}
		assertTrue(goods.isEmpty());
	}

	@Test
	void keepAndBorderSentriesRequireTheirCopperFootings() {
		var sockets = new HashSet<BlockPos>();
		for (int side : new int[]{-1, 1}) {
			sockets.add(new BlockPos(946 + 3 * side, 99, -3474));
			sockets.add(new BlockPos(946 + 14 * side, 116, -3488));
			sockets.add(new BlockPos(946 + 4 * side, 99, -3533));
		}
		sockets.add(new BlockPos(831, 86, -3106));
		sockets.add(new BlockPos(837, 86, -3106));
		sockets.add(new BlockPos(832, 86, -3141));
		sockets.add(new BlockPos(1492, 69, -1599));
		sockets.add(new BlockPos(1500, 69, -1599));
		sockets.add(new BlockPos(-1024, 87, -3900));
		sockets.add(new BlockPos(-1000, 87, -3922));
		var posts = KingdomDefenderPosts.posts();
		assertEquals(16 * ColourKingdom.ALL.size() + sockets.size(), posts.size());
		for (var post : posts) {
			if (!post.sentry()) continue;
			assertSame(post.feet().getX()<0 ? ColourKingdom.VIOLET :
					post.feet().getZ()==-1599 ? ColourKingdom.GREEN : ColourKingdom.YELLOW, post.kingdom());
			assertTrue(post.guard() && sockets.remove(post.feet()), post.id());
			assertTrue(KingdomDistress.covers(post.kingdom(), post.feet()), post.id());
			var column = KingdomPopulationTerrain.doorway(post.feet().below());
			assertTrue(column[0].is(Blocks.CUT_COPPER.waxed().exposed()), post.id());
			assertTrue(column[1].isSolidRender() && column[2].isAir() && column[3].isAir(), post.id());
		}
		assertTrue(sockets.isEmpty(), sockets::toString);
	}

	@Test
	void fourMarketPorchesAndTheScoutRequireACompleteYellowDoorway() {
		var jobs = new HashMap<>(Map.of(
				"neighbour_yellow_chandler", Items.HONEYCOMB,
				"neighbour_yellow_innkeeper", Items.BREAD,
				"neighbour_yellow_florist", Items.CORNFLOWER,
				"neighbour_yellow_miller", Items.WHEAT,
				"neighbour_yellow_scout", Items.SPYGLASS));
		var doors = new HashSet<BlockPos>();
		var air = Blocks.AIR.defaultBlockState();
		for (var home : KingdomPopulation.streets(ColourKingdom.YELLOW)) {
			var shop = home.workshop();
			if (shop == null) continue;
			assertSame(jobs.remove(home.id()), KingdomPopulation.cargo(home), home.id());
			assertNull(KingdomPopulation.avenueDoor(home.feet()), home.id());
			doors.add(shop.door());
			var s = KingdomPopulationTerrain.doorway(shop.door());
			assertTrue(shop.present(s[0], s[1], s[2], s[3]), home.id());
			assertTrue(shop.present(s[0], s[1].cycle(DoorBlock.OPEN), s[2].cycle(DoorBlock.OPEN), s[3]), home.id());
			assertFalse(shop.present(s[0], s[1], s[2], air), home.id());
			assertFalse(shop.present(s[0], s[1], air, s[3]), home.id());
			assertFalse(shop.present(s[0], air, s[2], s[3]), home.id());
			var floor = KingdomPopulationTerrain.doorway(home.feet())[0];
			if (home.eastWest()) {
				assertTrue(floor.is(Blocks.ANDESITE), home.id());
				assertEquals(11, home.feet().distSqr(shop.door()), home.id());
			} else {
				assertTrue(floor.is(Blocks.ANDESITE) || floor.is(Blocks.COBBLESTONE) || floor.is(Blocks.MOSSY_COBBLESTONE));
				assertEquals(new BlockPos(948, 94, -3454), home.feet());
			}
		}
		assertTrue(jobs.isEmpty(), jobs::toString);
		assertEquals(4, doors.size());
	}

	@Test
	void visitorRangeIsBoundedInThreeDimensionsAndEveryCityHasItsOwnStreetPlan() {
		for (var city : ColourKingdom.ALL) {
			var homes = KingdomPopulation.streets(city);
			assertEquals(208 + trades(city), homes.size());
			var first = homes.getFirst();
			assertTrue(first.near(first.feet().east(80)));
			assertFalse(first.near(first.feet().west(81)));
			assertFalse(first.near(first.feet().above(81)));
			assertFalse(first.near(first.feet().offset(60, 0, 60)));
			assertTrue(homes.stream().noneMatch(h -> h.near(new BlockPos(ColourKingdom.HUB_X, 65, ColourKingdom.HUB_Z))));
		}
	}
}
