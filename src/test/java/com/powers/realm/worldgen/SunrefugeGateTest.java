package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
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
import static org.junit.jupiter.api.Assertions.fail;

class SunrefugeGateTest {
	private static final int[] SIDES={-1,1};
	private static final Map<BlockPos,BlockState> GATE=new HashMap<>();

	@BeforeAll static void visit() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=-22;x<=26;x+=16) for (int z=16;z<=48;z+=16) draw(x,z,GATE);
	}

	private static void draw(int a,int b,Map<BlockPos,BlockState> map) {
		SunrefugeGate.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
			var pos=new BlockPos(x,y,z);
			if ((x-a|z-b)>>>4!=0 || Math.abs(x)>16 || z<28 || z>43 || y< -1 || y>43)
				fail("Outside the gate plot at "+pos);
			map.put(pos,state);
		}));
	}

	private static BlockState at(int x,int y,int z) {
		return GATE.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test void gateLeavesAreStowedBesideTheWholeRoadAndTheBelfryRemainsVisible() {
		for (int x=-3;x<=3;x++) for (int z=28;z<=43;z++) for (int y=1;y<=11;y++)
			assertTrue(at(x,y,z).isAir());
		for (int high:new int[]{18,21,45}) for (int step=0;step<=160;step++) {
			double z=43.5-step*.1;
			int y=(int)Math.floor(2.62+(high+.5-2.62)*(48.5-z)/65.);
			assertTrue(at(0,y,(int)Math.floor(z)).isAir());
		}
		for (int s:SIDES) {
			for (int y:new int[]{1,5,10}) for (int z:new int[]{32,36}) {
				var bolt=at(4*s,y,z);
				assertTrue(bolt.is(Blocks.OAK_LOG));
				assertEquals(Direction.Axis.X,bolt.getValue(RotatedPillarBlock.AXIS));
			}
			assertEquals(Direction.Axis.Z,at(4*s,1,34).getValue(RotatedPillarBlock.AXIS));
			assertTrue(at(7*s,7,39).is(Blocks.GOLD_BLOCK));
			assertTrue(at(7*s,10,39).is(Blocks.WOOL.white()));
			assertTrue(at(7*s,2,39).is(Blocks.LANTERN));
			assertTrue(at(4*s,4,42).is(Blocks.LANTERN));
		}
	}

	@Test void eitherGuardroomCanReachAllFourTowersWithoutLeavingTheWalk() {
		for (int x=-15;x<=15;x++) for (int z=33;z<=34;z++) {
			assertTrue(at(x,18,z).is(Blocks.SPRUCE_PLANKS));
			for (int y=19;y<=21;y++) assertTrue(at(x,y,z).isAir());
		}
		for (int s:SIDES) {
			for (int i=4;i<=8;i++) route(i*s,0,29);
			int x=8*s;
			route(x,0,30);
			for (int y=1;y<=2;y++) {
				var door=at(x,y,31);
				assertTrue(door.is(Blocks.OAK_DOOR));
				assertEquals(y==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,
						door.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
			}
			for (int z=32;z<=35;z++) route(x,0,z);
			for (int y:new int[]{7,13,18,24}) route(x,y,35);
			shaft(x,36,24,Direction.NORTH);
			shaft(14*s,32,18,Direction.SOUTH);
			for (int y:new int[]{0,6,12,18}) route(14*s,y,33);
			assertTrue(at(x,43,34).is(Blocks.GOLD_BLOCK));
		}
		assertTrue(at(-10,1,33).is(Blocks.SMITHING_TABLE));
		assertTrue(at(6,1,33).is(Blocks.CARTOGRAPHY_TABLE));
	}

	private static void route(int x,int y,int z) {
		assertFalse(at(x,y,z).isAir());
		assertTrue(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),()->"Blocked at "+new BlockPos(x,y,z));
	}

	private static void shaft(int x,int z,int top,Direction face) {
		for (int y=1;y<=top;y++) {
			var rung=at(x,y,z);
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(face,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertFalse(at(x,y,z-face.getStepZ()).isAir());
		}
		assertTrue(at(x,top+1,z).isAir() && at(x,top+2,z).isAir());
	}

	@Test void oakRootsAndMarketStayOutsideAndTheCrossingDoesNotSplitAtChunkSeams() {
		var other=new HashMap<BlockPos,BlockState>();
		for (int x=-17;x<=16;x+=16) for (int z=27;z<=43;z+=16) draw(x,z,other);
		assertEquals(GATE.size(),other.size());
		GATE.forEach((pos,state)->assertEquals(state,other.get(pos),pos::toString));
		assertFalse(GATE.containsKey(new BlockPos(16,1,36)));
	}
}
