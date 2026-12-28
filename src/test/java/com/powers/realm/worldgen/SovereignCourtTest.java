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
