package com.powers.power.abilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DelayedTravelRulesTest {
	@Test
	void quietShiftRequiresLocalSelfCastAndOffhandWithAnInclusiveLimit() {
		assertTrue(DelayedTravelRules.quiet(true, true, true, 1));
		assertTrue(DelayedTravelRules.quiet(true, true, true, 24 * 24));
		for (double invalid : new double[]{-1, 0, Math.nextUp(576.0), Double.NaN, Double.POSITIVE_INFINITY}) {
			assertFalse(DelayedTravelRules.quiet(true, true, true, invalid));
		}
		assertFalse(DelayedTravelRules.quiet(false, true, true, 1));
		assertFalse(DelayedTravelRules.quiet(true, false, true, 1));
		assertFalse(DelayedTravelRules.quiet(true, true, false, 1));
	}

	@Test
	void freeingTheVoiceDoublesTheDistanceAndNothingElse() {
		assertFalse(DelayedTravelRules.quiet(true, true, true, 25 * 25, false));
		assertTrue(DelayedTravelRules.quiet(true, true, true, 48 * 48, true));
		for (double invalid : new double[]{-1, 0, Math.nextUp(2304.0), Double.NaN, Double.POSITIVE_INFINITY}) {
			assertFalse(DelayedTravelRules.quiet(true, true, true, invalid, true));
		}
		assertFalse(DelayedTravelRules.quiet(false, true, true, 1, true));
		assertFalse(DelayedTravelRules.quiet(true, false, true, 1, true));
		assertFalse(DelayedTravelRules.quiet(true, true, false, 1, true));
	}

	@Test
	void delayedTravellerMustRemainAliveAuthorizedAndInTheOrigin() {
		assertTrue(DelayedTravelRules.travellerMayContinue(
				true, true, true, true, true, false, false));
		assertFalse(DelayedTravelRules.travellerMayContinue(
				true, true, true, true, false, false, false));
		assertFalse(DelayedTravelRules.travellerMayContinue(
				true, true, true, true, true, true, false));
	}

	@Test
	void companionsAreRevalidatedAtTheFinalBlink() {
		assertTrue(DelayedTravelRules.companionMayTravel(true, true, 1.0, 1.3));
		assertFalse(DelayedTravelRules.companionMayTravel(true, false, 0.0, 1.3));
		assertFalse(DelayedTravelRules.companionMayTravel(true, true, 4.0, 1.3));
		assertFalse(DelayedTravelRules.companionMayTravel(true, true, Double.NaN, 1.3));
	}
}
