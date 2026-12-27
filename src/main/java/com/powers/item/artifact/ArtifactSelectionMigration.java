package com.powers.item.artifact;

import java.util.Map;
import java.util.Set;

/** Pure compatibility policy for one persisted artifact selection key. */
public final class ArtifactSelectionMigration {
	private static final String FALLBACK = "innate/lightning_strike";
	private static final String CALL = "unique/call_hollowed";
	private static final String BLIGHT = "unique/blight_ground";
	private static final String NIGHTFALL = "unique/nightfall_dominion";
	private static final Map<String, String> UTILITY_ALIASES = Map.ofEntries(
			Map.entry("legacy/summon_darkness", CALL),
			Map.entry("unique/summon_darkness", CALL),
			Map.entry("dominion/call_hollowed", CALL),
			Map.entry("summon_darkness", CALL),
			Map.entry("call_hollowed", CALL),
			Map.entry("legacy/spread_darkness", BLIGHT),
			Map.entry("unique/spread_darkness", BLIGHT),
			Map.entry("dominion/blight_ground", BLIGHT),
			Map.entry("spread_darkness", BLIGHT),
			Map.entry("blight_ground", BLIGHT));
	private static final Set<String> DESTRUCTIVE_ALIASES = Set.of(
			"legacy/abyssal_singularity", "legacy/oblivion_pulse",
			"legacy/annihilation_beam", "legacy/soul_requiem",
			"legacy/nightfall_dominion", "abyssal_singularity", "oblivion_pulse",
			"annihilation_beam", "soul_requiem", "nightfall_dominion",
			"dominion/night_chain", "dominion/eclipse_wave", "dominion/devour_light",
			"dominion/black_decree", "dominion/event_horizon", "dominion/legion_eclipse");
	private static final Set<String> RETIRED_SAFE_ALIASES = Set.of(
			"dominion/umbral_step", "dominion/abyss_gate", "dominion/deathless_night");
	private static final Map<String, String> RETIRED_LIGHT_ALIASES = Map.of(
			"dominion/dawnstride", "innate/flight",
			"dominion/banish_darkness", "dominion/consecrate_ground",
			"dominion/divine_decree", "dominion/daybreak_wave");

	private ArtifactSelectionMigration() {
	}

	/** Old saves may refer to a removed action. Restore a safe default without changing the other slots. */
	public static String migrate(ArtifactAlignment alignment, String storedKey, int rank) {
		String key = requested(alignment, storedKey, rank);
		return key == null ? FALLBACK : key;
	}

	/** Only explicit, valid choices may change a slot. Do not silently bind a fallback on invalid input. */
	public static String requested(ArtifactAlignment alignment, String key, int rank) {
		if (alignment == null || key == null || key.isBlank() || key.length() > 96) return null;
		if (ArtifactActionCatalogue.find(alignment, key) != null) return key;
		String registryMigrated = registryAlias(alignment, key);
		if (registryMigrated != null) return registryMigrated;
		if (alignment == ArtifactAlignment.LIGHT) return RETIRED_LIGHT_ALIASES.get(key);
		String utility = UTILITY_ALIASES.get(key);
		if (utility != null) return utility;
		if (DESTRUCTIVE_ALIASES.contains(key)) return rank >= 10 ? NIGHTFALL : CALL;
		return RETIRED_SAFE_ALIASES.contains(key) ? CALL : null;
	}

	private static String registryAlias(ArtifactAlignment alignment, String storedKey) {
		String resolved = com.powers.magic.runtime.MagicRuntime.catalogue().snapshot().resolveKey(storedKey);
		if (resolved == null || resolved.equals(storedKey)) return null;
		return ArtifactActionCatalogue.find(alignment, resolved) == null ? null : resolved;
	}
}
