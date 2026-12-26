package com.powers.client.fx;

import com.powers.fx.CastPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.network.MagicFxPackets.ShapeFxPayload;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/** Renders a tessellated force membrane with local compression, travelling waves and a short break animation. */
public final class ClientWardRenderer {
	private static final LinkedHashMap<Integer, Seal> ACTIVE = new LinkedHashMap<>();
	private static long clock;
	private static final class Seal {
		int damage, tint;
		long born = clock, refreshed = clock, struck = -100, broken = -100;
		Vec3 normal = Vec3.ZERO;
		Vec3 shards;
	}
	private record Frame(Vec3 center, int damage, int tint, Vec3 normal, double hitAge, double breakAge,
			double life, double opacity, boolean inside, boolean reduced, double cos, double sin) {}

	private ClientWardRenderer() {}

	/** Shares one world submission across all visible seals, even with many nearby players. */
	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientWardRenderer::render);
	}

	static void accept(Minecraft client, ShapeFxPayload p) {
		int id = (int) p.phase();
		if (client.level.getEntity(id) == null) return;
		Seal seal = ACTIVE.get(id);
		if (seal == null || seal.shards != null) {
			if (ACTIVE.size() >= 24) ACTIVE.pollLastEntry();
			seal = new Seal();
			if (client.player != null && id == client.player.getId()) ACTIVE.putFirst(id, seal);
			else ACTIVE.put(id, seal);
		}
		seal.damage = Math.clamp((int) p.height(), 0, 2);
		seal.tint = p.color();
		seal.refreshed = clock;
	}

	static void strike(Minecraft client, ShapeFxPayload p, boolean broken) {
		Seal best = null;
		double nearest = 2.25;
		for (var entry : ACTIVE.entrySet()) {
			var body = client.level.getEntity(entry.getKey());
			if (body == null || entry.getValue().shards != null) continue;
			double distance = body.distanceToSqr(p.x(), p.y() - 1, p.z());
			if (distance < nearest) {
				nearest = distance;
				best = entry.getValue();
			}
		}
		if (best == null) return;
		double radial = Math.cos(p.height());
		best.normal = new Vec3(Math.cos(p.phase()) * radial, Math.sin(p.height()), Math.sin(p.phase()) * radial);
		best.struck = clock;
		if (broken) {
			best.shards = new Vec3(p.x(), p.y(), p.z());
			best.broken = clock;
		}
	}

	static void reset() {
		ACTIVE.clear();
		clock = 0;
	}

	static void tick(Minecraft client) {
		if (client.level == null) reset();
		else if (!client.isPaused()) {
			clock++;
			ACTIVE.values().removeIf(seal -> seal.shards == null ? clock - seal.refreshed >= 60 : clock - seal.broken >= 10);
		}
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		var client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		double scale = Math.max(0.48, FxAccessibility.effectScale(client));
		boolean reduced = FxAccessibility.reducedMotion(client);
		var camera = context.levelState().cameraRenderState.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double time = clock + (double) partial;
		var frames = new ArrayList<Frame>(8);
		for (var entry : ACTIVE.entrySet()) {
			var body = client.level.getEntity(entry.getKey());
			Seal seal = entry.getValue();
			if (body == null || !body.isAlive() || body != client.player && body.isInvisibleTo(client.player)) continue;
			Vec3 point = (seal.shards == null ? body.getPosition(partial).add(0, 1, 0) : seal.shards).subtract(camera);
			double squared = point.lengthSqr();
			boolean inside = squared < 2.56;
			if (squared > 64 * 64) continue;
			double angle = reduced ? 0 : 0.011 * time + entry.getKey() * 0.13;
			double fade = seal.shards == null ? (60 - (time - seal.refreshed)) / 6 : 1 - (time - seal.broken) / 10;
			frames.add(new Frame(point, seal.damage, seal.tint, seal.normal, time - seal.struck,
					seal.shards == null ? -1 : time - seal.broken, time - seal.born,
					Math.clamp(fade, 0, 1) * scale, inside, reduced, Math.cos(angle), Math.sin(angle)));
		}
		if (frames.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> {
			for (Frame f : frames) draw(vertices, f);
		});
	}

	private static void draw(VertexConsumer out, Frame f) {
		double distance = f.center.length();
		boolean detail = distance < 14 && !f.inside;
		boolean dark = CastPalette.isDark(f.tint);
		boolean light = f.tint == CastPalette.LIGHT;
		double open = f.reduced ? 1 : Math.clamp(f.life / 7, 0, 1);
		double expansion = !f.reduced && f.breakAge >= 0 ? f.breakAge * 0.09 : 0;
		double baseRadius = 1.32 * (1 - 0.45 * Math.pow(1 - open, 3));
		double rimOffset = 1.32 / Math.max(distance, 1);
		boolean wave = !f.reduced && f.hitAge >= 0 && f.hitAge < 12;
		double front = wave ? Math.cos(f.hitAge * Math.PI / 12) : 0;
		int index = 0;
		for (var cell : WardLattice.CELLS) {
			int seed = index++ * 73 % 41;
			Vec3 n = cell.normal();
			double nx = n.x * f.cos - n.z * f.sin, nz = n.z * f.cos + n.x * f.sin;
			double facing = -(nx * f.center.x + n.y * f.center.y + nz * f.center.z) / Math.max(0.01, distance);
			double alignment = nx * f.normal.x + n.y * f.normal.y + nz * f.normal.z;
			double pulse = wave ? WardLattice.pulse(alignment, f.hitAge, front) : 0;
			double hit = f.hitAge < 8 ? Math.max(0, (alignment - 0.56) * 2.27) * (1 - f.hitAge / 8) : 0;
			double rim = 1 - Math.min(1, Math.abs(facing - rimOffset));
			double flash = dark || f.reduced ? 0 : Math.max(0, Math.cos(f.life * 0.09 - n.y * 4 + nx));
			double cube = flash * flash * flash;
			double glint = cube * cube;
			boolean key = cell.corners().size() == 5;
			boolean cracked = seed < f.damage * 10;
			double alpha = f.opacity * (f.inside ? WardLattice.interiorOpacity(hit + pulse)
					: facing < -0.15 ? 0.34 : 1);
			double radius = baseRadius + expansion * (1 + seed / 50.0)
					+ 0.055 * pulse - (f.reduced ? 0 : 0.11 * hit);
			double aperture = (cracked ? 0.84 : 0.955) * (1 - expansion * 0.65);
			double fall = expansion * expansion * (seed / 32.0);
			int hue = dark ? (cracked ? 0x888888 : key ? CastPalette.THORN : CastPalette.DARK)
					: light ? (cracked ? 0xFF8441 : key ? 0xFFFADE : CastPalette.LIGHT)
					: cracked ? 0xFFB878 : key ? 0x73F9FF : f.tint | 0x2080D0;
			double shine = Math.min(1, pulse + hit + (f.breakAge >= 0 ? 0.8 : 0));
			int edge = color(alpha * (81 + 101 * rim * rim + 70 * glint + 160 * shine),
					dark ? (shine > 0.4 ? 0xB0B0B0 : rim > .74 && !cracked ? 0x979797 : hue)
							: shine > 0.4 ? 0xF1FFFF : light ? hue : hue | 0x406040);
			int glass = color(alpha * ((dark ? 32 : 4) + 18 * rim * rim + 9 * glint + 72 * shine),
					dark ? CastPalette.INK : hue);
			int halo = color(alpha * (38 + 48 * rim * rim + 45 * glint + 84 * shine),
					dark && rim > .74 ? 0x525252 : hue);
			int gold = color(alpha * (175 + 80 * glint), dark ? 0x818181 : 0xFFF2BE);
			// Corruption grows upward across the facets, racing ahead where a blow lands.
			double growth = !dark || f.reduced ? 1 : Math.clamp(
					(f.life - 3 * (n.y + 1) - seed * 0.06) / 6 + shine, 0, 1);
			var corners = cell.corners();
			for (int i = 0; i < corners.size(); i++) {
				Vec3 a = corners.get(i), b = corners.get((i + 1) % corners.size());
				if (cracked && (i + seed) % 4 == 0) continue;
				if (!f.inside && (detail || facing >= 0)) {
					strip(out, f, n, a, b, radius, fall, 0, aperture, glass, glass);
					if (detail) strip(out, f, n, a, b, radius, fall, aperture * 0.62, aperture, hue & 0xffffff, halo);
				}
				strip(out, f, n, a, b, radius, fall, aperture - (dark && rim > .74 ? .075 : detail ? 0.036 + shine * 0.055 : 0.05), aperture, edge, edge);
				if (detail && dark && growth > 0 && (i + seed) % 3 == 0) {
					// Taper from the keystone to the rim, then fork along the neighbouring facet.
					Vec3 fork = cell.spokes().get(i);
					strip(out, f, n, a, fork, radius, fall, 0, growth * aperture, gold, edge);
					if (growth > 0.48) {
						strip(out, f, n, fork, b, radius, fall, 0.48 * aperture, (0.48 + 0.3 * (growth - 0.48)) * aperture,
								edge, CastPalette.DARK);
					}
				}
				if (detail && (key || shine > 0.18)) {
					strip(out, f, n, a, b, radius, fall, aperture * 0.77, aperture * 0.81, edge, edge);
					if (key) {
						strip(out, f, n, a, b, radius, fall, 0.10, 0.17, gold, gold);
						strip(out, f, n, a, cell.spokes().get(i), radius, fall, 0.22, 0.58, gold, edge);
						strip(out, f, n, a, cell.spokes().get(i), radius, fall, 0.68, 0.89, gold, gold);
					}
				}
			}
		}
	}

	private static int color(double alpha, int rgb) {
		return Math.clamp((int) alpha, 0, 255) << 24 | (rgb & 0xffffff);
	}

	private static void strip(VertexConsumer out, Frame f, Vec3 n, Vec3 a, Vec3 b,
			double radius, double fall, double inner, double outer, int innerColor, int outerColor) {
		for (int i = 0; i < 4; i++) {
			Vec3 v = (i < 2) != f.inside ? a : b;
			double t = i == 1 || i == 2 ? outer : inner;
			double x = n.x + (v.x - n.x) * t, y = n.y + (v.y - n.y) * t, z = n.z + (v.z - n.z) * t;
			out.addVertex((float) (f.center.x + radius * (x * f.cos - z * f.sin)),
					(float) (f.center.y + radius * y - fall), (float) (f.center.z + radius * (x * f.sin + z * f.cos))).setColor(i == 1 || i == 2 ? outerColor : innerColor);
		}
	}
}
