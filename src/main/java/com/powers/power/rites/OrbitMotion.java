package com.powers.power.rites;

import net.minecraft.world.phys.Vec3;

/** Common growth curve for gameplay, terrain and interpolated rendering. */
public final class OrbitMotion {
	public static final int MAX_AGE = 1200;

	private OrbitMotion() {}

	public static int stage(int age) {
		return age < 200 ? 0 : age < 500 ? 1 : age < 900 ? 2 : 3;
	}

	public static double radius(double age) {
		return .4 + 9.6 * Math.clamp(age / MAX_AGE, 0, 1);
	}

	public static double pullRadius(int age) {
		return 6 + 26 * Math.clamp((double) age / MAX_AGE, 0, 1);
	}

	public static int disruptionRequired(int age) {
		return switch (stage(age)) {
			case 0 -> 480;
			case 1 -> 960;
			case 2 -> 1920;
			default -> 3840;
		};
	}

	public static double growth(int rank) {
		return .5 + .05 * Math.clamp(rank, 0, 10);
	}

	public static int disruption(int rank) {
		return 10 + Math.clamp(rank, 0, 10) * 3;
	}

	/** Tangential acceleration falls away at the horizon so nothing orbits there indefinitely. */
	static Vec3 pull(Vec3 radial, int age, boolean dark) {
		double size = radius(age);
		double gap = Math.max(0, radial.length() - size);
		double strength = .62 + .21 * stage(age);
		Vec3 spin = new Vec3(-radial.z, 0, radial.x).normalize();
		double swirl = Math.min(1, gap * .32) * (dark ? -.45 : .45);
		return radial.normalize().scale(-Math.min(strength, radial.length() * .23))
				.add(spin.scale(swirl)).add(0, .08, 0);
	}
}
