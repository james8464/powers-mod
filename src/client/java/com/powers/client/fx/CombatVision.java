package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Local near-field accents. Lens-scaled origins keep the rays apart over the whole FOV range. */
record CombatVision(Quaternionf rotation, float horizontal, float vertical) {
	Vec3 point(double x, double y) {
		return point(x, y, .43f);
	}

	Vec3 point(double x, double y, float depth) {
		var p = new Vector3f((float) x * depth * horizontal, (float) y * depth * vertical, -depth).rotate(rotation);
		return new Vec3(p.x, p.y, p.z);
	}

	void descent(VertexConsumer out, double phase, double alpha, boolean dark, boolean reduced) {
		int halo = dark ? 0x80202b : 0x3185fc;
		int core = dark ? 0x060609 : 0xecffff;
		int count = reduced ? 10 : 28;
		for (int i = 0; i < count; i++) {
			double angle = i * Math.TAU / count + phase * .037;
			double x = Math.cos(angle), y = Math.sin(angle);
			double edge = Math.max(Math.abs(x), Math.abs(y));
			double radius = .62 + .12 * Math.sin(i * 17 + phase * 2);
			Vec3 tip = point(x * radius / edge, y * radius / edge);
			Vec3 end = point(1.12 * x / edge, 1.12 * y / edge);
			CombatRenderer.line(out, tip, end, .032, halo, alpha * .23);
			CombatRenderer.line(out, tip, end, .005, core, alpha * .85);
		}
	}

	void branches(VertexConsumer out, double phase, double alpha, boolean dark, boolean reduced) {
		int halo = dark ? 0xAC1623 : 0x2496FF;
		int core = dark ? 0x040308 : 0xE2FBFF;
		for (int side = -1; side <= 1; side += 2) {
			double wave = phase * 1.37 + side * .9;
			Vec3 last = point(side * .41, -1.04);
			for (int i = 1; i <= 26; i++) {
				double t = i / 26.0;
				double noise = Math.sin(i * 31.82 + wave) * Math.cos(i * 13.21 + wave * 2);
				double x = .39 + .69 * t + .13 * Math.sin(wave + t * 9) + .09 * noise;
				double y = -1.04 + 1.96 * t + .06 * Math.sin(phase + t * 46);
				double strength = alpha * (.67 + .29 * Math.cos(t * 6 - wave)) * (1 - t * .55);
				Vec3 next = point(side * x, y);
				CombatRenderer.line(out, last, next, .039, halo, .32 * strength);
				CombatRenderer.line(out, last, next, .016, halo, .85 * strength);
				CombatRenderer.line(out, last, next, .006, core, strength);
				if (!reduced && i % 4 == 1) {
					double branch = (i % 8 == 1 ? 1 : -1) * .09;
					Vec3 fork = point(side * (x + branch), y + .11);
					Vec3 tip = point(side * (x + branch * (1.75 + noise)), y + .19);
					CombatRenderer.line(out, next, fork, .008, core, .8 * strength);
					CombatRenderer.line(out, fork, tip, .004, halo, strength);
				}
				last = next;
			}
		}
	}
}
