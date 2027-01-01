package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionGardensTest {
	private static Map<BlockPos,BlockState> scene;

	private static Map<BlockPos,BlockState> draw(int firstX,int firstZ) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=firstX;i<=120;i+=16) for (int j=firstZ;j<=-11;j+=16) {
			int originX=i,originZ=j;
			UnionGardens.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				var pos=new BlockPos(x,y,z);
				if (x<52 || x>120 || z< -87 || z> -11 || x*x+z*z>=136*136 || y<0
						|| ((x-originX|z-originZ)>>>4)!=0) fail("Outside garden or chunk at "+pos);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@BeforeAll static void grow() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		scene=draw(48,-96);
	}

	private static BlockState at(int x,int y,int z) {
		return scene.getOrDefault(new BlockPos(x,y,z),(y==0?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState());
	}

	private static void step(int x,int z) {
		var floor=new BlockPos(x,0,z);
		assertTrue(at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
		for (int y=1;y<=3;y++) assertTrue(at(x,y,z).isAir(),floor::toString);
	}

	@Test void visitorsReachTheIsolatedTulipAndBothWingsOnFoot() {
		assertEquals(new BlockPos(-2225,86,2046),UnionGardens.FLOWER);
		for (int x=60;x<=64;x++) {
			assertTrue(at(x,0,-11).is(Blocks.POLISHED_CALCITE_BRICKS));
			for (int z=-11;z>=-27;z--) step(x,z);
		}
		for (int z=-28;z>=-35;z--) step(62-z-28,z);
		for (int x=69;x<=79;x++) step(x,-35);
		for (int x=78;x<=80;x++) for (int z=-35;z>=-65;z--) step(x,z);
		for (int x=65;x<=93;x++) if (x!=79) step(x,-66);
		assertTrue(at(79,1,-66).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(79,2,-66).is(Blocks.POTTED_PINK_TULIP));
		assertTrue(at(79,3,-66).isAir());
		assertEquals(1,scene.values().stream().filter(s->s.is(Blocks.POTTED_PINK_TULIP)).count());
		assertTrue(at(91,2,-70).is(Blocks.BREWING_STAND));
		assertTrue(at(64,2,-65).is(Blocks.POTTED_WITHER_ROSE));
	}

	@Test void theFaultHasNoOpenVoidsAndItsBlackRosesAreSafe() {
		int scars=0,roses=0;
		for (var entry:scene.entrySet()) {
			var state=entry.getValue();
			assertFalse(state.is(Blocks.WITHER_ROSE) || state.is(Blocks.FIRE) || state.is(Blocks.CAMPFIRE)
					|| !state.getFluidState().isEmpty());
			if (state.is(Blocks.POTTED_WITHER_ROSE)) roses++;
			if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.POLISHED_BLACKSTONE)) {
				assertEquals(0,entry.getKey().getY());
				assertTrue(state.isFaceSturdy(EmptyBlockGetter.INSTANCE,entry.getKey(),Direction.UP));
				scars++;
			}
			if (state.getBlock() instanceof LeavesBlock) assertTrue(state.getValue(LeavesBlock.PERSISTENT));
		}
		assertTrue(scars>60);
		assertEquals(5,roses);
	}

	@Test void theGlassRibsAndHangingLightsStayAttachedAcrossChunkCuts() {
		var shifted=draw(52,-89);
		assertEquals(scene.size(),shifted.size());
		var loose=new HashSet<>(scene.keySet());
		var anchored=new ArrayDeque<BlockPos>();
		scene.forEach((pos,state)->{
			assertEquals(state,shifted.get(pos),pos::toString);
			if (pos.getY()<=1) {
				anchored.add(pos);
				loose.remove(pos);
			}
		});
		while (!anchored.isEmpty()) {
			var pos=anchored.remove();
			for (var direction:Direction.values()) {
				var next=pos.relative(direction);
				if (loose.remove(next)) anchored.add(next);
			}
		}
		assertTrue(loose.isEmpty(),()->"Off the frame "+loose.stream().limit(6).toList());
	}
}
