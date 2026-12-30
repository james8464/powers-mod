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
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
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

class MeridianEngineTest {
	private static Map<BlockPos,BlockState> machine;

	private static Map<BlockPos,BlockState> assemble(int startX,int startZ) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=startX;i<=19;i+=16) for (int j=startZ;j<=19;j+=16) {
			int a=i,b=j;
			MeridianEngine.paint(new KingdomCanvas(1,i,j,(x,y,z,state)->{
				if (((x-a|z-b)>>>4)!=0 || Math.abs(x)>19 || Math.abs(z)>19 || y<0 || y>60)
					fail("Outside machine at "+x+","+y+","+z);
				assertFalse(state.hasBlockEntity());
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@BeforeAll static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		machine=assemble(-32,-24);
	}

	private static BlockState at(BlockPos pos) {
		return machine.getOrDefault(pos,(pos.getY()==0?Blocks.STONE_BRICKS:Blocks.AIR).defaultBlockState());
	}

	private static void walk(int x,int y,int z) {
		var p=new BlockPos(x,y,z);
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
		for (int i=1;i<=3;i++) assertTrue(at(p.above(i)).isAir(),p::toString);
	}

	@Test void visitorsSeeTheButtonAndCanPassItOnBothSides() {
		assertEquals(new BlockPos(992,66,2064),MeridianEngine.SWITCH);
		var key=at(new BlockPos(0,2,8));
		assertEquals(1,machine.values().stream().filter(s->s.is(Blocks.STONE_BUTTON)).count());
		assertEquals(AttachFace.WALL,key.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.SOUTH,key.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(key.getValue(BlockStateProperties.POWERED));
		assertTrue(at(new BlockPos(0,2,7)).is(Blocks.GOLD_BLOCK));
		assertTrue(at(new BlockPos(0,3,7)).is(Blocks.REDSTONE_LAMP));
		for (int z=9;z<=19;z++) for (int x=-2;x<=2;x++) walk(x,0,z);
		for (int s:new int[]{-1,1}) for (int z=3;z<=9;z++) walk(2*s,0,z);
		for (int x=-2;x<=2;x++) walk(x,0,3);
		walk(0,0,2);
	}

	@Test void bothOpenDoorsHoldWaterAndClearTheCentreOfTheStep() {
		assertEquals(37,machine.values().stream().filter(s->!s.getFluidState().isEmpty()).count());
		for (int z:new int[]{0,-4}) {
			boolean lift=z==0;
			Direction exit=lift?Direction.SOUTH:Direction.NORTH;
			int sill=lift?0:2;
			var base=new BlockPos(0,0,z);
			assertTrue(at(base).is(lift?Blocks.SOUL_SAND:Blocks.SEA_LANTERN));
			for (int y=1;y<=(lift?33:4);y++) {
				var pos=base.above(y);
				var fluid=at(pos);
				assertTrue(fluid.getFluidState().isSourceOfType(Fluids.WATER));
				if (lift) assertFalse(fluid.getValue(BubbleColumnBlock.DRAG_DOWN));
				for (var side:Direction.Plane.HORIZONTAL) {
					var wall=pos.relative(side);
					var state=at(wall);
					if (side!=exit || y<=sill || y>sill+2) {
						assertTrue(state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE,wall),wall::toString);
						continue;
					}
					assertEquals(exit,state.getValue(DoorBlock.FACING));
					assertTrue(state.getValue(DoorBlock.OPEN));
					assertEquals(y==sill+1?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER,state.getValue(DoorBlock.HALF));
					var bounds=state.getCollisionShape(EmptyBlockGetter.INSTANCE,wall).bounds();
					assertTrue(bounds.maxX<=.2 || bounds.minX>=.8);
				}
			}
			var step=base.relative(exit).above(sill);
			assertTrue(at(step).isFaceSturdy(EmptyBlockGetter.INSTANCE,step,Direction.UP));
		}
		for (int i=0;i<2;i++) {
			var tread=new BlockPos(0,2-i,-6-i);
			assertTrue(at(tread).is(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS));
			assertEquals(Direction.SOUTH,at(tread).getValue(BlockStateProperties.HORIZONTAL_FACING));
			for (int h=1;h<=3;h++) assertTrue(at(tread.above(h)).isAir());
		}
		walk(0,0,-8);
	}

	@Test void theWholeGalleryHasANonClimbableRimAndADryReturnTube() {
		for (int x=-12;x<=12;x++) for (int z=-12;z<=12;z++) {
			int edge=Math.max(Math.abs(x),Math.abs(z)),sum=Math.abs(x)+Math.abs(z);
			if (sum>17 || x==0 && (z==0 || z==-4)) continue;
			var cell=new BlockPos(x,33,z);
			assertTrue(at(cell).isFaceSturdy(EmptyBlockGetter.INSTANCE,cell,Direction.UP),cell::toString);
			if (edge==12 || sum==17) for (int y=1;y<=2;y++) {
				var pane=cell.above(y);
				assertTrue(at(pane).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE,pane),pane::toString);
			}
			if (edge==6) walk(x,33,z);
		}
		for (int z=-2;z<=6;z++) if (z!=0) walk(0,33,z);
		walk(0,33,-3);
		for (int y=34;y<=39;y++) assertTrue(at(new BlockPos(0,y,0)).isAir());
		for (int y=5;y<=36;y++) assertTrue(at(new BlockPos(0,y,-4)).isAir());
	}

	@Test void theDialAndEveryHangingPartRemainAttachedAcrossChunks() {
		var shifted=assemble(-19,-21);
		assertEquals(machine.size(),shifted.size());
		var pending=new HashSet<>(machine.keySet());
		var roots=new ArrayDeque<BlockPos>();
		machine.forEach((pos,state)->{
			assertEquals(state,shifted.get(pos),pos::toString);
			if (pos.getY()<=1) {
				pending.remove(pos);
				roots.add(pos);
			}
		});
		while (!roots.isEmpty()) {
			var at=roots.remove();
			for (var side:Direction.values()) {
				var next=at.relative(side);
				if (pending.remove(next)) roots.add(next);
			}
		}
		assertTrue(pending.isEmpty(),()->"Loose fitting "+pending.iterator().next());
		assertTrue(at(new BlockPos(-4,51,13)).is(Blocks.GOLD_BLOCK));
		assertTrue(at(new BlockPos(5,52,14)).is(Blocks.SMOOTH_QUARTZ));
		assertTrue(at(new BlockPos(0,49,15)).getLightEmission()>0);
	}
}
