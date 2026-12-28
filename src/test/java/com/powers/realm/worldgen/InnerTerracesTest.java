package com.powers.realm.worldgen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class InnerTerracesTest {
	@Test
	void highAndLowWardsStayLevelAcrossEveryPossibleBuildingFootprint() {
		int[] anchors={-187,-123,-48,48,123,187};
		for (int city=0;city<7;city++) {
			int high=0,low=0;
			for (int x:anchors) for (int z:anchors) {
				if (Math.max(Math.abs(x),Math.abs(z))<86) continue;
				int centre=InnerTerraces.height(city,x,z);
				high=Math.max(high,centre);
				low=Math.min(low,centre);
				// Includes the complete 47x47 plan and both allowed offsets.
				int w=Math.abs(x)==48 ? 23 : 25, d=Math.abs(z)==48 ? 23 : 25;
				for (int a=x-w;a<=x+w;a++) for (int b=z-d;b<=z+d;b++) {
					if (InnerTerraces.height(city,a,b)!=centre) fail("Split lot "+city+" at "+a+","+b);
				}
			}
			assertTrue(high-low>=16,"Missing valley in city "+city);
		}
	}
}
