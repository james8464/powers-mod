package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.IRON_DOOR;
import static net.minecraft.world.level.block.Blocks.LEVER;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.junit.jupiter.api.Assertions.*;

class BeaconLabTest {
	private static final Map<Long,BlockState> lab=new HashMap<>();

	@BeforeAll static void generate() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (int x=1552;x<=1664;x+=16) for (int z=-48;z<=64;z+=16) {
			int sx=x,sz=z;
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				if (a<sx || a>sx+15 || b<sz || b>sz+15)
					fail("Outside its chunk at "+a+","+y+","+b);
				if (y<85) return;
				long key=BlockPos.asLong(a,y,b);
				if (state.isAir()) lab.remove(key);
				else lab.put(key,state);
			},SEA_LANTERN).paint();
		}
	}

	private static BlockState at(int x,int y,int z) {
		return lab.getOrDefault(BlockPos.asLong(x,y,z),AIR.defaultBlockState());
	}

	private static void free(int x,int y,int z) {
		for (int dy=1;dy<=2;dy++) {
			var b=at(x,y+dy,z);
			if (!b.isAir()) fail("Blocked by "+b+" at "+x+","+(y+dy)+","+z);
		}
		if (at(x,y,z).isAir()) fail("No floor at "+x+","+y+","+z);
	}

	private static void walk(int x,int z,int endX,int endZ) {
		do {
			free(x,86,z);
			if (x==endX && z==endZ) break;
			x+=Integer.compare(endX,x);
			z+=Integer.compare(endZ,z);
		} while (true);
	}

	@Test void pierAndBothEntrancesMeetTheActualInfiltrationRoute() {
		walk(1608,-45,1608,-18);
		walk(1608,-18,1630,-18);
		walk(1635,62,1635,42);
		for (int s=-1;s<=1;s++) {
			walk(1646,42+s,1572,42+s);
			walk(1572+s,42,1572+s,-17);
			walk(1630+s,42,1630+s,-12);
			walk(1630,-12+s,1572,-12+s);
			walk(1608+s,-12,1608+s,-8);
		}
		walk(1572,1,1569,1);
		assertTrue(at(1646,86,42).is(CHISELED_STONE_BRICKS));
	}

	@Test void allElevenSwitchesArePresentOnTheirCorrectSupport() {
		for (int x=1606;x<=1610;x++) {
			assertTrue(at(x,87,-7).is(LEVER));
			assertEquals(Direction.NORTH,at(x,87,-7).getValue(HORIZONTAL_FACING));
			assertFalse(at(x,87,-6).isAir());
		}
		for (int z=-19;z<=31;z+=10) {
			assertTrue(at(1568,88,z).is(LEVER),"at z="+z);
			assertEquals(Direction.EAST,at(1568,88,z).getValue(HORIZONTAL_FACING));
			assertFalse(at(1567,88,z).isAir());
			for (int y=87;y<=88;y++) assertTrue(at(1567,y,z-1).is(IRON_DOOR));
			free(1564,86,z);
		}
		free(1608,93,8);
	}

	@Test void fiveFlightsHaveHeadroomAndContinuousSteps() {
		walk(1638,-7,1638,-15);
		for (int h=0;h<60;h+=12) {
			int s=h%24==0?1:-1;
			for (int x=1637;x<=1651;x++) free(x,86+h,-21+s*7);
			for (int j=1;j<=12;j++) {
				int x=1644-6*s, y=86+h+j, z=-21+s*(6-j);
				free(x,y,z);
				assertInstanceOf(StairBlock.class,at(x,y,z).getBlock(),()->x+" "+y+" "+z);
				assertEquals(s==1?Direction.NORTH:Direction.SOUTH,at(x,y,z).getValue(HORIZONTAL_FACING));
				assertTrue(at(x,y+3,z).isAir(),()->"Low lintel at "+x+" "+y+" "+z);
			}
		}
		for (int x=1627;x<=1639;x++) free(x,122,-28);
		for (int z=-28;z<=-21;z++) free(1627,122,z);
		for (int x=1635;x<=1639;x++) free(x,110,-14);
		for (int z=-31;z>=-38;z--) free(1644,98,z);
	}
}
