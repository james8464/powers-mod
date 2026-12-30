package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FerryAqueductTest {
	private static Map<BlockPos,BlockState> race;

	@BeforeAll
	static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		race=draw(0);
	}

	private static Map<BlockPos,BlockState> draw(int shift) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int x=-56-shift;x<55;x+=16) for (int z=-56-shift;z<55;z+=16)
			FerryAqueduct.paint(new KingdomCanvas(2,x,z,(u,y,v,s)->{
				int r=u*u+v*v;
				if (y<32 || r<47*47 || r>=55*55) fail("Overreach at "+new BlockPos(u,y,v));
				cells.put(new BlockPos(u,y,v),s);
			}).finished());
		return cells;
	}

	@Test
	void fullSourcesHeldAtEveryBankAndTheOnlyTwoOpeningsLeadToLifts() {
		var joined=new HashMap<>(race);
		for (int x=-56;x<55;x+=16) for (int z=-56;z<55;z+=16)
			FerryLift.paint(new KingdomCanvas(2,x,z,(u,y,v,s)->joined.put(new BlockPos(u,y,v),s)));
		var openings=new HashSet<BlockPos>();
		int wet=0;
		for (var e:race.entrySet()) {
			BlockPos pos=e.getKey();
			if (pos.getY()==32 && !e.getValue().is(Blocks.SMOOTH_STONE)) openings.add(pos);
			if (!e.getValue().getFluidState().isSource()) continue;
			wet++;
			for (var dir:Direction.values()) {
				if (dir==Direction.UP) continue;
				var p=pos.relative(dir);
				var face=joined.getOrDefault(p,Blocks.AIR.defaultBlockState());
				assertTrue(face.getFluidState().isSource() ||
						face.isFaceSturdy(EmptyBlockGetter.INSTANCE,p,dir.getOpposite()),p::toString);
			}
		}
		assertTrue(wet>1900);
		assertEquals(Set.of(new BlockPos(20,32,-47),new BlockPos(-20,32,47)),openings);
		for (var p:openings) {
			for (int y=31;y<=34;y++) {
				var state=joined.get(p.atY(y));
				assertTrue(state.is(Blocks.BUBBLE_COLUMN));
				assertFalse(state.getValue(BubbleColumnBlock.DRAG_DOWN));
			}
			for (int y=35;y<=40;y++) assertFalse(joined.containsKey(p.atY(y)));
		}
	}

	@Test
	void swimAndWalkBothBanksPastAllEightBowsWithoutJumping() {
		var water=new HashSet<BlockPos>();
		var inner=new HashSet<BlockPos>();
		var outer=new HashSet<BlockPos>();
		for (int x=-54;x<=54;x++) for (int z=-54;z<=54;z++) {
			double r=Math.hypot(x,z);
			if (r<48 || r>=54) continue;
			var p=new BlockPos(x,34,z);
			if (r>=49.5 && r<52.5) {
				assertTrue(race.get(p).getFluidState().isSource(),p::toString);
				assertTrue(race.get(p.below()).getFluidState().isSource(),p::toString);
				water.add(p);
			} else {
				assertTrue(race.get(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
				(r<51?inner:outer).add(p);
			}
			for (int n=1;n<=3;n++) assertFalse(race.containsKey(p.above(n)),p::toString);
		}
		connected(inner);
		connected(outer);
		connected(water);
		assertEquals(8,race.values().stream().filter(s->s.is(Blocks.LANTERN)).count());
	}

	private static void connected(Set<BlockPos> cells) {
		var queue=new ArrayDeque<BlockPos>();
		queue.add(cells.iterator().next());
		while (!queue.isEmpty()) {
			var pos=queue.removeFirst();
			if (cells.remove(pos)) for (var d:Direction.Plane.HORIZONTAL) queue.add(pos.relative(d));
		}
		assertTrue(cells.isEmpty(),()->"Disconnected at "+cells.iterator().next());
	}

	@Test
	void shiftedSeamsMatchAndThePilotTheWatchAndTheFerrymanStayClear() {
		assertEquals(race,draw(7));
		for (int x=-56;x<55;x+=16) for (int z=-56;z<55;z+=16) {
			var tile=new KingdomCanvas(2,x,z,(u,y,v,s)->{
				if (y<32 || y>41) return;
				var p=new BlockPos(u,y,v);
				assertFalse(race.containsKey(p),p::toString);
			});
			SkyFerry.paint(tile);
			LastFerryman.paint(tile);
		}
	}
}
