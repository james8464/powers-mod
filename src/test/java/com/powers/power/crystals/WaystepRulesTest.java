package com.powers.power.crystals;

import com.powers.mind.BodyProxyKind;
import com.powers.mind.MindSessionManager.Kind;
import com.powers.realm.worldgen.RealmAtlas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaystepRulesTest {
	@Test
	void onlyIntactRealmSessionsAndDirectArrivalsCanTravel() {
		assertTrue(WaystepRules.tetherIntact(null, false, null));
		assertFalse(WaystepRules.tetherIntact(null, true, null));
		assertFalse(WaystepRules.tetherIntact(null, false, BodyProxyKind.REALM));
		for (Kind kind : Kind.values()) {
			assertFalse(WaystepRules.tetherIntact(kind, true, null));
			for (BodyProxyKind saved : BodyProxyKind.values()) {
				assertFalse(WaystepRules.tetherIntact(kind, false, saved));
				assertEquals(kind == Kind.REALM && saved == BodyProxyKind.REALM,
						WaystepRules.tetherIntact(kind, true, saved));
			}
		}
	}

	@Test
	void eachOuterRealmHasOnlyItsSeatAndTheHeartway() {
		assertRoundTrip(RealmAtlas.DARK, new WaystepRules.Stop("Castle", 280, -525, 0));
		assertRoundTrip(RealmAtlas.LIGHT, new WaystepRules.Stop("Palace", 280, -2, 180));
	}

	private static void assertRoundTrip(RealmAtlas realm, WaystepRules.Stop seat) {
		assertEquals(2, WaystepRules.count(realm));
		var first = WaystepRules.select(null, realm, 0);
		assertEquals(seat, first.stop());
		var home = WaystepRules.select(first, realm, 10);
		assertEquals(KingdomPassage.HOME, home.stop());
		assertEquals(seat, WaystepRules.select(home, realm, 20).stop());
	}

	@Test
	void middleworldVisitsTheHubSeaMeadowAndCoastAfterDistrictsAndBeforeHome() {
		var atlas = RealmAtlas.BETWEEN;
		assertEquals(atlas.districts().size() + 5, WaystepRules.count(atlas));
		WaystepRules.Preview selected = null;
		int now = 0;
		for (var district : atlas.districts()) {
			selected = WaystepRules.select(selected, atlas, now += 10);
			var stop = selected.stop();
			assertEquals(district.name(), stop.name());
			assertEquals(district.gateX(), stop.x());
			assertEquals(district.gateZ(), stop.z());
			double angle = Math.toRadians(stop.yaw());
			double dx = district.x() - stop.x();
			double dz = district.z() - stop.z();
			assertEquals(Math.hypot(dx, dz), dz * Math.cos(angle) - dx * Math.sin(angle), 1e-4);
		}
		selected = WaystepRules.select(selected, atlas, now += 10);
		assertEquals(KingdomPassage.HUB, selected.stop());
		selected = WaystepRules.select(selected, atlas, now += 10);
		assertEquals(new WaystepRules.Stop("Still Sea", 8, 928, 0), selected.stop());
		selected = WaystepRules.select(selected, atlas, now += 10);
		assertEquals(new WaystepRules.Stop("Ash Meadow", 8, 1992, 0, 74), selected.stop());
		assertSame(WaystepRules.MEADOW, selected.stop());
		selected = WaystepRules.select(selected, atlas, now += 10);
		assertEquals(new WaystepRules.Stop("Beacon Coast", 1584, -326, 0, 65), selected.stop());
		assertSame(WaystepRules.COAST, selected.stop());
		selected = WaystepRules.select(selected, atlas, now += 10);
		assertEquals(KingdomPassage.HOME, selected.stop());
		assertEquals(0, WaystepRules.select(selected, atlas, now + 10).index());
	}

	@Test
	void debounceAndExpiryCannotCarryASelectionToAnotherRealm() {
		var first = WaystepRules.select(null, RealmAtlas.DARK, 5);
		assertSame(first, WaystepRules.select(first, RealmAtlas.DARK, 13));
		var second = WaystepRules.select(first, RealmAtlas.DARK, 14);
		assertEquals(1, second.index());
		assertTrue(second.active(RealmAtlas.DARK, 213));
		assertFalse(second.active(RealmAtlas.DARK, 214));
		assertFalse(second.active(RealmAtlas.BETWEEN, 15));
		assertEquals(0, WaystepRules.select(second, RealmAtlas.DARK, 214).index());
		assertEquals(0, WaystepRules.select(second, RealmAtlas.BETWEEN, 15).index());
	}

	@Test
	void compassUsesMinecraftNorthAndEast() {
		assertEquals("N", WaystepRules.heading(0, -1));
		assertEquals("NE", WaystepRules.heading(1, -1));
		assertEquals("E", WaystepRules.heading(1, 0));
		assertEquals("SE", WaystepRules.heading(1, 1));
		assertEquals("S", WaystepRules.heading(0, 1));
		assertEquals("SW", WaystepRules.heading(-1, 1));
		assertEquals("W", WaystepRules.heading(-1, 0));
		assertEquals("NW", WaystepRules.heading(-1, -1));
	}
}
