package com.powers.boss;

/** Pure phase, scaling, channel, and performance limits for the boss. */
public final class FirstVesselRules {
	public static final int MAX_CANDIDATES = 24;
	public static final int HEARING_RANGE = 32;
	public static final int INVESTIGATION_TICKS = 60;
	public static final int THUNDER_COOLDOWN = 200;
	public static final float BASE_HEALTH = 5_000.0F;

	private FirstVesselRules() {
	}

	public static FirstVesselPhase phase(double healthRatio) {
		if (healthRatio > 0.70) return FirstVesselPhase.AWAKENING;
		if (healthRatio > 0.35) return FirstVesselPhase.UNBOUND;
		return FirstVesselPhase.LAST_COVENANT;
	}

	/** Nearby bolts are obviously part of the fight. Distant thunder offers a believable diversion. */
	public static boolean hearsThunder(double distanceSquared) {
		return distanceSquared >= 8 * 8 && distanceSquared <= HEARING_RANGE * HEARING_RANGE;
	}

	/** 55% per extra nearby player, capped at four times base health. */
	public static double playerScale(int nearbyPlayers) {
		return Math.min(4.0, 1.0 + Math.max(0, nearbyPlayers - 1) * 0.55);
	}

	public static boolean shouldBeginReconstitution(double healthRatio, boolean alreadyUsed) {
		return healthRatio < 0.50 && !alreadyUsed;
	}

	/** Eight percent of maximum health breaks the 5-second ritual. */
	public static boolean channelInterrupted(float damageDuringChannel, float maximumHealth) {
		return damageDuringChannel >= maximumHealth * 0.08F;
	}

	public static boolean planningTick(int tickCount) {
		return Math.floorMod(tickCount, 10) == 0;
	}

	public static int castInterval(FirstVesselPhase phase) {
		return switch (phase) {
			case AWAKENING -> 40;
			case UNBOUND -> 28;
			case LAST_COVENANT -> 18;
		};
	}

	/** Skip world queries while recovering from a move without a follow-up. */
	public static boolean canPlan(FirstVesselPhase phase, int elapsed, String setup) {
		return elapsed >= castInterval(phase) || ready(phase, elapsed, setup, "energy_beam", true)
				|| ready(phase, elapsed, setup, "thunderclap", false);
	}

	/** Shorten recovery after a setup only when the next attack is its intended payoff. */
	public static boolean ready(FirstVesselPhase phase, int elapsed, String setup, String next, boolean chilled) {
		if (elapsed >= castInterval(phase)) return true;
		if (elapsed < 10) return false;
		return switch (setup) {
			case "ice_manipulation" -> chilled && next.equals("energy_beam");
			case "telekinesis", "breezy_bash" -> next.equals("energy_beam");
			case "time_shift", "astral_projection", "flight" -> next.equals("thunderclap");
			default -> false;
		};
	}

	/** Boss control remains powerful but never crosses a protected counter-field. */
	public static boolean mayControl(boolean safeZone, boolean sanctuary, boolean amethyst) {
		return !safeZone && !sanctuary && !amethyst;
	}

	/** Keeps corrupted or hand-edited entity data inside the encounter's authored range. */
	public static float sanitizeMaximum(float stored) {
		if (Float.isNaN(stored) || stored == Float.NEGATIVE_INFINITY) return BASE_HEALTH;
		if (stored == Float.POSITIVE_INFINITY) return BASE_HEALTH * 4.0F;
		return Math.clamp(stored, BASE_HEALTH, BASE_HEALTH * 4.0F);
	}

	/** Restores a live finite health layer for the sanitized maximum. */
	public static float sanitizeHealth(float stored, float maximum) {
		float safeMaximum = sanitizeMaximum(maximum);
		return Float.isFinite(stored) ? Math.clamp(stored, 1.0F, safeMaximum) : safeMaximum;
	}
}
