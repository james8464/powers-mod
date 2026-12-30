package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow finished Middleworld tiles from the west road through both levels of the camp. */
class YellowCampTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos CAMP=new BlockPos(834,85,-3136);
	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		var column=chunks.computeIfAbsent(((long)x<<32)|(z&0xffffffffL),key->{
			var tile=new BlockState[256*40];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<x || a>=x+16 || b<z || b>=z+16) fail("Camp escaped its chunk");
				if (y>=72 && y<112) tile[((y-72)<<8)+(b-z)*16+a-x]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=column[((pos.getY()-72)<<8)+(pos.getZ()-z)*16+pos.getX()-x];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void clear(BlockPos pos) {
		var state=at(pos);
		assertTrue(state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty() && state.getFluidState().isEmpty(),
				()->"Obstruction at "+pos+" "+state);
	}

	private void walk(BlockPos pos) {
		assertTrue(at(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),()->"No footing at "+pos+" "+at(pos));
		clear(pos.above());
		clear(pos.above(2));
	}

	private void stair(BlockPos pos) {
		var state=at(pos);
		assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==Direction.NORTH
				&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Missing north tread at "+pos+" "+state);
		clear(pos.above());
		clear(pos.above(2));
		clear(pos.south().above(2));
	}

	private void fixture(int u,int h,int v,Block block) {
		var pos=CAMP.offset(u,h,v);
		assertTrue(at(pos).is(block),()->"Expected "+block+" at "+pos+" got "+at(pos));
	}

	@Test
	void walkFromTheWestRoadToTheMapAndAllNineWorkingTents() {
		int y=-7;
		for (int v=72;v>=-20;v--) {
			var floor=CAMP.offset(0,y,v);
			if (at(floor.above()).getBlock() instanceof StairBlock) {
				stair(floor.above());
				y++;
			} else walk(floor);
			if (v==32 || v==0) assertTrue(y==0,"Wrong height on the lower yard");
		}
		assertTrue(y==1,"Command tent lost its upper terrace");
		for (int u:new int[]{-3,3,-2}) {
			int v=u==-2?-5:30;
			walk(CAMP.offset(u,0,v));
			fixture(u,-1,v,Blocks.CUT_COPPER.waxed().exposed());
		}
		walk(CAMP.offset(1,0,0));
		fixture(2,1,0,Blocks.CARTOGRAPHY_TABLE);
		for (int side:new int[]{-1,1}) {
			for (int v:side<0?new int[]{17,6,-5,-17}:new int[]{16,5,-6,-17}) {
				int base=v<-12?1:0;
				for (int u=1;u<=11;u++) walk(CAMP.offset(u*side,base,v));
				int peak=v==16 || v==-6?7:6;
				fixture(side*11,base+peak,v,Blocks.WOOL.yellow());
			}
		}
		fixture(-14,2,16,Blocks.BREWING_STAND);
		fixture(13,1,14,Blocks.SMOKER);
		fixture(-13,1,8,Blocks.BLAST_FURNACE);
		fixture(10,1,7,Blocks.FLETCHING_TABLE);
		fixture(-10,1,-3,Blocks.CARTOGRAPHY_TABLE);
		fixture(10,1,-4,Blocks.NOTE_BLOCK);
		fixture(-12,2,-19,Blocks.BED.yellow());
		fixture(12,2,-15,Blocks.LOOM);
		fixture(0,3,-22,Blocks.LECTERN);
	}

	@Test
	void walkThePatrolAndClimbEveryWatchtower() {
		for (int side:new int[]{-1,1}) {
			for (int v=22;v>=-22;v--) {
				if (v==-12) stair(CAMP.offset(side*19,1,v));
				else walk(CAMP.offset(side*19,v<-12?1:0,v));
			}
			for (int end:new int[]{-1,1}) {
				int base=end<0?1:0;
				int h=end<0?(side<0?14:12):(side<0?11:13);
				if (end<0) for (int u=0;u<19;u++) walk(CAMP.offset(side*u,0,-11));
				for (int u=end<0?19:0;u<=22;u++) walk(CAMP.offset(side*u,base,end*22));
				for (int d=23;d<=28;d++) walk(CAMP.offset(side*22,base,end*d));
				Direction face=end<0?Direction.SOUTH:Direction.NORTH;
				for (int y=1;y<=h;y++) {
					var rung=CAMP.offset(side*22,base+y,end*29);
					assertTrue(at(rung).is(Blocks.LADDER) && at(rung).getValue(BlockStateProperties.HORIZONTAL_FACING)==face,
							()->"Missing rung "+rung);
					var back=rung.relative(face.getOpposite());
					assertTrue(at(back).isFaceSturdy(EmptyBlockGetter.INSTANCE,back,face),()->"Unbacked rung "+rung);
				}
				clear(CAMP.offset(side*22,base+h+1,end*29));
				clear(CAMP.offset(side*22,base+h+2,end*29));
				for (int d=26;d<=28;d++) walk(CAMP.offset(side*22,base+h,end*d));
			}
		}
	}

	private void door(int x,int z,Block wood,Direction inward) {
		var sill=CAMP.offset(x,0,z);
		assertTrue(at(sill).isFaceSturdy(EmptyBlockGetter.INSTANCE,sill,Direction.UP));
		for (int y=1;y<=2;y++) {
			var half=at(sill.above(y));
			assertTrue(half.is(wood) && half.getValue(BlockStateProperties.HORIZONTAL_FACING)==inward
					&& half.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==(y==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER),
					()->"Door at "+sill+" has "+half);
		}
	}

	@Test
	void followTheForkThroughBothWorkroomsAndBackPastThePickets() {
		stair(CAMP.offset(0,0,44));
		for (int x=-11;x<=10;x++) {
			walk(CAMP.offset(x,0,x<0?43:42));
			walk(CAMP.offset(x,0,32));
		}
		for (int x:new int[]{-11,10}) {
			int radius=x<0?4:3;
			int front=37+radius, back=37-radius;
			door(x,front,Blocks.OAK_DOOR,Direction.NORTH);
			door(x,back,Blocks.SPRUCE_DOOR,Direction.SOUTH);
			for (int z=33;z<=front+1;z++) if (z!=front && z!=back) walk(CAMP.offset(x,0,z));
		}
		for (int y=1;y<=4;y++) {
			var rung=CAMP.offset(-9,y,38);
			assertTrue(at(rung).is(Blocks.LADDER) && at(rung).getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.NORTH);
			assertTrue(at(rung.south()).isFaceSturdy(EmptyBlockGetter.INSTANCE,rung.south(),Direction.NORTH));
		}
		walk(CAMP.offset(-9,4,39));
		fixture(-14,1,37,Blocks.CRAFTING_TABLE);
		fixture(-14,1,39,Blocks.STONECUTTER);
		fixture(-9,2,37,Blocks.GRINDSTONE);
		fixture(13,1,37,Blocks.SMOKER);
		fixture(12,1,39,Blocks.BED.yellow());
		fixture(8,2,39,Blocks.CAKE);
		fixture(13,1,42,Blocks.POPPY);
		fixture(-6,1,41,Blocks.DANDELION);
	}

	@Test
	void theDormerIsAccessibleAndBothFrontagesRemainUsable() {
		// A player can leave the top rung, walk to the pane and see the lane.
		walk(CAMP.offset(-8,4,38));
		clear(CAMP.offset(-9,6,38));
		clear(CAMP.offset(-6,6,38));
		fixture(-7,6,38,Blocks.GLASS_PANE);
		fixture(-7,7,38,Blocks.STAINED_GLASS_PANE.yellow());
		fixture(-6,8,38,Blocks.STRIPPED_SPRUCE_LOG);
		for (int y=5;y<=6;y++) fixture(-11,y,43,Blocks.IRON_CHAIN);
		for (int x=-12;x<=-10;x++) fixture(x,4,43,Blocks.STRIPPED_OAK_WOOD);
		for (int z:new int[]{35,37,39}) {
			walk(CAMP.offset(-13,0,z));
			clear(CAMP.offset(-14,2,z));
		}
		// The hatch and its eyebrow sit on opposite sides of the eave.
		clear(CAMP.offset(7,2,37));
		fixture(5,3,37,Blocks.WOOL_STAIRS.yellow());
		fixture(7,5,37,Blocks.GLASS_PANE);
		fixture(7,5,38,Blocks.STAINED_GLASS_PANE.yellow());
		clear(CAMP.offset(6,5,38));
		clear(CAMP.offset(8,5,38));
		fixture(13,8,37,Blocks.CAMPFIRE);
		fixture(13,9,37,Blocks.COPPER_GRATE.waxed().exposed());
		clear(CAMP.offset(13,10,37));
		for (int z=37;z<=39;z++) clear(CAMP.offset(12,2,z));
		clear(CAMP.offset(12,1,37));
		fixture(15,1,40,Blocks.ANDESITE_SLAB);
		clear(CAMP.offset(15,2,40));
		clear(CAMP.offset(15,3,40));
	}
}
