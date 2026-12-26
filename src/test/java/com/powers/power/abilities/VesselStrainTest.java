package com.powers.power.abilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class VesselStrainTest {
	@Test
	void growsWithCorruptionAndScalesWithTheControllersHealthPool() {
		assertEquals(2.5f, VesselStrain.playerPercent(-1));
		assertEquals(7.5f, VesselStrain.playerPercent(Integer.MAX_VALUE));
		for (int level = 0; level <= 10; level++) {
			float pct = VesselStrain.playerPercent(level);
			for (float health : new float[]{1, 20, 40, 200, 1024}) {
				float loss = VesselStrain.damage(health, pct);
				assertEquals(health * (2.5f + level * 0.5f) / 100f, loss, 0.00001f);
				assertTrue(loss > 0 && loss <= health * 0.15f);
			}
		}
	}

	@Test
	void noInvalidDamageForUnknownModdedHealthValues() {
		for (float bad : new float[]{0, -5, Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY}) {
			assertEquals(0f, VesselStrain.damage(bad, 5));
			assertEquals(0f, VesselStrain.damage(20, bad));
		}
		assertTrue(Float.isFinite(VesselStrain.damage(Float.MAX_VALUE, 15)));
		assertEquals(3f, VesselStrain.damage(20, Float.MAX_VALUE));
	}
}
