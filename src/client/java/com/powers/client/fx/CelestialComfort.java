package com.powers.client.fx;

import com.powers.fx.FxLodTier;
import com.powers.spell.CelestialRuinPresentation;

/** Local accessibility limits can reduce, but never increase, a server's distance budget. */
final class CelestialComfort {
	private CelestialComfort() {}

	static FxLodTier detail(FxLodTier distance, double particleScale) {
		if (distance == FxLodTier.HIDDEN || particleScale >= 1) return distance;
		if (particleScale < 0.45 || distance == FxLodTier.FAR) return FxLodTier.FAR;
		return FxLodTier.MID;
	}

	static int afterglow(int ticks, double effectScale, boolean hideFlashes) {
		if (hideFlashes || effectScale < 0.45) return 0;
		// Opaque on impact. The fourth-power tail restores visibility before
		// the last embers fade, without repeated flashes.
		double light = CelestialRuinPresentation.flashAlpha(ticks) / 255.0;
		return (int) Math.round(255 * Math.min(1, effectScale) * light * light * light * light);
	}
}
