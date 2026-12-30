package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FrostStudioTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos, BlockState> room = new HashMap<>();

	@BeforeEach
	void excavate() {
		// Actual chunk boundaries at the summit, relative to (8,168,2208).
		for (int x : new int[]{-24,-8,8}) for (int z : new int[]{-16,0}) {
			FrostStudio.paint(new KingdomCanvas(4,x,z,(a,y,b,state) -> {
				if (a < x || a >= x+16 || b < z || b >= z+16) fail("Write crossed chunk boundary");
				if (Math.abs(a)>14 || Math.abs(b)>11 || y < -17 || y >= 0) fail("Studio crossed into house");
				room.put(new BlockPos(a,y,b),state);
			}));
		}
	}

	private BlockState at(int x, int y, int z) {
		var p = new BlockPos(x,y,z);
		var state = room.get(p);
		assertNotNull(state, () -> "Unfinished cell in rock at " + p);
		return state;
	}

	private void walk(int x, int z) {
		assertTrue(at(x,-8,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP));
		assertTrue(at(x,-7,z).isAir() && at(x,-6,z).isAir(), () -> "Passage blocked at " + x + "," + z);
	}

	@Test
	void threeWideDescentOpensOntoAnUnbrokenRouteFromDeskToBearing() {
		for (int x = 9; x <= 11; x++) for (int z = -6; z <= 1; z++) {
			int y = -7-z;
			var tread = at(x,y,z);
			assertTrue(tread.is(Blocks.SPRUCE_STAIRS));
			assertEquals(Direction.NORTH,tread.getValue(StairBlock.FACING));
			for (int h = y+1; h < 0; h++) assertTrue(at(x,h,z).isAir());
		}
		for (int x = -7; x <= 11; x++) walk(x,2);
		for (int z = -6; z <= 8; z++) walk(-2,z);
		for (int z = -3; z <= 1; z++) walk(5,z);
		for (int x = -8; x < -2; x++) walk(x,0);
		assertTrue(at(-2,-7,-7).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(-2,-7,9).is(Blocks.LODESTONE));
		assertTrue(at(-2,-6,9).isAir());
		assertEquals(Direction.DOWN,at(-2,-5,9).getValue(BlockStateProperties.FACING));
		assertTrue(at(-2,-6,11).is(Blocks.GLASS));
	}

	@Test
	void aSingleBerthAndNoOpenSeamInTheGlacier() {
		assertEquals(BedPart.HEAD,at(-10,-7,-3).getValue(BlockStateProperties.BED_PART));
		assertEquals(BedPart.FOOT,at(-10,-7,-2).getValue(BlockStateProperties.BED_PART));
		assertTrue(at(4,-7,-4).is(Blocks.BARREL));
		assertTrue(room.values().stream().filter(BlockState::hasBlockEntity).count() <= 4);

		// Start in the open hall, leave the neighbouring mountain completely
		// absent, and check every opening at player height against the shell.
		var pending = new ArrayDeque<BlockPos>();
		var visited = new HashSet<BlockPos>();
		pending.add(new BlockPos(-2,-6,1));
		while (!pending.isEmpty()) {
			var p = pending.removeFirst();
			if (!visited.add(p)) continue;
			var state = room.get(p);
			assertNotNull(state, () -> "Cliff is open at " + p);
			if (!state.isAir()) continue;
			pending.add(p.north());
			pending.add(p.east());
			pending.add(p.south());
			pending.add(p.west());
		}
		assertTrue(visited.contains(new BlockPos(10,-6,2)));
		assertTrue(visited.contains(new BlockPos(-10,-6,-1)));
		assertTrue(visited.contains(new BlockPos(-2,-6,11)));
	}
}
