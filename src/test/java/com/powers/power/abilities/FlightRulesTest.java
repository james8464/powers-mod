package com.powers.power.abilities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FlightRulesTest {
	@Test
	void survivalToggleNeverOwnsNativeOrPreexistingFlight() {
		for (boolean nativeFlight : new boolean[]{true, false}) {
			for (boolean mayFly : new boolean[]{true, false}) {
				boolean granted = FlightRules.grant(nativeFlight, mayFly);
				assertEquals(!nativeFlight && !mayFly, granted);
				assertEquals(granted, FlightRules.revoke(false, granted));
				assertEquals(false, FlightRules.revoke(true, granted));
			}
		}
	}
}
