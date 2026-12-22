package com.powers.client.fx;

import com.powers.PowersParticles;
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
}
