package com.powers.power.abilities;

import net.minecraft.world.phys.Vec3;

/** Bounded steering and impulse math for a telekinetic grip. */
public final class TelekinesisRules {
	private static final double MIN_HORIZONTAL_DISTANCE_SQUARED = 1.0E-6;

	private TelekinesisRules() {
	}

	/** Returns a finite horizontal impulse away from the caster plus an upward lift. */
	public static Vec3 outwardFling(Vec3 caster, Vec3 target, double horizontalStrength,
			double verticalStrength) {
		if (caster == null || target == null || !finite(caster) || !finite(target)
				|| !Double.isFinite(horizontalStrength)
				|| !Double.isFinite(verticalStrength) || horizontalStrength <= 0.0
				|| verticalStrength <= 0.0) return Vec3.ZERO;
		double dx = target.x - caster.x;
		double dz = target.z - caster.z;
		double distanceSquared = dx * dx + dz * dz;
		if (!Double.isFinite(distanceSquared) || distanceSquared <= MIN_HORIZONTAL_DISTANCE_SQUARED) {
			return Vec3.ZERO;
		}
		double scale = horizontalStrength / Math.sqrt(distanceSquared);
		return new Vec3(dx * scale, verticalStrength, dz * scale);
	}

	/** Proportional steering with a speed cap. */
	public static Vec3 pull(Vec3 center, Vec3 goal) {
		if (center == null || goal == null || !finite(center) || !finite(goal)) return Vec3.ZERO;
		Vec3 motion = goal.subtract(center).scale(.38);
		if (!finite(motion)) return Vec3.ZERO;
		return motion.lengthSqr() > 1.44 ? motion.normalize().scale(1.2) : motion;
	}

	private static boolean finite(Vec3 vector) {
		return Double.isFinite(vector.x) && Double.isFinite(vector.y) && Double.isFinite(vector.z);
	}
}
