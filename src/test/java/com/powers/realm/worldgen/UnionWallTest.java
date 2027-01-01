package com.powers.realm.worldgen;

import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionWallTest {
	private static BlockState[][] wall;

	@BeforeAll static void assemble() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		wall=paint(-176,-176);
	}

	private static int key(int x,int z) { return 352*(x+176)+z+176; }

	private static BlockState[][] paint(int startX,int startZ) {
		// Store only occupied columns. An unpainted column still has the original grass.
		var map=new BlockState[352*352][];
		for (int a=startX;a<=172;a+=16) for (int b=startZ;b<=175;b+=16) {
			int left=a, north=b;
			UnionWall.paint(new KingdomCanvas(6,a,b,(x,y,z,state)->{
				if (((x-left|z-north)>>>4)!=0) fail("Left chunk at "+new BlockPos(x,y,z));
				int d=x*x+z*z;
				if (d<140*140 || d>172*172 || y<0 || y>67) fail("Outside wall plot "+new BlockPos(x,y,z));
				if (!state.getFluidState().isEmpty()) fail("Fluid at "+new BlockPos(x,y,z));
				int cell=key(x,z);
				if (map[cell]==null) map[cell]=new BlockState[68];
				map[cell][y]=state;
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		var column=wall[key(x,z)];
		if (column!=null && column[y]!=null) return column[y];
		return y==0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState();
	}

	private static void walk(int x,int y,int z,int clearance) {
		assertTrue(at(x,y,z).isSolidRender(),()->"Missing floor at "+new BlockPos(x,y,z));
		for (int h=1;h<=clearance;h++) {
			if (!at(x,y+h,z).isAir()) fail("Blocked at "+new BlockPos(x,y+h,z)+" by "+at(x,y+h,z));
		}
	}

	@Test void differentCutsGiveIdenticalMasonryAndFixtures() {
		var split=paint(-181,-187);
		for (int i=0;i<wall.length;i++) if (wall[i]!=null || split[i]!=null)
			assertArrayEquals(wall[i],split[i],"Column "+(i/352-176)+","+(i%352-176));
	}

	@Test void patrolConnectsEveryTowerWithoutJumpingOrSqueezing() {
		var route=new HashSet<BlockPos>();
		for (int x=-158;x<=158;x++) for (int z=-158;z<=158;z++) {
			if (Math.abs(Math.hypot(x,z)-156)>1.5) continue;
			walk(x,24,z,4);
			route.add(new BlockPos(x,24,z));
		}
		assertTrue(route.size()>2800);
		var queue=new ArrayDeque<BlockPos>();
		queue.add(new BlockPos(0,24,156));
		while (!queue.isEmpty()) {
			var pos=queue.remove();
			if (!route.remove(pos)) continue;
			queue.add(pos.north());
			queue.add(pos.south());
			queue.add(pos.west());
			queue.add(pos.east());
		}
		assertTrue(route.isEmpty());
	}

	@Test void ordinaryBaysHaveRibsAndKerbsOnBothSides() {
		for (int i=2;i<=62;i++) {
			double angle=i*Math.PI/32;
			for (int side:new int[]{-1,1}) {
				int r=156+4*side, x=(int)Math.round(Math.sin(angle)*r), z=(int)Math.round(Math.cos(angle)*r);
				if (i%4!=0) {
					assertTrue(at(x,25,z).isSolidRender(),()->"No parapet at "+x+","+z);
					assertTrue(at(x,14,z).isSolidRender(),()->"Broken rib at "+x+","+z);
				}
			}
		}
	}

	@Test void carriageLanesStayWideAndTheSealIsReachableOnFoot() {
		for (int z=140;z<=175;z++) for (int x=-5;x<=5;x++) walk(x,0,z,11);
		assertEquals(new BlockPos(-2297,86,2277),UnionWall.MARKER);
		assertTrue(at(7,2,165).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		walk(6,0,166,3);
		walk(7,0,166,3);
		for (int s:new int[]{-1,1}) {
			assertTrue(at(s*6,2,158).is(Blocks.OAK_LOG));
			assertEquals(Direction.Axis.X,at(s*6,2,158).getValue(BlockStateProperties.AXIS));
			for (int x=0;x<=19;x++) walk(s*x,0,144,3);
			for (int z=144;z<=160;z++) walk(s*19,0,z,3);
			for (int x=5;x<=19;x++) walk(s*x,0,152,3);
		}
	}

	@Test void bothGateLaddersHaveSolidBackingsAndWorkingLandingsOnEachStorey() {
		for (int x:new int[]{-19,19}) {
			for (int y=1;y<=32;y++) {
				var ladder=at(x,y,161);
				assertTrue(ladder.is(Blocks.LADDER));
				assertEquals(Direction.NORTH,ladder.getValue(BlockStateProperties.HORIZONTAL_FACING));
				assertTrue(at(x,y,162).isSolidRender());
			}
			for (int h=0;h<=32;h+=8) walk(x,h,160,3);
			for (int z=155;z<=160;z++) walk(x,24,z,3);
			assertTrue(at(x,67,155).is(Blocks.LANTERN));
		}
	}
}
