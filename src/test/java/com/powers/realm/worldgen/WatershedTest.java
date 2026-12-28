package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WatershedTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void theSurveyKeepsItsHighSpursAndCutChannels() {
		for(int city=0;city<=7;city++) {
			double high=-1,low=1;
			for(int x=-120;x<120;x++) for(int z=-120;z<120;z++) {
				double v=Quarry.relief(city,x,z);
				high=Math.max(high,v);
				low=Math.min(low,v);
			}
			assertTrue(high>.8 && low<-.8);
		}
	}

	@Test
	void springBedAndOutlineAreIndependentOfChunkOrigin() {
		int[] sites={2,23,47,65,65,86,106,132,126,147,167,194,189,211};
		for(int i=0;i<sites.length;i++) {
			int style=sites[i], city=i/2;
			var baseline=paint(city,style,0);
			assertEquals(baseline,paint(city,style,9));
			int depth=0, summit=0, water=0;
			for(int x=-23;x<=23;x++) for(int z=-23;z<=23;z++) {
				int y=Headwaters.height(style,x,z);
				if(Math.max(Math.abs(x),Math.abs(z))==23) assertEquals(0,y);
				summit=Math.max(summit,y);
				depth=Math.min(depth,y);
				if(y< -1) {
					assertEquals(Blocks.WATER,baseline.get(key(x,-1,z)));
					for(int step:new int[]{-1,1}) {
						assertTrue(Headwaters.height(style,x+step,z)<=3,"Vertical bank at "+style);
						assertTrue(Headwaters.height(style,x,z+step)<=3,"Vertical bank at "+style);
					}
					water++;
				}
			}
			assertTrue(summit>=6 && depth<=-3 && water>=30,"Survey "+style);
		}
	}

	private static int key(int x,int y,int z) { return ((x+32)*64+z+32)*128+y+16; }

	private static Map<Integer,Block> paint(int city,int seed,int shift) {
		var plan=new HashMap<Integer,Block>();
		for(int a=-40+shift;a<=23;a+=16) for(int b=-40+shift;b<=23;b+=16) {
			var c=new KingdomCanvas(city,a,b,(x,y,z,state)->plan.put(key(x,y,z),state.getBlock()));
			Headwaters.grow(new KingdomLot(c,0,0,0),seed);
		}
		return plan;
	}

	@Test
	void horizontalAndDiagonalClaimsAcrossChunkLinesProtectTheSameApron() {
		int[] halo=new int[32];
		halo[7]=1<<11;
		halo[24]=1<<25;
		assertEquals(1,PlotClearance.distance(halo,0,3));
		assertEquals(5,PlotClearance.distance(halo,4,4));
		assertEquals(2,PlotClearance.distance(halo,15,15));
		assertEquals(7,PlotClearance.distance(halo,7,9));
	}
}
