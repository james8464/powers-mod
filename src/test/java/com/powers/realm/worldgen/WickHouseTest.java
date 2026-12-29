package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WickHouseTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos FLOOR = new BlockPos(-21,74,-4536);
	private final Map<BlockPos,BlockState> blocks = new HashMap<>();

	private void chunk(int x,int z) {
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state) -> {
			if (a<x || b<z || a>=x+16 || b>=z+16) fail("House escaped its chunk");
			if (y<70 || y>89) return;
			var pos=new BlockPos(a,y,b);
			if (state.isAir()) blocks.remove(pos);
			else blocks.put(pos,state);
		},Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos pos) {
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos floor) {
		assertTrue(at(floor.above()).isAir() && at(floor.above(2)).isAir(),"Obstruction above "+floor);
	}

	private void landing(BlockPos floor) {
		assertTrue(at(floor).isSolidRender(),"Missing floor at "+floor);
		clear(floor);
	}

	private void stair(BlockPos pos) {
		var tread=at(pos);
		assertTrue(tread.getBlock() instanceof StairBlock && tread.getValue(StairBlock.FACING)==Direction.NORTH
				&& tread.getValue(StairBlock.HALF)==Half.BOTTOM,"Bad northbound step at "+pos);
		clear(pos);
	}

	@Test
	void walkThroughTheFrontDoorToTheChartAndUpBothStairLanes() {
		for (int x=-32;x<=-16;x+=16) for (int z=-4544;z<=-4528;z+=16) chunk(x,z);
		chunk(-32,-4512);
		// Cross a chunk seam on the garden flight and another in the entrance hall.
		int y=-3;
		for (int z=24;z>=10;z--) {
			if (z==22 || z==19 || z==15) stair(FLOOR.offset(0,++y,z));
			else landing(FLOOR.offset(0,y,z));
		}
		var sill=FLOOR.south(9);
		var door=at(sill.above());
		assertTrue(at(sill).isSolidRender() && door.getBlock() instanceof DoorBlock
				&& door.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER);
		assertEquals(door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(sill.above(2)));
		for (int z=8;z>=0;z--) landing(FLOOR.south(z));
		for (int x=-7;x<0;x++) landing(FLOOR.offset(x,0,4));
		for (int x=-7;x<=-6;x++) {
			for (int i=0;i<9;i++) {
				var step=FLOOR.offset(x,i+1,3-i);
				stair(step);
				// The back of the player still overlaps this step when the next half-rise starts.
				if (i<8) assertTrue(at(step.above(3)).isAir(),"Low beam over "+step);
			}
			landing(FLOOR.offset(x,9,-6));
		}
		for (int x=-3;x<0;x++) landing(FLOOR.offset(x,0,0));
		var chart=new BlockPos(-24,75,-4538);
		landing(chart.south().below());
		assertTrue(at(chart).is(Blocks.CARTOGRAPHY_TABLE) && at(chart.above()).isAir());
		// The table starts in the chunk just east of the first pair of chairs.
		assertTrue(at(FLOOR.offset(4,1,1)).is(Blocks.DARK_OAK_STAIRS) && at(FLOOR.offset(6,2,0)).is(Blocks.CAKE));
		chunk(-32,-4560);
		landing(FLOOR.offset(2,0,-11));
		landing(FLOOR.offset(2,0,-10));
		assertTrue(at(FLOOR.offset(2,1,-9)).is(Blocks.BARREL));
	}

	@Test
	void theBeamHasAFullLandingAndTwoHalfSteps() {
		chunk(-32,-4576);
		chunk(-16,-4576);
		var stone=new BlockPos(ColourKingdom.WICK_X,ColourKingdom.WICK_FLOOR_Y,ColourKingdom.WICK_Z);
		assertTrue(at(stone).is(Blocks.LODESTONE));
		for(int y=1;y<=10;y++) assertTrue(at(stone.above(y)).isAir());
		for(var dir:Direction.Plane.HORIZONTAL) {
			var middle=stone.relative(dir);
			assertTrue(at(middle).is(Blocks.POLISHED_ANDESITE));
			clear(middle);
			var rim=middle.relative(dir);
			assertTrue(at(rim).is(Blocks.POLISHED_ANDESITE_SLAB));
			clear(rim);
		}
	}

	@Test
	void theLampCanBeBrushedAndTheGardenLightHangsFromTheOak() {
		chunk(-80,-4544);
		var lamp=new BlockPos(-73,77,-4542);
		assertTrue(at(lamp).is(Blocks.RED_MUSHROOM_BLOCK) && at(lamp.below()).is(Blocks.END_ROD)
				&& at(lamp.below(2)).is(Blocks.END_ROD));
		landing(lamp.south(2).below(3));
		landing(lamp.south(3).below(3));
		chunk(-32,-4560);
		var light=FLOOR.offset(-3,4,-19);
		assertTrue(at(light).is(Blocks.LANTERN) && at(light).getValue(BlockStateProperties.HANGING));
		assertTrue(at(light.above()).is(Blocks.IRON_CHAIN) && at(light.above(2)).is(Blocks.IRON_CHAIN)
				&& at(light.above(3)).is(Blocks.OAK_WOOD));
	}
}
