package com.powers.client.audio;

import com.powers.PowersSounds;
import com.powers.PowersMod;
import com.powers.audio.LayeredAudioCue;
import com.powers.audio.LayeredAudioLayer;
import com.powers.audio.LayeredAudioRules;
import com.powers.network.LayeredAudioPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Client-thread boundary for validating, classifying, and playing one semantic sound layer. */
public final class ClientLayeredAudioMixer {
	private static final ClientLayeredAudioState STATE = new ClientLayeredAudioState();
	private static final boolean TRACE = System.getProperty("powers.vfx007.implementationSha") != null
			|| System.getProperty("powers.qa.implementationSha") != null
			|| System.getProperty("powers.video.output") != null || Boolean.getBoolean("powers.audio.trace");
	private static Identifier lastDimension;

	private ClientLayeredAudioMixer() {
	}

	public static void initialize() {
		ClientAudioComfortConfig.initialize();
		resetConnectionEpoch();
	}

	public static void handle(LayeredAudioPackets.Payload payload) {
		Minecraft minecraft = Minecraft.getInstance();
		if (payload == null || minecraft.player == null || minecraft.level == null) return;
		Vec3 origin = new Vec3(payload.x(), payload.y(), payload.z());
		Vec3 camera = minecraft.gameRenderer.mainCamera().position();
		double distance = camera.distanceTo(origin);
		var layer = payload.cue().profile().layer(distance);
		var rawLayer = layer.orElse(LayeredAudioLayer.FAR);
		Identifier dimension = minecraft.level.dimension().identifier();
		if (!dimension.equals(payload.dimension())) {
			record(payload, rawLayer, distance, false, 0.0F, false, "dropped");
			return;
		}
		long gameTime = minecraft.level.getGameTime();
		if (!STATE.acceptTimedEvent(payload.eventId(), gameTime, payload.emittedGameTime())) {
			record(payload, rawLayer, distance, false, 0.0F, false, "dropped");
			return;
		}

		if (layer.isEmpty()) {
			record(payload, rawLayer, distance, false, 0.0F, false, "dropped");
			return;
		}
		ClientLayeredAudioState.Admission admission = STATE.admitNow(payload.cue(),
				payload.x(), payload.y(), payload.z());
		if (admission.result() != ClientLayeredAudioState.AdmissionResult.ADMITTED) {
			record(payload, rawLayer, distance, false, 0.0F, false, "dropped");
			return;
		}
		// Burst rejections need no world raycast.
		boolean obstructed = spatial(minecraft, camera, origin, distance).obstructed();
		LayeredAudioRules.ResolvedLayer resolved = LayeredAudioRules.resolve(payload.cue(), distance,
				obstructed, ClientAudioComfortConfig.reducedTinnitus(), payload.gain(),
				admission.concurrentGlobal()).orElse(null);
		if (resolved == null) {
			record(payload, rawLayer, distance, obstructed, 0.0F, false, "dropped");
			return;
		}
		float pitch = LayeredAudioRules.playbackPitch(payload.cue(), payload.eventId(), payload.pitch());
		float playedGain = play(minecraft, payload.cue(), resolved, pitch, origin);
		record(payload, resolved.layer(), distance, obstructed, playedGain,
				resolved.reducedTinnitus(), playedGain > 0.0F ? "admitted" : "dropped");
	}

	private static void record(LayeredAudioPackets.Payload payload,
			com.powers.audio.LayeredAudioLayer layer, double distance, boolean obstructed,
			float effectiveGain, boolean reducedTinnitus, String result) {
		String sha = System.getProperty("powers.vfx007.implementationSha",
				System.getProperty("powers.qa.implementationSha", ""));
		var row = new ClientLayeredAudioAudit.Row(payload.cue(), layer, distance, obstructed,
				effectiveGain, result, reducedTinnitus, payload.dimension(), payload.eventId(), sha);
		ClientLayeredAudioAudit.record(row);
		if (TRACE) PowersMod.LOGGER.info("powers_layered_audio_audit {}", row.json());
	}

	/** Plays the existing client-authoritative Celestial cadence at its server-authored origin. */
	public static void playLocalCelestial(Vec3 origin, float gain, float pitch) {
		playLocalCelestial(origin, gain, pitch, false);
	}

	/** Ringing lives at the listener's ears. Retain the impact origin for burst admission.
	 * Ordinary impact fronts still use world-space attenuation and occlusion. */
	public static void playLocalCelestial(Vec3 origin, float gain, float pitch, boolean ringing) {
		Minecraft minecraft = Minecraft.getInstance();
		if (origin == null || minecraft.player == null || minecraft.level == null || !Float.isFinite(pitch)
				|| pitch < 0.25F || pitch > 4.0F) return;
		Vec3 camera = minecraft.gameRenderer.mainCamera().position();
		double distance = ringing ? 0 : camera.distanceTo(origin);
		if (LayeredAudioCue.CELESTIAL_RING.profile().layer(distance).isEmpty()) return;
		ClientLayeredAudioState.Admission admission = STATE.admitNow(LayeredAudioCue.CELESTIAL_RING,
				origin.x, origin.y, origin.z);
		if (admission.result() != ClientLayeredAudioState.AdmissionResult.ADMITTED) return;
		Spatial spatial = spatial(minecraft, camera, origin, distance);
		LayeredAudioRules.ResolvedLayer resolved = LayeredAudioRules.resolve(
				LayeredAudioCue.CELESTIAL_RING, spatial.distance(), spatial.obstructed(),
				ClientAudioComfortConfig.reducedTinnitus(), gain,
				admission.concurrentGlobal()).orElse(null);
		if (resolved != null) play(minecraft, LayeredAudioCue.CELESTIAL_RING, resolved,
				ringing && resolved.reducedTinnitus() ? 1.0F : pitch,
				ringing ? camera : origin);
	}

	private static Spatial spatial(Minecraft minecraft, Vec3 camera, Vec3 origin, double distance) {
		if (distance == 0) return new Spatial(0, false);
		HitResult obstruction = minecraft.level.clip(new ClipContext(camera, origin,
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, minecraft.player));
		return new Spatial(distance, obstruction.getType() != HitResult.Type.MISS);
	}

	private static float play(Minecraft minecraft, LayeredAudioCue cue,
			LayeredAudioRules.ResolvedLayer resolved, float pitch, Vec3 origin) {
		ClientLayeredAudioResourcePolicy.Decision decision = ClientLayeredAudioResourcePolicy.resolve(
				cue, resolved.layer(), resolved.reducedTinnitus(),
				id -> minecraft.getResourceManager().getResource(id).isPresent());
		if (decision.logMissing()) {
			PowersMod.LOGGER.warn("Missing layered-audio resource {}; fallback={}",
					decision.missingResource(), decision.mode());
		}
		if (decision.mode() == ClientLayeredAudioResourcePolicy.Mode.SILENT) return 0.0F;
		var sound = decision.mode() == ClientLayeredAudioResourcePolicy.Mode.BASE
				? PowersSounds.forCue(cue.semanticName())
				: PowersSounds.layer(cue, resolved.layer(), resolved.reducedTinnitus());
		float gain = resolved.gain() * decision.gainScale();
		minecraft.getSoundManager().play(new PositionalLayeredSound(sound, gain,
				pitch, origin.x, origin.y, origin.z));
		return gain;
	}

	/** Clears all packet IDs and burst metrics at connection and world boundaries. */
	public static void resetConnectionEpoch() {
		STATE.reset();
		ClientLayeredAudioResourcePolicy.reset();
		ClientLayeredAudioAudit.reset();
		ClientAudioComfortConfig.clearAcceptanceOverride();
		lastDimension = null;
	}

	/** Reloads the local comfort choice and clears all resource-dependent bookkeeping. */
	public static void reload() {
		ClientAudioComfortConfig.reload();
		resetConnectionEpoch();
	}

	/** Detects dimension replacement even when no semantic sound packet arrives. */
	public static void tick(Minecraft minecraft) {
		Identifier dimension = minecraft.level == null ? null : minecraft.level.dimension().identifier();
		if (lastDimension != null && !lastDimension.equals(dimension)) resetConnectionEpoch();
		lastDimension = dimension;
		if (dimension != null && !minecraft.isPaused()) STATE.tickListener();
	}

	public static ClientLayeredAudioState.Metrics metrics() {
		return STATE.metrics();
	}

	private record Spatial(double distance, boolean obstructed) { }
}
