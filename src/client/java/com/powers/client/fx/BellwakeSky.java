package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** One private star chart per innate. A path is a sequence of xy pairs, with spaces lifting the pen. */
final class BellwakeSky {
	private static final Map<Integer, BellwakeSky> STARS = charts();
	private final int[] path;
	private final int[] stars;
	private final boolean quiet;

	private static Map<Integer, BellwakeSky> charts() {
		var charts = new HashMap<Integer, BellwakeSky>();
		add(charts, "size_morph", "1018 6068 1161 1464 1767"); // Ladder
		add(charts, "time_shift", "17774471114417 354455 2353"); // Hourglass
		add(charts, "flight", "4875431548 4843 1575 43325130"); // Kite and loose tail
		add(charts, "starfall", "062748 884425 5722 7521 1368"); // Falling sky
		add(charts, "void_beam", "042648664534242204 2684"); // Eclipse
		add(charts, "fireball", "1537577515 2565612125 374857 4244"); // Lantern
		add(charts, "lightning_strike", "58244420653558 4140 2060"); // Lightning rod
		add(charts, "thunderclap", "1628786616 36315156"); // Hammer
		add(charts, "speed_burst", "1177 377773 021120 132231"); // Arrow
		add(charts, "telekinesis", "06173746351506 3571 7182 6273"); // Key
		add(charts, "energy_beam", "2136566121 36485636 2656 3605 5685"); // Lighthouse
		add(charts, "super_speed", "042648668462402204 044484 484440 264462 664422"); // Wheel
		add(charts, "breezy_bash", "0383622103 43481444 487454"); // Sailboat
		add(charts, "invisibility", "0888 4813010813 4873818873 1321 7361"); // Curtain
		add(charts, "time_freeze", "1223364856637212 324052 4748"); // Bell
		add(charts, "forcefield", "042748678464442404 48413222"); // Umbrella
		add(charts, "gravity_displacement", "2060 4048 1676 16022216 76528276"); // Scales
		add(charts, "vessel_possession", "07468772411207 15263415 54667554 3353"); // Mask
		add(charts, "astral_projection", "08445776856381502131421308"); // Bird
		add(charts, "energy_drain", "1777533317 67857464 4340 2060"); // Empty cup
		add(charts, "ice_manipulation", "0025476580 0787 1712 3736 5756 7772"); // Bridge
		add(charts, "plant_healing_acceleration", "4048 42132444 42736444 45162747 45766747"); // Wheat
		add(charts, "double_health", "210406172637464421 614446576677868461"); // Two hearts
		return Map.copyOf(charts);
	}

	private static void add(Map<Integer, BellwakeSky> charts, String id, String lines) {
		boolean quiet = id.equals("fireball") || id.equals("lightning_strike");
		if (charts.put(id.hashCode(), new BellwakeSky(lines, quiet)) != null) {
			throw new IllegalStateException("Ambiguous innate signature " + id);
		}
	}

	private BellwakeSky(String lines, boolean quiet) {
		this.quiet = quiet;
		int[] decoded = new int[lines.length()];
		int n = 0;
		for (int i = 0; i < lines.length();) {
			char x = lines.charAt(i++);
			decoded[n++] = x == ' ' ? -1 : (x - '0') * 10 + lines.charAt(i++) - '0';
		}
		path = Arrays.copyOf(decoded, n);
		stars = Arrays.stream(path).filter(i -> i >= 0).distinct().toArray();
	}

	static BellwakeSky forSeed(int seed) {
		return STARS.get(seed);
	}

	void draw(InvocationRenderer.Stroke hand, VertexConsumer out) {
		boolean dark = CastPalette.isDark(hand.cue().rgb());
		double age = hand.reduced() ? .42 : hand.t();
		double wake = RitualSky.smooth(age / .37);
		double fade = hand.scale() * RitualSky.smooth((1 - hand.t()) / .46) * (quiet ? .58 : 1);
		int rgb = dark ? CastPalette.INK : hand.cue().rgb();
		int thread = rgb | ((int) (205 * fade) << 24);
		int haze = rgb | ((int) (65 * fade) << 24);
		int star = (dark ? 0x939393 : 0xfff9dd) | ((int) (230 * fade) << 24);
		var p = new Vector3f();
		double side = (hand.cue().seed() & 1) == 0 ? -1 : 1;
		double cx = side * (.63 - .11 * wake);
		double cy = .28 + .17 * wake + .08 * age;
		double size = (.041 + .014 * wake) * (quiet ? .68 : 1);
		if (!quiet && !hand.reduced()) {
			// Two ribbons leave the palms. Only the nearer one curls into the first star.
			for (int arm = -1; arm <= 1; arm += 2) {
				double x = arm * .84, y = -.72;
				double reach = arm == side ? 1 : .52;
				for (int i = 1; i <= 9; i++) {
					double u = i / 9.0 * reach * (.45 + wake * .55);
					double a = arm * (.84 + .19 * Math.sin(u * Math.PI) - .32 * u)
							+ (stars[0] / 10 - 4) * size * u;
					double b = -.72 + (cy + .72 + (stars[0] % 10 - 4) * size) * u;
					hand.line(out, p, x, y, a, b, .014 * (1 - u), haze);
					hand.line(out, p, x, y, a, b, .003, thread);
					x = a;
					y = b;
				}
			}
		}
		int from = -1;
		for (int to : path) {
			if (from >= 0 && to >= 0) {
				double x = cx + (from / 10 - 4) * size, y = cy + (from % 10 - 4) * size;
				double a = cx + (to / 10 - 4) * size, b = cy + (to % 10 - 4) * size;
				if (!hand.reduced()) hand.line(out, p, x, y, a, b, .013, haze);
				hand.line(out, p, x, y, a, b, .0045, thread);
			}
			from = to;
		}
		for (int i = 0; i < stars.length; i++) {
			double x = cx + (stars[i] / 10 - 4) * size, y = cy + (stars[i] % 10 - 4) * size;
			double pulse = 1 - Math.min(1, Math.abs(i / (double) stars.length - age * 1.52) * 5);
			double r = size * (.27 + .48 * pulse + (i == 0 ? .23 : 0));
			if (!hand.reduced()) hand.line(out, p, x, y - r * 1.7, x, y + r * 1.7, r, haze);
			hand.line(out, p, x, y - r, x, y + r, .005, star);
			hand.line(out, p, x - .74 * r, y, x + .74 * r, y, .004, dark ? thread : star);
		}
	}
}
