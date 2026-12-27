package com.powers.power;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcordCastRulesTest {
	@Test
	void onlyNearbyAlignedDistinctMatchingInnateCastsConcord() {
		assertTrue(ConcordCastRules.mayConcord(true, true, true, 8.0, 20, false));
		assertFalse(ConcordCastRules.mayConcord(false, true, true, 8.0, 20, false));
		assertFalse(ConcordCastRules.mayConcord(true, false, true, 8.0, 20, false));
		assertFalse(ConcordCastRules.mayConcord(true, true, false, 8.0, 20, false));
		assertFalse(ConcordCastRules.mayConcord(true, true, true, 13.0, 20, false));
		assertFalse(ConcordCastRules.mayConcord(true, true, true, 8.0, 41, false));
		assertFalse(ConcordCastRules.mayConcord(true, true, true, 8.0, 20, true));
	}

	@Test
	void pairCooldownAndWorkCapsAreExplicit() {
		assertTrue(ConcordCastRules.PAIR_COOLDOWN_TICKS >= 200);
		assertTrue(ConcordCastRules.MAX_RECENT_CASTS <= 512);
		assertTrue(ConcordCastRules.MAX_IMPACT_TARGETS <= 32);
	}

	@Test
	void windowAndDistanceAreClosedIntervals() {
		for (long tick : new long[] {-1, 0, 39, 40, 41, Long.MAX_VALUE}) {
			for (double distance : new double[] {Double.NEGATIVE_INFINITY, -0.01, 0, 11.99,
					12, Math.nextUp(12.0), Double.NaN, Double.POSITIVE_INFINITY}) {
				boolean valid = tick >= 0 && tick <= 40 && distance >= 0 && distance <= 12;
				org.junit.jupiter.api.Assertions.assertEquals(valid,
						ConcordCastRules.mayConcord(true, true, true, distance, tick, false),
						"distance " + distance + ", age " + tick);
			}
		}
	}
}
