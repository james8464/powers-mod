package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrangeWorkshopTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> plot=new HashMap<>();

	private void paint(int address,int offset) {
		plot.clear();
		for (int i=-16-offset;i<=10;i+=16) for (int j=-16-offset;j<=0;j+=16) {
			int left=i, north=j;
			OrangeNeighbours.paint(new KingdomCanvas(1,left,north,(x,y,z,state)->{
				assertTrue(x>=left && x<left+16 && z>=north && z<north+16);
				assertTrue(Math.abs(x)<=10 && z>=-12 && z<=0 && y>=0 && y<=24);
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) plot.remove(pos);
				else plot.put(pos,state);
			}),address);
		}
	}

	private BlockState at(int x,int y,int z) {
		return plot.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private void door(int x,int y,int z,Direction side) {
		var lower=at(x,y,z);
		assertTrue(DoorBlock.isWoodenDoor(lower));
		assertEquals(side,lower.getValue(DoorBlock.FACING));
		assertEquals(DoubleBlockHalf.LOWER,lower.getValue(DoorBlock.HALF));
		assertEquals(lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(x,y+1,z));
	}

	private void open(int x,int y,int z) {
		assertTrue(at(x,y,z).isSolidRender());
		assertTrue(at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),()->"Blocked at "+new BlockPos(x,y,z));
	}

	@Test void allThreeRoofsKeepOutRainAcrossDifferentChunkSeams() {
		for (int shop=0;shop<3;shop++) {
			paint(shop,0);
			var original=Map.copyOf(plot);
			paint(shop,4);
			assertEquals(original,plot);
			door(0,1,0,Direction.SOUTH);
			open(0,0,-1);
			for (int x=-8;x<=(shop==2?2:8);x++) for (int z=-10;z<=-2;z++) {
				int top=24;
				while (top>0 && at(x,top,z).isAir()) top--;
				assertTrue(top>=(shop==1?11:6),"Open roof at "+x+","+z+" shop "+shop);
			}
		}
	}

	@Test void theWatchmakerCanWalkOutOntoTheRearGallery() {
		paint(1,3);
		open(0,6,-9);
		door(0,7,-10,Direction.NORTH);
		for (int x=-2;x<=2;x++) {
			open(x,6,-11);
			assertTrue(at(x,7,-12).is(Blocks.DARK_OAK_FENCE));
		}
		assertTrue(at(0,10,-1).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		assertTrue(at(0,13,0).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(0,15,0).is(Blocks.BELL));
		assertTrue(at(0,23,-5).is(Blocks.CUT_RED_SANDSTONE));
	}

	@Test void bothWorkroomsHaveDaylightAndRoomToMove() {
		paint(0,2);
		assertTrue(at(-6,14,0).is(Blocks.CHISELED_RED_SANDSTONE));
		assertTrue(at(2,12,-6).is(Blocks.GLASS));
		for (int x=0;x<=7;x++) open(x,0,-9);
		for (int x=6;x<=7;x++) assertTrue(at(x,1,-8).is(Blocks.LOOM));
		paint(2,1);
		assertTrue(at(-4,4,-10).is(Blocks.OCHRE_FROGLIGHT));
		for (int z:new int[]{-6,-11}) assertTrue(at(-5,10,z).is(Blocks.GLASS_PANE));
		door(3,1,-6,Direction.EAST);
		open(2,0,-6);
		for (int x=4;x<=8;x++) open(x,0,-6);
	}
}
