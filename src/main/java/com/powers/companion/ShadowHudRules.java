package com.powers.companion;

/** Pure relevance gate for the contextual owner-only Shadow HUD. */
public final class ShadowHudRules {
	private ShadowHudRules() {
	}

	public static boolean visible(boolean owner, boolean active, boolean recallCoolingDown) {
		return owner && (active || recallCoolingDown);
	}

	public static int panelWidth(int screen, int textWidth) {
		return Math.min(Math.max(117, textWidth + 10), Math.max(10, screen - 18));
	}
}
