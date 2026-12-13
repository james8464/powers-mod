package com.powers.companion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowHudRulesTest {
	@Test
	void hudIsOwnerOnlyAndOnlyVisibleForRelevantShadowState() {
		assertTrue(ShadowHudRules.visible(true, true, false));
		assertTrue(ShadowHudRules.visible(true, false, true));
		assertFalse(ShadowHudRules.visible(false, true, true));
		assertFalse(ShadowHudRules.visible(true, false, false));
	}

	@Test
	void localizedLabelsKeepPaddingAndStayInsideBothMargins() {
		for (int screen : new int[]{320, 375, 640, 960}) {
			for (int label = 0; label <= 1200; label++) {
				int panel = ShadowHudRules.panelWidth(screen, label);
				assertTrue(panel >= 117 && panel <= screen - 18);
				assertTrue(panel - 10 >= label || panel == screen - 18);
			}
		}
	}
}
