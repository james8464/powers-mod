package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BelowCourtTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void lakeStopsBelowTheRoadAndLeavesStoneAboveTheCeiling() {
		for (int shift:new int[]{0,7}) {
			int[] lava={0},fires={0};
			for(int i=-120+shift;i<80;i+=16) for(int j=-120+shift;j<100;j+=16) {
				int a=i,b=j;
				BelowReach.paint(new KingdomCanvas(5,i,j,(x,y,z,state)->{
					if (((x-a|z-b)>>>4)!=0 || y<16 || y>=70) throw new AssertionError(new BlockPos(x,y,z));
					if (state.is(Blocks.SOUL_FIRE)) {
						fires[0]++;
						assertTrue(x==16 && y==39 && z==3 || x==-43 && y==41 && z==50);
					}
					if (state.is(Blocks.LAVA)) {
						lava[0]++;
						if (x==-20 && z<=20 && z>=-22 && y>=34) throw new AssertionError("Lava on causeway");
					}
				}));
			}
			assertEquals(2,fires[0]);
			assertTrue(lava[0]>10000);
		}
	}

	private static Map<BlockPos,BlockState> draw(int x0,int z0) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=x0;i<=42;i+=16) for (int j=z0;j<=13;j+=16) {
			int a=i,b=j;
			BelowCourt.paint(new KingdomCanvas(3,i,j,(x,y,z,state)->{
				assertTrue(((x-a|z-b)>>>4)==0 && Math.abs(x)<=42 && z>=-56 && z<=13 && y>=20 && y<70);
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@Test
	void stableAcrossChunkEdges() {
		assertEquals(draw(-48,-64),draw(-43,-57));
	}

	private static void walk(Map<BlockPos,BlockState> map,int x,int floor,int z) {
		var pos=new BlockPos(x,floor,z);
		assertTrue(map.containsKey(pos) && map.get(pos).getFluidState().isEmpty(),"Unsafe floor at "+pos);
		assertFalse(map.containsKey(pos.above()) || map.containsKey(pos.above(2)),"Blocked at "+pos);
	}

	@Test
	void landingStairAndWestBellHouse() {
		var map=draw(-48,-64);
		assertTrue(map.get(BelowCourt.LANDING).is(Blocks.LODESTONE));
		for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) walk(map,x,34,z);
		for (int z=0;z>=-41;z--) {
			int floor=34+Math.clamp(-z-33,0,4);
			for (int x=-1;x<=1;x++) {
				walk(map,x,floor,z);
				if (z<=-34 && z>=-37) assertEquals(Direction.NORTH,
						map.get(new BlockPos(x,floor,z)).getValue(BlockStateProperties.HORIZONTAL_FACING));
			}
		}
		assertTrue(map.get(BelowCourt.DIAL).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertFalse(map.containsKey(BelowCourt.DIAL.above()));
		for (int x=0;x>=-26;x--) walk(map,x,34,-30);
		for (int z=-30;z>=-35;z--) walk(map,-26,34,z);
	}

	@Test
	void moltenChannelsHaveABedAndSolidSides() {
		var map=draw(-43,-57);
		int sources=0;
		for (var entry:map.entrySet()) if (entry.getValue().is(Blocks.LAVA)) {
			sources++;
			for (var face:Direction.values()) if (face!=Direction.UP) {
				var at=entry.getKey().relative(face);
				var neighbor=map.get(at);
				assertTrue(neighbor!=null && (neighbor.is(Blocks.LAVA) || neighbor.isSolidRender()),"Open channel at "+at);
			}
		}
		assertTrue(sources>=20);
	}
}
