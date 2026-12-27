package com.powers.client.fx;

import com.powers.fx.AstralSign;

/** Folding sky figures. The outlines are authored in the local tangent plane, lit across their folds. */
final class RitualIcon {
	private static final double[] PRIMARY = {.91, .82, .97, .79, .86, .74, .69, .73, .64, .52, .51, .38};
	private static final double[] ROAD = {-.74,-.08, -.59,.19, -.38,.26, -.28,.51, -.16,.39, 0,0,
			.21,-.14, .46,-.09, .67,-.31, .59,-.48, .46,-.09};
	private static final double[] CUT = {-.39,-.71, -.32,-.37, -.13,-.28, -.22,-.16, 0,0,
			.07,.04, .02,.21, .31,.42, .39,.74};
	private static final double[] BOUGH = {-.02,-.46, -.06,-.28, .03,-.14, 0,.01,
			-.09,.16, .03,.28, .09,.48, .25,.62};
	private final RitualSkyMesh mesh;
	private final RitualSky sky;
	private final int hot, edge, shade, glass, clear, spark, shadow, stride;
	private final double time, turn, growth, lift;

	RitualIcon(RitualSkyMesh mesh, RitualSky sky, double time, int stride, int core, int rim, int haze) {
		this.mesh = mesh;
		this.sky = sky;
		this.time = time;
		this.stride = stride;
		turn = sky.dark() ? -time : time;
		growth = RitualSky.smooth(time / 26);
		lift = sky.stage() == RitualSky.Stage.GATHER ? .32 + .24 * growth : .56 + .44 * growth;
		hot = mesh.color(core, .95);
		edge = mesh.color(rim, .92);
		shade = mesh.color(haze, .54);
		clear = haze;
		glass = mesh.color(rim, .32);
		spark = mesh.color(sky.dark() ? 0xbdbdbd : 0xffffff, .91);
		shadow = mesh.color(sky.dark() ? 0x020202 : 0x231931, .78);
	}

	void draw() {
		switch (sky.sign()) {
			case EYE -> lashes();
			case SUN, DAWN -> sunrise();
			case STAR -> chart();
			case HOST, PHOENIX, HERALD -> flight();
			case BREACH -> rend();
			case UNBIND -> unbind();
			case SPROUT -> tree();
			case HEARTH, DOME, SEAL -> shrine();
			case HOURGLASS -> passage();
			default -> throw new IllegalArgumentException("No sky figure for " + sky.sign());
		}
		if (sky.local()) return;
		// The lower edge of each constellation reaches the horizon, below the caster's crosshair.
		for (int i = 0; i < 48; i += stride) {
			double a = i * 2.39996 + .04 * Math.sin(turn * .08 + i);
			double r = .47 + .37 * (.5 + .5 * Math.cos(i * 5.6 + .016 * turn));
			double x = Math.cos(a) * r, z = Math.sin(a) * r;
			double h = .03 + .12 * Math.pow(.5 + .5 * Math.sin(i * 3.54 + .08 * turn), 2);
			double w = .004 + .018 * h;
			mesh.point(x - w, .008, z + w, edge);
			mesh.point(x, .008 - h * .23, z, hot);
			mesh.point(x + w, .008, z - w, edge);
			mesh.point(x * .95, h, z, clear);
			mesh.point(x, .008, z, hot);
			mesh.point(x + w, .011, z + w, edge);
			mesh.point(x * 1.19, .005, z * 1.19, clear);
			mesh.point(x - w, .011, z - w, edge);
		}
	}

	// The first fold is glass. The second is backlit, with a fine ridge of white.
	private void stroke(double x, double y, double u, double v, double w, double bend, double depth) {
		double dx = u - x, dy = v - y;
		double inv = 1 / Math.max(.0001, Math.sqrt(dx * dx + dy * dy));
		double nx = -dy * inv, ny = dx * inv;
		double mx = x + dx * .44 + nx * bend, my = y + dy * .44 + ny * bend;
		for (int s = -1; s <= 1; s += 2) {
			point(x, y, .012, edge);
			point(mx + nx * w * s, my + ny * w * s, depth, s < 0 ? glass : shade);
			point(u, v, .01, hot);
			point(mx, my, depth - w, s < 0 ? hot : edge);
			if (stride == 1) {
				point(x, y, .02, glass);
				point(mx + nx * w * s * 3, my + ny * w * s * 3, depth + w, clear);
				point(u, v, .02, glass);
				point(mx + nx * w * s, my + ny * w * s, depth, glass);
			}
		}
	}

	private void point(double x, double y, double depth, int tint) {
		mesh.relief(x, -y, depth, tint);
	}

	private void jewel(double x, double y, double r) {
		stroke(x, y - r * 1.8, x, y + r * 1.8, r * .25, 0, -.018);
		stroke(x - r, y, x + r, y, r * .19, 0, -.018);
	}

	private void ember(double x, double y, double r, double ratio) {
		int steps = 24 / stride;
		double px = x + r, py = y;
		for (int i = 1; i <= steps; i++) {
			double a = Math.TAU * i / steps, dx = r * Math.cos(a), dy = ratio * r * Math.sin(a);
			point(x, y, .028, spark);
			point(px, py, 0, edge);
			point(x + dx, y + dy, 0, edge);
			point(x, y, .028, hot);
			point(px, py, 0, edge);
			point(x + dx, y + dy, 0, hot);
			point(x + dx * 2, y + dy * 2, .01, clear);
			point(x + (px - x) * 2, y + (py - y) * 2, .01, clear);
			px = x + dx;
			py = y + dy;
		}
	}

	/** Delayed flight feathers, distinct fan shapes and a train which draws up after the first downbeat. */
	private void flight() {
		boolean host = sky.sign() == AstralSign.HOST;
		boolean fire = sky.sign() == AstralSign.PHOENIX;
		double beat = .17 * Math.sin(turn * .13) + .23 * (1 - growth);
		for (int s = -1; s <= 1; s += 2) {
			for (int row = 0; row < (host ? 3 : 2); row++) {
				double drop = row * (host ? .37 : .16);
				for (int i = 0; i < PRIMARY.length; i += stride) {
					double f = i / 11.0;
					double reach = PRIMARY[i] * (.43 + .57 * RitualSky.smooth((time - i - row * 3) / 17));
					double tilt = beat - f * (fire ? .92 : .67) + (host ? .76 : fire ? .83 : .42) - drop;
					double tipX = s * reach * Math.cos(tilt);
					double tipY = reach * Math.sin(tilt) + .03 * Math.sin(f * 7 + turn * .13 + s);
					double root = .025 + .28 * (1 - f) * lift;
					stroke(s * root, .07 + root * .65 - drop * .34, tipX, tipY,
							.046 - .019 * f, s * (.091 - row * .023), -.05 + .057 * row);
				}
			}
			stroke(0, .08, s * .34 * lift, .26, .066, .021 * s, -.09);
			if (host) for (int i = 1; i <= 5; i++) {
				double x = s * (.19 + .094 * i);
				double y = -.31 - .23 * Math.sin(i + time * .056);
				stroke(x, y + .25, x, y - .22, .019, 0, 0);
				stroke(x - .042, y + .107, x + .042, y + .107, .016, 0, 0);
			}
		}
		if (fire) for (int i = -6; i <= 6; i++) {
			double flutter = .093 * Math.sin(turn * .13 + i * .59);
			stroke(0, .05, .072 * i + flutter, -.81 + .062 * Math.abs(i), .033, -flutter, .04);
		}
		stroke(0, fire ? -.41 : -.62, 0, .24, .057, 0, -.11);
		if (!fire) stroke(-.21, .11, .21, .11, .038, 0, -.12);
		ember(0, .23, .057, 1);
	}

	private void chart() {
		// One route is traced progressively. Its endpoint becomes the moving guide star.
		for (int i = 2; i < ROAD.length; i += 2) {
			double f = RitualSky.smooth((time - i * 1.5) / 9);
			double x = ROAD[i - 2], y = ROAD[i - 1];
			double a = x + f * (ROAD[i] - x), b = y + f * (ROAD[i + 1] - y);
			stroke(x, y, a, b, .009, 0, 0);
			jewel(a, b, .043 * f);
		}
		double spin = .78 * Math.exp(-time * .069) * Math.sin(turn * .21);
		for (int i = 0; i < 8; i++) {
			double a = spin + i * Math.PI / 4;
			double d = (i == 2 ? .54 : i % 2 == 0 ? .34 : .16) * lift;
			stroke(0, 0, d * Math.cos(a), d * Math.sin(a), .042, 0, -.05);
		}
		ember(0, 0, .071, 1);
	}

	private void sunrise() {
		boolean dawn = sky.sign() == AstralSign.DAWN;
		double rise = dawn ? -.15 + .42 * RitualSky.smooth(time / 49) : 0;
		ember(0, rise, dawn ? .19 : .14, 1);
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < PRIMARY.length; i += stride) {
				double f = i / 11.0;
				double x = s * PRIMARY[i] * lift;
				double y = dawn ? -.06 - f * .26 : (.37 - f * .73) * lift;
				double swell = .045 * Math.sin(i * .8 + turn * .073);
				stroke(0, y, x, y + swell, .013 + .016 * f, s * swell, -.016);
				if (dawn) stroke(x * .83, y, x, y + PRIMARY[i] * .42, .019, -.03 * s, .03);
				else stroke(x * .66, y * .55, x * .53, y * 1.69, .025, .072 * s, .049);
			}
		}
		stroke(0, -.62, 0, rise + .69, .047, 0, -.08);
		jewel(0, rise, .12);
	}

	private void lashes() {
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 12; i += stride) {
				double x = i * .028;
				double y = .16 * (1 - x * x / .1156);
				double len = (.2 + .086 * Math.cos(i * 2.4 + .09 * turn)) * lift;
				stroke(s * x, y, s * x * 1.95, y + len, .019, .021 * s, .03);
				double fall = -.25 - .27 * (.5 + .5 * Math.cos(i * 2.7 + time * .071));
				stroke(s * x, -y, s * x * 1.45, fall, .008, 0, .02);
				jewel(s * x * 1.45, fall, .022);
			}
		}
	}

	// A binding snaps under tension. The two open links recoil before the loose ends.
	private void unbind() {
		double snap = RitualSky.smooth((time - 8) / 16);
		double drift = RitualSky.smooth((time - 21) / 45);
		double gap = .012 + .115 * snap + .12 * drift;
		for (int s = -1; s <= 1; s += 2) {
			double tilt = .27 + .19 * snap + .4 * drift * s;
			double c = s * Math.cos(tilt), d = s * Math.sin(tilt);
			for (int link = 0; link < 3; link++) {
				double x = gap + .148 + link * .214;
				double w = link == 1 ? .053 : .112;
				int count = 16 / stride;
				double arc = link == 0 ? .96 * snap : 0;
				double u = x - .15 * Math.cos(arc), v = w * Math.sin(arc);
				for (int i = 1; i <= count; i++) {
					double angle = arc + (Math.TAU - 2 * arc) * i / count;
					double a = x - .15 * Math.cos(angle), b = w * Math.sin(angle);
					stroke(u*c-v*d, u*d+v*c, a*c-b*d, a*d+b*c, .018, -.004, -.03);
					u = a;
					v = b;
				}
			}
			for (int i = 0; i < 5; i++) {
				double x = s * (.08 + .034 * i) * snap;
				double y = s * (.19 + .088 * i) * snap;
				stroke(x, y, x * .64, y + .13 * s * snap, .017, .009, .02);
				if (stride == 1) jewel(x, y, .03 * snap);
			}
		}
		ember(0, 0, .013 + .076 * (1 - snap), 1);
	}

	private void rend() {
		double expand = RitualSky.smooth(time / 36);
		for (int i = 2; i < CUT.length; i += 2) {
			double x = CUT[i - 2], y = CUT[i - 1], u = CUT[i], v = CUT[i + 1];
			double r = .017 + .22 * expand * Math.cos(y * 2);
			double w = .017 + .22 * expand * Math.cos(v * 2);
			point(x - r, y, 0, shadow);
			point(u - w, v, 0, shadow);
			point(u + w, v, 0, shadow);
			point(x + r, y, 0, shadow);
			for (int s = -1; s <= 1; s += 2) {
				stroke(x + s * r, y, u + s * w, v, .021, 0, -.03);
				double length = (.18 + .28 * expand) * PRIMARY[i / 2];
				double slope = .19 * Math.sin(3 * i + turn * .058);
				double tip = x + s * (r + length);
				stroke(x + s * r, y, tip, y + slope, .023, .044, -.06);
				stroke(tip, y + slope, tip + .09 * s, y + slope * 2, .012, 0, .03);
			}
		}
	}

	private void tree() {
		for (int i = 2; i < BOUGH.length; i += 2) {
			double x = BOUGH[i - 2], y = BOUGH[i - 1], a = BOUGH[i], b = BOUGH[i + 1];
			stroke(x, y, a, b, .067 - i * .003, .015, 0);
			for (int s = -1; s <= 1; s += 2) {
				double reach = .57 * PRIMARY[i / 2] * (.34 + .66 * RitualSky.smooth((time - i * 1.3) / 21));
				double height = .21 * Math.sin(i + .043 * turn) + (i == 2 ? -.12 : .16);
				stroke(x, y, x + s * reach, y + height, .022, -.074 * s, .04);
				for (int j = 1; j <= 5; j += stride) {
					double f = .19 * j;
					double u = x + s * reach * f, v = y + height * f - .063 * Math.sin(Math.PI * f);
					double tip = (j % 2 == 0 ? -.13 : .17) + .025 * Math.sin(i + j + turn * .125);
					stroke(u, v, u + s * .14, v + tip, .044, .017, .054);
				}
			}
		}
	}

	private void shrine() {
		boolean key = sky.sign() == AstralSign.SEAL;
		boolean dome = sky.sign() == AstralSign.DOME;
		double rise = .33 + .67 * growth;
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 0; i < 7; i++) {
				double x = s * (.14 + .083 * i) * (key ? 1.42 - .56 * growth : 1);
				double h = rise * (dome ? .53 * Math.sqrt(1 - x * x * 2) : .58 - .07 * i);
				double base = -.27 - .15 * Math.sin(i + time * .065);
				stroke(x, base, x, h, .022, 0, .026);
				stroke(x, h, x - .12 * s, h + (dome ? .031 : .13), .035, 0, .014);
				jewel(x, h, .029);
				if (key) stroke(x, base, -x, h, .013, 0, -.03);
			}
		}
		if (key) stroke(0, -.47, 0, .43, .077, 0, -.09);
		else if (dome) jewel(0, 0, .19);
		else for (int i = -6; i <= 6; i++) {
			double f = Math.sin(i + .13 * turn);
			stroke(i * .022, -.33, .033 * i + .031 * f, .31 - .055 * Math.abs(i), .036, .04 * f, -.06);
		}
	}

	private void passage() {
		for (int s = -1; s <= 1; s += 2) {
			for (int i = -5; i <= 5; i++) {
				double f = i * .081;
				stroke(0, 0, f, s * .46, .022, f * .36 * s, .011);
				stroke(f - .08, s * .46, f + .08, s * .46, .032, 0, 0);
				double t = .5 + .5 * Math.sin(i * 1.27 + time * .081);
				jewel(f * t, s * t * .46, .029);
			}
		}
		ember(0, 0, .065, 1.6);
	}
}
