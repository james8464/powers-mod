package com.powers.progression;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankPresentationTest {
	@Test
	void lockedTitlesShowBothRoutesAndOnlyMissingParents() {
		var root = new RankNode("root", 0, "origin", "Dormant", List.of(), true);
		var leaf = new RankNode("leaf", 1, "motion", "Wind", List.of("root"), false);
		var graph = new RankGraph(List.of(root, leaf));
		String light = RankPresentation.requirements(leaf, graph, java.util.Set.of(), 0, false);
		assertTrue(light.contains("Awaken Dormant first."));
		assertTrue(light.contains("100 casts, 10 power kills\nor 75 casts, 1 boss kill"));
		String dark = RankPresentation.requirements(leaf, graph, java.util.Set.of("root"), 0, true);
		assertTrue(dark.contains("25 passive mobs\nor 10 villagers"));
		assertEquals("", RankPresentation.requirements(leaf, graph, java.util.Set.of("root"), 1, false));
	}

	@Test
	void mazeDescribesRealTransformationsInsteadOfRetiredPercentPerks() {
		RankNode motion = new RankNode("motion", 3, "motion", "Wind-Touched",
				List.of(), false, List.of());
		RankNode legacy = new RankNode("legacy_4", 4, "origin", "Adept",
				List.of(), true, List.of());

		assertEquals("Second Step · kinetic movement transformation",
				RankPresentation.summary(motion));
		assertTrue(RankPresentation.summary(legacy).contains("Innate tier 4"));
		assertTrue(!RankPresentation.summary(legacy).contains("%"));
	}

	@Test
	void readableScaleFitsLongLabelsWithoutVanishing() {
		assertEquals(1.0F, RankPresentation.readableScale(70, 60));
		assertEquals(0.7F, RankPresentation.readableScale(70, 100));
		assertEquals(0.55F, RankPresentation.readableScale(40, 200));
	}
}
