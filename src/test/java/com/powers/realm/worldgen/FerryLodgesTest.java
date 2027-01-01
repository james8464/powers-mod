package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FerryLodgesTest {
	private static final Lodge[] HOMES={
			new Lodge(14,-71,SOUTH,6),new Lodge(71,-15,WEST,7),new Lodge(71,13,WEST,5),
			new Lodge(14,71,NORTH,6),new Lodge(-71,14,EAST,6),new Lodge(-71,-14,EAST,6),
			new Lodge(-14,-71,SOUTH,5),new Lodge(-13,71,NORTH,5)};
	private static Map<BlockPos,BlockState> rooms;

	@BeforeAll
	static void render() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		rooms=draw(0);
	}

	private static Map<BlockPos,BlockState> draw(int shift) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int x=-88-shift;x<=80;x+=16) for (int z=-88-shift;z<=80;z+=16)
			FerryLodges.paint(new KingdomCanvas(2,x,z,(u,y,v,s)->out.put(new BlockPos(u,y,v),s)).finished());
		return out;
	}

	private record Lodge(int x,int z,Direction front,int depth) {
		BlockPos pos(int u,int y,int v) {
			return new BlockPos(x,y,z).relative(front,v).relative(front.getCounterClockWise(),u);
		}

		BlockState at(int u,int y,int v) {
			return rooms.getOrDefault(pos(u,y,v),Blocks.AIR.defaultBlockState());
		}

		void open(int u,int y,int v) {
			var p=pos(u,y,v);
			assertTrue(at(u,y,v).isAir(),p::toString);
		}
	}

	@Test
	void shopFrontsKeepTheDeliveryLaneAndCarryTheirLoads() {
		for (int trade=0;trade<HOMES.length;trade++) {
			if (trade==6) continue; // Violet has a separate floor plan.
			var h=HOMES[trade];
			for (int i=0;i<=3;i++) for (int x=-1;x<=1;x++)
				for (int y=1;y<=2;y++) h.open(x,y,h.depth+i);
		}
		for (int x:new int[]{-4,4}) for (int y=2;y<=7;y++)
			assertEquals(Blocks.STRIPPED_SPRUCE_LOG,HOMES[3].at(x,y,8).getBlock(),HOMES[3].pos(x,y,8)::toString);
		assertTrue(HOMES[0].at(-3,1,7).is(Blocks.OAK_PLANKS));
		assertTrue(HOMES[1].at(-3,1,9).is(Blocks.WATER_CAULDRON));
		assertTrue(HOMES[2].at(4,2,8).is(Blocks.BEEHIVE));
		assertTrue(HOMES[4].at(-2,2,11).is(Blocks.LANTERN));
		assertTrue(HOMES[5].at(-3,2,8).is(Blocks.TARGET));
		assertTrue(HOMES[7].at(-3,2,7).is(Blocks.BELL));
	}

	@Test
	void everyCraftHasAReachableWorkstationBehindTheSalesFloor() {
		for (int i=0;i<HOMES.length;i++) {
			var h=HOMES[i];
			assertTrue(h.at(0,1,1-h.depth).is(FerryTrades.bench(i)),h::toString);
			if (i==6) continue; // Separate Violet Lodge walk in VioletLodgeTest.
			for (int z=2-h.depth;z<=h.depth+3;z++) {
				var floor=h.pos(0,0,z);
				assertTrue(h.at(0,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
				if (z<=0 || z>=h.depth) h.open(0,1,z);
				h.open(0,2,z);
			}
		}
	}

	@Test
	void walkOutToTheFlourHoistAndServeThroughTheLowerHatch() {
		var house=HOMES[0];
		for (int z=3;z<=7;z++) {
			house.open(0,6,z);
			house.open(0,7,z);
			assertTrue(house.at(0,5,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,house.pos(0,5,z),Direction.UP));
		}
		assertTrue(house.at(-1,7,9).is(Blocks.BARREL));
		assertTrue(house.at(-1,8,9).is(Blocks.IRON_CHAIN));
		house.open(-4,2,6);
		assertTrue(house.at(-4,2,5).is(Blocks.CAKE));
	}

	@Test
	void cutRoofLightsAboveTheClothAndSeatThePotsOnRealCorbels() {
		for (int s:new int[]{-1,1}) {
			for (int y=9;y<=10;y++) assertTrue(HOMES[1].at(s,y,-3).is(Blocks.GLASS));
			HOMES[1].open(s,11,-3);
			var ledge=HOMES[2].pos(s,6,7);
			assertTrue(rooms.get(ledge).isFaceSturdy(EmptyBlockGetter.INSTANCE,ledge,Direction.UP));
			assertTrue(rooms.get(ledge.above()).is(Blocks.POTTED_DANDELION));
		}
		assertTrue(HOMES[3].at(-3,3,-3).is(Blocks.POTTED_FERN));
		assertTrue(HOMES[4].at(-2,4,-2).is(Blocks.IRON_CHAIN));
		assertTrue(HOMES[7].at(-2,2,2).is(Blocks.BELL));
		for (int y=3;y<=7;y++) assertTrue(HOMES[7].at(-2,y,1).is(Blocks.IRON_CHAIN));
	}

	@Test
	void shootFromTheCopperLineAndStepIntoTheLookoutAboveIt() {
		var lodge=HOMES[5];
		assertTrue(lodge.at(2,0,4).is(Blocks.CUT_COPPER.waxed().exposed()));
		for (int z=4;z>=-4;z--) lodge.open(2,2,z);
		assertTrue(lodge.at(2,2,-5).is(Blocks.TARGET));
		for (int z=4;z<=7;z++) {
			lodge.open(4,6,z);
			lodge.open(4,7,z);
		}
		assertTrue(lodge.at(4,7,8).is(Blocks.GLASS_PANE));
	}

	@Test
	void movingTheChunkBoundaryPreservesEveryFitting() {
		assertEquals(rooms,draw(5));
	}
}
