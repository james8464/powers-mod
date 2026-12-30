package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CopperWardTest {
	private static final Map<BlockPos,BlockState> ward=new HashMap<>();

	@BeforeAll static void setup() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		paint(ward,0);
	}

	private static void paint(Map<BlockPos,BlockState> data,int shift) {
		for (int a=-16-shift;a<=15;a+=16) for (int b=-32-shift;b<=26;b+=16) {
			int left=a,north=b;
			var c=new KingdomCanvas(1,a,b,(x,y,z,state)->{
				if (((x-left|z-north)>>>4)!=0 || Math.abs(x)>15 || z< -17 || z>26
						|| y<0 || y>24 || z>=12 && Math.abs(x)>6)
					fail("Outside infirmary at "+new BlockPos(x,y,z));
				data.put(new BlockPos(x,y,z),state);
			});
			CopperWard.paint(new KingdomLot(c,0,0,0));
		}
	}

	private static BlockState at(int x,int y,int z) {
		return ward.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void passage(int x,int z,int floor) {
		assertFalse(at(x,floor,z).isAir());
		for (int y=floor+1;y<=floor+3;y++)
			if (!at(x,y,z).isAir()) fail("Obstruction at "+new BlockPos(x,y,z));
	}

	@Test void theBellCanBeReachedWithoutJumpingFromTheGarden() {
		for (int z=26;z>=9;z--) for (int x=-1;x<=1;x++) {
			int floor=Math.clamp(23-z,0,4);
			passage(x,z,floor);
			if (z>=19 && z<=22)
				assertEquals(Direction.NORTH,at(x,floor,z).getValue(StairBlock.FACING));
		}
		for (int x=0;x<=1;x++) {
			var lower=at(x,5,8);
			assertTrue(lower.is(Blocks.ACACIA_DOOR));
			assertEquals(Direction.NORTH,lower.getValue(DoorBlock.FACING));
			assertEquals(x==0 ? DoorHingeSide.LEFT:DoorHingeSide.RIGHT,lower.getValue(DoorBlock.HINGE));
			assertEquals(lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(x,6,8));
			for (int z=7;z>=1;z--) passage(x,z,4);
		}
		for (int x=-5;x<0;x++) for (int z=1;z<=2;z++) passage(x,z,4);
		for (int x=-5;x<=-4;x++) for (int z=0;z>=-10;z--) passage(x,z,4);
		assertTrue(at(-4,6,-11).is(Blocks.BELL));
		assertTrue(at(-4,5,-11).isSolidRender());
		for (int x:new int[]{-6,-3}) {
			var foot=at(x,5,-11);
			assertEquals(BedPart.FOOT,foot.getValue(BlockStateProperties.BED_PART));
			assertEquals(Direction.NORTH,foot.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(foot.setValue(BlockStateProperties.BED_PART,BedPart.HEAD),at(x,5,-12));
		}
	}

	@Test void theRailsRestOnBeamsAndEveryPendantHasAnAnchor() {
		for (int x:new int[]{-3,3}) for (int z=10;z<=17;z++) {
			if (z==14) continue;
			assertTrue(at(x,4,z).isSolidRender());
			assertTrue(at(x,5,z).is(Blocks.ANVIL));
			assertTrue(at(x,6,z).is(Blocks.CARPET.orange()));
		}
		for (var entry:ward.entrySet()) {
			var s=entry.getValue();
			if (!s.is(Blocks.LANTERN)) continue;
			var p=entry.getKey();
			var support=s.getValue(BlockStateProperties.HANGING) ? p.above() : p.below();
			assertFalse(at(support.getX(),support.getY(),support.getZ()).isAir(),p::toString);
		}
	}

	@Test void crossingTheWardWithAChunkSeamPreservesEveryState() {
		var shifted=new HashMap<BlockPos,BlockState>();
		paint(shifted,7);
		assertEquals(ward,shifted);
	}

	@Test void theBedsideLampIsWiredOnlyToItsOwnLever() {
		var control=new BlockPos(-1,6,-11);
		var lever=ward.get(control);
		assertTrue(lever.is(Blocks.LEVER));
		assertEquals(AttachFace.FLOOR,lever.getValue(BlockStateProperties.ATTACH_FACE));
		assertFalse(lever.getValue(BlockStateProperties.POWERED));
		assertTrue(ward.get(control.below()).isSolidRender());
		assertEquals(Direction.SOUTH,lever.rotate(Rotation.CLOCKWISE_180)
				.getValue(BlockStateProperties.HORIZONTAL_FACING));
		var lamp=ward.get(control.north());
		assertTrue(lamp.is(Blocks.REDSTONE_LAMP));
		assertFalse(lamp.getValue(BlockStateProperties.LIT));
		assertTrue(ward.get(control.west(3)).is(Blocks.BELL));
		passage(-1,-10,4);
		passage(-2,-11,4);
		for (int x:new int[]{-7,-2}) {
			assertTrue(at(x,6,-12).is(Blocks.POTTED_ORANGE_TULIP));
			assertTrue(at(x,5,-12).isSolidRender());
		}
		for (int x=-9;x<=-1;x++) for (int y=6;y<=7;y++) {
			var pane=at(x,y,-14);
			assertTrue(pane.is(Blocks.GLASS_PANE));
			assertTrue(pane.getValue(BlockStateProperties.WEST) && pane.getValue(BlockStateProperties.EAST));
		}
	}

	@Test void aSingleGuardedHearthDrawsThroughTheRoof() {
		var fire=at(0,5,-4);
		assertTrue(fire.is(Blocks.CAMPFIRE));
		assertTrue(fire.getValue(BlockStateProperties.LIT) && fire.getValue(BlockStateProperties.SIGNAL_FIRE));
		assertTrue(at(0,4,-4).is(Blocks.HAY_BLOCK));
		assertTrue(at(0,5,-3).is(Blocks.IRON_BARS));
		for (var side:new Direction[]{Direction.EAST,Direction.NORTH,Direction.WEST}) {
			var guard=new BlockPos(0,5,-4).relative(side);
			assertTrue(ward.get(guard).isSolidRender());
		}
		for (int y=6;y<=24;y++) {
			if (y==22) assertTrue(at(0,y,-4).is(Blocks.IRON_BARS));
			else assertTrue(at(0,y,-4).isAir());
		}
		assertTrue(at(-12,14,-8).is(Blocks.GLASS_PANE));
		assertTrue(at(-12,14,-10).is(Blocks.GLASS_PANE));
	}
}
