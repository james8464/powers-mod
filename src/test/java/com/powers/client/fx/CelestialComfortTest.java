package com.powers.client.fx;

import com.powers.fx.FxLodTier;
import com.powers.spell.CelestialRuinPresentation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CelestialComfortTest {
	@Test
	void opaqueWhiteoutHonoursAccessibilityAndFadesWithoutFlashing() {
		int previous = 255;
		for (int ticks = CelestialRuinPresentation.FLASH_TICKS; ticks >= 0; ticks--) {
			assertEquals(0, CelestialComfort.afterglow(ticks, 1, true));
			assertEquals(0, CelestialComfort.afterglow(ticks, 0.44, false));
			int alpha = CelestialComfort.afterglow(ticks, 1, false);
			assertTrue(alpha >= 0 && alpha <= previous);
			previous = alpha;
		}
		assertEquals(0, previous);
		assertEquals(255, CelestialComfort.afterglow(400, 1, false));
		assertEquals(255, CelestialComfort.afterglow(341, 1, false));
		assertTrue(CelestialComfort.afterglow(200, 1, false) < 40);
		assertEquals(128, CelestialComfort.afterglow(400, 0.5, false));
	}

	@Test
	void lowerParticleSettingsRetainWarningAndNeverPromoteDistantEffects() {
		for (var tier : FxLodTier.values()) {
			assertSame(tier, CelestialComfort.detail(tier, 1));
			for (double scale : new double[]{0.55, 0.25}) {
				var effective = CelestialComfort.detail(tier, scale);
				assertTrue(effective.networkId() >= tier.networkId());
				var density = CelestialRuinPresentation.columnDensity(effective);
				assertEquals(tier != FxLodTier.HIDDEN, density.boundaryParticles() > 0);
				assertTrue(density.particleCount() <= (scale < 0.45 ? 25 : 50));
			}
		}
	}
}
