package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ScarletStudyTest {
	private static Map<BlockPos,BlockState> library;

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		library=paint(-128,16);
	}

	private static Map<BlockPos,BlockState> paint(int west,int north) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int a=west;a<=-58;a+=16) for (int b=north;b<=82;b+=16) {
			int i=a,j=b;
			ScarletStudy.paint(new KingdomCanvas(0,i,j,(x,y,z,state)->{
				if ((x-i|z-j)>>>4!=0 || x< -119 || x> -58 || z<25 || z>82 || y<93 || y>124)
					fail("Outside study at "+new BlockPos(x,y,z));
				out.put(new BlockPos(x,y,z),state);
			}));
		}
		return out;
	}

	private static BlockState at(int x,int y,int z) {
		return library.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test void supportsShiftedChunkGrid() {
		var shifted=paint(-121,11);
		assertEquals(library.size(),shifted.size());
		library.forEach((pos,state)->assertEquals(state,shifted.get(pos),pos::toString));
	}

	@Test void trailConnectsRecordAndSeat() {
		assertEquals(ScarletWood.CENTRE.offset(-100,11,54),ScarletStudy.RECORD);
		var record=at(-100,94,54);
		assertTrue(record.is(Blocks.LECTERN));
		assertFalse(record.getValue(LecternBlock.HAS_BOOK));
		assertEquals(Direction.EAST,record.getValue(LecternBlock.FACING));
		assertEquals(ScarletWood.CENTRE.offset(-68,11,62),ScarletStudy.BENCH);
		var seat=at(-68,94,62);
		assertTrue(seat.is(Blocks.OAK_STAIRS));
		assertEquals(Direction.WEST,seat.getValue(StairBlock.FACING));
		for (int x=-99;x<=-58;x++) for (int z=53;z<=55;z++) clear(x,z);
		for (int z=56;z<=62;z++) clear(-65,z);
		clear(-66,62);
		clear(-67,62);
	}

	private static void clear(int x,int z) {
		assertFalse(at(x,93,z).isAir(),new BlockPos(x,93,z)::toString);
		for (int y=94;y<=96;y++) assertTrue(at(x,y,z).isAir(),new BlockPos(x,y,z)::toString);
	}

	@Test void galleryStairsHaveHeadroom() {
		for (int z=44;z<=45;z++) for (int i=0;i<=8;i++) {
			int x=-88-i,h=94+Math.min(7,i);
			if (i==8) assertTrue(at(x,h,z).is(Blocks.SPRUCE_PLANKS));
			else assertEquals(Direction.WEST,at(x,h,z).getValue(StairBlock.FACING));
			for (int y=h+1;y<=h+3;y++) assertTrue(at(x,y,z).isAir());
		}
	}

	@Test void rosesGrowInPairsOnSoil() {
		int count=0;
		for (var entry:library.entrySet()) {
			if (!entry.getValue().is(Blocks.ROSE_BUSH)) continue;
			var pos=entry.getKey();
			if (entry.getValue().getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER) {
				assertTrue(library.get(pos.below()).is(Blocks.ROSE_BUSH));
			} else {
				assertTrue(library.get(pos.below()).is(Blocks.GRASS_BLOCK));
				assertTrue(library.get(pos.above()).is(Blocks.ROSE_BUSH));
				count++;
			}
		}
		assertEquals(12,count);
	}
}
