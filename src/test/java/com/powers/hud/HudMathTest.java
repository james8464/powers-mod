package com.powers.hud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HudMathTest {
	@Test
	void energyArcClampsAndFillsProportionally() {
		assertEquals(0, HudMath.filledSegments(-10, 100, 24));
		assertEquals(12, HudMath.filledSegments(50, 100, 24));
		assertEquals(24, HudMath.filledSegments(500, 100, 24));
		assertEquals(0, HudMath.filledSegments(50, 0, 24));
	}

	@Test
	void tenSymbolEnergyBarUsesTwentyVanillaStyleHalfSteps() {
		assertEquals(0, HudMath.energyHalfUnits(-1, 100));
		assertEquals(1, HudMath.energyHalfUnits(1, 100));
		assertEquals(10, HudMath.energyHalfUnits(50, 100));
		assertEquals(19, HudMath.energyHalfUnits(95, 100));
		assertEquals(20, HudMath.energyHalfUnits(100, 100));
		assertEquals(0, HudMath.energyHalfUnits(50, 0));
	}

	@Test
	void halfEnergySelectsTheLeftFilledSpriteForTheCurrentRightToLeftSymbol() {
		assertEquals(0, HudMath.energyFillColumn(0, 0));
		assertEquals(1, HudMath.energyFillColumn(1, 0));
		assertEquals(2, HudMath.energyFillColumn(2, 0));
		assertEquals(0, HudMath.energyFillColumn(2, 1));
		assertEquals(1, HudMath.energyFillColumn(19, 9));
		assertEquals(2, HudMath.energyFillColumn(20, 9));
	}

	@Test
	void visualModeHasUnambiguousPriority() {
		assertEquals(HudEnergyMode.DAMPENED, HudMath.mode(50, true, true));
		assertEquals(HudEnergyMode.EMPTY, HudMath.mode(0, false, true));
		assertEquals(HudEnergyMode.DARKNESS, HudMath.mode(50, false, true));
		assertEquals(HudEnergyMode.NORMAL, HudMath.mode(50, false, false));
		assertEquals(HudEnergyMode.PROJECTION, HudMath.mode(50, false, false, true));
		assertEquals(HudEnergyMode.DAMPENED, HudMath.mode(50, true, false, true));
	}

	@Test
	void cooldownRuneCountRoundsUpAndClamps() {
		assertEquals(0, HudMath.cooldownSegments(0, 100, 8));
		assertEquals(4, HudMath.cooldownSegments(50, 100, 8));
		assertEquals(8, HudMath.cooldownSegments(500, 100, 8));
	}

	@Test
	void secondStepRunesAlternateCyanGoldAndExchangePulse() {
		assertEquals(0xFFD7F8FF, HudMath.secondStepRuneColor(0, 0));
		assertEquals(0xCCFFD166, HudMath.secondStepRuneColor(1, 0));
		assertEquals(0xCCD7F8FF, HudMath.secondStepRuneColor(0, 4));
		assertEquals(0xFFFFD166, HudMath.secondStepRuneColor(1, 4));
		assertEquals(0xFFD7F8FF, HudMath.secondStepRuneColor(-2, -4));
	}

	@Test
	void rightAnchoredEnergyRowNeverLeavesAHoleBetweenHalves() {
		for (int units = 0; units <= 20; units++) {
			for (int symbol = 0; symbol < 10; symbol++) {
				int split = HudMath.energyStart(HudMath.energyFillColumn(units, symbol));
				assertEquals(units >= 2 * symbol + 1, split <= 6);
				assertEquals(units >= 2 * symbol + 2, split <= 2);
			}
		}
	}
}
