package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/** A strike grows down its original path and leaves a cooling, branching root system.
 * All ion trails are reconstructed locally from two end points and one stable seed. */
final class StormFilaments {
	private final VertexConsumer out;
	private final int halo;
	private final int core;
	private final boolean reduced;
	private final double opacity;

	StormFilaments(VertexConsumer out, boolean dark, boolean reduced, double opacity) {
		this.out = out;
		this.reduced = reduced;
		this.opacity = opacity;
		halo = dark ? 0x892437 : 0x3a8eff;
		core = dark ? 0x030305 : 0xdfffff;
	}

	private static double noise(int seed) {
		int x = seed * 0x9e3779b9;
		x = (x ^ (x >>> 15)) * 0x27d4eb2d;
		return (x ^ (x >>> 13)) / 2147483648.0;
	}

	private void filament(Vec3 a, Vec3 b, double width, double energy) {
		if (energy < .01) return;
		double gain = opacity * energy;
		if (!reduced) CombatRenderer.line(out, a, b, width * 5, halo, .13 * gain);
		CombatRenderer.line(out, a, b, width * 2.15, halo, .46 * gain);
		CombatRenderer.line(out, a, b, width, core, gain);
	}

	private void branch(Vec3 a, Vec3 b, int seed, double width, double extent, double gain, boolean forks) {
		int steps = reduced ? 9 : forks ? 29 : 7;
		int reach = Math.min(steps, (int) Math.ceil(extent * steps));
		double distance = Math.min(a.distanceTo(b), 52);
		var axis = b.subtract(a).normalize();
		var side = axis.cross(Math.abs(axis.y) < .97 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize();
		var up = side.cross(axis);
		var prev = a;
		for (int i = 1; i <= reach; i++) {
			int j = seed + i * 17;
			double t = i / (double) steps;
			double span = Math.sin(Math.PI * t) * distance * (forks ? .042 : .115);
			double bend = Math.sin(5.8 * t + seed * .04) * .72;
			var next = a.lerp(b, t).add(side.scale(span * (noise(j) + bend)))
					.add(up.scale(span * (noise(j + 1) - bend)));
			filament(prev, next, width * (.73 + .28 * t + .14 * noise(j + 2)), gain);
			if (forks && !reduced && i % 5 == 2 && i < steps - 2) {
				var fork = next.add(axis.scale(.19 * distance))
						.add(side.scale((i % 2 == 0 ? 1 : -1) * (.105 + .06 * noise(j)) * distance))
						.add(up.scale(.13 * noise(j + 3) * distance));
				branch(next, fork, j, width * .33, (extent - t) * 5.5 + .11, gain * .73, false);
			}
			prev = next;
		}
	}

	void sky(Vec3 point, int seed, double age) {
		double gain = Math.exp(-.13 * Math.max(0, age - 4));
		var start = point.add(noise(seed) * 10, 59, noise(seed + 1) * 9);
		branch(start, point, seed, .117, .77 + age * .23, gain, true);
		if (age >= 1) roots(point, seed, Math.min(1, (age - 1) / 7), 4.8, gain, 8);
	}

	void arc(Vec3 origin, Vec3 target, int seed, double age) {
		branch(origin, target, seed, .058, .52 + age * .48, Math.exp(-.15 * age), true);
	}

	void impact(Vec3 feet, int seed, double age) {
		double gain = Math.min(1, (32 - age) / 16);
		double t = Math.clamp(age / 21, 0, 1);
		double front = t * (2 - t);
		if (age < 13) sky(feet, seed, age);
		roots(feet, seed, front, 14, gain, 20);
		// Bolts land at successive points along the expanding shock front.
		for (int n = 0; n < (reduced ? 2 : 7); n++) {
			double dt = age - 2.1 * n;
			if (dt < 0 || dt > 13) continue;
			double theta = n * 2.399963 + seed * .07;
			double radius = 4.1 + n * 1.37;
			var point = feet.add(Math.sin(theta) * radius, .12, Math.cos(theta) * radius);
			var start = point.add(noise(seed + n) * 6, 21 + 3 * n, noise(seed - n) * 7);
			branch(start, point, seed + n * 131, .071, .68 + dt * .32, gain * (1 - dt / 13), false);
		}
	}

	private void roots(Vec3 center, int seed, double front, double radius, double gain, int spokes) {
		int count = reduced ? 4 : spokes;
		for (int i = 0; i < count; i++) {
			double angle = Math.TAU * i / count + seed * .16;
			double d = radius * (.88 + .17 * noise(seed + i));
			var end = center.add(Math.cos(angle) * d, .15 + .27 * Math.abs(noise(i + 3)), Math.sin(angle) * d);
			branch(center.add(0, .14, 0), end, seed + i * 73, .046, front, .88 * gain, false);
			if (reduced) continue;
			var tip = center.lerp(end, front);
			double h = (.3 + front * 2) * (.65 + .37 * noise(i + seed));
			filament(tip, tip.add(Math.cos(angle) * .47, h, Math.sin(angle) * .47), .048, gain * .84);
		}
	}
}
