package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RuinCanvasTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void allDistrictsHaveContinuousWalkableRoutesAndStableChunkSeams() {
		for (var realm : RealmAtlas.values()) {
			int[] first = paint(realm, 0, 0);
			for (int f = 1; f < 16; f++) {
				int[] shifted = paint(realm, f, (f * 7) % 16);
				int mismatch = Arrays.mismatch(first, shifted);
				if (mismatch >= 0) fail(realm + " seam x=" + (mismatch/257-128) + " z=" + (mismatch%257-128));
			}
		}
	}

	private int[] paint(RealmAtlas realm, int dx, int dz) {
		var materials = new HashSet<Block>();
		var hashes = new int[257*257];
		int count = 0, peak = 0;
		int[] cells = new int[256*304];
		for (int x = 144 - dx; x <= 408; x += 16) for (int z = -400 - dz; z <= -136; z += 16) {
			if (!BellwakeRoad.intersects(x,z)) continue;
			Arrays.fill(cells, 0);
			int left = x, back = z;
			RealmLandscape.Painter sink = (a,y,b,state) -> {
				if (Math.abs(a-BellwakeRoad.X)>128 || Math.abs(b-BellwakeRoad.Z)>128) return;
				if (a < left || a >= left+16 || b < back || b >= back+16 || y < 48 || y >= 352) fail("Chunk escaped");
				if (state.hasBlockEntity()) fail("Unsupported block entity " + state);
				cells[((a-left)*16+b-back)*304+y-48] = state.isAir() ? 0 : Block.getId(state);
				if (y > 64 && !state.isAir()) materials.add(state.getBlock());
			};
			var landscape = new RealmLandscape(realm,x,z,sink,Blocks.SEA_LANTERN);
			if (realm == RealmAtlas.BETWEEN) landscape.paint();
			else SovereignCourt.paint(landscape, Blocks.COAL_BLOCK.defaultBlockState());
			for (int col = 0; col < 256; col++) {
				int u = left + col/16 - BellwakeRoad.X, v = back + col%16 - BellwakeRoad.Z;
				if (Math.abs(u)>128 || Math.abs(v)>128) continue;
				int pos = col*304;
				if ((Math.abs(u)<=1 && v>=-68) || (Math.abs(v)<=1 && Math.abs(u)<=68)) {
					if (cells[pos+16]==0 || cells[pos+17]!=0 || cells[pos+18]!=0) fail("Blocked "+realm+" "+u+","+v+" "+ Block.stateById(cells[pos+17])+" "+ Block.stateById(cells[pos+18]));
				}
				if ((Math.abs(u) == 68 && v == 0) || u == 0 && v == -68)
					assertTrue(cells[pos + 16] == Block.getId(BellwakeRoad.plate(realm).defaultBlockState()));
				int hash = 1;
				for (int i = 16; i < 304; i++) {
					int value = cells[pos+i];
					if (value != 0 && i>16) { count++; peak=Math.max(peak,i-16); }
					hash = 31*hash+value;
				}
				hashes[(u+128)*257+v+128] = hash;
			}
		}
		System.out.println(realm+" above ground="+count+" materials="+materials.size()+" height="+peak);
		assertTrue(count>15000 && materials.size()>=12 && peak>85);
		return hashes;
	}
}
