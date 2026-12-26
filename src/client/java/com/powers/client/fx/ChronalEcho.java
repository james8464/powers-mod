package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/** Geometry for the living hourglass at a rewind anchor and the edge of a moving time field. */
final class ChronalEcho {
	private ChronalEcho() {}

	static void anchor(VertexConsumer out, Vec3 base, double age, double alpha, boolean dark) {
		if (base.lengthSqr() > 64 * 64 || age < 0) return;
		// When standing on the mark, leave the player's view unobstructed.
		double distance = Math.sqrt(base.x * base.x + base.z * base.z);
		double visibility = Math.clamp((distance - .7) / 1.35, 0, 1);
		if (visibility <= 0) return;
		double gain = visibility * alpha;
		int gold = dark ? 0x0A0909 : 0xFFE0A2;
		int glass = dark ? 0x26262C : 0x6EF4FA;
		Vec3 waist = base.add(0, 1.42 + .08 * Math.cos(age * .062), 0);
		double phase = age * .023;
		double sand = 1 - Math.clamp(age / 1200, 0, 1);
		for (int end = -1; end <= 1; end += 2) {
			Vec3 cap = waist.add(0, .82 * end, 0);
			double fill = Math.cbrt(end > 0 ? sand : 1 - sand);
			for (int i = 0; i < 24; i++) {
				double a = Math.TAU * i / 24 + phase;
				double b = Math.TAU * (i + 1) / 24 + phase;
				Vec3 start = cap.add(.49 * Math.cos(a), 0, .49 * Math.sin(a));
				Vec3 next = cap.add(.49 * Math.cos(b), 0, .49 * Math.sin(b));
				CombatRenderer.line(out, start, next, .03, gold, gain);
				CombatRenderer.quad(out, waist, start, next, waist, glass, gain * .17);
				if (end > 0) {
					CombatRenderer.quad(out, waist, waist.lerp(start, fill), waist.lerp(next, fill), waist, gold, gain * .47);
					if (i % 8 == 0) CombatRenderer.line(out, start, start.add(0, -1.64, 0), .016, gold, gain * .74);
				} else {
					CombatRenderer.quad(out, start, next, next.lerp(waist, fill), start.lerp(waist, fill), gold, gain * .47);
				}
			}
		}
		for (int i = 0; i < 7; i++) {
			double y = (age * .041 + i / 7.0) % 1;
			Vec3 drop = waist.add(.04 * Math.cos(i * 3), -.8 * y, .04 * Math.sin(i * 3));
			CombatRenderer.line(out, drop, drop.add(0, -.041, 0), .019, gold, gain);
		}
	}

	static void shutter(VertexConsumer out, CombatVision view, double age, double alpha, boolean dark) {
		int tint = dark ? 0x030408 : 0x3060A1;
		int ice = dark ? 0x030303 : 0x9AEFFF;
		double strength = Math.clamp(age / 6, 0, 1) * alpha;
		CombatRenderer.quad(out, view.point(-1.12, -1.12), view.point(1.12, -1.12),
				view.point(1.12, 1.12), view.point(-1.12, 1.12), tint, strength * .18);
		// A fractured clock face flies through the camera at the instant time arrests.
		if (age >= 22) return;
		double t = age / 22;
		double radius = .35 + 1.72 * t * t;
		double aspect = view.vertical() / view.horizontal();
		for (int i = 0; i < 60; i++) {
			double a = i * Math.TAU / 60 - .4 * t;
			double x = Math.cos(a) * aspect;
			double y = Math.sin(a);
			double extent = radius + (i % 5 == 0 ? .17 : .064);
			Vec3 a1 = view.point(x * radius, y * radius);
			Vec3 b1 = view.point(x * extent, y * extent);
			CombatRenderer.line(out, a1, b1, i % 5 == 0 ? .012 : .005, ice, strength * (1 - t * t));
		}
	}
}
