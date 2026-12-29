package com.powers.power.crystals;

import com.powers.realm.worldgen.RealmAtlas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndigoPassageTest {
	@Test
	void theWholePoolIncludingItsCornersIsAnExitButTheSouthStepIsDry() {
		var pool = IndigoPassage.POOL;
		for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
			double x = -1261.5 + dx, z = -3372.5 + dz;
			boolean inside = Math.abs(dx) <= 4 && Math.abs(dz) <= 4;
			assertEquals(inside, IndigoPassage.shaft(x, 240, z));
			assertEquals(inside, pool.triggered(x, 81, z));
			assertEquals(inside, pool.triggered(x, 81.87, z));
			assertFalse(IndigoPassage.shaft(x, 241, z));
			assertFalse(pool.triggered(x, 82, z));
			assertFalse(pool.triggered(x, 80.99, z));
		}
	}

	@Test
	void goldBeamAtTheMosaicFacesTheShaftFromASafeGallery() {
		var gold = IndigoPassage.GOLD;
		assertTrue(gold.footOnly());
		assertTrue(gold.triggered(63,65,928));
		assertTrue(gold.triggered(63.99,65,928.99));
		assertFalse(gold.triggered(64,65,928.5));
		assertFalse(gold.triggered(63.5,65,927.99));
		assertFalse(gold.triggered(63.5,65.1,928.5));
		assertFalse(IndigoPassage.BEAM.near(63.5,65,928.5,9));
		assertEquals(new WaystepRules.Stop("Indigo Tower Gallery",-1262,-3366,180,240),gold.destination());
		for (int dx=-1; dx<=1; dx++) for (int dz=-1; dz<=1; dz++) {
			assertFalse(IndigoPassage.shaft(-1261.5+dx,240,-3365.5+dz));
		}
	}

	@Test
	void arrivalLooksNorthAtTheReturnBeamButNeverRearmsIt() {
		var beam = IndigoPassage.BEAM;
		var sea = IndigoPassage.POOL.destination();
		assertEquals(new WaystepRules.Stop("Still Sea", 8, 928, 180), sea);
		assertEquals(new WaystepRules.Stop("Indigo Tower", -1247, -3373, 90, 80), beam.destination());
		assertTrue(beam.triggered(8.5,65,920.5));
		assertTrue(beam.triggered(8.5,65,920.08525173078));
		assertTrue(beam.triggered(8,65,920));
		assertTrue(beam.triggered(8.99,65,920.99));
		assertFalse(beam.triggered(8.5,65,921));
		assertFalse(beam.triggered(8.5,65.2,920.5));
		assertFalse(beam.triggered(9,65,920.5));
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
			assertFalse(beam.near(sea.x()+.5+dx,65,sea.z()+.5+dz,5));
			assertFalse(IndigoPassage.shaft(-1246.5+dx,81,-3372.5+dz));
		}
		var realm = RealmAtlas.BETWEEN;
		for (int n = 0; n < WaystepRules.count(realm); n++) {
			var stop = new WaystepRules.Preview(realm,n,0).stop();
			assertNotEquals(beam.destination(),stop);
			assertNotEquals(IndigoPassage.GOLD.destination(),stop);
		}
	}
}
