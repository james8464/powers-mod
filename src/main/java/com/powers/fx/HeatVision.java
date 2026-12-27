package com.powers.fx;

/** A beam update identifies one pair of eyes, even when several casters overlap. */
public final class HeatVision {
	public static final int SUNFIRE = 0xFF2813;
	public static final int MENDING = 0x5EF0CE;

	private HeatVision() {}

	public static int tint(boolean dark, boolean mending) {
		if (dark) return mending ? CastPalette.THORN : CastPalette.DARK;
		return mending ? MENDING : SUNFIRE;
	}

	/** Support light and its corrupted variant never produce the burning channel sound. */
	public static boolean burns(int tint) {
		return tint == SUNFIRE || tint == CastPalette.DARK;
	}

	/** The high word holds the caster. The low word holds 26 clock bits and a saturating age so the focus phase never repeats. */
	public static long eventId(int caster, int tick, int age) {
		return ((long) caster << 32) | ((tick & 0x03FF_FFFFL) << 6) | Math.clamp(age, 0, 63);
	}

	public static int caster(long id) {
		return (int) (id >>> 32);
	}

	public static int age(long id) {
		return (int) (id & 63);
	}
}
