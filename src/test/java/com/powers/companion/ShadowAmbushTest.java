package com.powers.companion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowAmbushTest {
	@Test
	void rearArcRotatesWithTheOwnerAndKeepsLeftAndRightStraight() {
		assertEquals("behind you",ShadowAmbush.bearing(0,0,-4));
		assertEquals("behind you",ShadowAmbush.bearing(180,.1,3));
		assertEquals("behind you on the left",ShadowAmbush.bearing(90,3,2));
		assertEquals("behind you on the left",ShadowAmbush.bearing(-90,-3,-2));
		assertEquals("behind you on the right",ShadowAmbush.bearing(180,2,3));
		assertEquals("behind you on the right",ShadowAmbush.bearing(360,-2,-3));
		assertNull(ShadowAmbush.bearing(0,0,3));
		assertNull(ShadowAmbush.bearing(0,2,0));
		assertNull(ShadowAmbush.bearing(0,2,-1));
		assertNull(ShadowAmbush.bearing(0,0,-.49));
		assertNull(ShadowAmbush.bearing(Float.NaN,2,3));
	}

	@Test
	void changingSidesOrWeaponsCannotBypassTheCriticalCooldown() {
		var kind=ShadowCalloutPolicy.Kind.AMBUSH;
		assertTrue(kind.privateOnly() && kind.critical());
		for (var mode:ShadowCalloutMode.values()) {
			assertFalse(ShadowCalloutPolicy.shouldEmit(kind,mode,299,200,0));
			assertTrue(ShadowCalloutPolicy.shouldEmit(kind,mode,300,200,300));
		}
	}
}
