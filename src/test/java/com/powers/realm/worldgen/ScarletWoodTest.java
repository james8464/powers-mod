package com.powers.realm.worldgen;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScarletWoodTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}
	@Test void walkingRoutesAndShore() {
		assertEquals(83,ScarletWood.grade(0,54));
		int last=83;
		for (int x=0;x>=-58;x--) {
			int z=54+(int)Math.round(4*Math.sin(Math.PI*x/29));
			int y=ScarletWood.grade(x,z);
			assertTrue(y>=last && y<=last+1);
			last=y;
		}
		assertEquals(93,last);
		for(int z=18;z<=54;z++) assertEquals(83,ScarletWood.grade((int)Math.round(3*Math.sin(Math.PI*(z-18)/36)),z));
		for (int x=-136;x<=136;x++) for(int z=-136;z<=136;z++)
			if (Math.abs(Math.hypot(x,z)-135)<=1) assertTrue(ScarletWood.grade(x+24,z+132)>=78);
	}
	@Test void everyStepToTheHushIsWalkable() {
		int previous=Mire.LANDING.getY();
		for (int z=154;z>=17;z--) {
			int x=(int)Math.round(Mire.centreline(z));
			int y=Mire.grade(x,z);
			assertTrue(Math.abs(previous-y)<=1,"cliff at "+z);
			for(int dx=-2;dx<=2;dx++) assertEquals(y,Mire.grade(x+dx,z));
			previous=y;
		}
		assertEquals(71,previous);
	}
	@Test void exchangeRoadMeetsTheCourtWithoutCliffs() {
		int previous=83;
		for(int x=-25;x>=-81;x--) {
			int z=ExchangeRoad.lane(x),y=ScarletWood.grade(x,z);
			assertTrue(Math.abs(previous-y)<=1,"step at "+x);
			for(int a=-3;a<=3;a++) assertEquals(y,ScarletWood.grade(x,z+a));
			previous=y;
		}
		assertEquals(93,previous);
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++)
			assertEquals(92,ScarletWood.grade(x-65,z+5));
	}
	@Test void shotCoverageStopsAtTheLastWatchAndExcludesTheLab() {
		var centre=ScarletWood.CENTRE;
		assertTrue(com.powers.realm.ScarletScreen.inside(centre.east(144)));
		assertFalse(com.powers.realm.ScarletScreen.inside(centre.east(145)));
		assertFalse(com.powers.realm.ScarletScreen.inside(centre.below(6)));
		assertTrue(com.powers.realm.ScarletScreen.inside(ExchangeRoad.DIAL));
		for(var post:WoodWatch.values()) assertTrue(com.powers.realm.ScarletScreen.inside(post.lever));
	}
	@Test void orchardStepsStayOnGradeAcrossEveryTurn() {
		assertEquals(132,ScarletWood.grade(24,-149));
		int y=132;
		for(int b=14;b<=101;b++) {
			int height=LensStair.height(b);
			assertTrue(y==height || y==height+1);
			for(int dx=-3;dx<=3;dx++)
				assertEquals(height,ScarletWood.grade(24+LensStair.axis(b)+dx,b-149),"stair "+b);
			y=height;
		}
		assertEquals(83,y);
	}
}
