package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreenHollowTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> draw(int x0,int z0) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=x0;i<=20;i+=16) for (int j=z0;j<=10;j+=16) {
			int a=i,b=j;
			GreenHollow.paint(new KingdomCanvas(3,i,j,(x,y,z,state)->{
				assertTrue(((x-a|z-b)>>>4)==0 && Math.abs(x)<=20 && z>=-32 && z<=10);
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@Test
	void stableAcrossChunkEdges() {
		assertEquals(draw(-32,-32),draw(-23,-39));
	}

	@Test
	void roadToCounter() {
		var map=draw(-32,-32);
		for (int z=10;z>=-9;z--) {
			int y=z>5?89:90;
			var feet=new BlockPos(0,y,z);
			assertTrue(map.containsKey(feet.below()),"Missing floor at "+feet);
			if (z==0) {
				assertTrue(map.get(feet).is(Blocks.SPRUCE_DOOR));
				assertEquals(DoubleBlockHalf.UPPER,map.get(feet.above()).getValue(DoorBlock.HALF));
				continue;
			}
			if (z==5) assertEquals(Direction.NORTH,map.get(feet.below()).getValue(BlockStateProperties.HORIZONTAL_FACING));
			if (z<=-3 && z>=-8) {
				assertTrue(map.get(feet.below()).is(Blocks.OAK_PLANKS));
				assertTrue(map.get(feet).is(Blocks.CARPET.lime()) || map.get(feet).is(Blocks.CARPET.green()));
				assertFalse(map.containsKey(feet.above(2)));
			} else assertFalse(map.containsKey(feet),"Blocked at "+feet);
			assertFalse(map.containsKey(feet.above()));
		}
		var barrel=map.get(GreenHollow.TRADE);
		assertTrue(barrel.is(Blocks.BARREL));
		assertEquals(Direction.SOUTH,barrel.getValue(BlockStateProperties.FACING));
		assertFalse(map.containsKey(GreenHollow.TRADE.above()));
		assertTrue(map.get(new BlockPos(-7,90,-7)).is(Blocks.CAMPFIRE));
		assertTrue(map.get(new BlockPos(-3,90,-7)).is(Blocks.BIRCH_STAIRS));
		assertTrue(map.get(new BlockPos(-4,93,2)).is(Blocks.STAINED_GLASS_PANE.green()));
	}
}
