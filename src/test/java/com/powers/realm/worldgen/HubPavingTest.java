package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class HubPavingTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> floor=new HashMap<>();

	private void draw(int a,int b) {
		PrismCourt.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
			if (x<a || x>=a+16 || z<b || z>=b+16) fail("Road escaped chunk at "+x+", "+z);
			if (y>=-1 && y<=2) floor.put(new BlockPos(x,y,z),state);
		}).finished());
	}

	private BlockState at(BlockPos p) {
		return floor.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	@Test
	void yellowTurnsInAtTheSawnBorderAndTheVergeFollowsTheCrossgrain() {
		draw(24,-8);
		draw(24,8);
		for (int sign:new int[]{-1,1}) {
			for (int x=33;x<=35;x++) assertTrue(at(new BlockPos(x,0,3*sign)).is(Blocks.WOOL.yellow()));
			assertTrue(at(new BlockPos(35,0,2*sign)).is(Blocks.WOOL.yellow()));
			for (int z=0;z<=3;z++) {
				var p=new BlockPos(35,1,z*sign);
				assertTrue(at(p).isAir() && at(p.above()).isAir(),p::toString);
			}
		}
		assertTrue(at(new BlockPos(35,0,5)).is(Blocks.OAK_PLANKS));
		assertEquals(Direction.Axis.X,at(new BlockPos(34,0,5)).getValue(BlockStateProperties.AXIS));
		assertEquals(Direction.Axis.Z,at(new BlockPos(35,0,4)).getValue(BlockStateProperties.AXIS));
		for (var p:new BlockPos[]{new BlockPos(29,0,8),new BlockPos(30,0,7),new BlockPos(35,0,6)}) {
			assertTrue(at(p).is(Blocks.PALE_MOSS_BLOCK),p::toString);
			assertTrue(at(p.above()).is(Blocks.PALE_MOSS_CARPET),p::toString);
		}
	}

	@Test
	void washedGravelRestsOnStoneAndEveryLostFlagLiesOutsideTheWheelTracks() {
		for (int x=-40;x<40;x+=16) for (int z=-40;z<40;z+=16)
			if (x!=-8 || z!=-8) draw(x,z);
		int gravel=0,gaps=0;
		for (var entry:floor.entrySet()) {
			var p=entry.getKey();
			if (p.getY()!=0) continue;
			int x=Math.abs(p.getX()),z=Math.abs(p.getZ());
			double radius=Math.hypot(x,z),edge=Math.min(Math.min(x,z),Math.abs(x-z)/Math.sqrt(2));
			if (radius<28 || radius>=38 || edge>=4.6) continue;
			var block=entry.getValue();
			if (block.is(Blocks.GRAVEL)) {
				assertTrue(at(p.below()).is(Blocks.ANDESITE),p::toString);
				gravel++;
			}
			if (block.is(Blocks.STONE_BRICK_SLAB)) {
				assertTrue(edge>2 && at(p.above()).isAir(),p::toString);
				assertEquals(SlabType.BOTTOM,block.getValue(BlockStateProperties.SLAB_TYPE));
				gaps++;
			}
		}
		assertTrue(gravel>=24);
		assertEquals(7,gaps);
	}
}
