package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnionCityTest {
	@BeforeAll static void prepare() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test void aCartCanTravelFromTheLandingToThePalaceDoors() {
		var paving=new HashMap<BlockPos,BlockState>();
		var origin=UnionCity.CENTRE;
		for (int i=-16;i<=0;i+=16) for (int j=-32;j<=224;j+=16) {
			int a=origin.getX()+i,b=origin.getZ()+j;
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,s)->{
				if ((x-a|z-b)>>>4!=0) throw new AssertionError("Chunk overrun at "+x+", "+z);
				if (Math.abs(x-origin.getX())<=3 && y>=84 && y<=88)
					paving.put(new BlockPos(x,y,z),s);
			},Blocks.SEA_LANTERN).paint();
		}
		assertTrue(paving.get(UnionCity.LANDING).is(Blocks.LODESTONE));
		for (int x=-3;x<=3;x++) for (int z=-25;z<=224;z++) {
			var pos=origin.offset(x,0,z);
			var floor=paving.get(pos);
			assertTrue(floor!=null && floor.isSolidRender(),()->"Broken road at "+pos);
			for (int y=1;y<=4;y++) {
				var space=pos.above(y);
				assertTrue(!paving.containsKey(space) || paving.get(space).isAir(),()->"Obstacle at "+space);
			}
		}
	}

	@Test void noSheerFacesAcrossTheCartTrackOrTheFieldMargins() {
		for (int x=-110;x<=110;x++) for (int z=177;z<=340;z++) {
			int floor=UnionCity.height(x,z,Math.hypot(x,z));
			int dz=Math.abs(floor-UnionCity.height(x,z+1,Math.hypot(x,z+1)));
			int dx=Math.abs(floor-UnionCity.height(x+1,z,Math.hypot(x+1,z)));
			if (Math.max(dx,dz)>2) throw new AssertionError("Sheer bank at "+x+", "+z);
		}
	}

	@Test void theNorthRidgeIsUnbrokenAndTheWoodIgnoresChunkCuts() {
		for (int z=-331;z<=-260;z++) for (int x=-11;x<=11;x++)
			assertTrue(UnionCity.height(x,z,Math.hypot(x,z))>16);
		var grove=grove(0);
		assertTrue(grove.size()>4000);
		assertEquals(grove,grove(-7));
	}

	private static Map<BlockPos,BlockState> grove(int shift) {
		var trees=new HashMap<BlockPos,BlockState>();
		for (int a=-112+shift;a<112;a+=16) for (int b=-240+shift;b< -176;b+=16)
			UnionWoods.paint(new KingdomCanvas(1,a,b,(x,y,z,s)->{
				if (x>=-112 && x<112 && z>=-240 && z< -176) trees.put(new BlockPos(x,y,z),s);
			}));
		return trees;
	}
}
