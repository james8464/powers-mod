package com.powers.spell;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Pure dimensions and work bounds for the Heavenfall cleanup ritual. */
public final class CelestialRuinRules {
	public static final int COUNTDOWN_TICKS = 1_200;
	public static final int BEAM_RADIUS = 50;
	public static final int BLAST_RADIUS = 120;
	public static final int SURFACE_RADIUS = 360;
	public static final int SURFACE_TICKS = 120;
	public static final int DAMAGE_RADIUS = 6_000;
	public static final float PEAK_DAMAGE = 50_000.0f;
	public static final int BLOCKS_PER_TICK = 32_768;
	public static final int ENTITY_LIMIT = 4_096;
	public static final int AFTERSHOCK_RAYS = 96;
	public static final int AFTERSHOCK_STEP_BLOCKS = 4;
	public static final int AFTERSHOCK_WORK_PER_TICK =
			AFTERSHOCK_RAYS * (DAMAGE_RADIUS / AFTERSHOCK_STEP_BLOCKS) / SURFACE_TICKS;

	public record AftershockOffset(int x, int z) {
	}

	/** The original profile is retained for staged rituals in older worlds. */
	public static int damageRadius(int rank) {
		return DAMAGE_RADIUS + 300 * Math.clamp(rank, 0, 10);
	}

	public static int craterRadius(int rank) {
		return BLAST_RADIUS + 8 * Math.clamp(rank, 0, 10);
	}

	private CelestialRuinRules() {
	}

	/** Exact integer-sphere boundary used by tests and the destructive cursor. */
	public static boolean insideBlast(int x, int y, int z) {
		return (long) x * x + (long) y * y + (long) z * z
				<= (long) BLAST_RADIUS * BLAST_RADIUS;
	}

	/** Quadratic living-damage shockwave reaching far beyond the terrain crater. */
	public static float damage(double distance) {
		if (!Double.isFinite(distance) || distance < 0.0 || distance >= DAMAGE_RADIUS) {
			return 0.0f;
		}
		double remaining = 1.0 - distance / DAMAGE_RADIUS;
		return (float) (PEAK_DAMAGE * remaining * remaining);
	}

	/** Boss-scale outward impulse, still finite at the epicentre and zero at the boundary. */
	public static double knockback(double distance) {
		if (!Double.isFinite(distance) || distance < 0.0 || distance >= DAMAGE_RADIUS) return 0.0;
		double remaining = 1.0 - distance / DAMAGE_RADIUS;
		return 18.0 * Math.pow(remaining, 0.65);
	}

	// The old 18-block player impulse triggered server position corrections on the very next tick.
	// Leave room for vertical lift and existing momentum without weakening the blast against mobs.
	static double impactImpulse(double distance, boolean player) {
		double force = knockback(distance);
		return player ? Math.min(4.5, force) : force;
	}

	/** Bounds the shockwave horizontally while covering the complete build height. */
	public static AABB damageBounds(Vec3 epicenter, int minimumY, int maximumY) {
		return new AABB(epicenter.x - DAMAGE_RADIUS, minimumY,
				epicenter.z - DAMAGE_RADIUS, epicenter.x + DAMAGE_RADIUS,
				maximumY, epicenter.z + DAMAGE_RADIUS);
	}

	public static int aftershockTotalSteps() {
		return AFTERSHOCK_RAYS * (DAMAGE_RADIUS / AFTERSHOCK_STEP_BLOCKS);
	}

	/** Expanding deterministic streak geometry, evaluated without loading distant chunks. */
	public static AftershockOffset aftershockOffset(int index) {
		int bounded = Math.clamp(index, 0, aftershockTotalSteps() - 1);
		int ray = bounded % AFTERSHOCK_RAYS;
		int distanceStep = bounded / AFTERSHOCK_RAYS + 1;
		double angle = Math.PI * 2.0 * ray / AFTERSHOCK_RAYS
				+ Math.sin(ray * 12.9898) * 0.035;
		double distance = distanceStep * AFTERSHOCK_STEP_BLOCKS;
		return new AftershockOffset((int) Math.round(Math.cos(angle) * distance),
				(int) Math.round(Math.sin(angle) * distance));
	}

	/**
	 * Distance-scaled structural depth for a deterministic scar sample. The outer
	 * bands remain visible without allowing distant loaded chunks to receive the
	 * same excavation depth as the epicentre.
	 */
	public static int structuralScarDepth(double distance, int sample) {
		if (!Double.isFinite(distance) || distance < 0.0 || distance >= DAMAGE_RADIUS) return 0;
		int maximum = distance < 1_200.0 ? 6
				: distance < 3_600.0 ? 4
				: distance < 5_400.0 ? 2 : 1;
		return 1 + Math.floorMod(sample, maximum);
	}

	/** Living-force cleanup is mandatory; other terrain follows its dedicated catastrophic policy. */
	public static boolean shouldDestroy(boolean livingForce, boolean terrainEnabled,
			boolean hasBlockEntity, boolean blockEntityDamageEnabled) {
		return livingForce || terrainEnabled && (!hasBlockEntity || blockEntityDamageEnabled);
	}

	public static boolean shouldIgnite(boolean terrainEnabled, boolean safeZone) {
		return terrainEnabled && !safeZone;
	}
}
