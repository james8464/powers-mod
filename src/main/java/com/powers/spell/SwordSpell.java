package com.powers.spell;

import com.powers.PowersMod;
import com.powers.item.ArtifactWeaponManager;
import com.powers.power.Ability;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

/** A spell selected by the blade still uses its grimoire transaction and cooldown. */
public final class SwordSpell extends Ability {
	private final SpellDefinition spell;

	public SwordSpell(String id) {
		super(PowersMod.id("spell/" + id), Component.translatable("spell.powers." + id), 0, false, false);
		spell = SpellCastingManager.registry().definitions().stream().flatMap(book -> book.spells().stream())
				.filter(entry -> entry.id().equals(id)).findFirst().orElseThrow();
	}

	static SpellDefinition selected(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			var alignment = ArtifactWeaponManager.alignment(player.getItemInHand(hand));
			if (alignment == null || !ArtifactWeaponManager.authorized(player, alignment)
					|| !ArtifactWeaponManager.holds(player, alignment)) continue;
			var action = ArtifactWeaponManager.selected(player, alignment);
			if (action != null && action.ability() instanceof SwordSpell route) return route.spell;
		}
		return null;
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
