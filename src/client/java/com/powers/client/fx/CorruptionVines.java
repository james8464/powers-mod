package com.powers.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** A deterministic, branching root system in unit-circle coordinates, shared by all casts. */
final class CorruptionVines {
	record Shoot(double x, double z, double dx, double dz, double nx, double nz,
			double start, double end, double thickness) {
		double extension(double age) {
			return Math.clamp((age - start) / (end - start), 0, 1);
		}
	}

	static final List<Shoot> ROOTS = build();

	private CorruptionVines() {}

	private static List<Shoot> build() {
		var roots = new ArrayList<Shoot>();
		for (int arm = 0; arm < 9; arm++) {
			double angle = arm * Math.TAU / 9;
			double x = 0.1 * Math.cos(angle), z = 0.1 * Math.sin(angle);
			double start = (arm * 5 % 9) * 0.25;
			for (int i = 0; i < 7; i++) {
				double heading = angle + 0.55 * Math.sin(5 * arm + i * 1.7);
				Shoot root = shoot(x, z, heading, 0.146, start + i, 0.033 - i * 0.004);
				roots.add(root);
				x += root.dx;
				z += root.dz;
				if (i == 2 || i == 4) {
					double fork = heading + ((arm + i / 2) % 2 == 0 ? 1.1 : -1.1);
					Shoot branch = shoot(x, z, fork, 0.12, root.end, 0.014);
					roots.add(branch);
					roots.add(shoot(x + branch.dx, z + branch.dz, angle, 0.125, branch.end, 0.008));
				}
			}
		}
		return List.copyOf(roots);
	}

	private static Shoot shoot(double x, double z, double heading, double length, double start, double width) {
		double c = Math.cos(heading), s = Math.sin(heading);
		return new Shoot(x, z, c * length, s * length, -s, c, start, start + 1, width);
	}

	/** Dark trunks spread first, then the luminous sap races out to their growing tips. */
	static void draw(VertexConsumer out, Vec3 center, double c, double s, double age, double fade) {
		int ink = CastPalette.INK | (int) (225 * fade) << 24;
		int sap = CastPalette.THORN | (int) (195 * fade) << 24;
		for (Shoot r : ROOTS) {
			double end = r.extension(age);
			if (end <= 0) continue;
			double width = r.thickness;
			double tip = width * end * 0.78;
			point(out, center, c, s, r, 0, -width, ink);
			point(out, center, c, s, r, 0, width, ink);
			point(out, center, c, s, r, end, tip, ink);
			point(out, center, c, s, r, end, -tip, ink);
			double front = r.extension(age - 1.6);
			if (front <= 0) continue;
			point(out, center, c, s, r, 0, -width * 0.38, sap);
			point(out, center, c, s, r, 0, width * 0.25, sap);
			point(out, center, c, s, r, front, tip * 0.25, sap);
			point(out, center, c, s, r, front, -tip * 0.38, sap);
		}
	}

	private static void point(VertexConsumer out, Vec3 center, double c, double s,
			Shoot r, double t, double w, int color) {
		double x = r.x + t * r.dx + w * r.nx, z = r.z + t * r.dz + w * r.nz;
		out.addVertex((float) (center.x + c * x - s * z), (float) center.y,
				(float) (center.z + s * x + c * z)).setColor(color);
	}
}
