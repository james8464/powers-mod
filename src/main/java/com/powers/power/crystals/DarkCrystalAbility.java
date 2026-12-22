package com.powers.power.crystals;

import com.powers.fx.CastPalette;
import com.powers.PowersMod;

/** Opens the shadow mindscape while its traveller's vulnerable body remains behind. */
public final class DarkCrystalAbility extends MindscapeCrystalAbility {
	public DarkCrystalAbility() {
		super("dark_crystal", "dark_realm", PowersMod.StormTheme.DARK, CastPalette.DARK, 0.4f);
	}
}
