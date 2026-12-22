package com.powers.client.fx;

import com.powers.fx.ImpactFront;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImpactBandTest {
	@Test
	void sutureNarrowsSymmetricallyWhileFirmamentTrailsTheImpact() {
		for (double age = 0.5; age < 24; age += 0.5) {
			var left = ImpactBand.at(ImpactFront.SUTURE, 1, age);
			var right = ImpactBand.at(ImpactFront.SUTURE, 2, age);
			assertEquals(left.widthScale(), right.widthScale());
			assertEquals(left.tilt(), -right.tilt());
			assertTrue(left.widthScale() < ImpactBand.at(ImpactFront.SUTURE, 1, age - 0.5).widthScale());
			var leading = ImpactBand.at(ImpactFront.FIRMAMENT, 0, age);
			var trailing = ImpactBand.at(ImpactFront.FIRMAMENT, 2, age);
			assertEquals(ImpactFront.FIRMAMENT.radius(age), leading.radius());
			assertTrue(trailing.radius() < leading.radius());
			assertEquals(age > 6, trailing.lift() > 0);
		}
	}

	@Test
	void distantBandsCloseWithFewerQuads() {
		assertEquals(1, ImpactBand.stride(0));
		assertEquals(2, ImpactBand.stride(40 * 40));
		assertEquals(4, ImpactBand.stride(72 * 72));
		for (int distance = 0; distance <= 96; distance++) {
			assertEquals(0, 40 % ImpactBand.stride(distance * distance));
		}
	}
}
