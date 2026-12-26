package com.powers.hud;

/** Semantic procedural glyph families shared by HUD and artifact interfaces. */
public enum AbilityGlyphStyle {
	EMPTY,
	LIGHTNING,
	FLAME,
	AIR,
	TIME,
	FROST,
	SHADOW,
	HEALING,
	SPEED,
	SHIELD,
	SUMMON,
	GROUND,
	CROWN,
	STAR,
	BEAM,
	SIZE,
	GENERIC;

	public static AbilityGlyphStyle forAbility(String abilityId) {
		if (abilityId == null || abilityId.isBlank()) return EMPTY;
		if (abilityId.endsWith("forcefield")) return SHIELD;
		if (abilityId.endsWith("call_hollowed") || abilityId.endsWith("call_radiant")) return SUMMON;
		if (abilityId.endsWith("blight_ground") || abilityId.endsWith("consecrate_ground")) return GROUND;
		if (abilityId.endsWith("nightfall_dominion") || abilityId.endsWith("host_heaven")) return CROWN;
		if (abilityId.endsWith("purification")) return HEALING;
		if (abilityId.endsWith("starfall")) return STAR;
		if (abilityId.endsWith("energy_beam")) return BEAM;
		if (abilityId.endsWith("size_shift") || abilityId.endsWith("size_morph")) return SIZE;
		if (abilityId.contains("lightning") || abilityId.contains("thunder")) return LIGHTNING;
		if (abilityId.contains("fire") || abilityId.contains("campfire")) return FLAME;
		if (abilityId.contains("flight") || abilityId.contains("breezy")) return AIR;
		if (abilityId.contains("time") || abilityId.contains("chrono")) return TIME;
		if (abilityId.contains("ice") || abilityId.contains("frost")) return FROST;
		if (abilityId.contains("shadow") || abilityId.contains("void")
				|| abilityId.contains("invisibility") || abilityId.contains("darkness")) return SHADOW;
		if (abilityId.contains("plant") || abilityId.contains("health")
				|| abilityId.contains("healing") || abilityId.contains("bloom")) return HEALING;
		if (abilityId.contains("speed") || abilityId.contains("stride")) return SPEED;
		return GENERIC;
	}
}
