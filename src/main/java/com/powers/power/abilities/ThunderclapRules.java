package com.powers.power.abilities;

import net.minecraft.world.phys.Vec3;

/** Pure forward-cone geometry for the boss-scale Thunderclap shockwave. */
public final class ThunderclapRules {
	private static final double MINIMUM_DOT = Math.cos(Math.toRadians(70.0));
	private static final double MINIMUM_LENGTH_SQUARED = 1.0E-8;

	/** Unit horizontal direction independent of Minecraft's vector classes. */
	public record HorizontalDirection(double x, double z) {
	}

	/** Whether the release has enough enclosure to author one reflected cave cue. */
	public enum Echo {
		NONE,
		CAVE
	}

	private ThunderclapRules() {
	}

	/**
	 * Projects the look vector onto the ground. Looking exactly vertically has
	 * no projection, so the player's yaw supplies the stable forward direction.
	 */
	public static HorizontalDirection horizontalDirection(double lookX, double lookZ, float yawDegrees) {
		double lengthSquared = lookX * lookX + lookZ * lookZ;
		if (lengthSquared > MINIMUM_LENGTH_SQUARED) {
			double inverseLength = 1.0 / Math.sqrt(lengthSquared);
			return new HorizontalDirection(lookX * inverseLength, lookZ * inverseLength);
		}
		double yaw = Math.toRadians(yawDegrees);
		return new HorizontalDirection(-Math.sin(yaw), Math.cos(yaw));
	}

	/** Centreline pressure falls off with distance and loses force at the edges of the cone. */
	public static double pressure(Vec3 offset, Vec3 aim, double range) {
		double distance = offset.length();
		if (!Double.isFinite(distance) || !Double.isFinite(range) || range <= 0 || distance > range) return 0;
		if (distance < .001) return 1;
		double dot = offset.dot(aim) / distance;
		if (!Double.isFinite(dot) || dot < MINIMUM_DOT) return 0;
		double alignment = Math.clamp((dot - MINIMUM_DOT) / (1 - MINIMUM_DOT), 0, 1);
		double falloff = Math.max(0, 1 - distance / range);
		return (.35 + .65 * alignment) * (.18 + .82 * falloff * falloff);
	}

	/** Requires a wall ahead, a ceiling, and at least one side wall. */
	public static Echo echo(boolean forwardBlocked, boolean leftBlocked,
			boolean rightBlocked, boolean ceilingBlocked) {
		return forwardBlocked && ceilingBlocked && (leftBlocked || rightBlocked)
				? Echo.CAVE : Echo.NONE;
	}

	/** Tagged fragile blocks bypass only the rank hardness check, never forbidden policy. */
	public static boolean mayBreakTerrain(boolean taggedFragile, boolean forbidden,
			float hardness, int rank) {
		return !forbidden && Float.isFinite(hardness) && hardness >= 0.0F
				&& (taggedFragile || hardness <= CombatTerrainRules.maximumHardness(rank));
	}
}
