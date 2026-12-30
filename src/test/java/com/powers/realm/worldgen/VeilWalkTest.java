package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.BitSet;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class VeilWalkTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final int EAST=48,SOUTH=37*EAST;
	private static final BlockState[] STREET=paint(-24,120,true);

	private static int index(int x,int h,int z) {
		return (z-134)*SOUTH+(x+18)*EAST+h+1;
	}

	private static BlockState[] paint(int west,int north,boolean court) {
		var states=new BlockState[91*SOUTH];
		for (int a=west;a<=17;a+=16) for (int b=north;b<=223;b+=16) {
			int left=280+a,back=b-264;
			var land=new RealmLandscape(RealmAtlas.DARK,left,back,(i,y,k,state)->{
				if (i<left || i>=left+16 || k<back || k>=back+16) fail("Escaped tile");
				int x=i-280,z=k+264,h=y-64;
				if (Math.abs(x)>17 || z<135 || z>223 || h< -1 || h>45) {
					if (!court) fail("Escaped walk bounds at "+x+", "+h+", "+z);
					return;
				}
				if (!court && (h>40 || z>=191 && z<=208 && h>9))
					fail("Walk overlapped high masonry at "+x+", "+h+", "+z);
				states[index(x,h,z)]=state;
			},Blocks.SEA_LANTERN);
			if (court) SovereignCourt.paint(land,Blocks.COAL_BLOCK.defaultBlockState());
			else VeilWalk.paint(land);
		}
		return states;
	}

	private static BlockState at(int x,int h,int z) {
		var state=STREET[index(x,h,z)];
		return state==null ? Blocks.AIR.defaultBlockState():state;
	}

	private static void walk(int x,int h,int z) {
		var shape=at(x,h,z).getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("Missing paving at "+x+", "+h+", "+z);
		for (int i=1;i<=3;i++) if (!at(x,h+i,z).isAir())
			fail("Blocked above "+x+", "+h+", "+z+" by "+at(x,h+i,z));
	}

	@Test
	void theLevelWalkReachesTheOldUndercroftAndBothFlightsLeadAboveIt() {
		for (int z=135;z<=223;z++) for (int x=-2;x<=2;x++) walk(x,0,z);
		assertTrue(at(0,4,137).is(Blocks.SHROOMLIGHT));
		assertTrue(at(0,0,200).is(Blocks.RED_NETHER_BRICKS));
		for (int side:new int[]{-1,1}) {
			for (int x=0;x<=9;x++) walk(side*x,0,146);
			for (int x=6;x<=9;x++) {
				for (int i=1;i<=5;i++) {
					var step=at(side*x,i,146-i);
					assertTrue(step.getBlock() instanceof StairBlock);
					assertEquals(Direction.NORTH,step.getValue(StairBlock.FACING));
					assertEquals(Half.BOTTOM,step.getValue(StairBlock.HALF));
					walk(side*x,i,146-i);
				}
				for (int z=135;z<=140;z++) walk(side*x,5,z);
			}
		}
	}

	@Test
	void theOriginalGatehouseRetainsBothArchesAndItsThreeRedLancets() {
		for (int depth:new int[]{196,204}) {
			assertTrue(at(0,28,depth).isAir());
			assertFalse(at(0,29,depth).isAir());
			assertTrue(at(0,37,depth).is(Blocks.CHISELED_POLISHED_BLACKSTONE));
		}
		for (int depth:new int[]{195,205}) {
			assertTrue(at(0,45,depth).is(Blocks.STAINED_GLASS.red()));
			for (int x:new int[]{-9,9}) assertTrue(at(x,39,depth).is(Blocks.STAINED_GLASS.red()));
		}
	}

	@Test
	void theGlazingIsFlushAndOnlyTheOuterPairCarryFire() {
		for (int side:new int[]{-1,1}) {
			for (int z=165;z<=217;z++) {
				if (z>=180 && z<=185) continue;
				walk(5*side,0,z);
				walk(6*side,0,z);
				assertTrue(at(5*side,0,z).is(Blocks.STAINED_GLASS.black()));
			}
			assertTrue(at(8*side,3,219).is(Blocks.CAMPFIRE));
			assertTrue(at(8*side,3,167).is(Blocks.SOUL_LANTERN));
			assertTrue(at(13*side,40,214).is(Blocks.IRON_CHAIN));
			assertTrue(at(13*side,14,216).is(Blocks.STAINED_GLASS.red()));
			assertTrue(at(13*side,30,215).is(Blocks.STAINED_GLASS.blue()));
		}
	}

	@Test
	void eachProjectionIsAnchoredAndIdenticalAcrossChunkCuts() {
		var shape=paint(-24,120,false);
		assertArrayEquals(shape,paint(-17,135,false));
		var solid=new BitSet(shape.length);
		int[] queue=new int[shape.length];
		int head=0,tail=0;
		for (int i=0;i<shape.length;i++) {
			if (shape[i]==null || shape[i].isAir() || i%EAST<2) continue;
			if (i%EAST==2) queue[tail++]=i;
			else solid.set(i);
		}
		int[] faces={1,-1,EAST,-EAST,SOUTH,-SOUTH};
		while (head<tail) {
			int cell=queue[head++];
			for (int offset:faces) if (solid.get(cell+offset)) {
				solid.clear(cell+offset);
				queue[tail++]=cell+offset;
			}
		}
		int i=solid.nextSetBit(0);
		if (i>=0) fail("Detached fixture at "+(i%SOUTH/EAST-18)+", "+(i%EAST-1)+", "+(i/SOUTH+134));
	}
}
