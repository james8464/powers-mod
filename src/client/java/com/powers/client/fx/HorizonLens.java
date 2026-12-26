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
	private static final OrbitPoint[] DISK = ring(88), DISTANT_DISK = ring(30);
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
				Vec3 v = SURFACE[row][i];
				Vec3 next = new Vec3(p.x + v.x * r, p.y + v.y * r, p.z + v.z * r);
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
		return new Vec3(limb.x + tangent.x * x + vertical.x * y,
				limb.y + tangent.y * x + vertical.y * y,
				limb.z + tangent.z * x + vertical.z * y);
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

	private record OrbitPoint(double angle, double side, double near, Vec3 direction) {}

	private static OrbitPoint[] ring(int steps) {
		var result = new OrbitPoint[steps + 1];
		for (int i = 0; i < steps; i++) {
			double angle = Math.TAU * i / steps;
			double side = Math.cos(angle), near = Math.sin(angle);
			result[i] = new OrbitPoint(angle, side, near, SOUTH.scale(side).subtract(EAST.scale(near)));
		}
		result[steps] = result[0];
		return result;
	}

	// The two ends of adjacent strips share a cross section. Independent billboard
	// segments leave sawtooth gaps on the near side of the disk and its reflection.
	private static final class Section {
		double x, y, z, dx, dy, dz;
		int tint;

		void set(Vec3 p, Vec3 direction, double width, int rgb, double alpha, double fadeRange) {
			x = p.x;
			y = p.y;
			z = p.z;
			double nx = y * direction.z - z * direction.y;
			double ny = z * direction.x - x * direction.z;
			double nz = x * direction.y - y * direction.x;
			// Let the strip taper away when viewed precisely along its tangent.
			double length = p.lengthSqr();
			double fade = Math.clamp((length - .36) / fadeRange, 0, 1);
			double scale = fade * width / Math.sqrt(nx * nx + ny * ny + nz * nz + length * .001 + 1e-9);
			dx = nx * scale;
			dy = ny * scale;
			dz = nz * scale;
			tint = rgb | (Math.clamp((int) (255 * fade * alpha), 0, 255) << 24);
		}

		void vertex(VertexConsumer out, int side, int color) {
			out.addVertex((float) (x + side * dx), (float) (y + side * dy), (float) (z + side * dz)).setColor(color);
		}

		void join(VertexConsumer out, Section next, boolean feather) {
			if (((tint | next.tint) >>> 24) == 0) return;
			if (feather) {
				vertex(out, -1, tint & 0xffffff);
				vertex(out, 0, tint);
				next.vertex(out, 0, next.tint);
				next.vertex(out, -1, next.tint & 0xffffff);
			}
			vertex(out, feather ? 0 : -1, tint);
			vertex(out, 1, feather ? tint & 0xffffff : tint);
			next.vertex(out, 1, feather ? next.tint & 0xffffff : next.tint);
			next.vertex(out, feather ? 0 : -1, next.tint);
		}
	}

	// Gas follows the same tilted orbital plane for every observer.
	private void disk() {
		var samples = low ? DISTANT_DISK : DISK;
		var prev = new Section();
		var next = new Section();
		double fadeRange = 1 + radius * radius * .08;
		for (int k = 0; k < (low ? 3 : 9); k++) {
			double extent = k == 0 ? 2.46 : k == 1 ? 2.18 : k == 2 ? 2.03 : 1.54 + .245 * (k - 3);
			double width = k == 0 ? (low ? .34 : .51) : k == 1 ? .165 : k == 2 ? .058 : .017 + .009 * (k % 3);
			int color = k == 0 ? ash : k == 1 || k == 7 ? ember : k == 2 || k == 5 ? white : hot;
			for (int i = 0; i < samples.length; i++) {
				var s = samples[i];
				double drift = (4 + k % 3) * s.angle - spin * (2.8 - .19 * k);
				double wave = Math.sin(drift + k) + .48 * Math.sin(3 * drift + k + spin);
				double rough = (.012 + .007 * maturity) * wave;
				double r = extent + rough * (k < 3 ? .5 : 1.75);
				double ripple = .047 * Math.sin(3 * s.angle - spin * .6) + rough;
				double intensity = k == 0 ? (low ? .42 : .59) : k < 3 ? .92 : .59 + .34 * wave;
				double doppler = .78 + .36 * s.side + maturity * .077;
				double w = width * (.95 + .18 * wave + .08 * maturity);
				next.set(point(s.side * r, ripple, s.near * r), s.direction, w * radius,
						color, intensity * doppler * opacity, fadeRange);
				if (i != 0) prev.join(out, next, k == 0 && !low);
				Section swap = prev;
				prev = next;
				next = swap;
			}
		}
	}

	// Only the image of the far gas bends around the limb. It fades at the poles.
	private void echo() {
		var prev = new Section();
		var next = new Section();
		for (int k = 0; k < 5; k++) {
			int sign = k < 3 ? 1 : -1;
			double span = 2.14 - .09 * k, rise = sign * (1.47 - .079 * k);
			for (int i = 0; i <= 32; i++) {
				double a = Math.PI * i / 32;
				double sin = Math.sin(a), cos = Math.cos(a);
				double x = cos * span, curve = 1 + .53 * x * x;
				double y = rise * sin / Math.sqrt(curve);
				double dx = -span * sin;
				double dy = rise * cos / Math.sqrt(curve) - .53 * x * dx * y / curve;
				Vec3 direction = tangent.scale(dx).add(vertical.scale(dy));
				double glow = edgeOn * sin * (.76 + .20 * Math.cos(a * 7 - spin));
				next.set(optical(x, y), direction, .18 * radius / (1 + k),
						k == 0 ? ember : k == 2 ? white : hot,
						(sign < 0 ? .53 : .86) * glow * opacity, 1 + radius * radius * .08);
				if (i != 0) prev.join(out, next, false);
				Section swap = prev;
				prev = next;
				next = swap;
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
