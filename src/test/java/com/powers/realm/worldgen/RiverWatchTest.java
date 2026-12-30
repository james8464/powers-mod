package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Inspect the finished Middleworld tiles, including the fixed terrain and finish hooks. */
class RiverWatchTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos ROOT=new BlockPos(1496,84,-1639);
	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		var chunk=chunks.computeIfAbsent(((long)x<<32)|(z&0xffff_ffffL),key->{
			var tile=new BlockState[256*72];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(u,y,v,state)->{
				if ((u-x|v-z)>>>4!=0) fail("Write escaped the tile at "+u+", "+y+", "+v);
				if (y>=80 && y<152) tile[((y-80)<<8)+(v-z)*16+u-x]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=chunk[((pos.getY()-80)<<8)+(pos.getZ()-z)*16+pos.getX()-x];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void clear(BlockPos pos) {
		var state=at(pos);
		assertTrue(state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty() && state.getFluidState().isEmpty(),
				()->"Blocked at "+pos+" by "+state);
	}

	private void floor(BlockPos pos) {
		assertTrue(at(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),
				()->"Lost the floor at "+pos+" "+at(pos));
	}

	private void walk(int x,int y,int z) {
		var pos=ROOT.offset(x,y,z);
		floor(pos);
		clear(pos.above());
		clear(pos.above(2));
	}

	private void rise(int x,int y,int z,Direction face) {
		var pos=ROOT.offset(x,y,z);
		var state=at(pos);
		assertTrue((state.is(Blocks.COBBLESTONE_STAIRS) || state.is(Blocks.MOSSY_COBBLESTONE_STAIRS))
				&& state.getValue(StairBlock.FACING)==face && state.getValue(StairBlock.HALF)==Half.BOTTOM,
				()->"Missing "+face+" tread at "+pos+" "+state);
		floor(pos.below());
		clear(pos.above());
		clear(pos.above(2));
		clear(pos.relative(face.getOpposite()).above(2));
	}

	private BlockState fixture(int x,int y,int z,Block block) {
		var pos=ROOT.offset(x,y,z);
		var state=at(pos);
		assertTrue(state.is(block),()->"Expected "+block+" at "+pos+", got "+state);
		return state;
	}

	@Test
	void ferryAndLowRoadMeetBothLanesOfTheHelix() {
		for (int x=-19;x<=-7;x++) walk(x,0,0);
		for (int x=-19;x<=-9;x++) for (int z=-1;z<=1;z++) walk(x,0,z);
		for (int z=0;z<=8;z++) walk(-7,0,z);
		for (int x=-7;x<=0;x++) walk(x,0,8);
		for (int z=7;z<=14;z++) for (int x=-1;x<=1;x++) walk(x,0,z);
		for (int z=4;z<=6;z++) walk(0,0,z);
		for (int r=4;r<=5;r++) {
			for (int i=1;i<=3;i++) rise(i,i,r,EAST);
			for (int i=-3;i<=3;i++) {
				rise(r,7+i,-i,NORTH);
				rise(-i,14+i,-r,WEST);
				rise(-r,21+i,i,SOUTH);
			}
			for (int s=4;s<=5;s++) {
				walk(r,3,s);
				walk(r,10,-s);
				walk(-r,17,-s);
				walk(-r,24,s);
			}
		}
	}

	private void door(int x,int z,Block block,Direction facing) {
		floor(ROOT.offset(x,10,z));
		for (int y=11;y<=12;y++) {
			var state=fixture(x,y,z,block);
			assertTrue(state.getValue(BlockStateProperties.HORIZONTAL_FACING)==facing
					&& state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==(y==11?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER)
					&& !state.getValue(BlockStateProperties.OPEN));
		}
	}

	@Test
	void landingReachesTheDeskBothSidesOfTheSpeakingWallAndTheBalcony() {
		for (int x=5;x<=7;x++) for (int z=-5;z<=-4;z++) walk(x,10,z);
		door(8,-5,Blocks.SPRUCE_DOOR,EAST);
		for (int x=9;x<=15;x++) walk(x,10,-5);
		for (int z=-5;z<=-3;z++) walk(10,10,z);
		door(10,-2,Blocks.IRON_DOOR,SOUTH);
		for (int x=12;x<=15;x++) {
			floor(ROOT.offset(x,11,-2));
			fixture(x,12,-2,Blocks.AIR);
			floor(ROOT.offset(x,13,-2));
		}
		var lever=fixture(11,12,-3,Blocks.LEVER);
		var button=fixture(11,12,-1,Blocks.STONE_BUTTON);
		assertTrue(lever.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
				&& lever.getValue(BlockStateProperties.HORIZONTAL_FACING)==NORTH && !lever.getValue(BlockStateProperties.POWERED));
		assertTrue(button.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
				&& button.getValue(BlockStateProperties.HORIZONTAL_FACING)==SOUTH);
		assertTrue(fixture(11,12,-2,Blocks.CHISELED_STONE_BRICKS)
				.isRedstoneConductor(EmptyBlockGetter.INSTANCE,ROOT.offset(11,12,-2)));
		fixture(11,13,-2,Blocks.REDSTONE_LAMP);
		fixture(10,11,-1,Blocks.STONE_PRESSURE_PLATE);
		walk(10,10,-1);
		for (int x=10;x<=15;x++) walk(x,10,0);
		for (int z=1;z<=2;z++) walk(15,10,z);
		door(15,3,Blocks.DARK_OAK_DOOR,NORTH);
		walk(15,10,4);
		for (int x=10;x<=16;x++) walk(x,10,5);
		fixture(9,11,-9,Blocks.CRAFTING_TABLE);
		fixture(16,11,-7,Blocks.CARTOGRAPHY_TABLE);
		fixture(9,11,2,Blocks.BED.green());
		fixture(11,12,3,Blocks.GLASS_PANE);
		fixture(11,14,3,Blocks.STAINED_GLASS.lime());
	}

	@Test
	void highRoadAndAllThreeLookoutsAreAccessibleFromTheTopLanding() {
		for (int x=-19;x<=-8;x++) for (int z=-1;z<=1;z++) walk(x,24,z);
		for (int z=0;z<=4;z++) walk(-8,24,z);
		for (int x=-8;x<=3;x++) walk(x,24,4);
		for (int z=4;z<=11;z++) walk(0,24,z);
		for (int z=0;z<=4;z++) walk(3,24,z);
		for (int x=3;x<=11;x++) walk(x,24,0);
		for (int z=-5;z<=4;z++) walk(-2,24,z);
		for (int x=-2;x<=0;x++) walk(x,24,-5);
		for (int z=-8;z<=-5;z++) walk(0,24,z);
		fixture(2,25,0,Blocks.CRAFTING_TABLE);
		fixture(0,25,2,Blocks.CARTOGRAPHY_TABLE);
		fixture(0,33,10,Blocks.EMERALD_BLOCK);
		fixture(5,62,0,Blocks.WOOL.lime());
		fixture(0,66,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}

	@Test
	void everyCourseAndLeafSprayStaysOnSiteAndConnectedToTheTrunk() {
		var occupied=new HashSet<BlockPos>();
		for (int x=312;x<=344;x+=16) for (int z=248;z<=280;z+=16) {
			var c=new KingdomCanvas(3,x,z,(a,b,d,state)->{
				if (a<317 || a>355 || b<16 || d<256 || d>287)
					fail("River lookout overflowed at "+a+", "+b+", "+d+" "+state);
				var pos=new BlockPos(a,b,d);
				if (state.isAir()) occupied.remove(pos);
				else occupied.add(pos);
			});
			RiverWatch.paint(c);
		}
		// Corner-to-corner contact leaves daylight under the steep copper courses.
		var root=new BlockPos(336,20,273);
		assertTrue(occupied.remove(root));
		var queue=new ArrayDeque<BlockPos>();
		queue.add(root);
		var directions=Direction.values();
		while (!queue.isEmpty()) {
			var p=queue.remove();
			for (var direction:directions) {
				var next=p.relative(direction);
				if (occupied.remove(next)) queue.add(next);
			}
		}
		assertTrue(occupied.isEmpty(),()->"Detached piece at "+occupied.iterator().next());
	}
}
