package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CanopyRetreatTest {
	private static Map<BlockPos,BlockState> cells;

	private static Map<BlockPos,BlockState> survey(int firstChunk) {
		Map<BlockPos,BlockState> lot=new HashMap<>();
		for (int x=firstChunk;x<=291;x+=16) for (int z=firstChunk;z<=280;z+=16)
			CanopyCourt.paint(new KingdomCanvas(3,x,z,(u,y,v,state)->{
				int a=u-277,b=v-273;
				if (a>=-19 && a<=14 && b>=-12 && b<=7 && y>=34 && y<=52) {
					var pos=new BlockPos(a,y,b);
					if (state.isAir()) lot.remove(pos);
					else lot.put(pos,state);
				}
			}));
		return lot;
	}

	@BeforeAll static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		cells=survey(248);
	}

	private static BlockState check(int x,int y,int z,Block expected) {
		var pos=new BlockPos(x,y,z);
		var state=cells.getOrDefault(pos,Blocks.AIR.defaultBlockState());
		assertEquals(expected,state.getBlock(),pos::toString);
		return state;
	}

	@Test void theWesternForkOpensBesideTheLadderAndLooksAcrossTheDesk() {
		for (int z=-2;z<=-1;z++) for (int x=-10;x<=-9;x++) {
			check(x,39,z,Blocks.SPRUCE_PLANKS);
			for (int y=40;y<=42;y++) check(x,y,z,Blocks.AIR);
		}
		check(-9,41,0,Blocks.LEVER);
		check(-9,41,-3,Blocks.LADDER);
		for (int x=-14;x<=-11;x++) {
			check(x,39,-1,Blocks.SPRUCE_PLANKS);
			check(x,40,-1,Blocks.CARPET.green());
			check(x,42,-1,Blocks.AIR);
		}
		check(-15,40,-1,Blocks.CARTOGRAPHY_TABLE);
		for (int x=-19;x<=-11;x++) check(x,41,-1,x==-16?Blocks.GLASS_PANE:Blocks.AIR);
		for (int z=-3;z<=1;z++) {
			var pane=check(-16,41,z,Blocks.GLASS_PANE);
			assertTrue(pane.getValue(BlockStateProperties.NORTH) && pane.getValue(BlockStateProperties.SOUTH));
		}
		check(-11,41,-3,Blocks.BELL);
		check(-11,40,1,Blocks.WATER_CAULDRON);
		for (int z:new int[]{-4,2}) check(-13,41,z,Blocks.BOOKSHELF);
		assertTrue(check(-12,43,-1,Blocks.LANTERN).getValue(BlockStateProperties.HANGING));
		check(-12,44,-1,Blocks.STRIPPED_OAK_WOOD);
	}

	@Test void framedDaybedKeepsTheReaderAndArchivistClear() {
		for (int x:new int[]{1,6}) for (int y=45;y<=49;y++) check(x,y,-6,Blocks.BOOKSHELF);
		for (int x=3;x<=5;x++) {
			check(x,46,-9,Blocks.EMERALD_BLOCK);
			check(x,51,-9,Blocks.EMERALD_BLOCK);
			for (int y=47;y<=49;y++) {
				check(x,y,-9,Blocks.GLASS_PANE);
				for (int z=-12;z<-9;z++) check(x,y,z,Blocks.AIR);
			}
		}
		check(3,45,-6,Blocks.BED.green());
		check(3,45,-5,Blocks.CARPET.green());
		check(3,45,-4,Blocks.CARPET.lime());
		check(5,49,-7,Blocks.LANTERN);
		check(5,50,-7,Blocks.STRIPPED_SPRUCE_WOOD);
		check(-3,45,-2,Blocks.LECTERN);
		for (int y=45;y<=47;y++) check(-2,y,-3,Blocks.AIR);
		for (int z:new int[]{-4,4}) {
			check(11,44,z,Blocks.MOSS_BLOCK);
			check(11,45,z,Blocks.FERN);
			check(10,48,z,Blocks.GLASS_PANE);
		}
	}

	@Test void clippedBoughsAndWindowsMatchAcrossDifferentChunkSeams() {
		var shifted=survey(256);
		assertEquals(cells.size(),shifted.size());
		cells.forEach((pos,state)->assertEquals(state,shifted.get(pos),pos::toString));
	}
}
