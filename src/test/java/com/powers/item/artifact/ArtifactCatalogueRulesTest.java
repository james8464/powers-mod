package com.powers.item.artifact;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArtifactCatalogueRulesTest {
	@Test
	void eachWeaponShowsOnlyItsSchoolsAndBothPersonalTabs() {
		assertEquals(List.of(ArtifactCatalogueTab.values()), ArtifactCatalogueTab.forActions(
				ArtifactActionCatalogue.forAlignment(ArtifactAlignment.DARKNESS)));
		assertEquals(List.of(ArtifactCatalogueTab.ALL, ArtifactCatalogueTab.INNATE,
				ArtifactCatalogueTab.CRYSTALS, ArtifactCatalogueTab.SWORD,
				ArtifactCatalogueTab.FAVOURITES, ArtifactCatalogueTab.RECENT),
				ArtifactCatalogueTab.forActions(ArtifactActionCatalogue.forAlignment(ArtifactAlignment.LIGHT)));
	}

	@Test
	void nonBlankQuerySearchesGloballyFromTheDefaultFavouritesTab() {
		List<ArtifactActionDefinition> actions = ArtifactActionCatalogue.forAlignment(
				ArtifactAlignment.DARKNESS);
		List<ArtifactActionDefinition> result = ArtifactCatalogueRules.filter(actions,
				ArtifactCatalogueTab.FAVOURITES, List.of("innate/lightning_strike"),
				"invisibility", ArtifactActionDefinition::abilityId);

		assertEquals(List.of("innate/invisibility"), result.stream()
				.map(ArtifactActionDefinition::key).toList());
	}

	@Test
	void virtualSlotsRetainTheReleasedColumnMajorReadingMap() {
		assertEquals(0, ArtifactCatalogueRules.columnForSlot(0, 6));
		assertEquals(5, ArtifactCatalogueRules.rowForSlot(5, 6));
		assertEquals(1, ArtifactCatalogueRules.columnForSlot(6, 6));
		assertEquals(0, ArtifactCatalogueRules.rowForSlot(6, 6));
	}
	@Test
	void searchMatchesLocalizedLabelsStableIdsAndSelectedTab() {
		List<ArtifactActionDefinition> actions = ArtifactActionCatalogue.forAlignment(
				ArtifactAlignment.DARKNESS);
		var lightning = ArtifactCatalogueRules.filter(actions,
				ArtifactActionCategory.ROUTED_POWER, "storm bolt",
				action -> action.abilityId().equals("lightning_strike") ? "Storm Bolt" : "Other");
		assertEquals(List.of("lightning_strike"), lightning.stream()
				.map(ArtifactActionDefinition::abilityId).toList());

		var dominion = ArtifactCatalogueRules.filter(actions,
				ArtifactActionCategory.DOMINION, "nightfall-dominion",
				action -> action.abilityId());
		assertEquals(List.of("nightfall_dominion"), dominion.stream()
				.map(ArtifactActionDefinition::abilityId).toList());
	}

	@Test
	void combatTabsSeparateFavouritesInnateCrystalsAndSwordActions() {
		List<ArtifactActionDefinition> actions = ArtifactActionCatalogue.forAlignment(
				ArtifactAlignment.DARKNESS);
		List<String> favourites = List.of("unique/blight_ground", "innate/lightning_strike");

		assertEquals(List.of("unique/blight_ground", "innate/lightning_strike"),
				ArtifactCatalogueRules.filter(actions, ArtifactCatalogueTab.FAVOURITES,
						favourites, "", ArtifactActionDefinition::abilityId).stream()
						.map(ArtifactActionDefinition::key).toList());
		assertEquals(List.of("innate/lightning_strike", "unique/blight_ground"),
				ArtifactCatalogueRules.filter(actions, ArtifactCatalogueTab.RECENT,
						favourites, List.of("innate/lightning_strike", "unique/blight_ground"),
						"", ArtifactActionDefinition::abilityId).stream()
						.map(ArtifactActionDefinition::key).toList());
		assertTrue(ArtifactCatalogueRules.filter(actions, ArtifactCatalogueTab.INNATE,
				favourites, "", ArtifactActionDefinition::abilityId).stream()
				.allMatch(action -> action.category() == ArtifactActionCategory.ROUTED_POWER));
		assertTrue(ArtifactCatalogueRules.filter(actions, ArtifactCatalogueTab.CRYSTALS,
				favourites, "", ArtifactActionDefinition::abilityId).stream()
				.allMatch(action -> action.category() == ArtifactActionCategory.ROUTED_CRYSTAL));
		assertTrue(ArtifactCatalogueRules.filter(actions, ArtifactCatalogueTab.SWORD,
				favourites, "", ArtifactActionDefinition::abilityId).stream()
				.allMatch(action -> action.category() == ArtifactActionCategory.DOMINION));
	}

	@Test
	void layoutFitsSmallScreensAndExpandsToFourColumns() {
		ArtifactCatalogueRules.Layout compact = ArtifactCatalogueRules.layout(320, 240);
		assertTrue(compact.panelX() >= 8 && compact.panelY() >= 8);
		assertTrue(compact.panelX() + compact.panelWidth() <= 312);
		assertTrue(compact.panelY() + compact.panelHeight() <= 232);
		assertEquals(2, compact.columns());
		assertTrue(compact.visibleCapacity() >= 12);
		assertEquals(3, ArtifactCatalogueRules.layout(512, 288).columns());

		ArtifactCatalogueRules.Layout wide = ArtifactCatalogueRules.layout(1280, 720);
		assertEquals(4, wide.columns());
		assertTrue(wide.visibleCapacity() > compact.visibleCapacity());

		ArtifactCatalogueRules.Layout narrow = ArtifactCatalogueRules.layout(240, 180);
		assertEquals(1, narrow.columns());
		assertTrue(narrow.panelX() >= 4 && narrow.panelY() >= 4);
		assertEquals(1, narrow.columns());
		assertTrue(narrow.panelX() + narrow.panelWidth() <= 236);
		assertTrue(narrow.panelY() + narrow.panelHeight() <= 176);
	}

	@Test
	void lastActionAlwaysClearsTheWheelControls() {
		for (int height = 180; height <= 720; height++) {
			var layout = ArtifactCatalogueRules.layout(320, height);
			int bottom = ArtifactCatalogueRules.LIST_TOP + (layout.rows() - 1) * ArtifactCatalogueRules.ROW_STEP + 18;
			assertTrue(bottom + 4 <= layout.panelHeight() - 47, "Height " + height);
		}
	}

	@Test
	void packedColumnsKeepNamesLegibleAndUseOnlyNeededRowsForBothSwords() {
		for (int width = 240; width <= 900; width++) {
			for (var alignment : List.of(ArtifactAlignment.DARKNESS, ArtifactAlignment.LIGHT)) {
				int count = ArtifactActionCatalogue.forAlignment(alignment).size();
				var layout = ArtifactCatalogueRules.layout(width, 720, count);
				assertTrue(layout.columnWidth() >= 138);
				int right = 8 + layout.columns() * layout.columnWidth()
						+ (layout.columns() - 1) * ArtifactCatalogueRules.COLUMN_GAP;
				assertTrue(right <= layout.panelWidth() - 8);
				assertTrue(layout.visibleCapacity() < count + layout.columns());
				assertTrue(layout.visibleCapacity() >= count || layout.rows() == 20);
			}
		}
	}
}
