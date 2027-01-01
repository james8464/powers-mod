package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LastHouseTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> draw(int x0,int z0) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=x0;i<=17;i+=16) for (int j=z0;j<=8;j+=16) {
			int a=i,b=j;
			LastHouse.paint(new KingdomCanvas(3,i,j,(x,y,z,state)->{
				assertTrue(((x-a|z-b)>>>4)==0 && Math.abs(x)<=17 && z>=-24 && z<=8);
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@Test
	void stableAcrossChunkEdges() {
		assertEquals(draw(-32,-32),draw(-21,-29));
	}

	private static void walk(Map<BlockPos,BlockState> map,int x,int y,int z) {
		var pos=new BlockPos(x,y,z);
		assertTrue(map.containsKey(pos.below()),"Missing floor at "+pos);
		assertFalse(map.containsKey(pos) || map.containsKey(pos.above()),"Blocked at "+pos);
	}

	@Test
	void reportAndStairsAccessible() {
		var map=draw(-32,-32);
		for (int z=8;z>=-6;z--) {
			if (z==0) {
				for (int y=99;y<=100;y++) assertTrue(map.get(new BlockPos(0,y,z)).is(Blocks.DARK_OAK_DOOR));
			} else walk(map,0,z>3?98:99,z);
		}
		var lectern=map.get(LastHouse.REPORT);
		assertTrue(lectern.is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,lectern.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(map.containsKey(LastHouse.REPORT.above()));
		for (int x=-5;x<0;x++) walk(map,x,99,-3);
		for (int i=0;i<6;i++) {
			assertTrue(map.get(new BlockPos(-5,99+i,-4-i)).is(Blocks.SPRUCE_STAIRS));
			walk(map,-5,100+i,-4-i);
		}
		for (int x=-5;x<=1;x++) walk(map,x,105,-10);
		for (int x=0;x<=6;x++) walk(map,x,99,-6);
	}

	@Test
	void remnantsOfTheMealAndRoadsideFlowers() {
		var map=draw(-32,-32);
		for (int z:new int[]{-3,-5}) assertTrue(map.get(new BlockPos(2,100,z)).is(Blocks.FLOWER_POT));
		assertEquals(3,map.get(new BlockPos(2,100,-4)).getValue(CakeBlock.BITES).intValue());
		for (int x=6;x<=12;x++) assertTrue(map.get(new BlockPos(x,100,-2)).is(Blocks.STAINED_GLASS_PANE.lightBlue()));
		for (int x:new int[]{-3,3}) {
			assertTrue(map.get(new BlockPos(x,98,3)).is(Blocks.LILAC));
			assertEquals(DoubleBlockHalf.UPPER,map.get(new BlockPos(x,99,3)).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		}
	}
}
