package com.powers.fx;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ImpactFrontTest {
	@Test
	void onlyMajorEventsGetAFront() {
		for (String ordinary : new String[]{"fireball", "lightning_strike", "steam", "grounded_storm", "ward_clash"}) {
			assertNull(ImpactFront.forMotif(ordinary));
		}
		assertSame(ImpactFront.SUTURE, ImpactFront.forMotif("world_suture"));
		assertSame(ImpactFront.FIRMAMENT, ImpactFront.forMotif("last_firmament"));
		assertSame(ImpactFront.RIFT, ImpactFront.forMotif("star_rift"));
		assertSame(ImpactFront.CLASH, ImpactFront.forMotif("annihilating_beam_clash"));
	}

	@Test
	void visibleMotionTracksTheForceAndFadesAtBothEnds() {
		for (ImpactFront front : ImpactFront.values()) {
			assertEquals(0.0, front.opacity(0));
			assertEquals(0.0, front.opacity(front.ticks));
			assertEquals(front.inward ? front.reach : 0, front.radius(0));
			assertEquals(front.inward ? 0 : front.reach, front.radius(front.ticks));
			for (double t = 0.25; t < front.ticks; t += 0.25) {
				assertEquals(front.inward, front.radius(t) < front.radius(t - 0.25));
				assertTrue(front.opacity(t) > 0 && front.opacity(t) <= 1);
			}
		}
	}
}
