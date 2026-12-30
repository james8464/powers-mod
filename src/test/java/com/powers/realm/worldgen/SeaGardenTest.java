package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SeaGardenTest {
	private static final int WIDTH=288;
	private static final int LAYER=WIDTH*WIDTH;

	private static int index(int x,int y,int z) {
		return (y+11)*LAYER+(z+144)*WIDTH+x+144;
	}

	@Test void shelvesAreSubmergedBranchesRootedAndBothChannelsNavigable() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		byte[] marked=new byte[44*LAYER];
		int[] writes={0},heights={0,0,0,0};
		for (int x=-136;x<=120;x+=16) for (int z=-136;z<=120;z+=16) {
			int west=x,north=z;
			SeaGarden.paint(new KingdomCanvas(3,x,z,(u,y,v,s)->{
				int rr=u*u+v*v;
				if ((u-west|v-north)>>>4!=0 || rr<74*74 || rr>134*134 || y< -10 || y>31)
					fail("Reef escaped its bed or tile at "+u+", "+y+", "+v);
				if (v>=0 && Math.abs(u)<=17) fail("South aisle obstructed");
				if (u>=64 && u<=72 && v>=66 && v<=94 && y>=-2 && y<=6)
					fail("Arch obstructed at "+u+", "+y+", "+v);
				if (s.hasBlockEntity() || s.isAir() || s.getBlock() instanceof FallingBlock)
					fail("Unstable garden block "+s);
				if (s.hasProperty(BlockStateProperties.WATERLOGGED) &&
						(s.getValue(BlockStateProperties.WATERLOGGED)!=(y<=0)
								|| s.getFluidState().isSourceOfType(Fluids.WATER)!=(y<=0)))
					fail("Wrong water line at "+u+", "+y+", "+v+" "+s);
				int i=index(u,y,v);
				if (marked[i]==0) writes[0]++;
				marked[i]=s.is(Blocks.SEA_PICKLE)?(byte)2:(byte)1;
				int quadrant=(u<0?0:1)+(v<0?0:2);
				heights[quadrant]=Math.max(heights[quadrant],y);
			}));
		}
		for (int h:heights) assertTrue(h>=22,"A reef lost its crown");

		// Seed only from the actual lake floor. A side-by-side diagonal
		// contact is not enough to count as a rooted branch.
		int[] queue=new int[writes[0]];
		int end=0,pickles=0;
		for (int i=LAYER;i<2*LAYER;i++) if (marked[i]!=0) {
			marked[i]=0;
			queue[end++]=i;
		}
		int[] neighbours={1,-1,WIDTH,-WIDTH,LAYER,-LAYER};
		for (int i=0;i<end;i++) for (int offset:neighbours) {
			int j=queue[i]+offset;
			if (marked[j]==0) continue;
			if (marked[j]==2) pickles++;
			marked[j]=0;
			queue[end++]=j;
		}
		assertTrue(pickles>=30);
		assertEquals(writes[0],end,"A plate or branch floats free of the volcanic bed");
	}
}
