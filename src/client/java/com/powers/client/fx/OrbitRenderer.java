package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.OrbitCue;
import com.powers.power.rites.OrbitMotion;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Distinct tracks let a gravity lens coexist with the comets falling through it. */
public final class OrbitRenderer {
	private record Track(OrbitCue cue, long start, long expiry, int stopped) {}
	private record View(Vec3 p, double time, boolean dark, boolean choir, int stopped) {}
	private static final Map<Long, Track> TRACKS = new LinkedHashMap<>();
	private static ClientLevel world;

	private OrbitRenderer() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(OrbitCue.TYPE, (cue, context) -> accept(context.client().level, cue));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (world != mc.level) reset();
			else if (!TRACKS.isEmpty()) TRACKS.values().removeIf(t -> world.getGameTime() > t.expiry);
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(OrbitRenderer::render);
	}

	private static void reset() {
		world = null;
		TRACKS.clear();
	}

	private static void accept(ClientLevel level, OrbitCue cue) {
		if (level == null) return;
		if (world != level) { reset(); world = level; }
		long key = 2L * cue.owner() + (cue.choir() ? 1 : 0);
		Track old = TRACKS.remove(key);
		if (cue.age() == -1) return;
		if (cue.age() < -1) {
			if (old != null) TRACKS.put(key, new Track(old.cue, old.start, old.expiry,
					old.stopped | 1 << (-2 - cue.age())));
			return;
		}
		long now = level.getGameTime();
		boolean keep = old != null && cue.age() != 0 && old.cue.point().equals(cue.point());
		if (TRACKS.size() >= 20) TRACKS.remove(TRACKS.keySet().iterator().next());
		TRACKS.put(key, new Track(cue, keep ? old.start : now - cue.age(), now + 30, keep ? old.stopped : 0));
	}

	private static void render(LevelSubmitContext context) {
		if (TRACKS.isEmpty()) return;
		var mc = Minecraft.getInstance();
		if (mc.level != world || world == null) return;
		double alpha = FxAccessibility.effectScale(mc);
		if (alpha <= 0) return;
		boolean still = FxAccessibility.reducedMotion(mc);
		double now = world.getGameTime() + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 eye = context.levelState().cameraRenderState.pos;
		var views = new ArrayList<View>();
		for (var track : TRACKS.values()) {
			var c = track.cue;
			if (c.point().distanceToSqr(eye) > 144 * 144) continue;
			views.add(new View(c.point().subtract(eye), now - track.start, c.dark(), c.choir(), track.stopped));
		}
		views.sort(java.util.Comparator.comparingDouble(v -> v.p.lengthSqr()));
		if (views.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (pose, out) -> {
			for (int i = 0; i < Math.min(6, views.size()); i++) {
				var v = views.get(i);
				if (v.choir) meteors(out, v, alpha, still || i > 1);
				else lens(out, v, alpha, still || i > 1);
			}
		});
	}

	private static void meteors(VertexConsumer out, View v, double alpha, boolean low) {
		for (int i = 0; i < OrbitMotion.COUNT; i++) {
			if ((v.stopped & (1 << i)) != 0 || v.time < OrbitMotion.launchTick(i) || v.time >= OrbitMotion.impactTick(i)) continue;
			double r = .8 + OrbitMotion.progress(i, v.time) * .6;
			int flame = v.dark ? 0x070709 : i % 2 == 0 ? 0xff6724 : 0x51c5ff;
			int core = v.dark ? 0x333436 : 0xfffcd2;
			Vec3 p = OrbitMotion.comet(v.p, i, v.time);
			Vec3 prev = p;
			for (int j = 1; j <= 18; j++) {
				Vec3 next = OrbitMotion.comet(v.p, i, v.time - j * .74);
				double fall = 1 - j / 19.0;
				CombatRenderer.line(out, prev, next, 1.5 * r * fall, flame, .37 * alpha * fall);
				CombatRenderer.line(out, prev, next, .74 * r * fall, flame, alpha * fall);
				CombatRenderer.line(out, prev, next, .43 * r * fall, core, alpha * fall * fall);
				prev = next;
			}
			// A compact, white-hot nucleus under the trail, with a cooler torn edge.
			Vec3 face = p.normalize().reverse();
			Vec3 right = face.cross(Math.abs(face.y) > .95 ? new Vec3(1,0,0) : new Vec3(0,1,0)).normalize();
			Vec3 up = face.cross(right);
			int steps = low ? 9 : 21;
			for (int j = 0; j < steps; j++) {
				double a = Math.TAU * j / steps, b = Math.TAU * (j + 1) / steps;
				Vec3 x = right.scale(Math.cos(a) * r).add(up.scale(Math.sin(a) * r));
				Vec3 y = right.scale(Math.cos(b) * r).add(up.scale(Math.sin(b) * r));
				CombatRenderer.quad(out, p, p.add(x), p.add(y), p, flame, alpha);
				CombatRenderer.quad(out, p, p.add(x.scale(.78)), p.add(y.scale(.78)), p, core, alpha);
				if (!low) {
					double reach = 1.6 + .31 * Math.cos(a * 7 + v.time * .6);
					CombatRenderer.quad(out, p.add(x), p.add(y), p.add(y.scale(reach)), p.add(x.scale(reach)), flame, .23 * alpha);
					double spark = (j * .618 + v.time * .063) % 1;
					Vec3 tail = OrbitMotion.comet(v.p, i, v.time - spark * 11).add(x.scale(1 + 2 * spark));
					CombatRenderer.line(out, tail, tail.add(0,.81,0), .082, core, (1 - spark) * alpha);
				}
			}
		}
	}

	private static void lens(VertexConsumer out, View v, double alpha, boolean low) {
		Vec3 front = v.p.normalize().reverse();
		Vec3 side = front.cross(Math.abs(front.y) < .94 ? new Vec3(0,1,0) : new Vec3(1,0,0)).normalize();
		Vec3 up = side.cross(front);
		double t = low ? 0 : v.time * .042;
		double scale = Math.min(v.p.length() * .3, 1.7 * Math.clamp(v.time / 9, 0, 1));
		if (scale < .01) return;
		int hot = v.dark ? 0x949292 : 0xfffaf0, ring = v.dark ? 0x181719 : 0xffb25f;
		int count = low ? 32 : 80;
		for (int i = 0; i < count; i++) {
			double a = i * Math.TAU / count, b = (i + 1) * Math.TAU / count;
			Vec3 p = v.p.add(side.scale(scale * Math.cos(a))).add(up.scale(scale * Math.sin(a)));
			Vec3 q = v.p.add(side.scale(scale * Math.cos(b))).add(up.scale(scale * Math.sin(b)));
			CombatRenderer.quad(out, v.p, p, q, v.p, 0x000104, alpha);
			CombatRenderer.line(out, p, q, .27 * scale, ring, .4 * alpha);
			CombatRenderer.line(out, p, q, .052 * scale, hot, alpha);
		}
		for (int k = 0; k < (low ? 8 : 26); k++) {
			Vec3 last = null;
			for (int j = 0; j < 30; j++) {
				double u = j / 29.0, radius = scale * (1.14 + u * (1 + k % 6 * .35));
				double angle = k * 2.4 - 4 * u + t * (1.4 + (k % 5) * .26);
				double x = Math.cos(angle) * radius, z = Math.sin(angle) * radius;
				double warp = Math.exp(-x * x / (scale * scale)) * (z < 0 ? 1 : -.2) * scale;
				Vec3 next = v.p.add(side.scale(x)).add(front.scale(z))
						.add(up.scale(warp + x * .23 - z * .19 + .09 * Math.sin(k)));
				if (last != null) CombatRenderer.line(out, last, next, (.05 + .084 * (1 - u)) * scale,
						k % 4 == 0 ? hot : k % 3 == 0 && !v.dark ? 0x47c5fa : ring, (1 - u) * .83 * alpha);
				last = next;
			}
		}
	}
}
