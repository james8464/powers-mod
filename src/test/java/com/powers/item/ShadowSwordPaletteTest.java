package com.powers.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowSwordPaletteTest {
	@Test
	void corruptionKeepsAnEchoOfEachPowerWithoutProducingBrightVisualNoise() {
		ShadowSwordPalette.Palette fire = ShadowSwordPalette.corrupt(0xFF4500);
		ShadowSwordPalette.Palette frost = ShadowSwordPalette.corrupt(0x81D4FA);

		assertNotEquals(fire, frost);
	}

	@Test
	void evenSaturatedOrTransparentSourcesProduceTwoNeutralShades() {
		for (int source : new int[] {0, 0xFFFFFF, 0xFF0000, 0x00FF00, 0x0000FF, 0xFFFF00FF, 0xAA7733FF}) {
			var palette = ShadowSwordPalette.corrupt(source);
			assertTrue(palette.primary() < palette.secondary());
			for (int color : new int[] {palette.primary(), palette.secondary()}) {
				assertEquals((color & 255) * 0x010101, color);
				assertTrue(color <= 0x363636);
			}
		}
	}
}
