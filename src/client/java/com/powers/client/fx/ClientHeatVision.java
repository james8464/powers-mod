package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import com.powers.fx.HeatVision;
import com.powers.network.MagicFxPackets.BeamFxPayload;
import com.powers.power.abilities.EnergyBeamRules;
import com.powers.power.rites.CombatCue;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.powers.client.fx.ClientBeamRenderer.strip;

/** One renewable channel per caster. Aiming never leaves a fan of old beams behind. */
final class ClientHeatVision {
	private static final int LIMIT = 24;
	private static final int TTL = 3;
	private static final Map<Integer, Cue> ACTIVE = new HashMap<>();

	private record Cue(ResourceKey<Level> dimension, long received, int age, int tint, Vec3 origin, Vec3 end) {}
	private record Frame(HeatVisionPath path, int tint, double brightness, boolean firing) {}

	private ClientHeatVision() {}

	static void reset() {
		ACTIVE.clear();
	}

	static void tick(Minecraft client) {
		if (ACTIVE.isEmpty()) return;
		long now = client.level.getGameTime();
		ACTIVE.values().removeIf(cue -> !client.level.dimension().equals(cue.dimension)
				|| now < cue.received || now - cue.received >= TTL);
	}

	static void accept(Minecraft client, BeamFxPayload packet, Vec3 origin, Vec3 end) {
		int age = HeatVision.age(packet.eventId());
		if (age >= EnergyBeamRules.TOTAL_TICKS) return;
		update(client, HeatVision.caster(packet.eventId()), age, packet.color(), origin, end);
	}

	static void emberEyes(Minecraft client, CombatCue cue) {
		// The sustained rite has no windup. Preserve its owner-only delivery while invisible.
		update(client, cue.owner(), EnergyBeamRules.FOCUS_TICKS, HeatVision.tint(cue.dark(), false), cue.from(), cue.to());
	}

	private static void update(Minecraft client, int id, int age, int tint, Vec3 origin, Vec3 end) {
		if (FxAccessibility.effectScale(client) <= 0 || origin.distanceToSqr(end) > 97 * 97) return;
		if (ACTIVE.size() >= LIMIT && !ACTIVE.containsKey(id)) {
			if (client.player == null || client.player.getId() != id) return;
			ACTIVE.remove(ACTIVE.keySet().iterator().next());
		}
		ACTIVE.put(id, new Cue(client.level.dimension(), client.level.getGameTime(), age, tint, origin, end));
	}

	static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client) || client.options.hideLightningFlash().get();
		var cameraState = context.levelState().cameraRenderState;
		Vec3 camera = cameraState.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		long now = client.level.getGameTime();
		var frames = new ArrayList<Frame>(ACTIVE.size());
		for (var entry : ACTIVE.entrySet()) {
			Cue cue = entry.getValue();
			if (!cue.dimension.equals(client.level.dimension())) continue;
			double elapsed = (now - cue.received) + partial;
			if (elapsed < 0 || elapsed >= TTL) continue;
			if (!(client.level.getEntity(entry.getKey()) instanceof Player player) || !player.isAlive()) continue;
			boolean first = client.getCameraEntity() == player && cameraState.isFirstPerson;
			Vec3 eye = first ? camera : player.getEyePosition(partial);
			if (eye.distanceToSqr(cue.origin) > 8 * 8 || eye.distanceToSqr(camera) > 160 * 160) continue;
			boolean firing = cue.age >= EnergyBeamRules.FOCUS_TICKS;
			if (first && !firing) continue;
			Vec3 contact = cue.end.subtract(camera);
			HeatVisionPath path;
			if (first) {
				var view = new CombatVision(new org.joml.Quaternionf(cameraState.orientation),
						1 / Math.max(.1f, Math.abs(cameraState.projectionMatrix.m00())),
						1 / Math.max(.1f, Math.abs(cameraState.projectionMatrix.m11())));
				path = HeatVisionPath.firstPerson(view, contact);
			} else {
				path = HeatVisionPath.thirdPerson(eye.subtract(camera), contact, player.getViewXRot(partial),
						player.getViewYRot(partial), player.getScale());
			}
			double focus = firing ? 1 : Math.min(1, .22 + .78 * (cue.age + elapsed) / EnergyBeamRules.FOCUS_TICKS);
			frames.add(new Frame(path, cue.tint, scale * focus * Math.min(1, TTL - elapsed), firing));
		}
		if (frames.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> {
					for (Frame frame : frames) {
						draw(vertices, frame, frame.path.left(), reduced);
						draw(vertices, frame, frame.path.right(), reduced);
					}
				});
	}

	private static void draw(VertexConsumer out, Frame frame, Vec3 eye, boolean reduced) {
		HeatVisionPath path = frame.path;
		boolean dark = frame.tint == CastPalette.DARK;
		int rim = dark ? CastPalette.THORN : frame.tint;
		int core = dark ? CastPalette.INK : frame.tint == HeatVision.MENDING ? 0xECFFF7 : 0xFFF3CF;
		int glow = (int) (frame.brightness * 52) << 24 | rim;
		int edge = (int) (frame.brightness * 218) << 24 | rim;
		int hot = (int) (frame.brightness * 255) << 24 | core;
		if (!path.firstPerson()) {
			// A pair of glowing skin pixels, aligned to the head even when looking straight up.
			double pixel = path.scale() / 16;
			Vec3 offset = path.side().scale(pixel);
			if (!reduced) strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel, pixel, glow);
			offset = offset.scale(.85);
			strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel * .5, pixel * .5, edge);
			offset = offset.scale(.55);
			strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel * .3, pixel * .3, hot);
		}
		if (!frame.firing || !path.visibleRay()) return;
		Vec3 end = path.contact();
		Vec3 normal = end.cross(eye).normalize();
		if (normal.lengthSqr() < .5) normal = path.up();
		double a = path.startWidth();
		double b = path.endWidth();
		if (!reduced) strip(out, eye, end, normal, a * 2.5, b * 2.5, glow);
		strip(out, eye, end, normal, a, b, edge);
		strip(out, eye, end, normal, a * .4, b * .4, hot);
	}
}
