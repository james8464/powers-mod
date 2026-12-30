package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CinderYardTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> plot(int ox,int oz) {
		var grid=new HashMap<BlockPos,BlockState>();
		for (int a=-80;a<=80;a+=16) for (int b=0;b<=80;b+=16) {
			int u=a-Math.floorMod(ox,16),v=b-Math.floorMod(oz,16);
			CinderYard.paint(new KingdomCanvas(5,u,v,(x,y,z,state)-> {
				if (x<u || x>u+15 || z<v || z>v+15 || Math.abs(x)>55 || z<16 || z>61 || y< -7 || y>23)
					fail("Escaped plot at "+new BlockPos(x,y,z));
				grid.put(new BlockPos(x,y,z),state);
			}));
		}
		return grid;
	}

	private static final Map<BlockPos,BlockState> GRID=plot(-7384,-3072);

	private static BlockState at(BlockPos q) {
		return GRID.getOrDefault(q,(q.getY()<=0?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState());
	}

	private static BlockState at(int x,int y,int z) {
		return at(new BlockPos(x,y,z));
	}

	private static boolean solid(BlockPos q) {
		return at(q).isFaceSturdy(EmptyBlockGetter.INSTANCE,q,Direction.UP);
	}

	@Test
	void freestandingLinksAndHandLaidPavingDoNotDependOnChunkEdges() {
		assertEquals(GRID,plot(0,0));
		assertEquals(GRID,plot(5,13));
	}

	@Test
	void anOpenProcessionReachesTheBellAndAllThreeGateBearings() {
		assertEquals(new BlockPos(-7379,86,-3032),CinderYard.HORN);
		var bell=at(5,2,40);
		assertTrue(bell.is(Blocks.BELL));
		assertEquals(BellAttachType.FLOOR,bell.getValue(BellBlock.ATTACHMENT));
		assertEquals(Direction.WEST,bell.getValue(BellBlock.FACING));
		assertTrue(at(5,1,40).is(Blocks.CHISELED_POLISHED_BLACKSTONE));
		for (int z=16;z<=61;z++) {
			for (int x=-3;x<=3;x++) {
				var q=new BlockPos(x,0,z);
				assertTrue(solid(q),q::toString);
				for (int y=1;y<=4;y++) assertTrue(at(q.above(y)).isAir(),q::toString);
			}
		}
		for (int z=39;z<=41;z++) {
			assertTrue(solid(new BlockPos(4,0,z)));
			for (int y=1;y<=3;y++) assertTrue(at(4,y,z).isAir());
		}
		for (int x=-20;x<=20;x++) for (int y=4;y<=9;y++) clearTo(40,x,y);
		for (int x:new int[]{-14,0,14}) clearTo(30,x,9);
	}

	private static void clearTo(int start,int targetX,int targetY) {
		for (int i=0;i<=160;i++) {
			double t=i/160.;
			var q=BlockPos.containing(.5+targetX*t,2.62+(targetY+.5-2.62)*t,start+.5-40*t);
			if (q.getZ()>=16 && !at(q).isAir()) fail("Blocked sight at "+q);
		}
	}

	@Test
	void allFireIsOnSoulSoilAwayFromTheAisleAndTheLowCupsAreGrated() {
		int count=0;
		for (var entry:GRID.entrySet()) {
			var q=entry.getKey();
			var s=entry.getValue();
			if (s.is(Blocks.FIRE) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK)) fail("Hazard at "+q);
			if (s.is(Blocks.SOUL_FIRE)) {
				assertTrue(Math.abs(q.getX())>=7 && at(q.below()).is(Blocks.SOUL_SOIL),q::toString);
				count++;
			}
			if (s.is(Blocks.SOUL_LANTERN) || s.is(Blocks.LANTERN)) {
				var support=s.getValue(BlockStateProperties.HANGING)?q.above():q.below();
				assertTrue(!at(support).isAir(),q::toString);
			}
		}
		assertTrue(count>=40);
		assertTrue(at(7,0,45).is(Blocks.SOUL_FIRE));
		assertTrue(at(7,0,44).is(Blocks.COPPER_GRATE.waxed().weathered()));
		assertTrue(at(-7,1,18).is(Blocks.SOUL_FIRE));
		assertTrue(at(23,-3,24).isAir());
	}

	@Test
	void theCartRailHasRealSlopesAndTheMillLandingIsClear() {
		int rails=0;
		for (var e:GRID.entrySet()) if (e.getValue().is(Blocks.RAIL)) {
			var q=e.getKey();
			assertTrue(solid(q.below()),q::toString);
			if (e.getValue().getValue(BlockStateProperties.RAIL_SHAPE)==RailShape.ASCENDING_SOUTH) {
				assertTrue(solid(q.south()) && at(q.south().above()).is(Blocks.RAIL),q::toString);
			}
			rails++;
		}
		assertEquals(16,rails);
		assertEquals(RailShape.NORTH_EAST,at(-13,5,47).getValue(BlockStateProperties.RAIL_SHAPE));
		for (int i=0;i<6;i++) {
			var q=new BlockPos(41+i,1+i,27);
			assertEquals(Direction.EAST,at(q).getValue(StairBlock.FACING));
			assertTrue(at(q.above()).isAir() && at(q.above(2)).isAir(),q::toString);
		}
		assertTrue(solid(new BlockPos(47,6,27)) && at(47,7,27).isAir());
		assertTrue(at(-47,1,43).is(Blocks.BLAST_FURNACE));
		assertTrue(at(23,1,42).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(23,1,43).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(19,2,47).is(Blocks.CAKE));
	}
}
