package com.powers.realm.worldgen;

import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class WallGuildsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void walksAndStairsStayOpenAndLandmarksSurviveOffsetChunks() {
		var silhouettes=new HashSet<Integer>();
		for(int city=0;city<7;city++) {
			for(int face=0;face<4;face++) {
				int[] columns=draw(city,face,0);
				for(int offset : new int[]{3,7,12})
					assertArrayEquals(columns,draw(city,face,offset),city+" side "+face+" offset "+offset);
				if(face==0) {
					int[] heights=Arrays.copyOf(columns,441);
					assertTrue(Arrays.stream(heights).max().orElseThrow()>48);
					assertTrue(silhouettes.add(Arrays.hashCode(heights)), "Duplicate south skyline");
				}
			}
		}
	}

	private static int[] draw(int city,int face,int offset) {
		int[] columns=new int[441*25];
		int[] rungs={0};
		for(int x=-224-offset;x<=220;x+=16) for (int z=208-offset;z<=240;z+=16) {
			int left=x, front=z;
			var c=new KingdomCanvas(city,x,z,(u,h,v,state) -> {
				if (u<left || u>=left+16 || v<front || v>=front+16) fail("Crossed chunk");
				if (Math.abs(u)>220 || v<217 || v>240 || h<1 || h>80) fail("Escaped rampart "+city+" at "+u+","+h+","+v);
				if (v>=226 && v<=232 && h>=13 && h<=16) fail("Blocked walk "+u+","+v);
				if (v==224 && h>=13 && h<=16 && Math.floorMod(Math.abs(u)-49,72)<=4)
					fail("Blocked stair access "+u);
				if (state.is(Blocks.LADDER)) rungs[0]++;
				if (state.getBlock() instanceof LeavesBlock) assertTrue(state.getValue(LeavesBlock.PERSISTENT));
				columns[u+220]=Math.max(h,columns[u+220]);
				int col=(v-216)*441+u+220;
				columns[col]=31*columns[col]+31*h+state.hashCode();
			});
			WallGuilds.paint(new KingdomLot(c,0,0,0),face);
		}
		assertEquals(face==0 ? 8 : 0,rungs[0]);
		return columns;
	}
}
