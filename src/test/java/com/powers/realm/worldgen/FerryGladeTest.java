package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FerryGladeTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void threeWideOrchardPathsPassTheRootsAndKeepTwoBlocksOfHeadroom() {
		for (int turn : new int[]{0,2,3}) {
			var south=net.minecraft.core.Direction.SOUTH;
			for (int i=0;i<turn;i++) south=south.getClockWise();
			Map<BlockPos,BlockState> route=new HashMap<>();
			var centre=BlockPos.ZERO.relative(south,56).relative(south.getClockWise(),14);
			for (int x=centre.getX()-8;x<=centre.getX()+8;x+=16)
				for (int z=centre.getZ()-8;z<=centre.getZ()+8;z+=16)
					PrismCourt.paint(new KingdomCanvas(2,x,z,(u,y,v,state)->{
						if (y>=0 && y<=2) route.put(new BlockPos(u,y,v),state);
					}));
			// The arcade ends at radius 54. Follow the bend out to each threshold.
			for (int r=-1;r<=7;r++) {
				int shift=turn==2 && r>1 ? 0 : 1;
				for (int i=-1;i<=1;i++) {
					var foot=centre.relative(south,r).relative(south.getCounterClockWise(),shift+i);
					var ground=route.get(foot);
					assertTrue(ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.PACKED_MUD),foot::toString);
					for (int y=1;y<=2;y++)
						assertTrue(route.getOrDefault(foot.above(y),Blocks.AIR.defaultBlockState()).isAir(),foot::toString);
				}
			}
			assertTrue(route.get(centre.relative(south.getClockWise()).relative(south,-1).above()).is(Blocks.OAK_LOG));
		}
	}

	@Test
	void clearVaultsGroundedTreesAndSplitTreadsBelowTheWaterway() {
		Map<BlockPos,BlockState> cells=new HashMap<>();
		for (int x=-64;x<64;x+=16) for (int z=-64;z<64;z+=16) {
			PrismCourt.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				double r=Math.hypot(a,b);
				if (r>=38 && r<58 && !s.isAir()) cells.put(new BlockPos(a,y,b),s);
			}));
		}
		int roots=0, grass=0;
		for (var e:cells.entrySet()) {
			var p=e.getKey();
			var s=e.getValue();
			if (s.getBlock() instanceof LeavesBlock) assertTrue(s.getValue(LeavesBlock.PERSISTENT));
			if (p.getY()==1 && s.is(Blocks.OAK_LOG) && cells.get(p.below()).is(Blocks.ROOTED_DIRT)) roots++;
			if (p.getY()==1 && s.is(Blocks.TALL_GRASS)) grass++;
		}
		assertTrue(roots>=32);
		assertTrue(grass>32);
		for (int sector=0;sector<8;sector++) {
			double angle=sector*Math.PI/4;
			for (int r=44;r<=57;r++) {
				int x=(int)Math.round(Math.sin(angle)*r),z=-(int)Math.round(Math.cos(angle)*r);
				for (int y=28;y<=34;y++) {
					var cell=cells.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
					double radius=Math.hypot(x,z);
					if (radius<47 || radius>=55) assertTrue(cell.isAir());
					else if (y==32) assertTrue(cell.is(Blocks.SMOOTH_STONE));
					else if (y>=33 && radius>=49.5 && radius<52.5) assertTrue(cell.is(Blocks.WATER));
					else if (y==31) assertTrue(!cell.isAir());
				}
			}
		}
		for (int hand:new int[]{-1,1}) for (int i=0;i<9;i++) {
			int y=Math.min(i+1,9-i);
			if (y>2) continue;
			var p=new BlockPos(hand*5,y,-39-i);
			assertTrue(cells.get(p).getBlock() instanceof StairBlock);
			assertEquals(i<4?net.minecraft.core.Direction.NORTH:net.minecraft.core.Direction.SOUTH,
					cells.get(p).getValue(StairBlock.FACING));
		}
	}
}
