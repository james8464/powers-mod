package com.powers.spell;

/** A single immutable disk in radial order. Its integer slices share the saved aftershock cursor. */
final class CelestialRuinFront {
	private static final int RADIUS = CelestialRuinRules.SURFACE_RADIUS;
	private static final int[] COLUMNS = columns();
	static final int CORE_COLUMNS = coreColumns();

	private static int coreColumns() {
		int end = 0;
		int radius = CelestialRuinRules.BLAST_RADIUS;
		while (end < COLUMNS.length && x(end) * x(end) + z(end) * z(end) < radius * radius) end++;
		return end;
	}

	private CelestialRuinFront() {}

	/** Index of the first column assigned to a ray sample, or the end sentinel. */
	static int start(int step) {
		return (int) ((long) step * COLUMNS.length / CelestialRuinRules.aftershockTotalSteps());
	}

	static int x(int index) {
		return COLUMNS[index] >> 16;
	}

	static int z(int index) {
		return (short) COLUMNS[index];
	}

	// Counting sort by integer radius avoids sorting hundreds of thousands of object pairs.
	private static int[] columns() {
		int[] starts = new int[RADIUS + 1];
		for (int x = -RADIUS; x <= RADIUS; x++) {
			for (int z = -RADIUS; z <= RADIUS; z++) {
				int r2 = x * x + z * z;
				if (r2 <= RADIUS * RADIUS) starts[(int) Math.sqrt(r2)]++;
			}
		}
		int size = 0;
		for (int r = 0; r <= RADIUS; r++) {
			int length = starts[r];
			starts[r] = size;
			size += length;
		}
		int[] packed = new int[size];
		for (int x = -RADIUS; x <= RADIUS; x++) {
			for (int z = -RADIUS; z <= RADIUS; z++) {
				int r2 = x * x + z * z;
				if (r2 <= RADIUS * RADIUS) packed[starts[(int) Math.sqrt(r2)]++] = (x << 16) | (z & 0xffff);
			}
		}
		return packed;
	}

	/** Twenty-four splitting ravines, a terraced inner bowl and a ragged outer edge. */
	static int depth(int x, int z) {
		double distance = Math.sqrt(x * x + z * z);
		if (distance > RADIUS) return 0;
		double angle = Math.atan2(z, x);
		double fracture = Math.abs(Math.sin(12 * angle + 0.36 * Math.sin(distance * 0.055 + 4 * angle)));
		double rim = 310 + 28 * Math.sin(angle * 7) + 16 * Math.cos(angle * 19);
		double weight = Math.max(0, 1 - distance / rim);
		int coarse = (x >> 2) * 73428767 ^ (z >> 2) * 912931;
		int ledge = (coarse ^ (coarse >>> 15)) & 3;
		int bowl = (int) Math.floor((9 + ledge) * weight);
		int cleft = (int) (Math.max(0, 1 - fracture * 5) * (6 + 23 * (1 - distance / RADIUS)));
		// Shattered shelves extend past the bowl. A changing azimuth prevents a
		// circular cliff and keeps islands of intact ground between the fissures.
		double shelf = 0.5 + 0.28 * Math.sin(0.058 * x + Math.sin(z * 0.065))
				+ 0.22 * Math.sin(z * 0.091 + x * 0.04);
		int shear = distance > CelestialRuinRules.BLAST_RADIUS
				? (int) (shelf * (4 + 10 * (1 - distance / RADIUS))) : 0;
		return Math.min(41, bowl + cleft + shear);
	}
}
