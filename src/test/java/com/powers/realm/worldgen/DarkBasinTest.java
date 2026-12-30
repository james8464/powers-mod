package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class DarkBasinTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final int START=-368, WIDTH=240;
	private static final int[] DARK=draw(RealmAtlas.DARK);

	// Supply a sentinel for the dormant state, as in SovereignCourtTest.
	// Each column must be written once from the original foundation upwards.
	private static int[] draw(RealmAtlas realm) {
		var ground=Blocks.COAL_BLOCK.defaultBlockState();
		var tops=new int[WIDTH*WIDTH];
		Arrays.fill(tops,52);
		for (int a=START;a<START+WIDTH;a+=16) for (int b=START;b<START+WIDTH;b+=16) {
			int x0=a,z0=b;
			var land=new RealmLandscape(realm,a,b,(x,y,z,state)->{
				if (x<x0 || x>=x0+16 || z<z0 || z>=z0+16) fail("Escaped tile at "+x+", "+z);
				if (state!=ground || ++tops[(x-START)*WIDTH+z-START]!=y)
					fail("Unexpected material or discontinuity at "+x+", "+y+", "+z);
			},Blocks.SEA_LANTERN);
			SovereignCourt.paint(land,ground);
		}
		return tops;
	}

	private static int top(int dx,int dz) {
		return DARK[(dx-248-START)*WIDTH+dz-248-START];
	}

	@Test
	void darkOnlyWithNoVerticalCliffsOrInteriorObstructions() {
		var light=draw(RealmAtlas.LIGHT);
		for (int i=0;i<DARK.length;i++) {
			int x=i/WIDTH,z=i%WIDTH;
			if (light[i]!=64 || DARK[i]<64 || DARK[i]>96) fail("Incorrect realm surface at "+i);
			if (x>0 && Math.abs(DARK[i]-DARK[i-WIDTH])>1 || z>0 && Math.abs(DARK[i]-DARK[i-1])>1)
				fail("Double riser at "+(x+START)+", "+(z+START));
			int dx=x+START+248,dz=z+START+248;
			if (DARK[i]>64 && (dx*dx+dz*dz>=112*112 || dx*dx+dz*dz<=32*32 || Math.abs(dx-dz)<=7))
				fail("Blocked court, entrance or exterior at "+(x+START)+", "+(z+START));
		}
	}

	@Test
	void bothCrescentsHaveBroadLandingsAndTwoHighSeats() {
		assertEquals(new BlockPos(-248,64,-248),DarkBasin.CENTRE);
		for (int s:new int[]{-1,1}) {
			assertEquals(64,top(35*s,0));
			assertEquals(65,top(36*s,0));
			assertEquals(65,top(0,33*s));
			for (int r=46;r<=48;r++) assertEquals(74,top(r*s,0));
			for (int r=63;r<=65;r++) assertEquals(88,top(r*s,0));
			assertEquals(96,top(73*s,0));
			assertEquals(96,top(0,70*s));
		}
		assertTrue(top(50,-50)>top(-50,50));
		assertTrue(top(-50,50)>80);
	}

	@Test
	void siteLeavesTheOriginalDistrictsRoadsAndCrystalArrivalAlone() {
		for (int i=0;i<DARK.length;i++) {
			if (DARK[i]<=64) continue;
			int x=i/WIDTH+START,z=i%WIDTH+START;
			for (var site:RealmAtlas.DARK.districts()) assertFalse(site.contains(x,z));
			assertTrue(Math.abs(x-8)>10 && Math.abs(z-8)>10);
			assertTrue(Math.abs(x-SovereignCourt.X)>224 || Math.abs(z-SovereignCourt.Z)>264);
		}
		for (int pos=-128;pos<=0;pos+=16) {
			var land=new RealmLandscape(RealmAtlas.DARK,pos,pos,(x,y,z,state)->{
				if (y>64) fail("Obstruction on way from spawn at "+x+", "+z);
			},Blocks.SEA_LANTERN);
			assertFalse(DarkBasin.intersects(land));
			SovereignCourt.paint(land,Blocks.COAL_BLOCK.defaultBlockState());
		}
	}
}
