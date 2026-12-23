package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.CastPalette;

/** A stellar lens, torn aurora and falling fragments in a single depth-tested quad batch. */
final class RitualSkyMesh {
	private static final int SIDES = 72;
	private static final double[] COS = new double[SIDES + 1], SIN = new double[SIDES + 1];
	static {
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
	// Two orthogonal axes on the plane tangent to the visible face of the sun.
	private final double ux, uy, uz, vy, vz;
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
		// Project distant omens onto the visible sky without loading or sampling remote chunks.
		// The world-space bearing is unchanged. At extreme ranges keep a readable solar disc.
		double projection = Math.min(1, 100 / (distance + span));
		x = p.x * projection;
		z = p.z * projection;
		radius = Math.max(span, distance * 0.19) * projection;
		y = Math.max(-radius * 0.42, p.y * projection);
		double altitude = y + radius * HEIGHT;
		double length = Math.sqrt(x * x + z * z + altitude * altitude);
		double inv = 1 / (length * (length + altitude));
		ux = 1 - x * x * inv;
		uy = -x / length;
		uz = -x * z * inv;
		vy = -z / length;
		vz = 1 - z * z * inv;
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
		lens();
		if (reduced) return;
		aurora();
		shower();
		if (sky.stage() == RitualSky.Stage.IMPACT) shock();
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
		point(a * ux + b * uz, HEIGHT + a * uy + b * vy, a * uz + b * vz, color);
	}

	/** Folded sheets connect the outer sky to the central lens, visible even looking level. */
	private void aurora() {
		double spin = time * (sky.dark() ? -0.006 : 0.006);
		int arms = switch (sky.sign()) {
			case HOURGLASS, BREACH -> 2;
			case SPROUT, HEARTH -> 5;
			default -> 3;
		};
		int bright = color(core, 0.63), edge = color(rim, 0.82), body = color(rim, 0.37);
		for (int arm = 0; arm < arms; arm++) {
			double px = 0, py = 0, pz = 0, height = 0;
			for (int j = 0; j <= SIDES; j += stride) {
				double f = (double) j / SIDES;
				double angle = spin + Math.TAU * arm / arms + f * 4.7;
				double r = 0.15 + f * 0.91;
				if (sky.sign() == AstralSign.HOURGLASS) r = 0.13 + Math.abs(f - 0.5) * 1.32;
				double fx = Math.cos(angle) * r, fz = Math.sin(angle) * r;
				double fy = HEIGHT - 0.48 * f + 0.05 * Math.sin(5 * angle + spin);
				double h = (0.21 + 0.12 * Math.sin(31 * f + spin * 8) + 0.07 * Math.sin(j * 2.7))
						* Math.sin(Math.PI * f);
				if (j > 0) {
					point(px, py, pz, body);
					point(fx, fy, fz, body);
					point(fx, fy + h, fz, haze);
					point(px, py + height, pz, haze);
					point(px, py, pz, bright);
					point(fx, fy, fz, bright);
					point(fx, fy - 0.009, fz, edge);
					point(px, py - 0.009, pz, edge);
					if (j % 6 == 0) star(fx, fy, fz, 0.01, bright);
				}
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
		int count = sky.stage() == RitualSky.Stage.GATHER ? 24 : 72;
		for (int i = 0; i < count; i += stride) {
			double angle = 2.399963 * i;
			double progress = time * speed + i * 0.618034;
			double f = progress - Math.floor(progress);
			double fade = Math.sin(Math.PI * f);
			double d = 0.45 + (i % 7) * 0.07;
			double r = inward ? d * (1 - f) : d;
			double dx = Math.cos(angle), dz = Math.sin(angle);
			double height = 0.012 + 0.74 * (falling ? 1 - f : f);
			double shear = falling ? 0.26 : 0.03;
			double sx = r * dx + (f - 0.5) * shear, sz = r * dz;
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

	private void shock() {
		double f = RitualSky.smooth(time / 86);
		double r = 0.04 + f * 0.94;
		int edge = color(core, 0.84 * (1 - f));
		if (f >= 1) return;
		for (int i = 0; i < SIDES; i += stride) {
			int j = i + stride;
			point(COS[i] * r, 0.04, SIN[i] * r, edge);
			point(COS[j] * r, 0.04, SIN[j] * r, edge);
			point(COS[j] * r, 0.28, SIN[j] * r, rim);
			point(COS[i] * r, 0.28, SIN[i] * r, rim);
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

	private int color(int rgb, double strength) {
		return rgb | (int) (255 * Math.clamp(strength * alpha, 0, 1)) << 24;
	}

	private void point(double dx, double dy, double dz, int argb) {
		out.addVertex((float) (x + radius * dx), (float) (y + radius * dy), (float) (z + radius * dz)).setColor(argb);
	}
}
