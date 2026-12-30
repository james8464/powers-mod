package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE_STRAIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefugeRailTest {
	private static Map<BlockPos,BlockState> layout;

	@BeforeAll static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		layout=paint(0);
	}

	private static Map<BlockPos,BlockState> paint(int phase) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int x=-88-phase;x<=-62;x+=16) for (int z=-24-phase;z<=26;z+=16) {
			int u=x,v=z;
			RefugeRail.paint(new KingdomCanvas(2,x,z,(a,y,b,s)->{
				var pos=new BlockPos(a,y,b);
				assertTrue(((a-u|b-v)>>>4)==0 && a>=-87 && a<=-62 && b>=-24 && b<=26 && y>=0 && y<30,pos::toString);
				if (!s.isAir()) map.put(pos,s);
				else map.remove(pos);
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		return layout.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void lane(int x,int z,int head) {
		var ground=new BlockPos(x,0,z);
		assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,ground,Direction.UP),ground::toString);
		for (int y=head;y<=3;y++) assertTrue(at(x,y,z).isAir(),ground::toString);
	}

	@Test void bothSwitchesCanLaunchAndNeitherCanLeakPowerIntoTheLine() {
		assertEquals(new BlockPos(-8358,65,-3084),RefugeRail.NORTH_STOP);
		assertEquals(new BlockPos(-8358,65,-3042),RefugeRail.SOUTH_STOP);
		for (int z:new int[]{-20,22}) {
			int out=z<0?-1:1;
			var lever=at(-77,2,z);
			assertTrue(lever.is(Blocks.LEVER) && lever.getValue(ATTACH_FACE)==AttachFace.FLOOR);
			assertFalse(lever.getValue(POWERED));
			for (var pos:new BlockPos[]{new BlockPos(-77,1,z),new BlockPos(-78,1,z+out)}) {
				assertTrue(layout.get(pos).isRedstoneConductor(EmptyBlockGetter.INSTANCE,pos),pos::toString);
			}
			var lamp=at(-77,1,z+out);
			assertTrue(lamp.is(Blocks.REDSTONE_LAMP) && !lamp.getValue(LIT));
			assertTrue(at(-78,1,z).is(Blocks.POWERED_RAIL));
			assertFalse(at(-78,1,z).getValue(POWERED));
			assertTrue(at(-78,1,z-out).is(Blocks.RAIL));
			lane(-79,z,1);
			lane(-77,z-out,1);
		}
	}

	@Test void everyRailHasHeadroomAndEveryBoosterHasPower() {
		int gap=0;
		for (int z=-20;z<=22;z++) {
			lane(-78,z,2);
			var rail=at(-78,1,z);
			if (rail.is(Blocks.RAIL)) {
				assertEquals(RailShape.NORTH_SOUTH,rail.getValue(RAIL_SHAPE));
				assertTrue(++gap<=7,"Boosters too far apart");
			} else {
				assertTrue(rail.is(Blocks.POWERED_RAIL));
				assertEquals(RailShape.NORTH_SOUTH,rail.getValue(RAIL_SHAPE_STRAIGHT));
				boolean boost=z!= -20 && z!=22;
				assertEquals(boost,rail.getValue(POWERED));
				assertEquals(boost,at(-78,0,z).is(Blocks.REDSTONE_BLOCK));
				gap=0;
			}
			lane(-76,z,1);
		}
		for (int x=-77;x<=-62;x++) for (int z=-1;z<=1;z++) lane(x,z,1);
		assertTrue(at(-68,1,5).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(-73,1,-6).is(Blocks.BARREL));
	}

	@Test void theRoofAndSwitchesMatchAcrossNewChunkSeams() {
		var shifted=paint(9);
		assertEquals(layout.size(),shifted.size());
		layout.forEach((pos,s)->assertEquals(s,shifted.get(pos),pos::toString));
	}
}
