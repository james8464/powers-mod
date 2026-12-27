package com.powers.item.artifact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.powers.power.crystals.CrystalAbilityCatalog;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ArtifactActionCatalogueTest {
	@Test
	void opposedSwordsShareNeutralPowersAndExcludeEachOthersSchools() {
		Set<String> crystalIds = new HashSet<>();
		CrystalAbilityCatalog.defaults().values().forEach(crystalIds::addAll);
		for (var alignment : ArtifactAlignment.values()) {
			boolean dark = alignment == ArtifactAlignment.DARKNESS;
			var actions = ArtifactActionCatalogue.forAlignment(alignment);
			assertEquals(dark ? 58 : 61, actions.size());
			assertEquals(actions.size(), actions.stream().map(ArtifactActionDefinition::key).distinct().count());
			assertEquals(20, actions.stream().filter(a -> a.category() == ArtifactActionCategory.ROUTED_POWER).count());
			Set<String> crystals = new HashSet<>(crystalIds);
			crystals.remove(dark ? "light_crystal" : "dark_crystal");
			assertEquals(crystals, actions.stream().filter(a -> a.category() == ArtifactActionCategory.ROUTED_CRYSTAL)
					.map(ArtifactActionDefinition::abilityId).collect(java.util.stream.Collectors.toSet()));
			for (String key : Set.of("innate/starfall", "innate/plant_healing_acceleration",
					"spell/purification_circle", "spell/hearth_sanctuary", "spell/verdant_tending",
					"rite/reclaim", "crystal/light_crystal", "dominion/host_heaven")) {
				assertEquals(!dark, ArtifactActionCatalogue.find(alignment, key) != null, key);
			}
			for (String key : Set.of("innate/energy_drain", "innate/void_beam", "spell/blood_reading",
					"spell/ward_breaking_ritual", "spell/grave_recall", "spell/dispel", "rite/effigy",
					"rite/sunder", "crystal/dark_crystal", "unique/nightfall_dominion")) {
				assertEquals(dark, ArtifactActionCatalogue.find(alignment, key) != null, key);
			}
			assertTrue(ArtifactActionCatalogue.find(alignment, "innate/gravity_displacement") == null);
		}
	}

	@Test
	void darknessRetainsOnlyItsOwnOriginals() {
		Set<String> keys = ArtifactActionCatalogue.forAlignment(ArtifactAlignment.DARKNESS).stream()
				.filter(action -> action.category() == ArtifactActionCategory.DOMINION)
				.map(ArtifactActionDefinition::key).collect(java.util.stream.Collectors.toSet());
		assertEquals(Set.of("unique/call_hollowed", "unique/blight_ground", "unique/nightfall_dominion",
				"unique/darkness_infusion"), keys);
	}

	@Test
	void everySpellAndRiteResolvesToItsOriginalSchool() {
		var registry = com.powers.magic.MagicActionCatalogue.defaults().snapshot();
		for (var rite : com.powers.power.rites.Rite.DIAL) {
			var entry = route("rite/" + rite.key);
			assertEquals(ArtifactActionCategory.ROUTED_RITE, entry.category());
			assertEquals(rite.school, registry.resolve(entry.key()).value());
			assertEquals(rite.cost, entry.energyCost());
			assertEquals(rite.recovery * 20, entry.baseCooldownTicks());
		}
		for (var book : com.powers.spell.SpellRegistry.defaults().definitions()) {
			for (var spell : book.spells()) {
				var entry = route("spell/" + spell.id());
				assertEquals(ArtifactActionCategory.ROUTED_SPELL, entry.category());
				assertEquals(spell.id(), registry.resolve(entry.key()).value());
				assertEquals(spell.energyCost(), entry.energyCost());
				assertEquals(spell.cooldownTicks(), entry.baseCooldownTicks());
			}
		}
	}

	private static ArtifactActionDefinition route(String key) {
		return ArtifactActionCatalogue.all().stream().filter(action -> action.key().equals(key)).findFirst().orElseThrow();
	}

	@Test
	void lightKeepsEightCuratedPartisanRitesAndPurification() {
		Set<String> ids = ArtifactActionCatalogue.forAlignment(ArtifactAlignment.LIGHT).stream()
				.filter(action -> action.category() == ArtifactActionCategory.DOMINION)
				.map(ArtifactActionDefinition::abilityId).collect(java.util.stream.Collectors.toSet());
		assertEquals(Set.of("call_radiant", "consecrate_ground", "covenant_chain",
				"daybreak_wave", "heaven_gate",
				"solar_firmament", "second_dawn", "host_heaven", "purification"), ids);
	}

	@Test
	void everyActionHasVisibleCostGateAndCooldownMetadata() {
		ArtifactActionCatalogue.all().forEach(action -> {
			assertTrue(action.energyCost() > 0, action.key());
			assertTrue(action.requiredRank() >= 1 && action.requiredRank() <= 10, action.key());
			assertTrue(action.baseCooldownTicks() >= 0, action.key());
		});
	}
}
