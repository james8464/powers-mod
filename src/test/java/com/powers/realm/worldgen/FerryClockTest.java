package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FerryClockTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void theWatchIsSuspendedAndReadableFromTheArrivalPlatform() {
		Map<BlockPos,Block> cells=new HashMap<>();
		for (int x=-24;x<=8;x+=16) for (int z=-40;z<=-8;z+=16) {
			var c=new KingdomCanvas(2,x,z,(a,y,b,state)->{
				if (y<=70) cells.put(new BlockPos(a,y,b),state.getBlock());
			});
			HubPlatform.paint(c);
			SkyFerry.paint(c);
		}
		for (int y=4;y<=55;y++) assertFalse(cells.containsKey(new BlockPos(0,y,0)),"Arrival beam");
		for (int x : new int[]{-10,10}) for (int z : new int[]{-23,-7}) {
			for (int y=41+(z+15)/2;y<=70;y++)
				assertNotNull(cells.get(new BlockPos(x,y,z)),"Broken suspension at "+x+","+y+","+z);
			assertSame(Blocks.IRON_CHAIN,cells.get(new BlockPos(x,45+(z+15)/2,z)));
		}
		// At ten past ten both hands point up, with the longer hand on the right.
		assertSame(Blocks.OCHRE_FROGLIGHT,visible(cells,0,39,-15));
		assertSame(Blocks.DEEPSLATE_TILES,visible(cells,-5,41,-12));
		assertSame(Blocks.POLISHED_BLACKSTONE,visible(cells,7,42,-11));
		assertSame(Blocks.CALCITE,visible(cells,8,43,-11),"Minute hand touches index");
		int[][] hours={{0,9},{6,8},{10,5},{10,0},{10,-5},{6,-8},
				{0,-9},{-6,-8},{-10,-5},{-10,0},{-10,5},{-6,8}};
		for (int i=0;i<hours.length;i++) {
			int v=hours[i][1];
			assertSame(Blocks.POLISHED_BLACKSTONE,visible(cells,hours[i][0],40+Math.floorDiv(v,2),v-15),"Hour "+i);
		}
	}

	// Trace from standing eye height to the centre of each relief block.
	private static Block visible(Map<BlockPos,Block> cells,int x,int y,int z) {
		for (int step=0;step<=512;step++) {
			double t=step/512.0;
			var pos=BlockPos.containing(.5+x*t,5.62+(y+.5-5.62)*t,.5+z*t);
			var block=cells.get(pos);
			if (block!=null && block!=Blocks.AIR) return block;
		}
		return Blocks.AIR;
	}
}
