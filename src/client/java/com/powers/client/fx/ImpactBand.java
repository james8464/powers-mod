package com.powers.client.fx;

import com.powers.fx.ImpactFront;

/** A world-space section of a major event. Calculated once per band, outside the vertex loop. */
record ImpactBand(double radius, double widthScale, double tilt, double lift) {
	static ImpactBand at(ImpactFront shape, int band, double age) {
		double radius = shape.radius(age);
		if (band == 0) return new ImpactBand(radius, 1, 0, 0);
		int direction = band == 1 ? 1 : -1;
		return switch (shape) {
			// A pair of vertical seams pinch shut along the same axis as the floor closes.
			case SUTURE -> new ImpactBand(radius, 0.15 + 0.55 * radius / shape.reach,
					direction * 0.85, 0);
			// Successive pressure waves peel upwards behind the first ground-level shock.
			case FIRMAMENT -> {
				double trailing = shape.radius(age - band * 3);
				yield new ImpactBand(trailing, 1, 0, trailing * band * 0.16);
			}
			default -> new ImpactBand(radius, 0.6, direction * 0.8, 0);
		};
	}

	static int stride(double distanceSquared) {
		return distanceSquared > 64 * 64 ? 4 : distanceSquared > 36 * 36 ? 2 : 1;
	}
}
