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
