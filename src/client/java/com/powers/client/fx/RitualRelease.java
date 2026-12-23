package com.powers.client.fx;

import com.powers.fx.AstralSign;

/** World-aligned, phased finales in units of the projected sky radius. No additional render passes. */
record RitualRelease(RitualSkyMesh mesh, double age, int stride, int light, int edge, int glass, int clear) {
	void draw(AstralSign sign, boolean dark) {
		double turn = (dark ? -1 : 1) * age;
		switch (sign) {
			case SUN, DAWN -> sunrise(sign == AstralSign.DAWN, turn);
			case SPROUT, PHOENIX, HERALD -> unfurl(sign, turn);
			case BREACH, UNBIND -> fracture(sign == AstralSign.UNBIND, turn);
			case STAR, EYE -> survey(sign == AstralSign.EYE, turn);
			case HEARTH, SEAL, DOME -> vault(sign);
			case HOURGLASS -> sand(turn);
			default -> throw new IllegalArgumentException("No release for " + sign);
		}
	}

	/** A cleansing wave travels across the floor, each ray rising as the front passes. */
	private void sunrise(boolean dawn, double turn) {
		int rays = 48 / stride;
		double sweep = RitualSky.smooth(age / 58);
		for (int i = 0; i < rays; i++) {
			double a = Math.TAU * i / rays;
			double rise = RitualSky.smooth((age - (dawn ? 16 * (1 - Math.cos(a)) : 6)) / 24);
			double r = dawn ? .81 : .16 + .76 * sweep;
			double h = (.37 + .13 * Math.cos(6 * a + turn * .041)) * rise;
			double w = 2.6 * r / rays;
			blade(a, r, .01, r + h * .46, .01 + h, w, .01, 0);
			blade(a, r, .01, r * .48, .018, w, .015, 0);
		}
	}

	/** Leaves grow in opposing pairs. Flight feathers open from the shoulder towards the wingtips. */
	private void unfurl(AstralSign sign, double turn) {
		boolean plant = sign == AstralSign.SPROUT;
		int groups = plant ? 8 : sign == AstralSign.HERALD ? 4 : 2;
		int feathers = (plant ? 6 : 18) / stride;
		for (int i = 0; i < groups; i++) {
			double axis = Math.TAU * i / groups;
			for (int j = 0; j < feathers; j++) {
				double u = (j + .5) / feathers;
				double grow = RitualSky.smooth((age - 19 * u) / 22);
				double wave = Math.sin(turn * .091 - u * 3);
				double a = axis + (plant ? (j % 2 == 0 ? 1 : -1) * .18 : (u - .5) * .79);
				double root = plant ? .47 * (1 - u) : .16 + .28 * u;
				double y = plant ? .44 * u : .24 + .19 * u + .056 * wave;
				double reach = plant ? .22 + .07 * wave : .34 + .21 * Math.sin(Math.PI * u);
				double lift = plant ? .24 : .42 * u - .12 + .12 * wave;
				blade(a, root, y, root + grow * reach, y + grow * lift,
						grow * (plant ? .076 : .62 / feathers), y + .16 * grow, grow * .054);
			}
		}
	}

	/** Ward plates split on impact. Dispel winds the loose shards back into a single point. */
	private void fracture(boolean inward, double turn) {
		int pieces = 24 / stride;
		for (int i = 0; i < pieces; i++) {
			double f = RitualSky.smooth((age - 5 - (i % 5) * 1.7) / 51);
			double a = Math.TAU * i / pieces + (inward ? f * turn * .04 : .11 * f);
			double r = inward ? .76 * (1 - f) : .34 + .61 * f * f;
			double y = inward ? .08 + .53 * f : .08 + (.28 + .06 * (i % 4)) * Math.sin(f * Math.PI);
			double w = (inward ? 1 - f : 1 - f * .74) * 1.05 / pieces;
			double spin = turn * .086 + i;
			double tilt = .21 * (inward ? 1 - f : 1) * Math.cos(spin);
			blade(a, r, y, r + tilt, y + .2 * Math.sin(spin), w, y + .055, .09 * Math.sin(spin));
			blade(a, r, y, r - tilt * .65, y - .16, w * .54, y - .11, 0);
		}
	}

	/** Cartography locks to the cardinal axes. Augury casts a rotating fan from the pupil. */
	private void survey(boolean eye, double turn) {
		int count = eye ? 36 / stride : 16;
		for (int i = 0; i < count; i++) {
			double a = eye ? turn * .037 + (i % 2) * Math.PI + .84 * i / count : Math.TAU * i / count;
			double reach = RitualSky.smooth((age - (eye ? 0 : 5 * (i % 4))) / 24);
			double r = reach * (eye ? .69 : i % 4 == 0 ? .99 : i % 2 == 0 ? .74 : .53);
			double top = eye ? .61 : .045;
			blade(a, 0, top, r, .045, eye ? .024 : .011, (top + .045) * .5, 0);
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
