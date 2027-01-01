package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionKeepTest {
	private static BlockState[] keep;

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		keep=paint(-48,-112);
	}

	private static int index(int x,int y,int z) {
		return ((x+47)*88+z+112)*156+y;
	}

	private static BlockState[] paint(int west,int north) {
		var out=new BlockState[95*88*156];
		for (int a=west;a<=47;a+=16) for (int b=north;b<=-25;b+=16) {
			int i=a,j=b;
			UnionKeep.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				if ((x-i|z-j)>>>4!=0 || Math.abs(x)>47 || z< -112 || z> -25 || y<0 || y>155)
					fail("Outside the palace at "+new BlockPos(x,y,z));
				out[index(x,y,z)]=state;
			}));
		}
		return out;
	}

	private static BlockState at(int x,int y,int z) {
		var state=keep[index(x,y,z)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@Test void sevenIndependentSealsSurviveTheChunkWriter() {
		var colours=new java.util.HashSet<net.minecraft.world.level.block.Block>();
		for(int x=-9;x<=9;x++) for(int z=-90;z<=-82;z++) {
			var flag=at(x,6,z);
			if (!(flag.getBlock() instanceof net.minecraft.world.level.block.WallBannerBlock)) continue;
			var pin=new BlockPos(x,6,z).relative(flag.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite());
			assertTrue(at(pin.getX(),6,pin.getZ()).isSolidRender());
			var left=flag.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise();
			for (var side:new Direction[]{left,left.getOpposite()}) {
				var edge=new BlockPos(x,6,z).relative(side);
				assertTrue(at(edge.getX(),6,edge.getZ()).isAir(),"Banner obscured at "+edge);
			}
			var tag=new net.minecraft.nbt.CompoundTag();
			assertTrue(UnionColours.sew(tag,flag,-2304+x,90,2112+z));
			assertFalse(UnionColours.sew(tag,flag,-2304+x,92,2112+z));
			assertEquals(3,tag.getListOrEmpty("patterns").size());
			colours.add(flag.getBlock());
		}
		assertEquals(7,colours.size());
	}

	private static void walk(int x,int y,int z) {
		var p=new BlockPos(x,y,z);
		assertFalse(at(x,y,z).isAir(),p::toString);
		for (int i=1;i<=3;i++) assertTrue(at(x,y+i,z).isAir(),()->"Headroom above "+p);
	}

	private static void step(int x,int y,int z,Direction facing) {
		walk(x,y,z);
		var block=at(x,y,z);
		assertTrue(block.getBlock() instanceof StairBlock,()->"Step at "+new BlockPos(x,y,z));
		assertEquals(facing,block.getValue(StairBlock.FACING));
		assertEquals(Half.BOTTOM,block.getValue(StairBlock.HALF));
	}

	@Test void sevenSeatsAndTheSealFaceTheOpenEntry() {
		var base=new BlockPos(-2304,84,2112);
		assertEquals(base.offset(0,4,-80),UnionKeep.COUNCIL);
		assertEquals(base.offset(0,52,-32),UnionKeep.TERRACE);
		assertTrue(at(0,4,-80).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		for (int x=-4;x<=4;x++) for (int y=1;y<=9;y++) assertTrue(at(x,y,-25).isAir());
		for (int x=-3;x<=3;x++) {
			for (int z=-25;z>=-71;z--) walk(x,0,z);
			for (int y=1;y<=3;y++) step(x,y,-71-y,Direction.NORTH);
			for (int z=-75;z>=-79;z--) walk(x,3,z);
			int col=new int[]{-10,-7,-4,0,4,7,10}[x+3];
			int back=new int[]{-82,-86,-89,-90,-89,-86,-82}[x+3];
			assertTrue(at(col,5,back).is(UnionKeep.COLOURS[x+3]));
			int aisle=Math.abs(x)==3?col-2*Integer.signum(x):col;
			assertTrue(at(aisle,3,Math.abs(x)==3?back:back+2).is(UnionKeep.COLOURS[x+3]));
			for (int s:new int[]{-1,1}) {
				assertTrue(at(s*9,3+2*(x+3),-28).is(UnionKeep.COLOURS[x+3]));
				assertTrue(at(s*9,4+2*(x+3),-27).is(UnionKeep.GLASS[x+3]));
			}
		}
	}

	@Test void theGateLeavesFoldAgainstTheWallsAndTheCouncilTurnsInward() {
		for (int z=-25;z>=-35;z--) for (int x=-4;x<=4;x++) {
			for (int y=1;y<=9;y++) assertTrue(at(x,y,z).isAir());
		}
		for (int i=-3;i<=3;i++) {
			assertTrue(at(3*i,29,-27).is(UnionKeep.COLOURS[i+3]));
			assertTrue(at(3*i,29,-26).is(UnionKeep.GLASS[i+3]));
		}
		for (int s:new int[]{-1,1}) {
			assertTrue(at(5*s,5,-30).is(Blocks.DARK_OAK_LOG));
			assertTrue(at(5*s,8,-25).is(UnionKeep.STUD));
			assertTrue(at(8*s,6,-88).is(Blocks.BOOKSHELF));
			assertTrue(at(9*s,4,-82).is(Blocks.DARK_OAK_STAIRS));
			assertEquals(s<0?Direction.WEST:Direction.EAST,at(9*s,4,-82).getValue(StairBlock.FACING));
		}
		assertTrue(at(0,6,-95).is(Blocks.BOOKSHELF));
		assertTrue(at(0,4,-82).is(Blocks.CARPET.white()));
		assertTrue(at(0,4,-83).is(Blocks.CARPET.lime()));
		assertTrue(at(0,53,-29).is(Blocks.GLASS));
	}

	@Test void bothReturnStairsServeTheDoorsAndOpenOntoTheTerrace() {
		for (int s:new int[]{-1,1}) {
			for (int x=0;x<=24;x++) walk(x*s,0,-45);
			for (int h=0;h<52;h+=13) {
				boolean north=h%26==0;
				int x=north?24:32;
				for (int u=x-1;u<=x+1;u++) {
					walk(u*s,h,north?-46:-60);
					for (int i=1;i<=13;i++) step(u*s,h+i,north?-46-i:-60+i,north?Direction.NORTH:Direction.SOUTH);
					walk(u*s,h+13,north?-60:-46);
				}
				for (int i=24;i<=32;i++) walk(i*s,h+13,north?-61:-45);
				if (north) for (int i=27;i<=28;i++) {
					int door=i*s;
					for (int z:new int[]{-62,-63,-65,-66,-67}) walk(door,h+13,z);
					for (int y=1;y<=2;y++) {
						var half=at(door,h+13+y,-64);
						assertTrue(half.is(Blocks.DARK_OAK_DOOR));
						assertEquals(y==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,
								half.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
						assertEquals(door==(s<0?-28:27)?DoorHingeSide.LEFT:DoorHingeSide.RIGHT,
								half.getValue(BlockStateProperties.DOOR_HINGE));
					}
				}
			}
			for (int x=0;x<=32;x++) walk(x*s,52,-45);
		}
		for (int z=-45;z<=-30;z++) for (int x=-2;x<=2;x++) walk(x,52,z);
		assertTrue(at(0,52,-32).is(Blocks.LODESTONE));
		for (int z=-31;z<=-25;z++) assertTrue(at(0,54,z).isAir());
	}

	@Test void theWindowRetainsEverySourceAndTheSpireHasARealFinial() {
		for (int x=-1;x<=1;x++) for (int y=56;y<=73;y++) {
			int z=-73;
			assertTrue(at(x,y,z).is(Blocks.WATER));
			assertTrue(at(x,y,z+1).is(Blocks.STAINED_GLASS.lightBlue()));
			for (var side:Direction.values()) {
				var n=at(x+side.getStepX(),y+side.getStepY(),z+side.getStepZ());
				assertTrue(n.is(Blocks.WATER) || n.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE,BlockPos.ZERO));
			}
		}
		assertTrue(at(0,155,-81).is(Blocks.GOLD_BLOCK));
	}

	@Test void shiftingChunkCutsAcrossDoorsGalleriesAndTheApseMakesNoDifference() {
		var split=paint(-54,-115);
		for (int x=-47;x<=47;x++) for (int z=-112;z<=-25;z++) for (int y=0;y<=155;y++) {
			int i=index(x,y,z);
			if (keep[i]!=split[i]) fail("Seam at "+new BlockPos(x,y,z));
		}
	}
}
