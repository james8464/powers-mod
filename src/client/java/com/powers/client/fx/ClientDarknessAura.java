package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.client.fx.particle.ArcaneParticle;
import com.powers.network.MagicFxPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

/** Consume a server grant gradually, sampling the tracked body's current pose. */
public final class ClientDarknessAura {
	private static final Map<Integer, Mist> ACTIVE = new HashMap<>();
	private static final int MAX_SUBJECTS = 128;

	private ClientDarknessAura() {}

	static void accept(Minecraft client, MagicFxPackets.ShapeFxPayload packet) {
		int id = (int) packet.phase();
		if (client.level == null || packet.phase() != id
				|| !(client.level.getEntity(id) instanceof LivingEntity subject)) return;
		if (ACTIVE.size() >= MAX_SUBJECTS && !ACTIVE.containsKey(id)) return;
		int samples = (int) Math.round(Math.min(10, packet.count()) * FxAccessibility.effectScale(client));
		if (samples == 0) return;
		ACTIVE.put(id, new Mist(subject, samples));
	}

	public static void tick(Minecraft client) {
		if (ACTIVE.isEmpty() || client.isPaused()) return;
		var iterator = ACTIVE.values().iterator();
		while (iterator.hasNext()) {
			Mist mist = iterator.next();
			LivingEntity body = mist.body;
			if (client.level == null || client.player == null || body.level() != client.level
					|| !body.isAlive() || body.isInvisible() || body.isSpectator()
					|| body.distanceToSqr(client.player) > 32 * 32 || mist.age >= 20) {
				iterator.remove();
				continue;
			}
			int age = mist.age++;
			if (age * mist.samples / 20 == (age + 1) * mist.samples / 20) continue;
			double time = body.tickCount;
			double angle = body.getId() * 2.4 + time * 0.018 + (age % 4 < 2 ? 0 : Math.PI);
			double radius = Math.min(1.4, body.getBbWidth() * 0.66);
			double height = body.getBbHeight() * (0.31 + 0.21 * Math.sin(time * 0.065 + body.getId()));
			var particle = client.particleEngine.createParticle(PowersParticles.MOTE,
					body.getX() + radius * Math.cos(angle), body.getY() + height,
					body.getZ() + radius * Math.sin(angle), 0, 0.012, 0);
			if (particle instanceof ArcaneParticle mote) mote.darkMist();
		}
	}

	private static final class Mist {
		final LivingEntity body;
		final int samples;
		int age;

		Mist(LivingEntity body, int samples) {
			this.body = body;
			this.samples = samples;
		}
	}
}
