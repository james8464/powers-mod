package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SeaDeskTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> draw(int left,int north) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int x=left;x<=8;x+=16) for (int z=north;z<=929;z+=16) {
			int u=x,v=z;
			new RealmLandscape(RealmAtlas.BETWEEN,u,v,(a,y,b,state)->{
				if (a<u || a>=u+16 || b<v || b>=v+16) fail("Escaped sea chunk");
				if (a>=-84 && a<=8 && b>=906 && b<930)
					assertNull(cells.put(new BlockPos(a,y,b),state));
			},Blocks.SEA_LANTERN).paint();
		}
		return cells;
	}

	@Test
	void boardAndSeatsReflectAtTheTopOfTheGlass() {
		var cells=draw(-96,896);
		assertEquals(cells,draw(-92,902));
		assertEquals(new BlockPos(-64,68,920),SeaDesk.BOARD);
		assertEquals(new BlockPos(-60,65,922),SeaDesk.LEFT);
		assertEquals(new BlockPos(-60,65,918),SeaDesk.RIGHT);
		for (int z=918;z<=922;z++) {
			for (int y=67;y<=70;y++) {
				assertTrue(cells.get(new BlockPos(-64,y,z)).is(Blocks.OAK_PLANKS));
				assertEquals(StillMirrorBlock.reflection(StillMirrorBlock.fragment(Blocks.OAK_PLANKS)),
						cells.get(new BlockPos(-64,129-y,z)));
			}
			if (z==918 || z==922) {
				assertTrue(cells.get(new BlockPos(-64,66,z)).is(Blocks.BIRCH_FENCE));
				for (int y=65;y<=66;y++)
					assertEquals(cells.get(new BlockPos(-64,y,z)),cells.get(new BlockPos(-64,129-y,z)));
			}
		}
		for (var pos:new BlockPos[]{SeaDesk.LEFT,SeaDesk.RIGHT}) {
			var seat=cells.get(pos);
			assertTrue(seat.is(Blocks.POLISHED_ANDESITE_STAIRS));
			assertEquals(Direction.EAST,seat.getValue(StairBlock.FACING));
			assertEquals(Half.BOTTOM,seat.getValue(StairBlock.HALF));
			assertEquals(seat.setValue(StairBlock.HALF,Half.TOP),cells.get(pos.below()));
		}
	}

	@Test
	void clearWalkFromReturnStoneBetweenSeatsAndAroundNorthEndToBreach() {
		var cells=draw(-96,896);
		assertEquals(new BlockPos(-66,64,912),SeaDesk.BREACH);
		for (int x=-81;x<=8;x++) for (int z=907;z<=929;z++) {
			var floor=new BlockPos(x,64,z);
			assertTrue(cells.get(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
			boolean approach=x>=-62 && z>=919 && z<=921;
			boolean turn=x==-62 && z>=912 && z<919 || z==912 && x>=-66 && x<=-62;
			boolean stage=Math.abs(x+66)<=5 && Math.abs(z-912)<=5;
			if (!approach && !turn && !stage) continue;
			if (!floor.equals(StillSea.RETURN_STONE)) assertEquals(StillMirrorBlock.surface(),cells.get(floor));
			for (int y=1;y<=9;y++) assertNull(cells.get(floor.above(y)),floor::toString);
		}
	}
}
