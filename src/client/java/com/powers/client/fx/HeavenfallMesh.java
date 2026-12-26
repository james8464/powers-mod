package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.spell.CelestialRuinRules;

/**
 * The ground and the firmament use different scales. This mesh stays fixed to the
 * original strike site even as the sky expands past the observer. All distances
 * here are in blocks, including the advancing edge of the surface destruction.
 */
final class HeavenfallMesh {
	private static final int SIDES = 72;
	private static final double[] X = new double[SIDES + 1], Z = new double[SIDES + 1];
	private static final double[] ROUGH = new double[SIDES + 1];
	static {
		for (int i = 0; i <= SIDES; i++) {
			X[i] = Math.cos(Math.TAU * i / SIDES);
			Z[i] = Math.sin(Math.TAU * i / SIDES);
			ROUGH[i] = noise(i % SIDES);
		}
	}

	private final VertexConsumer out;
	private final double x, y, z, strength, time, distance;
	private final int stride, core, edge, plasma, smoke;
	private final boolean dark, reduced, impact;

	HeavenfallMesh(VertexConsumer out, RitualSky sky, double scale, boolean reduced) {
		this.out = out;
		this.reduced = reduced;
		impact = sky.stage() == RitualSky.Stage.IMPACT;
		time = reduced ? (impact ? 54 : 600) : sky.age();
		strength = sky.opacity() * scale;
		dark = sky.dark();
		// Black carries the mass of the corrupted plume. Narrow silver edges allow
		// its silhouette to survive at night without tinting the whole explosion.
		core = dark ? 0x010101 : 0xFFFDE1;
		edge = dark ? 0xDFDFDF : 0xFFFFFF;
		plasma = dark ? 0x141414 : 0xFFAB24;
		smoke = dark ? 0x2D2D2D : 0xAD3815;
		var pos = sky.origin();
		distance = pos.length();
		stride = reduced || distance > 1200 ? 3 : scale < 0.8 || distance > 540 ? 2 : 1;
		x = pos.x;
		y = pos.y;
		z = pos.z;
	}

	void draw() {
		double pressure = RitualSky.smooth((time - CelestialRuinRules.COUNTDOWN_TICKS + 170) / 170);
		if (impact) {
			double height = 54 + 142 * (1 - Math.exp(-time / 26)) + 0.09 * time;
			double hold = 1 - RitualSky.smooth((time - 156) / 310);
			// Pull the hot core back into the bowl so observers can see the excavation.
			double recoil = 1 - RitualSky.smooth((time - 12) / 105);
			pillar(height, 5 + 6 * hold + 25 * recoil, 0.16 + 0.22 * hold + 0.62 * recoil);
			if (reduced) return;
			fissures(height * 0.69, 0.95 - 0.58 * RitualSky.smooth(time / 315));
			surface();
			ejecta();
			if (hold > 0) {
				crown(height, hold);
				flash(hold);
			}
		} else {
			// The vertical lure gives ground-level witnesses a direct line from
			// the ground to the occulted sun. It narrows just before the strike.
			double height = 87 + 32 * pressure;
			double dive = reduced ? 0 : RitualSky.smooth((time - CelestialRuinRules.COUNTDOWN_TICKS + 100) / 90);
			pillar(height, (4 + 8 * pressure) * (1 - 0.76 * dive), 0.62 + pressure * 0.36);
			if (reduced) return;
			pinions(height, dive);
			if (pressure > 0) fissures(height, pressure);
			descent(height, pressure);
		}
	}

	/** The same integer seed always gives the same trajectory, regardless of frame rate. */
	private static double noise(int n) {
		int k = n * 0x9E3779B9 + 0x2CD5659F;
		k = (k ^ k >>> 16) * 0x7FEB352D;
		return ((k ^ k >>> 15) & 0xFFFF) / 65535.0;
	}

	private int color(int rgb, double opacity) {
		return rgb | ((int) (255 * Math.clamp(opacity * strength, 0, 1)) << 24);
	}

	private void point(double u, double v, double w, int argb) {
		RitualSkyMesh.worldVertex(out, x + u, y + v, z + w, argb);
	}

	private void ringPoint(int i, double r, double h, int argb) {
		point(X[i] * r, h, Z[i] * r, argb);
	}

	private void band(int i, int j, double r, double h, int c, double radius, double height, int upper) {
		ringPoint(i, r, h, c);
		ringPoint(j, r, h, c);
		ringPoint(j, radius, height, upper);
		ringPoint(i, radius, height, upper);
	}

	/** Tapered fluted column. The upper filaments tear into the sky as the lower ones collapse. */
	private void pillar(double height, double waist, double power) {
		// Fade the shell when the observer crosses its walls, including overhead.
		double clearance = Math.hypot(x, z) - 2.4 * waist;
		double close = .06 + .94 * RitualSky.smooth(clearance / Math.max(10, waist * 2));
		double alpha = close * power * (impact ? .68 : .84);
		// Carry the root through the opening bowl. Solid terrain hides the buried end.
		double root = impact ? -4 - 196 * RitualSky.smooth(time / 64) : -4;
		int bands = reduced ? 12 : SIDES;
		int step = SIDES / bands * stride;
		double turn = time * (dark ? -0.022 : 0.022);
		for (int i = 0; i < SIDES; i += step) {
			int j = i + step;
			double ripple = 0.5 + 0.5 * Math.sin(7 * Math.TAU * i / SIDES + turn);
			double ray = ROUGH[i];
			int base = color(core, alpha * (0.55 + ray * 0.43));
			int hot = color(ray > 0.89 ? edge : core, alpha * (0.46 + ripple * 0.49));
			int side = color(plasma, 0.54 * alpha);
			// The buried end fades below the contact flare. Even at low terrain
			// render distances the warning no longer ends in a hard horizontal cut.
			if (!impact && !reduced) {
				band(i, j, waist * 2.15, -12, smoke, waist * 1.65, .5, base);
				double reach = waist * (3.4 + 1.1 * ripple + ray);
				band(i, j, waist * 1.65, .5, hot, reach, 1.5 + ray * 2, plasma);
			}
			band(i, j, waist * 1.65, impact || reduced ? root : .5, base, waist * 0.62, height * 0.39, hot);
			band(i, j, waist * 0.62, height * 0.39, hot, waist * 1.8, height * 0.84, side);
			if (reduced) continue;
			double peak = height * (0.82 + 0.59 * ray + ripple * 0.21);
			double radius = waist * (1.9 + 1.7 * ray);
			band(i, j, waist * 1.8, height * 0.84, side, radius, peak, smoke);
			// Licks of light bend into the throat, with a bright knee where
			// incoming stone joins the updraft. Their roots follow the cavity.
			double floor = waist * (1.85 + 1.1 * ray + .45 * ripple);
			double knee = (.07 + .15 * ray + .04 * ripple) * height;
			double pinch = waist * (1.25 + .5 * ripple);
			int flame = color(ray > .77 ? edge : plasma, alpha * (.56 + .33 * ripple));
			int tail = (i + (dark ? SIDES - 3 : 3)) % SIDES;
			int tip = (tail + step) % SIDES;
			if (!impact) band(i, j, floor, root - 5 * ray, smoke, pinch, knee, flame);
			else knee = root;
			ringPoint(i, impact ? floor : pinch, knee, flame);
			ringPoint(j, impact ? floor : pinch, knee, impact ? side : flame);
			ringPoint(tip, waist * .76, peak, smoke);
			ringPoint(tail, waist * .76, peak, plasma);
		}
	}

	// Drawn in profile, shoulder first. The leading primaries split at the
	// wrist, then the shorter trailing feathers turn back towards the throat.
	private record Flight(double root, double rise, double tip, double lift, double width) { }
	private static final Flight[] WING = {
			new Flight(30, 25, 128, 89, 6), new Flight(33, 24, 140, 71, 8),
			new Flight(39, 21, 125, 49, 9), new Flight(36, 17, 129, 34, 8),
			new Flight(32, 14, 115, 19, 8), new Flight(30, 11, 102, 7, 7),
			new Flight(26, 8, 98, -9, 7), new Flight(23, 6, 81, -13, 6),
			new Flight(18, 3, 71, -24, 7), new Flight(15, 0, 63, -35, 7),
			new Flight(12, -2, 47, -39, 6), new Flight(8, -5, 32, -49, 5),
			new Flight(4, -7, 24, -38, 4), new Flight(4, 0, 54, 38, 9),
			new Flight(2, -2, 46, 18, 9), new Flight(2, -5, 39, 4, 8)
	};

	/** Uneven wings unfold with the warning chimes. The last note pulls them into the strike. */
	private void pinions(double height, double dive) {
		double gathering = RitualSky.smooth((time - 80) / 360);
		if (gathering <= 0) return;
		double bearing = 0.42 + 0.45 * Math.sin(time * 0.006);
		for (int side = 0; side < 4; side++) {
			boolean lower = side >= 2;
			double awaken = lower ? RitualSky.smooth((time - 600) / 215) : gathering;
			if (awaken <= 0) continue;
			double angle = bearing + (lower ? 1.47 : 0) + (side % 2) * Math.PI;
			double dx = Math.cos(angle), dz = Math.sin(angle);
			double span = (lower ? 0.67 : 1) * (0.21 + 0.79 * awaken) * (1 - 0.93 * dive);
			double anchor = height * (lower ? 0.72 : 1) * (1 - 0.66 * dive);
			for (int i = 0; i < WING.length; i += stride) {
				Flight f = WING[i];
				double scar = noise(493 + side * 31 + i);
				double wave = Math.sin(time * 0.031 - i * 0.27 + side * 0.81);
				double spread = span * (0.88 + scar * 0.21);
				double root = f.root * span;
				double base = anchor + f.rise * span;
				double end = f.tip * spread;
				double high = anchor + (f.lift + wave * 9 - (lower ? 39 : 0)) * spread;
				double shoulder = root + (end - root) * 0.42;
				double mid = base + (high - base) * 0.42 + (9 + wave * 4) * span;
				double curl = (scar * 32 - 11 + wave * 9) * span;
				double w = f.width * span;
				double alpha = awaken * (0.71 + scar * 0.27) * (1 - dive);
				int shaft = color(core, alpha);
				int trim = color(edge, alpha * (0.61 + 0.35 * wave));
				int shade = color(dark ? smoke : plasma, alpha * 0.86);
				// Splayed vanes leave a slit of sky between the tip and its bright barb.
				point(dx * root, base, dz * root, shaft);
				point(dx * shoulder, mid + w, dz * shoulder, trim);
				point(dx * end - dz * curl, high, dz * end + dx * curl, shaft);
				point(dx * shoulder, mid, dz * shoulder, shaft);
				point(dx * root, base, dz * root, shade);
				point(dx * shoulder, mid, dz * shoulder, shaft);
				point(dx * end - dz * curl, high - w * 0.42, dz * end + dx * curl, smoke);
				point(dx * shoulder, mid - w, dz * shoulder, shade);
				point(dx * shoulder, mid + w, dz * shoulder, trim);
				point(dx * shoulder, mid + 1.28 * w, dz * shoulder, plasma);
				point(dx * end - dz * curl, high + w * 0.8, dz * end + dx * curl, trim);
				point(dx * end - dz * curl, high + w * 0.5, dz * end + dx * curl, trim);
			}
		}
	}

	/** Shards accelerate down the perimeter of the original warning cylinder. */
	private void descent(double height, double pressure) {
		for (int i = 0; i < SIDES; i += stride) {
			double cycle = time * (0.009 + ROUGH[i] * 0.012) + noise(i + 113);
			double f = cycle - Math.floor(cycle);
			double h = height * (1 - f * f);
			double r = CelestialRuinRules.BEAM_RADIUS * (1 - 0.8 * pressure * f);
			double w = (0.25 + 1.9 * ROUGH[i]) * Math.sin(Math.PI * f);
			int c = color(i % 5 == 0 ? edge : core, 0.94);
			point(X[i] * r, h - w * 2, Z[i] * r, c);
			point(X[i] * r + Z[i] * w, h, Z[i] * r - X[i] * w, color(plasma, 0.7));
			double top = h + 26 + pressure * 64;
			ringPoint(i, r + 4, top, smoke);
			point(X[i] * r - Z[i] * w, h, Z[i] * r + X[i] * w, color(plasma, 0.7));
		}
	}

	/** A wave of light outruns the slower wall of dislodged material. */
	private void surface() {
		double pressure = 1 - RitualSky.smooth((time - 51) / 81);
		double earth = 1 - RitualSky.smooth((time - CelestialRuinRules.SURFACE_TICKS) / 86);
		if (earth <= 0) return;
		double radius = frontRadius(time);
		double outer = 18 + 6.25 * time;
		int crest = color(edge, 0.96 * earth);
		int wall = color(core, 0.89 * earth);
		int dust = color(smoke, 0.63 * earth);
		double h = crestHeight(0);
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			if (pressure > 0) {
				int rim = color(edge, pressure * 0.95);
				band(i, j, outer, 1, rim, outer + 4, 9, color(plasma, pressure * 0.7));
				band(i, j, outer + 4, 9, color(plasma, pressure * 0.7), outer - 18, 34, smoke);
			}
			double u = radius + 4 * ROUGH[i];
			double v = radius + 4 * ROUGH[j];
			double k = crestHeight(j % SIDES);
			ringPoint(i, u, -3, wall);
			ringPoint(j, v, -3, wall);
			ringPoint(j, v, 2, crest);
			ringPoint(i, u, 2, crest);
			ringPoint(i, u, 2, wall);
			ringPoint(j, v, 2, wall);
			ringPoint(j, v - 5, k * 0.57, dust);
			ringPoint(i, u - 5, h * 0.57, dust);
			ringPoint(i, u - 5, h * 0.57, dust);
			ringPoint(j, v - 5, k * 0.57, dust);
			ringPoint(j, v - 14, k, smoke);
			ringPoint(i, u - 14, h, smoke);
			h = k;
		}
	}

	private double crestHeight(int i) {
		double a = Math.TAU * i / SIDES;
		return 13 + 9 * ROUGH[i] + 5 * Math.sin(5 * a - time * .08) + 3 * Math.sin(11 * a + time * .15);
	}

	static double frontRadius(double ticks) {
		return CelestialRuinRules.SURFACE_RADIUS * Math.sqrt(Math.clamp(ticks / CelestialRuinRules.SURFACE_TICKS, 0, 1));
	}

	/** A short-lived hemispherical fireball with a bright forward lip. */
	private void flash(double hold) {
		double flare = 1 - RitualSky.smooth(time / 38);
		if (flare <= 0) return;
		double r = 15 + 100 * (1 - Math.exp(-time / 21));
		double alpha = hold * flare * (0.21 + 0.79 * RitualSky.smooth((distance - r) / 40));
		int bright = color(edge, alpha);
		int white = color(core, alpha * 0.87);
		int gold = color(plasma, alpha * 0.73);
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			band(i, j, r * 1.1, -4, white, r, r * 0.17, gold);
			band(i, j, r, r * 0.17, gold, r * 0.80, r * 0.45, bright);
			band(i, j, r * 0.80, r * 0.45, bright, r * 0.56, r * 0.62, white);
			band(i, j, r * 0.56, r * 0.62, white, 0, r * 0.75, core);
		}
	}

	/** A curled toroidal cap forms at the top of the rising stem and rolls outwards. */
	private void crown(double height, double hold) {
		double roll = RitualSky.smooth(time / 58);
		double rim = (25 + 93 * roll) * (0.5 + 0.5 * hold);
		double h = height * 0.76;
		int hot = color(edge, 0.83 * hold);
		int body = color(core, 0.79 * hold);
		int ash = color(smoke, 0.62 * hold);
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			double u = rim * billow(i);
			double v = rim * billow(j);
			double a = h + 0.23 * u + roll * (17 * X[i] - 9 * Z[i]);
			double b = h + 0.23 * v + roll * (17 * X[j] - 9 * Z[j]);
			ringPoint(i, rim * 0.21, 0.65 * h, plasma);
			ringPoint(j, rim * 0.21, 0.65 * h, plasma);
			ringPoint(j, v * 0.75, b, body);
			ringPoint(i, u * 0.75, a, body);
			ringPoint(i, u * 0.75, a, body);
			ringPoint(j, v * 0.75, b, body);
			ringPoint(j, v, h, hot);
			ringPoint(i, u, h, hot);
			ringPoint(i, u, h, hot);
			ringPoint(j, v, h, hot);
			ringPoint(j, v * 0.97, h - v * 0.13, ash);
			ringPoint(i, u * 0.97, h - u * 0.13, ash);
			ringPoint(i, u * 0.97, h - u * 0.13, ash);
			ringPoint(j, v * 0.97, h - v * 0.13, ash);
			ringPoint(j, v * 0.77, h - v * 0.24, smoke);
			ringPoint(i, u * 0.77, h - u * 0.24, smoke);
		}
	}

	/** Broad lobes roll through the hot cap while the ragged outer edges drift more slowly. */
	private double billow(int i) {
		double theta = Math.TAU * i / SIDES;
		return 0.86 + 0.21 * Math.sin(3 * theta + time * 0.024)
				+ 0.14 * Math.cos(7 * theta - time * 0.037) + 0.22 * ROUGH[i];
	}

	/** Ballistic jets rise, break into tumbling shards, then fall back into the crater. */
	private void ejecta() {
		double eruption = 1 - RitualSky.smooth((time - 115) / 240);
		if (eruption <= 0) return;
		for (int i = 0; i < SIDES; i += stride) {
			double seed = ROUGH[i];
			double elapsed = time - 10 * seed;
			if (elapsed < 0) continue;
			double flight = 58 + noise(i + 211) * 87;
			int cycle = (int) (elapsed / flight);
			double progress = elapsed / flight - cycle;
			double lift = eruption * (cycle == 0 ? 1 : 0.62);
			double top = (54 + 168 * seed) * lift;
			double range = (114 + 165 * noise(i + 361)) * lift;
			double vent = (i / 9) * Math.TAU / 8 + cycle * 0.47;
			double angle = vent + 0.29 * Math.sin(vent * 3) + 0.45 * (noise(i + 931) - 0.5);
			double dx = Math.cos(angle), dz = Math.sin(angle);
			double spread = (1.8 + seed * 6) * lift;
			double r = range * progress, h = height(progress, top);
			double opacity = Math.min(1, progress * 10) * eruption;
			int tip = color(i % 4 == 0 ? edge : core, opacity);
			double width = spread * Math.min(.36, 2 * progress);
			// The trail follows the same parabola as the head, including the turn at its apex.
			int steps = stride == 1 ? 8 : 4;
			double tail = Math.min(progress, 0.44);
			for (int s = 1; s <= steps; s++) {
				double f = (double) s / steps;
				double t = progress - tail * f;
				double tr = t * range, th = height(t, top);
				int next = color(s == 1 ? core : plasma, opacity * (1 - f));
				double w = spread * (1 - f) * (.32 + .95 * Math.sin(f * Math.PI));
				point(dx * r + dz * width, h, dz * r - dx * width, tip);
				point(dx * r - dz * width, h, dz * r + dx * width, tip);
				point(dx * tr - dz * w, th, dz * tr + dx * w, next);
				point(dx * tr + dz * w, th, dz * tr - dx * w, next);
				width = w;
				tip = next;
				r = tr;
				h = th;
			}
			double head = range * progress;
			double altitude = height(progress, top);
			double spin = angle + time * (0.05 + seed * 0.14);
			double w = spread * 0.62;
			double sx = w * Math.cos(spin), sz = w * Math.sin(spin);
			double ax = head * dx, az = head * dz;
			int lit = color(edge, opacity);
			int rock = color(dark ? core : smoke, opacity);
			point(ax + sx, altitude, az + sz, lit);
			point(ax + sz, altitude + 2 * w, az - sx, rock);
			point(ax - sx, altitude, az - sz, rock);
			point(ax - sz, altitude - 2 * w, az + sx, rock);
			point(ax - sz, altitude, az + sx, lit);
			point(ax + sz, altitude + 2 * w, az - sx, rock);
			point(ax + sz, altitude, az - sx, rock);
			point(ax - sz, altitude - 2 * w, az + sx, color(plasma, opacity));
		}
	}

	private static double height(double f, double peak) {
		return 4 * f * (1 - f) * peak;
	}

	/** Cracks advance from the ruptured sky along seeded, forking fault lines. */
	private void fissures(double height, double power) {
		int count = 12;
		double spread = impact ? 1 + 1.55 * RitualSky.smooth(time / 90) : 0.38 + power * 0.62;
		double max = (impact ? 240 : 180) * spread;
		for (int i = 0; i < count; i += stride) {
			double angle = (i + noise(i) * 0.62) * Math.TAU / count;
			double dx = Math.cos(angle), dz = Math.sin(angle);
			double u = 0, v = height, w = 0;
			double span = max * (0.68 + 0.60 * noise(i + 701));
			for (int j = 1; j <= 12; j++) {
				double t = j / 12.0;
				int seed = i * 79 + j;
				double r = span * t;
				double jitter = (noise(seed + 86) - 0.5) * span * 0.15;
				double a = dx * r + dz * jitter;
				double b = height * (1 - 0.56 * t + 0.24 * (noise(seed) - 0.5));
				double c = dz * r - dx * jitter;
				double thickness = (1.2 + noise(seed + 41) * 3.7) * (1.08 - t) * power;
				fault(u, v, w, a, b, c, dz * thickness, -dx * thickness, power);
				if (j % 3 == 0) {
					double branch = (noise(seed + 84) < 0.5 ? -1 : 1) * span * 0.12;
					fault(a, b, c, a + dz * branch, b - height * 0.25, c - dx * branch,
							dx * thickness * 0.55, dz * thickness * 0.55, power);
				}
				u = a;
				v = b;
				w = c;
			}
		}
	}

	/** Split glass, with a deep seam and a brilliant bevel on one side. */
	private void fault(double u, double v, double w, double a, double b, double c,
			double du, double dw, double power) {
		int bright = color(edge, power);
		int deep = color(core, power);
		point(u - du, v, w - dw, deep);
		point(a - du * 0.7, b, c - dw * 0.7, deep);
		point(a + du * 0.7, b + 0.4, c + dw * 0.7, deep);
		point(u + du, v + 0.4, w + dw, deep);
		point(u + du, v + 0.4, w + dw, bright);
		point(a + du * 0.7, b + 0.4, c + dw * 0.7, bright);
		point(a + du * 2.4, b + 3, c + dw * 2.4, plasma);
		point(u + du * 4.8, v + 5, w + dw * 4.8, plasma);
	}
}
