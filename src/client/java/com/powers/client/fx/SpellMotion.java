package com.powers.client.fx;

import com.powers.fx.BeamFxStyle;
import com.powers.magic.fx.FxBeat;
import com.powers.magic.fx.FxMotif;

/** Geometry in blocks and velocity in blocks per client tick. Never changes hit detection. */
public final class SpellMotion {
	private SpellMotion() {}

	record Flow(double radial, double tangent, double rise) {}

	static Flow flow(FxBeat beat, FxMotif motif, boolean reduced) {
		if (reduced) return new Flow(0, 0, 0);
		return switch (beat) {
			case ANTICIPATION -> new Flow(-0.065, 0.024, 0.009);
			case AFTERMATH -> new Flow(0.006, -0.012, 0.024);
			case IMPACT, RELEASE -> switch (motif) {
				case RING -> new Flow(0.11, 0, 0.004);
				case SPIRAL, TETHER -> new Flow(0.012, 0.084, 0.058);
				case ECLIPSE -> new Flow(-0.075, -0.05, 0);
				case SHARD, FRACTURE -> new Flow(0.095, 0.008, 0.045);
				case FORK -> new Flow(0.056, 0, -0.086);
				case ROOT -> new Flow(0.014, 0, 0.082);
				case GLYPH -> new Flow(0, 0.02, 0.009);
			};
		};
	}

	// Pin the impact, keep sparse beams legible and preserve the centre line at regular intervals.
	static double radius(BeamFxStyle style, int i, int count, double length, boolean reduced) {
		if (reduced || count < 8 || i == count || i % 3 == 0) return 0;
		double envelope = Math.min(1, length / 5) * Math.sin(Math.PI * i / count);
		return envelope * switch (style) {
			case ELECTRIC, SPARK, FRACTURE -> 0.20;
			case ECLIPSE, PORTAL, RIBBON, SOUL -> 0.18;
			case FLAME, SHARD, ROOT -> 0.12;
			default -> 0.065;
		};
	}

	static double angle(BeamFxStyle style, int i, int count, double phase) {
		double turn = 2 * Math.PI * i / count;
		return phase + switch (style) {
			case ELECTRIC, SPARK, FRACTURE -> i * 2.39996 + Math.sin(i * 1.7);
			case ECLIPSE, PORTAL -> -turn * 2 + (i % 2) * Math.PI;
			case FLAME, ROOT -> turn + (i % 2) * Math.PI;
			default -> turn * 2;
		};
	}

	public static float size(float age) {
		float t = Math.clamp(age, 0f, 1f);
		float growth = smooth(Math.min(1f, t * 6f));
		float decay = smooth(Math.min(1f, (1f - t) * 1.65f));
		return (0.55f + 0.65f * growth) * decay;
	}

	private static float smooth(float t) {
		return t * t * (3f - 2f * t);
	}

	/** Cap apparent half-width, then feather away sprites crossing the camera. */
	public static float cameraSize(float size, double distanceSquared) {
		if (distanceSquared <= 0.01) return 0;
		// Distant sprites keep their authored size without a square root.
		if (distanceSquared >= 1 && distanceSquared * 0.0016 >= size * size) return size;
		float distance = (float) Math.sqrt(distanceSquared);
		float fade = smooth(Math.clamp((distance - 0.1f) / 0.6f, 0f, 1f));
		return Math.min(size, distance * 0.04f) * fade;
	}
}
