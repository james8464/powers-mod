package com.powers.audio;

import java.util.Optional;

/** Pure listener-side classification and conservative mix-headroom rules. */
public final class LayeredAudioRules {
	private static final float MAX_GAIN = 0.90F;

	private LayeredAudioRules() {
	}

	public static Optional<ResolvedLayer> resolve(LayeredAudioCue cue, double distance,
			boolean obstructed, boolean reducedTinnitus, float baseGain, int concurrent) {
		if (cue == null || !Double.isFinite(distance) || distance < 0.0
				|| !Float.isFinite(baseGain) || baseGain <= 0.0F) return Optional.empty();
		LayeredAudioLayer layer = cue.profile().layer(distance).orElse(null);
		if (layer == null) return Optional.empty();
		if (obstructed) layer = layer.softer();
		float obstructionGain = obstructed ? 0.45F : 1.0F;
		float requested = Math.clamp(baseGain, 0.0F, 4.0F) * obstructionGain;
		float gain = Math.min(requested, headroom(concurrent, MAX_GAIN));
		return Optional.of(new ResolvedLayer(layer, gain, obstructionGain,
				reducedTinnitus && cue.tinnitusSensitive()));
	}

	/** Every listener hears the same slight detuning of a hit. Timed and harmonic cues keep their score. */
	public static float playbackPitch(LayeredAudioCue cue, long eventId, float pitch) {
		float width = switch (cue) {
			case WARD_IMPACT, INTERACTION_CLASH, AMETHYST_FRACTURE, BEAM_RING -> .047F;
			case DARK_WHISPER, BOSS_IMPACT_RING, RIFT_OPEN, RIFT_CLOSE -> .028F;
			default -> 0F;
		};
		if (width == 0F) return pitch;
		// Both tick and sequence matter, including when successive casts share the same tick.
		long phase = (eventId ^ (eventId >>> 16)) * 0x9e3779b97f4a7c15L;
		float signed = (phase >>> 40) / 8388608F - 1F;
		return Math.clamp(pitch * (1F + width * signed), .25F, 4F);
	}

	public static float headroom(int concurrent, float cap) {
		if (!Float.isFinite(cap) || cap <= 0.0F) return 0.0F;
		int count = Math.clamp(concurrent, 1, 8);
		return Math.min(cap, MAX_GAIN) / (float) Math.sqrt(count);
	}

	public record ResolvedLayer(LayeredAudioLayer layer, float gain,
			float obstructionGain, boolean reducedTinnitus) {
	}
}
