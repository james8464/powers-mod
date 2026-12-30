package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SeaFurnishingTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Inspect the finished hall on the real chunk cuts. All four rooms share
	// a local axis, with visitors arriving from the negative diagonal.
	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState sample(int x,int y,int z) {
		int a=((x+8)&~15)-8,b=((z+8)&~15)-8;
		var data=chunks.computeIfAbsent(((long)a<<32)|(b&0xffff_ffffL),key->{
			var states=new BlockState[256*13];
			SeaVault.paint(new KingdomCanvas(3,a,b,(u,h,v,state)->{
				if (h>=26 && h<39) states[(h-26)*256+(v-b)*16+u-a]=state;
			}));
			return states;
		});
		var state=data[(y-26)*256+(z-b)*16+x-a];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private final class Room {
		private final int turn;
		Room(int turn) { this.turn=turn; }

		BlockState at(int x,int y,int z) {
			int a=29+x,b=29+z;
			return switch (turn) {
				case 0 -> sample(a,y,b);
				case 1 -> sample(-b,y,a);
				case 2 -> sample(-a,y,-b);
				default -> sample(b,y,-a);
			};
		}

		void expect(int x,int y,int z,Block block) {
			var state=at(x,y,z);
			if (!state.is(block)) fail("Room "+turn+" at "+x+", "+y+", "+z+" expected "+block+" found "+state);
		}

		void walk(int x,int z) {
			assertTrue(at(x,26,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP),
					()->"No floor in room "+turn+" at "+x+", "+z);
			expect(x,27,z,Blocks.AIR);
			expect(x,28,z,Blocks.AIR);
		}
	}

	@Test
	void centralSightLinesAndWalksStayOpenFromAllFourChambers() {
		for (int t=0;t<4;t++) {
			Room room=new Room(t);
			for (int i=-21;i<=-5;i++) {
				room.walk(i,i);
				room.expect(i,29,i,Blocks.AIR);
				room.expect(i,30,i,Blocks.AIR);
			}
		}
	}

	@Test
	void walkAroundTheGlassModelToTheStudyAndChartTable() {
		Room room=new Room(0);
		room.walk(-5,-4);
		for (int x=-5;x<=4;x++) room.walk(x,-4);
		for (int z=-4;z<=2;z++) {
			room.walk(-4,z);
			room.walk(4,z);
		}
		room.expect(-5,27,1,Blocks.LECTERN);
		for (int x=2;x<=4;x++) room.walk(x,2);
		room.walk(2,3);
		room.expect(2,27,4,Blocks.CARTOGRAPHY_TABLE);
		room.expect(2,29,3,Blocks.LANTERN);
		assertTrue(room.at(2,29,3).getValue(BlockStateProperties.HANGING));
		room.expect(2,30,3,Blocks.IRON_CHAIN);
		room.expect(2,31,3,Blocks.DARK_OAK_STAIRS);
		room.expect(0,28,0,Blocks.STAINED_GLASS.cyan());
	}

	@Test
	void ringTheSmallBellBetweenTheChoirStalls() {
		Room room=new Room(1);
		for (int x=-6;x<=0;x++) room.walk(x,-6);
		for (int z=-6;z<=-2;z++) room.walk(0,z);
		room.expect(0,28,-1,Blocks.BELL);
		room.expect(0,26,-3,SeaVault.SEAL);
		for (int x=-3;x<=0;x++) room.walk(x,-2);
		room.walk(-3,-1);
		room.expect(-4,27,-1,Blocks.LECTERN);
		room.expect(-5,27,-3,Blocks.SPRUCE_STAIRS);
		room.expect(5,27,-3,Blocks.SPRUCE_STAIRS);
		room.expect(-5,32,4,SeaVault.SEAL);
		room.expect(0,32,2,SeaVault.GOLD);
	}

	@Test
	void approachTheFontWithTheStainedGlassAndDrainOffTheWalk() {
		Room room=new Room(2);
		room.walk(-5,-4);
		for (int x=-5;x<=5;x++) room.walk(x,-4);
		for (int z=-4;z<=-2;z++) room.walk(0,z);
		room.expect(0,28,-1,Blocks.AIR);
		room.expect(0,28,0,Blocks.WATER_CAULDRON);
		room.expect(-4,31,6,Blocks.STAINED_GLASS_PANE.yellow());
		var pane=room.at(-4,31,6);
		assertTrue(pane.getValue(BlockStateProperties.WEST) && pane.getValue(BlockStateProperties.EAST));
		room.walk(5,-3);
		room.expect(5,26,-1,SeaVault.GRATE);
		room.expect(6,29,-3,Blocks.CARPET.lightBlue());
		room.expect(6,28,-3,Blocks.WOOL.white());
	}

	@Test
	void walkBehindTheSternToTheLoomAndClimbToTheRunningLight() {
		Room room=new Room(3);
		for (int x=-8;x<=5;x++) room.walk(x,-5);
		for (int z=-5;z<=2;z++) room.walk(-8,z);
		for (int x=-8;x<=-5;x++) room.walk(x,2);
		room.walk(-5,3);
		room.walk(-5,4);
		room.expect(-5,27,5,Blocks.LOOM);
		room.expect(-3,27,3,Blocks.BARREL);
		room.expect(-3,28,3,Blocks.LANTERN);
		room.walk(5,-4);
		for (int i=0;i<2;i++) {
			room.expect(5,27+i,-3+i,Blocks.SPRUCE_STAIRS);
			assertEquals(Direction.EAST,room.at(5,27+i,-3+i).getValue(StairBlock.FACING));
			for (int y=28+i;y<=30+i;y++) room.expect(5,y,-3+i,Blocks.AIR);
		}
		room.expect(5,30,-1,Blocks.AIR);
		room.expect(5,30,0,Blocks.COPPER_LANTERN.waxed().weathered());
		room.expect(5,29,0,Blocks.STRIPPED_DARK_OAK_WOOD);
	}

	@Test
	void theQuartzSeamFramesTheOriginalDiverButton() {
		var wall=new HashMap<BlockPos,BlockState>();
		SeaCavern.paint(new KingdomCanvas(3,-72,152,(x,y,z,state)->wall.put(new BlockPos(x,y,z),state)));
		BlockPos key=SeaCavern.BUTTON.offset(-3160,-64,-8);
		var button=wall.get(key);
		assertTrue(button.is(Blocks.POLISHED_BLACKSTONE_BUTTON));
		assertEquals(AttachFace.WALL,button.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.EAST,button.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(wall.get(key.west()).is(Blocks.CHISELED_QUARTZ_BLOCK));
		assertTrue(wall.get(key.offset(0,-1,-2)).is(Blocks.SEA_LANTERN));
		assertTrue(wall.get(key.offset(-1,2,2)).is(Blocks.SEA_LANTERN));
		for (int dx=1;dx<=3;dx++) {
			assertTrue(wall.get(key.offset(dx,-2,0)).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP));
			for (int dy=-1;dy<=1;dy++) assertTrue(!wall.containsKey(key.offset(dx,dy,0)));
		}
	}
}
