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
