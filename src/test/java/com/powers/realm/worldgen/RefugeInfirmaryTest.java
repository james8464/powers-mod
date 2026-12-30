package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RefugeInfirmaryTest {
	private static final Map<BlockPos,BlockState> CELLS=new HashMap<>();

	@BeforeAll static void survey() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int a=-24;a<=24;a+=16) for (int b=56;b<=88;b+=16) draw(a,b);
	}

	private static void draw(int a,int b) {
		RefugeInfirmary.paint(new KingdomCanvas(2,a,b,(x,y,z,s)->{
			var p=new BlockPos(x,y,z);
			if ((x-a|z-b)>>>4!=0 || Math.abs(x)>24 || z<63 || z>86 || y<0 || y>25)
				fail("Outside assigned plot or chunk at "+p);
			CELLS.put(p,s);
		}));
	}

	private static BlockState at(int x,int y,int z) {
		return CELLS.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	@Test void allEightLitPointsAreVisibleFromTheWhiteGate() {
		var glass=Blocks.STAINED_GLASS;
		sightline(0,11,glass.red());
		sightline(-3,10,glass.orange());
		sightline(-4,7,glass.yellow());
		sightline(-3,4,glass.green());
		sightline(0,3,glass.white());
		sightline(3,4,glass.lightBlue());
		sightline(4,7,glass.blue());
		sightline(3,10,glass.purple());
	}

	private static void sightline(int x,int y,Block colour) {
		assertTrue(at(x,y,82).is(colour));
		assertTrue(at(x,y,83).is(Blocks.SEA_LANTERN));
		for (int i=0;i<188;i++) {
			double t=i/192.0;
			var p=BlockPos.containing(.5+x*t,2.62+(y+.5-2.62)*t,58.5+24*t);
			assertTrue(at(p.getX(),p.getY(),p.getZ()).isAir(),p::toString);
		}
	}

	@Test void openVerandaConnectsTheThreeBaysAndPharmacy() {
		for (int z=63;z<=80;z++) for (int x=-2;x<=2;x++) {
			if (z==68) {
				var step=at(x,1,z);
				assertTrue(step.is(Blocks.POLISHED_DIORITE_STAIRS));
				assertEquals(Direction.SOUTH,step.getValue(BlockStateProperties.HORIZONTAL_FACING));
			}
			walk(x,z<68?0:1,z);
		}
		for (int x=-16;x<=16;x++) for (int z=71;z<=73;z++) walk(x,1,z);
		for (int x:new int[]{-15,-10,10,15}) {
			for (int z=74;z<=77;z++) walk(x,1,z);
			if (x==10) {
				walk(x,1,78);
				walk(x,1,79);
				assertTrue(at(x,3,80).is(Blocks.BREWING_STAND));
				assertTrue(at(x,2,80).is(Blocks.POLISHED_DIORITE));
				continue;
			}
			assertTrue(at(x,2,78).is(Blocks.CARPET.white()));
			var bed=x==-10?Blocks.BED.lightBlue():Blocks.BED.white();
			for (int z=79;z<=80;z++) {
				var part=at(x,2,z);
				assertTrue(part.is(bed));
				assertEquals(Direction.SOUTH,part.getValue(BlockStateProperties.HORIZONTAL_FACING));
				assertEquals(z==79?BedPart.FOOT:BedPart.HEAD,part.getValue(BlockStateProperties.BED_PART));
				assertTrue(at(x,3,z).isAir() && at(x,4,z).isAir());
			}
		}
	}

	private static void walk(int x,int y,int z) {
		assertTrue(!at(x,y,z).isAir() && at(x,y+1,z).isAir() && at(x,y+2,z).isAir(),
				()->"Blocked route at "+new BlockPos(x,y,z));
	}
}
