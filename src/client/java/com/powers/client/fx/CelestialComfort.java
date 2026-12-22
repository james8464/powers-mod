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
		// Keep the original hold and decay envelope while preserving combat visibility.
		return (int) Math.round(CelestialRuinPresentation.flashAlpha(ticks)
				* Math.min(1, effectScale) * 56 / 255);
	}
}
