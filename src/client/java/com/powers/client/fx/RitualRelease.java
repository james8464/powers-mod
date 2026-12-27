package com.powers.client.fx;

import com.powers.fx.AstralSign;

/** World-aligned, phased finales in units of the projected sky radius. No additional render passes. */
record RitualRelease(RitualSkyMesh mesh, double age, int stride, int light, int edge, int glass, int clear) {
	void draw(AstralSign sign, boolean dark) {
		double turn = (dark ? -1 : 1) * age;
		switch (sign) {
			case SUN -> rain();
			case SPROUT -> seedlings(turn);
			case EYE -> constellations(turn);
			case UNBIND -> looseChain(turn);
			case DAWN -> sunrise(turn);
			case PHOENIX, HERALD -> unfurl(sign, turn);
			case BREACH -> fracture(turn);
			case STAR -> survey();
			case HEARTH, SEAL, DOME -> vault(sign);
			case HOURGLASS -> sand(turn);
			default -> throw new IllegalArgumentException("No release for " + sign);
		}
	}

	/** Cleansing Rain falls in distinct drops, each leaving a small flash at the surface. */
	private void rain() {
		for (int i = 0; i < 48; i += stride) {
			double a = i * 2.399963;
			double r = .25 + .73 * Math.sqrt((i + .5) / 48);
			double phase = age * .047 + i * .41421;
			double f = phase - Math.floor(phase);
			double h = .018 + .63 * (1 - f * f);
			blade(a, r, h, r, h + .03 + .06 * f, .007, h + .018, .004);
			if (f > .8) {
				double w = .027 * (f - .8) * 5;
				blade(a, r - w, .013, r + w, .013, w, .018, 0);
			}
		}
	}

	/** Each sprout unfolds where it grew. The front moves across the plot, not through the sky. */
	private void seedlings(double turn) {
		for (int i = 0; i < 18; i += stride) {
			double a = i * 2.399963;
			double r = .29 + .58 * i / 18;
			double grow = RitualSky.smooth((age + 4 - i) / 13);
			double h = grow * (.148 + .049 * Math.sin(i * 4.2));
			double curl = .021 * Math.sin(turn * .11 + i) * grow;
			blade(a, r, .008, r + curl, h, .009 * grow, h * .53, .004 * grow);
			for (int side = -1; side <= 1; side += 2) {
				double y = h * (.57 + .23 * side);
				blade(a, r + curl, y, r + curl + .092 * grow * side, y + .061 * grow,
						.035 * grow, y + .052 * grow, 0);
			}
		}
	}

	/** A broken chart of stars rises above the sight line. Each arc traces from its first star. */
	private void constellations(double turn) {
		for (int arc = 0; arc < 4; arc++) {
			double px = 0, py = 0, pz = 0;
			for (int i = 0; i <= 6; i += stride) {
				double visible = RitualSky.smooth((age + 2 - i * 2) / 7);
				if (visible == 0) break;
				double a = arc * Math.PI / 2 + .186 * i + turn * .004;
				double r = .84 + .072 * Math.sin(i * 1.8 + arc);
				double x = r * Math.cos(a), z = r * Math.sin(a);
				double y = .31 + .077 * Math.sin(i * 2.74 + arc * 4.5 + turn * .025);
				if (i != 0) {
					double u = px + (x - px) * visible, v = py + (y - py) * visible, w = pz + (z - pz) * visible;
					mesh.point(px, py - .002, pz, glass);
					mesh.point(px, py + .002, pz, edge);
					mesh.point(u, v + .002, w, edge);
					mesh.point(u, v - .002, w, glass);
				}
				mesh.star(x, y, z, visible * (i == 0 ? .017 : .008), light);
				px = x;
				py = y;
				pz = z;
			}
		}
	}

	/** Alternating links recoil from the break and unravel into the ground. */
	private void looseChain(double turn) {
		for (int i = 0; i < 16; i += stride) {
			double snap = RitualSky.smooth((age - 2 - (i % 5)) / 30);
			double a = i * Math.TAU / 16 + snap * turn * .016;
			double radius = .64 + snap * (.17 + .1 * Math.cos(i * 2.81));
			double y = .016 + .16 * (1 - snap) + .22 * Math.sin(Math.PI * snap);
			double c = Math.cos(a), s = Math.sin(a);
			double gap = 1.2 * snap;
			int steps = stride == 1 ? 12 : 8;
			double px = 0, py = 0, pz = 0;
			for (int j = 0; j <= steps; j++) {
				double p = gap + (Math.TAU - 2 * gap) * j / steps;
				double t = .146 * Math.cos(p), w = .064 * Math.sin(p);
				double r = radius + (i % 2 == 0 ? w : 0);
				double x = r * c - t * s, z = r * s + t * c;
				double h = y + (i % 2 == 0 ? t * snap : w);
				if (j > 0) {
					mesh.point(px, py, pz, edge);
					mesh.point(x, h, z, edge);
					mesh.point(x + .011 * c, h + .014, z + .011 * s, light);
					mesh.point(px + .011 * c, py + .014, pz + .011 * s, glass);
				}
				px = x;
				py = h;
				pz = z;
			}
		}
	}

	/** Daybreak rises from the east and sweeps towards the west. */
	private void sunrise(double turn) {
		int rays = 48 / stride;
		for (int i = 0; i < rays; i++) {
			double a = Math.TAU * i / rays;
			double rise = RitualSky.smooth((age - 16 * (1 - Math.cos(a))) / 24);
			double r = .81;
			double h = (.37 + .13 * Math.cos(6 * a + turn * .041)) * rise;
			double w = 2.6 * r / rays;
			blade(a, r, .01, r + h * .46, .01 + h, w, .01, 0);
			blade(a, r, .01, r * .48, .018, w, .015, 0);
		}
	}

	/** Flight feathers open from the shoulder towards the wingtips. */
	private void unfurl(AstralSign sign, double turn) {
		int groups = sign == AstralSign.HERALD ? 4 : 2;
		int feathers = 18 / stride;
		for (int i = 0; i < groups; i++) {
			double axis = Math.TAU * i / groups;
			for (int j = 0; j < feathers; j++) {
				double u = (j + .5) / feathers;
				double grow = RitualSky.smooth((age - 19 * u) / 22);
				double wave = Math.sin(turn * .091 - u * 3);
				double a = axis + (u - .5) * .79;
				double root = .16 + .28 * u;
				double y = .24 + .19 * u + .056 * wave;
				double reach = .34 + .21 * Math.sin(Math.PI * u);
				double lift = .42 * u - .12 + .12 * wave;
				blade(a, root, y, root + grow * reach, y + grow * lift,
						grow * .62 / feathers, y + .16 * grow, grow * .054);
			}
		}
	}

	/** Ward plates split on impact. */
	private void fracture(double turn) {
		int pieces = 24 / stride;
		for (int i = 0; i < pieces; i++) {
			double f = RitualSky.smooth((age - 5 - (i % 5) * 1.7) / 51);
			double a = Math.TAU * i / pieces + .11 * f;
			double r = .34 + .61 * f * f;
			double y = .08 + (.28 + .06 * (i % 4)) * Math.sin(f * Math.PI);
			double w = (1 - f * .74) * 1.05 / pieces;
			double spin = turn * .086 + i;
			double tilt = .21 * Math.cos(spin);
			blade(a, r, y, r + tilt, y + .2 * Math.sin(spin), w, y + .055, .09 * Math.sin(spin));
			blade(a, r, y, r - tilt * .65, y - .16, w * .54, y - .11, 0);
		}
	}

	/** Cartography locks to the cardinal axes. */
	private void survey() {
		for (int i = 0; i < 16; i++) {
			double a = Math.TAU * i / 16;
			double reach = RitualSky.smooth((age - 5 * (i % 4)) / 24);
			double r = reach * (i % 4 == 0 ? .99 : i % 2 == 0 ? .74 : .53);
			blade(a, 0, .045, r, .045, .011, .045, 0);
			blade(a, r, .045, r, .045 + .19 * reach, .033 * reach, .12, .012);
		}
	}

	/** From ground up, buttresses rise and meet over the hearth. The seal closes in reverse. */
	private void vault(AstralSign sign) {
		boolean lock = sign == AstralSign.SEAL;
		boolean dome = sign == AstralSign.DOME;
		int arches = dome ? 12 : lock ? 8 : 6;
		for (int i = 0; i < arches; i++) {
			double a = Math.TAU * i / arches;
			double u = RitualSky.smooth((age - i * 1.3) / 29);
			double height = dome ? .12 : lock ? .36 : .27;
			double r = lock ? .81 - .42 * u : dome ? .52 : .46;
			double base = lock ? height * (1 - u) : .01;
			double top = lock ? height : base + height * u;
			blade(a, r, base, r, top, .046 * u, (base + top) * .5, .044 * u);
			for (int side = -1; side <= 1; side += 2) {
				double angle = Math.PI / arches * side;
				double peak = top + (dome ? .062 : .17) * u;
				double c = Math.cos(a), s = Math.sin(a);
				double dx = Math.cos(a + angle) * r, dz = Math.sin(a + angle) * r;
				mesh.point(c * r, top, s * r, light);
				mesh.point(dx, peak, dz, edge);
				mesh.point(dx, peak + .035 * u, dz, glass);
				mesh.point(c * r, top + .07 * u, s * r, edge);
			}
			blade(a, r, top, .06, .61, dome ? .12 : .028, top + (.61 - top) * .74, .032);
		}
	}

	/** Time runs backwards through the waist of the hourglass as the recalled soul rises. */
	private void sand(double turn) {
		for (int i = 0; i < 72; i += stride) {
			double t = i * .618034 + age * .018;
			double f = t - Math.floor(t);
			double a = i * 2.399963 + turn * .021;
			double r = .026 + .42 * Math.abs(2 * f - 1);
			double y = .61 * f;
			double size = Math.sin(Math.PI * f);
			blade(a, r, y, r + (f < .5 ? .08 : -.08) * size, y - .058 * size,
					.009 * size, y - .014 * size, 0);
		}
	}

	/** A folded, tapered strip with a bright crease and a transparent trailing edge. */
	private void blade(double angle, double from, double base, double to, double tip,
			double half, double shoulder, double fold) {
		double c = Math.cos(angle), s = Math.sin(angle);
		double mid = (from + to) * .5;
		for (int side = -1; side <= 1; side += 2) {
			mesh.point(from * c, base, from * s, edge);
			mesh.point(mid * c - s * half * side, shoulder, mid * s + c * half * side, side < 0 ? glass : clear);
			mesh.point(to * c, tip, to * s, light);
			mesh.point(c * (mid + fold), (base + tip) * .5, s * (mid + fold), side < 0 ? light : edge);
		}
	}
}
