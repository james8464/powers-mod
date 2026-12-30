package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Trace the actual generated chunks, including ridge grading, woodland and WorldEdit finishes. */
class CoppercrossMineTest {
	private static final BlockPos FORK=new BlockPos(1160,64,-3902);
	private static final BlockState[][][] SITE=new BlockState[105][65][66];

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int x=(1160-104)&~15;x<=1160;x+=16) for (int z=(-3902-16)&~15;z<=-3902+48;z+=16) {
			int a=x,b=z;
			var out=StoneFinish.dress(RealmAtlas.BETWEEN,(wx,wy,wz,s)->{
				if ((wx-a | wz-b)>>>4!=0) fail("Mine crossed chunk at "+wx+", "+wz);
				int u=1160-wx,h=wy-64,v=-3902-wz;
				if (u>=0 && u<=104 && h>=-16 && h<=49 && v>=-48 && v<=16) SITE[u][v+48][h+16]=s;
			});
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,out,Blocks.SEA_LANTERN).paint();
		}
	}

	private static BlockPos point(int u,int y,int v) { return FORK.offset(-u,y,-v); }

	private static BlockState at(int u,int y,int v) {
		var s=SITE[u][v+48][y+16];
		return s==null?Blocks.AIR.defaultBlockState():s;
	}

	private static void solid(int u,int y,int v) {
		var pos=point(u,y,v);
		if (!at(u,y,v).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP))
			fail("No sturdy floor at "+pos+" "+at(u,y,v));
	}

	private static void walk(int u,int y,int v,Direction rise) {
		solid(u,y,v);
		if (rise!=null) {
			var stair=at(u,y+1,v);
			if (!stair.is(Blocks.COBBLESTONE_STAIRS)) fail("No stair at "+point(u,y+1,v)+" "+stair);
			assertEquals(rise,stair.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(Half.BOTTOM,stair.getValue(BlockStateProperties.HALF));
		}
		for (int dy=rise==null?1:2;dy<=3;dy++) if (!at(u,y+dy,v).isAir())
			fail("Obstruction at "+point(u,y+dy,v)+" "+at(u,y+dy,v));
	}

	@Test void theThreeWidePathLosesSixteenLevelsWithoutAJump() {
		assertEquals(new BlockPos(1133,73,-3899),CoppercrossMine.ENTRY);
		assertEquals(9,OuterWards.streetHeight(1,0,314));
		int y=9,v=0;
		for (int u=5;u<=49;u++) {
			boolean kink=u==15 || u==18 || u==21;
			if (kink) v--;
			boolean stair=u>=30 && u<=38 && u%2==0;
			if (stair) y--;
			for (int w=-1;w<=(kink?2:1);w++) walk(u,y,v+w,stair?Direction.EAST:null);
		}
		for (;v>=-23;v--) {
			boolean stair=v<=-10 && v>=-16 && v%2==0;
			if (stair) y--;
			for (int u=47;u<=49;u++) walk(u,y,v,stair?Direction.NORTH:null);
		}
		for (int u=48;u<=71;u++) {
			boolean stair=u>=52 && u<=58 && u%2==0;
			if (stair) y--;
			for (int w=-23;w<=-21;w++) walk(u,y,w,stair?Direction.EAST:null);
		}
		for (int u=69;u<=71;u++) for (int w=-22;w<=-3;w++) walk(u,y,w,null);
		for (int u=70;u<=93;u++) {
			boolean stair=u==76 || u==78 || u==80;
			if (stair) y--;
			for (int w=-5;w<=-3;w++) walk(u,y,w,stair?Direction.EAST:null);
		}
		assertEquals(-7,y);
	}

	@Test void oneStampedSurveySiteWithRoomToBrushFromAnySide() {
		assertEquals(new BlockPos(1069,57,-3898),CoppercrossMine.GRAVEL);
		int gravel=0,lanterns=0,ore=0;
		for (int u=6;u<=101;u++) for (int v=-44;v<=14;v++) for (int y=-14;y<=34;y++) {
			var state=at(u,y,v);
			if (state.is(Blocks.GRAVEL)) {
				assertEquals(CoppercrossMine.GRAVEL,point(u,y,v));
				gravel++;
			}
			if (state.is(Blocks.COPPER_ORE)) ore++;
			if (!state.is(Blocks.LANTERN)) continue;
			int support=y+(state.getValue(BlockStateProperties.HANGING)?1:-1);
			if (at(u,support,v).isAir()) fail("Loose lamp at "+point(u,y,v));
			lanterns++;
		}
		assertEquals(1,gravel);
		assertTrue(ore>=12 && lanterns>=18);
		assertTrue(at(91,-8,-4).is(Blocks.CHISELED_COPPER.waxed().weathered()));
		for (int u=90;u<=92;u++) for (int v=-5;v<=-3;v++) walk(u,-7,v,null);
	}

	@Test void theLampRoomAndBothSidingsAreUsable() {
		for (int u=42;u<=44;u++) for (int v=-3;v<=4;v++) walk(u,4,v,null);
		assertTrue(at(47,5,7).is(Blocks.BLAST_FURNACE));
		assertTrue(at(46,5,7).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(45,6,7).is(Blocks.GRINDSTONE));
		for (int u=13;u<=27;u++) siding(u,9,-6);
		for (int u=58;u<=81;u++) siding(u,-4,-24);
	}

	private static void siding(int u,int y,int v) {
		solid(u,y,v);
		var state=at(u,y+1,v);
		assertTrue(state.is(Blocks.RAIL),()->"No rail at "+point(u,y+1,v));
		assertEquals(RailShape.EAST_WEST,state.getValue(BlockStateProperties.RAIL_SHAPE));
		assertTrue(at(u,y+2,v).isAir());
	}

	@Test void climbOutOfTheCutAndIntoTheCageBeneathTheDaylightGrille() {
		ladder(63,-14,-4,-28);
		for (int u=64;u<=71;u++) walk(u,-4,-28,null);
		ladder(73,-4,2,-31);
		for (int u=74;u<=81;u++) walk(u,2,-31,null);
		for (int u=77;u<=83;u++) for (int v=-34;v<=-28;v++) {
			assertTrue(at(u,31,v).is(Blocks.COPPER_GRATE.waxed().weathered()));
			assertTrue(at(u,32,v).isAir());
		}
		for (int y=15;y<=30;y++) assertTrue(at(80,y,-31).isAir());
		assertTrue(at(80,10,-26).is(Blocks.CHISELED_COPPER.waxed().weathered()));
	}

	private static void ladder(int u,int floor,int landing,int v) {
		solid(u,floor,v);
		for (int y=floor+1;y<=landing;y++) {
			assertTrue(at(u,y,v).is(Blocks.LADDER));
			assertEquals(Direction.EAST,at(u,y,v).getValue(BlockStateProperties.HORIZONTAL_FACING));
			solid(u+1,y,v);
		}
		assertTrue(at(u,landing+1,v).isAir() && at(u,landing+2,v).isAir());
	}
}
