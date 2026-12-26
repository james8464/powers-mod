package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.network.MagicFxPackets.BeamFxPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Draws bounded conductive branches and flowing rays in one depth-tested world pass. */
public final class ClientBeamRenderer {
	private static final int LIMIT = 12;
	private static final List<Ray> ACTIVE = new ArrayList<>(LIMIT);
	private record Ray(BeamPath path, ResourceKey<Level> dimension, long start) {}

	private ClientBeamRenderer() {}

	/** Registers the render pass and expires old rays even when the world isn't rendered. */
	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientBeamRenderer::render);
		ClientTickEvents.END_CLIENT_TICK.register(ClientBeamRenderer::tick);
	}

	/** Clears all handles on disconnect. */
	public static void reset() {
		ACTIVE.clear();
		ClientHeatVision.reset();
	}

	private static void tick(Minecraft client) {
		if (client.level == null || client.player == null) {
			reset();
			return;
		}
		ClientHeatVision.tick(client);
		if (ACTIVE.isEmpty()) return;
		long now = client.level.getGameTime();
		ACTIVE.removeIf(ray -> !client.level.dimension().equals(ray.dimension)
				|| now < ray.start || now - ray.start >= ray.path.kind().ticks);
	}

	static boolean accept(Minecraft client, BeamFxPayload cue, Vec3 start, Vec3 end) {
		var kind = BeamPath.kind(cue.style(), cue.color());
		if (kind == null || client.level == null || FxAccessibility.effectScale(client) <= 0) return false;
		var path = BeamPath.create(start, end, kind, cue.eventId());
		if (path == null || path.distanceSquared(client.gameRenderer.mainCamera().position()) > 96 * 96) return false;
		long now = client.level.getGameTime();
		var dimension = client.level.dimension();
		for (int i = 0; i < ACTIVE.size(); i++) {
			var old = ACTIVE.get(i);
			if (old.path.kind() != kind || !dimension.equals(old.dimension)) continue;
			if (old.path.seed() == path.seed() && old.start == now) return true;
			// Channeled beams update every tick. Discard its previous aim instead of painting a fan.
			if ((kind == BeamPath.Kind.SOLAR || kind == BeamPath.Kind.CORRUPTED)
					&& old.start < now && start.distanceToSqr(old.path.start()) < 0.25) {
				ACTIVE.set(i, new Ray(path, dimension, now));
				return true;
			}
		}
		if (ACTIVE.size() >= LIMIT) return false;
		ACTIVE.add(new Ray(path, dimension, now));
		return true;
	}

	private static void render(LevelSubmitContext context) {
		ClientHeatVision.render(context);
		if (ACTIVE.isEmpty()) return;
		var client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client) || client.options.hideLightningFlash().get();
		var camera = context.levelState().cameraRenderState.pos;
		var dimension = client.level.dimension();
		double time = client.level.getGameTime() + (double) client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		var rays = List.copyOf(ACTIVE);
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> {
			for (Ray ray : rays) {
				if (!dimension.equals(ray.dimension)) continue;
				double age = time - ray.start;
				double remaining = ray.path.kind().ticks - age;
				if (age < 0 || remaining <= 0) continue;
				double distance = ray.path.distanceSquared(camera);
				if (distance > 96 * 96) continue;
				double fade = Math.min(1, remaining / 2) * scale;
				draw(vertices, ray.path, camera, time, fade, distance, reduced);
			}
		});
	}

	private static void draw(VertexConsumer out, BeamPath path, Vec3 camera, double time,
			double fade, double distance, boolean reduced) {
		var kind = path.kind();
		boolean electric = kind == BeamPath.Kind.CHAIN;
		int segments = path.segments(distance, reduced);
		Vec3 a = path.start().subtract(camera);
		Vec3 b = path.end().subtract(camera);
		Vec3 normal = path.axis().cross(a).normalize();
		if (normal.lengthSqr() < 0.5) normal = path.side();
		int edge = (int) (fade * 145) << 24 | kind.edge;
		int core = (int) (fade * 230) << 24 | kind.core;
		if (!electric) {
			strip(out, a, b, normal, 0.095, edge);
			strip(out, a, b, normal, 0.047, core);
			if (reduced) return;
		}
		for (int i = 1; i <= segments; i++) {
			Vec3 next = path.strand(i, segments, time).subtract(camera);
			if (electric) {
				strip(out, a, next, normal, 0.044, edge);
				strip(out, a, next, normal, 0.018, core);
				if (!reduced && distance < 32 * 32 && i == segments / 2) {
					double spread = Math.min(0.45, path.length() * 0.1);
					Vec3 branch = path.side().scale((path.seed() & 1) == 0 ? spread : -spread);
					Vec3 bend = next.add(path.axis().scale(spread)).add(branch);
					Vec3 tip = bend.add(path.axis().scale(spread)).add(path.up().scale(spread * 0.4));
					strip(out, next, bend, normal, 0.014, core);
					strip(out, bend, tip, normal, 0.008, edge);
				}
			} else {
				strip(out, a, next, normal, 0.022, edge);
				if (kind == BeamPath.Kind.CORRUPTED && distance < 32 * 32) {
					var axis = path.start().lerp(path.end(), (double) i / segments).subtract(camera);
					var opposite = axis.add(axis.subtract(next));
					strip(out, next, axis, normal, 0.011, core);
					strip(out, axis, opposite, normal, 0.008, edge);
				}
			}
			a = next;
		}
	}

	private static void strip(VertexConsumer out, Vec3 a, Vec3 b, Vec3 normal, double width, int argb) {
		// Collapse the edge at the viewer's eye so a self-cast never fills the screen.
		double start = width * Math.min(1, a.lengthSqr() * 0.25);
		double end = width * Math.min(1, b.lengthSqr() * 0.25);
		strip(out, a, b, normal, start, end, argb);
	}

	static void strip(VertexConsumer out, Vec3 a, Vec3 b, Vec3 normal, double start, double end, int argb) {
		vertex(out, a, normal, -start, argb);
		vertex(out, a, normal, start, argb);
		vertex(out, b, normal, end, argb);
		vertex(out, b, normal, -end, argb);
	}

	private static void vertex(VertexConsumer out, Vec3 point, Vec3 normal, double width, int argb) {
		out.addVertex((float) (point.x + normal.x * width), (float) (point.y + normal.y * width),
				(float) (point.z + normal.z * width)).setColor(argb);
	}
}
