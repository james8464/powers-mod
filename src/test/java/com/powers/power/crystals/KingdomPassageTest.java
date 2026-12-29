package com.powers.power.crystals;

import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KingdomPassageTest {
	@Test
	void vaultOnlyAcceptsTheSillOrPortalAtGroundLevelAndCanNeverBeSelectedAsAWaystep() {
		var vault = KingdomPassage.VAULT;
		assertEquals(new WaystepRules.Stop("Ember Lodge",-62,-4538,0,74),vault.destination());
		assertEquals(ColourKingdom.VIOLET.colour(),vault.tint());
		assertFalse(KingdomPassage.GATES.contains(vault));
		for (int x=-1217;x<=-1211;x++) for(int z=-2283;z<=-2280;z++) {
			boolean inside=x>=-1216 && x<=-1212 && z>=-2282 && z<=-2281;
			assertEquals(inside,vault.triggered(x+.5,75,z+.5));
			assertFalse(vault.triggered(x+.5,75.1,z+.5));
			assertFalse(vault.triggered(x+.5,74,z+.5));
		}
		var realm=RealmAtlas.BETWEEN;
		for (int i=0;i<WaystepRules.count(realm);i++) {
			var stop=new WaystepRules.Preview(realm,i,0).stop();
			assertNotEquals(vault.destination(),stop);
			assertFalse(vault.triggered(stop.x()+.5,stop.floorY()+1,stop.z()+.5));
		}
	}

	@Test
	void sevenDistinctTripsReturnToTheHubOffTheTriggersAndTheWhiteRoadGoesHome() {
		assertEquals(List.of("red","orange","yellow","green","blue","indigo","violet"),
				ColourKingdom.ALL.stream().map(ColourKingdom::id).toList());
		var gates = KingdomPassage.GATES;
		assertEquals(15, gates.size());
		var launch = KingdomPassage.LAUNCH;
		assertEquals(KingdomPassage.HUB,launch.destination());
		assertTrue(launch.triggered(22.5,67,52.5));
		assertTrue(launch.triggered(22.01,67,52.99));
		assertFalse(launch.triggered(21.99,67,52.5));
		assertFalse(launch.triggered(22.5,67,53));
		assertFalse(launch.triggered(22.5,66,52.5));
		assertFalse(launch.triggered(22.5,68,52.5));
		assertFalse(launch.near(8.5,65,8.5,9));
		assertFalse(launch.near(12.5,65,52.5,9));
		var hub = KingdomPassage.HUB;
		assertEquals(new WaystepRules.Stop("Rainbow Hub", 8, -3064, 180, 67), hub);
		assertEquals(new WaystepRules.Stop("Rainbow Hub", 8, -3048, 180), KingdomPassage.LEGACY_HUB);
		assertEquals(hub, new WaystepRules.Preview(RealmAtlas.BETWEEN, RealmAtlas.BETWEEN.districts().size(), 0).stop());
		for (var k : ColourKingdom.ALL) {
			var outward = gate(ColourKingdom.HUB_X + k.gateX(), ColourKingdom.HUB_Z + k.gateZ());
			assertEquals(k.colour(), outward.tint());
			var arrival = outward.destination();
			assertEquals(new WaystepRules.Stop(k.title(), k.x(), k.z()+156, 180), arrival);
			var back = gate(arrival.x(), arrival.z());
			assertEquals(k.colour(), back.tint());
			assertEquals(hub, back.destination());
		}
		assertEquals(new WaystepRules.Stop("Heartway",8,8,0),
				gate(ColourKingdom.HUB_X,ColourKingdom.HUB_Z+52).destination());
	}

	@Test
	void everyMiddleworldWaystepLandingIncludingTheFallbackTilesIsClearOfGateHints() {
		var realm = RealmAtlas.BETWEEN;
		for (int i = 0; i < WaystepRules.count(realm); i++) {
			var stop = new WaystepRules.Preview(realm, i, 0).stop();
			int radius = stop.equals(KingdomPassage.HUB) ? 4 : 1;
			for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
				double x = stop.x()+.5+dx, z = stop.z()+.5+dz;
				assertTrue(KingdomPassage.GATES.stream().noneMatch(g -> g.near(x,65,z,9)), stop.name());
			}
		}
	}

	private static KingdomPassage.Gate gate(int x, int z) {
		var matches = KingdomPassage.GATES.stream().filter(g -> g.x() == x && g.z() == z).toList();
		assertEquals(1, matches.size(), "Ambiguous or missing gate at " + x + ", " + z);
		return matches.getFirst();
	}

	@Test
	void hintsDoNotExtendTheTriggerAndEveryLandingSquareFallsInsideExactlyOneGate() {
		for (var gate : KingdomPassage.GATES) {
			double x = gate.x()+.5, z = gate.z()+.5;
			int trigger = KingdomPassage.TRIGGER;
			assertTrue(trigger >= 3 && trigger < KingdomPassage.APRON);
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
				double px = x+i, pz = z+j;
				assertTrue(gate.near(px,65,pz,trigger));
				assertEquals(1,KingdomPassage.GATES.stream().filter(g -> g.near(px,65,pz,9)).count());
			}
			assertTrue(gate.near(x-trigger,65,z,trigger));
			assertFalse(gate.near(x+trigger+.001,65,z,trigger));
			assertFalse(gate.near(x+3,65,z+3,trigger));
			assertTrue(gate.near(x,65,z-KingdomPassage.APRON,KingdomPassage.APRON));
			assertFalse(gate.near(x,65,z+KingdomPassage.APRON+.01,KingdomPassage.APRON));
			assertTrue(gate.near(x,65,z-9,9));
			assertFalse(gate.near(x,65,z+9.01,9));
			assertFalse(gate.near(x,64,z,trigger));
			assertTrue(gate.near(x,66.25,z,trigger));
			assertFalse(gate.near(x,68,z,trigger));
			assertFalse(gate.near(Double.NaN,65,z,trigger));
		}
	}
}
