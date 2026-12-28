package com.powers.power.abilities;

import net.minecraft.world.phys.Vec3;

/** Pure finite rules for the server-owned Chronal Overdrive runtime. */
public final class SuperSpeedRules {
	private static final int MAX_TRAIL_SEGMENTS = 24;
	private static final int MAX_PRESSURE_TARGETS = 8;
	private static final int MAX_AFTERIMAGE_TARGETS = 8;
	private static final int MAX_PROJECTILES = 16;
	private static final double WATER_MULTIPLIER = 0.35;
	private static final double MIN_LENGTH_SQUARED = 1.0E-12;

	private SuperSpeedRules() {
	}

	/** Exhaustive result of an Empowered Impact movement attempt. */
	public enum PressureDecision {
		MOVE,
		PROTECTED,
		AMETHYST,
		BODY_ANCHOR,
		FORCEFIELD,
		SPELL_WARD,
		TIME_LOCK,
		OBSTRUCTED
	}

	/** Returns an exclusive, overflow-safe number of ticks remaining. */
	public static int remainingTicks(long startedAt, long expiresAt, long currentTick) {
		if (expiresAt <= startedAt || currentTick >= expiresAt) return 0;
		long remaining = expiresAt - Math.max(startedAt, currentTick);
		return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, remaining));
	}

	/** Returns the owned land-speed bonus, grounded to 35% while in water. */
	public static double speedModifier(double potencyMultiplier, boolean inWater) {
		if (!Double.isFinite(potencyMultiplier) || potencyMultiplier <= 0.0) return 0.0;
		double modifier = Math.min(1.4, potencyMultiplier);
		return modifier * (inWater ? WATER_MULTIPLIER : 1.0);
	}

	/** Admits measured movement while rejecting stillness and teleport-sized gaps. */
	public static boolean trailAllowed(double distanceSquared, double maximumDistance) {
		return Double.isFinite(distanceSquared) && distanceSquared > 1.0E-6
				&& Double.isFinite(maximumDistance) && maximumDistance > 0.0
				&& distanceSquared <= maximumDistance * maximumDistance;
	}

	/** Allocates two samples per moved block under the global per-wake cap. */
	public static int trailSegments(double distance) {
		if (!Double.isFinite(distance) || distance <= 0.0) return 0;
		return Math.min(MAX_TRAIL_SEGMENTS, (int) Math.ceil(distance * 2.0));
	}

	/** Selects sparse straight-path wakes while preserving bends and reversals every tick. */
	public static int wakeStride(double directionSimilarity) {
		if (!Double.isFinite(directionSimilarity) || directionSimilarity < 0.5) return 1;
		return directionSimilarity < 0.92 ? 2 : 3;
	}

	/** Applies one bounded deterministic stride without depending on render frame rate. */
	public static boolean wakeDue(int age, int stride) {
		return age >= 0 && age % Math.clamp(stride, 1, 3) == 0;
	}

	/** Resolves one finite movement segment into a path-aware wake decision. */
	public static WakeDecision wakeDecision(Vec3 from, Vec3 to, Vec3 previousMotion,
			int age, double maximumDistance) {
		if (!finite(from) || !finite(to) || !finite(previousMotion)) {
			return new WakeDecision(false, 0, 1, Vec3.ZERO);
		}
		Vec3 movement = to.subtract(from);
		double distanceSquared = movement.lengthSqr();
		if (!trailAllowed(distanceSquared, maximumDistance)) {
			return new WakeDecision(false, 0, 1, Vec3.ZERO);
		}
		double similarity = previousMotion.lengthSqr() > MIN_LENGTH_SQUARED
				? previousMotion.normalize().dot(movement.normalize()) : Double.NaN;
		int stride = wakeStride(similarity);
		return new WakeDecision(wakeDue(age, stride),
				trailSegments(Math.sqrt(distanceSquared)), stride, movement);
	}

	/** Immutable bounded result for one authoritative wake path step. */
	public record WakeDecision(boolean emit, int segments, int stride, Vec3 movement) {
	}

	/** Produces one finite backward-and-upward Second Step after a collision. */
	public static Vec3 rebound(Vec3 lookDirection, double backwardStrength,
			double upwardStrength) {
		if (!finite(lookDirection) || !Double.isFinite(backwardStrength)
				|| backwardStrength <= 0.0 || !Double.isFinite(upwardStrength)
				|| upwardStrength < 0.0) return Vec3.ZERO;
		Vec3 horizontal = new Vec3(lookDirection.x, 0.0, lookDirection.z);
		if (horizontal.lengthSqr() <= MIN_LENGTH_SQUARED) return Vec3.ZERO;
		horizontal = horizontal.normalize().scale(-backwardStrength);
		return new Vec3(canonicalZero(horizontal.x), upwardStrength,
				canonicalZero(horizontal.z));
	}

	/** Produces a consent-checkable radial pressure impulse with bounded lift. */
	public static Vec3 pressureImpulse(Vec3 center, Vec3 target,
			double horizontalStrength, double verticalStrength) {
		if (!finite(center) || !finite(target) || !Double.isFinite(horizontalStrength)
				|| horizontalStrength <= 0.0 || !Double.isFinite(verticalStrength)
				|| verticalStrength < 0.0) return Vec3.ZERO;
		Vec3 horizontal = new Vec3(target.x - center.x, 0.0, target.z - center.z);
		if (horizontal.lengthSqr() <= MIN_LENGTH_SQUARED) return Vec3.ZERO;
		horizontal = horizontal.normalize().scale(horizontalStrength);
		return new Vec3(horizontal.x, verticalStrength, horizontal.z);
	}

	/** Classifies pressure counterplay in a deterministic, player-readable order. */
	public static PressureDecision pressureDecision(boolean movementAllowed,
			boolean dampened, boolean bodyAnchor, boolean forcefield,
			boolean spellWard, boolean timeLocked, boolean clearPath) {
		if (!movementAllowed) return PressureDecision.PROTECTED;
		if (dampened) return PressureDecision.AMETHYST;
		if (bodyAnchor) return PressureDecision.BODY_ANCHOR;
		if (forcefield) return PressureDecision.FORCEFIELD;
		if (spellWard) return PressureDecision.SPELL_WARD;
		if (timeLocked) return PressureDecision.TIME_LOCK;
		return clearPath ? PressureDecision.MOVE : PressureDecision.OBSTRUCTED;
	}

	/** Curves one hostile projectile away without reflection or ownership transfer. */
	public static Vec3 curveProjectile(Vec3 position, Vec3 velocity, Vec3 center,
			double outwardStrength, double maximumSpeed) {
		if (!finite(position) || !finite(velocity) || !finite(center)
				|| !Double.isFinite(outwardStrength) || outwardStrength <= 0.0
				|| !Double.isFinite(maximumSpeed) || maximumSpeed <= 0.0) return Vec3.ZERO;
		Vec3 offset = position.subtract(center);
		double distance = offset.length();
		if (!(distance > 1.0E-6) || !Double.isFinite(distance)) return Vec3.ZERO;
		Vec3 radial = offset.scale(1.0 / distance);
		Vec3 result = velocity.scale(0.82).add(radial.scale(outwardStrength));
		double closing = -result.dot(radial);
		if (closing > 0) {
			// A radial shove merely slows a head-on arrow. Bend toward its existing passing side.
			Vec3 side = new Vec3(-radial.z, 0, radial.x);
			side = side.lengthSqr() > MIN_LENGTH_SQUARED ? side.normalize() : new Vec3(1, 0, 0);
			double lateral = result.dot(side);
			double required = 1.4 * closing / Math.max(.5, distance);
			result = result.add(side.scale(Math.copySign(Math.max(0, required - Math.abs(lateral)), lateral)));
		}
		double lengthSquared = result.lengthSqr();
		if (!Double.isFinite(lengthSquared) || lengthSquared <= MIN_LENGTH_SQUARED) return Vec3.ZERO;
		if (lengthSquared <= maximumSpeed * maximumSpeed) return result;
		return result.scale(maximumSpeed / Math.sqrt(lengthSquared));
	}

	/** Returns the one-shot Empowered Impact body cap. */
	public static int pressureTargetLimit(boolean empoweredImpact) {
		return empoweredImpact ? MAX_PRESSURE_TARGETS : 0;
	}

	/** Returns the periodic Veil memory-slip body cap. */
	public static int afterimageTargetLimit(boolean afterimage) {
		return afterimage ? MAX_AFTERIMAGE_TARGETS : 0;
	}

	/** Returns the Ancient Mastery per-cast projectile cap. */
	public static int projectileLimit(boolean ancientMastery) {
		return ancientMastery ? MAX_PROJECTILES : 0;
	}

	/** Keeps overdrive live only while every owner and expiry invariant holds. */
	public static boolean overdriveContinues(boolean ownerPresent, boolean sameDimension,
			boolean ownerAlive, boolean ownerDampened, boolean ownerFrozen, boolean ownsPower,
			long currentTick, long expiresAt) {
		return ownerPresent && sameDimension && ownerAlive && !ownerDampened && !ownerFrozen
				&& ownsPower && currentTick < expiresAt;
	}

	private static boolean finite(Vec3 vector) {
		return vector != null && Double.isFinite(vector.x)
				&& Double.isFinite(vector.y) && Double.isFinite(vector.z);
	}

	private static double canonicalZero(double value) {
		return Math.abs(value) <= MIN_LENGTH_SQUARED ? 0.0 : value;
	}
}
