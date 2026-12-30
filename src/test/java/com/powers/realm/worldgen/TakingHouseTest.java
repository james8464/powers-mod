package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.TakingHouse.CENTRE;
import static com.powers.realm.worldgen.TakingHouse.HANDLE;
import static com.powers.realm.worldgen.TakingHouse.RETURN_LAMP;
import static com.powers.realm.worldgen.TakingHouse.TABLE;
import static com.powers.realm.worldgen.TakingHouse.TARGET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TakingHouseTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> plot(int offset) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int i=-32+offset;i<16;i+=16) for (int j=-32+offset;j<16;j+=16) {
			int x=CENTRE.getX()+i,z=CENTRE.getZ()+j;
			TakingHouse.paint(new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				assertTrue(a>=x && a<x+16 && b>=z && b<z+16);
				var pos=new BlockPos(a,y,b);
				assertEquals(92,ScarBasin.surface(a-ScarBasin.CENTRE.getX(),b-ScarBasin.CENTRE.getZ()));
				if (state.isAir()) map.remove(pos);
				else map.put(pos,state);
			},Blocks.SEA_LANTERN));
		}
		return map;
	}

	@Test void theSwitchAndTargetHaveAClearLineThroughTheCut() {
		var blocks=plot(0);
		assertEquals(blocks,plot(10));
		assertTrue(blocks.get(TABLE).is(Blocks.LODESTONE));
		assertTrue(blocks.get(TARGET).is(Blocks.TARGET));
		assertTrue(blocks.get(RETURN_LAMP).is(Blocks.REDSTONE_LAMP));
		assertTrue(blocks.get(HANDLE).is(Blocks.LEVER));
		assertEquals(Direction.EAST,blocks.get(HANDLE).getValue(BlockStateProperties.HORIZONTAL_FACING));
		for (int x=1;x<=4;x++) {
			var wire=blocks.get(HANDLE.east(x));
			assertTrue(wire.is(Blocks.REDSTONE_WIRE) && blocks.get(HANDLE.east(x).below()).is(Blocks.IRON_BLOCK));
			assertEquals(RedstoneSide.SIDE,wire.getValue(BlockStateProperties.EAST_REDSTONE));
			assertEquals(RedstoneSide.SIDE,wire.getValue(BlockStateProperties.WEST_REDSTONE));
		}
		for (int x=-11;x<=7;x++) for (int y=1;y<=3;y++)
			assertTrue(!blocks.containsKey(CENTRE.offset(x,y,0)),"Obstruction at "+x+","+y);
		for (int z:new int[]{-2,0,2}) {
			int height=z==0?6:5;
			assertTrue(blocks.get(TARGET.offset(0,height,z)).is(Blocks.REDSTONE_BLOCK));
			assertTrue(blocks.get(TARGET.offset(0,height+1,z)).is(Blocks.IRON_CHAIN));
		}
	}
}
