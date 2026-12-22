package com.powers.hud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbilityGlyphStyleTest {
	@Test
	void defaultWheelSlotsRemainDistinctWithoutLabels() {
		for (var wheel : java.util.List.of(
				"lightning_strike fireball time_shift forcefield flight call_hollowed blight_ground nightfall_dominion",
				"lightning_strike starfall energy_beam forcefield plant_healing_acceleration call_radiant consecrate_ground host_heaven")) {
			var styles = java.util.EnumSet.noneOf(AbilityGlyphStyle.class);
			for (String id : wheel.split(" ")) styles.add(AbilityGlyphStyle.forAbility("powers:" + id));
			assertEquals(8, styles.size());
			org.junit.jupiter.api.Assertions.assertFalse(styles.contains(AbilityGlyphStyle.GENERIC));
		}
	}

	@Test
	void semanticIdsResolveToReusableGlyphFamilies() {
		assertEquals(AbilityGlyphStyle.LIGHTNING, AbilityGlyphStyle.forAbility("lightning_strike"));
		assertEquals(AbilityGlyphStyle.FLAME, AbilityGlyphStyle.forAbility("fireball"));
		assertEquals(AbilityGlyphStyle.FROST, AbilityGlyphStyle.forAbility("ice_manipulation"));
		assertEquals(AbilityGlyphStyle.SHADOW, AbilityGlyphStyle.forAbility("void_beam"));
		assertEquals(AbilityGlyphStyle.GENERIC, AbilityGlyphStyle.forAbility("unknown_rite"));
		assertEquals(AbilityGlyphStyle.EMPTY, AbilityGlyphStyle.forAbility(null));
	}
}
