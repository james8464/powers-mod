package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefugeGreenTest {
	private static Map<BlockPos,BlockState> green;

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		green=paint(0);
	}

	private static Map<BlockPos,BlockState> paint(int shift) {
		var blocks=new HashMap<BlockPos,BlockState>();
		for (int i=56-shift;i<=87;i+=16) for (int j=-40-shift;j<=25;j+=16) {
			int west=i,north=j;
			RefugeGreen.paint(new KingdomCanvas(2,i,j,(x,y,z,state)->{
				assertTrue(x>=west && x<west+16 && z>=north && z<north+16);
				assertTrue(x>=62 && x<=87 && z>=-26 && z<=25 && y>=0 && y<=22);
				assertTrue(state.getFluidState().isEmpty());
				blocks.put(new BlockPos(x,y,z),state);
			}));
		}
		return blocks;
	}

	private static BlockState at(int x,int y,int z) {
		return green.getOrDefault(new BlockPos(x,y,z),y==0?Blocks.GRASS_BLOCK.defaultBlockState():Blocks.AIR.defaultBlockState());
	}

	private static void walk(int x,int z) {
		assertTrue(at(x,0,z).isSolidRender() && at(x,1,z).isAir() && at(x,2,z).isAir(),
				new BlockPos(x,1,z)::toString);
	}

	@Test void theRoadPassesTheSquareAndTheGardenDoorOpensOntoTheNursery() {
		assertEquals(green,paint(7));
		for (int x=62;x<=85;x++) walk(x,0);
		for (int z=-7;z<=5;z++) for (int x=75;x<=77;x++) walk(x,z);
		for (int x=74;x<=78;x++) {
			assertTrue(at(x,1,6).is(Blocks.OAK_STAIRS));
			assertEquals(Direction.SOUTH,at(x,1,6).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(x,2,6).isAir() && at(x,3,6).isAir());
			walk(x,5);
		}
		assertTrue(at(76,1,-8).is(Blocks.OAK_DOOR));
		assertTrue(at(73,1,-19).is(Blocks.BED.green()));
		assertTrue(at(73,1,-18).is(Blocks.BED.green()));
		assertEquals(DoubleBlockHalf.UPPER,at(76,2,-8).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		for (int z=-9;z>=-14;z--) walk(76,z);
		for (int x=65;x<=76;x++) walk(x,-14);
		for (int x:new int[]{72,73,79,80}) {
			assertTrue(at(x,2,-8).isAir() && at(x,3,-8).isAir());
			assertTrue(at(x,4,-8).is(Blocks.STAINED_GLASS_PANE.lime()));
		}
		assertTrue(at(77,1,-19).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(65,1,-17).is(Blocks.COMPOSTER));
	}

	@Test void theOakAndItsLightsRemainAttachedAndTheRosesHaveBothHalves() {
		var tree=new HashSet<BlockPos>();
		int roses=0;
		for (var e:green.entrySet()) {
			var p=e.getKey();
			var s=e.getValue();
			int x=p.getX(),y=p.getY(),z=p.getZ();
			if (s.is(Blocks.LANTERN)) {
				int step=s.getValue(BlockStateProperties.HANGING)?1:-1;
				assertTrue(!at(x,y+step,z).isAir(),p::toString);
			}
			if (s.is(Blocks.ROSE_BUSH) && y==1) {
				assertTrue(at(x,0,z).is(Blocks.GRASS_BLOCK));
				assertEquals(DoubleBlockHalf.UPPER,at(x,2,z).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
				roses++;
			}
			if (z>=3 && y>=4 && s.getBlock() instanceof LeavesBlock) {
				assertTrue(s.getValue(LeavesBlock.PERSISTENT));
				tree.add(p);
			}
			if (z>=3 && (s.is(Blocks.OAK_LOG) || s.is(Blocks.OAK_WOOD))) tree.add(p);
		}
		assertTrue(roses>=10);
		for (int x:new int[]{70,82}) for (int z:new int[]{-3,3}) {
			assertTrue(at(x,1,z).is(Blocks.CHISELED_QUARTZ_BLOCK));
			assertTrue(at(x,2,z).is(Blocks.LANTERN));
		}
		assertTrue(tree.size()>1250);
		var queue=new ArrayDeque<BlockPos>();
		queue.add(new BlockPos(68,1,10));
		var directions=Direction.values();
		while (!queue.isEmpty()) {
			var p=queue.pop();
			if (!tree.remove(p)) continue;
			for (Direction face:directions) queue.add(p.relative(face));
		}
		assertTrue(tree.isEmpty(),()->"Detached branch at "+tree.iterator().next());
	}
}
