package com.powers.realm.worldgen;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.StillwaterHollow.WATER;
import static com.powers.realm.worldgen.StillwaterHollow.ground;
import static com.powers.realm.worldgen.StillwaterWood.OAK_X;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class StillwaterWoodTest {
	@BeforeAll static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static void tile(int a,int b,RealmLandscape.Painter output) {
		int[] heights=new int[18*18];
		for (int i=0;i<heights.length;i++) heights[i]=ground(a-1+i%18,b-1+i/18);
		StillwaterWood.paint(new KingdomCanvas(3,a,b,(x,y,z,state)->{
			if (((x-a|z-b)>>>4)!=0 || StillwaterHollow.reserved(x,z) || x*x+z*z>255*255
					|| y<=heights[19+18*(z-b)+x-a] || y>=WATER+64)
				fail("Outside woodland at "+new BlockPos(x,y,z));
			output.set(x,y,z,state);
		}),heights);
	}

	private static Map<BlockPos,BlockState> point(int offset) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int a=-136-offset;a<=-94;a+=16) for (int b=-32-offset;b<=19;b+=16)
			tile(a,b,(x,y,z,state)->{
				if (Math.abs(x-OAK_X)<=19 && Math.abs(z)<=19) {
					var p=new BlockPos(x,y,z);
					if (out.put(p,state)!=null) fail("Duplicate at "+p);
				}
			});
		return out;
	}

	@Test void lightningSplitIsWalkableAndTheWaterArmGrowsFromTheSameTreeAcrossChunks() {
		var point=point(0);
		assertEquals(point,point(7));
		for (int x=-118;x<=-99;x++) for (int z=0;z<=1;z++) {
			assertEquals(75,ground(x,z));
			for (int y=76;y<=79;y++) assertFalse(point.containsKey(new BlockPos(x,y,z)));
		}
		assertTrue(point.get(new BlockPos(OAK_X,81,-1)).is(Blocks.STRIPPED_OAK_WOOD));
		var tree=new HashSet<BlockPos>();
		int lowLeaves=0;
		for (var e:point.entrySet()) {
			var state=e.getValue();
			var pos=e.getKey();
			if (state.is(Blocks.OAK_LEAVES)) {
				if (ground(pos.getX(),pos.getZ())<WATER && pos.getY()<=WATER+8) lowLeaves++;
			} else if (!state.is(Blocks.OAK_WOOD) && !state.is(Blocks.STRIPPED_OAK_WOOD)) continue;
			tree.add(pos);
		}
		assertTrue(lowLeaves>10);
		assertTrue(tree.size()>2700);
		var queue=new ArrayDeque<BlockPos>();
		queue.add(new BlockPos(OAK_X,76,-1));
		var sides=Direction.values();
		while (!queue.isEmpty()) {
			var pos=queue.removeFirst();
			if (!tree.remove(pos)) continue;
			for (var side:sides) if (tree.contains(pos.relative(side))) queue.add(pos.relative(side));
		}
		if (!tree.isEmpty()) fail("Disconnected from lightning oak at "+tree.iterator().next());
	}

	@Test void sunnyMeadowGivesWayToClosedCanopyAndYellowFlowersOnlyGrowBesideTheSeat() {
		class Census implements RealmLandscape.Painter {
			final boolean[] crowns=new boolean[512*512];
			int yellow,poppies;
			@Override public void set(int x,int y,int z,BlockState state) {
				if (state.is(Blocks.OAK_LEAVES)) {
					assertTrue(state.getValue(LeavesBlock.PERSISTENT));
					crowns[(x+256)*512+z+256]=true;
				} else if (state.is(Blocks.DANDELION)) {
					yellow++;
					assertTrue(x>OAK_X && x<=-99 && Math.abs(z)<=8 && y==76);
				} else if (state.is(Blocks.POPPY)) {
					poppies++;
					assertTrue(x>=12 && x<=119 && z>=82 && z<=167);
				}
				if (x>=36 && x<=84 && z>=92 && z<=155)
					assertFalse(state.is(Blocks.OAK_LEAVES) || state.is(Blocks.OAK_WOOD));
			}
		}
		var census=new Census();
		for (int a=-264;a<=255;a+=16) for (int b=-256;b<=255;b+=16) tile(a,b,census);
		assertEquals(15,census.yellow);
		assertTrue(census.poppies>120 && census.poppies<400);
		int high=0,shaded=0;
		for (int x=-213;x<=213;x++) for (int z=-213;z<=213;z++) {
			if (x*x+z*z>213*213) continue;
			int y=ground(x,z);
			if (y<80 || y>102) continue;
			high++;
			if (census.crowns[(x+256)*512+z+256]) shaded++;
		}
		assertTrue(shaded>high*.74);
	}
}
