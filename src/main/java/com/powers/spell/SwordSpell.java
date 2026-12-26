package com.powers.spell;

import com.powers.PowersMod;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.power.Ability;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** A spell selected by the blade still uses its grimoire transaction and cooldown. */
public final class SwordSpell extends Ability {
	private final SpellDefinition spell;

	public SwordSpell(String id) {
		super(PowersMod.id("spell/" + id), Component.translatable("spell.powers." + id), 0, false, false);
		spell = SpellCastingManager.registry().definitions().stream().flatMap(book -> book.spells().stream())
				.filter(entry -> entry.id().equals(id)).findFirst().orElseThrow();
	}

	static SpellDefinition selected(ServerPlayer player) {
		if (!ArtifactWeaponManager.holds(player, ArtifactAlignment.DARKNESS)
				|| !ArtifactWeaponManager.authorized(player, ArtifactAlignment.DARKNESS)) return null;
		var action = ArtifactWeaponManager.selected(player, ArtifactAlignment.DARKNESS);
		return action != null && action.ability() instanceof SwordSpell route ? route.spell : null;
	}

	public boolean cast(ServerPlayer player) {
		return selected(player) == spell && SpellCastingManager.useSword(player, spell);
	}

	public int remaining(ServerPlayer player) {
		return SpellCastingManager.remaining(player, spell);
	}

	public boolean channeling(ServerPlayer player) {
		return SpellCastingManager.channelingSword(player, spell);
	}
}
