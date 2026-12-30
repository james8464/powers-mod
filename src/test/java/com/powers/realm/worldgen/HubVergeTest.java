package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HubVergeTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	@Test
	void gateMeadowsMeetTheTimberWithoutGrowingOverTheRoads() {
		for (int x=-40;x<40;x+=16) for (int z=-40;z<40;z+=16) {
			PrismCourt.paint(new KingdomCanvas(2,x,z,(u,y,v,s)->{
				if (y>=0 && y<=2) cells.put(new BlockPos(u,y,v),s);
			}).finished());
		}
		int tall=0,groups=0,edging=0;
		for (int x=-37;x<=37;x++) for (int z=-37;z<=37;z++) {
			double r=Math.hypot(x,z);
			if (r<24 || r>=38) continue;
			int a=Math.abs(x),b=Math.abs(z);
			double edge=Math.min(Math.min(a,b),Math.abs(a-b)/Math.sqrt(2));
			var p=new BlockPos(x,1,z);
			if (at(p.below()).is(Blocks.STRIPPED_OAK_LOG) && edge>=4 && edge<=7) edging++;
			if (at(p).is(Blocks.POPPY)) {
				for (var side:Direction.Plane.HORIZONTAL) if (at(p.relative(side)).is(Blocks.POPPY)) {
					groups++;
					break;
				}
			}
			if (!at(p).is(Blocks.TALL_GRASS) && !at(p.above()).is(Blocks.TALL_GRASS)) continue;
			assertTrue(edge>=4.6,p::toString);
			assertTrue(at(p.below()).is(Blocks.GRASS_BLOCK) || at(p.below()).is(Blocks.MOSS_BLOCK),p::toString);
			assertEquals(Blocks.TALL_GRASS.defaultBlockState(),at(p),p::toString);
			assertEquals(at(p).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),at(p.above()),p::toString);
			tall++;
		}
		assertTrue(tall>=100,"Expected 100 tall grasses along the gate roads, counted "+tall);
		assertTrue(groups>=25,"Expected 25 poppies growing together, counted "+groups);
		assertTrue(edging>=80,"Expected 80 lengths of oak edging at road level, counted "+edging);
		for (int[] pitch:new int[][]{{-5,-23},{-14,-23},{14,23},{-13,23},{14,-24},{24,-15},{-24,14}}) {
			var p=new BlockPos(pitch[0],1,pitch[1]);
			assertTrue(at(p).isAir() && at(p.above()).isAir(),p::toString);
		}
		// The broken oak lies off the Indigo track, moss on the fallen half only.
		for (int x=-32;x<=-30;x++) {
			var p=new BlockPos(x,1,7);
			assertTrue(at(p.below()).is(Blocks.ROOTED_DIRT));
			assertTrue(at(p).is(Blocks.OAK_LOG));
			assertEquals(x==-32?Direction.Axis.Y:Direction.Axis.X,at(p).getValue(BlockStateProperties.AXIS));
			assertTrue(x==-32?at(p.above()).isAir():at(p.above()).is(Blocks.MOSS_CARPET));
		}
	}
}
