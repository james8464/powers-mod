package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LastOrchardTest {
	private static Map<BlockPos,BlockState> orchard;

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		orchard=paint(0);
	}

	private static Map<BlockPos,BlockState> paint(int shift) {
		var blocks=new HashMap<BlockPos,BlockState>();
		for (int i=32-shift;i<=94;i+=16) for (int j=-32-shift;j<=22;j+=16) {
			int west=i,north=j;
			LastOrchard.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				assertTrue(x>=west && x<west+16 && z>=north && z<north+16);
				assertTrue(x>=39 && x<=94 && Math.abs(z)<=22 && y>=-10 && y<30);
				assertTrue(!state.hasBlockEntity() && state.getFluidState().isEmpty());
				blocks.put(new BlockPos(x,y,z),state);
			}));
		}
		return blocks;
	}

	private static BlockState at(int x,int y,int z) {
		return orchard.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test void threeWalkersCanReachTheStoneUnderTheShelteringBranch() {
		assertEquals(new BlockPos(1058,67,2056),LastOrchard.STONE);
		assertTrue(at(66,3,0).is(Blocks.MOSSY_COBBLESTONE));
		for (int x=39;x<=65;x++) for (int z=-1;z<=1;z++) {
			int h=x<55?0:1;
			var tile=at(x,h,z);
			if (x==55) assertEquals(Direction.EAST,tile.getValue(StairBlock.FACING));
			else assertTrue(tile.isSolidRender());
			for (int i=1;i<=3;i++) assertTrue(at(x,h+i,z).isAir(),new BlockPos(x,h+i,z)::toString);
		}
		assertTrue(at(68,2,0).is(Blocks.GRASS_BLOCK));
		assertTrue(at(68,3,0).is(Blocks.OAK_SAPLING));
		assertTrue(at(68,4,0).isAir() && at(68,5,0).isAir());
		assertTrue(at(68,6,0).is(Blocks.OAK_WOOD));
		assertEquals(1,orchard.values().stream().filter(s->s.is(Blocks.OAK_SAPLING)).count());
		assertEquals(2,orchard.values().stream().filter(s->s.is(Blocks.LANTERN)).count());
		for (Block flower:new Block[]{Blocks.CORNFLOWER,Blocks.DANDELION,Blocks.WHITE_TULIP,Blocks.ORANGE_TULIP})
			assertTrue(orchard.values().stream().filter(s->s.is(flower)).count()>5);
	}

	@Test void theIslandAndAllTheBranchesMeetAcrossChunkBorders() {
		assertEquals(orchard,paint(7));
		int deep=0,roots=0;
		var tree=new HashSet<BlockPos>();
		var joins=new ArrayDeque<BlockPos>();
		for (var e:orchard.entrySet()) {
			var s=e.getValue();
			var p=e.getKey();
			if (p.getY()==-10) deep++;
			if (s.is(Blocks.HANGING_ROOTS)) {
				assertTrue(orchard.get(p.above()).is(Blocks.ROOTED_DIRT),p::toString);
				roots++;
			}
			boolean leaf=s.getBlock() instanceof LeavesBlock;
			if (leaf) assertTrue(s.getValue(LeavesBlock.PERSISTENT));
			if (leaf || s.is(Blocks.BIRCH_LOG) || s.is(Blocks.BIRCH_WOOD) || s.is(Blocks.DARK_OAK_WOOD) || s.is(Blocks.SPRUCE_LOG) || s.is(Blocks.STRIPPED_SPRUCE_LOG)
					|| s.is(Blocks.STRIPPED_OAK_WOOD) || s.is(Blocks.OAK_WOOD)) {
				tree.add(p);
				if (!leaf && p.getY()<=5 && at(p.getX(),p.getY()-1,p.getZ()).isSolidRender())
					joins.add(p);
			}
		}
		assertTrue(deep>10 && roots>15 && tree.size()>2200);
		var steps=Direction.values();
		while (!joins.isEmpty()) {
			var p=joins.pop();
			if (!tree.remove(p)) continue;
			for (Direction step:steps) joins.add(p.relative(step));
		}
		assertTrue(tree.isEmpty(),()->"Hanging bough at "+tree.iterator().next());
	}
}
