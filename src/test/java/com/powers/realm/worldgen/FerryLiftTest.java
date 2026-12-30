package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FerryLiftTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	@Test
	void swimmersCanWalkThroughTheCopperLeafAndRideAllTheWayIntoTheTrough() {
		for (int s:new int[]{1,-1}) {
			var base=new BlockPos(20*s,0,-47*s);
			var front=s==1?Direction.SOUTH:Direction.NORTH;
			int a=s==1?8:-24,b=s==1?-56:40;
			PrismCourt.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
				if (x<a || x>=a+16 || z<b || z>=b+16) fail("Escaped chunk at "+x+", "+z);
				cells.put(new BlockPos(x,y,z),state);
			}).finished());
			assertTrue(at(base).is(Blocks.SOUL_SAND),base::toString);
			for (int y=1;y<=34;y++) {
				var p=base.above(y);
				var up=at(p);
				assertTrue(up.is(Blocks.BUBBLE_COLUMN),p::toString);
				assertFalse(up.getValue(BubbleColumnBlock.DRAG_DOWN));
				assertTrue(up.getFluidState().isSourceOfType(Fluids.WATER));
				assertTrue(up.getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty());
				if (y>32) continue;
				for (var d:Direction.Plane.HORIZONTAL) {
					var q=p.relative(d);
					assertTrue(at(q).getFluidState().isEmpty(),q::toString);
					if (d==front && y<=2) doorway(q,front);
					else assertTrue(at(q).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE,q),q::toString);
				}
			}
			for (int y=35;y<=37;y++) assertTrue(at(base.above(y)).isAir(),base::toString);
			for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
				if (Math.max(Math.abs(x),Math.abs(z))!=2) continue;
				var p=base.offset(x,0,z);
				assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
				assertTrue(at(p.above()).isAir() && at(p.above(2)).isAir(),p::toString);
			}
		}
	}

	private void doorway(BlockPos q,Direction facing) {
		var leaf=at(q);
		assertTrue(leaf.is(Blocks.COPPER_DOOR.waxed().weathered()),q::toString);
		assertEquals(facing,leaf.getValue(DoorBlock.FACING));
		assertTrue(leaf.getValue(DoorBlock.OPEN));
		assertEquals(q.getY()==1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,leaf.getValue(DoorBlock.HALF));
		// Check the actual 0.6-wide centre line, not just the open property.
		var box=leaf.getCollisionShape(EmptyBlockGetter.INSTANCE,q).bounds();
		assertTrue(box.maxX<=.2 || box.minX>=.8,q::toString);
	}

	@Test
	void splittingTheSpringAcrossFourChunksLeavesTheSameCarvingAndNoOtherWater() {
		for (int s:new int[]{1,-1}) {
			int x=20*s,z=-47*s;
			var whole=new HashMap<BlockPos,BlockState>();
			FerryLift.paint(new KingdomCanvas(2,x-8,z-8,(u,y,v,state)->{
				if (Math.abs(u-x)>2 || Math.abs(v-z)>2 || y<0 || y>31) fail("Outside the lift plot");
				if (u!=x || v!=z) assertTrue(state.getFluidState().isEmpty());
				assertFalse(state.hasBlockEntity());
				whole.put(new BlockPos(u,y,v),state);
			}).finished());
			cells.clear();
			for (int a:new int[]{x-16,x}) for (int b:new int[]{z-16,z}) {
				FerryLift.paint(new KingdomCanvas(2,a,b,(u,y,v,state)->{
					if (u<a || u>=a+16 || v<b || v>=b+16) fail("Outside the owning chunk");
					cells.put(new BlockPos(u,y,v),state);
				}).finished());
			}
			assertEquals(whole,cells);
		}
	}
}
