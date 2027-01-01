package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionFairTest {
	private static BlockState[] town;

	@BeforeAll static void layStreets() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		town=paint(0,0);
	}

	private static int index(int x,int y,int z) {
		return ((x-12)*91+z-10)*27+y;
	}

	private static BlockState[] paint(int x0,int z0) {
		var out=new BlockState[105*91*27];
		for (int a=x0;a<=116;a+=16) for (int b=z0;b<=100;b+=16) {
			int i=a,j=b;
			UnionFair.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				if ((x-i|z-j)>>>4!=0 || x<12 || x>116 || z<10 || z>100 || x*x+z*z>=136*136 || y<0 || y>26)
					fail("Outside fair bounds at "+new BlockPos(x,y,z));
				out[index(x,y,z)]=state;
			}));
		}
		return out;
	}

	private static BlockState at(int x,int y,int z) {
		var block=town[index(x,y,z)];
		return block!=null?block:Blocks.AIR.defaultBlockState();
	}

	private static void walk(int x,int floor,int z) {
		var pos=new BlockPos(x,floor,z);
		assertFalse(at(x,floor,z).isAir(),pos::toString);
		for (int y=1;y<=3;y++) assertTrue(at(x,floor+y,z).isAir(),()->"Obstruction above "+pos);
	}

	@Test void avenuesTheBarnAndTheApproachToTheSewerStayOpen() {
		for (int i=-2;i<=2;i++) {
			assertTrue(at(12,0,46+i).is(Blocks.STONE_BRICKS));
			assertTrue(at(62+i,0,10).is(Blocks.STONE_BRICKS));
			for (int x=12;x<=77;x++) walk(x,0,46+i);
			for (int z=10;z<=90;z++) walk(62+i,0,z);
			for (int z=70;z<=90;z++) walk(76+i,0,z);
			for (int z=94;z<=100;z++) walk(80+i,0,z);
		}
		for (int y=1;y<=7;y++) {
			var rung=at(72,y,72);
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(Direction.NORTH,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(72,y,73).is(Blocks.STRIPPED_SPRUCE_WOOD));
		}
	}

	@Test void allFiveShopsOpenOntoAClimbToTheUpperFloor() {
		for (int[] shop:new int[][]{{23,33,1},{44,32,1},{75,30,1},{24,58,-1},{46,61,-1}}) {
			int x=shop[0],z=shop[1],s=shop[2];
			for (int h=1;h<=2;h++) {
				var door=at(x,h,z);
				assertTrue(door.is(Blocks.OAK_DOOR));
				assertEquals(s>0?Direction.SOUTH:Direction.NORTH,door.getValue(BlockStateProperties.HORIZONTAL_FACING));
				assertEquals(h==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,
						door.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
			}
			walk(x,0,z-s);
			for (int d=0;d<=3;d++) walk(x+s*d,0,z-2*s);
			for (int h=1;h<=6;h++) {
				int step=z-(h+2)*s;
				walk(x+3*s,h,step);
				var block=at(x+3*s,h,step);
				assertTrue(block.is(Blocks.SPRUCE_STAIRS));
				assertEquals(s>0?Direction.NORTH:Direction.SOUTH,block.getValue(StairBlock.FACING));
			}
			walk(x+3*s,6,z-9*s);
		}
	}

	@Test void aNineteenBlockFiringLaneAndFifteenDustScoringLine() {
		var centre=new BlockPos(-2304,84,2112);
		assertEquals(centre.offset(89,3,37),UnionFair.GAME);
		assertEquals(centre.offset(89,0,56),UnionFair.LINE);
		assertTrue(at(89,0,56).is(Blocks.CHISELED_STONE_BRICKS));
		assertTrue(at(89,3,37).is(Blocks.TARGET));
		assertTrue(at(89,4,37).is(Blocks.REDSTONE_LAMP));
		assertTrue(at(104,3,36).is(Blocks.REDSTONE_LAMP));
		for (int z=38;z<=56;z++) for (int x=88;x<=90;x++) walk(x,0,z);
		for (int x=89;x<=103;x++) {
			var dust=at(x,3,36);
			assertTrue(dust.is(Blocks.REDSTONE_WIRE));
			assertTrue(at(x,2,36).is(Blocks.STONE_BRICKS));
			assertEquals(RedstoneSide.SIDE,dust.getValue(BlockStateProperties.EAST_REDSTONE));
			assertEquals(RedstoneSide.SIDE,dust.getValue(x==89?BlockStateProperties.SOUTH_REDSTONE:
					BlockStateProperties.WEST_REDSTONE));
			assertEquals(0,dust.getValue(BlockStateProperties.POWER));
		}
	}

	@Test void shiftingTheChunkGridDoesNotCutBuildingsOrWiring() {
		var shifted=paint(9,5);
		for (int x=12;x<=116;x++) for (int z=10;z<=100;z++) for (int y=0;y<=26;y++) {
			int i=index(x,y,z);
			if (town[i]!=shifted[i]) fail("Lost fair detail at "+new BlockPos(x,y,z));
		}
	}
}
