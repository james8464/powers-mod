package com.powers.power.crystals;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystalDiscoveryProductionBoundaryTest {
	@Test
	void selectorKeepsUnknownControlsSelectableWhileHidingTheirIdentity() throws Exception {
		Path root = Path.of(System.getProperty("user.dir"));
		String screen = Files.readString(root.resolve(
				"src/client/java/com/powers/client/screen/RainbowConvergenceScreen.java"));
		assertTrue(screen.contains("discovered.contains(abilityId) ? abilityId : \"unknown\""));
		assertTrue(screen.contains("!discovered.contains(id)") && screen.contains("crystal_selector.unknown"));
		String wheel = Files.readString(root.resolve(
				"src/client/java/com/powers/client/screen/CastingWheelScreen.java"));
		assertTrue(screen.contains("extends CastingWheelScreen") && wheel.contains("choose(target, false)")
				&& wheel.contains("choose(slot, false)") && screen.contains("String key = modes.get(index(slot))")
				&& screen.contains("pages.start(page) + slot"),
				"unknown modes must remain keyboard/mouse selectable");
		String attachment = Files.readString(root.resolve(
				"src/main/java/com/powers/player/PlayerPowerAttachments.java"));
		assertTrue(attachment.contains("CRYSTAL_DISCOVERIES = persistentMap"));
	}
}
