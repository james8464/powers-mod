package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.CastPalette;

/** A stellar lens, torn aurora and falling fragments in a single depth-tested quad batch. */
final class RitualSkyMesh {
	private static final int SIDES = 72;
	private static final double[] COS = new double[SIDES + 1], SIN = new double[SIDES + 1];
	private static final double[] LANE_X = new double[SIDES], LANE_Z = new double[SIDES];
	static {
		for (int i = 0; i < SIDES; i++) {
			LANE_X[i] = Math.cos(2.399963 * i);
			LANE_Z[i] = Math.sin(2.399963 * i);
		}
		for (int i = 0; i <= SIDES; i++) {
			COS[i] = Math.cos(i * Math.TAU / SIDES);
			SIN[i] = Math.sin(i * Math.TAU / SIDES);
		}
	}

	private final VertexConsumer out;
	private final RitualSky sky;
	private final double x, y, z, radius, alpha, time;
	private final int rim, core, haze, stride;
	private final boolean reduced;
	// A shared sloping plane in the world. A witness walking round the site can see its reverse.
	private final double tilt, rise, crownScale;
	private static final double HEIGHT = 0.61;

	RitualSkyMesh(VertexConsumer out, RitualSky sky, double scale, boolean reduced) {
		this.out = out;
		this.sky = sky;
		this.reduced = reduced;
		alpha = scale * sky.opacity();
		time = reduced ? 0 : sky.age();
		var p = sky.origin();
		double distance = p.length();
		double span = sky.span(reduced);
		stride = reduced || distance > 3 * span ? 3 : distance > span || scale < 0.8 ? 2 : 1;
		x = p.x;
		y = p.y;
		z = p.z;
		radius = span;
		crownScale = sky.sign() == AstralSign.COMET ? 1 : .74;
		tilt = sky.sign() == AstralSign.COMET ? .31 : .58;
		rise = Math.sqrt(1 - tilt * tilt);
		rim = sky.dark() ? CastPalette.INK : sky.tint() & 0xFFFFFF;
		core = sky.dark() ? 0x999999 : 0xFFFCEB;
		haze = sky.dark() ? 0x090909 : switch (sky.sign()) {
			case COMET, STAR -> 0x49275A;
			case BREACH, HOURGLASS -> 0x1B153D;
			case SUN, HEARTH -> 0xA54A24;
			case SPROUT, UNBIND -> 0x074E54;
			default -> rim;
		};
	}

	void draw() {
		AstralSign sign = sky.sign();
		if (sign == AstralSign.EYE) eye();
		else if (reduced || sign == AstralSign.COMET) lens();
		if (reduced) return;
		boolean release = sky.stage() == RitualSky.Stage.RELEASE;
		boolean ritual = sky.stage() == RitualSky.Stage.GATHER || release;
		if (ritual) canopy();
		if (sign == AstralSign.COMET) {
			aurora(ritual ? 2 * stride : stride);
			shower();
			return;
		}
		new RitualIcon(this, sky, time, stride, core, rim, haze).draw();
		if (release && sign != AstralSign.HOST) {
			new RitualRelease(this, time, stride, color(core, 0.97), color(rim, 0.78), color(haze, 0.27), rim)
					.draw(sign, sky.dark());
		}
	}

	/** Tangent coordinates at the crown. The third axis gives relief to the silhouettes. */
	void relief(double a, double b, double depth, int color) {
		a *= crownScale;
		b *= crownScale;
		depth *= crownScale;
		point(a, HEIGHT - b * tilt + depth * rise, b * rise + depth * tilt, color);
	}

	/**
	 * The caster sees the roots at eye level. From outside, the same luminous
	 * ribs read as a canopy over the site. The centre stays clear for aiming.
	 */
	private void canopy() {
		AstralSign sign = sky.sign();
		boolean host = sign == AstralSign.HOST;
		boolean inward = sky.stage() == RitualSky.Stage.GATHER || sign == AstralSign.UNBIND;
		boolean broken = sign == AstralSign.BREACH || sign == AstralSign.COMET;
		int ribs = switch (sign) {
			case STAR, EYE, HOURGLASS -> 5;
			case COMET -> 12;
			default -> 7;
		};
		double open = RitualSky.smooth(time / (inward ? 14 : 20));
		double orbit = (sky.dark() ? -1 : 1) * (time * 0.004 + 0.18 * open);
		double base = switch (sign) {
			case DOME, SEAL -> 0.31;
			case PHOENIX, HERALD -> 0.45;
			case HOST -> 0.19;
			case DAWN -> 0.18 + 0.64 * RitualSky.smooth(time / 32);
			default -> 0.54;
		};
		double spin = switch (sign) {
			case SPROUT, HEARTH -> 1.04;
			case SEAL, DOME, HOST, DAWN -> 0.08;
			case BREACH, UNBIND -> -1.25;
			default -> 0.56;
		};
		int footing = color(haze, 0.70), hot = color(core, 0.89);
		int steps = stride == 1 ? 12 : 6;
		for (int i = 0; i < ribs; i++) {
			double bearing = orbit + Math.TAU * i / ribs;
			double side = i % 2 == 0 ? 1 : -1;
			double arc = side * spin;
			if (sign != AstralSign.COMET) {
				bearing += .21 * Math.sin(i * 7.91);
				arc *= .88 + .41 * Math.cos(i * 4.81);
			}
			double start = base * (1 + 0.08 * side);
			if (sign != AstralSign.COMET) start *= 1.18 + .33 * Math.sin(i * 2.11);
			double px = 0, py = 0, pz = 0, wx = 0, wz = 0;
			int last = footing;
			for (int j = 0; j <= steps; j++) {
				double f = (double) j / steps;
				double progress = inward ? f * open : 1 - (1 - f) * open;
				double wave = Math.sin(Math.PI * progress);
				double angle = bearing + arc * progress * progress;
				double r = switch (sign) {
					case HOURGLASS -> 0.036 + 0.48 * Math.abs(progress * 2 - 1);
					case SUN, SEAL, DOME, HEARTH -> start * Math.sqrt(1 - progress * progress);
					case PHOENIX, HERALD -> start * (1 - progress) + 0.35 * wave;
					case SPROUT -> start * (1 - progress) + 0.18 * Math.sin(Math.TAU * progress);
					case HOST -> start * (1 - progress * progress) + 0.055 * wave;
					default -> start * (1 - progress);
				};
				if (broken) r += wave * Math.sin(17 * j + 4 * i) * 0.062;
				double cx = Math.cos(angle), cz = Math.sin(angle);
				double nx = r * cx, nz = r * cz;
				double ny = HEIGHT * progress;
				double width = (0.011 + 0.027 * wave) * (host ? 1.8 : 1);
				double ax = -cz * width, az = cx * width;
				if (j == 0) {
					// The leading end traces the same curve even while the arch is opening.
					px = nx;
					py = ny;
					pz = nz;
					wx = ax;
					wz = az;
					continue;
				}
				double pulse = 0.5 + 0.5 * Math.cos(9 * f + time * (inward ? -0.15 : 0.13) + 0.8 * i);
				int light = color(rim, 0.50 + pulse * 0.43);
				int pearl = color(core, 0.45 + pulse * 0.54);
				// Broad translucent glass and a narrower luminous leading edge.
				point(px - wx, py, pz - wz, haze);
				point(nx - ax, ny, nz - az, haze);
				point(nx + ax, ny, nz + az, light);
				point(px + wx, py, pz + wz, last);
				point(px + wx, py, pz + wz, last);
				point(nx + ax, ny, nz + az, pearl);
				point(nx + ax * 1.22, ny, nz + az * 1.22, light);
				point(px + wx * 1.22, py, pz + wz * 1.22, light);
				if (j % 2 == 1) {
					// Each fin catches the passing light along one face.
					double tip = side * (host ? 4 : 2);
					point(px, py, pz, last);
					point(nx + ax * tip, ny + 0.026, nz + az * tip, rim);
					point(nx, ny, nz, pearl);
					point(px, py, pz, last);
				}
				if (j == 1) star(nx, ny, nz, host ? 0.024 : 0.015, hot);
				px = nx;
				py = ny;
				pz = nz;
				wx = ax;
				wz = az;
				last = light;
			}
		}
		if (host) shafts(open);
	}

	/** The Host descends along a central beam, with flanking lances reaching the ground in sequence. */
	private void shafts(double open) {
		for (int i = 0; i <= 8; i++) {
			double a = Math.TAU * (i - 1) / 8;
			double reach = RitualSky.smooth((open - i * 0.046) / 0.62);
			double r = i == 0 ? 0 : 0.12 + 0.018 * Math.cos(time * 0.06 + i);
			double dx = r * Math.cos(a), dz = r * Math.sin(a);
			double floor = HEIGHT * (1 - reach);
			double w = (i == 0 ? 0.026 : 0.009) * (1 + 0.09 * Math.cos(time * 0.29 + i));
			int beam = color(core, i == 0 ? 0.78 : 0.58);
			int aura = color(rim, 0.34);
			for (int j = 0; j < 4; j++) {
				double wx = Math.cos(j * Math.PI / 4) * w, wz = Math.sin(j * Math.PI / 4) * w;
				for (int side = -1; side <= 1; side += 2) {
					point(dx, floor, dz, beam);
					point(dx + side * wx, floor, dz + side * wz, rim);
					point(dx + 2 * side * wx, HEIGHT, dz + 2 * side * wz, rim);
					point(dx, HEIGHT, dz, aura);
				}
			}
			star(dx, floor, dz, w * 2.8, beam);
		}
	}

	/** A fixed, solid eclipse seen from any side. Twelve meridians fit the old 72-quad disc budget. */
	void occult() {
		double r = 0.165 * 0.94 * RitualSky.smooth((alpha - 0.68) / 0.32);
		for (int i = 0; i < SIDES; i += 6) {
			for (int j = 0; j < SIDES / 2; j += 6) {
				globe(i, j, r);
				globe(i + 6, j, r);
				globe(i + 6, j + 6, r);
				globe(i, j + 6, r);
			}
		}
	}

	private void globe(int longitude, int latitude, double r) {
		double band = r * SIN[latitude];
		point(band * COS[longitude], HEIGHT + r * COS[latitude], band * SIN[longitude], 0xFF030303);
	}

	/** Augury opens an almond-shaped lid around a narrow pupil on the tangent plane. */
	private void eye() {
		double iris = reduced ? 0.092 : 0.082 + 0.013 * Math.cos(0.11 * time);
		int pupil = color(CastPalette.INK, 0.98);
		int glint = color(core, 0.93);
		int edge = color(rim, 0.95);
		int shadow = color(haze, 0.65);
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			// Keep bands edge-to-edge so their opacity does not depend on quad sorting.
			onDisc(i, 0, pupil);
			onDisc(j, 0, pupil);
			eyePoint(j, 0.022, 0.064, pupil);
			eyePoint(i, 0.022, 0.064, pupil);
			eyePoint(i, 0.022, 0.064, glint);
			eyePoint(j, 0.022, 0.064, glint);
			onDisc(j, iris, edge);
			onDisc(i, iris, edge);
			onDisc(i, iris, shadow);
			onDisc(j, iris, shadow);
			eyePoint(j, 0.33, 0.153, glint);
			eyePoint(i, 0.33, 0.153, glint);
			if (reduced) continue;
			eyePoint(i, 0.33, 0.153, glint);
			eyePoint(j, 0.33, 0.153, glint);
			eyePoint(j, 0.36, 0.17, edge);
			eyePoint(i, 0.36, 0.17, edge);
			eyePoint(i, 0.36, 0.17, edge);
			eyePoint(j, 0.36, 0.17, edge);
			double ray = 0.26 + 0.08 * Math.cos(i * 2.7 + 0.045 * time);
			eyePoint(j, 0.56, ray, rim);
			eyePoint(i, 0.56, ray, rim);
		}
	}

	private void eyePoint(int i, double width, double height, int tint) {
		double a = COS[i] * width, b = SIN[i] * Math.abs(SIN[i]) * height;
		relief(a, b, 0, tint);
	}

	private void lens() {
		boolean breach = sky.sign() == AstralSign.BREACH;
		boolean eclipse = sky.dark() || breach || sky.stage() == RitualSky.Stage.WARNING;
		double collapse = sky.stage() == RitualSky.Stage.IMPACT ? RitualSky.smooth(time / 54) : 0;
		double sun = (eclipse ? 0.165 : 0.12) * (1 - 0.92 * collapse);
		double spin = time * (sky.dark() ? -0.014 : 0.014);
		int face = color(eclipse ? CastPalette.INK : core, 0.97);
		int edge = color(rim, 0.98), highlight = color(core, 0.94);
		int glow = color(rim, 0.52), mist = color(haze, 0.35);
		int rays = switch (sky.sign()) {
			case STAR -> 4;
			case SPROUT -> 6;
			case SUN -> 12;
			default -> 8;
		};
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			double a = Math.TAU * i / SIDES;
			double spike = Math.pow(0.5 + 0.5 * Math.cos(rays * a + spin), 6);
			double tooth = sun * (1.23 + 0.36 * Math.sin(a * 23 - spin) + 1.58 * spike);
			sector(i, j, 0, sun * 0.94, face, eclipse ? face : edge);
			sector(i, j, sun * 0.94, sun, highlight, edge);
			sector(i, j, sun, sun * 1.6, glow, rim);
			if (reduced) continue;
			sector(i, j, sun, 0.68, mist, haze);
			onDisc(i, sun, edge);
			onDisc(j, sun, highlight);
			onDisc(j, tooth, rim);
			onDisc(i, tooth * 0.82, rim);
		}
	}

	private void sector(int i, int j, double inner, double outer, int from, int to) {
		onDisc(i, inner, from);
		onDisc(j, inner, from);
		onDisc(j, outer, to);
		onDisc(i, outer, to);
	}

	private void onDisc(int i, double r, int color) {
		double a = COS[i] * r, b = SIN[i] * r;
		relief(a, b, 0, color);
	}

	/** Folded sheets connect the outer sky to the central lens, visible even looking level. */
	private void aurora(int step) {
		double spin = time * (sky.dark() ? -0.006 : 0.006);
		int arms = switch (sky.sign()) {
			case HOURGLASS, BREACH -> 2;
			case SPROUT, HEARTH -> 5;
			default -> 3;
		};
		for (int arm = 0; arm < arms; arm++) {
			int lastBody = rim, lastBright = core, lastEdge = rim;
			double px = 0, py = 0, pz = 0, height = 0;
			for (int j = 0; j <= SIDES; j += step) {
				double f = (double) j / SIDES;
				double angle = spin + Math.TAU * arm / arms + f * 4.7;
				double r = 0.15 + f * 0.91;
				if (sky.sign() == AstralSign.HOURGLASS) r = 0.13 + Math.abs(f - 0.5) * 1.32;
				double fx = Math.cos(angle) * r, fz = Math.sin(angle) * r;
				double fold = Math.sin(31 * f + spin * 8 + arm * 2.17);
				double fy = HEIGHT - 0.48 * f + 0.05 * Math.sin(5 * angle + spin);
				double h = (0.21 + 0.12 * fold + 0.06 * Math.sin(j * .83 + arm)) * Math.sin(Math.PI * f);
				// Light travels through each fold. Taper the ends of the sheet so
				// its lower edge does not read as a rigid line across the sky.
				double glow = (.75 + .25 * fold) * RitualSky.smooth((1 - f) * 6);
				int bright = color(core, .67 * glow), edge = color(rim, .84 * glow), body = color(rim, .4 * glow);
				if (j > 0) {
					point(px, py, pz, lastBody);
					point(fx, fy, fz, body);
					point(fx, fy + h, fz, haze);
					point(px, py + height, pz, haze);
					point(px, py, pz, lastBright);
					point(fx, fy, fz, bright);
					point(fx, fy - 0.009, fz, edge);
					point(px, py - 0.009, pz, lastEdge);
					if (j % 6 == 0 && glow > .02) star(fx, fy, fz, .006 + .006 * glow, bright);
				}
				lastBody = body;
				lastBright = bright;
				lastEdge = edge;
				px = fx;
				py = fy;
				pz = fz;
				height = h;
			}
		}
	}

	/** Deterministic lanes keep neighbouring frames and observers coherent. */
	private void shower() {
		boolean falling = sky.sign() == AstralSign.COMET || sky.sign() == AstralSign.BREACH;
		boolean inward = sky.sign() == AstralSign.UNBIND || sky.stage() == RitualSky.Stage.GATHER;
		double speed = sky.stage() == RitualSky.Stage.WARNING ? 0.011 : 0.022;
		int count = sky.stage() == RitualSky.Stage.GATHER ? 24 : SIDES;
		for (int i = 0; i < count; i += stride) {
			double dx = LANE_X[i], dz = LANE_Z[i];
			double progress = time * speed * (1 + .14 * dx) + i * 0.618034;
			double f = progress - Math.floor(progress);
			double fade = Math.sin(Math.PI * f);
			double d = 0.45 + (i % 7) * 0.07;
			double r = inward ? d * (1 - f) : d;
			double height = 0.012 + 0.74 * (falling ? 1 - f : f);
			double shear = falling ? 0.22 + .09 * dz : 0.03;
			double sx = r * dx + (f - 0.5) * shear, sz = r * dz;
			double u = x + sx * radius, v = y + height * radius, w0 = z + sz * radius;
			fade *= RitualSky.smooth((u * u + v * v + w0 * w0) / 144);
			double w = (i % 5 == 0 ? 0.006 : 0.002) * fade;
			int tip = color(core, 0.98 * fade), line = color(rim, 0.78 * fade);
			double trail = (falling ? 0.27 : -0.18) * fade;
			point(sx - dz * w, height, sz + dx * w, tip);
			point(sx + dz * w, height, sz - dx * w, line);
			point(sx - shear * 0.35, height + trail, sz, rim);
			point(sx - shear * 0.35, height + trail, sz, rim);
			if (i % 3 == 0) star(sx, height, sz, 2.1 * w, tip);
		}
	}

	private void star(double sx, double sy, double sz, double w, int tip) {
		// Crossed diamonds taper into the sky on both sides of the spark.
		for (int i = 0; i < 2; i++) {
			double a = i == 0 ? w : 0, b = i == 1 ? w : 0;
			point(sx - a, sy, sz - b, tip);
			point(sx, sy + w * 2.8, sz, rim);
			point(sx + a, sy, sz + b, tip);
			point(sx, sy - w * 2.8, sz, rim);
		}
	}

	int color(int rgb, double strength) {
		return rgb | (int) (255 * Math.clamp(strength * alpha, 0, 1)) << 24;
	}

	void point(double dx, double dy, double dz, int argb) {
		worldVertex(out, x + radius * dx, y + radius * dy, z + radius * dz, argb);
	}

	/** Keep nearby vertices at true block depth. Beyond the local scene compress only
	 * distance along the sightline, retaining the same angular size and bearing. */
	static void worldVertex(VertexConsumer out, double x, double y, double z, int argb) {
		double square = x * x + y * y + z * z;
		if (square > 256 * 256) {
			double distance = Math.sqrt(square);
			double extra = distance - 256;
			double factor = (256 + 128 * extra / (128 + extra)) / distance;
			x *= factor;
			y *= factor;
			z *= factor;
		}
		out.addVertex((float) x, (float) y, (float) z).setColor(argb);
	}
}
