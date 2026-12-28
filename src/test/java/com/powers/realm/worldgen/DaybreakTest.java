package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DaybreakTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void theFalconAndTheTreeHaveTheSameProfileAcrossChunkSeams() {
		for (RealmAtlas realm : new RealmAtlas[]{RealmAtlas.LIGHT,RealmAtlas.BETWEEN}) {
			long baseline = survey(realm,0,0);
			assertNotEquals(0,baseline);
			for (int offset=1;offset<16;offset++)
				assertEquals(baseline,survey(realm,offset,(offset*7)%16),realm + " at offset " + offset);
		}
	}

	private long survey(RealmAtlas realm,int dx,int dz) {
		long[] digest={0};
		for(int x=-144+dx;x<=160;x+=16) for(int z=-208+dz;z<=-24;z+=16) {
			int left=x,north=z;
			var land=new RealmLandscape(realm,x,z,(a,y,b,state)->{
				if ((a-left|b-north)>>>4!=0 || y<0 || y>=320 || b>=-40)
					fail("Outside the north avenue at " + a + "," + y + "," + b);
				if (Math.abs(a-8)<=4 && y<=69) fail("Low obstacle on the central path");
				long key=((long)(a+144)*320+y)*256+b+208;
				digest[0]+= (key*0x9e3779b97f4a7c15L) ^ state.hashCode();
			},Blocks.SEA_LANTERN);
			Daybreak.paint(land);
		}
		return digest[0];
	}

	@Test
	void eachLandmarkLeavesItsCentralWalkOpen() {
		assertEquals(Blocks.OBSIDIAN,at(RealmAtlas.LIGHT,7,202,-87));
		assertEquals(Blocks.SEA_LANTERN,at(RealmAtlas.LIGHT,8,163,-85));
		assertEquals(Blocks.SEA_LANTERN,at(RealmAtlas.BETWEEN,15,176,-113));
		for(var realm : new RealmAtlas[]{RealmAtlas.LIGHT,RealmAtlas.BETWEEN}) {
			for (int z=-41;z>=-108;z-=16) {
				int from=z-15;
				var l=new RealmLandscape(realm,0,from,(x,y,b,state)->{
					if (Math.abs(x-8)<=4 && b>=-108 && y>=65 && y<=68) assertTrue(state.isAir());
				},Blocks.SEA_LANTERN);
				l.paint();
			}
		}
	}

	private Block at(RealmAtlas realm,int x,int y,int z) {
		Block[] b={null};
		var l=new RealmLandscape(realm,x-8,z-8,(a,h,d,state)->{
			if(a==x && d==z && h==y) b[0]=state.getBlock();
		},Blocks.SEA_LANTERN);
		l.paint();
		return b[0];
	}
}
