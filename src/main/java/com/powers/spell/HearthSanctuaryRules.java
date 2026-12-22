package com.powers.spell;

/** Pure targeting and integrity limits for Hearth Sanctuary. */
public final class HearthSanctuaryRules {
	public static final double RADIUS = 3.0;
	public static final int MAX_TARGETS = 32;
	public static final float INTEGRITY = 40.0F;

	private HearthSanctuaryRules() {
	}

	/** Focus borrows only the giver’s ward capacity. Costs, range and channel remain fixed. */
	public static float giftIntegrity(int level) {
		return (float) (INTEGRITY * com.powers.progression.InnatePowerLevels.forPower(
				"forcefield", level).capacityMultiplier());
	}

	public static boolean withinRadius(double distanceSquared) {
		return Double.isFinite(distanceSquared) && distanceSquared >= 0.0
				&& distanceSquared <= RADIUS * RADIUS;
	}
}
