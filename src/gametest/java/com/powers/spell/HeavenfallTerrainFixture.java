package com.powers.spell;

import com.powers.util.BoundedSphereCursor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Invokes the actual world mutation paths on one building column without staging a lethal ritual. */
public final class HeavenfallTerrainFixture {
	private HeavenfallTerrainFixture() {}

	/** Place the impact centre high enough that just the test column intersects the floor. */
	public static boolean bowl(ServerLevel level, BlockPos floor) {
		int depth = HeavenfallBowl.depth(0, 0, floor.getX(), floor.getZ());
		var terrain = new CelestialRuinTerrain(level, floor.above(depth), true,
				com.powers.config.ResolvedPowerPolicy.resolve(level));
		if (terrain.bowl(0, 1) != 1) throw new AssertionError("Partial radial column");
		return HeavenfallBowl.burns(floor.getX(), floor.getZ(), true);
	}

	/** Align the actual first charge sample with the isolated test column. */
	public static void lift(ServerPlayer owner, BlockPos source, int remaining) {
		BlockPos offset = HeavenfallInfall.sample(BlockPos.ZERO, remaining, 0, 0);
		HeavenfallInfall.pull(owner, source.subtract(offset), remaining, 0, false);
	}

	public static void strike(ServerLevel level, BlockPos roof) {
		var terrain = new CelestialRuinTerrain(level, roof, true, com.powers.config.ResolvedPowerPolicy.resolve(level));
		terrain.column(0, 0, 0);
		terrain.column(0, 0, 5);
		var cursor = new BoundedSphereCursor(0);
		terrain.crater(cursor, cursor.preview(1));
	}
}
