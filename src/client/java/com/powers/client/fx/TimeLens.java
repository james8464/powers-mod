package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.client.ClientSuperSpeedComfort;
import com.powers.client.screen.AstrolabeScreen;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RitePulse;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** A passing sundial above the horizon and velocity streaks around the aiming region. */
public final class TimeLens {
	private TimeLens() {}

	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(TimeLens::render);
	}

	private static void render(LevelSubmitContext context) {
		int mask = AstrolabeScreen.activeRites();
		boolean stride = (mask & RitePulse.bit(Rite.STILLSTRIDE)) != 0;
		boolean clock = (mask & RitePulse.bit(Rite.QUICKENING)) != 0;
		boolean speed = ClientSuperSpeedComfort.active() || stride;
		if (!speed && !clock) return;
		var mc = Minecraft.getInstance();
		var camera = context.levelState().cameraRenderState;
		if (!camera.isFirstPerson || mc.player == null || mc.getCameraEntity() != mc.player || mc.gui.screen() != null
				|| mc.player.isSpectator() || FxAccessibility.reducedMotion(mc)) return;
		double motion = Math.clamp(mc.player.getDeltaMovement().horizontalDistance() * 1.65, 0, 1);
		if (!clock && !stride && motion < .08) return;
		double time = mc.player.tickCount + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double alpha = FxAccessibility.effectScale(mc);
		boolean dark = AstrolabeScreen.darkLens();
		var view = new CombatVision(new org.joml.Quaternionf(camera.orientation),
				1 / Math.max(.1f, Math.abs(camera.projectionMatrix.m00())),
				1 / Math.max(.1f, Math.abs(camera.projectionMatrix.m11())));
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (ignored, out) -> {
			if (clock) transit(out, view, time, dark, alpha);
			if (speed) streaks(out, view, time, motion, dark, alpha);
		});
	}

	private static Vec3 arc(CombatVision lens, double x, double offset) {
		return lens.point(x, .77 + x * x * .36 + offset);
	}

	private static void transit(VertexConsumer out, CombatVision lens, double time, boolean dark, double alpha) {
		int gold = dark ? 0x100e10 : 0xffae3a;
		int core = dark ? 0x030305 : 0xfff7d0;
		double phase = time / 80.0;
		double hand = .61 * Math.sin(phase * Math.PI);
		Vec3 prev = arc(lens, -.8, 0);
		for (int i = -39; i <= 40; i++) {
			double x = i * .02;
			double fade = alpha * (1 - x * x * 1.45);
			Vec3 next = arc(lens, x, 0);
			CombatRenderer.line(out, prev, next, .019, gold, .22 * fade);
			CombatRenderer.line(out, prev, next, .0035, core, .83 * fade);
			prev = next;
			if (i % 2 != 0) continue;
			double k = x - (phase - Math.floor(phase)) * .16;
			boolean major = i % 8 == 0;
			Vec3 base = arc(lens, k, .018);
			Vec3 tip = arc(lens, k - k * .022, major ? .11 : .055);
			CombatRenderer.line(out, base, tip, major ? .008 : .004, gold, fade);
			if (major) CombatRenderer.line(out, base, tip, .003, core, fade);
		}
		Vec3 center = arc(lens, hand, 0);
		double aspect = lens.vertical() / lens.horizontal();
		for (int i = 0; i < 24; i++) {
			double a = Math.TAU * i / 24 + time * .024;
			double x = Math.cos(a) * aspect, y = Math.sin(a);
			double radius = i % 6 == 0 ? .13 : i % 2 == 0 ? .088 : .060;
			Vec3 rim = arc(lens, hand + x * .041, y * .041);
			Vec3 end = arc(lens, hand + x * radius, y * radius);
			CombatRenderer.line(out, center, rim, .012, core, .9 * alpha);
			CombatRenderer.line(out, rim, end, .005, gold, .91 * alpha);
		}
	}

	private static void streaks(VertexConsumer out, CombatVision lens, double time, double motion, boolean dark, double alpha) {
		int halo = dark ? 0x151116 : 0x27caff;
		int core = dark ? 0x020204 : 0xe2ffff;
		for (int i = 0; i < 64; i++) {
			double angle = i * Math.TAU / 64;
			double x = Math.cos(angle), y = Math.sin(angle);
			double edge = Math.max(Math.abs(x), Math.abs(y));
			x /= edge;
			y /= edge;
			double t = (time * (.025 + motion * .048) + i * .618034) % 1;
			double gain = Math.sin(t * Math.PI) * alpha;
			double reach = .06 + (.19 + .16 * Math.sin(i * 7.3)) * motion;
			double head = .92 + .14 * t;
			double tail = head - reach * (1 - t * .5);
			Vec3 a = lens.point(x * tail, y * tail);
			Vec3 b = lens.point(x * head, y * head);
			CombatRenderer.line(out, a, b, .016, halo, gain * .19);
			Vec3 c = lens.point(x * head + y * .005, y * head - x * .005);
			Vec3 d = lens.point(x * head - y * .005, y * head + x * .005);
			CombatRenderer.quad(out, a, c, d, a, i % 4 == 0 ? core : halo, gain * .72);
		}
	}
}
