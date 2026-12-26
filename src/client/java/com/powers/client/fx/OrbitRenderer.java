package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Interpolate between authoritative growth samples. Stop on lost ownership or stale snapshots. */
public final class OrbitRenderer {
	// Stage changes send extra snapshots between normal heartbeats. Blend small
	// prediction errors away instead of snapping the disk backward on arrival.
	record Track(OrbitCue cue, long sample, double start, double speed) {
		static Track update(Track old, OrbitCue cue, long now) {
			if (old == null || cue.age() == 0 || !old.cue.point().equals(cue.point())) {
				return new Track(cue, now, cue.age(), 1);
			}
			long elapsed = now - old.sample;
			double rate = elapsed <= 0 ? old.speed
					: Math.clamp((cue.age() - old.cue.age()) / (double) elapsed, .5, 1);
			double previous = old.at(now);
			if (cue.age() == OrbitMotion.MAX_AGE) {
				// Keep the current spin phase when growth reaches the cap, even
				// if the owner needed more than MAX_AGE ticks to grow the field.
				return new Track(cue, now, Math.max(previous, cue.age()), 1);
			}
			return new Track(cue, now, Math.clamp(previous, cue.age() - 10, cue.age() + 10), rate);
		}

		double at(double time) {
			double elapsed = Math.max(0, time - sample);
			double correction = cue.age() == OrbitMotion.MAX_AGE ? 0 : (cue.age() - start) * Math.min(1, elapsed / 20);
			return start + elapsed * speed + correction;
		}
	}
	private record View(Vec3 p, double time, boolean dark) {}
	private record Echo(OrbitCue cue, long start, double size) {}
	private static final ArrayList<Echo> ECHOES = new ArrayList<>();
	private static final Map<Integer, Track> TRACKS = new LinkedHashMap<>();
	private static ClientLevel world;

	private OrbitRenderer() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(OrbitCue.TYPE, (cue, context) -> accept(context.client().level, cue));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (world != mc.level) reset();
			else if (world != null) {
				long now = world.getGameTime();
				TRACKS.values().removeIf(t -> now - t.sample > 42);
				ECHOES.removeIf(e -> now - e.start >= 28);
				InfallBlocks.tick(now);
			}
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(OrbitRenderer::render);
	}

	private static void reset() {
		world = null;
		TRACKS.clear();
		ECHOES.clear();
		InfallBlocks.clear();
	}

	private static void accept(ClientLevel level, OrbitCue cue) {
		if (level == null) return;
		if (world != level) { reset(); world = level; }
		long now = level.getGameTime();
		if (cue.source() != null) {
			InfallBlocks.accept(cue, now);
			return;
		}
		Track old = TRACKS.get(cue.owner());
		if (cue.age() < 0) {
			if (cue.age() != OrbitCue.HIT) TRACKS.remove(cue.owner());
			if (cue.age() == -1) return;
			if (ECHOES.size() == 18) ECHOES.removeFirst();
			ECHOES.add(new Echo(cue, now, old == null ? 1 : OrbitMotion.radius(old.cue.age())));
			return;
		}
		if (old == null && TRACKS.size() >= 32) TRACKS.remove(TRACKS.keySet().iterator().next());
		TRACKS.put(cue.owner(), Track.update(old, cue, now));
	}

	static double debrisRadius(OrbitCue cue, double time) {
		if (cue.age() != OrbitCue.DEBRIS) return 0;
		Track field = TRACKS.get(cue.owner());
		// A collapse or a stale track must not uncover swallowed blocks.
		if (field == null || !field.cue.point().equals(cue.point())) return Double.POSITIVE_INFINITY;
		return OrbitMotion.radius(field.at(time));
	}

	private static void render(LevelSubmitContext context) {
		var mc = Minecraft.getInstance();
		if (mc.level != world || world == null) return;
		double alpha = FxAccessibility.effectScale(mc);
		if (alpha <= 0) return;
		boolean still = FxAccessibility.reducedMotion(mc) || mc.options.hideLightningFlash().get();
		double now = world.getGameTime() + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 eye = context.levelState().cameraRenderState.pos;
		if (!still) InfallBlocks.render(context, mc, now, eye, alpha);
		if (TRACKS.isEmpty() && ECHOES.isEmpty()) return;
		var views = new ArrayList<View>();
		for (var track : TRACKS.values()) {
			var c = track.cue;
			if (c.point().distanceToSqr(eye) > 144 * 144) continue;
			double age = track.at(now);
			views.add(new View(c.point().subtract(eye), age, c.dark()));
		}
		views.sort(Comparator.comparingDouble(v -> v.p.lengthSqr()));
		var impacts = new ArrayList<Echo>();
		for (int i = ECHOES.size() - 1; i >= 0 && impacts.size() < 8; i--) {
			var echo = ECHOES.get(i);
			if (echo.cue.point().distanceToSqr(eye) < 120 * 120) impacts.add(echo);
		}
		if (views.isEmpty() && impacts.isEmpty()) return;
		if (alpha >= .95 && !views.isEmpty()) {
			context.submitNodeCollector().submitCustomGeometry(new PoseStack(), EclipseDisc.SOLID, (pose, out) -> {
				for (int i = 0; i < Math.min(6, views.size()); i++) {
					var v = views.get(i);
					HorizonLens.occult(out, v.p, v.time);
				}
			});
		}
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (pose, out) -> {
			for (int i = 0; i < Math.min(6, views.size()); i++) {
				var v = views.get(i);
				HorizonLens.draw(out, v.p, v.time, v.dark, alpha, still || i > 1);
			}
			for (int i = 0; i < impacts.size(); i++) {
				var e = impacts.get(i);
				OrbitAftershock.draw(out, e.cue, e.cue.point().subtract(eye), now - e.start, e.size, alpha, still || i > 2);
			}
		});
	}
}
