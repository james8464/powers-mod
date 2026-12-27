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
		// A single smooth recovery avoids a bright edge at the terrain handover.
		double light = CelestialRuinPresentation.flashAlpha(ticks) / 255.0;
		return (int) Math.round(255 * Math.min(1, effectScale) * light * light * (3 - 2 * light));
	}
}
