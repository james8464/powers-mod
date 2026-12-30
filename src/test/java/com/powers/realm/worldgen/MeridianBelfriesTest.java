package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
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

class MeridianBelfriesTest {
	private static final Map<BlockPos,BlockState> CELLS=new HashMap<>();

	@BeforeAll static void build() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int x=-48;x<48;x+=16) for (int z=-56;z<48;z+=16) draw(x,z);
	}

	private static void draw(int a,int b) {
		MeridianBelfries.paint(new KingdomCanvas(1,a,b,(x,y,z,state)->{
			int u=Math.abs(Math.abs(x)-33),v=Math.abs(Math.abs(z)-33);
			if ((x-a|z-b)>>>4!=0 || u>10 || v>10 || y<53 || y>117)
				fail("Overstepped a belfry plot at "+x+", "+y+", "+z);
			CELLS.put(new BlockPos(x,y,z),state);
		}));
	}

	@Test void allFourCanopiesAndProjectingBracketsConnectToTheCornerMasonry() {
		var remaining=new HashSet<>(CELLS.keySet());
		for (int x:new int[]{-33,33}) for (int z:new int[]{-33,33}) {
			var queue=new ArrayDeque<BlockPos>();
			var foot=new BlockPos(x,53,z);
			assertTrue(remaining.remove(foot));
			queue.add(foot);
			int peak=0;
			while (!queue.isEmpty()) {
				var point=queue.remove();
				peak=Math.max(peak,point.getY());
				for (var d:Direction.values()) {
					var next=point.relative(d);
					if (remaining.remove(next)) queue.add(next);
				}
			}
			assertEquals(x>0 ? z>0?117:97 : z>0?101:110,peak);
		}
		assertTrue(remaining.isEmpty(),()->"Loose fitting at "+remaining.iterator().next());
	}

	private static BlockState southeast(int x,int y,int z) {
		return CELLS.getOrDefault(new BlockPos(x+33,y,z+33),Blocks.AIR.defaultBlockState());
	}

	private static void walk(int x,int z) {
		assertFalse(southeast(x,68,z).isAir());
		assertTrue(southeast(x,69,z).isAir() && southeast(x,70,z).isAir());
	}

	@Test void roofStepsReachTheBellAndItsUnpoweredLeverAndLamp() {
		for (int x=-8;x<=-2;x++) {
			int y=x==-8?67:68;
			var floor=southeast(x,y,-2);
			assertFalse(floor.isAir());
			if (x<=-7) assertEquals(Direction.EAST,floor.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(southeast(x,y+1,-2).isAir() && southeast(x,y+2,-2).isAir());
		}
		// Walk around the open end of the console to the face of the switch.
		for (int z=-1;z<=6;z++) walk(-2,z);
		for (int x=-1;x<=1;x++) walk(x,6);
		var lever=southeast(1,70,5);
		assertTrue(lever.is(Blocks.LEVER));
		assertEquals(AttachFace.WALL,lever.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.SOUTH,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(lever.getValue(BlockStateProperties.POWERED));
		assertTrue(southeast(1,70,4).is(Blocks.CUT_COPPER.waxed().unaffected()));
		assertTrue(southeast(0,70,4).is(Blocks.BELL));
		assertFalse(southeast(0,69,4).isAir());
		var lamp=southeast(2,70,4);
		assertTrue(lamp.is(Blocks.REDSTONE_LAMP));
		assertFalse(lamp.getValue(BlockStateProperties.LIT));
	}
}
