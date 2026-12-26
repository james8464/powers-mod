package com.powers.power.rites;

/** Shared closed-form flight. The client can interpolate the exact same path between server cues. */
public final class CelestialMotion {
	public static final int DRAW_TICKS = 24;
	public static final int FLIGHT_TICKS = 40;
	public static final int LEASE_TICKS = 300;
	public static final int IMPACT_TICKS = 48;
	public static final int RADIUS = 18;

	private CelestialMotion() {}

	/** Starts slowly at the hand and accelerates into a straight throw, ending at 112 blocks. */
	public static double distance(double tick) {
		double t = Math.clamp(tick, 0.0, FLIGHT_TICKS);
		return t * (1.2 + 0.04 * t);
	}

	static double strength(double distance) {
		double d = Math.clamp(distance / RADIUS, 0.0, 1.0);
		return (1 - d) * (1 + d);
	}
}
