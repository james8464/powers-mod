package com.powers.fx;

import com.powers.magic.MagicSignificance;

import java.util.function.Supplier;

/** Immutable alignment colours. The bounded scope follows synchronous effects through nested casts. */
public final class CastPalette {
	public static final int DARK = 0x121212;
	public static final int LIGHT = 0xFFD96C;
	public static final int THORN = 0x393939;
	public static final int INK = 0x030303;
	private static final ScopedValue<Boolean> CORRUPTED = ScopedValue.newInstance();

	private CastPalette() {}

	public static boolean isDark(int rgb) {
		return rgb <= 0x555555 && rgb == (rgb & 255) * 0x010101;
	}

	/** Keep low-key fireballs, lightning and passive matter in their authored palettes. */
	public static boolean themed(MagicSignificance significance) {
		return switch (significance) {
			case NONE, MINIMAL -> false;
			case STANDARD, RITUAL, COSMIC -> true;
		};
	}

	/** Restore the enclosing palette even when an ability throws or triggers another cast. */
	public static <T> T during(boolean dark, Supplier<T> operation) {
		if (dark == corrupted()) return operation.get();
		return ScopedValue.where(CORRUPTED, dark).call(operation::get);
	}

	/** Bind a channel's original palette during a later visual beat. */
	public static void run(boolean dark, Runnable operation) {
		if (dark == corrupted()) operation.run();
		else ScopedValue.where(CORRUPTED, dark).run(operation);
	}

	public static boolean corrupted() {
		return CORRUPTED.orElse(false);
	}

	/** A ward belongs to its defender. Its colour must survive an attacker's visual scope. */
	static int shape(ShapeFxKind kind, int rgb) {
		if (!corrupted()) return rgb;
		return switch (kind) {
			case RING, RUNE, SPIRAL, DEPARTURE, ARRIVAL -> DARK;
			default -> rgb;
		};
	}
}
