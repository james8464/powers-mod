package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Walk from the pass and market into all three homes in finished, clipped chunks. */
class AlpineHomesTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState[]> tiles=new HashMap<>();

	private BlockState[] draw(BlockPos tile) {
		var cells=new BlockState[256*26];
		int a=tile.getX(),b=tile.getZ();
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			if (y>=106 && y<=131) cells[(y-106)*256+(x-a)*16+z-b]=state;
		}),Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState at(int x,int y,int z) {
		int u=ColourKingdom.RED.x()-239+x, v=ColourKingdom.RED.z()-390+z;
		var tile=tiles.computeIfAbsent(new BlockPos(u&~15,0,v&~15),this::draw);
		var state=tile[y*256+(u&15)*16+(v&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void walk(int x,int y,int z) {
		String where=" at "+new BlockPos(x,y,z);
		assertFalse(at(x,y,z).isAir(),"Missing footing"+where);
		var foot=at(x,y+1,z);
		assertTrue(foot.isAir() || foot.is(Blocks.CARPET.red()) || foot.is(Blocks.CARPET.orange()),foot+where);
		assertTrue(at(x,y+2,z).isAir(),at(x,y+2,z)+where);
	}

	private void threshold(int x,int z,Direction face,int depth) {
		var door=at(x,2,z);
		assertTrue(door.getBlock() instanceof DoorBlock);
		assertEquals(face,door.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertEquals(DoubleBlockHalf.LOWER,door.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		assertTrue(at(x,3,z).is(door.getBlock()));
		assertEquals(DoubleBlockHalf.UPPER,at(x,3,z).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF));
		for (int i=-depth;i<=2;i++) {
			if (i==0) continue;
			int a=x+i*face.getStepX(), b=z+i*face.getStepZ();
			walk(a,1,b);
			if (i== -depth) assertEquals(face,at(a,1,b).getValue(BlockStateProperties.HORIZONTAL_FACING));
		}
	}

	private void loft(int x,int z,Direction face) {
		for (int i=0;i<=6;i++) {
			int a=x+i*face.getStepX(), b=z+i*face.getStepZ(), y=Math.min(7,i+2);
			walk(a,y,b);
			var block=at(a,y,b);
			if (i<6) {
				assertTrue(block.is(Blocks.SPRUCE_STAIRS));
				assertEquals(face,block.getValue(BlockStateProperties.HORIZONTAL_FACING));
			}
			if (i==4) assertTrue(at(a,2,b).is(x==-6 ? Blocks.BOOKSHELF : Blocks.LECTERN),a+","+b+" "+at(a,2,b));
		}
	}

	private void room(int x,int z,int chimney,int bedX,int bedZ,Direction face) {
		assertTrue(at(x,2,z).is(Blocks.CAMPFIRE));
		assertTrue(at(x,chimney,z).is(Blocks.CAMPFIRE));
		for (int i=0;i<=1;i++) {
			int a=bedX-i*face.getStepX(), b=bedZ-i*face.getStepZ();
			var bed=at(a,8,b);
			assertTrue(bed.is(Blocks.BED.red()));
			assertEquals(face,bed.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertEquals(i==0 ? BedPart.HEAD : BedPart.FOOT,bed.getValue(BlockStateProperties.BED_PART));
			assertTrue(at(a,9,b).isAir());
		}
	}

	@Test void orchardDoorsStaircasesAndChambers() {
		for (int z=-10;z<=35;z++) walk(0,0,z);
		for (int x=-27;x<0;x++) walk(x,0,-5);
		for (int x=1;x<=5;x++) {
			walk(-x,0,13);
			walk(x,0,16);
		}
		threshold(0,-13,Direction.NORTH,2);
		for (int z=-16;z>=-19;z--) walk(0,1,z);
		for (int x=-7;x<=0;x++) walk(x,1,-19);
		loft(-7,-20,Direction.NORTH);
		loft(-6,-20,Direction.NORTH);
		room(0,-29,25,13,-25,Direction.NORTH);
		assertTrue(at(12,11,-13).is(Blocks.GOLD_BLOCK));
		assertTrue(at(11,11,-13).is(Blocks.GLASS));
		assertTrue(at(13,11,-13).is(Blocks.GLASS));

		threshold(-9,13,Direction.WEST,3);
		for (int z=9;z<=13;z++) walk(-11,1,z);
		loft(-12,9,Direction.WEST);
		room(-21,14,20,-20,12,Direction.WEST);
		assertTrue(at(-17,2,23).is(Blocks.LOOM));

		threshold(9,16,Direction.EAST,3);
		for (int z=13;z<=16;z++) walk(11,1,z);
		loft(12,13,Direction.EAST);
		room(22,19,21,20,17,Direction.EAST);
		assertTrue(at(17,3,7).is(Blocks.SMOKER));
		assertTrue(at(12,3,6).is(Blocks.CAKE));
	}
}
