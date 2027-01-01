package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class TwinShopsTest {
	private static Map<BlockPos,BlockState> shops;

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		shops=paint(-32,-16);
	}

	private static Map<BlockPos,BlockState> paint(int a,int b) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int i=a;i<=25;i+=16) for (int j=b;j<=22;j+=16) {
			int u=i,v=j;
			TwinShops.paint(new KingdomCanvas(3,u,v,(x,y,z,state)->{
				if ((x-u|z-v)>>>4!=0 || Math.abs(x)>25 || z< -8 || z>22 || y<97 || y>122)
					fail("Spill at "+new BlockPos(x,y,z));
				map.put(new BlockPos(x,y,z),state);
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		return shops.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void clear(int x,int y,int z) {
		for (int i=1;i<=2;i++) assertTrue(at(x,y+i,z).isAir(),new BlockPos(x,y+i,z)::toString);
	}

	@Test void shiftedBoundariesKeepBothRoofsAndTheSharedFlue() {
		var other=paint(-27,-9);
		assertEquals(shops.size(),other.size());
		shops.forEach((pos,state)->assertEquals(state,other.get(pos),pos::toString));
		assertTrue(at(-7,118,5).is(Blocks.BRICKS));
		assertTrue(at(10,116,8).is(Blocks.CUT_COPPER.waxed().unaffected()));
		assertTrue(at(0,122,11).is(Blocks.FLOWER_POT));
	}

	@Test void northForecourtReachesBothTradesAndTheFourWickDisplay() {
		for (int z=-8;z<=-5;z++) clear(0,97,z);
		for (int x=-4;x<=5;x++) clear(x,97,-5);
		for (int x:new int[]{-4,5}) {
			int door=x<0?0:2;
			for (int z=-5;z<=5;z++) if (z!=door) clear(x,97,z);
			assertTrue(at(x,98,door).is(Blocks.SPRUCE_DOOR));
			assertEquals(Direction.NORTH,at(x,98,door).getValue(DoorBlock.FACING));
			assertEquals(DoubleBlockHalf.UPPER,at(x,99,door).getValue(DoorBlock.HALF));
		}
		clear(-5,97,5);
		clear(4,97,5);
		assertTrue(at(3,98,5).is(Blocks.LOOM));
		assertEquals(new BlockPos(-5,99,6),TwinShops.CANDLE);
		var candle=shops.get(TwinShops.CANDLE);
		assertTrue(candle.is(Blocks.CANDLE));
		assertTrue(candle.getValue(BlockStateProperties.LIT));
		assertEquals(4,candle.getValue(BlockStateProperties.CANDLES).intValue());
		assertTrue(at(-5,98,6).isSolidRender());
	}

	@Test void stairsHaveTwoWideLandingsAtBothEnds() {
		for (int x=-12;x<=-4;x++) clear(x,97,4);
		for (int x=5;x<=16;x++) clear(x,97,4);
		for (int x:new int[]{-12,-11,15,16}) {
			clear(x,97,5);
			for (int i=0;i<6;i++) {
				var tread=at(x,98+i,6+i);
				assertTrue(tread.is(Blocks.SPRUCE_STAIRS));
				assertEquals(Direction.SOUTH,tread.getValue(StairBlock.FACING));
				clear(x,98+i,6+i);
			}
			assertTrue(at(x,103,12).is(Blocks.SPRUCE_PLANKS));
			clear(x,103,12);
		}
		for (int x=-11;x<=-9;x++) clear(x,103,12);
		for (int x=8;x<=15;x++) clear(x,103,12);
		assertTrue(at(-8,104,12).is(Blocks.BED.yellow()));
		assertTrue(at(7,104,12).is(Blocks.BED.cyan()));
	}
}
