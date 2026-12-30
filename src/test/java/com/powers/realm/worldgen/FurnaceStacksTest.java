package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FurnaceStacksTest {
	private static BlockState[] cells;

	@BeforeAll static void build() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		// The central aisle follows a chunk seam through both arches.
		cells=capture(-32,-44);
	}

	private static int index(int x,int y,int z) {
		return (y*59+z+29)*61+x+30;
	}

	private static BlockState[] capture(int left,int top) {
		var grid=new BlockState[61*59*9];
		for (int a=left;a<=30;a+=16) for (int b=top;b<=29;b+=16) {
			int west=a,north=b;
			FurnaceStacks.paint(new KingdomCanvas(0,a,b,(x,y,z,state)->{
				if (((x-west|z-north)>>>4)!=0 || Math.abs(x)>30 || Math.abs(z)>29 || y<0 || y>8)
					fail("Outside library at "+new BlockPos(x,y,z));
				grid[index(x,y,z)]=state;
			}));
		}
		return grid;
	}

	private static BlockState at(int x,int y,int z) {
		var state=cells[index(x,y,z)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	@Test void shiftedChunkSeamsNeverCostALampOrAnEndCap() {
		assertArrayEquals(cells,capture(-40,-32));
	}

	private static void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Obstruction at "+new BlockPos(x,y,z)+": "+at(x,y,z));
	}

	private static void lane(int x,int z) {
		if (!at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,new BlockPos(x,0,z),Direction.UP))
			fail("Missing paving at "+new BlockPos(x,0,z));
		for (int y=1;y<=3;y++) clear(x,y,z);
	}

	@Test void threeWalkFromTheDoorAroundTheBrazierAndUpBehindTheLastShelf() {
		for (int x=-1;x<=1;x++) for (int z=29;z>=7;z--) lane(x,z);
		for (int x=0;x<=26;x++) for (int z=7;z<=9;z++) lane(x,z);
		for (int x:new int[]{12,17,22,25}) assertTrue(at(x,0,8).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		for (int x=24;x<=26;x++) {
			for (int z=4;z<=6;z++) lane(x,z);
			for (int y=1;y<=8;y++) {
				int z=4-y;
				var tread=at(x,y,z);
				assertTrue(tread.is(Blocks.RED_NETHER_BRICK_STAIRS));
				assertEquals(Direction.NORTH,tread.getValue(StairBlock.FACING));
				assertEquals(Half.BOTTOM,tread.getValue(StairBlock.HALF));
				for (int h=y+1;h<=Math.min(8,y+3);h++) clear(x,h,z);
			}
			assertTrue(at(x,8,-5).is(Blocks.RED_NETHER_BRICKS));
		}
	}

	@Test void theUpperWindowLooksStraightIntoABankedCrucible() {
		for (int x=-5;x<=5;x++) for (int z=-4;z<=4;z++) clear(x,8,z);
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
			assertTrue(at(x,0,z).is(Blocks.LAVA));
			for (int y=1;y<=8;y++) clear(x,y,z);
		}
		for (int x=-30;x<=30;x++) for (int z=-29;z<=29;z++) {
			if (!at(x,0,z).is(Blocks.LAVA)) continue;
			assertTrue(at(x,0,z).getFluidState().isSource());
			assertTrue(Math.abs(x)<=6 && Math.abs(z)<=5);
			for (var d:Direction.Plane.HORIZONTAL) {
				int u=x+d.getStepX(),v=z+d.getStepZ();
				var bank=at(u,0,v);
				assertTrue(bank.is(Blocks.LAVA) || bank.isFaceSturdy(EmptyBlockGetter.INSTANCE,
						new BlockPos(u,0,v),d.getOpposite()));
			}
			for (int a=x-4;a<=x+4;a++) for (int b=z-4;b<=z+4;b++) for (int y=0;y<=3;y++)
				if (at(a,y,b).ignitedByLava()) fail("Tinder near the pool at "+new BlockPos(a,y,b));
		}
	}

	@Test void laddersAndLampsKeepTheirSupportsEvenInTheScorchedCases() {
		for (int x=-30;x<=30;x++) for (int z=-29;z<=29;z++) for (int y=1;y<=7;y++) {
			var state=at(x,y,z);
			Direction d;
			if (state.is(Blocks.LADDER)) d=state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
			else if (state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN))
				d=state.getValue(BlockStateProperties.HANGING) ? Direction.UP : Direction.DOWN;
			else continue;
			var support=new BlockPos(x,y,z).relative(d);
			var block=at(support.getX(),support.getY(),support.getZ());
			if (!block.is(Blocks.IRON_CHAIN) && !block.isFaceSturdy(EmptyBlockGetter.INSTANCE,support,d.getOpposite()))
				fail("Missing support for "+state+" at "+support);
		}
	}
}
