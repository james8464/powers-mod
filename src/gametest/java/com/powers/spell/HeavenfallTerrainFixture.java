package com.powers.spell;

import com.powers.util.BoundedSphereCursor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Invokes the actual world mutation paths on one building column without staging a lethal ritual. */
public final class HeavenfallTerrainFixture {
	private HeavenfallTerrainFixture() {}

	public static void strike(ServerLevel level, BlockPos roof) {
		var terrain = new CelestialRuinTerrain(level, roof, true, com.powers.config.ResolvedPowerPolicy.resolve(level));
		terrain.column(0, 0, 0);
		terrain.column(0, 0, 5);
		var cursor = new BoundedSphereCursor(0);
		terrain.crater(cursor, cursor.preview(1));
	}
}
