package com.powers.power.rites;

import net.minecraft.world.phys.Vec3;

/** Shared ephemeris. The server sweeps the same curved paths observers interpolate. */
public final class OrbitMotion {
	public static final int WELL_TICKS = 140;
	public static final int COUNT = 6;
	public static final int INTERVAL = 10;
	public static final int DESCENT_TICKS = 36;
	public static final int CHOIR_TICKS = DESCENT_TICKS + (COUNT - 1) * INTERVAL;
	public static final int PULL_RADIUS = 12;
	public static final int CRUSH_RADIUS = 6;
	public static final int COMET_RADIUS = 5;

	private OrbitMotion() {}

	public static int launchTick(int index) { return index * INTERVAL; }
	public static int impactTick(int index) { return launchTick(index) + DESCENT_TICKS; }

	public static double progress(int index, double age) {
		return Math.clamp((age - launchTick(index)) / DESCENT_TICKS, 0, 1);
	}

	/** Six golden-angle arcs wind inwards. The final body lands exactly at the well. */
	public static Vec3 comet(Vec3 center, int index, double age) {
		double t = progress(index, age);
		double remaining = 1 - t;
		double angle = index * 2.399963229728653 - remaining * (3.5 + index * .21);
		double radius = remaining * (13 + 1.4 * index) + (COUNT - 1 - index) * 1.24;
		return center.add(Math.cos(angle) * radius, (44 + 2 * index) * (1 - t * t), Math.sin(angle) * radius);
	}
}
