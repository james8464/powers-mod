package com.powers.client;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KingdomDefenderRendererTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void successiveWatchesDoNotShareHelmParts() {
		var model = new KingdomDefenderRenderer.Model();
		var state = new KingdomDefenderRenderer.State();
		state.ageScale = state.scale = 1;
		for (var kingdom : ColourKingdom.ALL) {
			state.kingdom = kingdom.ordinal();
			model.setupAnim(state);
			for (var other : ColourKingdom.ALL) {
				assertEquals(kingdom == other, model.head.getChild("crest_" + other.ordinal()).visible);
			}
		}
	}
}
