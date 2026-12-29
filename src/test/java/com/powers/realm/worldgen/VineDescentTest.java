package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Finished Orange chunks, from the avenue to the first jump, in both travel directions. */
class VineDescentTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	private void generate(int x,int z) {
		new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
			if (a<x || a>=x+16 || b<z || b>=z+16) fail("Escaped Orange chunk");
			if (a>=872 && a<=884 && b>=-4578 && b<=-4541 && y>=43 && y<=92)
				blocks.put(new BlockPos(a,y,b),state);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos pos) {
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos pos) {
		var state=at(pos);
		assertTrue(state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty()
				&& state.getFluidState().isEmpty() && !state.is(Blocks.COBWEB),()->"Obstruction at "+pos+" "+state);
	}

	private void walk(int x,int y,int z) {
		var floor=new BlockPos(x,y,z);
		assertTrue(at(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),
				()->"Missing footing at "+floor+" "+at(floor));
		clear(floor.above());
		clear(floor.above(2));
	}

	@Test
	void climbOutOrEnterSidewaysWithoutJumpingOverTheLip() {
		for (int x=864;x<=880;x+=16)
			for (int z=-4592;z<=-4544;z+=16) generate(x,z);
		walk(880,76,-4541);
		for (int i=0;i<12;i++) {
			var step=new BlockPos(880,77+i,-4542-i);
			var state=at(step);
			assertTrue(state.getBlock() instanceof StairBlock && state.getValue(StairBlock.FACING)==Direction.NORTH
					&& state.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Missing hoist step "+step);
			clear(step.above());
			clear(step.above(2));
			clear(step.south().above(2));
		}
		for (int z=-4554;z>=-4560;z--) walk(880,88,z);
		for (int z=-4560;z>=-4565;z--) walk(881,88,z);
		walk(882,88,-4565);
		walk(882,88,-4566);
		// Both feet and head are in climbable blocks at the first sideways step.
		for (int z=-4567;z>=-4570;z--) {
			for (int y=44;y<=90;y++) {
				var pos=new BlockPos(882,y,z);
				var state=at(pos);
				assertTrue(state.is(Blocks.VINE) && state.getValue(BlockStateProperties.EAST),
						()->"Missing east-facing vine at "+pos);
				clear(pos);
				clear(pos.west());
			}
			walk(882,43,z);
		}
		// Also verify the shorter strands beside the chute have their own solid backing.
		blocks.forEach((pos,state)->{
			if (state.is(Blocks.VINE)) assertTrue(state.getValue(BlockStateProperties.EAST)
					&& at(pos.east()).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos.east(),Direction.WEST),
					()->"Unanchored vine at "+pos);
		});
		for (int z=-4567;z>=-4577;z--) walk(881,43,z);
		for (int x=880;x>=877;x--) walk(x,43,-4577);
		walk(877,43,-4576);
		for (int x=877;x>=872;x--) walk(x,43,-4575);
	}
}
