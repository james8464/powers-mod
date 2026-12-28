package com.powers.realm;

import com.powers.realm.worldgen.KingdomPopulationTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.IntSummaryStatistics;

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
		assertEquals(1456, addresses.size());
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
			for (var home : KingdomPopulation.streets(k)) {
				assertSame(k, home.kingdom());
				assertTrue(ids.add(home.id()), home.id());
				assertTrue(occupied.add(home.feet()), home.id());
				int x = home.feet().getX() - k.x(), z = home.feet().getZ() - k.z();
				assertTrue(Math.abs(x) > 8 || Math.abs(z - ColourKingdom.RETURN_Z) > 12, home.id());
				cargo.add(KingdomPopulation.cargo(home));
				if (home.terrace()) {
					int cross = Math.abs(home.eastWest() ? z : x);
					assertTrue(cross == 91 || cross == 155, home.id());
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
			for (int i = 0; i < 4; i++) {
				assertEquals(16, roads[i]);
				assertEquals(8, wards[i]);
			}
		}
	}

	@Test
	void visitorRangeIsBoundedInThreeDimensionsAndEveryCityHasItsOwnStreetPlan() {
		for (var city : ColourKingdom.ALL) {
			var homes = KingdomPopulation.streets(city);
			assertEquals(208, homes.size());
			var first = homes.getFirst();
			assertTrue(first.near(first.feet().east(80)));
			assertFalse(first.near(first.feet().west(81)));
			assertFalse(first.near(first.feet().above(81)));
			assertFalse(first.near(first.feet().offset(60, 0, 60)));
			assertTrue(homes.stream().noneMatch(h -> h.near(new BlockPos(ColourKingdom.HUB_X, 65, ColourKingdom.HUB_Z))));
		}
	}
}
