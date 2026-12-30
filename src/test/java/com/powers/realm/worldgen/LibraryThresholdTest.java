package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class LibraryThresholdTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> relief(int left,int back) {
		var blocks=new HashMap<BlockPos,BlockState>();
		var sentry=new HashMap<BlockPos,BlockState>();
		for (int x=left;x<=36;x+=16) for (int z=back;z<=88;z+=16) {
			int u=x,v=z;
			LibrarySentry.paint(new KingdomCanvas(2,x,z,(a,y,b,state)->sentry.put(new BlockPos(a,y,b),state)));
			LibraryThreshold.paint(new KingdomCanvas(2,x,z,(a,y,b,state)->{
				if (a<u || a>=u+16 || b<v || b>=v+16) fail("Crossed chunk border");
				if (Math.abs(a)>36 || b<41 || b>88 || y< -25) fail("Outside exterior plot");
				if (Math.abs(a)<=4 && b<=54 && y<=8) fail("Blocked the doors");
				if (b>=55 && y<=-18 && Math.abs(a)>=12) fail("Blocked the bindery");
				blocks.put(new BlockPos(a,y,b),state);
			}));
		}
		assertTrue(Collections.disjoint(blocks.keySet(),sentry.keySet()),"Covered the porter, seal or old window");
		return blocks;
	}

	@Test
	void neitherEyebrowNorTerraceBreaksAtAChunkBorder() {
		var art=relief(-40,27);
		assertEquals(art,relief(-42,29));
		assertTrue(art.get(new BlockPos(-6,7,45)).is(Blocks.BIRCH_SLAB));
		assertTrue(art.get(new BlockPos(6,7,44)).is(Blocks.STRIPPED_BIRCH_LOG));
		assertTrue(art.get(new BlockPos(0,10,45)).is(Blocks.CHISELED_QUARTZ_BLOCK));
		assertTrue(art.get(new BlockPos(-30,-3,55)).is(Blocks.CHISELED_QUARTZ_BLOCK));
		assertTrue(art.get(new BlockPos(-1,-8,66)).is(Blocks.CUT_COPPER.waxed().exposed()));
		assertTrue(art.get(new BlockPos(1,-16,78)).is(Blocks.CUT_COPPER.waxed().exposed()));
	}
}
