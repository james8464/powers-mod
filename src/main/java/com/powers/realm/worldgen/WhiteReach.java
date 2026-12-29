package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

/** A break in the drifting memories, far down the southern mirror. */
public final class WhiteReach {
	private static final int X = 8, Z = 1264;
	private static final int CLEAR = 114, EDGE = 176;

	private WhiteReach() {}

	/** Leave one complete 2x2 cell of slack around the clear 112-block circle.
	 * Hash the cell once for both halves of a bed and both sides of the mirror. */
	static boolean quiet(int a, int b) {
		int dx = a - X, dz = b - Z;
		if (Math.abs(dx) >= EDGE || Math.abs(dz) >= EDGE) return false;
		int r2 = dx * dx + dz * dz;
		if (r2 <= CLEAR * CLEAR) return true;
		if (r2 >= EDGE * EDGE) return false;
		double t = (Math.sqrt(r2) - CLEAR) / (EDGE - CLEAR);
		return RealmLandscape.hash(a - 71, b + 37) >= t * t * (3 - 2 * t) * Integer.MAX_VALUE;
	}

	/** Let the ordinary mist return before the first fragments appear. */
	public static double light(double x, double z) {
		double dx = x - X - .5, dz = z - Z - .5;
		double r2 = dx * dx + dz * dz;
		if (r2 >= 112 * 112) return 0;
		if (r2 <= 32 * 32) return 1;
		double t = (112 - Math.sqrt(r2)) / 80;
		return t * t * (3 - 2 * t);
	}

	// Two broken wakes in the glass. Keep the central sightline and every step level.
	static boolean inlay(RealmLandscape land, int x, int z) {
		int dx = Math.abs(x - X);
		if (dx > 2) return false;
		int ahead = Math.min(z - StillSea.WITNESS_STONE.getZ(), StillSea.WITNESS_RETURN.getZ() - z);
		if (dx == 0 && ahead == 0) land.put(x, RealmLandscape.FLOOR, z, Blocks.LODESTONE);
		else if (dx > 0 && dx + ahead == 2) land.put(x, RealmLandscape.FLOOR, z, Blocks.GOLD_BLOCK);
		else return false;
		return true;
	}
}
