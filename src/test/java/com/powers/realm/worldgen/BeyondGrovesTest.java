package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BeyondGrovesTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos, BlockState> trees = new HashMap<>();

	private void chunk(int x, int z) {
		var land = new RealmLandscape(RealmAtlas.BETWEEN, x, z, (a, y, b, state) -> {
			if ((a & ~15) != x || (b & ~15) != z) fail("Branch escaped its chunk at " + a + ", " + b);
			if (Math.hypot(a-8,b-2000) < 22 || b < 2098 && a >= 5 && a <= 11
					|| b >= 2098 && a >= -52 && a <= 67) fail("Arrival obstructed");
			trees.put(new BlockPos(a,y,b), state);
		}, Blocks.SEA_LANTERN);
		BeyondGroves.paint(land);
	}

	private BlockState at(BlockPos pos) {
		return trees.getOrDefault(pos, Blocks.AIR.defaultBlockState());
	}

	@Test
	void gladesKeepTheirSightlinesAndEveryBranchReachesTheGround() {
		for (int x = -240; x <= 240; x += 16) {
			for (int z = 1760; z <= 2240; z += 16) chunk(x,z);
		}
		for (int[] trunk : new int[][]{{49,1988}, {-34,2012}, {-60,2008}, {46,2086}, {165,2010}}) {
			int x = trunk[0], z = trunk[1];
			assertTrue(at(new BlockPos(x, BeyondMeadow.surface(x,z)+1, z)).is(Blocks.ACACIA_WOOD));
		}
		var canopy = new HashSet<BlockPos>();
		var roots = new ArrayDeque<BlockPos>();
		int strands = 0, leaves = 0;
		for (var e : trees.entrySet()) {
			var p = e.getKey();
			var state = e.getValue();
			if (state.is(Blocks.PALE_HANGING_MOSS)) {
				var above = at(p.above());
				assertTrue(above.is(Blocks.PALE_OAK_LEAVES) || above.is(Blocks.PALE_HANGING_MOSS), () -> "Loose moss at " + p);
				boolean tip = state.getValue(HangingMossBlock.TIP);
				assertEquals(!at(p.below()).is(Blocks.PALE_HANGING_MOSS), tip, () -> "Broken strand at " + p);
				if (tip) strands++;
			} else if (!state.is(Blocks.PALE_MOSS_CARPET)) {
				if (state.is(Blocks.PALE_OAK_LEAVES)) {
					assertTrue(state.getValue(LeavesBlock.PERSISTENT));
					leaves++;
				} else if (p.getY() <= BeyondMeadow.surface(p.getX(),p.getZ())+1) roots.add(p);
				canopy.add(p);
			}
		}
		assertTrue(strands > 200 && leaves > 6000);
		// Reassemble neighbouring chunk slices. No piece of a crown should be
		// suspended in mid-air, even if its trunk was in a different chunk.
		var directions = Direction.values();
		while (!roots.isEmpty()) {
			var p = roots.removeFirst();
			if (!canopy.remove(p)) continue;
			for (var facing : directions) {
				var neighbour = p.relative(facing);
				if (canopy.contains(neighbour)) roots.addLast(neighbour);
			}
		}
		if (!canopy.isEmpty()) fail("Disconnected limb at " + canopy.iterator().next());
	}
}
