package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.CastPalette;
import com.powers.fx.ShapeFxKind;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Draws six folded petals, calibrated outer marks and paired rising silk trails in world space. */
public final class ClientSigilRenderer {
	private record Mark(ShapeFxPayload shape, ResourceKey<Level> world, Vec3 center, long start) {}
	private static final List<Mark> ACTIVE = new ArrayList<>(12);
	private static final int STEPS = 72;
	private static final double[] X = new double[STEPS], Z = new double[STEPS], PETAL = new double[STEPS];
	static {
		for (int i = 0; i < STEPS; i++) {
			double angle = i * Math.TAU / STEPS;
			X[i] = Math.cos(angle);
			Z[i] = Math.sin(angle);
			PETAL[i] = 0.52 + 0.30 * Math.cos(6 * angle);
		}
	}

	private ClientSigilRenderer() {}

	/** One submission for all nearby marks. */
	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientSigilRenderer::render);
	}

	static void tick(Minecraft client) {
		if (client.level == null) reset();
		else if (!ACTIVE.isEmpty()) {
			long now = client.level.getGameTime();
			ACTIVE.removeIf(m -> !m.world.equals(client.level.dimension()) || now < m.start || now - m.start >= 16);
		}
	}

	static void reset() {
		ACTIVE.clear();
	}

	static void accept(Minecraft client, ShapeFxPayload p) {
		if (p.kind() != ShapeFxKind.RUNE && p.kind() != ShapeFxKind.SPIRAL) return;
		if (!(p.radius() >= 0.4 && p.radius() <= 12) || Math.abs(p.height()) > 16) return;
		var center = new Vec3(p.x(), p.y() + 0.035, p.z());
		if (center.distanceToSqr(client.gameRenderer.mainCamera().position()) > 40 * 40) return;
		for (Mark mark : ACTIVE) {
			if (mark.shape.kind() == p.kind() && mark.shape.color() == p.color() && mark.center.distanceToSqr(center) < 0.04
					&& Math.abs(mark.shape.radius() - p.radius()) < 0.12) return;
		}
		if (ACTIVE.size() < 12) ACTIVE.add(new Mark(p, client.level.dimension(), center, client.level.getGameTime()));
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		var client = Minecraft.getInstance();
		if (client.level == null) return;
		var camera = context.levelState().cameraRenderState.pos;
		var world = client.level.dimension();
		double time = client.level.getGameTime() + (double) client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client);
		var marks = List.copyOf(ACTIVE);
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (ignored, out) -> {
			for (Mark mark : marks) {
				double age = time - mark.start;
				if (!world.equals(mark.world) || age < 0 || age >= 16) continue;
				Vec3 center = mark.center.subtract(camera);
				if (center.lengthSqr() > 48 * 48 || center.lengthSqr() < 0.16) continue;
				draw(out, mark.shape, center, age, scale, reduced);
			}
		});
	}

	private static void draw(VertexConsumer out, ShapeFxPayload p, Vec3 center, double age,
			double scale, boolean reduced) {
		double fade = Math.min(1, (16 - age) / 7) * scale;
		double radius = p.radius() * (reduced ? 1 : 1 - 0.72 * Math.pow(Math.max(0, 1 - age / 6), 3));
		double spin = reduced ? 0 : age * 0.035;
		int hue = p.color() & 0xffffff;
		int ink = hue | (int) (178 * fade) << 24;
		boolean dark = hue == CastPalette.DARK;
		int pearl = (dark ? CastPalette.THORN : hue | 0xC8C4AB) | (int) (220 * fade) << 24;
		if (dark) {
			CorruptionVines.draw(out, center, p.radius() * Math.cos(p.phase()),
					p.radius() * Math.sin(p.phase()), reduced ? 12 : age, fade);
			ink = CastPalette.INK | (int) (220 * fade) << 24;
			spin *= -1;
		}
		if (p.kind() == ShapeFxKind.SPIRAL) {
			if (reduced) return;
			for (int strand = 0; strand < 2; strand++) {
				double angle = p.phase() + spin * 3 + Math.PI * strand;
				double c = radius * Math.cos(angle), s = radius * Math.sin(angle);
				for (int i = 0; i < STEPS; i++) {
					double t = i / (double) STEPS;
					double weight = Math.max(0, 1 - Math.abs(age / 11 - t) * 2.5);
					if (weight <= 0) continue;
					double y = t * p.height(), end = y + p.height() / STEPS;
					double width = weight * (dark ? 0.135 : 0.095);
					int k = i * 2 % STEPS, j = (k + 2) % STEPS;
					point(out, center, c, s, k, 1, y, hue);
					point(out, center, c, s, k, 1, y + width, ink);
					point(out, center, c, s, j, 1, end + width, dark ? pearl : ink);
					point(out, center, c, s, j, 1, end, hue);
				}
			}
			return;
		}
		double c = radius * Math.cos(p.phase() + spin), s = radius * Math.sin(p.phase() + spin);
		double u = radius * Math.cos(p.phase() - spin), v = radius * Math.sin(p.phase() - spin);
		for (int i = 0; i < STEPS; i++) {
			int j = (i + 1) % STEPS;
			band(out, center, c, s, i, j, 1, 1, 0.014, ink, pearl);
			if (i % 3 == 0) band(out, center, c, s, i, j, 0.964, 0.964, i % 12 == 0 ? 0.1 : 0.041, hue, pearl);
			if (dark && i % 12 > 6) continue;
			band(out, center, u, v, i, j, PETAL[i], PETAL[j], 0.11, hue, ink);
			band(out, center, u, v, i, j, PETAL[i], PETAL[j], 0.018, ink, pearl);
		}
	}

	private static void band(VertexConsumer out, Vec3 center, double c, double s, int i, int j,
			double a, double b, double width, int inner, int outer) {
		point(out, center, c, s, i, a - width, 0, inner);
		point(out, center, c, s, j, b - width, 0, inner);
		point(out, center, c, s, j, b, 0, outer);
		point(out, center, c, s, i, a, 0, outer);
	}

	private static void point(VertexConsumer out, Vec3 center, double c, double s, int i,
			double radius, double y, int color) {
		out.addVertex((float) (center.x + radius * (X[i] * c - Z[i] * s)), (float) (center.y + y),
				(float) (center.z + radius * (X[i] * s + Z[i] * c))).setColor(color);
	}
}
