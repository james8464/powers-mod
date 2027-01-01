package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionCommonsTest {
	private static Map<BlockPos,BlockState> blocks;

	@BeforeAll static void assemble() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		blocks=draw(-80,96);
	}

	private static Map<BlockPos,BlockState> draw(int west,int north) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int i=west;i<=70;i+=16) for (int j=north;j<=137;j+=16) {
			int left=i,top=j;
			UnionCommons.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				if (((x-left|z-top)>>>4)!=0) fail("Chunk spill at "+new BlockPos(x,y,z));
				boolean mill=x>=-75 && x<=-16 && z>=104;
				boolean press=x>=37 && x<=70 && z>=115;
				boolean lane=x>=-15 && x<=-7 && z>=115 && z<=117 && y==0;
				if ((!mill && !press && !lane) || y<0 || z>137 || x*x+z*z>=138*138)
					fail("Left commons at "+new BlockPos(x,y,z));
				map.put(new BlockPos(x,y,z),state);
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		return blocks.getOrDefault(new BlockPos(x,y,z),(y==0 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState());
	}

	private static void walk(int x,int y,int z) {
		assertTrue(at(x,y,z).isSolidRender(),()->"Unsupported at "+new BlockPos(x,y,z));
		for (int h=1;h<=3;h++) if (!at(x,y+h,z).isAir()) fail("Blocked at "+new BlockPos(x,y+h,z));
	}

	@Test void separateChunkCutsPreserveTheAxleAndAllFourSails() {
		assertEquals(blocks,draw(-75,101));
		for (int z=106;z<=117;z++) assertTrue(at(-47,22,z).isSolidRender(),"Shaft at "+z);
		for (int q=0;q<4;q++) {
			int dx=7,dy=14;
			for (int n=0;n<q;n++) {
				int t=dx;
				dx=-dy;
				dy=t;
			}
			assertTrue(at(-47-dx,22+dy,106).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		}
		assertTrue(blocks.values().stream().filter(s->s.is(Blocks.WOOL.white())).count()>=60);
	}

	@Test void grainRoadClearsTheCartAndContinuesToEachMillFloor() {
		for (int x=-7;x>=-32;x--) walk(x,0,x>=-18 ? 116 : x>=-26 ? 115 : 114);
		for (int z=114;z>=110;z--) walk(-37,0,z);
		for (int x=-32;x>=-37;x--) walk(x,0,114);
		for (int x=-37;x>=-47;x--) walk(x,0,109);
		for (int z=108;z<=115;z++) walk(-47,0,z);
		walk(-46,0,115);
		for (int z=115;z<=118;z++) walk(-45,0,z);
		for (int y=1;y<=19;y++) {
			assertTrue(at(-45,y,119).is(Blocks.LADDER));
			assertEquals(Direction.NORTH,at(-45,y,119).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(-45,y,120).isSolidRender());
		}
		for (int y:new int[]{7,14,19}) walk(-45,y,118);
		for (int z=110;z<=115;z++) walk(-47,7,z);
		walk(-46,7,115);
		for (int z=115;z<=118;z++) walk(-45,7,z);
		assertTrue(at(-47,1,116).is(Blocks.BARREL));
		assertTrue(at(-36,1,117).is(Blocks.GRINDSTONE));
	}

	@Test void gardenPressAndSixMoistFields() {
		for (int x=37;x<=45;x++) walk(x,0,123);
		walk(45,0,122);
		for (int x=45;x<=51;x++) walk(x,0,121);
		assertTrue(at(52,1,121).is(Blocks.WATER_CAULDRON));
		int springs=0, crops=0, pods=0;
		for (var e:blocks.entrySet()) {
			var pos=e.getKey();
			var state=e.getValue();
			int x=pos.getX(), z=pos.getZ();
			if (state.is(Blocks.WATER)) {
				springs++;
				assertTrue(blocks.get(pos.above()).is(Blocks.SPRUCE_SLAB));
				for (var d:new Direction[]{Direction.EAST,Direction.WEST,Direction.NORTH,Direction.SOUTH})
					assertTrue(blocks.get(pos.relative(d)).is(Blocks.FARMLAND));
			} else if (state.is(Blocks.FARMLAND)) {
				crops++;
				assertEquals(7,state.getValue(BlockStateProperties.MOISTURE));
				var crop=at(x,1,z);
				assertTrue(crop.is(Blocks.WHEAT) || crop.is(Blocks.CARROTS) || crop.is(Blocks.BEETROOTS),
						()->"Overwritten crop at "+pos+" by "+crop);
				boolean wet=false;
				for (int a=-4;a<=4 && !wet;a++) for (int b=-4;b<=4;b++)
					if (at(x+a,0,z+b).is(Blocks.WATER)) wet=true;
				assertTrue(wet);
			} else if (state.is(Blocks.COCOA)) {
				pods++;
				assertTrue(blocks.get(pos.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING))).is(Blocks.JUNGLE_LOG));
			}
		}
		assertEquals(6,springs);
		assertTrue(crops>=400);
		assertEquals(15,pods);
	}
}
