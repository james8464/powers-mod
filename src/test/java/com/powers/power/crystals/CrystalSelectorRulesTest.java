package com.powers.power.crystals;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystalSelectorRulesTest {
	@Test
	void sevenModeRadialSelectionIsBoundedAndKeyboardEquivalent() {
		assertTrue(CrystalSelectorRules.validSelection(7, 0));
		assertTrue(CrystalSelectorRules.validSelection(7, 6));
		assertFalse(CrystalSelectorRules.validSelection(7, 7));
		assertEquals(0, CrystalSelectorRules.numberSlot(30, 7));
		assertEquals(6, CrystalSelectorRules.numberSlot(36, 7));
		assertEquals(CrystalSelectorRules.NONE, CrystalSelectorRules.numberSlot(37, 7));
	}

	@Test
	void responsiveLayoutLeavesRoomForFullButtonsAndHints() {
		CrystalSelectorRules.Layout standard = CrystalSelectorRules.layout(640, 360);
		assertEquals(108, standard.horizontalRadius());
		assertEquals(70, standard.verticalRadius());
		assertEquals(90, standard.buttonWidth());
		assertTrue(standard.titleY() < standard.centerY() - standard.verticalRadius());
		assertTrue(standard.hintY() > standard.centerY() + standard.verticalRadius());
	}

	@Test
	void bottomPairHasAVisibleGapAcrossGuiScales() {
		for (int width = 320; width <= 720; width++) {
			var layout = CrystalSelectorRules.layout(width, 240);
			int separation = 2 * (int) Math.round(layout.horizontalRadius() * Math.sin(Math.PI / 7));
			assertTrue(separation >= layout.buttonWidth() + 4);
		}
	}
}
