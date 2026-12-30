package com.powers.power.crystals;

import org.junit.jupiter.api.Test;

import static com.powers.power.crystals.SecondBreath.aid;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SecondBreathTest {
	@Test void twoHeartsAtMostAndNeverPastHalf() {
		assertEquals(4F,aid(1,20));
		assertEquals(.25F,aid(9.75F,20));
		assertEquals(0F,aid(10,20));
		assertEquals(0F,aid(18,20));
		assertEquals(2F,aid(18,40));
		assertEquals(1F,aid(1,4));
		assertEquals(4F,aid(41,100));
	}

	@Test void deathAndMalformedHealthDoNotSpendABreath() {
		for (float health:new float[]{0,-1,Float.NaN,Float.NEGATIVE_INFINITY,Float.POSITIVE_INFINITY})
			assertEquals(0F,aid(health,20));
		for (float max:new float[]{0,-1,Float.NaN,Float.NEGATIVE_INFINITY,Float.POSITIVE_INFINITY})
			assertEquals(0F,aid(1,max));
	}
}
