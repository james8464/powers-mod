package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SovereignCourtTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void formerSettlementsAndUnvisitedPlainsContainOnlyTheDormantFloor() {
		for (var realm : new RealmAtlas[]{RealmAtlas.DARK, RealmAtlas.LIGHT}) {
			for (var d : realm.districts()) {
				plain(realm, d.x(), d.z());
				plain(realm, d.gateX(), d.gateZ());
			}
			for (int x : new int[]{-1456,0,704,1440}) {
				for (int z : new int[]{-960,0,528,1024}) plain(realm,x,z);
			}
		}
	}

	@Test
	void bothLightsRemainVisibleBeyondTheEarlierButtresses() {
		for (int centre : new int[]{57,117,-57,-117}) {
			int face=SovereignCourt.Z-229;
			int x=SovereignCourt.X+centre;
			var seen=new java.util.HashMap<net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block>();
			SovereignCourt.paint(new RealmLandscape(RealmAtlas.DARK,x-8,face-10,
					(a,h,b,state) -> {
						if (h==79 && !state.isAir()) seen.put(new net.minecraft.core.BlockPos(a,h,b),state.getBlock());
					},Blocks.SEA_LANTERN),Blocks.COAL_BLOCK.defaultBlockState());
			for(int offset : new int[]{-4,4}) {
				for (int depth=6;depth<=9;depth++) {
					assertTrue(!seen.containsKey(new net.minecraft.core.BlockPos(x+offset,79,face-depth)));
				}
				assertSame(Blocks.STAINED_GLASS.orange(),seen.get(new net.minecraft.core.BlockPos(x+offset,79,face-3)));
			}
		}
	}

	private void plain(RealmAtlas realm,int x,int z) {
		var floor = Blocks.COAL_BLOCK.defaultBlockState();
		var count = new int[256];
		var scene = new RealmLandscape(realm,x,z,(a,h,b,state) -> {
			assertTrue(a>=x && a<x+16 && b>=z && b<z+16);
			assertSame(floor,state);
			int i=(a-x)*16+b-z;
			assertEquals(53+count[i]++,h);
		},Blocks.SEA_LANTERN);
		SovereignCourt.paint(scene,floor);
		for (int height : count) assertEquals(12,height);
	}
}
