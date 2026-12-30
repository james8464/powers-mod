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

/** Follow the raised bridge into both shops, up to the galleries and down to the float. */
class RiverMarketTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();
	private BlockPos house;

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		var chunk=chunks.computeIfAbsent(((long)x<<32)|(z&0xffff_ffffL),key->{
			var tile=new BlockState[256*32];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(u,y,v,state)->{
				if ((u-x|v-z)>>>4!=0) fail("Escaped the market chunk at "+u+", "+y+", "+v);
				if (y>=59 && y<91) tile[((y-59)<<8)+(v-z)*16+u-x]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=chunk[((pos.getY()-59)<<8)+(pos.getZ()-z)*16+pos.getX()-x];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private BlockState expect(int x,int y,int z,Block block) {
		var pos=house.offset(x,y,z);
		var state=at(pos);
		assertTrue(state.is(block),()->"Expected "+block+" at "+pos+", found "+state);
		return state;
	}

	private void clear(BlockPos pos) {
		var state=at(pos);
		assertTrue(state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty() && state.getFluidState().isEmpty(),
				()->"Route blocked by "+state+" at "+pos);
	}

	private void floor(BlockPos pos) {
		assertTrue(at(pos).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),()->"No support at "+pos+" "+at(pos));
	}

	private void walk(int x,int y,int z) {
		var pos=house.offset(x,y,z);
		floor(pos);
		clear(pos.above());
		clear(pos.above(2));
	}

	private void stair(int x,int y,int z,Direction direction) {
		var pos=house.offset(x,y,z);
		var state=at(pos);
		assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==direction
				&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Bad "+direction+" tread at "+pos+" "+state);
		floor(pos.below());
		clear(pos.above());
		clear(pos.above(2));
		clear(pos.relative(direction.getOpposite()).above(2));
	}

	private void door(int x,int floor,int z,Block wood,Direction facing) {
		floor(house.offset(x,floor,z));
		for (int y=1;y<=2;y++) {
			var state=expect(x,floor+y,z,wood);
			assertTrue(state.getValue(BlockStateProperties.HORIZONTAL_FACING)==facing
					&& state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==(y==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER));
		}
	}

	@Test
	void fishFromTheLowFloatCarryTheCatchToTheKitchenAndClimbIntoTheLoft() {
		house=new BlockPos(1480,68,-1599);
		for (int x=4;x<=23;x++) walk(x,0,0);
		for (int z=-1;z<=1;z++) walk(9,0,z);
		for (int z=-4;z<=7;z++) walk(6,0,z);
		door(3,0,0,Blocks.OAK_DOOR,WEST);
		for (int x=-4;x<=2;x++) walk(x,0,0);
		for (int z=1;z<=2;z++) walk(0,0,z);
		door(0,0,3,Blocks.SPRUCE_DOOR,NORTH);
		for (int z=4;z<=7;z++) walk(0,0,z);
		for (int x=0;x<=6;x++) walk(x,0,7);
		for (int x=0;x<=1;x++) {
			stair(x,0,8,NORTH);
			walk(x,-1,9);
		}
		for (int x=-4;x<=4;x++) walk(x,-1,10);
		expect(0,-2,11,Blocks.WATER);
		for (int z=-4;z<0;z++) walk(2,0,z);
		for (int z=-4;z<=-3;z++) for (int i=0;i<5;i++) stair(1-i,1+i,z,WEST);
		for (int z=-4;z<=2;z++) walk(-4,5,z);
		walk(-3,5,2);
		door(-3,5,3,Blocks.OAK_DOOR,NORTH);
		walk(-3,5,4);
		expect(-5,1,0,Blocks.SMOKER);
		expect(-5,1,-1,Blocks.CRAFTING_TABLE);
		expect(1,6,0,Blocks.BED.green());
		expect(3,2,6,Blocks.BLUE_ICE);
		assertTrue(!expect(4,2,6,Blocks.SEA_PICKLE).getValue(BlockStateProperties.WATERLOGGED));
		expect(-6,-9,-6,Blocks.STRIPPED_OAK_LOG);
	}

	@Test
	void guardStoresHaveSeparateRoutesToTheLaunchAndTheLoadingGallery() {
		house=new BlockPos(1512,68,-1599);
		for (int z=-1;z<=1;z++) walk(-9,0,z);
		for (int x=-9;x<-4;x++) walk(x,0,0);
		for (int z=-4;z<=6;z++) walk(-6,0,z);
		door(-4,0,0,Blocks.SPRUCE_DOOR,EAST);
		for (int x=-3;x<=3;x++) walk(x,0,0);
		for (int z=1;z<=3;z++) walk(-1,0,z);
		door(-1,0,4,Blocks.DARK_OAK_DOOR,NORTH);
		for (int z=5;z<=10;z++) walk(-1,0,z);
		for (int z=-4;z<0;z++) walk(3,0,z);
		for (int x=4;x<=5;x++) {
			walk(x,0,-4);
			for (int i=0;i<5;i++) stair(x,i+1,i-3,SOUTH);
		}
		for (int x=1;x<=5;x++) walk(x,5,2);
		for (int x=1;x<=2;x++) {
			for (int z=-2;z<=3;z++) walk(x,5,z);
			door(x,5,4,Blocks.OAK_DOOR,NORTH);
			walk(x,5,5);
			walk(x,5,6);
		}
		expect(1,1,-4,Blocks.FLETCHING_TABLE);
		expect(-2,1,2,Blocks.SMITHING_TABLE);
		expect(1,6,-3,Blocks.LOOM);
		expect(4,7,7,Blocks.GRINDSTONE);
		expect(4,-9,6,Blocks.STRIPPED_OAK_LOG);
		expect(4,-2,10,Blocks.WATER);
		expect(4,3,10,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int y=4;y<=11;y++) expect(4,y,10,Blocks.IRON_CHAIN);
	}

	@Test
	void allPiecesConnectToThePilesWithoutCrossingTheBridgeOrChangingTheRiver() {
		var occupied=new HashSet<BlockPos>();
		for (int x=296;x<=360;x+=16) for (int z=296;z<=312;z+=16) {
			RiverMarket.paint(new KingdomCanvas(3,x,z,(a,b,d,state)->{
				if (Math.abs(a-336)<7 || Math.abs(a-336)>25 || d<304 || d>324 || b< -5)
					fail("Outside the two plots at "+a+", "+b+", "+d);
				if (b<=2 && !state.is(Blocks.STRIPPED_OAK_LOG) && !state.is(Blocks.OAK_LOG))
					fail("Underwater placement "+state+" at "+a+", "+b+", "+d);
				var pos=new BlockPos(a,b,d);
				if (state.isAir()) occupied.remove(pos);
				else occupied.add(pos);
			}));
		}
		var queue=new ArrayDeque<BlockPos>();
		for (BlockPos anchor:new BlockPos[]{new BlockPos(314,-5,307),new BlockPos(358,-5,308)}) {
			assertTrue(occupied.remove(anchor),()->"Missing pile "+anchor);
			queue.add(anchor);
		}
		var directions=Direction.values();
		while (!queue.isEmpty()) {
			var pos=queue.remove();
			for (var dir:directions) {
				var next=pos.relative(dir);
				if (occupied.remove(next)) queue.add(next);
			}
		}
		assertTrue(occupied.isEmpty(),()->"Floating section at "+occupied.iterator().next());
	}
}
