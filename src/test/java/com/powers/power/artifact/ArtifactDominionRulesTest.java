package com.powers.power.artifact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactAlignment;
import org.junit.jupiter.api.Test;

class ArtifactDominionRulesTest {
	@Test
	void globalFieldAndGuardianCapsRemainFiniteAtCooldownFreeRank() {
		assertTrue(ArtifactDominionRules.mayStartField(3, false));
		assertFalse(ArtifactDominionRules.mayStartField(4, false));
		assertTrue(ArtifactDominionRules.mayStartField(4, true));
		assertEquals(4, ArtifactDominionRules.guardiansToSpawn(12, 0, false));
		assertEquals(2, ArtifactDominionRules.guardiansToSpawn(12, 0, true));
		assertEquals(0, ArtifactDominionRules.guardiansToSpawn(12, 4, false));
		assertTrue(ArtifactDominionRules.guardianCanLoad(63, 3, false));
		assertFalse(ArtifactDominionRules.guardianCanLoad(64, 0, false));
		assertFalse(ArtifactDominionRules.guardianCanLoad(10, 4, false));
		assertFalse(ArtifactDominionRules.guardianCanLoad(10, 2, true));
	}

	@Test
	void relicsRequireTheirOwnAlignment() {
		for (String id : java.util.List.of("call_radiant", "consecrate_ground", "covenant_chain",
				"daybreak_wave", "heaven_gate", "solar_firmament", "second_dawn", "host_heaven")) {
			var action = ArtifactActionCatalogue.find(ArtifactAlignment.LIGHT, "dominion/" + id);
			var binding = ArtifactDominionRules.Binding.of(action);
			assertEquals(ArtifactAlignment.LIGHT, binding.source(), id);
			assertEquals(ArtifactAlignment.LIGHT, binding.effect(), id);
			org.junit.jupiter.api.Assertions.assertNull(ArtifactActionCatalogue.find(ArtifactAlignment.DARKNESS, action.key()));
		}
		for (String id : java.util.List.of("call_hollowed", "blight_ground")) {
			var binding = ArtifactDominionRules.Binding.of(ArtifactActionCatalogue.find(
					ArtifactAlignment.DARKNESS, "unique/" + id));
			assertEquals(ArtifactAlignment.DARKNESS, binding.effect(), id);
		}
	}

	@Test
	void opposedDeathWardsHaveDifferentRestorationProfiles() {
		assertEquals(35.0F, ArtifactDominionRules.restoredHealth(
				ArtifactAlignment.DARKNESS, 100.0F));
		assertEquals(45.0F, ArtifactDominionRules.restoredHealth(
				ArtifactAlignment.LIGHT, 100.0F));
	}

	@Test
	void deathWardExpiresAtItsExactDeadline() {
		assertTrue(ArtifactDominionRules.wardActive(99L, 100L));
		assertFalse(ArtifactDominionRules.wardActive(100L, 100L));
		assertFalse(ArtifactDominionRules.wardActive(101L, 100L));
	}

	@Test
	void failedGuardianSummonsStillRespectTheRetryInterval() {
		assertFalse(ArtifactDominionRules.guardianAttemptReady(1_199L, 1_000L, 200));
		assertTrue(ArtifactDominionRules.guardianAttemptReady(1_200L, 1_000L, 200));
		assertFalse(ArtifactDominionRules.guardianAttemptReady(999L, 1_000L, 200));
	}
}
