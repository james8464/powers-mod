package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BuriedJewelsTest {
	private static final Map<BlockPos,BlockState> JEWELS=new HashMap<>();

	@BeforeAll static void carve() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=-72;x<72;x+=16) for (int z=-72;z<72;z+=16) draw(x,z,JEWELS);
	}

	private static void draw(int a,int b,Map<BlockPos,BlockState> cells) {
		BuriedJewels.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
			if ((x-a|z-b)>>>4!=0) fail("Fault escaped chunk at "+x+", "+z);
			cells.put(new BlockPos(x,y,z),state);
		}));
	}

	@Test void allSevenPointsHangOverClearAirAndTransmitLightFromAnInnerVein() {
		var dye=Blocks.STAINED_GLASS;
		point(new BlockPos(7,33,-29),dye.red());
		point(new BlockPos(36,44,-19),dye.orange());
		point(new BlockPos(32,32,8),dye.yellow());
		point(new BlockPos(13,38,34),dye.green());
		point(new BlockPos(-27,32,20),dye.lightBlue());
		point(new BlockPos(-37,43,-7),dye.blue());
		point(new BlockPos(-22,35,-12),dye.purple());
	}

	private static void point(BlockPos tip,Block glass) {
		assertTrue(JEWELS.get(tip).is(glass),tip::toString);
		assertNull(JEWELS.get(tip.below()),tip::toString);
		for (var p:BlockPos.betweenClosed(tip.offset(-3,2,-3),tip.offset(3,6,3))) {
			var lamp=JEWELS.get(p);
			if (lamp==null || lamp.getLightEmission()<12) continue;
			for (var face:Direction.values()) {
				var adjacent=JEWELS.get(p.relative(face));
				if (adjacent!=null && adjacent.is(glass)) return;
			}
		}
		fail("No backlit facet above "+tip);
	}

	@Test void everyStoneHasAFaceConnectedPathToTheRoofAndLeavesTheLiftAndShaftClear() {
		var loose=new HashSet<>(JEWELS.keySet());
		var queue=new ArrayDeque<BlockPos>();
		for (var e:JEWELS.entrySet()) {
			var p=e.getKey();
			int x=p.getX(),y=p.getY(),z=p.getZ(),r=x*x+z*z;
			assertTrue(r>36 && r<=76*76,p::toString);
			assertTrue(y>=(r>=42*42 && r<=62*62?42:30),p::toString);
			assertFalse(e.getValue().hasBlockEntity() || e.getValue().is(Blocks.AMETHYST_BLOCK));
			int roof=BuriedVault.roof(x,z);
			assertTrue(y<=roof+1,p::toString);
			if (y>=roof) {
				queue.add(p);
				loose.remove(p);
			}
		}
		var faces=Direction.values();
		while (!queue.isEmpty()) {
			var p=queue.removeFirst();
			for (var face:faces) {
				var n=p.relative(face);
				if (loose.remove(n)) queue.add(n);
			}
		}
		assertTrue(loose.isEmpty(),()->"Detached tip at "+loose.iterator().next());
	}

	@Test void aDiagonalTerminusIsIdenticalAcrossDifferentChunkCuts() {
		var shifted=new HashMap<BlockPos,BlockState>();
		for (int a:new int[]{-43,-27}) for (int b:new int[]{4,20}) draw(a,b,shifted);
		assertTrue(shifted.containsKey(new BlockPos(-27,32,20)));
		shifted.forEach((pos,state)->assertEquals(JEWELS.get(pos),state,pos::toString));
		assertEquals(JEWELS.keySet().stream().filter(p->p.getX()>=-43 && p.getX()<-11
				&& p.getZ()>=4 && p.getZ()<36).count(),shifted.size());
	}
}
