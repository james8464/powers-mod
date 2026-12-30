package com.powers.power.abilities;

import com.powers.fx.CastPalette;
/** Boss-capable but hard-capped vitality conversion for non-player vessels. */
public final class EnergyDrainRules {
	public static final int RESISTANCE_TICKS = 8;
	public static final String EARTHED = "blackcap_earthed";
	private static final int MAX_MOB_CONVERSION = 120;

	private EnergyDrainRules() {
	}

	/** Keep one energy in reserve and never overfill the receiving pool. */
	static int giftAmount(int donor, int receiver, int capacity, int limit) {
		if (donor <= 1 || receiver < 0 || receiver >= capacity || limit <= 0) return 0;
		return Math.min(donor - 1, Math.min(capacity - receiver, limit));
	}

	public static float mobCompletionDamage(float maximumHealth) {
		return Math.min(1_200.0F, (float) (Math.max(0.0F, maximumHealth) * 0.30D));
	}

	public static float mobPulseDamage(float maximumHealth) {
		return Math.min(40.0F, (float) (Math.max(0.0F, maximumHealth) * 0.02D));
	}

	/** Health-scaled once-per-ritual reservoir, capped independently of target health. */
	public static int mobConversionCap(float maximumHealth) {
		return Math.min(MAX_MOB_CONVERSION,
				Math.max(0, (int) Math.ceil(Math.max(0.0F, maximumHealth) * 0.20D)));
	}

	/** Grants only the unspent part of one ritual's immutable conversion budget. */
	public static int conversionGrant(int requested, int alreadyConverted, int cap) {
		return Math.min(Math.max(0, requested), Math.max(0, cap - Math.max(0, alreadyConverted)));
	}

	/** Holding crouch is a short continuous contest; releasing resets progress. */
	public static int resistanceProgress(int current, boolean resisting) {
		return resistanceProgress(current, resisting, false);
	}

	// Count work done per tick. Equipping a rod late cannot double past progress.
	static int resistanceProgress(int current, boolean resisting, boolean earthed) {
		if (!resisting) return 0;
		return Math.min(RESISTANCE_TICKS, Math.clamp(current, 0, RESISTANCE_TICKS) + (earthed ? 2 : 1));
	}

	public static boolean countered(int resistanceProgress) {
		return resistanceProgress >= RESISTANCE_TICKS;
	}

	/** Brightens the tether as the target approaches a successful interruption. */
	public static int tetherStressColor(int resistanceProgress) {
		double progress = Math.clamp((double) resistanceProgress / RESISTANCE_TICKS, 0.0D, 1.0D);
		int base = CastPalette.DARK & 0xFF;
		int intensity = (int) Math.round(base + (0xD8 - base) * progress);
		return intensity * 0x010101;
	}
}
