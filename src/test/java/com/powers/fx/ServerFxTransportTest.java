package com.powers.fx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards conservative client-culling bounds for authored semantic geometry. */
class ServerFxTransportTest {
	@Test
	void overlappingChannelsCannotStarveTheReleaseOrOtherObservers() {
		var budget = new ServerFxTransport.AstralBudget();
		var viewer = new java.util.UUID(1, 2);
		for (int i = 0; i < 2; i++) assertTrue(budget.claim(1, viewer, 1, AstralSign.COMET, true, 0));
		assertFalse(budget.claim(1, viewer, 1, AstralSign.COMET, true, 0));
		for (int i = 0; i < 4; i++) assertTrue(budget.claim(1, viewer, 1, AstralSign.SUN, false, 0));
		assertFalse(budget.claim(1, viewer, 1, AstralSign.SUN, false, 0));
		assertTrue(budget.claim(1, viewer, 2, AstralSign.SUN, false, 0));
		assertTrue(budget.claim(2, viewer, 1, AstralSign.SUN, false, 0));
	}

	@Test
	void chartDeliveryMatchesSkyAndLocalRendererRanges() {
		var budget = new ServerFxTransport.AstralBudget();
		var viewer = new java.util.UUID(1, 2);
		int tick = 0;
		for (var sign : AstralSign.values()) {
			double range = sign.skyVisible() ? 128 : 48;
			assertTrue(budget.claim(++tick, viewer, 1, sign, false, range * range));
			assertFalse(budget.claim(tick, viewer, 1, sign, false, range * range + 1));
			assertFalse(budget.claim(tick, viewer, 1, sign, true, Double.NaN));
		}
		assertTrue(AstralSign.COMET.skyVisible());
		assertFalse(AstralSign.COMPASS.skyVisible());
	}

	@Test
	void spiralUsesItsCombinedRadialAndVerticalExtent() {
		assertTrue(ServerFxTransport.requiresDistanceOverride(11.0, 8.0, 20.0));
		assertFalse(ServerFxTransport.requiresDistanceOverride(8.0, 3.0, 4.0));
	}
}
