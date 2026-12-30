package com.powers.realm.worldgen;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FallenCourtTest {
	private static Map<BlockPos,BlockState> court;

	@BeforeAll static void collect() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		court=scan(-112);
	}

	private static Map<BlockPos,BlockState> scan(int start) {
		var cells=new HashMap<BlockPos,BlockState>();
		var centre=ScarBasin.CENTRE;
		for (int a=start;a<=98;a+=16) for (int b=start;b<=98;b+=16) {
			int x=centre.getX()+a,z=centre.getZ()+b;
			FallenCourt.paint(new RealmLandscape(RealmAtlas.BETWEEN,x,z,(i,h,k,state)->{
				if ((i-x|k-z)>>>4!=0) fail("Ruin left its chunk");
				cells.put(new BlockPos(i,h,k).subtract(centre),state);
			},Blocks.SEA_LANTERN));
		}
		return cells;
	}

	@Test void landingAndExistingWalksAreClear() {
		assertEquals(new BlockPos(-5584,92,-2978),FallenCourt.RETURN);
		assertEquals(Blocks.LODESTONE,court.get(new BlockPos(0,0,78)).getBlock());
		for (int x=-2;x<=2;x++) for (int z=76;z<=80;z++) {
			assertTrue(court.containsKey(new BlockPos(x,0,z)));
			for (int y=1;y<=5;y++) assertFalse(court.containsKey(new BlockPos(x,y,z)));
		}
		court.forEach((pos,state)->{
			int x=pos.getX(),z=pos.getZ(),s=x*x+z*z;
			if (s>36 && s<4900 && (x>=0 && z>=-29 && z<=5 || x<0 && z>10 && Math.abs(.6*x+.8*z)<=14)
					|| x==70 && Math.abs(z)<=1) fail("Overwrote a descent at "+pos);
			if (pos.getY()>0 && (s>=4900 && s<78*78 || x>=66 && z>=30 && z<=39))
				fail("Blocked the ring or lab road at "+pos);
			assertFalse(state.is(Blocks.NETHER_PORTAL));
		});
	}

	@Test void theCompassEndsAtASprintStopAndBothPiersReachTheRock() {
		for (int x=-2;x<=2;x++) {
			for (int z=56;z<76;z++) {
				var floor=new BlockPos(x,0,z);
				assertTrue(court.get(floor).isSolidRender());
				for (int h=1;h<=4;h++) assertFalse(court.containsKey(floor.above(h)));
			}
			assertTrue(court.get(new BlockPos(x,1,55)).is(Blocks.DARK_OAK_FENCE));
		}
		assertTrue(court.get(new BlockPos(0,0,66)).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(court.get(new BlockPos(-4,5,67)).is(Blocks.LANTERN));
		for (var point:new int[][]{{19,-41,-7},{-24,-36,-18}}) {
			int x=point[0],z=point[1],top=point[2],base=ScarBasin.surface(x,z)-92;
			assertTrue(base<top-10);
			for (int h=base;h<=top;h++) assertTrue(court.containsKey(new BlockPos(x,h,z)));
			assertFalse(court.containsKey(new BlockPos(x,top+1,z)));
		}
		for (int d=1;d<=5;d++) for (int i=-1;i<=1;i++) {
			assertTrue(court.containsKey(new BlockPos(-70+d,0,30+i)));
			assertTrue(court.containsKey(new BlockPos(-30+i,0,-70+d)));
			assertTrue(court.containsKey(new BlockPos(31+i,0,-70+d)));
		}
	}

	@Test void sevenDistinctScarsAndOneWhiteKeystone() {
		Block[] band={Blocks.CONCRETE.red(),Blocks.CONCRETE.orange(),Blocks.CONCRETE.yellow(),
				Blocks.CONCRETE.lime(),Blocks.CONCRETE.lightBlue(),Blocks.CONCRETE.blue(),Blocks.CONCRETE.purple()};
		int[][] arch={{0,-84},{60,-60},{84,0},{60,60},{-60,60},{-84,0},{-60,-60}};
		var masses=new HashSet<Integer>();
		for (int i=0;i<arch.length;i++) {
			int painted=0,total=0;
			for (var e:court.entrySet()) {
				var p=e.getKey();
				int x=p.getX()-arch[i][0],z=p.getZ()-arch[i][1];
				if (x*x+z*z>196 || p.getY()<1) continue;
				total++;
				if (e.getValue().is(band[i])) painted++;
			}
			assertTrue(painted>12);
			assertTrue(masses.add(total));
			assertFalse(court.containsKey(new BlockPos(arch[i][0],22,arch[i][1])));
		}
		assertTrue(court.get(new BlockPos(0,26,81)).is(Blocks.SEA_LANTERN));
		assertTrue(court.get(new BlockPos(0,26,87)).is(Blocks.SEA_LANTERN));
	}

	@Test void onlyTheObsidianDaisFloats() {
		assertEquals(new BlockPos(-5584,95,-3056),FallenCourt.PLATFORM);
		for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++)
			assertTrue(court.get(new BlockPos(x,3,z)).is(Blocks.OBSIDIAN));
		var loose=new HashSet<>(court.keySet());
		var queue=new ArrayDeque<BlockPos>();
		for (var p:loose) {
			int x=p.getX(),z=p.getZ();
			if (p.getY()<=1 && x*x+z*z>=4900 || p.getY()< -14 && p.getY()+92==ScarBasin.surface(x,z))
				queue.add(p);
		}
		var sides=Direction.values();
		while (!queue.isEmpty()) {
			var p=queue.remove();
			if (loose.remove(p)) for (var side:sides) queue.add(p.relative(side));
		}
		assertFalse(loose.isEmpty());
		for (var p:loose) if (Math.abs(p.getX())>5 || Math.abs(p.getZ())>5 || !court.get(p).is(Blocks.OBSIDIAN))
			fail("Unsupported block "+p);
	}

	@Test void clippingDoesNotCutOffTheDiagonalRibsOrBraces() {
		assertTrue(court.equals(scan(-103)));
	}
}
