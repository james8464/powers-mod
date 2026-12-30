package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class LibraryHeathTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> trees(int shift) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int a=-72-shift;a<=60;a+=16) for (int b=-200-shift;b<=-85;b+=16) {
			int west=a,north=b;
			LibraryAcacias.paint(new KingdomCanvas(2,a,b,(x,y,z,s)->{
				if (((x-west|z-north)>>>4)!=0 || z<=-188 || z>=-85)
					fail("Outside tree plot at "+new BlockPos(x,y,z));
				out.put(new BlockPos(x,y,z),s);
			}));
		}
		return out;
	}

	@Test
	void everyForkReachesTheBankAndTheWindowViewsRemainOpenAcrossChunks() {
		var trees=trees(0);
		assertEquals(trees,trees(7));
		var branches=new HashSet<BlockPos>();
		var queue=new ArrayDeque<BlockPos>();
		int gold=0;
		for (var e:trees.entrySet()) {
			var pos=e.getKey();
			var s=e.getValue();
			int x=pos.getX(),z=pos.getZ();
			if (s.getBlock() instanceof LeavesBlock) {
				assertTrue(s.getValue(LeavesBlock.PERSISTENT));
				if (s.is(Blocks.YELLOW_POPLAR_LEAVES)) gold++;
			} else if (pos.getY()<=LibraryHeath.surface(x,z)) queue.add(pos);
			if (Math.abs(x-GreatLibraryBank.path(-z))<=4 || z<=-152 && Math.abs(x)<=17)
				fail("Over the road at "+pos);
			branches.add(pos);
		}
		assertTrue(gold>2000);
		var sides=Direction.values();
		while (!queue.isEmpty()) {
			var p=queue.removeFirst();
			if (!branches.remove(p)) continue;
			for (var side:sides) if (branches.contains(p.relative(side))) queue.addLast(p.relative(side));
		}
		if (!branches.isEmpty()) fail("Detached limb at "+branches.iterator().next());

		// Sightlines to the red opening, relief, dome and foot of the east rail.
		var targets=new int[][]{{-14,32,-201},{0,48,-202},{0,105,-243},{5,32,-201}};
		for (int n=85;n<=154;n++) {
			int x=GreatLibraryBank.path(n),eye=LibraryHeath.surface(x,-n)+2;
			for (var target:targets) for (int i=1;i<200;i++) {
				double t=i/200.;
				var p=new BlockPos((int)Math.round(x+t*(target[0]-x)),(int)Math.round(eye+t*(target[1]-eye)),
						(int)Math.round(-n+t*(target[2]+n)));
				if (trees.containsKey(p)) fail("Canopy in the view from "+x+", "+(-n)+" at "+p);
			}
		}
	}

	private final Map<BlockPos,BlockState[]> tiles=new HashMap<>();

	private BlockState at(int x,int h,int z) {
		int a=x+8,b=z-3064;
		var tile=tiles.computeIfAbsent(new BlockPos(a&~15,0,b&~15),origin->{
			var cells=new BlockState[256*22];
			new RealmLandscape(RealmAtlas.BETWEEN,origin.getX(),origin.getZ(),(u,y,v,state)->{
				if (y>=62 && y<84) cells[(y-62)*256+(u&15)*16+(v&15)]=state;
			},Blocks.SEA_LANTERN).paint();
			return cells;
		});
		var state=tile[(h+2)*256+(a&15)*16+(b&15)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	@Test
	void theDunesHoldTheCactiAndStoneSupportsTheCartTrack() {
		int[][] crests={{-39,7,-102,2},{-45,12,-114,3},{-34,11,-123,2},{-31,11,-126,1},
				{-14,4,-101,2},{-8,7,-100,1}};
		for (var a:crests) {
			int x=a[0],h=a[1],z=a[2];
			assertTrue(at(x,h,z).is(Blocks.SAND) || at(x,h,z).is(Blocks.RED_SAND));
			assertTrue(at(x,h-1,z).is(Blocks.SANDSTONE) || at(x,h-1,z).is(Blocks.RED_SANDSTONE));
			for (int y=h+1;y<=h+a[3];y++) {
				assertTrue(at(x,y,z).is(Blocks.CACTUS));
				for (int s:CrownLandmarks.SIDES) assertTrue(at(x+s,y,z).isAir() && at(x,y,z+s).isAir());
			}
		}
		for (int n=85;n<=144;n++) {
			int x=GreatLibraryBank.path(n);
			int h=n<93?0:n<99?1:n<111?2:n<118?3:n<125?4:5;
			for (int u=x-1;u<=x+1;u++) {
				assertTrue(at(u,h-1,-n).is(n<131?Blocks.GRANITE:Blocks.ANDESITE));
				for (int i=1;i<=3;i++) assertTrue(at(u,h+i,-n).isAir());
			}
		}
	}
}
