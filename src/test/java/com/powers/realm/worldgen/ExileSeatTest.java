package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ExileSeatTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static final BlockPos CAMP=new BlockPos(834,85,-3136);
	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void draw(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Camp cave escaped chunk");
			if (y>=72 && y<=91) cells.put(new BlockPos(x,y,z),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(int x,int y,int z) {
		var p=CAMP.offset(x,y,z);
		assertTrue(at(p).isFaceSturdy(EmptyBlockGetter.INSTANCE,p,Direction.UP),p::toString);
		var foot=at(p.above());
		assertTrue(foot.isAir() || foot.is(Blocks.CARPET.red()) || foot.is(Blocks.CARPET.white()),p::toString);
		assertTrue(at(p.above(2)).isAir(),p::toString);
	}

	private void tread(int x,int y,int z,Direction up) {
		var p=CAMP.offset(x,y,z);
		assertTrue(at(p).getBlock() instanceof StairBlock,p::toString);
		assertEquals(up,at(p).getValue(StairBlock.FACING));
		for (int i=1;i<=3;i++) assertTrue(at(p.above(i)).isAir(),p::toString);
	}

	@Test
	void campWallEndsInTurfAndTheWesternTurnStaysInRock() {
		draw(800,-3152);
		// The old iron bars cannot hang through the opening or the timber rack.
		for (int z=-15;z<=-5;z++) for (int y=1;y<=4;y++) {
			var p=CAMP.offset(-22,y,z);
			assertTrue(!at(p).is(Blocks.IRON_BARS),p::toString);
		}
		for (int z:new int[]{-12,-9}) {
			var roots=CAMP.offset(-21,3,z);
			assertTrue(at(roots).is(Blocks.HANGING_ROOTS) && at(roots.above()).is(Blocks.ROOTED_DIRT));
			assertTrue(at(roots.west().above(z==-12?2:1)).is(Blocks.GRASS_BLOCK));
		}
		var cut=CAMP.offset(-21,2,-8);
		assertTrue(at(cut).is(Blocks.SPRUCE_LOG) && at(cut).getValue(BlockStateProperties.AXIS)==Direction.Axis.X);
		for (int z=-12;z<=-8;z++) for (int x=-31;x<=-27;x++) for (int y=-4;y<=-1;y++) {
			var p=CAMP.offset(x,y,z);
			assertTrue(!at(p).is(Blocks.GRASS_BLOCK) && !at(p).is(Blocks.DIRT),p::toString);
		}
	}

	@Test
	void followBothTracksFromTheScoutToTheHiddenChair() {
		for (int cx=800;cx<=832;cx+=16) for (int cz=-3152;cz<=-3136;cz+=16) draw(cx,cz);
		for (int x=0;x>=-22;x--) walk(x,0,-11);
		for (int z=-11;z<=-4;z++) for (int x=-20;x<=-18;x++) walk(x,0,z);
		for (int z:new int[]{-7,-5}) {
			var rail=CAMP.offset(-21,2,z);
			assertEquals(RailShape.ASCENDING_WEST,at(rail).getValue(BlockStateProperties.RAIL_SHAPE));
			assertTrue(at(rail.below()).is(Blocks.OAK_LOG) && at(rail.west()).is(Blocks.SPRUCE_LOG));
		}
		for (int z=-11;z<=-10;z++) {
			walk(-22,0,z);
			for (int i=0;i<5;i++) tread(-23-i,-i,z,Direction.EAST);
		}
		for (int x=-29;x<=-28;x++) {
			for (int z=-11;z<=-9;z++) walk(x,-5,z);
			for (int i=0;i<7;i++) tread(x,-5-i,-8+i,Direction.NORTH);
		}
		for (int x=-29;x<=-10;x++) walk(x,-12,-1);
		for (int z=-2;z>=-5;z--) {
			walk(-13,-12,z);
			walk(-10,-12,z);
		}
		walk(-13,-12,-6);
		var chair=ExileSeat.CHAIR;
		assertEquals(new BlockPos(821,74,-3143),chair);
		assertTrue(at(chair).is(Blocks.SPRUCE_STAIRS));
		assertEquals(Direction.NORTH,at(chair).getValue(StairBlock.FACING));
		assertTrue(at(chair.above()).isAir() && at(chair.above(2)).isAir());
		var lectern=ExileSeat.LECTERN;
		assertEquals(new BlockPos(824,75,-3142),lectern);
		assertTrue(at(lectern.below()).is(Blocks.BARREL) && at(lectern).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(lectern).getValue(BlockStateProperties.HORIZONTAL_FACING));
		var light=chair.south(2).above(4);
		assertTrue(at(light).is(Blocks.LANTERN) && at(light).getValue(BlockStateProperties.HANGING));
		assertTrue(at(light.above()).is(Blocks.IRON_CHAIN) && at(light.above(3)).isFaceSturdy(
				EmptyBlockGetter.INSTANCE,light.above(3),Direction.DOWN));
		// Preserve the old western cistern wall and stone between these two chambers.
		for (int z=-9;z<=2;z++) {
			var rock=CAMP.offset(-6,-9,z);
			assertTrue(at(rock).isFaceSturdy(EmptyBlockGetter.INSTANCE,rock,Direction.WEST),rock::toString);
			assertTrue(at(rock.east()).is(Blocks.TUFF_BRICKS),rock::toString);
		}
	}
}
