package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class UnionSluiceTest {
	private static Map<BlockPos,BlockState> drain;

	@BeforeAll static void assemble() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		drain=draw(16,96);
	}

	private static Map<BlockPos,BlockState> draw(int west,int north) {
		var map=new HashMap<BlockPos,BlockState>();
		for (int a=west;a<=88;a+=16) for (int b=north;b<=194;b+=16) {
			int left=a,top=b;
			UnionSluice.paint(new KingdomCanvas(6,left,top,(x,y,z,s)->{
				if (((x-left|z-top)>>>4)!=0) fail("Escaped chunk");
				boolean inside=x>=19 && x<=85 && z>=102 && z<=117;
				boolean outside=x>=72 && x<=88 && z>=178 && z<=194;
				if (!inside && !outside && (x<77 || x>83 || z<118 || z>177 || y> -6))
					fail("Foundation intrusion at "+new BlockPos(x,y,z));
				map.put(new BlockPos(x,y,z),s);
			}));
		}
		return map;
	}

	private static BlockState at(int x,int y,int z) {
		return drain.getOrDefault(new BlockPos(x,y,z),(y<0 ? Blocks.STONE : y==0 ? Blocks.GRASS_BLOCK : Blocks.AIR)
				.defaultBlockState());
	}

	private static void walk(int x,int y,int z) {
		assertTrue(at(x,y,z).isSolidRender(),()->"No dry ground at "+new BlockPos(x,y,z));
		for (int h=1;h<=3;h++) if (!at(x,y+h,z).isAir()) fail("Obstruction at "+new BlockPos(x,y+h,z));
	}

	@Test void dryShouldersAndBothFullHeightClimbsThroughSolidTerrain() {
		for (int z=187;z<=194;z++) walk(80,0,z);
		ladder(80,186,Direction.NORTH);
		walk(80,-12,185);
		for (int z=108;z<=185;z++) {
			walk(79,-12,z);
			walk(81,-12,z);
		}
		for (int x=29;x<=79;x++) {
			walk(x,-12,108);
			walk(x,-12,106);
		}
		walk(29,-12,107);
		ladder(28,107,Direction.EAST);
		for (int z=107;z<=114;z++) walk(27,0,z);
	}

	private static void ladder(int x,int z,Direction d) {
		for (int y=-11;y<=0;y++) {
			var rung=at(x,y,z);
			assertTrue(rung.is(Blocks.LADDER));
			assertEquals(d,rung.getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(at(x-d.getStepX(),y,z-d.getStepZ()).isSolidRender());
		}
		for (int h=1;h<=3;h++) assertTrue(at(x,h,z).isAir());
	}

	@Test void drySwitchLandingLightsBothSidesOfSolidSupport() {
		assertEquals(new BlockPos(-2224,74,2216),UnionSluice.SWITCH);
		var lever=at(80,-10,104);
		assertTrue(lever.is(Blocks.LEVER));
		assertEquals(AttachFace.WALL,lever.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.SOUTH,lever.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertFalse(lever.getValue(BlockStateProperties.POWERED));
		assertTrue(at(80,-10,103).is(Blocks.CHISELED_COPPER.waxed().weathered()));
		assertTrue(at(79,-10,103).is(Blocks.REDSTONE_LAMP));
		assertTrue(at(81,-10,103).is(Blocks.REDSTONE_LAMP));
		for (int z=105;z<=108;z++) walk(80,-12,z);
		assertTrue(at(83,-2,107).is(Blocks.LADDER));
		assertTrue(at(83,0,107).is(Blocks.COPPER_GRATE.waxed().weathered()));
	}

	@Test void sealedChannelTurnsUnderTheJunctionIndependentOfChunkCuts() {
		assertEquals(drain,draw(9,101));
		for (int z=107;z<=183;z++) assertTrue(at(80,z<109 ? -13 : -12,z).is(Blocks.WATER));
		for (int x=31;x<80;x++) assertTrue(at(x,x>78 ? -13 : -12,107).is(Blocks.WATER));
		for (var e:drain.entrySet()) {
			if (!e.getValue().is(Blocks.WATER)) continue;
			for (var side:Direction.values()) {
				if (side==Direction.UP) continue;
				var n=drain.get(e.getKey().relative(side));
				assertTrue(n!=null && (n.isSolidRender() || n.is(Blocks.WATER)),
						()->"Uncontained water at "+e.getKey()+" toward "+side);
			}
		}
	}
}
