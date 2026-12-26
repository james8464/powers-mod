package com.powers.power.abilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatTerrainRulesTest {
	@Test
	void everyOffensiveTierLeavesAVisibleButBoundedScar() {
		assertTrue(CombatTerrainRules.craterBudget(0) > 0);
		assertTrue(CombatTerrainRules.thunderclapBudget(0) > 0);
		assertTrue(CombatTerrainRules.rayBudget(0) > 0);
		assertTrue(CombatTerrainRules.craterBudget(10) > CombatTerrainRules.craterBudget(0));
		assertTrue(CombatTerrainRules.thunderclapBudget(10) > CombatTerrainRules.thunderclapBudget(0));
		assertTrue(CombatTerrainRules.rayBudget(10) > CombatTerrainRules.rayBudget(0));
		assertEquals(96, CombatTerrainRules.craterBudget(10));
		assertEquals(48, CombatTerrainRules.thunderclapBudget(10));
		assertEquals(8, CombatTerrainRules.rayBudget(10));
	}

	@Test
	void fireballGrowsWithPaidChargeAndRankWithinTheServerCeiling() {
		for (int rank = 0; rank <= 10; rank++) {
			int chip = CombatTerrainRules.fireballBudget(rank, 1);
			assertEquals(5 + rank, chip);
			assertEquals(chip, CombatTerrainRules.fireballBudget(rank, Integer.MIN_VALUE));
			for (int charge = 2; charge <= 4; charge++) {
				int next = CombatTerrainRules.fireballBudget(rank, charge);
				assertTrue(next > chip);
				assertEquals(3, CombatTerrainRules.cappedBudget(next, 3));
				chip = next;
			}
			assertEquals(CombatTerrainRules.craterBudget(rank), chip);
			assertEquals(chip, CombatTerrainRules.fireballBudget(rank, Integer.MAX_VALUE));
		}
	}

	@Test
	void craterColumnsCoverTheDiskOnceAndStartAtTheDeepestPoint() {
		int lastCoverage = 0;
		for (int rank = 0; rank <= 10; rank++) {
			var columns = CombatTerrainRules.craterColumns(rank);
			assertEquals(0, columns.getFirst().distanceSquared());
			double radius = CombatTerrainRules.craterRadius(rank);
			int expected = 0;
			for (int x = -6; x <= 6; x++) {
				for (int z = -6; z <= 6; z++) {
					if (x * x + z * z <= radius * radius) expected++;
				}
			}
			assertEquals(expected, columns.size());
			var unique = new java.util.HashSet<Integer>();
			int distance = 0;
			int depth = 3;
			int budget = CombatTerrainRules.craterBudget(rank);
			int coverage = 0;
			for (var column : columns) {
				assertTrue(unique.add(16 * column.x() + column.z()));
				assertTrue(column.distanceSquared() >= distance && column.distanceSquared() <= radius * radius);
				assertTrue(column.depth() >= 1 && column.depth() <= depth);
				if (budget > 0) coverage++;
				budget -= column.depth();
				distance = column.distanceSquared();
				depth = column.depth();
			}
			assertTrue(coverage >= lastCoverage);
			lastCoverage = coverage;
		}
	}

	@Test
	void craterProfilesClampAndDeepenWithRank() {
		assertEquals(CombatTerrainRules.craterColumns(0), CombatTerrainRules.craterColumns(-1));
		assertEquals(CombatTerrainRules.craterColumns(10), CombatTerrainRules.craterColumns(11));
		assertEquals(1, CombatTerrainRules.craterColumns(0).getFirst().depth());
		assertEquals(2, CombatTerrainRules.craterColumns(5).getFirst().depth());
		assertEquals(3, CombatTerrainRules.craterColumns(10).getFirst().depth());
	}

	@Test
	void everyThunderclapRankHasAPositiveMonotonicHardBudget() {
		int previous = 0;
		for (int rank = 0; rank <= 10; rank++) {
			int budget = CombatTerrainRules.thunderclapBudget(rank);
			assertTrue(budget > 0);
			assertTrue(budget >= previous);
			previous = budget;
		}
	}

	@Test
	void rankInputsAreClampedBeforeWorkBudgetsAreAllocated() {
		assertEquals(CombatTerrainRules.craterBudget(0), CombatTerrainRules.craterBudget(-50));
		assertEquals(CombatTerrainRules.rayBudget(10), CombatTerrainRules.rayBudget(99));
	}

	@Test
	void serverMinimumAndMaximumRemainBounded() {
		assertEquals(4, CombatTerrainRules.effectiveTier(2, 4));
		assertEquals(10, CombatTerrainRules.effectiveTier(99, -1));
		assertEquals(12, CombatTerrainRules.cappedBudget(96, 12));
		assertEquals(1, CombatTerrainRules.cappedBudget(96, -20));
	}
}
