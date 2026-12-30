package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SunrefugeMarketTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> plot(int ox,int oz) {
		var grid=new HashMap<BlockPos,BlockState>();
		for (int a=-48;a<=48;a+=16) for (int b=-48;b<=48;b+=16) {
			int u=a-Math.floorMod(ox,16),v=b-Math.floorMod(oz,16);
			SunrefugeMarket.paint(new KingdomCanvas(2,u,v,(x,y,z,state)-> {
				if (x<u || x>u+15 || z<v || z>v+15 || Math.abs(x)>32 || Math.abs(z)>27 || y< -1 || y>25)
					fail("Escaped plot at "+new BlockPos(x,y,z));
				grid.put(new BlockPos(x,y,z),state);
			}));
		}
		return grid;
	}

	private static final Map<BlockPos,BlockState> MARKET=plot(786,-3296);
	private static BlockState at(BlockPos pos) {
		return MARKET.getOrDefault(pos,(pos.getY()==0?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState());
	}

	private static BlockState at(int x,int y,int z) {
		return at(new BlockPos(x,y,z));
	}

	@Test
	void clippingNeverDropsACornerOrASideYard() {
		assertEquals(MARKET,plot(0,0));
		assertEquals(MARKET,plot(9,7));
	}

	private static boolean clear(BlockPos q) {
		return at(q).isAir() || at(q).getBlock() instanceof DoorBlock || at(q).is(Blocks.CARPET.yellow())
				|| at(q).is(Blocks.CARPET.white());
	}

	private static boolean floor(BlockPos q) {
		return at(q).isFaceSturdy(EmptyBlockGetter.INSTANCE,q,Direction.UP);
	}

	@Test
	void theCartRoadFeedsFourStallsFiveShopsAndBothStairs() {
		var start=new BlockPos(-32,0,0);
		var seen=new HashSet<BlockPos>();
		var frontier=new ArrayDeque<BlockPos>();
		seen.add(start);
		frontier.add(start);
		while (!frontier.isEmpty()) {
			var p=frontier.remove();
			for (var side:Direction.Plane.HORIZONTAL) {
				var q=p.relative(side);
				if (Math.abs(q.getX())>32 || Math.abs(q.getZ())>27 || seen.contains(q)) continue;
				if (floor(q) && clear(q.above()) && clear(q.above(2))) {
					frontier.add(q);
					seen.add(q);
				}
			}
		}
		int[][] stops={
				{-3,0},{3,0},{0,-2},{0,2},{-24,-7},{-13,-7},{-19,7},{-8,7},{-26,-5},
				{-17,-14},{-17,-19},{-20,-15},{-12,-19},{-8,-21},
				{5,-15},{5,-19},{9,-19},{12,-19},{-14,15},{-14,18},{-14,20},
				{8,15},{8,19},{10,20},{14,-2},{21,-2},{28,-2},{16,-7},{16,-6}
		};
		for (var s:stops) {
			var q=new BlockPos(s[0],0,s[1]);
			assertTrue(seen.contains(q),q::toString);
		}
		assertTrue(at(-26,1,-6).is(Blocks.BARREL));
		assertTrue(at(-26,2,-6).is(Blocks.CAKE));
		assertTrue(at(-18,1,-23).is(Blocks.LOOM));
		assertTrue(at(3,1,-22).is(Blocks.GRINDSTONE));
		assertTrue(at(-16,1,17).is(Blocks.BEEHIVE));
		assertTrue(at(11,1,21).is(Blocks.SMOKER));
		assertTrue(at(24,1,2).is(Blocks.GRINDSTONE));
	}

	@Test
	void eachStreetTradeHasItsOwnFrontAndAnOpenThreshold() {
		assertTrue(at(3,2,-13).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(-20,1,-12).is(Blocks.WATER_CAULDRON));
		assertTrue(at(-14,3,14).is(Blocks.HONEYCOMB_BLOCK));
		assertTrue(at(8,3,13).is(Blocks.CHISELED_SANDSTONE));
		assertTrue(at(12,4,-2).is(Blocks.BELL) && floor(new BlockPos(12,3,-2)));
		for (int[] f:new int[][]{{5,-15,0,1},{-17,-14,0,1},{-14,15,0,-1},{8,15,0,-1},{14,-2,-1,0}}) {
			for (int i=1;i<=2;i++) {
				var q=new BlockPos(f[0]+i*f[2],0,f[1]+i*f[3]);
				assertTrue(floor(q) && clear(q.above()) && clear(q.above(2)),q::toString);
			}
		}
		assertTrue(at(-24,6,-7).is(Blocks.WOOL.white()));
		assertTrue(at(-13,8,-7).is(Blocks.WOOL.orange()));
		assertTrue(at(-19,7,7).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(-8,5,7).is(Blocks.SPRUCE_SLAB));
	}

	@Test
	void upperRoomsHaveCompleteStairsAndSafeLandings() {
		flight(new BlockPos(-20,1,-16),Direction.NORTH,5);
		for (int z=-7;z<=-6;z++) flight(new BlockPos(17,1,z),Direction.EAST,6);
		for (int x=12;x<=22;x++) {
			assertTrue(floor(new BlockPos(x,6,-2)));
			assertTrue(clear(new BlockPos(x,7,-2)) && clear(new BlockPos(x,8,-2)));
		}
		assertTrue(at(14,7,-2).is(Blocks.OAK_DOOR));
		assertTrue(at(8,8,2).is(Blocks.HAY_BLOCK));
	}

	private static void flight(BlockPos p,Direction up,int n) {
		for (int i=0;i<n;i++,p=p.relative(up).above()) {
			var t=at(p);
			assertTrue(t.is(Blocks.OAK_STAIRS),p::toString);
			assertEquals(up,t.getValue(StairBlock.FACING));
			assertTrue(floor(p.below()) && clear(p.above()) && clear(p.above(2)),p::toString);
		}
		assertTrue(floor(p.below()) && clear(p) && clear(p.above()),p::toString);
	}

	@Test
	void wellIsLinedAndAllLanternsBedsAndDoorsHaveSupport() {
		var centre=new BlockPos(0,0,0);
		assertTrue(at(centre).is(Blocks.WATER) && floor(centre.below()));
		for (var d:Direction.Plane.HORIZONTAL) assertTrue(floor(centre.relative(d)));
		for (var entry:MARKET.entrySet()) {
			var q=entry.getKey();
			var s=entry.getValue();
			if (s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER) {
				assertTrue(floor(q.below()),q::toString);
				assertEquals(s.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(q.above()));
			}
			if (s.is(Blocks.BED.yellow())) {
				assertTrue(floor(q.below()),q::toString);
				if (s.getValue(BlockStateProperties.BED_PART)==BedPart.FOOT)
					assertEquals(s.setValue(BlockStateProperties.BED_PART,BedPart.HEAD),
							at(q.relative(s.getValue(BlockStateProperties.HORIZONTAL_FACING))));
			}
			if (s.is(Blocks.LANTERN)) {
				var support=s.getValue(BlockStateProperties.HANGING)?q.above():q.below();
				assertTrue(!at(support).isAir(),q::toString);
			}
		}
	}
}
