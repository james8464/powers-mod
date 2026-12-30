package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RiverYardTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> plot(int ox,int oz) {
		var grid=new HashMap<BlockPos,BlockState>();
		for (int a=-80;a<=80;a+=16) for (int b=-48;b<=48;b+=16) {
			int u=a-Math.floorMod(ox,16),v=b-Math.floorMod(oz,16);
			RiverYard.paint(new KingdomCanvas(5,u,v,(x,y,z,state)-> {
				if (x<u || x>u+15 || z<v || z>v+15 || Math.abs(x)>60 || Math.abs(z)>32 || y<0 || y>30)
					fail("Out of plot at "+new BlockPos(x,y,z));
				grid.put(new BlockPos(x,y,z),state);
			}));
		}
		return grid;
	}

	private static final Map<BlockPos,BlockState> YARD=plot(-6504,-3072);

	private static BlockState at(BlockPos q) {
		return YARD.getOrDefault(q,(q.getY()==0?Blocks.GRASS_BLOCK:Blocks.AIR).defaultBlockState());
	}

	private static BlockState at(int x,int y,int z) {
		return at(new BlockPos(x,y,z));
	}

	private static boolean solid(BlockPos q) {
		return at(q).isFaceSturdy(EmptyBlockGetter.INSTANCE,q,Direction.UP);
	}

	@Test
	void wholeWorksiteIsIndependentOfChunkAlignment() {
		assertEquals(YARD,plot(0,0));
		assertEquals(YARD,plot(5,13));
	}

	@Test
	void cartsAndBothFlanksStayOpenFromTheBridgeToThePortal() {
		for (int z=-32;z<=32;z++) for (int x:new int[]{-8,-2,-1,0,1,2,8}) {
			var q=new BlockPos(x,0,z);
			assertTrue(at(q).is(Blocks.DIRT_PATH) || solid(q),q::toString);
			for (int i=1;i<=(Math.abs(x)<=2?29:3);i++)
				if (!at(q.above(i)).isAir()) fail("Sight line blocked at "+q.above(i));
		}
		for (int x=-14;x<=13;x++) for (int z=-1;z<=1;z++)
			assertTrue(at(x,1,z).isAir() && at(x,2,z).isAir());
		assertTrue(at(-17,5,2).is(Blocks.STRIPPED_SPRUCE_WOOD));
		assertTrue(at(-17,4,2).isAir());
		assertTrue(at(-17,6,2).is(Blocks.OBSIDIAN));
		assertTrue(at(31,1,10).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(-35,1,-22).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(-43,1,24).is(Blocks.BLAST_FURNACE));
		assertTrue(at(30,1,-22).is(Blocks.CARTOGRAPHY_TABLE));
	}

	@Test
	void everyStrapFollowsSolidBackingAcrossBothSlopes() {
		int rails=0,climbs=0;
		for (var entry:YARD.entrySet()) {
			if (!entry.getValue().is(Blocks.RAIL)) continue;
			var q=entry.getKey();
			assertTrue(solid(q.below()),q::toString);
			rails++;
			var rising=switch (entry.getValue().getValue(BlockStateProperties.RAIL_SHAPE)) {
				case ASCENDING_NORTH -> Direction.NORTH;
				case ASCENDING_SOUTH -> Direction.SOUTH;
				case ASCENDING_EAST -> Direction.EAST;
				case ASCENDING_WEST -> Direction.WEST;
				default -> null;
			};
			if (rising==null) continue;
			climbs++;
			assertTrue(solid(q.relative(rising)),q::toString);
			assertTrue(at(q.relative(rising).above()).is(Blocks.RAIL),q::toString);
		}
		assertEquals(128,rails);
		assertEquals(80,climbs);
	}

	@Test
	void noUnsupportedLampsOrBlockedSupplyChests() {
		for (var entry:YARD.entrySet()) {
			var q=entry.getKey();
			var s=entry.getValue();
			if (s.is(Blocks.CHEST)) assertTrue(at(q.above()).isAir(),q::toString);
			if (!s.is(Blocks.SOUL_LANTERN) && !s.is(Blocks.LANTERN)) continue;
			var support=s.getValue(BlockStateProperties.HANGING)?q.above():q.below();
			assertTrue(!at(support).isAir(),q::toString);
		}
		for (int side:new int[]{-1,1}) for (int z:new int[]{-28,-18,-9,5,17,28}) {
			assertTrue(at(5*side,1,z).is(Blocks.POLISHED_BASALT));
			assertTrue(at(5*side,3,z).is(Blocks.NETHER_BRICK_FENCE));
			var lamp=at(3*side,Math.abs(z)==28?6:5,z);
			assertTrue(lamp.is(Blocks.SOUL_LANTERN) && lamp.getValue(BlockStateProperties.HANGING));
		}
	}

	@Test
	void signalCanBeReachedOnFootAndSightedAcrossItsActualGeneratedApron() {
		var target=RiverYard.BUTTON;
		assertEquals(new BlockPos(-6491,88,-3078),target);
		var grid=new HashMap<BlockPos,BlockState>();
		new RealmLandscape(RealmAtlas.BETWEEN,target.getX()&~15,target.getZ()&~15,
				(x,y,z,s)->grid.put(new BlockPos(x,y,z),s),Blocks.SEA_LANTERN).paint();
		var button=grid.get(target);
		assertTrue(button.is(Blocks.POLISHED_BLACKSTONE_BUTTON));
		assertEquals(AttachFace.WALL,button.getValue(BlockStateProperties.ATTACH_FACE));
		assertEquals(Direction.WEST,button.getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(grid.get(target.east()).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		for (int i=1;i<=3;i++) for (int j=-1;j<=1;j++) {
			var q=target.offset(-i,-2,j);
			assertTrue(grid.get(q).isFaceSturdy(EmptyBlockGetter.INSTANCE,q,Direction.UP),q::toString);
			for (int h=1;h<=4;h++) assertTrue(grid.getOrDefault(q.above(h),Blocks.AIR.defaultBlockState()).isAir(),q::toString);
		}
		for (int x=0;x<=12;x++) for (int z=-7;z<=-5;z++)
			assertTrue(at(x,1,z).isAir() && at(x,2,z).isAir());
		for (int i=0;i<=6;i++) {
			var q=target.offset(1+i,1+i/2,0);
			var dust=grid.get(q);
			assertTrue(dust.is(Blocks.REDSTONE_WIRE),q::toString);
			assertEquals(i%2==1?RedstoneSide.UP:RedstoneSide.SIDE,dust.getValue(BlockStateProperties.EAST_REDSTONE));
			assertTrue(grid.get(q.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,q.below(),Direction.UP));
		}
		assertTrue(grid.get(target.offset(8,4,0)).is(Blocks.REDSTONE_LAMP));
	}
}
