package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BlackPassageTest {
	private static Map<BlockPos,BlockState> court;

	@BeforeAll static void prepare() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		court=draw(-48,-24);
	}

	private static Map<BlockPos,BlockState> draw(int left,int north) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int i=left;i<=34;i+=16) for (int j=north;j<=48;j+=16) {
			int a=i,b=j;
			BlackPassage.paint(new KingdomCanvas(0,a,b,(x,y,z,state)->{
				if ((x-a|z-b)>>>4!=0) fail("Escaped chunk at "+new BlockPos(x,y,z));
				if (Math.abs(x)>34 || y< -5 || y>30 || z< -15 || z>48) fail("Escaped passage");
				cells.put(new BlockPos(x,y,z),state);
			}));
		}
		return cells;
	}

	// Simulate the solid rock behind the sculpted hall. Only explicitly removed stone is open.
	private static BlockState at(int x,int y,int z) {
		return court.getOrDefault(new BlockPos(x,y,z),Blocks.DEEPSLATE.defaultBlockState());
	}

	private static void clear(int x,int y,int z,int height) {
		for (int h=1;h<=height;h++) {
			var position=new BlockPos(x,y+h,z);
			assertTrue(at(x,y+h,z).isAir(),()->"Blocked at "+position);
		}
	}

	private static void walk(int x,int y,int z) {
		assertTrue(court.containsKey(new BlockPos(x,y,z)) && at(x,y,z).isSolidRender(),
				()->"Missing tread "+new BlockPos(x,y,z));
		clear(x,y,z,3);
	}

	@Test void landingAndSevenWideProcessionOpenUpToTheThrone() {
		assertTrue(at(0,0,39).is(Blocks.LODESTONE));
		for (int x=-2;x<=2;x++) for (int z=37;z<=41;z++) {
			walk(x,0,z);
			clear(x,0,z,8);
		}
		for (int x=-3;x<=3;x++) {
			assertTrue(at(x,0,-15).is(Blocks.POLISHED_BLACKSTONE_BRICKS));
			clear(x,0,-15,9);
			for (int z=-15;z<=39;z++) {
				walk(x,0,z);
				clear(x,0,z,5);
			}
		}
	}

	@Test void twoWideFlightsTurnIntoTheLookoutAndReachTheCopperSeal() {
		for (int z=17;z<=18;z++) {
			for (int x=4;x<=15;x++) walk(x,0,z);
			for (int x=7;x<=19;x++) walk(x,10,z);
		}
		for (int z=9;z<=10;z++) for (int x=14;x<=19;x++) walk(x,5,z);
		for (int x=14;x<=15;x++) {
			walk(x,0,16);
			walk(x+4,10,16);
			for (int n=1;n<=5;n++) {
				step(x,n,16-n,Direction.NORTH);
				step(x+4,5+n,10+n,Direction.SOUTH);
			}
		}
		assertTrue(at(6,11,17).is(Blocks.CHISELED_COPPER.waxed().unaffected()));
		for (int x=0;x<=7;x++) assertTrue(at(x,12,18).isAir());
	}

	private static void step(int x,int y,int z,Direction uphill) {
		var tread=at(x,y,z);
		assertTrue(tread.is(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS));
		assertEquals(uphill,tread.getValue(BlockStateProperties.HORIZONTAL_FACING));
		clear(x,y,z,3);
	}

	@Test void lampsHangFromMetalAndTheTwinPanelsAreDry() {
		assertEquals(court,draw(-39,-25));
		for (var entry:court.entrySet()) {
			var state=entry.getValue();
			assertTrue(state.getFluidState().isEmpty());
			assertFalse(state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.AMETHYST_BLOCK));
			if (state.is(Blocks.LANTERN) && state.getValue(BlockStateProperties.HANGING)) {
				var chain=court.get(entry.getKey().above());
				assertTrue(chain!=null && (chain.is(Blocks.IRON_CHAIN) || chain.is(Blocks.COPPER_GRATE.waxed().exposed())));
			}
		}
		for (int x=-6;x<=6;x+=12) for (int y=2;y<=14;y++) {
			assertTrue(at(x,y,-14).is(Blocks.STAINED_GLASS.orange()) || at(x,y,-14).is(Blocks.STAINED_GLASS.yellow()));
			assertTrue(at(x,y,-15).getLightEmission()>=14);
		}
		for (int z=-6;z<=10;z+=16) {
			int h=z==-6 ? 10 : 9;
			assertTrue(at(0,h-2,z).is(Blocks.LANTERN));
			for (int y=h;y<=21;y++) assertFalse(at(0,y,z).isAir());
		}
	}
}
