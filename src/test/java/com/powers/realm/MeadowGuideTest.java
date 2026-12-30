package com.powers.realm;

import com.powers.realm.worldgen.BeyondMeadow;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.BeyondMeadow.FOOT;
import static com.powers.realm.worldgen.BeyondMeadow.LANDING;
import static com.powers.realm.worldgen.BeyondMeadow.LAPIS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeadowGuideTest {
	@Test void everyHalfStepIsFlownWithoutSnappingOrClipping() {
		double from=LAPIS.getZ()+.5,to=FOOT.getZ()+.5;
		var prev=MeadowGuide.flight(from,20,0,0);
		for (int i=1;i<=4*(to-from);i++) {
			double z=from+i*.25;
			var next=MeadowGuide.flight(z,20+2*i,z>LANDING.getZ()+.5?20:0,0);
			assertTrue(Math.abs(next.x-8.5)<=.71);
			assertTrue(Math.abs(next.y-prev.y)<.17,"Abrupt change at Z "+z);
			double above=next.y-BeyondMeadow.walkHeight((int)z);
			assertTrue(above>.96 && above<1.72,"Lost the path at Z "+z);
			prev=next;
		}
	}

	@Test void theGuideRisesFromLapisDipsAtTheLampAndLiftsFromTheIce() {
		var start=MeadowGuide.flight(LAPIS.getZ()+.5,0,0,0);
		var dip=MeadowGuide.flight(LANDING.getZ()+.5,44,10,0);
		var lift=MeadowGuide.flight(FOOT.getZ()+.5,500,20,26);
		assertEquals(8.5,start.x);
		assertEquals(75.12,start.y,.001);
		assertEquals(8.5,dip.x);
		assertTrue(dip.y>75 && dip.y<75.7);
		assertEquals(8.5,lift.x);
		assertTrue(lift.y>97 && lift.y<98);
	}
}
