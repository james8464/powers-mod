package com.powers.fx;

import com.powers.magic.MagicSignificance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CastPaletteTest {
	@Test
	void shadowColorsAreNeutralAndSeparatedFromLightAndAmethyst() {
		for (int tone : new int[] { CastPalette.INK, CastPalette.DARK, CastPalette.THORN, 0x363636 }) {
			assertTrue(CastPalette.isDark(tone));
			assertEquals(tone, (tone & 255) * 0x010101);
		}
		assertTrue(CastPalette.INK < CastPalette.DARK && CastPalette.DARK < CastPalette.THORN);
		assertFalse(CastPalette.isDark(0x2A0C3D));
		assertFalse(CastPalette.isDark(0xB36BFF));
		assertFalse(CastPalette.isDark(CastPalette.LIGHT));
	}

	@Test
	void nestedFailureDoesNotStealDefendersColourOrPolluteNextCast() {
		assertFalse(CastPalette.corrupted());
		boolean rebound = CastPalette.during(true, () -> {
			for (ShapeFxKind kind : ShapeFxKind.values()) {
				int expected = switch (kind) {
					case RING, RUNE, SPIRAL, DEPARTURE, ARRIVAL -> CastPalette.DARK;
					default -> CastPalette.LIGHT;
				};
				assertEquals(expected, CastPalette.shape(kind, CastPalette.LIGHT));
			}
			assertThrows(IllegalStateException.class, () -> CastPalette.run(false, () -> {
				assertFalse(CastPalette.corrupted());
				throw new IllegalStateException();
			}));
			return CastPalette.corrupted();
		});
		assertTrue(rebound);
		assertFalse(CastPalette.corrupted());
		assertEquals(0xFABC32, CastPalette.shape(ShapeFxKind.RUNE, 0xFABC32));
	}

	@Test
	void passiveAndMinimalActionsKeepOriginalEffects() {
		assertFalse(CastPalette.themed(MagicSignificance.NONE));
		assertFalse(CastPalette.themed(MagicSignificance.MINIMAL));
		assertTrue(CastPalette.themed(MagicSignificance.STANDARD));
		assertTrue(CastPalette.themed(MagicSignificance.RITUAL));
		assertTrue(CastPalette.themed(MagicSignificance.COSMIC));
	}
}
