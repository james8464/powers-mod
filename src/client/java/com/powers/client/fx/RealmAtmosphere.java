package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** World-anchored volumes shared by all observers without spawning entities or ticking particles. */
public enum RealmAtmosphere {
	LIGHT(0xffedb6, 0xffffff), DARK(0x010101, 0x808284), BETWEEN(0x6192a0, 0xe3fff9);

	private final int body;
	private final int rim;

	RealmAtmosphere(int body, int rim) {
		this.body = body;
		this.rim = rim;
	}

	public static void initialize() {
		StillSeaReflections.initialize();
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			var mc = Minecraft.getInstance();
			if (mc.level == null) return;
			var realm = switch (mc.level.dimension().identifier().toString()) {
				case "powers:light_realm" -> LIGHT;
				case "powers:dark_realm" -> DARK;
				case "powers:middleworld" -> BETWEEN;
				default -> null;
			};
			if (realm == null) return;
			double scale = FxAccessibility.effectScale(mc);
			if (scale <= 0) return;
			double time = FxAccessibility.reducedMotion(mc) ? 0
					: mc.level.getGameTime() + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			var eye = context.levelState().cameraRenderState.pos;
			context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
					(ignored, out) -> realm.draw(out, eye, time, scale));
		});
	}

	void draw(VertexConsumer out, Vec3 eye, double time, double scale) {
		int cx = (int) Math.floor(eye.x / 12), cz = (int) Math.floor(eye.z / 12);
		int cy = (int) Math.floor(eye.y / 24);
		for (int x = cx - 3; x <= cx + 3; x++) {
			for (int z = cz - 3; z <= cz + 3; z++) {
				int hash = x * 73428767 ^ z * 912931;
				hash = (hash ^ hash >>> 16) * 0x45d9f3b;
				double dx = x * 12 + 2 + (hash & 255) / 32.0 - eye.x;
				double dz = z * 12 + 2 + (hash >>> 8 & 255) / 32.0 - eye.z;
				double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance <= 3 || distance >= 35) continue;
				double fade = scale * Math.min(1, Math.min((distance - 3) / 6, (35 - distance) / 10));
				Vec3 across = new Vec3(-dz / distance, 0, dx / distance);
				for (int y = cy - 1; y <= cy + 1; y++) {
					int seed = hash ^ y * 506952113;
					double dy = y * 24 + 4 + (seed >>> 16 & 255) / 16.0 - eye.y;
					double alpha = fade * Math.clamp((24 - Math.abs(dy)) / 12, 0, 1);
					if (alpha < 0.01) continue;
					double phase = (seed >>> 24) * 0.19 + time * (this == DARK ? 0.004 : 0.008);
					Vec3 origin = new Vec3(dx, dy, dz);
					if (this == LIGHT || (seed & 3) != 0) veil(out, origin, across, phase, alpha);
					for (int j = 0; j < (scale < 0.5 ? 2 : 7); j++) {
						double t = phase + j * 2.4;
						double rise = Math.sin(t * 0.57) * 5;
						double offset = this == LIGHT ? rise * 0.32 : Math.sin(t) * 1.4;
						Vec3 p = origin.add(offset + Math.cos(t * 3), rise, Math.sin(t * 2));
						double size = (0.05 + 0.035 * Math.sin(t * 4)) * (this == BETWEEN ? 2 : 1);
						// Thin silver edges keep the black centre legible even against unlit stone.
						if (this == DARK) diamond(out, p, across, size * 1.35, rim, alpha * 105);
						else diamond(out, p, across, size * 2.6, body, alpha * 30);
						diamond(out, p, across, size, this == DARK ? body : rim, alpha * 185);
					}
				}
			}
		}
	}

	private void veil(VertexConsumer out, Vec3 origin, Vec3 across, double phase, double alpha) {
		int count = this == DARK ? 16 : 8;
		Vec3 last = null;
		double strength = 0;
		for (int i = 0; i <= count; i++) {
			double t = i / (double) count;
			double h = (t - 0.5) * (this == LIGHT ? 35 : 16);
			double wave = phase + t * 6;
			Vec3 p = switch (this) {
				case LIGHT -> origin.add(h * 0.32 + Math.sin(phase), h, h * 0.16);
				case DARK -> origin.add(1.3 * Math.sin(wave), h, 1.3 * Math.cos(wave));
				case BETWEEN -> origin.add(h, Math.sin(wave) * 0.65, h * 0.35);
			};
			double next = alpha * Math.sin(Math.PI * t);
			if (last != null) {
				Vec3 axis = this == BETWEEN ? new Vec3(0, 1, 0) : across;
				double width = this == LIGHT ? 2.6 : this == DARK ? 1.2 : 0.55;
				double density = this == DARK ? 108 : this == LIGHT ? 68 : 35;
				for (int side = -1; side <= 1; side += 2) {
					Vec3 edge = axis.scale(side * width);
					strip(out, last, p, edge, body, strength * density, next * density, 0);
				}
				Vec3 line = axis.scale(width * 0.26);
				double glint = this == DARK ? 28 : this == LIGHT ? 128 : 90;
				strip(out, last.add(line), p.add(line), axis.scale(this == DARK ? 0.068 : 0.046),
						rim, strength * glint, next * glint, 1);
			}
			strength = next;
			last = p;
		}
	}

	private static void strip(VertexConsumer out, Vec3 a, Vec3 b, Vec3 edge, int rgb, double start, double end, int flat) {
		quad(out, a, b, b.add(edge), a.add(edge), rgb, start, end, end * flat, start * flat);
	}

	private static void diamond(VertexConsumer out, Vec3 p, Vec3 axis, double size, int rgb, double alpha) {
		Vec3 side = axis.scale(size * 0.42);
		quad(out, p.add(0, size, 0), p.add(side), p.add(0, -size, 0), p.subtract(side),
				rgb, alpha * 0.25, alpha, alpha * 0.25, alpha);
	}

	private static void quad(VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb,
			double aa, double ab, double ac, double ad) {
		point(out, a, rgb, aa);
		point(out, b, rgb, ab);
		point(out, c, rgb, ac);
		point(out, d, rgb, ad);
		point(out, d, rgb, ad);
		point(out, c, rgb, ac);
		point(out, b, rgb, ab);
		point(out, a, rgb, aa);
	}

	private static void point(VertexConsumer out, Vec3 p, int color, double alpha) {
		out.addVertex((float) p.x, (float) p.y, (float) p.z).setColor(color | (int) alpha << 24);
	}
}
