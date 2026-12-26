package com.powers.power.crystals;

import java.util.List;

/** Yellow forms stay at least half a slab tall, including their standing eye point. */
public final class CrystalSizeShiftRules {
	public static final double SMALL_SCALE = 0.25;
	public static final double GIANT_SCALE = 10.0;
	public static final List<Double> SCALES = List.of(SMALL_SCALE, 0.5, 0.75, 1.5, 2.0, 4.0, 6.0, GIANT_SCALE);

	private CrystalSizeShiftRules() { }

	public static boolean valid(int option) {
		return option >= 0 && option < SCALES.size();
	}

	public static boolean mayActivate(boolean passenger) {
		return !passenger;
	}

	public static double shockwaveRadius(double scale) {
		return Math.clamp(1.5 + scale * 0.45, 2.0, 6.0);
	}

	public static float comfortPitch(double scale) {
		return (float) Math.clamp(1.5 - Math.sqrt(scale) * 0.31, 0.55, 1.35);
	}
}
