package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.client.audio.ClientLayeredAudioMixer;
import com.powers.network.CelestialRuinPackets;
import com.powers.spell.CelestialRuinPresentation;
import com.powers.spell.CelestialRuinRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Renders enormous Heavenfall columns and the local flash without server particle floods. */
public final class ClientCelestialRuinFx {
	private static final Map<Long, Column> COLUMNS = new HashMap<>();
	private static final int MAX_RINGING_EVENTS = 4;
	private static final Map<Long, Ringing> RINGING_EVENTS = new LinkedHashMap<>();
	private static final Map<Long, Aftermath> AFTERMATH_EVENTS = new LinkedHashMap<>();
	private static int flashTicks;
	private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> flashDimension;
	private static int clientTick;

	private ClientCelestialRuinFx() {
	}

	public static void handle(CelestialRuinPackets.Payload payload) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) return;
		var dimension = client.level.dimension();
		Vec3 origin = new Vec3(payload.x(), payload.y(), payload.z());
		long key = key(dimension.identifier().hashCode(), payload.x(), payload.y(), payload.z());
		if (payload.phase() == CelestialRuinPackets.Phase.END) {
			COLUMNS.remove(key);
			return;
		}
		if (payload.phase() == CelestialRuinPackets.Phase.DETONATE) {
			flashTicks = CelestialRuinPresentation.FLASH_TICKS;
			flashDimension = dimension;
			while (RINGING_EVENTS.size() >= MAX_RINGING_EVENTS) {
				RINGING_EVENTS.remove(RINGING_EVENTS.keySet().iterator().next());
			}
			RINGING_EVENTS.put(key, new Ringing(origin, CelestialRuinPresentation.RINGING_TICKS,
					payload.lod(), dimension));
			while (AFTERMATH_EVENTS.size() >= CelestialRuinPresentation.MAX_AFTERMATH_EVENTS) {
				AFTERMATH_EVENTS.remove(AFTERMATH_EVENTS.keySet().iterator().next());
			}
			AFTERMATH_EVENTS.put(key, new Aftermath(origin,
					CelestialRuinPresentation.AFTERMATH_TICKS, payload.lod(), dimension));
			if (client.player != null) ClientLayeredAudioMixer.playLocalCelestial(origin,
					CelestialRuinPresentation.audioGain(payload.lod()), 1.0F);
			return;
		}
		COLUMNS.put(key, new Column(origin,
				CelestialRuinPresentation.BEAM_LEASE_TICKS, payload.age(), dimension, payload.lod()));
	}

	public static void tick() {
		clientTick++;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) {
			COLUMNS.clear();
			RINGING_EVENTS.clear();
			AFTERMATH_EVENTS.clear();
			flashTicks = 0;
			flashDimension = null;
			return;
		}
		if (flashDimension != null && !flashDimension.equals(client.level.dimension())) {
			flashTicks = 0;
			flashDimension = null;
		} else if (flashTicks > 0) flashTicks--;
		tickRinging(client);
		tickAftermath(client);
		for (Iterator<Column> iterator = COLUMNS.values().iterator(); iterator.hasNext();) {
			Column column = iterator.next();
			if (!column.dimension.equals(client.level.dimension()) || --column.lease <= 0) {
				iterator.remove();
				continue;
			}
			if (client.player.position().distanceToSqr(column.center)
					> (double) CelestialRuinPresentation.BEAM_VIEW_RADIUS
					* CelestialRuinPresentation.BEAM_VIEW_RADIUS) continue;
			spawnColumn(client, column);
		}
	}

	private static void tickAftermath(Minecraft client) {
		for (Iterator<Aftermath> iterator = AFTERMATH_EVENTS.values().iterator(); iterator.hasNext();) {
			Aftermath aftermath = iterator.next();
			if (!aftermath.dimension.equals(client.level.dimension()) || --aftermath.remainingTicks <= 0) {
				iterator.remove();
				continue;
			}
			if (client.player.position().distanceToSqr(aftermath.center)
					> (double) CelestialRuinRules.DAMAGE_RADIUS * CelestialRuinRules.DAMAGE_RADIUS) continue;
			spawnAftermath(client, aftermath);
		}
	}

	private static void spawnAftermath(Minecraft client, Aftermath aftermath) {
		var density = CelestialRuinPresentation.aftermathDensity(
				CelestialComfort.detail(aftermath.lod, FxAccessibility.particleScale(client)));
		float strength = CelestialRuinPresentation.ashStrength(aftermath.remainingTicks);
		int ashCount = Math.max(0, Math.round(density.ashParticles() * strength));
		for (int index = 0; index < ashCount; index++) {
			double angle = index * 2.399963 + clientTick * 0.041;
			double radius = 5.0 + ((index * 17 + clientTick * 3) & 31);
			double y = client.player.getY() + 6.0 + ((index * 11 + clientTick) & 15);
			client.level.addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleTypes.ASH, true,
					client.player.getX() + Math.cos(angle) * radius, y,
					client.player.getZ() + Math.sin(angle) * radius,
					0.03 * Math.cos(angle), -0.04, 0.03 * Math.sin(angle));
		}
		int elapsed = CelestialRuinPresentation.AFTERMATH_TICKS - aftermath.remainingTicks;
		if (elapsed > 100 || elapsed % 2 != 0 || FxAccessibility.reducedMotion(client)) return;
		double cloudY = Math.clamp(client.level.getMaxY() - 18.0,
				client.level.getMinY() + 16.0, client.level.getMaxY() - 2.0);
		for (int index = 0; index < density.cloudParticles(); index++) {
			double angle = Math.PI * 2.0 * index / Math.max(1, density.cloudParticles());
			double radius = 52.0 + elapsed * 1.5;
			client.level.addAlwaysVisibleParticle(PowersParticles.FRACTURE, true,
					aftermath.center.x + Math.cos(angle) * radius, cloudY,
					aftermath.center.z + Math.sin(angle) * radius,
					Math.cos(angle) * 0.8, 0.05, Math.sin(angle) * 0.8);
		}
	}

	private static void tickRinging(Minecraft client) {
		float strongestVolume = 0.0F;
		float strongestPitch = 1.0F;
		Vec3 strongestOrigin = null;
		for (Iterator<Ringing> iterator = RINGING_EVENTS.values().iterator(); iterator.hasNext();) {
			Ringing ringing = iterator.next();
			if (!ringing.dimension.equals(client.level.dimension()) || --ringing.remainingTicks <= 0) {
				iterator.remove();
				continue;
			}
			if (ringing.remainingTicks % 20 != 0) continue;
			float volume = CelestialRuinPresentation.ringingVolume(ringing.remainingTicks)
					* CelestialRuinPresentation.audioGain(ringing.lod);
			if (volume <= strongestVolume) continue;
			strongestVolume = volume;
			strongestPitch = 1.18F + (CelestialRuinPresentation.RINGING_TICKS
					- ringing.remainingTicks) * 0.002F;
			strongestOrigin = ringing.center;
		}
		if (strongestVolume > 0.0F && strongestOrigin != null) {
			ClientLayeredAudioMixer.playLocalCelestial(strongestOrigin,
					strongestVolume, strongestPitch);
		}
	}

	private static void spawnColumn(Minecraft client, Column column) {
		DustParticleOptions warm = new DustParticleOptions(0xFFF3C4, 3.5F);
		DustParticleOptions white = new DustParticleOptions(0xFFFFFF, 4.0F);
		int minY = client.level.getMinY() + 1;
		int maxY = client.level.getMaxY() - 2;
		var density = CelestialRuinPresentation.columnDensity(
				CelestialComfort.detail(column.lod, FxAccessibility.particleScale(client)));
		if (density.particleCount() == 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client);
		int phase = reduced ? 0 : clientTick;
		double pulse = reduced ? 48.0 : 48.0 + Math.sin((phase + column.age) * 0.08) * 2.0;
		double verticalSpan = 264.0;
		for (int slice = 0; slice < density.verticalSlices(); slice++) {
			double progress = slice / (double) Math.max(1, density.verticalSlices() - 1);
			double y = Math.clamp(client.player.getY() - 36.0 + progress * verticalSpan, minY, maxY);
			for (int index = 0; index < density.particlesPerSlice(); index++) {
				double fraction = ((index * 37L + slice * 53L + phase * 3L) & 127) / 127.0;
				double radius = pulse * Math.sqrt(fraction);
				double angle = index * 2.399963 + phase * 0.025 + slice * 0.37;
				double x = column.center.x + Math.cos(angle) * radius;
				double z = column.center.z + Math.sin(angle) * radius;
				client.level.addAlwaysVisibleParticle(index % 4 == 0 ? white : warm, true,
						x, y, z, 0.0, 0.02, 0.0);
				if (slice == 1 && index % 2 == 0) client.level.addAlwaysVisibleParticle(
						PowersParticles.MOTE, true, x, y, z, 0.0, 0.01, 0.0);
			}
		}
		double boundaryY = Math.clamp(client.player.getY() + 0.5, minY, maxY);
		for (int index = 0; index < density.boundaryParticles(); index++) {
			double angle = Math.PI * 2.0 * index
					/ density.boundaryParticles() + phase * 0.018;
			client.level.addAlwaysVisibleParticle(white, true,
					column.center.x + Math.cos(angle) * pulse,
					boundaryY, column.center.z + Math.sin(angle) * pulse, 0.0, 0.025, 0.0);
		}
	}

	public static void renderFlash(GuiGraphicsExtractor graphics) {
		if (flashTicks <= 0) return;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || !client.level.dimension().equals(flashDimension)) return;
		int alpha = CelestialComfort.afterglow(flashTicks, FxAccessibility.effectScale(client),
				client.options.hideLightningFlash().get());
		if (alpha <= 0) return;
		graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24 | 0xFFFFFF);
	}

	public static void reset() {
		COLUMNS.clear();
		RINGING_EVENTS.clear();
		AFTERMATH_EVENTS.clear();
		flashTicks = 0;
		flashDimension = null;
		clientTick = 0;
	}

	/** Bounded receiver state used by the real-client overlapping-event proof. */
	public static int activeRingingCount() {
		return RINGING_EVENTS.size();
	}

	public static int activeAftermathCount() {
		return AFTERMATH_EVENTS.size();
	}

	private static long key(int dimension, double x, double y, double z) {
		return java.util.Objects.hash(dimension, Math.floor(x), Math.floor(y), Math.floor(z));
	}

	private static final class Column {
		private final Vec3 center;
		private final int age;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
		private final com.powers.fx.FxLodTier lod;
		private int lease;

		private Column(Vec3 center, int lease, int age,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
				com.powers.fx.FxLodTier lod) {
			this.center = center;
			this.lease = lease;
			this.age = age;
			this.dimension = dimension;
			this.lod = lod;
		}
	}

	private static final class Ringing {
		private final Vec3 center;
		private int remainingTicks;
		private final com.powers.fx.FxLodTier lod;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;

		private Ringing(Vec3 center, int remainingTicks, com.powers.fx.FxLodTier lod,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
			this.center = center;
			this.remainingTicks = remainingTicks;
			this.lod = lod;
			this.dimension = dimension;
		}
	}

	private static final class Aftermath {
		private final Vec3 center;
		private int remainingTicks;
		private final com.powers.fx.FxLodTier lod;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;

		private Aftermath(Vec3 center, int remainingTicks, com.powers.fx.FxLodTier lod,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
			this.center = center;
			this.remainingTicks = remainingTicks;
			this.lod = lod;
			this.dimension = dimension;
		}
	}
}
