package com.powers.item.artifact;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArtifactCatalogueRulesTest {
	@Test
	void virtualSlotsRetainTheReleasedColumnMajorReadingMap() {
		assertEquals(0, ArtifactCatalogueRules.columnForSlot(0, 6));
		assertEquals(5, ArtifactCatalogueRules.rowForSlot(5, 6));
		assertEquals(1, ArtifactCatalogueRules.columnForSlot(6, 6));
		assertEquals(0, ArtifactCatalogueRules.rowForSlot(6, 6));
	}

	@Test
	void searchMatchesLocalizedLabelsAndQualifiedActionKeys() {
		var model = new ArtifactCatalogueViewModel(1,
				ArtifactActionCatalogue.forAlignment(ArtifactAlignment.DARKNESS), null,
				action -> action.abilityId().equals("lightning_strike") ? "Storm Bolt" : "Other", 2, 8);
		model.setFilter("storm bolt");
		assertEquals(List.of("innate/lightning_strike"), model.visible().stream()
				.map(ArtifactActionDefinition::key).toList());
		model.setFilter("unique/nightfall-dominion");
		assertEquals(List.of("unique/nightfall_dominion"), model.visible().stream()
				.map(ArtifactActionDefinition::key).toList());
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
