package com.powers.item.artifact;

import com.powers.magic.MagicSignificance;
import com.powers.power.PowerEnergy;
import com.powers.power.rites.Rite;
import com.powers.spell.SpellRegistry;
import com.powers.power.crystals.CrystalAbilityCatalog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Complete deterministic action roster for both opposed mythic artifacts. */
public final class ArtifactActionCatalogue {
	private static final List<String> SHARED_INNATE_IDS = List.of(
			"size_shift", "time_shift", "flight", "fireball", "lightning_strike", "thunderclap",
			"speed_burst", "telekinesis", "energy_beam", "super_speed", "breezy_bash", "invisibility",
			"time_freeze", "forcefield", "vessel_possession", "astral_projection", "ice_manipulation", "double_health");
	private static final Map<ArtifactAlignment, List<ArtifactActionDefinition>> BY_ALIGNMENT = build();
	private static final Map<ArtifactAlignment, Map<String, ArtifactActionDefinition>> INDEX = index();

	private static Map<ArtifactAlignment, Map<String, ArtifactActionDefinition>> index() {
		var index = new EnumMap<ArtifactAlignment, Map<String, ArtifactActionDefinition>>(ArtifactAlignment.class);
		BY_ALIGNMENT.forEach((alignment, actions) -> index.put(alignment, actions.stream().collect(
				java.util.stream.Collectors.toUnmodifiableMap(ArtifactActionDefinition::key, action -> action))));
		return Map.copyOf(index);
	}

	private ArtifactActionCatalogue() {
	}

	public static List<ArtifactActionDefinition> forAlignment(ArtifactAlignment alignment) {
		return BY_ALIGNMENT.getOrDefault(alignment, List.of());
	}

	public static List<ArtifactActionDefinition> all() {
		return BY_ALIGNMENT.values().stream().flatMap(List::stream).toList();
	}

	public static ArtifactActionDefinition find(ArtifactAlignment alignment, String key) {
		if (key == null) return null;
		return INDEX.getOrDefault(alignment, Map.of()).get(key);
	}

	private static Map<ArtifactAlignment, List<ArtifactActionDefinition>> build() {
		Map<ArtifactAlignment, List<ArtifactActionDefinition>> result =
				new EnumMap<>(ArtifactAlignment.class);
		for (ArtifactAlignment alignment : ArtifactAlignment.values()) {
			List<ArtifactActionDefinition> actions = new ArrayList<>();
			boolean dark = alignment == ArtifactAlignment.DARKNESS;
			for (String id : SHARED_INNATE_IDS) actions.add(routed(alignment, id, ArtifactActionCategory.ROUTED_POWER));
			for (String id : dark ? List.of("void_beam", "energy_drain")
					: List.of("starfall", "plant_healing_acceleration")) {
				actions.add(routed(alignment, id, ArtifactActionCategory.ROUTED_POWER));
			}
			String forbiddenGate = dark ? "light_crystal" : "dark_crystal";
			CrystalAbilityCatalog.defaults().values().stream().flatMap(List::stream).distinct().sorted()
					.filter(id -> !id.equals(forbiddenGate))
					.forEach(id -> actions.add(routed(alignment, id, ArtifactActionCategory.ROUTED_CRYSTAL)));
			addMagic(actions, alignment);
			if (dark) addDarkness(actions);
			else addPartisan(actions);
			String rite = dark ? "darkness_infusion" : "purification";
			add(actions, alignment, (dark ? "unique/" : "dominion/") + rite, rite,
					8, PowerEnergy.baseCost(rite), 6, MagicSignificance.MINIMAL);
			result.put(alignment, List.copyOf(actions));
		}
		// Preserve EnumMap order across JVMs so generated checklists and scenario IDs stay stable.
		return Collections.unmodifiableMap(result);
	}

	private static ArtifactActionDefinition routed(ArtifactAlignment alignment, String id,
			ArtifactActionCategory category) {
		String prefix = category == ArtifactActionCategory.ROUTED_POWER ? "innate/" : "crystal/";
		return new ArtifactActionDefinition(prefix + id, id, category, alignment, 1,
				PowerEnergy.baseCost(id), 0, MagicSignificance.MINIMAL);
	}

	private static void addDarkness(List<ArtifactActionDefinition> actions) {
		add(actions, ArtifactAlignment.DARKNESS, "unique/call_hollowed", "call_hollowed",
				1, 18, 400, MagicSignificance.STANDARD);
		add(actions, ArtifactAlignment.DARKNESS, "unique/blight_ground", "blight_ground",
				1, 20, 240, MagicSignificance.STANDARD);
		add(actions, ArtifactAlignment.DARKNESS, "unique/nightfall_dominion", "nightfall_dominion",
				1, 100, 0, MagicSignificance.COSMIC);
	}

	private static void addMagic(List<ArtifactActionDefinition> actions, ArtifactAlignment alignment) {
		boolean dark = alignment == ArtifactAlignment.DARKNESS;
		for (Rite rite : Rite.DIAL) {
			if (dark ? rite == Rite.RECLAIM : rite == Rite.EFFIGY || rite == Rite.SUNDER) continue;
			actions.add(new ArtifactActionDefinition("rite/" + rite.key, rite.key,
					ArtifactActionCategory.ROUTED_RITE, alignment, 1,
					rite.cost, rite.recovery * 20, MagicSignificance.RITUAL));
		}
		for (var book : SpellRegistry.defaults().definitions()) {
			boolean permitted = switch (book.key()) {
				case "book_grimoire_abyssal", "book_grimoire_blight" -> dark;
				case "book_grimoire_wild" -> !dark;
				case "book_grimoire_celestial", "book_grimoire_deep" -> true;
				default -> false;
			};
			if (!permitted) continue;
			for (var spell : book.spells()) {
				actions.add(new ArtifactActionDefinition("spell/" + spell.id(), spell.id(),
						ArtifactActionCategory.ROUTED_SPELL, alignment, 1,
						spell.energyCost(), spell.cooldownTicks(), MagicSignificance.RITUAL));
			}
		}
	}

	private static void addPartisan(List<ArtifactActionDefinition> actions) {
		for (Dominion definition : List.of(
				new Dominion("call_radiant", 1, 18, 400, MagicSignificance.STANDARD),
				new Dominion("consecrate_ground", 2, 20, 240, MagicSignificance.STANDARD),
				new Dominion("covenant_chain", 4, 25, 360, MagicSignificance.STANDARD),
				new Dominion("daybreak_wave", 5, 32, 500, MagicSignificance.RITUAL),
				new Dominion("heaven_gate", 6, 40, 900, MagicSignificance.RITUAL),
				new Dominion("solar_firmament", 8, 60, 1200, MagicSignificance.COSMIC),
				new Dominion("second_dawn", 9, 80, 2400, MagicSignificance.RITUAL),
				new Dominion("host_heaven", 10, 100, 3600, MagicSignificance.COSMIC))) {
			add(actions, ArtifactAlignment.LIGHT, "dominion/" + definition.id, definition.id,
					definition.rank, definition.cost, definition.cooldown, definition.significance);
		}
	}

	private static void add(List<ArtifactActionDefinition> actions, ArtifactAlignment alignment,
			String key, String id, int rank, int cost, int cooldown, MagicSignificance significance) {
		actions.add(new ArtifactActionDefinition(key, id, ArtifactActionCategory.DOMINION,
				alignment, rank, cost, cooldown, significance));
	}

	private record Dominion(String id, int rank, int cost, int cooldown,
			MagicSignificance significance) {
	}
}
