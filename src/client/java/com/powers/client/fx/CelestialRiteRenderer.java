package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.power.rites.CelestialMotion;
import com.powers.power.rites.CelestialRiteCue;
import com.powers.power.rites.CelestialRiteCue.Phase;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Camera-relative astronomical draw, hand lock, accelerating throw and short-lived atmospheric eclipse. */
public final class CelestialRiteRenderer {
	private record Track(ClientLevel world, CelestialRiteCue cue, long start, long until) {}
	record Frame(Phase phase, boolean moon, boolean dark, Vec3 center, Vec3 path,
			double age, double radius, double gain, boolean detailed, boolean still) {}

	private static final Map<Integer, Track> ACTIVE = new LinkedHashMap<>();
	private static final int MAX_TRACKS = 12;
	private static float sunAngle;
	private static float moonAngle;
	private static float skyShade;

	private CelestialRiteRenderer() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(CelestialRiteCue.TYPE, (cue, context) ->
				context.client().execute(() -> accept(context.client().level, cue)));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ACTIVE.clear());
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!ACTIVE.isEmpty()) ACTIVE.values().removeIf(t -> client.level != t.world
					|| t.world.getGameTime() >= t.until || t.world.getGameTime() < t.start);
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(CelestialRiteRenderer::render);
	}

	private static void accept(ClientLevel world, CelestialRiteCue cue) {
		if (world == null) return;
		Track old = ACTIVE.remove(cue.entity());
		long now = world.getGameTime();
		long start = now - cue.age();
		if (old != null && old.world == world && old.cue.phase() == cue.phase() && cue.age() > 0
				&& Math.abs(start - old.start) <= 2) start = old.start;
		if (ACTIVE.size() >= MAX_TRACKS) ACTIVE.remove(ACTIVE.keySet().iterator().next());
		int life = switch (cue.phase()) {
			case DRAW -> 18;
			case FLIGHT -> 13;
			case IMPACT -> CelestialMotion.IMPACT_TICKS;
			case FADE -> 12;
		};
		ACTIVE.put(cue.entity(), new Track(world, cue, start, now + life));
	}

	/** The world clock and weather stay authoritative. Only the nearby viewer's extracted sky is shaded. */
	public static void eclipse(ClientLevel level, float partial, SkyRenderState sky) {
		skyShade = 0;
		if (ACTIVE.isEmpty() || sky.skybox != DimensionType.Skybox.OVERWORLD) return;
		sunAngle = sky.sunAngle;
		moonAngle = sky.moonAngle;
		Minecraft client = Minecraft.getInstance();
		if (client.options.hideLightningFlash().get() || FxAccessibility.reducedMotion(client)) return;
		double now = level.getGameTime() + (double) partial;
		double depth = 0;
		for (Track t : ACTIVE.values()) {
			if (level != t.world || t.until <= now) continue;
			double age = now - t.start;
			double opacity = switch (t.cue.phase()) {
				case DRAW -> smooth(age / 12);
				case FLIGHT -> 1;
				case IMPACT -> 1 - smooth(age / 43);
				case FADE -> 1 - smooth(age / 12);
			};
			depth = Math.max(depth, opacity * smooth((t.until - now) / 5));
		}
		float amount = (float) (depth * FxAccessibility.effectScale(client));
		if (amount <= 0) return;
		skyShade = amount;
		sky.skyColor = new Vector3f(sky.skyColor).mul(1 - .975f * amount, 1 - .949f * amount, 1 - .84f * amount);
		sky.sunriseAndSunsetColor = new Vector4f(sky.sunriseAndSunsetColor).mul(1 - amount);
		sky.starBrightness = Math.max(sky.starBrightness, .86f * amount);
		sky.rainBrightness *= 1 - amount;
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return;
		double gain = FxAccessibility.effectScale(client);
		if (gain <= 0) return;
		boolean still = FxAccessibility.reducedMotion(client) || client.options.hideLightningFlash().get();
		Vec3 camera = context.levelState().cameraRenderState.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double now = client.level.getGameTime() + (double) partial;
		List<Frame> frames = new ArrayList<>();
		for (Track t : ACTIVE.values()) {
			if (client.level != t.world || t.until <= now) continue;
			Frame frame = frame(t, camera, now, partial, gain, still);
			if (frame.center.lengthSqr() < 206 * 206) frames.add(frame);
		}
		frames.sort(Comparator.comparingDouble(f -> f.center.lengthSqr()));
		List<Frame> snapshot = List.copyOf(frames.subList(0, Math.min(frames.size(), still ? 3 : 6)));
		if (snapshot.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), EclipseDisc.SOLID,
				(ignored, out) -> {
					for (int i = 0; i < snapshot.size(); i++) CelestialMesh.body(out, snapshot.get(i), i < 2);
				});
		float shade = still || !client.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD) ? 0 : skyShade;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, out) -> {
					if (shade > 0) CelestialMesh.eclipse(out, shade, snapshot.getFirst());
					for (int i = 0; i < snapshot.size(); i++) CelestialMesh.light(out, snapshot.get(i), i < 2);
				});
	}

	private static Frame frame(Track t, Vec3 camera, double now, float partial, double gain, boolean still) {
		CelestialRiteCue cue = t.cue;
		double age = Math.max(0, now - t.start);
		Vec3 center = cue.center().subtract(camera);
		Vec3 path = cue.direction();
		double radius = 0;
		if (cue.phase() == Phase.DRAW) {
			var caster = t.world.getEntity(cue.entity());
			Vec3 eye = caster == null ? center : caster.getEyePosition(partial).subtract(camera);
			Vec3 aim = caster == null ? new Vec3(0, 0, 1) : caster.getViewVector(partial);
			Vec3 right = aim.cross(new Vec3(0, 1, 0)).normalize();
			if (right.lengthSqr() < .01) right = new Vec3(-1, 0, 0);
			Vec3 up = right.cross(aim);
			double reach = 1.65;
			Vec3 palm = eye.add(aim.scale(reach)).add(right.scale(.68))
					.add(up.scale(-.205 + (still ? 0 : .043 * Math.sin(age * .17))));
			double angle = cue.moon() ? moonAngle : sunAngle;
			Vec3 sky = new Vec3(-Math.sin(angle), Math.max(.29, Math.cos(angle)), .04).normalize().scale(86);
			double lift = still ? 0 : 1 - smooth(age / CelestialMotion.DRAW_TICKS);
			Vec3 high = eye.add(aim.scale(10)).add(0, 11, 0);
			center = palm.lerp(high, lift).lerp(high.lerp(sky, lift), lift);
			path = center.subtract(high.lerp(sky, lift)).normalize();
			radius = (.34 + 8.2 * lift) * smooth(age / 4) * smooth((t.until - now) / 5);
		} else if (cue.phase() == Phase.FLIGHT) {
			double distance = CelestialMotion.distance(age);
			center = center.add(path.scale(distance - CelestialMotion.distance(cue.age())));
			radius = .34 + 3.05 * smooth(age / 15);
		}
		radius = Math.min(radius, center.length() * .32);
		boolean detailed = !still && gain > .5 && (center.lengthSqr() < 64 * 64 || radius > 3);
		return new Frame(cue.phase(), cue.moon(), cue.dark(), center, path, age, radius, gain, detailed, still);
	}

	static double smooth(double x) {
		x = Math.clamp(x, 0.0, 1.0);
		return x * x * (3 - 2 * x);
	}
}
