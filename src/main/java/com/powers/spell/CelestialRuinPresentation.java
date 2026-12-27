package com.powers.spell;

import com.powers.fx.FxLodTier;

/** Shared client/server lease and accessibility timing for Heavenfall presentation. */
public final class CelestialRuinPresentation {
	public static final int BEAM_REFRESH_TICKS = 20;
	public static final int BEAM_LEASE_TICKS = 35;
	public static final int BEAM_VIEW_RADIUS = CelestialRuinRules.damageRadius(10);
	public static final int BEAM_VERTICAL_SLICES = 12;
	public static final int BEAM_PARTICLES_PER_SLICE = 8;
	public static final int BEAM_BOUNDARY_PARTICLES = 24;
	public static final int FLASH_TICKS = 600;
	public static final int FADE_TICKS = 60;
	private static final int MIN_WHITEOUT = 100;
	public static final int RINGING_TICKS = 680;
	public static final int AFTERMATH_TICKS = 600;
	public static final int MAX_AFTERMATH_EVENTS = 4;

	private CelestialRuinPresentation() {
	}

	/** Increasing chimes, then a single six-second dive. Held events never restart the warning. */
	public static int warningStage(int age) {
		if (age < 0 || age >= CelestialRuinRules.COUNTDOWN_TICKS) return -1;
		int left = CelestialRuinRules.COUNTDOWN_TICKS - age;
		if (left <= 120) return 5;
		if (left <= 240) return 4;
		if (left <= 400) return 3;
		if (left <= 600) return 2;
		return left <= 880 ? 1 : 0;
	}

	/** Wait for terrain sync before the fade, bounded even if the final packet never arrives. */
	public static int advanceFlash(int remaining, boolean excavating) {
		int next = Math.max(0, remaining - 1);
		if (excavating || next > FLASH_TICKS - MIN_WHITEOUT) return next;
		return Math.min(FADE_TICKS, next);
	}

	public static int flashAlpha(int remainingTicks) {
		if (remainingTicks <= 0) return 0;
		int fadeTicks = FADE_TICKS;
		if (remainingTicks > fadeTicks) return 255;
		return Math.clamp((int) Math.round(255.0 * remainingTicks / fadeTicks), 0, 255);
	}

	/** Exact local particle ceiling for one visible warning column per client tick. */
	public static int clientBeamParticleCount() {
		return BEAM_VERTICAL_SLICES * BEAM_PARTICLES_PER_SLICE
				+ BEAM_PARTICLES_PER_SLICE / 2 + BEAM_BOUNDARY_PARTICLES;
	}

	/** Keeps the hundred-block diameter and sky-height span at every distance tier. */
	public static ColumnDensity columnDensity(FxLodTier tier) {
		return switch (tier) {
			case NEAR -> new ColumnDensity(12, 8, 24);
			case MID -> new ColumnDensity(8, 4, 16);
			case FAR -> new ColumnDensity(6, 2, 12);
			case HIDDEN -> new ColumnDensity(0, 0, 0);
		};
	}

	/** Ears-ringing volume fades quadratically after the whiteout. */
	public static float ringingVolume(int remainingTicks) {
		if (remainingTicks <= 0) return 0.0F;
		double fraction = Math.min(1.0, remainingTicks / (double) RINGING_TICKS);
		return (float) (fraction * fraction);
	}

	/** Prevents the catastrophe's long tinnitus layer from overwhelming distant observers. */
	public static float audioGain(FxLodTier tier) {
		return switch (tier) {
			case NEAR -> 1.0F;
			case MID -> 0.55F;
			case FAR -> 0.28F;
			case HIDDEN -> 0.0F;
		};
	}

	/** Bounded local ash and cloud-cap work for one active detonation. */
	public static AftermathDensity aftermathDensity(FxLodTier tier) {
		return switch (tier) {
			case NEAR -> new AftermathDensity(12, 24);
			case MID -> new AftermathDensity(7, 16);
			case FAR -> new AftermathDensity(3, 8);
			case HIDDEN -> new AftermathDensity(0, 0);
		};
	}

	public static float ashStrength(int remainingTicks) {
		if (remainingTicks <= 0) return 0.0F;
		return Math.min(1.0F, remainingTicks / (float) AFTERMATH_TICKS);
	}

	public record ColumnDensity(int verticalSlices, int particlesPerSlice,
			int boundaryParticles) {
		public int particleCount() {
			return verticalSlices * particlesPerSlice
					+ particlesPerSlice / 2 + boundaryParticles;
		}
	}

	public record AftermathDensity(int ashParticles, int cloudParticles) {
		public int particleCount() {
			return ashParticles + cloudParticles;
		}
	}
}
