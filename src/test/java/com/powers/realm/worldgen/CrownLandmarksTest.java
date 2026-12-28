package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CrownLandmarksTest {
	private static final int WIDTH = 171, DEPTH = 155, AREA = WIDTH*DEPTH;
	private static final int[][] STATIONS = {
			{-18,-6}, {22,11}, {70,5}, {18,-16}, {24,-18}, {32,-16}, {20,-10}
	};

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void everyCapitalHasItsOwnSkylineAndWalkableThroneAndWorkshop() {
		var shapes = new HashSet<Integer>();
		int[][] hallStations={{6,5},{-9,-22},{9,-18},{9,-23},{8,-12},{9,-7},{9,-20}};
		Block[] tools={Blocks.SMOKER,Blocks.CRAFTING_TABLE,Blocks.NOTE_BLOCK,Blocks.COMPOSTER,
				Blocks.CARTOGRAPHY_TABLE,Blocks.CARTOGRAPHY_TABLE,Blocks.LOOM};
		BlockState[] blocks = new BlockState[137*AREA];
		BlockState[] shifted = new BlockState[blocks.length];
		for (int index = 0; index < 7; index++) {
			Arrays.fill(blocks, null);
			var materials = new HashSet<Block>();
			for (int x = -96; x <= 80; x += 16) {
				for (int z = -80; z <= 64; z += 16) paint(index, x, z, blocks, materials);
			}
			String name = "capital " + index;
			// Sweep both axes across every possible chunk boundary, including the original
			// eight-block shift. The angled step catches seams on one side of the towers.
			for (int offset=1; offset<16; offset++) {
				Arrays.fill(shifted, null);
				for (int x=-96-offset; x<=85; x+=16) {
					for (int z=-80-(offset*7)%16; z<=76; z+=16) paint(index,x,z,shifted,materials);
				}
				int mismatch=Arrays.mismatch(blocks,shifted);
				if (mismatch>=0) fail(name+" offset "+offset+" seam at "
						+(mismatch%WIDTH-85)+","+(mismatch/AREA)+","+(mismatch%AREA/WIDTH-78));
			}
			int[] skyline = new int[WIDTH];
			int volume = 0;
			for (int i = AREA; i < blocks.length; i++) {
				if (blocks[i] == null) continue;
				skyline[i % WIDTH] = i / AREA;
				volume++;
			}
			assertTrue(volume > 40_000, name);
			assertTrue(materials.size() >= 13, name);
			assertTrue(Arrays.stream(skyline).max().orElseThrow() >= 105, name);
			assertTrue(Arrays.stream(skyline).filter(h -> h >= 4).count() >= 125, name);
			assertTrue(shapes.add(Arrays.hashCode(skyline)), name);
			for (int z = 76; z >= -34; z--) {
				int height = Math.clamp(-26-z, 0, 3);
				for (int x = -2; x <= 2; x++) {
					int pos = at(x, z) + height*AREA;
					var floor = blocks[pos];
					assertNotNull(floor, name);
					if (z <= -27 && z >= -29) assertEquals(Direction.NORTH, floor.getValue(StairBlock.FACING), name);
					for (int h = 1; h <= 3; h++) assertNull(blocks[pos+h*AREA], name + " aisle " + x + "," + z);
				}
			}
			assertTrue(blocks[at(0, -36)+4*AREA].is(Blocks.DARK_OAK_STAIRS), name);
			int desk = at(STATIONS[index][0], STATIONS[index][1]);
			assertTrue(Set.of(Blocks.CARTOGRAPHY_TABLE, Blocks.CRAFTING_TABLE, Blocks.FLETCHING_TABLE)
					.contains(blocks[desk+AREA].getBlock()), name);
			assertTrue(reachable(blocks, desk), name);
			int bench=at(hallStations[index][0],hallStations[index][1]);
			assertNotNull(blocks[bench+AREA], name);
			assertTrue(blocks[bench+AREA].is(tools[index]), name+" inner workbench");
			assertTrue(reachable(blocks, bench), name+" walk to inner workbench");
			if (index==1) {
				// The Coppercross ladder reaches the greenhouse, then 21 steps lead to the north roof.
				for (int z=42;z>=-47;z--) {
					int step=Math.clamp(-15-z,0,21);
					int foot=at(65,z)+(29+step)*AREA;
					assertNotNull(blocks[foot],"missing gallery at "+z);
					if (z<=-16 && z>=-36) assertEquals(Direction.NORTH,blocks[foot].getValue(StairBlock.FACING));
					for (int i=1;i<=3;i++) assertNull(blocks[foot+i*AREA],"gallery headroom at "+z);
				}
			}
			if (index==0) {
				for (int y=1;y<=36;y++) {
					var rung=blocks[at(-62,43)+y*AREA];
					assertTrue(rung!=null && rung.is(Blocks.LADDER),"western hoarding ladder at "+y);
				}
				for (int y=37;y<=39;y++) assertNull(blocks[at(-62,43)+y*AREA],"western ladder exit");
				for (int x = -36; x <= -20; x += 8) {
					assertTrue(blocks[at(x,42)+3*AREA].is(Blocks.TARGET));
					for (int z = 43; z < 59; z++) assertNull(blocks[at(x,z)+3*AREA], "archery lane");
				}
				assertTrue(reachable(blocks, at(24,50)), "armourer's counter");
				assertTrue(reachable(blocks, at(-17,60)), "archery station");
			}
		}
	}

	private static int at(int x, int z) {
		return (z+78)*WIDTH + x+85;
	}

	private static void paint(int index, int west, int north, BlockState[] blocks, Set<Block> materials) {
		CrownLandmarks.paint(new KingdomCanvas(index, west, north, (x,y,z,state) -> {
			if (x < west || x > west+15 || z < north || z > north+15 || x < -85 || x > 85
					|| z < -78 || z > 76 || y < 0 || y > 136) {
				fail("Capital " + index + " escaped its bounds at " + x + "," + y + "," + z);
			}
			materials.add(state.getBlock());
			blocks[at(x,z)+AREA*y] = state.isAir() ? null : state;
		}));
	}

	// A two-block visitor can walk from the city gate to a workbench without opening or breaking blocks.
	private static boolean reachable(BlockState[] blocks, int desk) {
		boolean[] visited = new boolean[AREA];
		var queue = new ArrayDeque<Integer>();
		queue.add(at(0,76));
		int[] steps = {1, -1, WIDTH, -WIDTH};
		while (!queue.isEmpty()) {
			int here = queue.removeFirst();
			for (int step : steps) {
				int next = here + step;
				if (next < 0 || next >= AREA || Math.abs(here%WIDTH-next%WIDTH)>1 || visited[next]) continue;
				if (next == desk) return true;
				visited[next] = true;
				if (blocks[next+AREA] == null && blocks[next+2*AREA] == null) queue.add(next);
			}
		}
		return false;
	}
}
