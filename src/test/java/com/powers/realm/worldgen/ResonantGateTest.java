package com.powers.realm.worldgen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Charge expires on the boundary and can never trap a player upstairs. */
class ResonantGateTest {
	@Test void returnRemainsOpen() {
		assertTrue(ResonantGate.available(false, 100, 1900));
		assertFalse(ResonantGate.available(false, 1900, 1900));
		assertTrue(ResonantGate.available(true, 2000, 0));
	}
	@Test void chargesStayLocal() {
		for (var realm : RealmAtlas.values()) {
			assertNull(ResonantGate.district(realm, 8, 8));
			for (var site : realm.districts()) {
				assertSame(site, ResonantGate.district(realm, site.gateX(), site.gateZ()));
				assertSame(site, ResonantGate.district(realm, site.x(), site.z()));
			}
		}
	}
}
