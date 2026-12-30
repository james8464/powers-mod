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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class PineCopseTest {
	private static final Map<BlockPos,BlockState> forest=new HashMap<>();

	@BeforeAll static void plant() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int a=-144;a<139;a+=16) for (int b=-154;b<139;b+=16) {
			int west=a,north=b;
			PineCopse.paint(new KingdomCanvas(3,a,b,(x,y,z,state)->{
				if (((x-west|z-north)>>>4)!=0 || PineRing.reserved(x,z) || x*x+z*z>138*138)
					fail("Outside forest at "+new BlockPos(x,y,z));
				forest.put(new BlockPos(x,y,z),state);
			}));
		}
	}

	private static BlockState at(int x,int y,int z) {
		var state=forest.get(new BlockPos(x,y,z));
		if (state!=null) return state;
		if (y<=PineRing.ground(x,z)) return Blocks.STONE.defaultBlockState();
		return (y<=PineRing.WATER?Blocks.WATER:Blocks.AIR).defaultBlockState();
	}

	@Test void everyCrownGrowsFromLandEvenAtAChunkBoundary() {
		var live=new HashSet<BlockPos>();
		var rooted=new ArrayDeque<BlockPos>();
		int needles=0;
		for (var e:forest.entrySet()) {
			var p=e.getKey();
			var b=e.getValue();
			if (b.is(Blocks.SPRUCE_LEAVES)) {
				assertTrue(b.getValue(LeavesBlock.PERSISTENT));
				needles++;
			} else if (!b.is(Blocks.SPRUCE_WOOD) && !b.is(Blocks.SPRUCE_LOG)) continue;
			live.add(p);
			var under=at(p.getX(),p.getY()-1,p.getZ());
			if (!under.is(Blocks.SPRUCE_WOOD) && !under.is(Blocks.SPRUCE_LOG)
					&& !under.is(Blocks.SPRUCE_LEAVES) && under.isSolidRender()) rooted.add(p);
		}
		assertTrue(needles>28000);
		var directions=Direction.values();
		while (!rooted.isEmpty()) {
			var p=rooted.removeFirst();
			if (!live.remove(p)) continue;
			for (var d:directions) {
				var next=p.relative(d);
				if (live.contains(next)) rooted.addLast(next);
			}
		}
		if (!live.isEmpty()) fail("Detached at "+live.iterator().next());
	}

	@Test void westernPracticeLineAndDrownedSpruceStayClearOfTheBoardwalk() {
		assertTrue(at(-56,79,13).is(Blocks.TARGET));
		assertTrue(at(-56,76,27).is(Blocks.STRIPPED_SPRUCE_LOG));
		for (int x=-57;x<=-55;x++) for (int z=14;z<=28;z++)
			for (int y=78;y<=80;y++) assertTrue(at(x,y,z).isAir());
		assertTrue(at(-36,76,69).is(Blocks.SPRUCE_LOG));
		assertTrue(at(-34,76,65).is(Blocks.SPRUCE_LOG));
		for (var e:forest.entrySet()) {
			var p=e.getKey();
			int x=p.getX(),y=p.getY(),z=p.getZ();
			var state=e.getValue();
			if (state.is(Blocks.LILY_PAD)) assertTrue(at(x,y-1,z).is(Blocks.WATER));
			if (state.is(Blocks.SUGAR_CANE) && y==PineRing.WATER+1) {
				assertTrue(at(x,y-1,z).is(Blocks.SAND));
				boolean wet=false;
				for (var d:Direction.Plane.HORIZONTAL)
					wet|=at(x+d.getStepX(),y-1,z+d.getStepZ()).is(Blocks.WATER);
				if (!wet) fail("Dry reed at "+p);
			}
		}
	}
}
