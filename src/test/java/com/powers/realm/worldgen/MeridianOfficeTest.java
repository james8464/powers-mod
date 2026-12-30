package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeridianOfficeTest {
	private static Map<BlockPos,BlockState> blocks;

	@BeforeAll static void draw() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		blocks=paint(0);
	}

	private static Map<BlockPos,BlockState> paint(int shift) {
		var result=new HashMap<BlockPos,BlockState>();
		for (int i=-24-shift;i<=22;i+=16) for (int j=-88-shift;j<=-39;j+=16) {
			int west=i,north=j;
			MeridianOffice.paint(new KingdomCanvas(2,i,j,(x,y,z,state)->{
				assertTrue(x>=west && x<west+16 && z>=north && z<north+16);
				assertTrue(Math.abs(x)<=22 && z>=-83 && z<=-39 && y>=-3);
				assertTrue(state.getFluidState().isEmpty());
				result.put(new BlockPos(x,y,z),state);
			}).finished());
		}
		return result;
	}

	private static BlockState at(int x,int y,int z) {
		return blocks.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void walk(int x,int z) {
		var p=new BlockPos(x,1,z);
		assertTrue(at(x,0,z).isSolidRender(),p::toString);
		assertTrue(at(x,1,z).isAir() && at(x,2,z).isAir(),p::toString);
	}

	@Test void thePortalLintelAndParquetMeetThePalaceWithoutPinchingTheAisle() {
		assertEquals(blocks,paint(8));
		for (int z=-39;z>=-43;z--) {
			for (int x=-5;x<=5;x++) {
				walk(x,z);
				for (int h=3;h<=12;h++) assertTrue(at(x,h,z).isAir());
				assertTrue(at(x,13,z).isSolidRender());
			}
			for (int x:new int[]{-6,6}) for (int h=1;h<=13;h++) assertTrue(at(x,h,z).isSolidRender());
		}
		for (int z=-44;z>=-55;z--) for (int x=-1;x<=1;x++) walk(x,z);
		assertEquals(new BlockPos(992,65,2000),MeridianOffice.DESK);
		assertTrue(at(0,1,-56).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(0,2,-56).isAir());
		assertTrue(at(0,1,-58).is(Blocks.DARK_OAK_STAIRS));
		assertEquals(Direction.NORTH,at(0,1,-58).getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int y=2;y<=4;y++) assertTrue(at(0,y,-58).isAir());
		for (int x=-6;x<=6;x++) walk(x,-51);
		for (int s:new int[]{-1,1}) {
			for (int z=-51;z>=-60;z--) walk(s*6,z);
			for (int x=0;x<=4;x++) walk(s*x,-57);
			for (int z=-57;z>=-60;z--) walk(3*s,z);
			for (int x=3;x<=11;x++) walk(s*x,-60);
		}
	}

	@Test void theTwoDoorsReachTheBedTheRouteRegisterAndEachOther() {
		for (int s:new int[]{-1,1}) {
			for (int z=-60;z>=-74;z--) if (z!=-65) walk(s*11,z);
			assertTrue(at(s*11,1,-65).is(Blocks.SPRUCE_DOOR));
			assertEquals(DoubleBlockHalf.UPPER,at(s*11,2,-65).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		}
		for (int x=-11;x<=11;x++) walk(x,-74);
		for (int z=-75;z>=-79;z--) walk(10,z);
		for (int x=7;x<=8;x++) {
			assertTrue(at(x,1,-79).is(Blocks.BED.red()));
			assertEquals(BedPart.HEAD,at(x,1,-79).getValue(BlockStateProperties.BED_PART));
			assertEquals(BedPart.FOOT,at(x,1,-78).getValue(BlockStateProperties.BED_PART));
		}
		assertTrue(at(-7,1,-78).is(Blocks.LECTERN));
		for (int z=-59;z<=-47;z+=2) {
			assertTrue(at(-13,1,z).is(Blocks.BARREL));
			assertTrue(at(-13,3,z).is(Blocks.BOOKSHELF));
			walk(-11,z);
		}
	}

	@Test void bothSwitchesConnectDirectlyToLampsAndEachLanternHasSupport() {
		for (int x:new int[]{-7,7}) {
			var lever=at(x,2,-61);
			assertTrue(lever.is(Blocks.LEVER));
			assertEquals(AttachFace.WALL,lever.getValue(BlockStateProperties.ATTACH_FACE));
			assertEquals(Direction.SOUTH,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertFalse(lever.getValue(BlockStateProperties.POWERED));
			assertTrue(at(x,2,-62).is(Blocks.REDSTONE_LAMP));
		}
		assertTrue(at(0,10,-62).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(1,3,-63).is(Blocks.GOLD_BLOCK));
		int count=0;
		for (var e:blocks.entrySet()) if (e.getValue().is(Blocks.LANTERN)) {
			var p=e.getKey();
			int dy=e.getValue().getValue(BlockStateProperties.HANGING)?1:-1;
			assertFalse(at(p.getX(),p.getY()+dy,p.getZ()).isAir(),p::toString);
			count++;
		}
		assertTrue(count>=20);
	}
}
