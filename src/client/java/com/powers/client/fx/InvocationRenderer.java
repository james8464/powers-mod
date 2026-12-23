package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import com.powers.network.InvocationCue;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** One short, camera-relative release per caster. Rapid casts replace the previous stroke. */
public final class InvocationRenderer {
	private static InvocationCue active;
	private static ClientLevel world;
	private static int age;
	private static final int LIFE = 19;

	private InvocationRenderer() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(InvocationCue.TYPE, (cue, context) -> {
			var client = context.client();
			if (client.player == null || client.getCameraEntity() != client.player) return;
			world = client.level;
			active = cue;
			age = 0;
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(InvocationRenderer::render);
	}

	public static void reset() {
		active = null;
		world = null;
	}

	public static void tick() {
		if (active == null) return;
		var mc = Minecraft.getInstance();
		if (world != mc.level || mc.getCameraEntity() != mc.player || (!mc.isPaused() && ++age >= LIFE)) reset();
	}

	private static void render(LevelSubmitContext context) {
		if (active == null) return;
		var camera = context.levelState().cameraRenderState;
		var mc = Minecraft.getInstance();
		if (!camera.isFirstPerson || world != mc.level || mc.getCameraEntity() != mc.player) return;
		double scale = FxAccessibility.effectScale(mc);
		if (scale <= 0) return;
		double t = (age + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / LIFE;
		var stroke = new Stroke(new Quaternionf(camera.orientation), 1 / Math.max(.1f, Math.abs(camera.projectionMatrix.m11())),
				active, t, scale, FxAccessibility.reducedMotion(mc));
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, out) -> stroke.draw(out));
	}

	record Stroke(Quaternionf rotation, float lens, InvocationCue cue, double t, double scale, boolean reduced) {
		void draw(VertexConsumer out) {
			BellwakeSky chart = BellwakeSky.forSeed(cue.seed());
			if (chart != null) {
				chart.draw(this, out);
				return;
			}
			double phase = reduced ? .44 : 1 - Math.pow(1 - t, 3);
			double seed = (cue.seed() & 255) * .0245;
			double alpha = scale * Math.min(1, (1 - t) * 1.65);
			int ink = cue.rgb() | ((int) (210 * alpha) << 24);
			int glint = (cue.rgb() == CastPalette.DARK ? 0xb0b5b8 : 0xfffbe3) | ((int) (170 * alpha) << 24);
			Vector3f p = new Vector3f();
			int count = reduced ? 8 : 16;
			for (int side = -1; side <= 1; side += 2) {
				double x = 0, y = 0;
				for (int i = 0; i <= count; i++) {
					double u = (double) i / count;
					double angle = -.99 + u * (.97 + phase * .64);
					double c = Math.cos(angle), s = Math.sin(angle);
					double wave = Math.sin(8 * u + seed - phase * 5);
					double radius = .8 - .23 * phase;
					double a = side * c * radius, b = s * radius - .09;
					switch (cue.pattern()) {
						case 2 -> {
							a = side * (1.32 - .94 * u);
							b = -.78 + .65 * u + .055 * wave;
						}
						case 4, 5 -> {
							a += side * .065 * wave;
							b += .04 * Math.cos(6 * u + seed);
						}
					}
					if (i > 0 && cue.pattern() != 3) {
						line(out, p, x, y, a, b, .012, ink);
						if (cue.pattern() == 2 || cue.pattern() == 5) {
							line(out, p, x, y - .09, a, b - .09, .004, glint);
						} else if (cue.pattern() != 4 && i % 4 != 0) {
							line(out, p, x * 1.12, y * 1.12, a * 1.12, b * 1.12, .004, glint);
						}
					}
					x = a;
					y = b;
					if (cue.pattern() == 1) {
						double len = i % 4 == 0 ? .115 : .046;
						line(out, p, a, b, a - side * c * len, b - s * len, .008, glint);
					} else if (i % 2 == 0 || cue.pattern() == 5) {
						double length = switch (cue.pattern()) {
							case 3 -> .103 + .037 * wave;
							case 4 -> .085;
							case 2, 5 -> .024 + .012 * wave;
							default -> i % 4 == 0 ? .076 : .032;
						};
						double dx = side * c * length, dy = s * length;
						if (cue.pattern() == 4) {
							dx *= i % 4 == 0 ? -1 : 1;
							dy = .06;
							a += dx;
							b += dy;
						}
						line(out, p, a - dx, b - dy, a + dx, b + dy, length * .25, ink);
						line(out, p, a, b, a + dx, b + dy, .006, glint);
					}
				}
			}
		}

		void line(VertexConsumer out, Vector3f p, double x, double y, double a, double b, double w, int color) {
			double length = Math.max(.0001, Math.hypot(a - x, b - y));
			double u = (y - b) * w / length, v = (a - x) * w / length;
			double m = (a + x) / 2, n = (b + y) / 2;
			point(out, p, x, y, color);
			point(out, p, m - u, n - v, color);
			point(out, p, a, b, color);
			point(out, p, m + u, n + v, color);
		}

		private void point(VertexConsumer out, Vector3f p, double x, double y, int color) {
			float z = .62f + (float) y * .12f;
			p.set((float) x * z * lens, (float) y * z * lens, -z).rotate(rotation);
			out.addVertex(p.x, p.y, p.z).setColor(color);
		}
	}
}
