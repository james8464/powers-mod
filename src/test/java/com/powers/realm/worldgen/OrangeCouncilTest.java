package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Follow the completed chunks from the existing avenue, through both flights, and out to the grove. */
class OrangeCouncilTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos HALL=new BlockPos(838,89,-4448);
	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> generated=new HashSet<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (generated.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Council escaped its chunk");
				if (y<78 || y>111) return;
				var cell=new BlockPos(a,y,b);
				if (state.isAir()) blocks.remove(cell);
				else blocks.put(cell,state);
			},Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void expect(BlockPos pos,Block block) {
		assertTrue(at(pos).is(block),()->"Expected "+block+" at "+pos+", found "+at(pos));
	}

	private void walk(BlockPos floor) {
		var base=at(floor);
		assertTrue(base.isSolidRender() || base.hasProperty(BlockStateProperties.SLAB_TYPE)
				&& base.getValue(BlockStateProperties.SLAB_TYPE)==SlabType.TOP,()->"Unsafe floor "+base+" at "+floor);
		var feet=at(floor.above());
		assertTrue(feet.isAir() || feet.getBlock() instanceof WoolCarpetBlock,()->"Obstruction "+feet+" at "+floor);
		expect(floor.above(2),Blocks.AIR);
	}

	private void tread(BlockPos step,Direction up) {
		var state=at(step);
		assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==up
				&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Bad "+up+" stair "+state+" at "+step);
		expect(step.above(),Blocks.AIR);
		expect(step.above(2),Blocks.AIR);
		expect(step.relative(up.getOpposite()).above(2),Blocks.AIR);
	}

	@Test
	void orchardCutClimbsFromTheBackLaneToAnUnobstructedViewOfTheHall() {
		int[] x={844,844,844,844,845,845,845,845,844,844,843,843,842,842,841,841,841,841,840,840,839,839,838,838};
		for (int row=0;row<x.length;row++) {
			for (int side=-1;side<=1;side++) {
				var floor=new BlockPos(x[row]+side,78+row/2,-4493+row);
				walkOrClimb(floor,row<22 && (row&1)==1);
			}
		}
		for (int z=-4471;z<=-4464;z++) expect(new BlockPos(838,91,z),Blocks.AIR);
		expect(new BlockPos(838,94,-4477),Blocks.OAK_WOOD);
		expect(new BlockPos(844,89,-4477),Blocks.LANTERN);
		for (int side:new int[]{-3,2}) {
			expect(HALL.offset(side,3,-17),Blocks.LANTERN);
			expect(HALL.offset(side,4,-17),Blocks.IRON_CHAIN);
		}
		expect(HALL.offset(-4,3,-17),Blocks.CUT_COPPER.waxed().exposed());
		expect(HALL.offset(-4,3,-18),Blocks.VINE);
	}

	@Test
	void fromTheWardenToBothForksAndEveryResident() {
		for (int z=-4516;z<=-4470;z++) {
			int y=79+Math.clamp((z+4491)/2,0,10);
			var pos=new BlockPos(814,y,z);
			walkOrClimb(pos,z>=-4490 && z<=-4472 && (z&1)==0);
		}
		for (int x=784;x<=838;x++) walk(new BlockPos(x,89,-4469));
		for (int z=-4468;z<=-4462;z++) walk(new BlockPos(838,89,z));
		for (int z=-4468;z<=-4440;z++) walk(new BlockPos(784,89,z));
		expect(new BlockPos(784,89,-4440),Blocks.LODESTONE);
		for (int[] resident:new int[][]{{839,-4464},{827,-4472},{777,-4445},{792,-4437}}) {
			var floor=new BlockPos(resident[0],89,resident[1]);
			walk(floor);
			expect(floor.above(),Blocks.AIR);
		}
	}

	@Test
	void bothNeighboursCanReachTheStoneAndWaterStaysInTheHollow() {
		var grove=new BlockPos(784,89,-4440);
		for (int x=-7;x<=0;x++) walk(grove.offset(x,0,-5));
		for (int z=-5;z<=3;z++) walk(grove.offset(0,0,z));
		for (int x=0;x<=8;x++) walk(grove.offset(x,0,3));
		for (int y=1;y<=22;y++) expect(grove.above(y),Blocks.AIR);
		for (int[] seat:new int[][]{{-10,-5},{10,3},{4,11},{-10,9}}) {
			var bench=grove.offset(seat[0],1,seat[1]);
			expect(bench,Blocks.OAK_STAIRS);
			expect(bench.above(),Blocks.AIR);
			expect(bench.above(2),Blocks.AIR);
		}
		for (int x=-8;x<=3;x++) for (int z=5;z<=13;z++) {
			var water=grove.offset(x,0,z);
			if (!at(water).is(Blocks.WATER)) continue;
			for (var side:new Direction[]{Direction.EAST,Direction.WEST,Direction.NORTH,Direction.SOUTH}) {
				var state=at(water.relative(side));
				assertTrue(state.is(Blocks.WATER) || state.isSolidRender(),()->"Unsealed bank at "+water);
			}
		}
		expect(grove.offset(-4,-1,7),Blocks.WATER);
		expect(grove.offset(-6,1,8),Blocks.LILY_PAD);
		expect(grove.offset(8,2,-7),Blocks.CAKE);
	}

	@Test
	void shelfLandingAndLoftWaysAreOpen() {
		for (int x=3;x<=6;x++) for (int z=-9;z<=-8;z++) {
			var path=HALL.offset(x,0,z);
			walk(path);
			expect(path.above(),Blocks.AIR);
		}
		for (int z=-10;z<=-6;z++) expect(HALL.offset(0,1,z),Blocks.AIR);
		var shelf=HALL.offset(6,1,-10);
		expect(shelf.west(),Blocks.ENCHANTING_TABLE);
		expect(shelf,Blocks.BOOKSHELF);
		expect(shelf.above(),Blocks.AIR);
		expect(shelf.above(2),Blocks.AIR);
		expect(shelf.east(),Blocks.CRAFTING_TABLE);
		expect(shelf.east(2),Blocks.CHEST);
		expect(shelf.east(2).above(),Blocks.AIR);

		for (int z=-6;z<=10;z++) walk(HALL.offset(0,16,z));
		for (int s:new int[]{-1,1}) {
			for (int x=0;x<=7;x++) walk(HALL.offset(x*s,16,3));
			for (int z=4;z<=6;z++) walk(HALL.offset(6*s,16,z));
			expect(HALL.offset(6*s,17,7),Blocks.BED.orange());
			expect(HALL.offset(6*s,18,7),Blocks.AIR);
		}
	}

	private void walkOrClimb(BlockPos floor,boolean ascent) {
		if (ascent) tread(floor.above(),Direction.SOUTH);
		else walk(floor);
	}

	@Test
	void throughBothDoorsToTheCounterGalleryAndLectern() {
		for (int x=-1;x<=0;x++) {
			var sill=HALL.offset(x,0,-13);
			expect(sill.above(),Blocks.ACACIA_DOOR);
			var lower=at(sill.above());
			assertEquals(DoubleBlockHalf.LOWER,lower.getValue(DoorBlock.HALF));
			assertEquals(lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(sill.above(2)));
			walk(sill.north());
			walk(sill.south());
		}
		for (int z=-12;z<=10;z++) walk(HALL.offset(0,0,z));
		expect(HALL.offset(0,2,11),Blocks.CAKE);
		for (int x=0;x<=9;x++) walk(HALL.offset(x,0,-6));
		walk(HALL.offset(9,0,-5));
		for (int i=0;i<8;i++) tread(HALL.offset(9,1+i,i-4),Direction.SOUTH);
		for (int z=4;z<=9;z++) {
			walk(HALL.offset(9,8,z));
			walk(HALL.offset(-10,8,z));
		}
		for (int x=-10;x<=9;x++) walk(HALL.offset(x,8,9));
		for (int i=0;i<8;i++) tread(HALL.offset(-10,9+i,3-i),Direction.NORTH);
		walk(HALL.offset(-10,16,-5));
		for (int x=-10;x<=0;x++) walk(HALL.offset(x,16,-6));
		expect(new BlockPos(838,106,-4455),Blocks.LECTERN);
	}

	@Test
	void usableLoftInstrumentsAndCupboards() {
		for (int s:new int[]{-1,1}) {
			for (int i=-1;i<=1;i++) {
				for (BlockPos key:new BlockPos[]{HALL.offset(s*13,17,i),HALL.offset(i,17,s*11)}) {
					expect(key,Blocks.NOTE_BLOCK);
					expect(key.above(),Blocks.AIR);
				}
			}
			var left=HALL.offset(s<0?-12:11,17,-9);
			for (BlockPos half:new BlockPos[]{left,left.east()}) {
				expect(half,Blocks.CHEST);
				assertEquals(half.equals(left)?ChestType.LEFT:ChestType.RIGHT,at(half).getValue(BlockStateProperties.CHEST_TYPE));
				expect(half.above(),Blocks.AIR);
			}
		}
	}
}
