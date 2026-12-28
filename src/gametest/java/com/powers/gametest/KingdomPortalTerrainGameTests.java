package com.powers.gametest;

import com.powers.KingdomPortalBlock;
import com.powers.PowersBlocks;
import com.powers.PowersMod;
import com.powers.realm.ColourKingdom;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static com.powers.realm.ColourKingdom.RETURN_Z;

/** Check the finished chunks with the mod block registered and all the street furniture in place. */
public final class KingdomPortalTerrainGameTests {
	// Clear heights of one half of each arch, measured from the central column out.
	private static final int[] HUB = {21, 21, 21, 20, 19, 17, 16, 13};
	private static final int[] CITY = {12, 12, 11, 10, 9};
	// One octant of the stepped arch, mirrored along the diagonal. Two overlapping
	// radial bands cover every cell, including the corners where the axis changes.
	private static final int[][] DIAGONAL = {
			{33,43,13}, {34,42,16}, {34,43,16}, {34,44,13}, {35,42,17}, {35,43,17},
			{36,41,20}, {36,42,19}, {37,40,21}, {37,41,20}, {37,42,20},
			{38,39,21}, {38,40,21}, {38,41,21}, {39,39,21}, {39,40,21}
	};

	@GameTest
	public void allEightHubArchesAndSevenReturnsAreFilledAndPassable(GameTestHelper h) {
		var key = ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld"));
		var middle = h.getLevel().getServer().getLevel(key);
		h.assertTrue(middle != null, "Missing Middleworld");
		hub(h, middle, 0, 1, 7);
		for (var k : ColourKingdom.ALL) {
			hub(h, middle, Integer.signum(k.gateX()), Integer.signum(k.gateZ()), k.ordinal());
			for (int u = -4; u <= 4; u++) {
				column(h, middle, k.x() + u, k.z() + RETURN_Z + 2, CITY[Math.abs(u)], Direction.Axis.X, k.ordinal());
			}
		}
		h.succeed();
	}

	private static void hub(GameTestHelper h, ServerLevel level, int dx, int dz, int hue) {
		if (dx != 0 && dz != 0) {
			for (int[] cell : DIAGONAL) {
				int x = cell[0], z = cell[1], height = cell[2];
				column(h, level, HUB_X + x*dx, HUB_Z + z*dz, height, Direction.Axis.X, hue);
				if (x != z) column(h, level, HUB_X + z*dx, HUB_Z + x*dz, height, Direction.Axis.Z, hue);
			}
			return;
		}
		for (int depth = 54; depth <= 55; depth++) for (int u = -7; u <= 7; u++) {
			column(h, level, HUB_X + dx*depth + dz*u, HUB_Z + dz*depth - dx*u,
					HUB[Math.abs(u)], dx == 0 ? Direction.Axis.X : Direction.Axis.Z, hue);
		}
	}

	private static void column(GameTestHelper h, ServerLevel level, int x, int z, int height, Direction.Axis axis, int hue) {
		var base = new BlockPos(x, 64, z);
		var chunk = level.getChunkAt(base);
		h.assertTrue(chunk.getBlockState(base).isFaceSturdy(level, base, Direction.UP), "Gap under portal at " + base);
		h.assertTrue(chunk.getBlockState(base.above(height + 1)).is(Blocks.OBSIDIAN), "Missing portal cap over " + base);
		for (int i = 1; i <= height; i++) {
			var pos = base.above(i);
			var state = chunk.getBlockState(pos);
			h.assertTrue(state.is(PowersBlocks.KINGDOM_PORTAL)
					&& state.getValue(KingdomPortalBlock.HUE) == hue
					&& state.getValue(KingdomPortalBlock.AXIS) == axis
					&& state.getCollisionShape(level, pos).isEmpty(),
					"Expected open portal hue " + hue + " on " + axis + " at " + pos + ", got " + state);
		}
	}
}
