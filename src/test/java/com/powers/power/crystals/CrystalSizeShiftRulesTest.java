package com.powers.power.crystals;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystalSizeShiftRulesTest {
	@Test
	void yellowCrystalSpansTheApprovedSafeMinimumAndTenfoldMaximum() {
		assertEquals(0.25, CrystalSizeShiftRules.SMALL_SCALE, 0.00001);
		assertEquals(10.0, CrystalSizeShiftRules.GIANT_SCALE, 0.00001);
		assertEquals(8, CrystalSizeShiftRules.SCALES.size());
		assertEquals(CrystalSizeShiftRules.SMALL_SCALE, CrystalSizeShiftRules.SCALES.getFirst());
		assertEquals(CrystalSizeShiftRules.GIANT_SCALE, CrystalSizeShiftRules.SCALES.getLast());
		assertFalse(CrystalSizeShiftRules.valid(-1));
		assertFalse(CrystalSizeShiftRules.valid(8));
		for (int option = 0; option < 8; option++) assertTrue(CrystalSizeShiftRules.valid(option));
	}

	@Test
	void mountGateAndComfortProfileAreDeterministic() {
		assertFalse(CrystalSizeShiftRules.mayActivate(true));
		assertTrue(CrystalSizeShiftRules.mayActivate(false));
		assertEquals(2.0, CrystalSizeShiftRules.shockwaveRadius(CrystalSizeShiftRules.SMALL_SCALE));
		assertEquals(6.0, CrystalSizeShiftRules.shockwaveRadius(CrystalSizeShiftRules.GIANT_SCALE));
		assertEquals(0.55F, CrystalSizeShiftRules.comfortPitch(CrystalSizeShiftRules.GIANT_SCALE));
	}
}
