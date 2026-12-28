package com.powers.realm.worldgen;

import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class DistrictCraftTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final int WIDTH=47, AREA=WIDTH*WIDTH;
	private static int at(int x,int y,int z) {
		return (y+5)*AREA+(x+23)*WIDTH+z+23;
	}

	private static void paint(BlockState[] cells,int city,int turn,int style,char plan,int shift) {
		Arrays.fill(cells,null);
		for (int a=-32-shift;a<=23;a+=16) for (int b=-32-shift;b<=23;b+=16) {
			var c=new KingdomCanvas(city,a,b,(x,y,z,s)->{
				if (Math.abs(x)>23 || Math.abs(z)>23 || y< -5 || y>58)
					fail(plan+" "+city+" escaped district at "+x+","+y+","+z);
				cells[at(x,y,z)]=s;
			});
			KingdomStreets.district(new KingdomLot(c.finished(),0,0,turn),plan,style);
		}
	}

	@Test
	void housingAndTradesRemainWithinThePlotOnShiftedChunkGrids() {
		var first=new BlockState[64*AREA];
		var second=new BlockState[first.length];
		for (int city=0;city<7;city++) for (int turn=0;turn<4;turn++) {
			for (char plan : "BHMAFDRWGCO".toCharArray()) {
				int style=city*40+turn+3;
				paint(first,city,turn,style,plan,0);
				paint(second,city,turn,style,plan,7);
				int n=Arrays.mismatch(first,second);
				if (n!=-1) fail(plan+" "+city+" turn "+turn+" mismatch at "+(n%AREA/WIDTH-23)+
						","+(n/AREA-5)+","+(n%WIDTH-23)+" "+first[n]+" | "+second[n]);
			}
		}
	}

	@Test
	void tradeHallsKeepTheCartLaneAndUpperGalleryUsable() {
		var cells=new BlockState[64*AREA];
		for (int city=0;city<7;city++) {
			paint(cells,city,0,city+3,'A',0);
			int z=city==1 || city==4 || city==6 ? -8 : -11;
			for (int x=-7;x<=7;x++) open(cells,x,6,z);
			for (int v=-23;v<=23;v++) open(cells,Math.clamp((v-1)/3,0,3),0,v);
			paint(cells,city,0,city+3,'M',0);
			for (int x=-2;x<=2;x++) for (int v=-23;v<=23;v++) open(cells,x,0,v);
		}
	}

	private static void open(BlockState[] cells,int x,int y,int z) {
		var floor=cells[at(x,y,z)];
		assertNotNull(floor);
		assertTrue(floor.isSolidRender(),"Floor at "+x+","+y+","+z);
		for (int j=1;j<=2;j++) {
			var b=cells[at(x,y+j,z)];
			if (b!=null && !b.isAir()) fail("Blocked by "+b+" at "+x+","+(y+j)+","+z);
		}
	}
}
