package com.powers.client.fx;

import com.powers.fx.BeamFxStyle;
import com.powers.magic.fx.FxBeat;
import com.powers.magic.fx.FxMotif;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpellMotionTest {
	@Test
	void allWireCountsKeepTheHitPointAndRespectReducedMotion() {
		for (BeamFxStyle style : BeamFxStyle.values()) {
			for (int count = 1; count <= 64; count++) {
				for (int i = 1; i <= count; i++) {
					double radius = SpellMotion.radius(style, i, count, 64, false);
					assertTrue(radius >= 0 && radius <= 0.20);
					assertTrue(Double.isFinite(SpellMotion.angle(style, i, count, 0)));
					if (i == count || count < 8 || i % 3 == 0) assertEquals(0, radius);
					assertEquals(0, SpellMotion.radius(style, i, count, 64, true));
					assertEquals(0, SpellMotion.radius(style, i, count, 0, false));
				}
			}
		}
	}

	@Test
	void chargePullsInWhileShockwavesExpandAndEclipsesCollapse() {
		for (FxBeat beat : FxBeat.values()) {
			for (FxMotif motif : FxMotif.values()) {
				assertEquals(new SpellMotion.Flow(0, 0, 0), SpellMotion.flow(beat, motif, true));
				assertTrue(SpellMotion.flow(FxBeat.ANTICIPATION, motif, false).radial() < 0);
			}
		}
		assertTrue(SpellMotion.flow(FxBeat.IMPACT, FxMotif.RING, false).radial() > 0);
		assertTrue(SpellMotion.flow(FxBeat.IMPACT, FxMotif.ECLIPSE, false).radial() < 0);
		assertTrue(SpellMotion.flow(FxBeat.RELEASE, FxMotif.FORK, false).rise() < 0);
		assertTrue(SpellMotion.flow(FxBeat.RELEASE, FxMotif.ROOT, false).rise() > 0);
	}

	@Test
	void spritesBloomOnceThenTaperToZero() {
		assertTrue(SpellMotion.size(0.2F) > SpellMotion.size(0));
		assertTrue(SpellMotion.size(0.8F) < SpellMotion.size(0.2F));
		assertEquals(0, SpellMotion.size(1));
		assertEquals(0, SpellMotion.size(2));
	}
}
