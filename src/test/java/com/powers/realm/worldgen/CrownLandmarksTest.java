package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.BitSet;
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
		int[][] wingStations={{39,48},{-42,33},{-61,32},{-63,55},{-47,44},{45,52},{55,55}};
		int[][] doors={{42,46,52},{-35,44,63},{-61,35,70},{-57,55,75},{-39,59,70},{53,55,76},{51,54,76}};
		Block[] trades={Blocks.SMITHING_TABLE,Blocks.SMITHING_TABLE,Blocks.NOTE_BLOCK,Blocks.COMPOSTER,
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
						+position(mismatch));
			}
			int[] skyline = new int[WIDTH];
			int volume = 0;
			for (int i = AREA; i < blocks.length; i++) {
				if (blocks[i] == null) continue;
				skyline[i % WIDTH] = i / AREA;
				volume++;
			}
			assertTrue(volume > 40_000, name);
			checkSupports(blocks,volume,name);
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
			int wing=at(wingStations[index][0],wingStations[index][1]);
			assertNotNull(blocks[wing+AREA], name+" wing");
			assertTrue(blocks[wing+AREA].is(trades[index]), name+" trade in wing");
			assertTrue(reachable(blocks, wing), name+" walk to wing");
			int[] door=doors[index];
			for (int x=door[0]-1;x<=door[0]+1;x++) for (int z=door[1];z<=door[2];z++) {
				int tile=at(x,z);
				assertNotNull(blocks[tile],name+" footway "+x+","+z);
				for (int h=1;h<=3;h++) assertNull(blocks[tile+AREA*h],name+" door "+x+","+h+","+z);
			}
			switch (index) {
				case 0 -> {
					checkLadder(blocks,46,40,1,11);
					for(int u:new int[]{-10,10}) checkLadder(blocks,u,26,1,30);
				}
				case 2 -> {
					for(int u:new int[]{-69,-53}) checkLadder(blocks,u,59,1,10);
				}
				case 3 -> {
					checkLadder(blocks,-60,48,1,12);
					checkLadder(blocks,-51,57,13,57);
				}
				case 5 -> checkLadder(blocks,46,45,1,15);
				case 6 -> {
					for(int u:new int[]{-13,13}) checkLadder(blocks,u,43,1,10);
					checkLadder(blocks,45,50,1,13);
					checkLadder(blocks,55,57,14,23);
					checkLadder(blocks,49,54,24,33);
				}
			}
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

	@Test
	void palacePathsRemainOpenAfterPlantingAcrossEveryGardenSeam() {
		int[] doors={42,-35,-61,-57,-39,53,51};
		for (int k=0;k<7;k++) {
			BlockState[] plan=garden(k,0);
			for (int shift=1;shift<16;shift++) {
				int diff=Arrays.mismatch(plan,garden(k,shift));
				assertEquals(-1,diff,"garden seam at "+k+" shift "+shift);
			}
			for (int s:new int[]{-1,1}) {
				int previous=0,crest=0;
				for(int i=11;i<=44;i++) {
					int z=79+Math.min(3,Math.min(i-11,44-i)/4);
					int p=gardenTile(i*s,0,z);
					// Spans cross open air and water. Locate the actual tread, not the bank.
					int y=6;
					while(y>0 && (plan[p+y]==null || plan[p+y].getBlock() instanceof net.minecraft.world.level.block.LeavesBlock)) y--;
					assertNotNull(plan[p+y],"floor in kingdom "+k);
					assertTrue(Math.abs(y-previous)<=1,"step height in kingdom "+k);
					if(y>previous) assertTrue(plan[p+y].getBlock() instanceof StairBlock);
					for (int w=-1;w<=1;w++) {
						for (int h=1;h<=3;h++) assertNull(plan[gardenTile(i*s,y+h,z+w)],"garden headroom");
					}
					previous=y;
					crest=Math.max(crest,y);
				}
				assertTrue(crest>=3);
				assertEquals(0,previous);
			}
			if (k==2 || k==3 || k==5 || k==6) {
				for(int z=67;z<=85;z++) for(int x=doors[k]-1;x<=doors[k]+1;x++) {
					assertNotNull(plan[gardenTile(x,0,z)]);
					for (int h=1;h<=3;h++) assertNull(plan[gardenTile(x,h,z)],"planted doorway "+k);
				}
			}
		}
	}

	// The surrounding ground is supplied separately. Above it every beam, branch and
	// fixture should have a six-face connection back to one of the ground-floor blocks.
	private static void checkSupports(BlockState[] blocks,int volume,String name) {
		BitSet visited=new BitSet(blocks.length);
		int[] queue=new int[volume],steps={1,-1,WIDTH,-WIDTH,AREA,-AREA};
		int end=0;
		for(int i=AREA;i<2*AREA;i++) if(blocks[i]!=null) {
			visited.set(i);
			queue[end++]=i;
		}
		for(int n=0;n<end;n++) {
			int i=queue[n];
			if(blocks[i].is(Blocks.LANTERN)) {
				int support=i+(blocks[i].getValue(BlockStateProperties.HANGING)?AREA:-AREA);
				if(support>=blocks.length || blocks[support]==null)
					fail(name+" unsupported lantern at "+position(i));
			}
			for(int d:steps) {
				int next=i+d;
				if(next<AREA || next>=blocks.length || blocks[next]==null || visited.get(next))continue;
				if(Math.abs(i/AREA-next/AREA)==1 && Math.abs(d)!=AREA)continue;
				if(Math.abs(next%WIDTH-i%WIDTH)>1)continue;
				visited.set(next);
				queue[end++]=next;
			}
		}
		if(end==volume)return;
		for(int i=AREA;i<blocks.length;i++) if(blocks[i]!=null && !visited.get(i)) {
			fail(name+" suspended "+blocks[i].getBlock()+" at "+position(i));
		}
	}

	private static String position(int i) {
		return (i%WIDTH-85)+","+(i/AREA)+","+(i%AREA/WIDTH-78);
	}

	private static int gardenTile(int x,int y,int z) {
		return ((x+85)*24+z-62)*14+y;
	}

	private static BlockState[] garden(int k,int shift) {
		var plan=new BlockState[171*24*14];
		for (int x=-85-shift;x<=85;x+=16) for (int z=62-shift*7%16;z<=85;z+=16) {
			var c=new KingdomCanvas(k,x,z,(u,h,v,b)->{
				if (u>=-85 && u<=85 && v>=62 && v<=85 && h>=0 && h<14) plan[gardenTile(u,h,v)]=b.isAir()?null:b;
			});
			CrownLandmarks.paint(c);
			KingdomGardens.plant(c);
		}
		return plan;
	}

	private static void checkLadder(BlockState[] blocks,int x,int z,int first,int top) {
		for (int y=first;y<=top;y++) {
			var rung=blocks[at(x,z)+y*AREA];
			assertTrue(rung!=null && rung.is(Blocks.LADDER),"ladder "+x+","+y+","+z);
			assertNotNull(blocks[at(x,z-1)+y*AREA],"missing ladder support");
		}
		for (int y=top+1;y<=top+3;y++) assertNull(blocks[at(x,z)+y*AREA],"blocked landing at "+x+","+y+","+z);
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
