package com.powers.client;

import com.powers.item.artifact.ArtifactAlignment;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientActionRegistryTest {
	@AfterEach
	void reset() {
		ClientActionRegistry.reset();
	}

	@Test
	void reorderedOlderMenusCannotRegressRevisionOrArtifactSelection() {
		ClientActionRegistry.acceptArtifact(12L, "darkness", "innate/fireball");
		ClientActionRegistry.acceptArtifact(11L, "darkness", "innate/lightning_strike");
		ClientActionRegistry.acceptArtifact(13L, "unknown", "rite/horizon");
		assertEquals(12L, ClientActionRegistry.revision());
		assertEquals("innate/fireball", ClientActionRegistry.artifactActionKey(ArtifactAlignment.DARKNESS));
	}

	@Test
	void scrollingAndSwitchingHeldWeaponsRetainSeparateServerSelections() {
		ClientActionRegistry.acceptArtifact(12L, "darkness", "innate/fireball");
		ClientActionRegistry.acceptArtifact(12L, "light", "dominion/call_radiant");
		ClientActionRegistry.acceptArtifact(12L, "darkness", "spell/soul_compass");
		assertEquals("spell/soul_compass", ClientActionRegistry.artifactActionKey(ArtifactAlignment.DARKNESS));
		assertEquals("dominion/call_radiant", ClientActionRegistry.artifactActionKey(ArtifactAlignment.LIGHT));
		ClientActionRegistry.reset();
		assertEquals("", ClientActionRegistry.artifactActionKey(ArtifactAlignment.DARKNESS));
		assertEquals("", ClientActionRegistry.artifactActionKey(ArtifactAlignment.LIGHT));
	}
}
