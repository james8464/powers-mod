package com.powers.power.crystals;

import com.powers.fx.CastPalette;
import com.powers.PowersMod;
import com.powers.player.SkillSystem;
import com.powers.testing.TestingOverrides;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Opens the shadow mindscape while its traveller's vulnerable body remains behind. */
public final class DarkCrystalAbility extends MindscapeCrystalAbility {
	/** Only the guide must bear Darkness. Passengers and returning travellers need no allegiance. */
	static boolean mayOpen(ServerPlayer guide, ResourceKey<Level> destination) {
		return !SkillSystem.isDarkRealm(destination) || SkillSystem.hasDarknessTag(guide)
				|| TestingOverrides.unrestricted(guide.getUUID());
	}

	public DarkCrystalAbility() {
		super("dark_crystal", "dark_realm", PowersMod.StormTheme.DARK, CastPalette.DARK, 0.4f);
	}
}
