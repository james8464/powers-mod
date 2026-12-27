package com.powers.spell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeavenfallBowlTest {
	@Test
	void impactCutsOutwardWithAnIrregularRepeatableRimAndThousandsOfFlames() {
		int fires = 0;
		int changed = 0;
		int columns = 0;
		int previous = 0;
		int writes = 0;
		int radius = CelestialRuinRules.BLAST_RADIUS;
		for (int i = 0; i < CelestialRuinFront.CORE_COLUMNS; i++) {
			int x = CelestialRuinFront.x(i), z = CelestialRuinFront.z(i);
			int distance = (int) Math.hypot(x, z);
			assertTrue(distance >= previous && distance < radius);
			previous = distance;
			int depth = HeavenfallBowl.depth(x, z, x + 300, z - 100);
			assertEquals(depth, HeavenfallBowl.depth(x, z, x + 300, z - 100));
			assertTrue(CelestialRuinRules.insideBlast(x, depth, z));
			if (depth != HeavenfallBowl.depth(x, z, x, z)) changed++;
			if (depth == 0) continue;
			writes += depth + 1;
			columns++;
			if (HeavenfallBowl.burns(x + 300, z - 100, true)) fires++;
		}
		assertTrue(columns > 39_000 && columns < 44_500);
		assertTrue(fires > 2_500 && fires < 6_500);
		assertTrue(changed > 30_000);
		assertTrue(writes > 2_700_000);
		assertEquals(0, HeavenfallBowl.depth(121, 0, 121, 0));
		assertTrue(HeavenfallBowl.depth(160, 0, 160, 0, 10) > 0);
		assertEquals(0, HeavenfallBowl.depth(160, 0, 160, 0, 5));
		assertEquals(0, HeavenfallBowl.depth(201, 0, 201, 0, 10));
		assertEquals(9_000, CelestialRuinRules.damageRadius(10));
		assertEquals(6_000, CelestialRuinRules.damageRadius(0));
		assertTrue(!HeavenfallInfall.active(101) && HeavenfallInfall.active(100));
		assertTrue(HeavenfallInfall.active(25) && !HeavenfallInfall.active(24));
	}

	@Test
	void rankedCraterGrowsWithoutMakingTheOuterShelfAsDeepAsTheCore() {
		int volume = 0;
		for (int x = -200; x <= 200; x++) for (int z = -200; z <= 200; z++) {
			int previous = 0;
			for (int rank = 1; rank <= 10; rank++) {
				int depth = HeavenfallBowl.depth(x, z, 151 + x, z - 120, rank);
				assertTrue(depth >= previous);
				previous = depth;
			}
			volume += previous;
			if (x * x + z * z > 120 * 120) assertTrue(previous < 16);
		}
		assertTrue(volume > 1_000_000 && volume < 2_000_000);
		assertTrue(HeavenfallBowl.depth(0, 0, 151, -120, 10) > 170);
	}

	@Test
	void outskirtsContainMeaningfulFracturesUpToTheRaggedEdge() {
		int area = 0;
		int scar = 0;
		for (int i = CelestialRuinFront.CORE_COLUMNS; i < CelestialRuinFront.start(CelestialRuinRules.aftershockTotalSteps()); i++) {
			int x = CelestialRuinFront.x(i), z = CelestialRuinFront.z(i);
			if (Math.hypot(x, z) < 275) continue;
			if (CelestialRuinFront.depth(x, z) >= 2) scar++;
			area++;
		}
		assertTrue(scar > area / 2);
		assertTrue(scar < area);
	}
}
