package com.powers.realm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstVesselArchiveTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void aRealBookExplainsAllSevenCrystalsAndTheirTransformation() {
		var book = FirstVesselArchive.content();
		assertNotNull(book);
		StringBuilder text = new StringBuilder();
		for (var page : book.pages()) {
			String leaf = page.raw().getString();
			assertTrue(leaf.length() <= 232, leaf);
			text.append(leaf);
		}
		for (String name : new String[]{"Red | Inferno", "Orange | Making", "Yellow | Size Shift",
				"Green | Life Bloom", "Blue | Stolen hours", "Indigo | The Crossing", "Violet | Soul Link",
				"Rainbow | The Vessel", "The Unseen", "The Eighth Shadow", "/powers bellwake"}) {
			assertTrue(text.toString().contains(name), name);
		}
	}
}
