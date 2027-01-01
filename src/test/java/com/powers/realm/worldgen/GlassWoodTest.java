package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Cross the finished Orange chunks from the last intersection to the floor of the basin. */
class GlassWoodTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos LANDING=new BlockPos(784,90,-4576);
	private final Map<BlockPos,BlockState> blocks=new HashMap<>();
	private final Set<Long> chunks=new HashSet<>();

	private BlockState at(BlockPos pos) {
		int x=pos.getX()&~15,z=pos.getZ()&~15;
		if (chunks.add(((long)x<<32) | (z&0xffffffffL))) {
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,StoneFinish.dress(RealmAtlas.BETWEEN,(a,y,b,state)->{
				if (a<x || b<z || a>=x+16 || b>=z+16) fail("Glass Wood escaped its chunk");
				if (y<79 || y>94) return;
				var cell=new BlockPos(a,y,b);
				if (state.isAir()) blocks.remove(cell);
				else blocks.put(cell,state);
			}),Blocks.SEA_LANTERN).paint();
		}
		return blocks.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void clear(BlockPos cell) {
		assertTrue(at(cell).getCollisionShape(EmptyBlockGetter.INSTANCE,cell).isEmpty(),
				()->"Blocked at "+cell+" by "+at(cell));
	}

	private void walk(BlockPos floor) {
		var base=at(floor);
		assertTrue(base.is(Blocks.DIRT_PATH) || base.isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),
				()->"Missing footing at "+floor+" "+base);
		clear(floor.above());
		clear(floor.above(2));
	}

	private void stair(BlockPos step,Direction uphill) {
		var tread=at(step);
		assertTrue(tread.getBlock() instanceof StairBlock && tread.getValue(StairBlock.FACING)==uphill
				&& tread.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Expected "+uphill+" step at "+step+" got "+tread);
		clear(step.above());
		clear(step.above(2));
		// A player's head still overlaps the lower tread at the half-block transition.
		clear(step.relative(uphill.getOpposite()).above(2));
	}

	private BlockPos advance(BlockPos floor,Direction direction) {
		var next=floor.relative(direction);
		if (at(next.above()).getBlock() instanceof StairBlock) {
			stair(next.above(),direction);
			return next.above();
		}
		walk(next);
		return next;
	}

	@Test
	void bothStairLanesReturnToTheCompassAndTheBackChamberIsReachable() {
		for (int x=799;x<=800;x++) {
			for (int z=-4564;z>=-4566;z--) walk(new BlockPos(x,86,z));
			for (int i=0;i<7;i++) stair(new BlockPos(x,86-i,-4567-i),Direction.SOUTH);
			for (int z=-4574;z>=-4576;z--) walk(new BlockPos(x,79,z));
		}
		for (int x=799;x<=800;x++) {
			for (int y=86;y<=92;y++) assertTrue(at(new BlockPos(x,y,-4568)).isAir() || y==89,
					"Loose soil or plants above the lintel");
			assertTrue(at(new BlockPos(x,89,-4568)).is(Blocks.DARK_OAK_WOOD));
		}
		var marker=new BlockPos(801,87,-4566);
		assertTrue(at(marker).is(Blocks.LODESTONE));
		clear(marker.above());
		for (int z=-4576;z>=-4583;z--) walk(new BlockPos(801,79,z));
		for (int z=-4583;z>=-4589;z--) walk(new BlockPos(803,79,z));
		for (int x=799;x<=801;x++) walk(new BlockPos(x,79,-4576));
		for (int x=801;x<=803;x++) walk(new BlockPos(x,79,-4583));
		assertTrue(at(new BlockPos(797,80,-4580)).is(Blocks.CHEST));
		clear(new BlockPos(797,81,-4580));
		assertTrue(at(new BlockPos(805,80,-4580)).is(Blocks.LOOM));
		assertTrue(at(new BlockPos(803,81,-4592)).is(Blocks.STAINED_GLASS.red()));
	}

	@Test
	void portersWalkClimbsFromCoppercrossWithoutJumping() {
		var floor=new BlockPos(814,79,-4541);
		walk(floor);
		for (int d=326;d<=360;d++) {
			floor=advance(floor,Direction.NORTH);
			for (int u=GlassWood.trail(d-1);u<GlassWood.trail(d);u++)
				floor=advance(floor,Direction.WEST);
		}
		assertEquals(LANDING,floor);
	}

	@Test
	void fiveSouthFacingTreadsLeadDownToTheCentreAndBack() {
		walk(LANDING);
		for (int i=0;i<5;i++) stair(LANDING.north(i+1).below(i),Direction.SOUTH);
		for (int z=-4582;z>=-4589;z--) walk(new BlockPos(784,85,z));
	}

	@Test
	void bothRubbingsSurviveTheFinalStoneGradient() {
		for (int sign:new int[]{-1,1}) {
			var centre=new BlockPos(784,85,-4589);
			for (int i=1;i<=4;i++) walk(centre.offset(i*sign,0,0));
			var mark=centre.offset(4*sign,0,-2);
			walk(mark.south());
			walk(mark);
			assertTrue(at(mark).is(Blocks.CHISELED_POLISHED_BLACKSTONE),()->"Lost "+mark+" to "+at(mark));
			var sill=centre.offset(10*sign,6,0);
			assertTrue(at(sill).is(Blocks.GOLD_BLOCK));
			for (int i=1;i<=3;i++) assertTrue(at(sill.above(i)).is(Blocks.GLASS));
		}
	}

	@Test
	void theBellCanBeReachedFromTheEastSideOfTheLanding() {
		for (int i=0;i<=4;i++) walk(LANDING.east(i));
		var bell=new BlockPos(788,92,-4579);
		var footing=bell.south().below(2);
		walk(footing.south());
		walk(footing);
		assertTrue(at(bell).is(Blocks.BELL),()->"No bell in reach at "+bell);
	}
}
