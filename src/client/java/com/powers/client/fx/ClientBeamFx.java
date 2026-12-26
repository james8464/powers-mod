package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.fx.BeamFxStyle;
import com.powers.fx.CastPalette;
import com.powers.network.MagicFxPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

/** Expands one semantic beam packet into an bounded beam with a pinned endpoint locally. */
public final class ClientBeamFx {
	private ClientBeamFx() {
	}

	public static void handle(MagicFxPackets.BeamFxPayload payload) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return;
		Vec3 from = new Vec3(payload.fromX(), payload.fromY(), payload.fromZ());
		Vec3 to = new Vec3(payload.toX(), payload.toY(), payload.toZ());
		if (payload.style() == BeamFxStyle.HEAT_VISION) {
			ClientHeatVision.accept(client, payload, from, to);
			return;
		}
		Vec3 delta = to.subtract(from);
		ParticleOptions particle = particle(payload.style(), payload.color());
		int count = Math.max(1, (int) Math.round(payload.count() * FxAccessibility.effectScale(client)));
		// Replace most of the core samples, retaining the exact impact and a sparse wake.
		if (ClientBeamRenderer.accept(client, payload, from, to)) count = Math.max(1, count / 4);
		double length = delta.length();
		boolean reduced = FxAccessibility.reducedMotion(client) || length < 0.25;
		Vec3 axis = delta.normalize();
		Vec3 side = axis.cross(Math.abs(axis.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
		Vec3 up = side.cross(axis);
		double phase = (client.level.getGameTime() % 40) * Math.PI / 10;
		for (int index = 1; index <= count; index++) {
			Vec3 point = from.add(delta.scale(index / (double) count));
			double radius = SpellMotion.radius(payload.style(), index, count, length, reduced);
			double vx = 0, vy = 0, vz = 0;
			if (radius > 0) {
				double angle = SpellMotion.angle(payload.style(), index, count, phase);
				double a = Math.cos(angle) * radius;
				double b = Math.sin(angle) * radius;
				double x = side.x * a + up.x * b;
				double y = side.y * a + up.y * b;
				double z = side.z * a + up.z * b;
				point = point.add(x, y, z);
				double drift = switch (payload.style()) {
					case ECLIPSE, PORTAL -> -0.08;
					case ELECTRIC, SPARK, FRACTURE -> 0.16;
					default -> 0.04;
				};
				vx = x * drift;
				vy = y * drift + (payload.style() == BeamFxStyle.FLAME ? 0.024 : 0);
				vz = z * drift;
			}
			if (payload.overrideDistanceLimiter()) {
				client.level.addAlwaysVisibleParticle(particle, true,
						point.x, point.y, point.z, vx, vy, vz);
			} else {
				client.level.addParticle(particle, point.x, point.y, point.z, vx, vy, vz);
			}
		}
	}

	private static ParticleOptions particle(BeamFxStyle style, int color) {
		return switch (style) {
			case MOTE -> PowersParticles.MOTE;
			case RIBBON -> PowersParticles.RIBBON;
			case SPARK -> PowersParticles.SPARK;
			case FRACTURE -> PowersParticles.FRACTURE;
			case ECLIPSE -> PowersParticles.ECLIPSE;
			case GLYPH -> PowersParticles.GLYPH;
			case SHARD -> PowersParticles.SHARD;
			case ROOT -> PowersParticles.ROOT;
			case ELECTRIC -> ParticleTypes.ELECTRIC_SPARK;
			case FLAME -> ParticleTypes.FLAME;
			case SOUL -> PowersParticles.SHARD;
			case END_ROD -> PowersParticles.MOTE;
			case ENCHANT -> ParticleTypes.ENCHANT;
			case CLOUD -> PowersParticles.FRACTURE;
			case PORTAL -> PowersParticles.ECLIPSE;
			case COLORED, HEAT_VISION -> new DustParticleOptions(BeamPath.kind(style, color) == BeamPath.Kind.SHADOW
					? CastPalette.INK : color & 0xFFFFFF, 1.0F);
		};
	}
}
