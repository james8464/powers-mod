package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/** Depth-tested moving wards. Keep only recent handles and snapshot poses before submission. */
public final class ClientWardRenderer {
	private static final int SIDES = 48;
	private static final double[] COS = new double[SIDES + 1], SIN = new double[SIDES + 1];
	private static final LinkedHashMap<Integer, Seal> ACTIVE = new LinkedHashMap<>();
	private record Seal(int damage, int tint, long start) {}
	private record Frame(Vec3 center, Seal seal, double age) {}

	private ClientWardRenderer() {}

	/** Precomputes the shared 48-segment circle and installs the depth-tested ward pass. */
	public static void initialize() {
		for (int i = 0; i <= SIDES; i++) {
			COS[i] = Math.cos(i * Math.PI * 2 / SIDES);
			SIN[i] = Math.sin(i * Math.PI * 2 / SIDES);
		}
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientWardRenderer::render);
	}

	static void accept(Minecraft client, ShapeFxPayload p) {
		// WARD uses the phase field for its server entity handle. Never retain the entity.
		int id = (int) p.phase();
		if (client.level.getEntity(id) == null) return;
		ACTIVE.remove(id);
		if (ACTIVE.size() >= 16) ACTIVE.pollFirstEntry();
		ACTIVE.put(id, new Seal(Math.clamp((int) p.height(), 0, 2), p.color(), client.level.getGameTime()));
	}

	static void shatter(Minecraft client, ShapeFxPayload p) {
		ACTIVE.keySet().removeIf(id -> {
			var body = client.level.getEntity(id);
			return body == null || body.distanceToSqr(p.x(), p.y() - 1, p.z()) < 0.36;
		});
	}

	static void reset() {
		ACTIVE.clear();
	}

	static void tick(Minecraft client) {
		if (client.level == null) reset();
		else {
			long now = client.level.getGameTime();
			ACTIVE.values().removeIf(seal -> now < seal.start || now - seal.start >= 14);
		}
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		var client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client);
		var camera = context.levelState().cameraRenderState.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double time = client.level.getGameTime() + (double) partial;
		var frames = new ArrayList<Frame>(8);
		for (var entry : ACTIVE.entrySet()) {
			var body = client.level.getEntity(entry.getKey());
			if (body == null || !body.isAlive() || body.isInvisibleTo(client.player)) continue;
			Vec3 point = body.getPosition(partial).add(0, 1, 0).subtract(camera);
			if (point.lengthSqr() < 3.24 || point.lengthSqr() > 32 * 32) continue;
			frames.add(new Frame(point, entry.getValue(), time - entry.getValue().start));
			if (frames.size() == 8) break;
		}
		if (frames.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> {
			for (var frame : frames) {
				Vec3 center = frame.center;
				int fracture = frame.seal.damage;
				double fade = Math.clamp((14 - frame.age) / 4, 0, 1) * scale;
				for (int band = 0; band < 3 - fracture; band++) {
					double yaw = (reduced ? 0 : time * 0.04) + band * Math.PI * 2 / 3;
					double cs = Math.cos(yaw), sn = Math.sin(yaw);
					double tilt = band == 0 ? 0.22 : 0.89;
					double ct = Math.cos(tilt), st = Math.sin(tilt);
					int tint = band == 0 ? 0xBFFFFF : frame.seal.tint | 0x60A0E0;
					for (int i = 0; i < SIDES; i++) {
						int segment = i % 16;
						if (segment < 1 + 2 * fracture) continue;
						boolean tip = segment == 15;
						int color = (int) (fade * (tip ? 235 : 65 + 7 * segment)) << 24 | (tint & 0xffffff);
						for (int k = 0; k < 4; k++) {
							int j = i + (k >= 2 ? 1 : 0);
							double radius = 1.32 + (k == 1 || k == 2 ? 1 : -1) * (tip ? 0.043 : 0.014);
							double u = COS[j] * radius, v = SIN[j] * radius;
							vertices.addVertex((float) (center.x + u * cs - v * ct * sn),
									(float) (center.y + v * st), (float) (center.z + u * sn + v * ct * cs)).setColor(color);
						}
					}
				}
			}
		});
	}
}
