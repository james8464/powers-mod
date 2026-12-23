package com.powers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.client.fx.FxAccessibility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** World-space regalia submitted only with an already visible, authorised body. */
final class MantleRenderer {
	enum Role { SENTINEL, HOLLOW, SUN, NIGHT, VESSEL, SHADOW }

	private MantleRenderer() {}

	static Role role(String texture) {
		return switch (texture) {
			case "radiant_sentinel" -> Role.SENTINEL;
			case "darkness_player" -> Role.HOLLOW;
			case "light_herald" -> Role.SUN;
			case "dark_herald" -> Role.NIGHT;
			case "first_vessel" -> Role.VESSEL;
			default -> null;
		};
	}

	static void submit(SubmitNodeCollector collector, CameraRenderState camera, Role role,
			double x, double y, double z, float yaw, float age, boolean casting) {
		if (role == null) return;
		double d = camera.pos.distanceToSqr(x, y + 1, z);
		boolean leader = role == Role.VESSEL || role == Role.NIGHT || role == Role.SUN;
		int range = leader ? 56 : 24;
		if (d < 1.45 || d >= range * range) return;
		var mc = Minecraft.getInstance();
		double fade = FxAccessibility.effectScale(mc) * Math.clamp((range - Math.sqrt(d)) / 6, 0, 1);
		if (fade <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(mc);
		var frame = new Frame(role, new Vec3(x, y, z).subtract(camera.pos), Math.toRadians(yaw),
				reduced ? 0 : age, fade, casting, reduced || d > (leader ? 784 : 144));
		collector.submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> draw(frame, vertices));
	}

	record Frame(Role role, Vec3 origin, double yaw, double time, double opacity, boolean casting, boolean sparse) {}

	static void draw(Frame f, VertexConsumer out) {
		boolean dark = f.role == Role.NIGHT || f.role == Role.HOLLOW || f.role == Role.SHADOW;
		boolean leader = f.role == Role.NIGHT || f.role == Role.SUN;
		double t = f.time;
		double breath = Math.sin(t * 0.055);
		double lift = 0.05 * breath + (f.casting ? 0.12 : 0);
		Brush b = new Brush(out, f);
		int body = dark ? 0x030407 : 0xFFCA63;
		int rim = dark ? 0x989DA4 : 0xFFFECD;
		// The Vessel carries two interlocking orbits of broken blades. The split reverses each half turn.
		if (f.role == Role.VESSEL) {
			for (int j = 0; j < 12; j++) {
				double a = j * Math.PI / 6 + t * 0.021;
				double c = Math.cos(a), s = Math.sin(a);
				double r = 1.18 + lift + 0.14 * Math.cos(3 * a);
				double depth = -0.48 + 0.42 * Math.sin(a * 2 - t * 0.04);
				int tone = (j & 1) == 0 ? 0x11141D : 0xFFD386;
				b.blade(c * r, 1.34 + s * r, depth, c * (r + 0.48) - s * 0.23,
						1.34 + s * (r + 0.48) + c * 0.23, depth - 0.16, 0.115, tone, 0xFFFEF4);
			}
		} else if (leader || f.role == Role.SENTINEL) {
			// Paired feathers hinge at the shoulders and open during a telegraph.
			double scale = leader ? 1 : 0.48;
			for (int side = -1; side <= 1; side += 2) {
				int count = leader && !f.sparse ? 8 : 4;
				for (int j = 0; j < count; j++) {
					double u = j / (double) (count - 1);
					double span = (1.76 - 0.88 * u + lift + 0.08 * Math.sin(t * 0.067 + u * 3)) * scale;
					double tip = (dark ? 1.46 - 2.6 * u : 1.04 - 2.25 * u) + lift;
					b.blade(side * (0.19 + 0.19 * u), 1.44 - u * 0.51, -0.23,
							side * span, 1.4 + scale * tip, -0.58 - u * 0.32,
							scale * (0.15 - 0.05 * u), body, rim);
				}
			}
		} else {
			// Loose black ribbons hang off the apparition, receding into its shadow.
			int count = f.sparse ? 3 : 7;
			for (int i = 0; i < count; i++) {
				double u = 2.0 * i / (count - 1) - 1;
				double sway = Math.sin(t * 0.047 + i * 1.7);
				b.blade(u * 0.32, 1.48, -0.19, u * 0.62 + 0.14 * sway,
						0.09 + 0.23 * (1 + sway), -0.49 - 0.2 * sway, 0.155, body, 0x494B51);
			}
		}
		if (leader || f.role == Role.VESSEL || f.role == Role.SHADOW) {
			int teeth = f.role == Role.SHADOW ? 3 : 7;
			for (int i = 0; i < teeth; i++) {
				double u = 2.0 * i / (teeth - 1) - 1;
				double y = 2.01 + lift + 0.105 * u * u;
				double h = i % 2 == 0 ? 0.21 : 0.37;
				b.blade(u * 0.34, y, -0.04, u * 0.52, y + h, -0.09, 0.065, body, rim);
			}
		}
	}

	private static final class Brush {
		private final VertexConsumer out;
		private final Frame frame;
		private final double cos, sin;

		Brush(VertexConsumer out, Frame frame) {
			this.out = out;
			this.frame = frame;
			cos = Math.cos(frame.yaw);
			sin = Math.sin(frame.yaw);
		}

		void blade(double x, double y, double z, double tx, double ty, double tz, double width, int fill, int edge) {
			double inv = width / Math.max(0.01, Math.hypot(tx - x, ty - y));
			double dx = (y - ty) * inv, dy = (tx - x) * inv;
			double mx = x + (tx - x) * 0.43, my = y + (ty - y) * 0.43, mz = z + (tz - z) * 0.43;
			point(x, y, z, fill, 55);
			point(mx + dx, my + dy, mz, fill, 225);
			point(tx, ty, tz, fill, 145);
			point(mx - dx, my - dy, mz, fill, 164);
			point(mx + dx, my + dy, mz, edge, 205);
			point(tx, ty, tz, edge, 248);
			point(mx, my, mz + 0.014, edge, 25);
			point(x, y, z, edge, 5);
			if (!frame.sparse) {
				point(mx - dx, my - dy, mz, edge, 145);
				point(tx, ty, tz, edge, 182);
				point(mx - dx * 0.8, my - dy * 0.8, mz + 0.01, edge, 86);
				point(x, y, z, edge, 4);
			}
		}

		void point(double x, double y, double z, int rgb, int alpha) {
			Vec3 o = frame.origin;
			out.addVertex((float) (o.x + x * cos - z * sin), (float) (o.y + y),
					(float) (o.z + x * sin + z * cos)).setColor((int) (alpha * frame.opacity) << 24 | rgb);
		}
	}
}
