package com.powers.item.artifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ArtifactScalingRulesTest {
	@Test
	void maxDarknessApotheosisIsInsaneAndStrongerThanMaximumLight() {
		var shadow = ArtifactScalingRules.profile(ArtifactAlignment.DARKNESS, 10);
		var partisan = ArtifactScalingRules.profile(ArtifactAlignment.LIGHT, 10);
		org.junit.jupiter.api.Assertions.assertTrue(shadow.potency() >= 6.0);
		org.junit.jupiter.api.Assertions.assertTrue(shadow.range() >= 2.0);
		org.junit.jupiter.api.Assertions.assertTrue(shadow.duration() >= 2.0);
		org.junit.jupiter.api.Assertions.assertTrue(shadow.potency() > partisan.potency());
		org.junit.jupiter.api.Assertions.assertTrue(shadow.apotheosis());
	}

	@Test
	void artifactScalingIsDiscreteRatherThanLeakingEveryInnateRank() {
		var rankZero = ArtifactScalingRules.profile(ArtifactAlignment.DARKNESS, 0);
		var rankNine = ArtifactScalingRules.profile(ArtifactAlignment.DARKNESS, 9);
		assertEquals(rankZero, rankNine);
		assertFalse(rankNine.apotheosis());
	}

	@Test
	void shadowMeleeSharesVanillaAttackStrengthAndCapsAtDoubleDamage() {
		for (int rank = 0; rank <= 10; rank++) {
			assertEquals(rank, ArtifactScalingRules.shadowMeleeBonus(10, rank), 0.001f);
			assertEquals(rank * .25f, ArtifactScalingRules.shadowMeleeBonus(2.5f, rank), 0.001f);
		}
		assertEquals(10.0f, ArtifactScalingRules.shadowMeleeBonus(10, 100));
		assertEquals(0.0f, ArtifactScalingRules.shadowMeleeBonus(10, -1));
		assertEquals(0.0f, ArtifactScalingRules.shadowMeleeBonus(Float.NaN, 1));
	}
}
