package com.powers.realm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LampTrackTest {
	@Test
	void pointsToEachActualMemoryInOrder() {
		double x=RealmLayout.ENTRY_X, z=RealmLayout.ENTRY_Z;
		for (var site:RealmLayout.sites(RealmKind.LIGHT)) {
			double tx=site.x()+.5, tz=site.z()+.5;
			var plan=LampTrack.lay(x,z,tx,tz);
			assertEquals(13,plan.stream().filter(m->!m.arrow()).count());
			assertTrue(plan.getFirst().arrow());
			double previous=Math.hypot(tx-x,tz-z);
			for (var mark:plan) {
				if (!mark.arrow()) continue;
				double remaining=Math.hypot(tx-mark.x(),tz-mark.z());
				assertEquals(previous-2,remaining,1.e-8);
				var tip=LampTrack.point(mark,.54,0);
				assertEquals(remaining-.54,Math.hypot(tx-tip.x,tz-tip.z),1.e-8);
				assertTrue(tip.y>65 && tip.y<65.05);
				previous=remaining;
			}
			assertTrue(previous>=3 && previous<=5);
			assertEquals(tx,plan.getLast().x());
			assertEquals(tz,plan.getLast().z());
			assertEquals(12,plan.getLast().hour());
			x=tx; z=tz;
		}
	}

	@Test
	void longBearingsAreBoundedAndDoNotInventAStop() {
		assertTrue(LampTrack.lay(1,1,1,1).isEmpty());
		assertTrue(LampTrack.lay(1,1,Double.NaN,3).isEmpty());
		assertTrue(LampTrack.lay(1,1,0,Double.NEGATIVE_INFINITY).isEmpty());
		for (double length : new double[]{44.001,280,1120,30_000_000}) {
			var marks=LampTrack.lay(0,0,length,0);
			assertFalse(marks.isEmpty());
			assertTrue(marks.size()<=21);
			assertTrue(marks.stream().allMatch(m->m.arrow() && m.x()<=42));
		}
		assertFalse(LampTrack.lay(0,0,0,44).getLast().arrow());
	}
}
