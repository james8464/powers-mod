package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.fx.CastPalette;
import com.powers.fx.FxGeometry;
import com.powers.magic.fx.FxChoreography;
import com.powers.magic.fx.FxFrame;
import com.powers.magic.fx.FxMotif;
import com.powers.magic.fx.FxOrientation;
import com.powers.network.MagicFxPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** Expands compact server cues into deterministic, distance-bounded local choreography. */
public final class ClientMagicFx {
	private static final int MAX_RECENT_EVENTS = 256;
	private static final int MAX_PENDING_EVENTS = 32;
	private static final Set<Long> RECENT_EVENTS = new LinkedHashSet<>();
	private static final List<PendingFx> PENDING = new ArrayList<>();
	private static final ThreadLocal<FxGeometry.TransformBuffer> TRANSFORM_BUFFER =
			ThreadLocal.withInitial(FxGeometry.TransformBuffer::new);

	private ClientMagicFx() {
	}

	public static void handle(MagicFxPackets.MagicFxPayload payload) {
		Minecraft client = Minecraft.getInstance();
		if (com.powers.realm.FerrymanLamp.DIAL.equals(payload.motif())) {
			LampDial.read(client,payload);
			return;
		}
		if (client.level == null || !remember(payload.eventId())
				|| PENDING.size() >= MAX_PENDING_EVENTS) return;
		ClientImpactFront.accept(payload, client);
		PENDING.add(new PendingFx(payload, client.level.dimension(), 0));
	}

	/** Advances the event-specific readable beats without blocking client threads. */
	public static void tick() {
		Minecraft client = Minecraft.getInstance();
		LampDial.tick(client);
		ClientImpactFront.tick(client);
		ClientWardRenderer.tick(client);
		ClientSigilRenderer.tick(client);
		ClientAstralRenderer.tick(client);
		if (client.level == null || client.player == null) {
			PENDING.clear();
			return;
		}
		if (PENDING.isEmpty()) return;
		boolean reducedMotion = FxAccessibility.reducedMotion(client);
		for (Iterator<PendingFx> iterator = PENDING.iterator(); iterator.hasNext();) {
			PendingFx pending = iterator.next();
			if (!pending.dimension().equals(client.level.dimension())) {
				iterator.remove();
				continue;
			}
			FxChoreography.frame(pending.payload().kind(), pending.age(),
					pending.payload().genericBeatCount(), reducedMotion)
					.ifPresent(frame -> spawn(client, pending.payload(), frame, reducedMotion));
			if (FxChoreography.finished(pending.payload().kind(), pending.age(),
					pending.payload().genericBeatCount())) iterator.remove();
			else pending.advance();
		}
	}

	private static void spawn(Minecraft client, MagicFxPackets.MagicFxPayload payload,
			FxFrame frame, boolean reducedMotion) {
		Vec3 origin = new Vec3(payload.x(), payload.y(), payload.z());
		double distance = client.player.position().distanceTo(origin);
		double scale = FxAccessibility.effectScale(client) * frame.budgetScale();
		int budget = FxGeometry.budget(distance, payload.intensity(), scale);
		FxMotif requested = frame.motifOverride().orElseGet(() -> FxMotif.fromCue(payload.motif()));
		FxMotif motif = FxGeometry.accessibleMotif(requested, reducedMotion);
		if (budget == 0) return;
		// RING already lives in the XZ plane. GROUND rotates vertical glyphs
		// onto the floor and would stand a native ring on its edge.
		var orientation = motif == FxMotif.RING ? FxOrientation.NATIVE : frame.orientation().resolve(motif);
		var ring = motif == FxMotif.RING ? RingSurface.near(client.level, origin) : null;
		Vec3 viewer = client.player.position();
		double billboardAngle = Math.atan2(-(viewer.x - origin.x), viewer.z - origin.z);
		var points = FxGeometry.points(motif, payload.glyphSeed(), payload.intensity(), budget);
		SimpleParticleType sprite = CastPalette.isDark(payload.primaryColor())
				? PowersParticles.ECLIPSE : particleFor(motif);
		FxGeometry.TransformBuffer transformed = TRANSFORM_BUFFER.get()
				.configure(frame.geometryScale(), orientation, billboardAngle);
		var flow = SpellMotion.flow(frame.beat(), motif, reducedMotion);
		var primary = new DustParticleOptions(payload.primaryColor() & 0xFFFFFF, 1.05F);
		var secondary = new DustParticleOptions(payload.secondaryColor() & 0xFFFFFF, 0.78F);
		// A closed ring's final point is identical to its first.
		int count = motif == FxMotif.RING ? Math.max(1, points.size() - 1) : points.size();
		for (int index = 0; index < count; index++) {
			transformed.apply(points.get(index));
			int seed = Integer.rotateLeft(payload.glyphSeed() ^ index * 0x9e3779b9, 11);
			double spread = ring == null ? 1 : .91 + .18 * (seed & 255) / 255.0;
			double dx = transformed.x() * spread, dz = transformed.z() * spread;
			double x = origin.x + dx, z = origin.z + dz;
			double y = ring == null ? origin.y + frame.verticalOffset() + transformed.y() : ring.height(x, z) + .065;
			if (!Double.isFinite(y)) continue;
			double speed = frame.velocityScale() / Math.max(1, Math.sqrt(dx * dx + dz * dz));
			double vx = (dx * flow.radial() - dz * flow.tangent()) * speed;
			double vz = (dz * flow.radial() + dx * flow.tangent()) * speed;
			double vy = flow.rise() * frame.velocityScale() * (0.7 + (index % 5) * 0.15);
			if (ring != null) {
				// Keep the spray close to its support instead of gliding across a trench.
				// Break up the bright dotted outline with fine grains in the cast colour.
				ParticleOptions grain = sprite != PowersParticles.MOTE || (seed & 0x300) == 0
						? sprite : (seed & 0x400) == 0 ? primary : secondary;
				add(client, payload, grain, x, y, z, vx * .21, vy * .4, vz * .21);
				continue;
			}
			add(client, payload, sprite, x, y, z, vx, vy, vz);
			if (index % 4 == 0) {
				add(client, payload, index % 8 == 0 ? primary : secondary, x, y, z,
						vx * 0.35, vy * 0.35, vz * 0.35);
			}
		}
	}

	private static void add(Minecraft client, MagicFxPackets.MagicFxPayload payload,
			ParticleOptions particle, double x, double y, double z,
			double velocityX, double velocityY, double velocityZ) {
		if (payload.overrideDistanceLimiter()) {
			client.level.addAlwaysVisibleParticle(particle, true,
					x, y, z, velocityX, velocityY, velocityZ);
		} else {
			client.level.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
		}
	}

	public static void reset() {
		RECENT_EVENTS.clear();
		ClientImpactFront.reset();
		ClientWardRenderer.reset();
		ClientSigilRenderer.reset();
		ClientAstralRenderer.reset();
		PENDING.clear();
		TRANSFORM_BUFFER.remove();
	}

	private static synchronized boolean remember(long eventId) {
		if (!RECENT_EVENTS.add(eventId)) return false;
		while (RECENT_EVENTS.size() > MAX_RECENT_EVENTS) {
			RECENT_EVENTS.remove(RECENT_EVENTS.iterator().next());
		}
		return true;
	}

	private static SimpleParticleType particleFor(FxMotif motif) {
		return switch (motif) {
			case RING -> PowersParticles.MOTE;
			case SPIRAL -> PowersParticles.RIBBON;
			case TETHER -> PowersParticles.RIBBON;
			case FORK -> PowersParticles.SPARK;
			case SHARD -> PowersParticles.SHARD;
			case GLYPH -> PowersParticles.GLYPH;
			case ROOT -> PowersParticles.ROOT;
			case ECLIPSE -> PowersParticles.ECLIPSE;
			case FRACTURE -> PowersParticles.FRACTURE;
		};
	}

	/** Mutable age is isolated inside the client-only pending queue. */
	private static final class PendingFx {
		private final MagicFxPackets.MagicFxPayload payload;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
		private int age;

		private PendingFx(MagicFxPackets.MagicFxPayload payload,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, int age) {
			this.payload = payload;
			this.dimension = dimension;
			this.age = age;
		}

		private MagicFxPackets.MagicFxPayload payload() { return payload; }
		private net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension() {
			return dimension;
		}
		private int age() { return age; }
		private void advance() { age++; }
	}
}
