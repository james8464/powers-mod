package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.fx.AstralSign;
import com.powers.fx.CastPalette;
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

/** Grounded rituals and a spell-specific chart that writes itself above the ritual. */
public final class ClientAstralRenderer {
	private static final int LIMIT = 12;
	private static final int LOCAL_RANGE = 48;
	private static final List<Bloom> ACTIVE = new ArrayList<>(LIMIT);

	record Bloom(AstralSign sign, ShapeFxPayload shape, ResourceKey<Level> dimension, Vec3 center,
			long start, long until, double heading) {
		boolean channel() { return shape.height() < 0; }
		boolean expired(long now) { return now < start || now >= until; }
	}

	private ClientAstralRenderer() {}

	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientAstralRenderer::render);
	}

	static void reset() {
		ACTIVE.clear();
	}

	static void tick(Minecraft client) {
		if (client.level == null) reset();
		else if (!ACTIVE.isEmpty()) {
			var dimension = client.level.dimension();
			long now = client.level.getGameTime();
			ACTIVE.removeIf(b -> !b.dimension.equals(dimension) || b.expired(now));
		}
	}

	static void accept(Minecraft client, ShapeFxPayload p) {
		if (client.level == null || FxAccessibility.effectScale(client) <= 0) return;
		var sign = AstralSign.decode(p.phase());
		if (sign == null) return;
		Vec3 center = new Vec3(p.x(), p.y(), p.z());
		double range = viewRange(sign);
		if (!(center.distanceToSqr(client.gameRenderer.mainCamera().position()) <= range * range)) return;
		double heading = client.player == null ? 0 : Math.toRadians(client.player.getYRot());
		add(ACTIVE, p, center, client.level.dimension(), client.level.getGameTime(), heading);
	}

	static void add(List<Bloom> active, ShapeFxPayload p, Vec3 center, ResourceKey<Level> dimension, long now, double heading) {
		AstralSign sign = AstralSign.decode(p.phase());
		if (sign == null || !(p.radius() >= 1 && p.radius() <= 5) || Math.abs(p.height()) > 4) return;
		boolean channel = p.height() < 0;
		long start = now;
		for (int i = 0; i < active.size(); i++) {
			Bloom old = active.get(i);
			if (old.shape.phase() != p.phase() || !old.dimension.equals(dimension)
					|| old.center.distanceToSqr(center) > 0.36 || !old.channel()) continue;
			// A refresh extends the lifetime without restarting the choreography.
			if (channel && !old.expired(now)) {
				start = old.start;
				heading = old.heading;
			}
			active.remove(i);
			break;
		}
		if (active.size() == LIMIT) active.removeFirst();
		int ticks = channel ? 11 : RitualSky.hasCanopy(sign) ? 90 : localLifetime(sign);
		active.add(new Bloom(sign, p, dimension, center, start, now + ticks, heading));
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty() && !ClientCelestialRuinFx.hasSky()) return;
		var client = Minecraft.getInstance();
		if (client.level == null) return;
		var camera = context.levelState().cameraRenderState.pos;
		var world = client.level.dimension();
		double time = client.level.getGameTime() + (double) client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client);
		var snapshot = List.copyOf(ACTIVE);
		// Only one sky can dominate a frame. Keep every nearby caster's local tell.
		var ruin = ClientCelestialRuinFx.sky(world, camera, time);
		var sky = ruin != null ? ruin : RitualSky.nearest(snapshot, world, camera, time);
		if (sky != null && sky.stage() == RitualSky.Stage.WARNING && !reduced && scale * sky.opacity() > 0.68) {
			context.submitNodeCollector().submitCustomGeometry(new PoseStack(), EclipseDisc.SOLID,
					(ignored, out) -> new RitualSkyMesh(out, sky, scale, false).occult());
		}
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (ignored, out) -> {
			if (sky != null) sky.draw(out, scale, reduced);
			for (Bloom bloom : snapshot) {
				if (!world.equals(bloom.dimension) || bloom.expired((long) time)) continue;
				Vec3 origin = bloom.center.subtract(camera);
				if (origin.lengthSqr() > LOCAL_RANGE * LOCAL_RANGE || !bloom.channel() && time - bloom.start >= localLifetime(bloom.sign)) continue;
				draw(out, bloom, origin, time, scale, reduced);
			}
		});
	}

	static double viewRange(AstralSign sign) {
		return RitualSky.hasCanopy(sign) ? sign.viewRange() : LOCAL_RANGE;
	}

	private static int localLifetime(AstralSign sign) {
		return sign.skyVisible() ? 52 : 34;
	}

	static void draw(VertexConsumer out, Bloom bloom, Vec3 origin, double time, double scale, boolean reduced) {
		double age = time - bloom.start;
		boolean dark = bloom.shape.phase() < 0;
		boolean channel = bloom.channel();
		double fade = scale * Math.min(1, Math.min(age / 3, channel ? (bloom.until - time) / 5 : (localLifetime(bloom.sign) - age) / 13));
		double t = reduced ? 0 : age;
		double spin = t * (dark ? -1 : 1) * (channel ? 0.065 : 0.113);
		double beat = 0;
		if (!reduced) {
			// A double heartbeat, a compass settling north and a falling dimensional lock.
			switch (bloom.sign) {
				case PULSE -> {
					double phase = t % 17;
					beat = Math.max(0, 1 - Math.abs(phase - 4) / 3) + .59 * Math.max(0, 1 - Math.abs(phase - 10) / 3);
				}
				case COMPASS -> {
					if (!channel) spin = -Math.PI / 2 + (dark ? -1 : 1) * 2.8 * Math.exp(-t * .15) * Math.cos(t * .39);
				}
				case ANCHOR -> {
					if (!channel) spin *= 1 - RitualSky.smooth(t / 12);
				}
			}
		}
		double growth = reduced ? 1 : 1 - Math.pow(Math.max(0, 1 - age / 11), 3);
		double size = bloom.shape.radius() * (0.36 + 0.64 * growth);
		double horizontal = Math.hypot(origin.x, origin.z);
		boolean near = horizontal < 1.25;
		boolean detailed = !reduced && origin.lengthSqr() < 28 * 28 && bloom.shape.count() >= 8;
		int rim = alpha(dark ? CastPalette.THORN : bloom.shape.color(), fade * 0.86);
		int core = alpha(dark ? 0x969696 : 0xFFFCEC, fade);
		int veil = alpha(dark ? CastPalette.INK : bloom.shape.color(), fade * (dark ? 0.83 : 0.42));
		if (bloom.sign == AstralSign.ORBIT) {
			int lip = dark ? alpha(0x929797, fade * .83) : rim;
			int spark = dark ? alpha(0xE3E4E3, fade) : core;
			orbit(out, origin, t, size, dark, channel, detailed, lip, spark, veil);
			if (channel) horizon(out, origin, size, fade, dark, detailed, spark);
			return;
		}
		double rise = channel ? 0.10 * Math.sin(t * 0.15) : 0.68 * growth;
		double base = origin.y + 0.86 + rise;
		if (bloom.sign.skyVisible()) {
			new RitualForeground(out, origin, rim, core, veil, size, t, channel, dark, detailed, reduced).draw(bloom.sign);
		} else for (int wing = 0; wing < (detailed ? 3 : 2); wing++) {
			double a = wing * Math.TAU / 3 + spin;
			double tilt = (0.28 + 0.1 * wing) * Math.min(2, size);
			double offset = 0;
			if (!reduced && !channel && bloom.sign == AstralSign.ANCHOR) {
				double drop = RitualSky.smooth((t - 3 * wing) / 8);
				offset = (1 - drop) * 1.8 - drop * (1.29 - .22 * wing);
				tilt *= 1 - drop;
			}
			double radius = size * (1 - 0.12 * wing + .17 * beat);
			int steps = detailed ? 28 : 16;
			double x = 0, y = 0, z = 0, width = 0;
			for (int i = 0; i <= steps; i++) {
				double f = i / (double) steps;
				double angle = a + f * 3.55;
				double depth = radius * (0.73 + 0.27 * f);
				double nx = origin.x + depth * Math.cos(angle);
				double nz = origin.z + depth * Math.sin(angle);
				double ny = base + offset + tilt * Math.sin(angle - wing * 2.1 + spin * 0.4);
				double w = Math.sin(Math.PI * f) * (0.10 + 0.085 * f + .11 * beat);
				if (dark) w *= 1 + 0.39 * Math.sin(29 * f - 0.41 * t);
				if (i > 0) {
					point(out, x, y, z, rim);
					point(out, nx, ny, nz, rim);
					point(out, nx, ny - w, nz, veil);
					point(out, x, y - width, z, veil);
					if (detailed && i % 8 == 0) {
						double r = i == steps ? 0.085 : 0.043;
						star(out, nx, ny, nz, Math.sin(angle), -Math.cos(angle), r, core, rim);
					}
					if (detailed && dark && i % 3 == 0) {
						// Veins peel inward, branching away from the orbit.
						double tipX = nx + (origin.x - nx) * 0.17, tipZ = nz + (origin.z - nz) * 0.17;
						point(out, nx, ny, nz, rim);
						point(out, tipX, ny - w * 2.6, tipZ, veil);
						point(out, tipX, ny - w * 2.6, tipZ, veil);
						point(out, nx, ny - w * 0.58, nz, veil);
					}
				}
				x = nx;
				y = ny;
				z = nz;
				width = w;
			}
		}
		// A caster standing inside the orbit sees a smaller chart on its far edge.
		// Anchor to the initial bearing so the player can turn away freely.
		if (near) {
			double distance = Math.max(1.8, size);
			origin = origin.add(-Math.sin(bloom.heading) * distance, 0, Math.cos(bloom.heading) * distance);
			horizontal = Math.hypot(origin.x, origin.z);
		}
		AstralChart chart = AstralChart.of(bloom.sign);
		double dx = -origin.z / horizontal, dz = origin.x / horizontal;
		double span = near ? Math.min(0.41, size * 0.2) : Math.min(1.5, size * 0.41);
		double cy = origin.y + (near ? 2.18 + rise * 0.24 : Math.abs(bloom.shape.height()) - 0.3 + rise);
		double traced = (chart.stars() - 1) * (reduced ? 1 : Math.min(1, age / 12));
		for (int i = 0; i < chart.stars() && i <= traced; i++) {
			double u = span * chart.x(i), v = span * chart.y(i);
			double x = origin.x + u * dx, y = cy + v, z = origin.z + u * dz;
			double r = 0.049 + 0.012 * Math.sin(t * 0.31 + i) + (i == 0 ? 0.045 : 0);
			star(out, x, y, z, dx, dz, near ? r * 0.52 : r, core, rim);
			if (i + 1 == chart.stars()) continue;
			double du = span * chart.x(i + 1) - u, dv = span * chart.y(i + 1) - v;
			double width = 0.012 / Math.max(0.01, Math.hypot(du, dv));
			double sx = -dv * width, sy = du * width, f = Math.min(1, traced - i);
			point(out, x + sx * dx, y + sy, z + sx * dz, rim);
			point(out, x - sx * dx, y - sy, z - sx * dz, core);
			point(out, x + (du * f - sx) * dx, y + dv * f - sy, z + (du * f - sx) * dz, rim);
			point(out, x + (du * f + sx) * dx, y + dv * f + sy, z + (du * f + sx) * dz, rim);
		}
	}

	private static void star(VertexConsumer out, double x, double y, double z, double dx, double dz,
			double r, int core, int halo) {
		for (int i = 0; i < 2; i++) {
			double w = r * (i == 0 ? 1.35 : 0.36), h = r * (i == 0 ? 0.34 : 2.15);
			point(out, x + dx * w, y, z + dz * w, halo);
			point(out, x, y + h, z, core);
			point(out, x - dx * w, y, z - dz * w, halo);
			point(out, x, y - h, z, core);
		}
	}

	// Counter-tilted bands collapse to the gravity centre. The release unwinds them into a shock front.
	private static void orbit(VertexConsumer out, Vec3 o, double t, double size, boolean dark,
			boolean channel, boolean detailed, int rim, int core, int veil) {
		int steps = detailed ? 28 : 16;
		int bands = detailed ? 4 : 3;
		double spin = t * (dark ? -.14 : .14);
		for (int arm = 0; arm < bands; arm++) {
			double x = 0, y = 0, z = 0;
			double tilt = (arm % 2 == 0 ? 1 : -1) * (channel ? .36 : .17);
			for (int i = 0; i <= steps; i++) {
				double u = (double) i / steps;
				double a = Math.TAU * (u * 1.22 + (double) arm / bands) + spin;
				double r = channel ? size * (1.55 - 1.46 * u) : size * (.18 + u * .94 + t * .045);
				double px = o.x + r * Math.cos(a), pz = o.z + r * Math.sin(a);
				double py = o.y + r * tilt * Math.sin(a + arm * 1.5 + spin * .45);
				double width = .025 + .105 * Math.sin(Math.PI * u);
				if (i > 0) {
					point(out, x, y, z, rim);
					point(out, px, py, pz, i % 5 == 0 ? core : rim);
					point(out, px, py - width, pz, veil);
					point(out, x, y - width, z, veil);
					if (i % 8 == 4) star(out, px, py, pz, Math.sin(a), -Math.cos(a), .072, core, rim);
				}
				x = px;
				y = py;
				z = pz;
			}
		}
		star(out, o.x, o.y, o.z, Math.cos(spin), Math.sin(spin), .23, core, rim);
		star(out, o.x, o.y, o.z, -Math.sin(spin), Math.cos(spin), .19, core, veil);
	}

	// A camera-facing accretion rim remains legible at midnight and from directly above the well.
	private static void horizon(VertexConsumer out, Vec3 o, double size, double fade,
			boolean dark, boolean detailed, int spark) {
		double distance = o.length();
		if (distance < 1) return;
		double h = Math.hypot(o.x, o.z);
		double x = h < 1e-6 ? 1 : o.z / h;
		double z = h < 1e-6 ? 0 : -o.x / h;
		double u = z * o.y / distance, v = -h / distance, w = -x * o.y / distance;
		double radius = size * .22;
		int ink = alpha(dark ? 0x010104 : 0x042632, fade);
		int edge = alpha(dark ? 0x202123 : 0x10C6DA, fade);
		int glow = dark ? 0xAAAAAA : 0x65FFFF;
		int steps = detailed ? 16 : 10;
		double a = x * radius, b = 0, c = z * radius;
		for (int i = 1; i <= steps; i++) {
			double theta = Math.TAU * i / steps;
			double cos = radius * Math.cos(theta), sin = radius * Math.sin(theta);
			double ax = x * cos + u * sin, ay = v * sin, az = z * cos + w * sin;
			point(out, o.x, o.y, o.z, ink);
			point(out, o.x + a, o.y + b, o.z + c, edge);
			point(out, o.x + ax, o.y + ay, o.z + az, edge);
			point(out, o.x, o.y, o.z, ink);
			for (int ring = 0; ring < 2; ring++) {
				double inner = ring == 0 ? .96 : 1.08;
				double outer = ring == 0 ? 1.08 : 1.76;
				int tip = ring == 0 ? spark : glow;
				point(out, o.x + a * inner, o.y + b * inner, o.z + c * inner, spark);
				point(out, o.x + ax * inner, o.y + ay * inner, o.z + az * inner, spark);
				point(out, o.x + ax * outer, o.y + ay * outer, o.z + az * outer, tip);
				point(out, o.x + a * outer, o.y + b * outer, o.z + c * outer, tip);
			}
			a = ax;
			b = ay;
			c = az;
		}
	}

	private static int alpha(int color, double opacity) {
		return color | (int) (255 * Math.clamp(opacity, 0, 1)) << 24;
	}

	private static void point(VertexConsumer out, double x, double y, double z, int color) {
		out.addVertex((float) x, (float) y, (float) z).setColor(color);
	}
}
