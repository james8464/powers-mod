package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiddleworldLibraryTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void threeLibrariesHaveDifferentSkylinesAndClearApproaches() {
		var heights = new HashSet<Integer>();
		for (var outpost : MiddleworldOutpostRules.outposts()) {
			var plan = MiddleworldLibrary.plan(outpost.id());
			assertTrue(plan.size() > 500 && plan.size() <= 20 * MiddleworldOutpostRules.maxBlocksPerPulse());
			assertTrue(plan.stream().anyMatch(tile -> tile.material() == Blocks.SEA_LANTERN));
			assertTrue(plan.stream().noneMatch(tile -> tile.material() == Blocks.AMETHYST_BLOCK), outpost.id());
			var seen = new HashSet<BlockPos>();
			for (var tile : plan) {
				var p = tile.offset();
				assertTrue(seen.add(p));
				assertTrue(Math.abs(p.getX()) <= 8 && Math.abs(p.getZ()) <= 8);
				if (p.getY() > 0 && p.getY() <= 2) assertTrue(p.getX() != 0 && p.getZ() != 0);
				if (p.getX() == 0 && p.getZ() == 0) assertEquals(0, p.getY());
			}
			heights.add(seen.stream().mapToInt(BlockPos::getY).max().orElseThrow());
		}
		assertEquals(3, heights.size());
	}
}
