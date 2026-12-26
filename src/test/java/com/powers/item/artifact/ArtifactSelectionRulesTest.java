package com.powers.item.artifact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ArtifactSelectionRulesTest {
	@Test
	void selectionMustBelongToTheHeldAlignmentAndMeetRank() {
		var dark = ArtifactActionCatalogue.find(
				ArtifactAlignment.DARKNESS, "unique/nightfall_dominion");
		assertTrue(ArtifactSelectionRules.maySelect(dark, ArtifactAlignment.DARKNESS, 10));
		assertFalse(ArtifactSelectionRules.maySelect(dark, ArtifactAlignment.LIGHT, 10));
		for (var action : ArtifactActionCatalogue.forAlignment(ArtifactAlignment.DARKNESS)) {
			assertEquals(!action.key().equals("unique/darkness_infusion"),
					ArtifactSelectionRules.maySelect(action, ArtifactAlignment.DARKNESS, 1), action.key());
			assertFalse(ArtifactSelectionRules.maySelect(action, ArtifactAlignment.DARKNESS, 0), action.key());
		}
		var light = ArtifactActionCatalogue.find(ArtifactAlignment.LIGHT, "dominion/host_heaven");
		assertFalse(ArtifactSelectionRules.maySelect(light, ArtifactAlignment.LIGHT, 9));
		assertTrue(ArtifactSelectionRules.maySelect(light, ArtifactAlignment.LIGHT, 10));
		assertFalse(ArtifactSelectionRules.maySelect(null, ArtifactAlignment.DARKNESS, 10));
	}

	@Test
	void conversionRitesHaveIndependentRankGatesAndStableWheelKeys() {
		var registry = com.powers.magic.MagicActionCatalogue.defaults().snapshot();
		for (var alignment : ArtifactAlignment.values()) {
			boolean dark = alignment == ArtifactAlignment.DARKNESS;
			var other = dark ? ArtifactAlignment.LIGHT : ArtifactAlignment.DARKNESS;
			String key = dark ? "unique/darkness_infusion" : "dominion/purification";
			var action = ArtifactActionCatalogue.find(alignment, key);
			assertEquals(action.abilityId(), registry.resolve(key).value());
			var strike = registry.definition(registry.resolve(key));
			assertEquals(com.powers.magic.ActionTargetContract.PLAYER_PARTICIPANT, strike.targetContract());
			assertFalse(strike.genericCeremony());
			assertEquals(action.energyCost(), strike.baseEnergy());
			assertEquals(action.baseCooldownTicks(), strike.baseCooldownTicks());
			assertEquals(12, action.energyCost());
			assertEquals(6, action.baseCooldownTicks());
			assertTrue(ArtifactActionCatalogue.find(other, key) == null);
			assertFalse(ArtifactSelectionRules.maySelect(action, other, 10));
			for (int rank = 0; rank <= 10; rank++) {
				assertEquals(rank >= 8, ArtifactSelectionRules.maySelect(action, alignment, rank));
				assertEquals(key, ArtifactSelectionMigration.migrate(alignment, key, rank));
			}
			var all = ArtifactActionCatalogue.forAlignment(alignment);
			var saved = ArtifactFavouriteRules.assign(ArtifactFavouriteRules.defaults(all, 8, key), 4, key);
			assertEquals(saved, ArtifactFavouriteRules.reconcile(saved, all, alignment, 7, key));
		}
	}

	@Test
	void cyclingWrapsAndSkipsActionsAboveTheHeldArtifactsRank() {
		var actions = ArtifactActionCatalogue.forAlignment(ArtifactAlignment.LIGHT);
		String lastRankOne = actions.stream().filter(action -> action.requiredRank() <= 1)
				.reduce((first, second) -> second).orElseThrow().key();
		assertEquals(actions.getFirst().key(), ArtifactSelectionRules.cycleKey(
				actions, lastRankOne, ArtifactAlignment.LIGHT, 1, 1));
		assertEquals(lastRankOne, ArtifactSelectionRules.cycleKey(
				actions, actions.getFirst().key(), ArtifactAlignment.LIGHT, 1, -1));
		assertEquals(actions.getFirst().key(), ArtifactSelectionRules.cycleKey(
				actions, "malformed", ArtifactAlignment.LIGHT, 1, 1));
	}
}
