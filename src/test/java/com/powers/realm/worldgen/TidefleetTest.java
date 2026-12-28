package com.powers.realm.worldgen;

import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class TidefleetTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void aContinuousGangwayBoardsTheSameHullAcrossChunkOffsets() {
		BlockState[] base=new BlockState[105*81*85], shifted=new BlockState[base.length];
		draw(base,0);
		for(int offset=1;offset<16;offset++) {
			draw(shifted,offset);
			assertEquals(-1,Arrays.mismatch(base,shifted),"shift "+offset);
		}
		for(int z=240;z<=303;z++) for(int x=79;x<=81;x++) {
			int y=Math.clamp(z-284,0,6);
			BlockState floor=base[index(x,y,z)];
			assertNotNull(floor);
			assertFalse(floor.isAir());
			if(z>=285 && z<=290) {
				assertTrue(floor.is(Blocks.SPRUCE_STAIRS));
				assertEquals(net.minecraft.core.Direction.SOUTH,floor.getValue(StairBlock.FACING));
			}
			for(int h=1;h<=2;h++) {
				var head=base[index(x,y+h,z)];
				assertTrue(head==null || head.isAir(),"obstruction "+x+","+z);
			}
		}
		assertTrue(base[index(92,68,303)].is(Blocks.DARK_OAK_WOOD));
		assertTrue(base[index(94,-9,303)].is(Blocks.DARK_OAK_WOOD));
		// Carts can cross between the hoists. The loading sling hangs past the edge of the quay.
		for (int x=98;x<=134;x++) for (int z=271;z<=273;z++) {
			assertNotNull(base[index(x,0,z)]);
			for (int y=1;y<=3;y++) assertNull(base[index(x,y,z)],"cart lane "+x+","+z);
		}
		assertNull(base[index(123,0,280)]);
		assertTrue(base[index(123,4,280)].is(Blocks.DARK_OAK_PLANKS));
		assertTrue(base[index(123,15,280)].is(Blocks.IRON_CHAIN));
		assertTrue(base[index(123,32,264)].is(Blocks.LANTERN));
		for (int x=85;x<=139;x++) for (int z=243;z<=282;z++) {
			if (x<=102 && z>=270) continue; // west pier stores
			for (int y=-12;y<=32;y++) {
				var state=base[index(x,y,z)];
				if (state!=null) assertFalse(state.hasBlockEntity());
			}
		}
	}

	private static int index(int x,int y,int z) {
		return ((x-48)*81+z-240)*85+y+12;
	}

	private static void draw(BlockState[] blocks,int shift) {
		Arrays.fill(blocks,null);
		for(int x=48-shift;x<=152;x+=16) for(int z=240-shift;z<=320;z+=16) {
			int left=x, front=z;
			Tidefleet.paint(new KingdomCanvas(4,x,z,(a,h,b,state)->{
				if(a<left || a>=left+16 || b<front || b>=front+16) fail("Ship crossed chunk");
				if(a<48 || a>152 || b<240 || b>320 || h< -12 || h>72) fail("Ship escaped inlet");
				blocks[index(a,h,b)]=state;
			}));
		}
	}
}
