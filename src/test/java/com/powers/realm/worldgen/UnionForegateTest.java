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

class UnionForegateTest {
	private static Map<BlockPos,BlockState> court;

	@BeforeAll static void assemble() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		court=draw(-32,192);
	}

	private static Map<BlockPos,BlockState> draw(int start,int north) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=start;i<=30;i+=16) for (int j=north;j<=233;j+=16) {
			int left=i,top=j;
			UnionForegate.paint(new KingdomCanvas(1,i,j,(x,y,z,s)->{
				if (((x-left|z-top)>>>4)!=0) fail("Chunk spill");
				if (Math.abs(x)<17 || Math.abs(x)>30 || z<202 || z>233)
					fail("Touched a road, tree or adjacent field at "+new BlockPos(x,y,z));
				out.put(new BlockPos(x,y,z),s);
			}));
		}
		return out;
	}

	private static BlockState at(int x,int y,int z) {
		return court.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private static void walk(int x,int y,int z) {
		assertTrue(at(x,y,z).isSolidRender(),()->"No floor at "+new BlockPos(x,y,z));
		for (int h=1;h<=2;h++) if (!at(x,y+h,z).isAir()) fail("Blocked at "+new BlockPos(x,y+h,z));
	}

	@Test void foundationsClearOldCropsAndNewCutsMatch() {
		assertEquals(court,draw(-42,201));
		for (var p:court.keySet()) {
			if (p.getY()!=0) continue;
			int top=UnionCity.height(p.getX(),p.getZ(),Math.hypot(p.getX(),p.getZ()));
			assertTrue(court.containsKey(p.atY(top+1)),()->"Crop not cleared at "+p);
		}
	}

	@Test void walkInFromRoadAndClimbToWatchWindow() {
		for (int x=-17;x>=-23;x--) walk(x,0,210);
		for (int z=210;z<=218;z++) walk(-23,0,z);
		walk(-24,0,212);
		for (int y=1;y<=6;y++) {
			var rung=at(-25,y,212);
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(Direction.EAST,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(-26,y,212).isSolidRender());
		}
		walk(-24,6,212);
		walk(-24,6,211);
		for (int x=-24;x<=-20;x++) walk(x,6,210);
		assertTrue(at(-22,1,209).is(Blocks.CARTOGRAPHY_TABLE));
	}

	@Test void bothStallsAndTheLoadedWagonRestOnClearedEarth() {
		for (int z:new int[]{212,216}) for (int x=17;x<=24;x++) walk(x,0,z);
		for (int x:new int[]{20,24}) for (int z:new int[]{223,227}) {
			assertTrue(at(x,0,z).isSolidRender());
			assertTrue(at(x,1,z).is(Blocks.SPRUCE_WOOD));
			assertEquals(Direction.Axis.X,at(x,2,z).getValue(BlockStateProperties.AXIS));
		}
		assertTrue(at(22,3,226).is(Blocks.BARREL));
		assertTrue(at(26,1,218).is(Blocks.WATER_CAULDRON));
	}
}
