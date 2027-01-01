package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionBunkerTest {
	private static Map<BlockPos,BlockState> plan;

	private static Map<BlockPos,BlockState> draw(int west,int north) {
		var result=new HashMap<BlockPos,BlockState>();
		for (int u=west;u<=-44;u+=16) for (int v=north;v<=-8;v+=16) {
			int i=u,j=v;
			UnionBunker.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				if ((x-i|z-j)>>>4!=0 || x< -139 || x> -44 || z< -111 || z> -8 || y< -27 || y>0)
					fail("Outside the bunker plot "+new BlockPos(x,y,z));
				if (y> -3 && (x!=-69 || z!=-40)) fail("Camp damage "+new BlockPos(x,y,z));
				result.put(UnionCity.CENTRE.offset(x,y,z),state);
			}));
		}
		return result;
	}

	@BeforeAll static void prepare() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		plan=draw(-144,-112);
	}

	private static void at(int x,int y,int z,Block block) {
		var pos=UnionBunker.TABLE.offset(x,y-1,z);
		assertTrue(plan.containsKey(pos) && plan.get(pos).is(block),()->"Expected "+block+" at "+pos);
	}

	private static void open(int x,int z) {
		at(x,1,z,Blocks.AIR);
		at(x,2,z,Blocks.AIR);
		assertTrue(!plan.get(UnionBunker.TABLE.offset(x,-1,z)).isAir());
	}

	@Test void identicalAcrossChunkCuts() {
		var shifted=draw(-152,-122);
		assertEquals(plan.size(),shifted.size());
		plan.forEach((pos,state)->assertEquals(state,shifted.get(pos),pos::toString));
	}

	@Test void hatchAndClearRouteToMapAndSignalBell() {
		var hatch=plan.get(UnionBunker.ENTRANCE);
		assertTrue(hatch.is(Blocks.SPRUCE_TRAPDOOR));
		assertEquals(Half.TOP,hatch.getValue(BlockStateProperties.HALF));
		for (int d=1;d<=20;d++) {
			var rung=plan.get(UnionBunker.ENTRANCE.below(d));
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(Direction.SOUTH,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			if (d>=3) at(21,21-d,18,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		for (int x=0;x<=20;x++) open(x,19);
		for (int z=1;z<=18;z++) open(0,z);
		for (int x=-4;x<=4;x++) open(x,1);
		for (int z=-12;z<=0;z++) open(4,z);
		for (int x=0;x<4;x++) open(x,-12);
		assertTrue(plan.get(UnionBunker.TABLE).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(plan.get(UnionBunker.BELL).is(Blocks.BELL));
		assertTrue(plan.get(UnionBunker.BELL.below()).is(Blocks.STONE));
	}

	@Test void sideRoomsAndLamp() {
		for (int x=-24;x<=23;x++) open(x,1);
		for (int z=-1;z<=1;z++) at(-34,1,z,Blocks.FURNACE);
		assertEquals(24,plan.values().stream().filter(s->s.is(Blocks.BED.white())).count());
		assertEquals(40,plan.values().stream().filter(s->s.is(Blocks.CHEST)).count());
		plan.forEach((pos,state)->{
			if (state.is(Blocks.CHEST)) assertTrue(plan.get(pos.above()).isAir(),pos::toString);
		});
		open(4,-13);
		open(4,-14);
		at(4,1,-15,Blocks.AIR);
		at(4,2,-15,Blocks.WALL_BANNER.white());
		for (int x=0;x<=4;x++) open(x,-16);
		for (int z=-20;z< -16;z++) open(0,z);
		at(0,2,-21,Blocks.LEVER);
		at(0,2,-22,Blocks.REDSTONE_LAMP);
	}

	private static boolean covers(BlockPos shard,BlockPos feet) {
		return Math.abs(shard.getX()-feet.getX())<=6 && Math.abs(shard.getY()-feet.getY())<=6
			&& Math.abs(shard.getZ()-feet.getZ())<=6;
	}

	@Test void walkOutOfTheAmethystFieldWithoutCasting() {
		for (int z=-23;z<=-15;z++) open(36,z);
		for (int x=33;x<=36;x++) open(x,-15);
		for (int z=-15;z<=-3;z++) open(33,z);
		for (int x=21;x<=33;x++) open(x,-3);
		for (int z=-3;z<=1;z++) open(21,z);
		at(33,2,-17,Blocks.GLASS);
		at(30,1,-28,Blocks.BED.gray());
		at(30,1,-27,Blocks.BED.gray());
		for (int s:new int[]{-1,1}) {
			at(33+s*3,3,-26,Blocks.LANTERN);
			at(33+s*2,0,-23,Blocks.AMETHYST_BLOCK);
		}
		var shards=plan.keySet().stream().filter(b->plan.get(b).is(Blocks.AMETHYST_BLOCK)).toList();
		assertEquals(2,shards.size());
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			var feet=UnionBunker.CELL.offset(x,0,z);
			assertTrue(shards.stream().anyMatch(b->covers(b,feet)));
		}
		for (var shard:shards) {
			assertTrue(!covers(shard,UnionBunker.TABLE));
			assertTrue(!covers(shard,UnionBunker.BELL));
			assertTrue(!covers(shard,UnionBunker.CELL.south(7)));
		}
	}
}
