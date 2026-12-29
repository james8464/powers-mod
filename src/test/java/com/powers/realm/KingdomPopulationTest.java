package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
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
		assertEquals(7 * 208 + 6, addresses.size());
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
			ids.add(post.id());
			occupied.add(post.feet());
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
				if (home.workshop() != null) {
					assertSame(ColourKingdom.ORANGE, k);
					assertTrue(home.eastWest() && !home.terrace(), home.id());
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
			assertEquals(k == ColourKingdom.ORANGE ? 6 : 0, workshops, k.id());
			for (int i = 0; i < 4; i++) {
				assertEquals(16, roads[i]);
				assertEquals(8, wards[i]);
			}
		}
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
			assertTrue(shop.present(s[0], s[1], s[2]), home.id());
			assertTrue(shop.present(s[0], s[1].cycle(DoorBlock.OPEN), s[2].cycle(DoorBlock.OPEN)), home.id());
			assertFalse(shop.present(air, air, air), home.id());
			assertFalse(shop.present(air, s[1], s[2]), home.id());
			assertFalse(shop.present(s[0], air, s[2]), home.id());
			assertFalse(shop.present(s[0], s[1], air), home.id());
			assertFalse(shop.present(s[0], s[1], s[2].cycle(DoorBlock.OPEN)), home.id());
		}
		assertTrue(expected.isEmpty(), expected::toString);
	}

	@Test
	void visitorRangeIsBoundedInThreeDimensionsAndEveryCityHasItsOwnStreetPlan() {
		for (var city : ColourKingdom.ALL) {
			var homes = KingdomPopulation.streets(city);
			assertEquals(city == ColourKingdom.ORANGE ? 214 : 208, homes.size());
			var first = homes.getFirst();
			assertTrue(first.near(first.feet().east(80)));
			assertFalse(first.near(first.feet().west(81)));
			assertFalse(first.near(first.feet().above(81)));
			assertFalse(first.near(first.feet().offset(60, 0, 60)));
			assertTrue(homes.stream().noneMatch(h -> h.near(new BlockPos(ColourKingdom.HUB_X, 65, ColourKingdom.HUB_Z))));
		}
	}
}
