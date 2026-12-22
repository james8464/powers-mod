package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.client.fx.particle.ArcaneParticle;
import com.powers.fx.ShapeFxKind;
import com.powers.network.MagicFxPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;

/** Expands one bounded semantic ring, rune, or spiral entirely on the client. */
public final class ClientShapeFx {
	private ClientShapeFx() {
	}

	public static void handle(MagicFxPackets.ShapeFxPayload payload) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return;
		DustParticleOptions dust = new DustParticleOptions(payload.color(), 1.0F);
		int count = Math.max(1, (int) Math.round(payload.count() * FxAccessibility.effectScale(client)));
		boolean reduced = FxAccessibility.reducedMotion(client);
		if (payload.kind() == ShapeFxKind.DEPARTURE || payload.kind() == ShapeFxKind.ARRIVAL) {
			crossing(client, payload, count, reduced);
			return;
		}
		if (payload.kind() == ShapeFxKind.WARD || payload.kind() == ShapeFxKind.WARD_HIT
				|| payload.kind() == ShapeFxKind.WARD_BREAK) {
			ward(client, payload, count, reduced);
			return;
		}
		for (int index = 0; index < count; index++) {
			double progress = index / (double) count;
			double angle = payload.phase() + progress * Math.PI * 2;
			double radius = payload.radius();
			double y = 0;
			double drift = 0;
			ParticleOptions particle = dust;
			switch (payload.kind()) {
				case RING -> {
					if (!reduced && count >= 12 && index % 4 == 0) {
						particle = PowersParticles.SPARK;
						drift = 0.045;
					}
				}
				case RUNE -> {
					// A continuous seal around a six-pointed inner rosette.
					if (index % 2 == 1 && count >= 12) {
						radius *= 0.63 + 0.23 * Math.cos(6 * (angle - payload.phase()));
						particle = index % 4 == 1 ? PowersParticles.GLYPH : dust;
						y = 0.08;
						if (!reduced) drift = -0.013;
					}
				}
				case SPIRAL -> {
					double climb = index / (double) Math.max(1, count - 1);
					angle = payload.phase() + climb * Math.PI * 4;
					y = climb * payload.height();
					if (!reduced && count >= 12 && index % 2 == 1) {
						angle += Math.PI;
						particle = PowersParticles.RIBBON;
						drift = 0.018;
					}
				}
			}
			double cos = Math.cos(angle), sin = Math.sin(angle);
			double x = payload.x() + cos * radius;
			double z = payload.z() + sin * radius;
			double rise = drift == 0 ? 0 : 0.018;
			if (payload.overrideDistanceLimiter()) {
				client.level.addAlwaysVisibleParticle(particle, true, x, payload.y() + y, z,
						cos * drift, rise, sin * drift);
			} else {
				client.level.addParticle(particle, x, payload.y() + y, z, cos * drift, rise, sin * drift);
			}
		}
	}

	/** Reuse each sample's height and handedness at both ends of the crossing. */
	private static void crossing(Minecraft client, MagicFxPackets.ShapeFxPayload p, int count, boolean reduced) {
		boolean arriving = p.kind() == ShapeFxKind.ARRIVAL;
		double cs = Math.cos(p.phase()), sn = Math.sin(p.phase());
		double scale = Math.min(1.5, p.height() / 1.8);
		for (int i = 0; i < count; i++) {
			double h = (i + 0.5) / count;
			double side = i % 2 == 0 ? 1 : -1;
			double width = h > 0.77 ? 0.22 : h > 0.43 ? (i % 4 < 2 ? 0.34 : 0.16) : 0.13;
			double x = side * width * cs * scale, z = side * width * sn * scale;
			double angle = h * Math.PI * 3 + p.phase() + (side < 0 ? Math.PI : 0);
			double dx = Math.cos(angle) * p.radius() * scale - x;
			double dz = Math.sin(angle) * p.radius() * scale - z;
			double dy = (h - 0.5) * 0.46 * scale;
			double start = arriving && !reduced ? 1 : 0;
			double speed = reduced ? 0 : arriving ? -0.102 : 0.072;
			client.level.addParticle(i % 6 == 0 ? PowersParticles.GLYPH : PowersParticles.MOTE,
					p.x() + x + start * dx, p.y() + h * p.height() + start * dy, p.z() + z + start * dz,
					dx * speed, dy * speed, dz * speed);
		}
	}

	/** Expand one shield packet locally. The two impact circles lie on the curved shell. */
	private static void ward(Minecraft client, MagicFxPackets.ShapeFxPayload p, int count, boolean reduced) {
		boolean idle = p.kind() == ShapeFxKind.WARD;
		boolean broken = p.kind() == ShapeFxKind.WARD_BREAK;
		int fracture = idle ? Math.clamp((int) p.height(), 0, 2) : 0;
		// Preserve the caster tint without losing the outline in darkness.
		int tint = p.color() | 0x7090C0;
		if (idle) ClientWardRenderer.accept(client, p);
		if (broken) ClientWardRenderer.shatter(client, p);
		double yaw = idle ? (reduced ? 0 : client.level.getGameTime() * 0.04) : p.phase();
		double cy = Math.cos(yaw), sy = Math.sin(yaw);
		double cp = Math.cos(p.height()), sp = Math.sin(p.height());
		for (int i = 0; i < count; i++) {
			double x, y, z, vx = 0, vy = 0, vz = 0;
			ParticleOptions particle = PowersParticles.MOTE;
			int rgb = tint;
			if (idle) {
				int strands = 3 - fracture;
				int strand = i % strands;
				int samples = (count + strands - 1 - strand) / strands;
				double t = (i / strands) * 2 * Math.PI / samples;
				double longitude = yaw + strand * Math.PI * 2 / 3;
				double tilt = strand == 0 ? 0.22 : 0.89;
				double u = Math.cos(t), v = Math.sin(t) * Math.cos(tilt);
				x = Math.cos(longitude) * u - Math.sin(longitude) * v;
				y = Math.sin(t) * Math.sin(tilt);
				z = Math.sin(longitude) * u + Math.cos(longitude) * v;
				if (fracture > 0 && Math.cos(3 * t) > 0.92) continue;
				if (i / strands == 2 || i / strands == samples / 2 + 2) particle = PowersParticles.GLYPH;
				else if (strand == 0) rgb = 0xF0FFFF;
			} else {
				// A bright central star and an expanding rim, or pieces peeling off the globe.
				double t = i * 2.399963229728653;
				double depth = broken ? 1 - (2.0 * i + 1) / count : i % 3 == 0 ? 0.974 : 0.885;
				double span = Math.sqrt(1 - depth * depth);
				double u = Math.cos(t) * span, v = Math.sin(t) * span;
				x = cy * (depth * cp - v * sp) - sy * u;
				y = depth * sp + v * cp;
				z = sy * (depth * cp - v * sp) + cy * u;
				if (i % 3 == 0) rgb = 0xF0FFFF;
				if (!reduced && (broken || i % 3 == 1)) {
					particle = broken ? PowersParticles.RIBBON : PowersParticles.SPARK;
					double speed = broken ? 0.065 + 0.012 * (i % 5) : 0.09;
					vx = speed * (broken ? x : x - depth * cy * cp);
					vy = speed * (broken ? y : y - depth * sp);
					vz = speed * (broken ? z : z - depth * sy * cp);
				}
			}
			// Full-bright motes keep the outline visible at night and between updates.
			double px = p.x() + p.radius() * x, py = p.y() + p.radius() * y, pz = p.z() + p.radius() * z;
			if (particle == PowersParticles.MOTE || particle == PowersParticles.GLYPH) {
				var dot = client.particleEngine.createParticle(particle, px, py, pz, 0, 0, 0);
				if (dot instanceof ArcaneParticle sample) {
					sample.wardSample(p.x(), p.z(), rgb, idle, particle == PowersParticles.GLYPH);
				}
			} else {
				client.level.addParticle(particle, px, py, pz, vx, vy, vz);
			}
		}
	}
}
