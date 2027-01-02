package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.WATER;
import static org.junit.jupiter.api.Assertions.*;

class FrostClimbTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState> voxels = new HashMap<>();

	private void survey(int minX,int maxX,int minZ,int maxZ) {
		for (int x=minX&~15;x<=maxX;x+=16) for (int z=minZ&~15;z<=maxZ;z+=16)
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(a,y,b,state)->{
				if (a>=minX && a<=maxX && b>=minZ && b<=maxZ && y>=64)
					voxels.put(BlockPos.asLong(a,y,b),state);
			},SEA_LANTERN).paint();
	}

	private BlockState at(int x,int y,int z) {
		return voxels.getOrDefault(BlockPos.asLong(x,y,z),AIR.defaultBlockState());
	}

	private void material(int x,int y,int z,Block block) {
		assertEquals(block,at(x,y,z).getBlock(),()->x+" "+y+" "+z);
	}

	@Test void theBurnStaysOnTheShouldersAndTheChainsReachTheSky() {
		survey(-42,57,2105,2182);
		int vents=0;
		for (var entry:voxels.entrySet()) {
			var p=BlockPos.of(entry.getKey());
			var state=entry.getValue();
			assertFalse(state.is(net.minecraft.world.level.block.Blocks.FIRE) || state.is(net.minecraft.world.level.block.Blocks.LAVA));
			if (!state.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)) continue;
			vents++;
			assertTrue(Math.abs(p.getX()-8)>=10);
			assertFalse(at(p.getX(),p.getY()-1,p.getZ()).isAir());
		}
		assertTrue(vents>=6 && vents<=80,"Glacier vent count "+vents);
		for (int y=172;y<300;y++) {
			boolean west=false,east=false;
			for (int i=-6;i<=6;i++) for (int j=-2;j<=2;j++) {
				west|=!at(-29+i,y,2151+j).isAir();
				east|=!at(42+i,y,2142+j).isAir();
			}
			assertTrue(west && east,"Broken sky chain at "+y);
		}
	}

	@Test void theThreeWideApproachAndTheStairsBelowHaveWorkingHeadroom() {
		survey(7,19,2098,2211);
		for (int z=2098;z<=2193;z++) {
			int y=168+BeyondSpires.walk(z-2098);
			for (int x=7;x<=9;x++) {
				assertFalse(at(x,y,z).isAir(),"Hole in bridge at "+x+" "+z);
				if (z>2098 && BeyondSpires.walk(z-2099)<y-168)
					assertEquals(Direction.SOUTH,at(x,y,z).getValue(BlockStateProperties.HORIZONTAL_FACING));
				for (int h=1;h<=2;h++) material(x,y+h,z,AIR);
			}
		}
		for (int z=2201;z<=2209;z++) for (int x=17;x<=19;x++) {
			int y=168-(z-2201);
			material(x,y,z,SPRUCE_STAIRS);
			assertEquals(Direction.NORTH,at(x,y,z).getValue(BlockStateProperties.HORIZONTAL_FACING));
			for (int h=1;h<=2;h++) material(x,y+h,z,AIR);
		}
	}

	@Test void thePoolCatchesTheWholeFallAndTheEastTunnelGetsYouHome() {
		survey(1,23,2209,2273);
		for (int z=2228;z<=2248;z++) for (int x=3;x<=13;x++) {
			for (int y=124;y<=125;y++) material(x,y,z,WATER);
			for (int y=126;y<=171;y++) material(x,y,z,AIR);
		}
		for (int z=2212;z<=2229;z++) {
			material(20,125,z,POLISHED_DIORITE);
			for (int y=127;y<=128;y++) material(20,y,z,AIR);
		}
		for (int y=126;y<=168;y++) {
			material(20,y,2211,LADDER);
			assertEquals(Direction.SOUTH,at(20,y,2211).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertFalse(at(20,y,2210).isAir(),"Missing ladder backing at "+y);
		}
		for (int y=169;y<=170;y++) {
			material(20,y,2211,AIR);
			material(20,y,2210,AIR);
			material(21,y,2210,AIR);
			material(21,y,2209,AIR);
		}
		int previous=125;
		for (int z=2249;z<=2273;z++) {
			int peak=144;
			while (peak>=64 && at(8,peak,z).isAir()) peak--;
			assertTrue(Math.abs(previous-peak)<16,"Cliff at "+z+" from "+previous+" to "+peak);
			previous=peak;
		}
	}
}
