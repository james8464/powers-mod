package com.powers.client.fx;

import com.powers.fx.BeamFxStyle;
import com.powers.magic.fx.FxBeat;
import com.powers.magic.fx.FxMotif;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpellMotionTest {
	@Test
	void groundRingsFollowStepsAndGapsAndLeaveAirborneCastsAlone() {
		int[] queries = {0};
		RingSurface.Column terrain = (x, z) -> {
			queries[0]++;
			return x < -1 ? Double.NaN : x == -1 ? 62 : z == 1 ? 64.5 : 64;
		};
		var ring = RingSurface.resolve(new Vec3(.2, 65, .2), terrain);
		assertNotNull(ring);
		assertEquals(64, ring.height(.7, .4));
		assertEquals(64.5, ring.height(.7, 1.1));
		assertEquals(62, ring.height(-.2, .1));
		assertEquals(62, ring.height(-.9, .8));
		assertTrue(Double.isNaN(ring.height(-1.1, .8)));
		assertEquals(4, queries[0]);
		assertNull(RingSurface.resolve(new Vec3(.2, 70, .2), terrain));
	}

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
	void nearbySpritesNeverFillTheViewAndRecoverTheirSizeAtRange() {
		for (float authored : new float[]{0.02f, 0.14f, 0.3f}) {
			float previous = 0;
			for (int step = 0; step <= 1000; step++) {
				double distance = step / 100.0;
				float size = SpellMotion.cameraSize(authored, distance * distance);
				assertTrue(size >= previous && size <= authored);
				assertTrue(size <= distance * 0.04 + 1e-6);
				previous = size;
			}
			assertEquals(authored, previous);
		}
		assertEquals(0, SpellMotion.cameraSize(0.15f, 0.01));
		assertTrue(SpellMotion.cameraSize(0.15f, 0.16) < 0.016f);
	}

	@Test
	void spritesBloomOnceThenTaperToZero() {
		assertTrue(SpellMotion.size(0.2F) > SpellMotion.size(0));
		assertTrue(SpellMotion.size(0.8F) < SpellMotion.size(0.2F));
		assertEquals(0, SpellMotion.size(1));
		assertEquals(0, SpellMotion.size(2));
	}
}
