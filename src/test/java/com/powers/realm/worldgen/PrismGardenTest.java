package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrismGardenTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void eachFerryHasADistinctWindowWithBackedLensesAndPersistentFoliage() {
		var designs = new HashSet<Set<BlockPos>>();
		for (int hue = 0; hue < 8; hue++) {
			var lamps = new HashSet<BlockPos>();
			var lenses = new HashSet<BlockPos>();
			var face = new HashSet<BlockPos>();
			var canvas = new KingdomCanvas(0, 0, 0, (x, y, z, state) -> {
				if (state.getBlock() instanceof LeavesBlock) assertTrue(state.getValue(LeavesBlock.PERSISTENT));
				if (state.is(Blocks.SEA_LANTERN) && z == 4) lamps.add(new BlockPos(x, y, z));
				if (state.is(Blocks.GLASS) && z == 3) lenses.add(new BlockPos(x, y, z+1));
				if (z == 4 && y > 15 && (state.is(Blocks.RED_SANDSTONE) || state.is(Blocks.SEA_LANTERN)))
					face.add(new BlockPos(x, y, z));
			});
			for (int u=9; u<=16; u++) for (int d=-8; d<=0; d++) {
				PrismRelief.carve(canvas,u-9,d+8,-u,d,20,hue,Blocks.RED_SANDSTONE,Blocks.GLASS);
			}
			assertFalse(lenses.isEmpty());
			assertEquals(lenses, lamps);
			assertFalse(face.isEmpty());
			int bottom = face.stream().mapToInt(BlockPos::getY).min().orElseThrow();
			var shape = new HashSet<BlockPos>();
			for (var pixel : face) shape.add(pixel.below(bottom));
			assertTrue(designs.add(shape), "Repeated gate carving at " + hue);
		}
	}
}
