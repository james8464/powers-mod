package com.powers;

import com.powers.audio.LayeredAudioCue;
import com.powers.audio.LayeredAudioLayer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/** Registers the original compact sound bank used by semantic magic cues. */
public final class PowersSounds {
	public static final SoundEvent DARK_REALM = register("dark_realm");
	public static final SoundEvent LIGHT_REALM = register("light_realm");
	public static final SoundEvent SOLAR_FOCUS = register("solar_focus");
	public static final SoundEvent GRIP_RELEASE = register("grip_release");
	public static final SoundEvent WARD_RAISE = register("ward_raise");
	public static final SoundEvent WARD_SHADOW = register("ward_shadow");
	public static final SoundEvent WARD_FOLD = register("ward_fold");
	public static final SoundEvent SIZE_SHIFT = register("size_shift");
	public static final SoundEvent VEIL = register("veil");
	public static final SoundEvent SIPHON = register("siphon", 48);
	public static final SoundEvent SOLAR_BEAM = register("solar_beam");
	public static final SoundEvent GRIP = register("grip");
	public static final SoundEvent FROST_WIND = register("frost_wind", 30);
	public static final SoundEvent THUNDERCLAP = register("thunderclap", 64);
	public static final SoundEvent THUNDER_ECHO = register("thunder_echo", 28);
	public static final SoundEvent AFTERMATH = register("aftermath");
	public static final SoundEvent RUNE_HUM = register("rune_hum");
	public static final SoundEvent CRYSTAL_RESONATE = register("crystal_resonate");
	public static final SoundEvent AMETHYST_FRACTURE = register("amethyst_fracture");
	public static final SoundEvent TIME_TICK = register("time_tick");
	public static final SoundEvent TIME_SUSPEND = register("time_suspend");
	public static final SoundEvent HEAVENFALL_OMEN = register("heavenfall_omen");
	public static final SoundEvent HEAVENFALL_DESCENT = register("heavenfall_descent");
	public static final SoundEvent HEAVENFALL_IMPACT = register("heavenfall_impact");
	public static final SoundEvent CELESTIAL_RING = register("celestial_ring");
	public static final SoundEvent BEAM_RING = register("beam_ring");
	public static final SoundEvent BOSS_IMPACT_RING = register("boss_impact_ring");
	public static final SoundEvent TIME_RELEASE = register("time_release");
	public static final SoundEvent RIFT_OPEN = register("rift_open");
	public static final SoundEvent RIFT_CLOSE = register("rift_close");
	public static final SoundEvent SOUL_TETHER = register("soul_tether");
	public static final SoundEvent LIGHT_CHORUS = register("light_chorus");
	public static final SoundEvent DARK_WHISPER = register("dark_whisper");
	public static final SoundEvent WARD_IMPACT = register("ward_impact");
	public static final SoundEvent RANK_AWAKEN = register("rank_awaken");
	public static final SoundEvent INTERACTION_CLASH = register("interaction_clash");

	private static final Map<String, SoundEvent> BY_CUE = Map.ofEntries(
			Map.entry("rune_hum", RUNE_HUM), Map.entry("crystal_resonate", CRYSTAL_RESONATE),
			Map.entry("amethyst_fracture", AMETHYST_FRACTURE), Map.entry("time_suspend", TIME_SUSPEND),
			Map.entry("celestial_ring", CELESTIAL_RING),
			Map.entry("beam_ring", BEAM_RING), Map.entry("boss_impact_ring", BOSS_IMPACT_RING),
			Map.entry("time_release", TIME_RELEASE), Map.entry("rift_open", RIFT_OPEN),
			Map.entry("rift_close", RIFT_CLOSE), Map.entry("soul_tether", SOUL_TETHER),
			Map.entry("light_chorus", LIGHT_CHORUS), Map.entry("dark_whisper", DARK_WHISPER),
			Map.entry("ward_impact", WARD_IMPACT), Map.entry("rank_awaken", RANK_AWAKEN),
			Map.entry("interaction_clash", INTERACTION_CLASH));
	private static final Map<SoundEvent, LayeredAudioCue> SEMANTIC = semanticIndex();
	private static final Map<LayeredAudioCue, Map<LayeredAudioLayer, SoundEvent>> LAYERED = layered();
	private static final Map<LayeredAudioLayer, SoundEvent> REDUCED_CELESTIAL = reducedCelestial();

	private PowersSounds() {
	}

	/** Forces class initialization from the common entry point. */
	public static void initialize() {
		// Static field initialization performs registration exactly once.
	}

	/** Resolves an untrusted semantic cue to a safe registered fallback. */
	public static SoundEvent forCue(String cue) {
		return BY_CUE.getOrDefault(cue, INTERACTION_CLASH);
	}

	/** Resolves one catalogue cue to its registered listener-specific layer. */
	public static SoundEvent layer(LayeredAudioCue cue, LayeredAudioLayer layer,
			boolean reducedTinnitus) {
		java.util.Objects.requireNonNull(cue, "cue");
		java.util.Objects.requireNonNull(layer, "layer");
		if (reducedTinnitus && cue.tinnitusSensitive()) return REDUCED_CELESTIAL.get(layer);
		return LAYERED.get(cue).get(layer);
	}

	/** Maps only the original compatibility events back to their finite semantic identity. */
	public static Optional<LayeredAudioCue> fromSound(SoundEvent sound) {
		return Optional.ofNullable(SEMANTIC.get(sound));
	}

	private static Map<SoundEvent, LayeredAudioCue> semanticIndex() {
		var index = new IdentityHashMap<SoundEvent, LayeredAudioCue>();
		for (var cue : LayeredAudioCue.values()) {
			index.put(java.util.Objects.requireNonNull(BY_CUE.get(cue.semanticName())), cue);
		}
		return index;
	}

	private static Map<LayeredAudioCue, Map<LayeredAudioLayer, SoundEvent>> layered() {
		EnumMap<LayeredAudioCue, Map<LayeredAudioLayer, SoundEvent>> result =
				new EnumMap<>(LayeredAudioCue.class);
		for (LayeredAudioCue cue : LayeredAudioCue.values()) {
			EnumMap<LayeredAudioLayer, SoundEvent> layers = new EnumMap<>(LayeredAudioLayer.class);
			for (LayeredAudioLayer layer : LayeredAudioLayer.values()) {
				layers.put(layer, register(cue.eventPath(layer, false)));
			}
			result.put(cue, Map.copyOf(layers));
		}
		return Map.copyOf(result);
	}

	private static Map<LayeredAudioLayer, SoundEvent> reducedCelestial() {
		EnumMap<LayeredAudioLayer, SoundEvent> result = new EnumMap<>(LayeredAudioLayer.class);
		for (LayeredAudioLayer layer : LayeredAudioLayer.values()) {
			result.put(layer, register(LayeredAudioCue.CELESTIAL_RING.eventPath(layer, true)));
		}
		return Map.copyOf(result);
	}

	// The target can be much farther from the caster than vanilla's sixteen-block
	// broadcast. Match the sound's authored range without increasing gain.
	private static SoundEvent register(String path, float radius) {
		Identifier id = PowersMod.id(path);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createFixedRangeEvent(id, radius));
	}

	private static SoundEvent register(String path) {
		Identifier id = PowersMod.id(path);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}
}
