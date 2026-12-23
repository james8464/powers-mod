package com.powers.realm.worldgen;

import org.junit.jupiter.api.Test;
import net.minecraft.world.phys.Vec3;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** Charge expires on the boundary and can never trap a player upstairs. */
class ResonantGateTest {
	@Test void returnRemainsOpen() {
		assertTrue(ResonantGate.available(false, 100, 1900));
		assertFalse(ResonantGate.available(false, 1900, 1900));
		assertTrue(ResonantGate.available(true, 2000, 0));
	}
	@Test void nineSeparateArrivalsCanStillReachTheReturnSigil() {
		for (var realm : RealmAtlas.values()) for (var d : realm.districts()) {
			var pad = new Vec3(d.gateX() + .5, 105, d.gateZ() + .5);
			var visited = new HashSet<Vec3>();
			assertEquals(pad, ResonantGate.padPosition(pad, 0));
			for (int i = 0; i < 9; i++) {
				var position = ResonantGate.padPosition(pad, i);
				assertTrue(visited.add(position));
				assertTrue(position.distanceToSqr(pad) <= 2.25);
				assertEquals(pad.y, position.y);
			}
		}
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
