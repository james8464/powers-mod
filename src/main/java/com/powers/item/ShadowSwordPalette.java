package com.powers.item;

/** Deterministically corrupts an existing power colour into a dark sword palette. */
public final class ShadowSwordPalette {
	public record Palette(int primary, int secondary) {
	}

	private ShadowSwordPalette() {
	}

	public static Palette corrupt(int original) {
		// Preserve a hint of the source's brightness without leaking its hue.
		int luma = (54 * (original >>> 16 & 255) + 183 * (original >>> 8 & 255)
				+ 19 * (original & 255)) >>> 8;
		return new Palette(gray(4 + (luma >>> 4)), gray(23 + (luma >>> 3)));
	}

	private static int gray(int intensity) {
		return intensity * 0x010101;
	}
}
