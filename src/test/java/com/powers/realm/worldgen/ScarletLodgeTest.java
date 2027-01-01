package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScarletLodgeTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> draw(int x0,int z0) {
		var out=new HashMap<BlockPos,BlockState>();
		for (int i=x0;i<=28;i+=16) for (int j=z0;j<=18;j+=16) {
			int a=i,b=j;
			ScarletLodge.paint(new KingdomCanvas(0,i,j,(x,y,z,state)->{
				assertTrue(((x-a|z-b)>>>4)==0 && Math.abs(x)<=28 && z>=-38 && z<=18);
				var pos=new BlockPos(x,y,z);
				if (state.isAir()) out.remove(pos);
				else out.put(pos,state);
			}));
		}
		return out;
	}

	@Test
	void stableAcrossChunkEdges() {
		assertEquals(draw(-32,-48),draw(-35,-41));
	}

	private static void clear(Map<BlockPos,BlockState> map,int x,int y,int z) {
		for (int i=y;i<=y+1;i++) assertFalse(map.containsKey(new BlockPos(x,i,z)));
	}

	@Test
	void musicRoomAndUpstairsRemainAccessible() {
		var map=draw(-32,-48);
		var note=ScarletLodge.NOTE.subtract(ScarletWood.CENTRE).above(83);
		assertTrue(map.get(note).is(Blocks.NOTE_BLOCK));
		assertTrue(map.get(note.east()).is(Blocks.CHEST));
		assertFalse(map.containsKey(note.above()));
		assertFalse(map.containsKey(note.east().above()));
		assertTrue(map.get(new BlockPos(0,85,2)).is(Blocks.DARK_OAK_DOOR));
		for (int z=1;z>=-15;z--) clear(map,0,85,z);
		for (int x=-5;x<=0;x++) clear(map,x,85,-15);
		clear(map,-5,85,-16);
		clear(map,-5,85,-17);
		assertTrue(map.get(new BlockPos(-19,85,-9)).is(Blocks.CAMPFIRE));
		for (int x=0;x<=7;x++) clear(map,x,85,-4);
		for (int i=0;i<8;i++) {
			assertTrue(map.get(new BlockPos(7,85+i,-5-i)).is(Blocks.SPRUCE_STAIRS));
			clear(map,7,86+i,-5-i);
		}
		clear(map,7,93,-13);
		for (int x=-5;x<=7;x++) clear(map,x,93,-14);
		clear(map,-5,93,-15);
		assertEquals(BedPart.HEAD,map.get(note.above(8)).getValue(BlockStateProperties.BED_PART));
		assertEquals(BedPart.FOOT,map.get(note.above(8).south()).getValue(BlockStateProperties.BED_PART));
	}
}
