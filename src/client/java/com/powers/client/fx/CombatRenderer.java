package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.power.rites.CombatCue;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** One bounded, depth-tested pass for live filaments and the dying imprints they leave. */
public final class CombatRenderer {
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final Vec3 EAST = new Vec3(1, 0, 0);
	private static final List<Stroke> ACTIVE = new ArrayList<>();
	private static ClientLevel world;

	private record Stroke(CombatCue cue, long start, int life, Vec3 from, Vec3 to, VoidPrint print) {}

	public static boolean erased(net.minecraft.world.entity.LivingEntity target) {
		if (world == null || target.level() != world) return false;
		for (var stroke : ACTIVE) {
			if (stroke.print != null && stroke.cue.target() == target.getId() && world.getGameTime() - stroke.start < 40) return true;
		}
		return false;
	}

	private CombatRenderer() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(CombatCue.TYPE, (cue, context) -> accept(context.client(), cue));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level != world) reset();
			else if (world != null && !ACTIVE.isEmpty()) {
				long tick = world.getGameTime();
				ACTIVE.removeIf(s -> tick < s.start || tick >= s.start + s.life);
			}
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(CombatRenderer::render);
	}

	private static void reset() {
		world = null;
		ACTIVE.clear();
	}

	private static void accept(Minecraft client, CombatCue cue) {
		if (client.level == null || FxAccessibility.effectScale(client) <= 0) return;
		if (client.level != world) {
			reset();
			world = client.level;
		}
		long tick = world.getGameTime();
		int life = switch (cue.kind()) {
			case GAZE -> 5;
			case GRIP -> 6;
			case STORM -> 9;
			case BRAND -> 340;
			case DUST, REND -> 52;
			case CRUSH, SKY -> 18;
			case ARC -> 11;
			case DIVE -> 5;
			case IMPACT -> 32;
		};
		if (life < 10) {
			for (int i = 0; i < ACTIVE.size(); i++) {
				var prev = ACTIVE.get(i).cue;
				if (prev.owner() != cue.owner() || prev.kind() != cue.kind()) continue;
				ACTIVE.set(i, new Stroke(cue, tick, life, prev.from(), prev.to(), null));
				return;
			}
		}
		if (ACTIVE.size() >= 32) ACTIVE.removeFirst();
		ACTIVE.add(new Stroke(cue, tick, life, cue.from(), cue.to(),
				cue.kind() == CombatCue.Kind.BRAND ? new VoidPrint(client, cue) : null));
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty() || world == null) return;
		var mc = Minecraft.getInstance();
		if (mc.level != world) return;
		double scale = FxAccessibility.effectScale(mc);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(mc) || mc.options.hideLightningFlash().get();
		Vec3 eye = context.levelState().cameraRenderState.pos;
		double time = world.getGameTime() + (double) mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		var camera = context.levelState().cameraRenderState;
		var view = new CombatVision(new org.joml.Quaternionf(camera.orientation),
				1 / Math.max(.1f, Math.abs(camera.projectionMatrix.m00())),
				1 / Math.max(.1f, Math.abs(camera.projectionMatrix.m11())));
		int firstPerson = camera.isFirstPerson && mc.player != null
				&& mc.getCameraEntity() == mc.player ? mc.player.getId() : Integer.MIN_VALUE;
		var visible = new ArrayList<Stroke>();
		for (Stroke stroke : ACTIVE) {
			var cue = stroke.cue;
			if (cue.from().distanceToSqr(eye) > 96 * 96) continue;
			if (stroke.print != null && cue.to().lengthSqr() > .5) {
				var support = BlockPos.containing(cue.from().subtract(cue.to().scale(.025)));
				if (!world.hasChunk(support.getX() >> 4, support.getZ() >> 4) || world.getBlockState(support).isAir()) continue;
			}
			visible.add(stroke);
		}
		if (visible.isEmpty()) return;
		boolean crowded = visible.size() > 13;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (ignored, out) -> {
			for (Stroke stroke : visible) {
				double age = time - stroke.start;
				if (age < 0 || age >= stroke.life) continue;
				var cue = stroke.cue;
				double alpha = Math.min(1, (stroke.life - age) / 2) * scale;
				double t = Math.min(1, age / Math.max(1, stroke.life - 3));
				Vec3 a = stroke.from.lerp(cue.from(), t).subtract(eye);
				Vec3 b = stroke.to.lerp(cue.to(), t).subtract(eye);
				double phase = time * (reduced ? .055 : .2);
				boolean self = firstPerson == cue.owner();
				switch (cue.kind()) {
					case GAZE -> eyes(out, cue, a, b, phase, alpha, self ? view : null);
					case GRIP -> tendrils(out, cue, self ? view.point(.49, -.68) : a, b, phase, alpha, reduced, self);
					case STORM -> {
						if (self) view.branches(out, phase, alpha, cue.dark(), reduced);
						else mantle(out, cue, b, phase, alpha, reduced);
					}
					case SKY -> new StormFilaments(out, cue.dark(), reduced || crowded, alpha).sky(b, (int) stroke.start, age);
					case ARC -> new StormFilaments(out, cue.dark(), reduced || crowded, alpha).arc(a, b, (int) stroke.start, age);
					case DIVE -> {
						if (self) view.descent(out, phase, alpha, cue.dark(), reduced);
						else new StormFilaments(out, cue.dark(), reduced || crowded, alpha).arc(a.add(0, 14, 0), b, (int) stroke.start, age);
					}
					case IMPACT -> new StormFilaments(out, cue.dark(), reduced || crowded, alpha).impact(b, (int) stroke.start, age);
					case CRUSH -> CombatAsh.implode(out, cue, a, age / stroke.life, scale, reduced);
					case REND, DUST -> CombatAsh.dust(out, cue, a, age / stroke.life, scale, reduced);
					case BRAND -> stroke.print.draw(out, cue, eye, age, scale * Math.min(1, (stroke.life - age) / 52), reduced || crowded);
				}
			}
		});
	}

	private static void eyes(VertexConsumer out, CombatCue cue, Vec3 a, Vec3 b, double phase, double alpha, CombatVision view) {
		Vec3 axis = b.subtract(a).normalize();
		Vec3 side = axis.cross(Math.abs(axis.y) > .995 ? EAST : UP).normalize();
		int glow = cue.dark() ? 0x94202A : 0xFF2608;
		int core = cue.dark() ? 0x050309 : 0xFFE6A1;
		double offset = Math.clamp(cue.width() * .16, .07, .26);
		for (int s = -1; s <= 1; s += 2) {
			Vec3 start = view == null ? a.add(side.scale(offset * s)) : view.point(.89 * s, -.48);
			if (view != null) view.iris(out, s, phase, glow, core, alpha);
			Vec3 end = b.add(side.scale(offset * .35 * s));
			line(out, start, end, .091, glow, .18 * alpha);
			line(out, start, end, .041, glow, .9 * alpha);
			line(out, start, end, .021, core, alpha);
			double wave = phase * .63 + s * .25;
			double cursor = wave - Math.floor(wave);
			line(out, start.lerp(end, cursor), start.lerp(end, Math.min(1, cursor + .09)),
					.033, cue.dark() ? 0xBD000D : 0xFFFFFF, alpha * .85);
		}
	}

	private static void tendrils(VertexConsumer out, CombatCue cue, Vec3 a, Vec3 b, double phase,
			double alpha, boolean reduced, boolean self) {
		var axis = b.subtract(a).normalize();
		Vec3 side = axis.cross(Math.abs(axis.y) > .97 ? EAST : UP).normalize();
		Vec3 up = side.cross(axis);
		double radius = cue.width() * .62 + .17;
		int strands = reduced ? 2 : 4;
		for (int strand = 0; strand < strands; strand++) {
			double turn = strand * Math.PI * 2 / strands + phase * .68;
			Vec3 last = self ? a : a.add(side.scale(.38)).add(up.scale(-.28));
			for (int i = 1; i <= 24; i++) {
				double p = i / 24.0;
				double angle = turn + p * p * 9;
				double swell = radius * Math.min(1, p * 1.6);
				var point = a.lerp(b, Math.min(1, p * 1.47))
						.add(side.scale(swell * Math.cos(angle))).add(up.scale(swell * Math.sin(angle)))
						.add(0, -Math.cos(p * 6 + turn) * cue.height() * .35 * p, 0);
				line(out, last, point, .042, 0xE00018, alpha * .37);
				line(out, last, point, .017, cue.dark() ? 0x040306 : 0xFF7060, alpha);
				last = point;
			}
		}
	}

	private static void mantle(VertexConsumer out, CombatCue cue, Vec3 feet, double phase,
			double alpha, boolean reduced) {
		double radius = cue.width() * .69 + .19;
		for (int bolt = 0; bolt < (reduced ? 2 : 5); bolt++) {
			double base = phase + bolt * 2.39996;
			Vec3 last = feet.add(0, .1, 0);
			for (int i = 1; i <= 15; i++) {
				double p = i / 15.0;
				double angle = base + p * 4;
				double flicker = reduced ? .9 : .9 + .27 * Math.sin(i * 13.4 + phase * 5 + bolt);
				double r = radius * Math.sin(p * Math.PI) * flicker;
				Vec3 arc = feet.add(r * Math.cos(angle), p * cue.height() * 1.15, r * Math.sin(angle));
				line(out, last, arc, .034, cue.dark() ? 0x9D1318 : 0x3596FF, .48 * alpha);
				line(out, last, arc, .012, cue.dark() ? 0x020203 : 0xDFFAFF, alpha);
				last = arc;
			}
		}
	}

	static void line(VertexConsumer out, Vec3 a, Vec3 b, double width, int color, double alpha) {
		int opacity = Math.clamp((int) (alpha * 255), 0, 255);
		if (opacity == 0 || width == 0) return;
		// Hot path shared by spell filaments, wakes and orbit trails. Expand
		// directly into the vertex buffer instead of building four corner Vec3s.
		double nx = a.y * b.z - a.z * b.y;
		double ny = a.z * b.x - a.x * b.z;
		double nz = a.x * b.y - a.y * b.x;
		double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (length < 1e-4) {
			nx = 1; ny = 0; nz = 0;
		} else {
			width /= length;
		}
		double da = width * Math.min(1, a.lengthSqr());
		double db = width * Math.min(1, b.lengthSqr());
		int tint = (opacity << 24) | color;
		offset(out, a, nx, ny, nz, -da, tint);
		offset(out, a, nx, ny, nz, da, tint);
		offset(out, b, nx, ny, nz, db, tint);
		offset(out, b, nx, ny, nz, -db, tint);
	}

	private static void offset(VertexConsumer out, Vec3 p, double x, double y, double z, double scale, int tint) {
		out.addVertex((float) (p.x + x * scale), (float) (p.y + y * scale), (float) (p.z + z * scale)).setColor(tint);
	}

	static void quad(VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, double alpha) {
		int color = (Math.clamp((int) (alpha * 255), 0, 255) << 24) | rgb;
		vertex(out, a, color);
		vertex(out, b, color);
		vertex(out, c, color);
		vertex(out, d, color);
	}

	private static void vertex(VertexConsumer out, Vec3 v, int argb) {
		out.addVertex((float) v.x, (float) v.y, (float) v.z).setColor(argb);
	}
}
