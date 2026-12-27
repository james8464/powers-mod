package com.powers.power.crystals;

import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KingdomPassageTest {
	@Test
	void sevenDistinctTripsReturnToTheHubOffTheTriggersAndTheWhiteRoadGoesHome() {
		assertEquals(List.of("red","orange","yellow","green","blue","indigo","violet"),
				ColourKingdom.ALL.stream().map(ColourKingdom::id).toList());
		var gates = KingdomPassage.GATES;
		assertEquals(15, gates.size());
		var hub = KingdomPassage.HUB;
		assertEquals(new WaystepRules.Stop("Rainbow Hub", 8, -3048, -142), hub);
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
		for (var arrival : List.of(hub, KingdomPassage.HOME)) {
			assertTrue(gates.stream().noneMatch(g -> g.near(arrival.x()+.5, 65, arrival.z()+.5, 9)));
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
			for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
				double px = x+i, pz = z+j;
				assertTrue(gate.near(px,65,pz,1.7));
				assertEquals(1,KingdomPassage.GATES.stream().filter(g -> g.near(px,65,pz,9)).count());
			}
			assertTrue(gate.near(x-1.699,65,z,1.7));
			assertFalse(gate.near(x+1.701,65,z,1.7));
			assertFalse(gate.near(x+1.3,65,z+1.3,1.7));
			assertTrue(gate.near(x,65,z-9,9));
			assertFalse(gate.near(x,65,z+9.01,9));
			assertFalse(gate.near(x,64,z,1.7));
			assertFalse(gate.near(x,66,z,1.7));
			assertFalse(gate.near(Double.NaN,65,z,1.7));
		}
	}
}
