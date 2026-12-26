package com.powers.spell;

/** One deterministic impact profile. World coordinates keep reloads exact while casts differ. */
final class HeavenfallBowl {
	private HeavenfallBowl() {}

	/** A sheared lip and several scales of erosion inside the original ticketed volume. */
	static int depth(int dx, int dz, int x, int z) {
		return depth(dx, dz, x, z, 0);
	}

	static int depth(int dx, int dz, int x, int z, int rank) {
		int radius = CelestialRuinRules.craterRadius(rank);
		int square = radius * radius - dx * dx - dz * dz;
		if (square <= 0) return 0;
		double angle = Math.atan2(dz, dx);
		double distortion = 0.5 + 0.24 * Math.sin(5 * angle + Math.sin(x * .046))
				+ 0.16 * Math.sin(z * .084 + x * .069)
				+ 0.10 * Math.sin(15 * angle + z * .106);
		double weathering = (1 - square / (double) (radius * radius)) * distortion;
		double shear = Math.sqrt(Math.max(0, square - weathering * 2_900));
		int chisel = ((mix(x, z) >>> 4) & 3) + (mix(x >> 2, z >> 2) & 3);
		return Math.max(0, (int) shear - chisel);
	}

	/** Fire pools along split seams, with scattered sparks on the distant shelves. */
	static boolean burns(int x, int z, boolean core) {
		int roll = mix(x, z) & 255;
		boolean seam = (mix(x >> 2, z >> 2) & 7) == 0;
		return roll < (core ? seam ? 91 : 18 : seam ? 24 : 3);
	}

	static int mix(int x, int z) {
		int bits = x * 0x9e3779b9 ^ z * 0x632be5ab;
		bits = (bits ^ bits >>> 16) * 0x7feb352d;
		bits = (bits ^ bits >>> 15) * 0x846ca68b;
		return bits ^ bits >>> 16;
	}
}
