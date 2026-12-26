package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.OrbitMotion;
import net.minecraft.world.phys.Vec3;

/** World-space event horizon. Only the photon ring and secondary images depend on the observer. */
final class HorizonLens {
	private final VertexConsumer out;
	private static final Vec3 AXIS = new Vec3(.21, 1, .16).normalize();
	private static final Vec3 EAST = new Vec3(1, -.21, 0).normalize();
	private static final Vec3 SOUTH = EAST.cross(AXIS);
	private static final Vec3[][] SURFACE = sphere();
	private final Vec3 center, limb, tangent, vertical;
	private final double radius, spin, opacity, maturity, edgeOn;
	private final boolean low;
	private final int white, hot, ember, ash;

	private HorizonLens(VertexConsumer out, Vec3 p, double radius, double time, boolean dark, double alpha, boolean low) {
		this.out = out;
		this.center = p;
		this.radius = radius;
		this.spin = low ? 0 : (dark ? -1 : 1) * .069 * time;
		// Ease each ignition over a second so the new emission does not pop into view.
		double level = 0;
		for (int i = 0; i < 20; i++) level += OrbitMotion.stage((int) Math.max(0, time - i));
		this.maturity = level / 20;
		this.opacity = alpha;
		this.low = low;
		// Perspective tangent circle of the sphere, aligned to the projected spin axis.
		Vec3 eye = p.normalize().reverse();
		double ratio = Math.min(1, radius / p.length());
		double latitude = eye.dot(AXIS);
		edgeOn = 1 - latitude * latitude;
		limb = p.add(eye.scale(ratio * radius));
		double span = radius * Math.sqrt(1 - ratio * ratio);
		tangent = (edgeOn < 1e-6 ? EAST : AXIS.cross(eye).normalize()).scale(span);
		vertical = eye.cross(tangent);
		white = dark ? 0xd8dddf : 0xfffdee;
		hot = dark ? 0x73767a : 0xffcb78;
		ember = dark ? 0x17191d : 0xff611e;
		ash = dark ? 0x040507 : 0x811e0c;
	}

	static void draw(VertexConsumer out, Vec3 p, double time, boolean dark, double alpha, boolean low) {
		double distance = p.length();
		if (time < 0 || alpha <= 0) return;
		double radius = OrbitMotion.radius(time);
		// Never surround the camera with opaque geometry. The disk keeps its world size.
		if (distance <= radius + .08) return;
		double fade = Math.min(1, (distance - radius - .08) / .65);
		HorizonLens lens = new HorizonLens(out, p, radius, time, dark, alpha * fade, low);
		if (!low && lens.edgeOn > .02) lens.echo();
		lens.core();
		lens.disk();
		if (lens.maturity > 0 && !low) lens.arcs();
		if (lens.maturity > 1) {
			lens.jet(1);
			lens.jet(-1);
		}
	}

	// The opaque pass uses an actual sphere, so foreground terrain, creatures and
	// clouds test against the near surface even when viewed from above or the side.
	private static Vec3[][] sphere() {
		Vec3[][] grid = new Vec3[9][21];
		for (int row = 0; row <= 8; row++) {
			double latitude = Math.PI * (row / 8.0 - .5);
			for (int i = 0; i <= 20; i++) {
				double a = i * Math.TAU / 20;
				grid[row][i] = new Vec3(Math.cos(a) * Math.cos(latitude), Math.sin(latitude),
						Math.sin(a) * Math.cos(latitude));
			}
		}
		return grid;
	}

	static void occult(VertexConsumer out, Vec3 p, double time) {
		if (time < 0) return;
		double r = OrbitMotion.radius(time);
		if (p.length() < r + .73) return;
		Vec3[] previous = new Vec3[21];
		for (int row = 0; row < SURFACE.length; row++) {
			Vec3 left = null, lower = null;
			for (int i = 0; i < previous.length; i++) {
				Vec3 next = p.add(SURFACE[row][i].scale(r));
				if (i > 0 && row > 0) CombatRenderer.quad(out, lower, left, next, previous[i], 0, 1);
				lower = previous[i];
				previous[i] = left = next;
			}
		}
	}

	private Vec3 point(double x, double y, double z) {
		return new Vec3(center.x + radius * (x * EAST.x + y * AXIS.x + z * SOUTH.x),
				center.y + radius * (x * EAST.y + y * AXIS.y + z * SOUTH.y),
				center.z + radius * (x * EAST.z + y * AXIS.z + z * SOUTH.z));
	}

	private Vec3 optical(double x, double y) {
		return limb.add(tangent.scale(x)).add(vertical.scale(y));
	}

	private void stream(Vec3 a, Vec3 b, double width, int color, double intensity) {
		// Avoid a full-screen streak when the player flies through the orbital plane.
		double clearance = Math.min(a.lengthSqr(), b.lengthSqr());
		if (clearance <= .36) return;
		double fade = Math.min(1, (clearance - .36) / (1 + radius * radius * .08));
		CombatRenderer.line(out, a, b, width * radius, color, opacity * intensity * fade);
	}

	private void core() {
		int count = low ? 24 : 50;
		Vec3 apex = center.add(center.normalize().scale(-radius));
		Vec3 edge = optical(1, 0);
		Vec3 rim = optical(1.034, 0);
		Vec3 halo = optical(1.13, 0);
		Vec3 glow = optical(1.31, 0);
		for (int i = 1; i <= count; i++) {
			double angle = Math.TAU * i / count;
			double x = Math.cos(angle), y = Math.sin(angle);
			double heat = .59 + .22 * x + .12 * Math.sin(3 * angle - spin) + .07 * maturity;
			Vec3 a = optical(x, y);
			Vec3 b = optical(x * 1.034, y * 1.034);
			Vec3 c = optical(x * 1.13, y * 1.13);
			CombatRenderer.quad(out, apex, edge, a, apex, 0x000000, opacity);
			CombatRenderer.quad(out, edge, rim, b, a, white, opacity);
			CombatRenderer.quad(out, rim, halo, c, b, hot, heat * opacity);
			if (!low) {
				Vec3 d = optical(x * 1.31, y * 1.31);
				CombatRenderer.quad(out, halo, glow, d, c, ember, heat * .31 * opacity);
				glow = d;
			}
			edge = a;
			rim = b;
			halo = c;
		}
	}

	// Gas follows the same tilted orbital plane for every observer.
	private void disk() {
		int count = low ? 30 : 88;
		for (int k = 0; k < (low ? 3 : 9); k++) {
			double extent = k == 0 ? 2.46 : k == 1 ? 2.18 : k == 2 ? 2.03 : 1.54 + .245 * (k - 3);
			double width = k == 0 ? .34 : k == 1 ? .165 : k == 2 ? .058 : .017 + .009 * (k % 3);
			int color = k == 0 ? ash : k == 1 || k == 7 ? ember : k == 2 || k == 5 ? white : hot;
			Vec3 previous = null;
			for (int i = 0; i <= count; i++) {
				double a = Math.TAU * i / count;
				double side = Math.cos(a), near = Math.sin(a);
				double drift = (4 + k % 3) * a - spin * (2.8 - .19 * k);
				double wave = Math.sin(drift + k) + .48 * Math.sin(3 * drift + k + spin);
				double rough = (.012 + .007 * maturity) * wave;
				double r = extent + rough * (k < 3 ? .5 : 1.75);
				double ripple = .047 * Math.sin(3 * a - spin * .6) + rough;
				Vec3 next = point(side * r, ripple, near * r);
				if (previous != null) {
					double intensity = k == 0 ? .42 : k < 3 ? .92 : .59 + .34 * wave;
					double doppler = .78 + .36 * side + maturity * .077;
					// Dim the receding gas and spread the light into a soft sheath.
					double w = width * (.95 + .18 * wave + .08 * maturity);
					stream(previous, next, w, color, intensity * doppler);
				}
				previous = next;
			}
		}
	}

	// Only the image of the far gas bends around the limb. It fades at the poles.
	private void echo() {
		for (int k = 0; k < 5; k++) {
			int sign = k < 3 ? 1 : -1;
			Vec3 previous = null;
			for (int i = 0; i <= 32; i++) {
				double a = Math.PI * i / 32;
				double x = Math.cos(a) * (2.14 - .09 * k);
				double y = sign * Math.sin(a) * (1.47 - .079 * k) / Math.sqrt(1 + .53 * x * x);
				Vec3 next = optical(x, y);
				if (previous != null) {
					double glow = edgeOn * Math.sin(a) * (.76 + .20 * Math.cos(a * 7 - spin));
					stream(previous, next, .18 / (1 + k), k == 0 ? ember : k == 2 ? white : hot,
							(sign < 0 ? .53 : .86) * glow);
				}
				previous = next;
			}
		}
	}

	private void arcs() {
		for (int k = 0; k < 5; k++) {
			double energy = Math.clamp(maturity - .43 * k, 0, 1);
			if (energy == 0) continue;
			double start = 2.4 * k + spin * (.63 + .11 * k);
			Vec3 prev = null;
			for (int i = 0; i <= 24; i++) {
				double t = i / 24.0;
				double a = start + 1.48 * t;
				double r = 1.055 + t * t * (.57 + .28 * (k % 3));
				double flare = Math.sin(t * Math.PI) * (.74 + .23 * Math.sin(a * 13 - spin * 3));
				double height = Math.sin(a * 2 + k) * (.19 + .17 * k);
				Vec3 next = point(r * Math.cos(a), height, r * Math.sin(a));
				if (prev != null) {
					stream(prev, next, .061, ember, flare * energy * .54);
					stream(prev, next, .016, hot, flare * energy);
				}
				prev = next;
			}
		}
	}

	// Counter-rotating filaments drift outward along a curved bipolar jet.
	private void jet(int pole) {
		double strength = maturity - 1;
		int count = low ? 10 : 26;
		for (int k = 0; k < (low ? 2 : 6); k++) {
			double width = k == 0 ? .195 : k == 1 ? .055 : .024;
			int color = k == 0 ? ember : k == 1 ? white : hot;
			Vec3 previous = null;
			for (int i = 0; i <= count; i++) {
				double t = (double) i / count;
				double h = t * strength * (pole > 0 ? 1.72 : 1.42);
				double a = h * 4.5 - spin * 1.83;
				double bend = .082 * h * h * Math.sin(.49 * spin - h * .61);
				double curl = k < 2 ? 0 : (.046 + h * .086) * Math.sin(pole * a + k * 1.57);
				double twist = k < 2 ? 0 : (.046 + h * .086) * Math.cos(pole * a + k * 1.57);
				Vec3 next = point(pole * (bend + curl), pole * (1.03 + h), twist);
				if (previous != null) {
					double glow = (.76 + .23 * Math.cos(a * 1.6)) * (1 - t * t);
					double alpha = Math.min(1, strength) * glow * (k == 0 ? .46 : 1);
					stream(previous, next, width * (1 + .24 * h), color, alpha);
				}
				previous = next;
			}
		}
	}
}
