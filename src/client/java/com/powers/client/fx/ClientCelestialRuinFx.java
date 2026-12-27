package com.powers.client.fx;

import com.powers.PowersParticles;
import com.powers.PowersSounds;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import com.powers.client.audio.ClientLayeredAudioMixer;
import com.powers.client.audio.ClientAudioComfortConfig;
import com.powers.network.CelestialRuinPackets;
import com.powers.spell.CelestialRuinPresentation;
import com.powers.spell.CelestialRuinRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Renders enormous Heavenfall columns and the local flash without server particle floods. */
public final class ClientCelestialRuinFx {
	private static final Map<Long, Column> COLUMNS = new LinkedHashMap<>();
	private static final int MAX_RINGING_EVENTS = 4;
	private static final Map<Long, Ringing> RINGING_EVENTS = new LinkedHashMap<>();
	private static final Map<Long, Aftermath> AFTERMATH_EVENTS = new LinkedHashMap<>();
	private static final int MAX_COLUMNS = 4;
	private static final DustParticleOptions GOLD = new DustParticleOptions(0xFFF3C4, 3.5F);
	private static final DustParticleOptions PEARL = new DustParticleOptions(0xFFFFFF, 4.0F);
	private static final DustParticleOptions INK = new DustParticleOptions(0x030303, 4.0F);
	private static final DustParticleOptions ASH = new DustParticleOptions(0x353535, 3.5F);
	private static int flashTicks;
	private static SoundInstance impactTone;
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
			stop(COLUMNS.remove(key));
			Ringing event = RINGING_EVENTS.get(key);
			if (event != null) event.excavating = false;
			return;
		}
		if (payload.phase() == CelestialRuinPackets.Phase.DETONATE) {
			stop(COLUMNS.remove(key));
			play(PowersSounds.HEAVENFALL_IMPACT, origin, 1.0F, payload.dark() ? 0.77F : 1.0F);
			flashTicks = CelestialRuinPresentation.FLASH_TICKS;
			flashDimension = dimension;
			if (!ClientAudioComfortConfig.reducedTinnitus()) {
				stopTone(client);
				// Head-relative, unattenuated and non-stacking, even when two blasts overlap.
				impactTone = new SimpleSoundInstance(PowersSounds.AFTERMATH.location(), SoundSource.PLAYERS,
						0.88F * CelestialRuinPresentation.audioGain(payload.lod()), 1.0F,
						SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
				client.getSoundManager().play(impactTone);
			}
			while (RINGING_EVENTS.size() >= MAX_RINGING_EVENTS) {
				RINGING_EVENTS.remove(RINGING_EVENTS.keySet().iterator().next());
			}
			RINGING_EVENTS.put(key, new Ringing(origin, CelestialRuinPresentation.RINGING_TICKS,
					payload.lod(), dimension));
			while (AFTERMATH_EVENTS.size() >= CelestialRuinPresentation.MAX_AFTERMATH_EVENTS) {
				AFTERMATH_EVENTS.remove(AFTERMATH_EVENTS.keySet().iterator().next());
			}
			AFTERMATH_EVENTS.put(key, new Aftermath(origin,
					CelestialRuinPresentation.AFTERMATH_TICKS, payload.lod(), dimension, payload.dark()));
			if (client.player != null) ClientLayeredAudioMixer.playLocalCelestial(origin,
					0.65F * CelestialRuinPresentation.audioGain(payload.lod()), 1.85F, true);
			return;
		}
		var previous = COLUMNS.remove(key);
		if (COLUMNS.size() >= MAX_COLUMNS) stop(COLUMNS.remove(COLUMNS.keySet().iterator().next()));
		// Packet age is the server countdown. Preserve local sub-tick motion across renewals.
		long now = client.level.getGameTime();
		long start = previous != null && payload.phase() == CelestialRuinPackets.Phase.SUSTAIN
				? previous.start : now - payload.age();
		Column next = new Column(origin, CelestialRuinPresentation.BEAM_LEASE_TICKS, start,
				dimension, payload.lod(), payload.dark());
		int stage = CelestialRuinPresentation.warningStage(payload.age());
		if (previous != null && previous.stage == stage && payload.phase() == CelestialRuinPackets.Phase.SUSTAIN) {
			next.sound = previous.sound;
		} else {
			stop(previous);
			if (stage == 5) {
				next.sound = play(PowersSounds.HEAVENFALL_DESCENT, origin, 0.85F, payload.dark() ? 0.91F : 0.96F);
			} else if (stage >= 0) {
				next.sound = play(PowersSounds.HEAVENFALL_OMEN, origin, 0.65F + stage * 0.07F,
						(payload.dark() ? 0.62F : 0.84F) + stage * 0.065F);
			}
		}
		next.stage = stage;
		COLUMNS.put(key, next);
	}

	// Vanilla attenuation would silence listeners beyond a few chunks. The local cue already scales with distance.
	private static SoundInstance play(SoundEvent event, Vec3 origin, float gain, float pitch) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return null;
		float distance = (float) client.player.position().distanceTo(origin);
		float volume = gain * (0.42F + 0.58F / (1 + distance / 700));
		var sound = new SimpleSoundInstance(event.location(), SoundSource.PLAYERS, volume, pitch,
				SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, origin.x, origin.y, origin.z, false);
		client.getSoundManager().play(sound);
		return sound;
	}

	private static void stop(Column column) {
		if (column != null && column.sound != null) Minecraft.getInstance().getSoundManager().stop(column.sound);
	}

	static boolean hasSky() {
		return !COLUMNS.isEmpty() || !AFTERMATH_EVENTS.isEmpty();
	}

	/** Extract an immutable frame before leaving the client thread. */
	static RitualSky sky(ResourceKey<Level> world, Vec3 camera, double time) {
		Column chosen = null;
		double best = (double) CelestialRuinPresentation.BEAM_VIEW_RADIUS * CelestialRuinPresentation.BEAM_VIEW_RADIUS;
		for (Column column : COLUMNS.values()) {
			double distance = camera.distanceToSqr(column.center);
			if (column.dimension.equals(world) && distance <= best) {
				chosen = column;
				best = distance;
			}
		}
		Aftermath wave = null;
		for (Aftermath event : AFTERMATH_EVENTS.values()) {
			double distance = camera.distanceToSqr(event.center);
			if (event.dimension.equals(world) && distance <= best) {
				wave = event;
				best = distance;
			}
		}
		if (wave != null) {
			double age = CelestialRuinPresentation.AFTERMATH_TICKS - wave.remainingTicks + time - Math.floor(time);
			return RitualSky.impact(wave.center.subtract(camera), wave.dark, age);
		}
		return chosen == null ? null : RitualSky.warning(chosen.center.subtract(camera),
				chosen.dark, time - chosen.start, chosen.lease);
	}

	private static void stopTone(Minecraft client) {
		if (impactTone != null) client.getSoundManager().stop(impactTone);
		impactTone = null;
	}

	public static void tick() {
		clientTick++;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) {
			COLUMNS.values().forEach(ClientCelestialRuinFx::stop);
			COLUMNS.clear();
			RINGING_EVENTS.clear();
			AFTERMATH_EVENTS.clear();
			flashTicks = 0;
			stopTone(client);
			flashDimension = null;
			return;
		}
		if (flashDimension != null && !flashDimension.equals(client.level.dimension())) {
			flashTicks = 0;
			stopTone(client);
			flashDimension = null;
		} else if (flashTicks > 0) {
			boolean pending = false;
			for (Ringing event : RINGING_EVENTS.values()) {
				if (event.excavating && event.dimension.equals(flashDimension)) pending = true;
			}
			flashTicks = CelestialRuinPresentation.advanceFlash(flashTicks, pending);
		}
		if (impactTone != null && ClientAudioComfortConfig.reducedTinnitus()) stopTone(client);
		tickRinging(client);
		tickAftermath(client);
		for (Iterator<Column> iterator = COLUMNS.values().iterator(); iterator.hasNext();) {
			Column column = iterator.next();
			if (!column.dimension.equals(client.level.dimension()) || --column.lease <= 0) {
				stop(column);
				iterator.remove();
				continue;
			}
			if (client.player.position().distanceToSqr(column.center)
					> (double) CelestialRuinPresentation.BEAM_VIEW_RADIUS
					* CelestialRuinPresentation.BEAM_VIEW_RADIUS) continue;
			creakingGround(client, column);
			spawnColumn(client, column);
		}
	}

	/** Short runs of cracks, with increasingly short gaps and silence before impact. */
	private static void creakingGround(Minecraft client, Column column) {
		long age = client.level.getGameTime() - column.start;
		if (age < 60 || age > CelestialRuinRules.COUNTDOWN_TICKS - 25 || client.isPaused()) return;
		double progress = (double) age / CelestialRuinRules.COUNTDOWN_TICKS;
		long beat = age % (progress > .8 ? 23 : progress > .45 ? 47 : 83);
		if (beat != 0 && beat != 5 && !(beat == 12 && progress > .6)) return;
		var ear = client.player.getEyePosition();
		if (ear.distanceToSqr(column.center) > 150 * 150) return;
		double phase = age * 2.39996 + column.center.x;
		double radius = 13 + 44 * progress;
		int x = (int) Math.floor(column.center.x + Math.cos(phase) * radius);
		int z = (int) Math.floor(column.center.z + Math.sin(phase) * radius);
		if (!client.level.hasChunk(x >> 4, z >> 4)) return;
		int y = client.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
		if (y < client.level.getMinY()) return;
		var source = new BlockPos(x, y, z);
		var sound = client.level.getBlockState(source).getSounds(client.level).breakSound();
		if (sound.isEmpty()) return;
		var delta = Vec3.atCenterOf(source).subtract(ear);
		// Bring distant fractures into stereo range while preserving direction and falloff.
		float gain = (float) ((.32 + progress * .46) / (1 + delta.length() / 60));
		Vec3 at = ear.add(delta.normalize().scale(Math.min(delta.length(), 5)));
		float pitch = (float) (.56 + progress * .25 + .09 * Math.sin(phase));
		client.getSoundManager().play(new SimpleSoundInstance(sound.get(), SoundSource.BLOCKS,
				gain, pitch, SoundInstance.createUnseededRandom(), BlockPos.containing(at)));
	}

	private static void tickAftermath(Minecraft client) {
		for (Iterator<Aftermath> iterator = AFTERMATH_EVENTS.values().iterator(); iterator.hasNext();) {
			Aftermath aftermath = iterator.next();
			if (!aftermath.dimension.equals(client.level.dimension()) || --aftermath.remainingTicks <= 0) {
				iterator.remove();
				continue;
			}
			if (client.player.position().distanceToSqr(aftermath.center)
					> (double) CelestialRuinPresentation.BEAM_VIEW_RADIUS * CelestialRuinPresentation.BEAM_VIEW_RADIUS) continue;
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
			client.level.addAlwaysVisibleParticle(aftermath.dark ? PowersParticles.ECLIPSE : PowersParticles.FRACTURE, true,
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
			strongestPitch = 1.4F + 0.45F * ringing.remainingTicks / CelestialRuinPresentation.RINGING_TICKS;
			strongestOrigin = ringing.center;
		}
		if (strongestVolume > 0.0F && strongestOrigin != null) {
			ClientLayeredAudioMixer.playLocalCelestial(strongestOrigin,
					0.10F * strongestVolume, strongestPitch, true);
		}
	}

	private static void spawnColumn(Minecraft client, Column column) {
		DustParticleOptions warm = column.dark ? ASH : GOLD;
		DustParticleOptions white = column.dark ? INK : PEARL;
		int minY = client.level.getMinY() + 1;
		int maxY = client.level.getMaxY() - 2;
		var density = CelestialRuinPresentation.columnDensity(
				CelestialComfort.detail(column.lod, FxAccessibility.particleScale(client)));
		if (density.particleCount() == 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client);
		int phase = reduced ? 0 : (int) (client.level.getGameTime() - column.start);
		double pulse = reduced ? 48.0 : 48.0 + Math.sin(phase * 0.08) * 2.0;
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
						column.dark ? PowersParticles.ECLIPSE : PowersParticles.MOTE, true, x, y, z, 0.0, 0.01, 0.0);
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
		COLUMNS.values().forEach(ClientCelestialRuinFx::stop);
		COLUMNS.clear();
		RINGING_EVENTS.clear();
		AFTERMATH_EVENTS.clear();
		flashTicks = 0;
		flashDimension = null;
		stopTone(Minecraft.getInstance());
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
		private final long start;
		private final boolean dark;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
		private final com.powers.fx.FxLodTier lod;
		private int lease;
		private int stage;
		private SoundInstance sound;

		private Column(Vec3 center, int lease, long start,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
				com.powers.fx.FxLodTier lod, boolean dark) {
			this.center = center;
			this.lease = lease;
			this.start = start;
			this.dark = dark;
			this.dimension = dimension;
			this.lod = lod;
		}
	}

	private static final class Ringing {
		private boolean excavating = true;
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
		private final boolean dark;
		private final com.powers.fx.FxLodTier lod;
		private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;

		private Aftermath(Vec3 center, int remainingTicks, com.powers.fx.FxLodTier lod,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, boolean dark) {
			this.dark = dark;
			this.center = center;
			this.remainingTicks = remainingTicks;
			this.lod = lod;
			this.dimension = dimension;
		}
	}
}
