package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class CanopyCourtTest {
	private static final BlockPos ORIGIN=new BlockPos(1437,64,-1639);
	private static final BlockState[] cells=new BlockState[41*50*64];

	private static int index(int x,int y,int z) {
		return ((z+23)*41+x+21)*64+y-16;
	}

	private static BlockState at(int x,int y,int z) {
		var s=cells[index(x,y,z)];
		return s==null?AIR.defaultBlockState():s;
	}

	@BeforeAll static void survey() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=1408;a<=1456;a+=16) for (int b=-1664;b<=-1616;b+=16) {
			int cx=a,cz=b;
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(u,v,w,s)->{
				if ((u-cx|w-cz)>>>4!=0) fail("Write left the court's chunk");
				int x=u-ORIGIN.getX(),y=v-ORIGIN.getY(),z=w-ORIGIN.getZ();
				if (x>=-21 && x<=19 && z>=-23 && z<=26 && y>=16 && y<80) cells[index(x,y,z)]=s;
			}),SEA_LANTERN).paint();
		}
	}

	private static void walk(int x,int y,int z) {
		var pos=ORIGIN.offset(x,y,z);
		if (!(at(x,y,z).getBlock() instanceof StairBlock) && !at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,UP))
			fail("Lost floor at "+pos+" to "+at(x,y,z));
		for (int h=1;h<=3;h++) if (!at(x,y+h,z).isAir()) fail("Obstruction at "+pos.above(h)+" "+at(x,y+h,z));
	}

	private static void rise(int x,int y,int z,Direction up) {
		walk(x,y,z);
		assertTrue(at(x,y,z).is(SPRUCE_STAIRS));
		assertEquals(up,at(x,y,z).getValue(StairBlock.FACING));
		assertTrue(at(x,y-1,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,ORIGIN.offset(x,y-1,z),UP));
	}

	@Test void bothLanesClimbAllFourFlightsAndMeetTheBridge() {
		for (int x=4;x<=19;x++) for (int z=x<7?0:-1;z<=1;z++) walk(x,16,z);
		for (int i=0;i<7;i++) {
			for (int x=4;x<=6;x++) {
				rise(x,17+i,-1-i,NORTH);
				rise(-x,31+i,-6+i,SOUTH);
			}
			for (int z=-9;z<=-8;z++) rise(3-i,24+i,z,WEST);
			for (int z=3;z<=4;z++) rise(-3+i,38+i,z,EAST);
		}
		for (int x=4;x<=6;x++) {
			for (int z=-9;z<=-8;z++) walk(x,23,z);
			for (int z=-9;z<=-7;z++) walk(-x,30,z);
			for (int z=1;z<=4;z++) walk(-x,37,z);
			for (int z=0;z<=4;z++) walk(x,44,z);
		}
		for (int side:new int[]{-1,1}) {
			int y=side==1?23:30;
			for (int h=1;h<=3;h++) {
				assertTrue(at(7*side,y+h,-9).is(STAINED_GLASS.lime()));
				assertTrue(at(6*side,y+h,-10).is(GLASS));
			}
		}
		for (int x=11;x<=19;x++) for (int z=-1;z<=1;z++) walk(x,44,z);
		assertEquals(ORIGIN.offset(10,45,0),CanopyCourt.DOORS);
		for (int z=0;z<=1;z++) for (int y=45;y<=46;y++) {
			var door=at(10,y,z);
			assertTrue(door.is(DARK_OAK_DOOR));
			assertEquals(EAST,door.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(z==0?DoorHingeSide.LEFT:DoorHingeSide.RIGHT,door.getValue(BlockStateProperties.DOOR_HINGE));
			assertEquals(y==45?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,door.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		}
	}

	@Test void bookcaseConcealsAnOpenBackRouteWithAWorkingWallSwitch() {
		assertEquals(new BlockPos(1428,108,-1642),CanopyCourt.LADDER);
		assertEquals(new BlockPos(1428,105,-1639),CanopyCourt.LEVER);
		for (int x=-9;x<=9;x++) walk(x,44,0);
		for (int z=-2;z<0;z++) walk(-9,44,z);
		assertTrue(at(-3,45,-2).is(LECTERN));
		assertTrue(at(-8,46,-3).is(BOOKSHELF));
		for (int y=45;y<=47;y++) assertTrue(at(-9,y,-3).isAir());
		for (int y=40;y<=44;y++) {
			assertTrue(at(-9,y,-3).is(Blocks.LADDER));
			assertEquals(EAST,at(-9,y,-3).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(-10,y,-3).is(DARK_OAK_WOOD));
		}
		assertTrue(at(-9,39,-3).is(SPRUCE_PLANKS));
		walk(-9,39,-2);
		walk(-9,39,-1);
		assertTrue(at(-9,41,1).is(DARK_OAK_WOOD));
		var switchState=at(-9,41,0);
		assertTrue(switchState.is(Blocks.LEVER));
		assertEquals(NORTH,switchState.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(AttachFace.WALL,switchState.getValue(BlockStateProperties.ATTACH_FACE));
		assertFalse(switchState.getValue(BlockStateProperties.POWERED));
	}

	@Test void chandelierSaplingsAndBedsRemainSupported() {
		for (int x=3;x<=4;x++) for (int z=-7;z<=-6;z++) {
			assertTrue(at(x,45,z).is(BED.green()));
			assertEquals(z==-7?BedPart.HEAD:BedPart.FOOT,at(x,45,z).getValue(BlockStateProperties.BED_PART));
			assertEquals(NORTH,at(x,45,z).getValue(BlockStateProperties.HORIZONTAL_FACING));
		}
		for (int x:new int[]{2,5}) {
			assertEquals(0,at(x,45,-7).getValue(ScaffoldingBlock.DISTANCE));
			assertTrue(at(x,46,-7).is(x==2?POTTED_DARK_OAK_SAPLING:POTTED_OAK_SAPLING));
		}
		for (int[] light:new int[][]{{-2,50,-1},{4,50,-1},{1,49,-3},{1,49,1},{1,48,-1}}) {
			var state=at(light[0],light[1],light[2]);
			assertTrue(state.is(LANTERN) && state.getValue(BlockStateProperties.HANGING));
			assertFalse(at(light[0],light[1]+1,light[2]).isAir());
		}
		for (int side:new int[]{-1,1}) {
			assertTrue(at(0,46,9*side).is(EMERALD_BLOCK));
			assertTrue(at(0,45,8*side).getValue(BlockStateProperties.OPEN));
			assertTrue(at(2,52,7*side).is(END_ROD));
			for (int y=47;y<=50;y++) {
				assertTrue(at(0,y,9*side).is(GLASS));
				assertTrue(at(0,y,10*side).isAir());
			}
		}
	}

	@Test void rootsStayOnTheTerraceAndThePersistentCrownNeverReachesTheNextPlot() {
		int[] leaves={0};
		for (int x=248;x<=296;x+=16) for (int z=248;z<=296;z+=16) {
			CanopyCourt.paint(new KingdomCanvas(3,x,z,(a,y,b,s)->{
				if (a<256 || a>296 || b<250 || b>299 || y<16 || y>79) fail("Branch outside bounds at "+a+","+y+","+b);
				if (y==16 && (a<261 || b<256 || b>290)) fail("Root left the terrace at "+a+","+b);
				if (s.getBlock() instanceof LeavesBlock) {
					if (!s.getValue(LeavesBlock.PERSISTENT)) fail("Decaying leaves");
					leaves[0]++;
				}
			}));
		}
		assertTrue(leaves[0]>1000);
	}
}
