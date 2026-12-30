package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.UP;
import static net.minecraft.core.Direction.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Exercise the final dressed chunks, including canopy overlaps and the old bridges. */
class CanopyRiverTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(int x,int y,int z) {
		int west=x&~15, north=z&~15;
		var cells=chunks.computeIfAbsent(((long) west<<32)|(north&0xffff_ffffL), key->{
			var tile=new BlockState[256*98];
			new RealmLandscape(RealmAtlas.BETWEEN,west,north,StoneFinish.dress(RealmAtlas.BETWEEN,(a,h,b,state)->{
				if ((a-west|b-north)>>>4!=0) fail("Chunk seam at "+new BlockPos(a,h,b));
				if (h>=54 && h<152) tile[((h-54)<<8)+(b-north)*16+a-west]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=cells[((y-54)<<8)+(z-north)*16+x-west];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@Test void twoClearDropsAndFullWidthWaterUntilTheLanding() {
		for (int x=1490;x<=1502;x++) for (int z=-1502;z<=-1490;z++) {
			for (int y=55;y<=66;y++) water(x,y,z);
			for (int y=67;y<=151;y++) clear(x,y,z);
		}
		for (int x=1493;x<=1499;x++) for (int z=-1503;z>=-1580;z--) {
			for (int y=65;y<=66;y++) water(x,y,z);
			for (int y=67;y<=70;y++) clear(x,y,z);
		}
	}

	private void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Obstruction at "+new BlockPos(x,y,z)+": "+at(x,y,z));
	}

	private void water(int x,int y,int z) {
		var b=at(x,y,z);
		if (!b.is(Blocks.WATER) || !b.getFluidState().isSource()) fail("Missing water at "+new BlockPos(x,y,z)+": "+b);
	}

	private BlockState walk(int x,int y,int z) {
		var floor=at(x,y,z);
		var pos=new BlockPos(x,y,z);
		assertTrue(floor.getBlock() instanceof StairBlock || floor.is(Blocks.DIRT_PATH)
				|| floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,UP),()->"Floor at "+pos+" is "+floor);
		for (int h=1;h<=3;h++) clear(x,y+h,z);
		return floor;
	}

	@Test void walkUpFromTheJettyWithoutJumping() {
		for (int x=1495;x<=1497;x++) {
			for (int z=331;z>=312;z--) walk(x,z>=318?67:68,z-1912);
			for (int z=311;z>=288;z--) {
				int y=CanopyRiver.stair(z);
				var b=walk(x,64+y,z-1912);
				if (y>CanopyRiver.stair(z+1)) assertEquals(NORTH,b.getValue(StairBlock.FACING));
			}
		}
	}

	@Test void bridgeAndRoadBeneathItBothReachTheGreatOak() {
		for (int x=297;x<=316;x++) for (int z=-1640;z<=-1638;z++) {
			int h=x<=302?302-x:x>=311?x-311:0;
			var high=walk(1160+x,104+Math.min(4,h),z);
			if (h>=1 && h<=4) assertEquals(x<306?WEST:EAST,high.getValue(StairBlock.FACING));
			var low=walk(1160+x,80+Math.min(4,(x-297)/4),z);
			if ((x-297)%4==0 && x>297) assertEquals(EAST,low.getValue(StairBlock.FACING));
		}
	}

	@Test void stepInsideThePottingShedFromTheLowerWalk() {
		for (int x=306;x<=307;x++) for (int z=275;z<=281;z++) walk(1160+x,82,z-1912);
		assertTrue(at(1466,83,-1630).is(Blocks.COMPOSTER));
		assertTrue(at(1469,83,-1632).is(Blocks.WATER_CAULDRON));
	}

	@Test void reedsHaveWaterAndTheBoatCanStillPassOnEitherSide() {
		for (int z=334;z<=390;z++) for (int x=332;x<=340;x++) {
			water(1160+x,66,z-1912);
			clear(1160+x,67,z-1912);
			clear(1160+x,68,z-1912);
		}
		for (int side:new int[]{-1,1}) {
			for (int a=3;a<=4;a++) for (int z=318;z<=331;z++) {
				int x=1496+side*a;
				water(x,66,z-1912);
				for (int y=67;y<=69;y++) clear(x,y,z-1912);
			}
			int z=(side<0?347:367)-1912;
			int x=side<0?1490:1503;
			assertTrue(at(x,66,z).is(Blocks.GRASS_BLOCK) && at(x,67,z).is(Blocks.SUGAR_CANE));
			water(x-side,66,z);
			assertTrue(at(x-side,67,z).is(Blocks.LILY_PAD));
			assertTrue(at(1496+side*10,66,328-1912).is(Blocks.DARK_OAK_WOOD));
			assertTrue(at(1496+side*10,69,328-1912).is(Blocks.LANTERN));
		}
	}

	@Test void courtsLeaveRoomForTheBoatmenAndPotters() {
		for (int x=330;x<=342;x++) for (int z=312;z<=314;z++) walk(1160+x,68,z-1912);
		for (int z=288;z>=282;z--) for (int x=335;x<=337;x++) walk(1160+x,84,z-1912);
		for (int z=274;z<=278;z++) walk(1481,84,z-1912);
		for (int z=278;z<=282;z++) walk(1480,84,z-1912);
		for (int x=321;x<=324;x++) walk(1160+x,84,282-1912);
		for (int x=295;x<=298;x++) walk(1160+x,80,277-1912);
		assertTrue(at(1455,82,278-1912).is(Blocks.POTTED_OAK_SAPLING));
		assertTrue(at(1496,73,305-1912).is(Blocks.ANDESITE_STAIRS));
		assertTrue(at(1495,78,298-1912).is(Blocks.MOSSY_STONE_BRICK_STAIRS));
		assertTrue(at(1506,85,281-1912).is(Blocks.LILY_PAD));
		water(1506,84,281-1912);
		for (int x=342;x<=350;x++) for (int z=280;z<=286;z++) {
			int a=1160+x,b=z-1912;
			if (at(a,84,b).getFluidState().isEmpty()) continue;
			assertTrue(at(a,83,b).is(Blocks.CLAY));
			for (var dir:net.minecraft.core.Direction.Plane.HORIZONTAL)
				assertTrue(!at(a+dir.getStepX(),84,b+dir.getStepZ()).isAir(),"Leaking lily pool");
		}
	}

	@Test void theOldMoatRunsThroughTheRootVault() {
		for (int t=239;t<=258;t++) {
			water(1160+258,62,-1912+t);
			water(1160+t,62,-1912+258);
			for (int h=63;h<=65;h++) {
				clear(1160+258,h,-1912+t);
				clear(1160+t,h,-1912+258);
			}
		}
	}
}
