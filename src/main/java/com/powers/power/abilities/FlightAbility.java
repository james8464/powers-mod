package com.powers.power.abilities;

import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.ToggleAbility;
import com.powers.power.ToggleKeyRules;
import com.powers.power.rites.CombatRites;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Vanilla double-jump, hover, sprint, jump and crouch. Only withdraw permission granted by this toggle. */
public final class FlightAbility extends ToggleAbility {
	private static final int GRANTED = 1;

	public FlightAbility() {
		super(PowersMod.id("flight"), Component.translatable("ability.powers.flight"));
	}

	@Override
	public boolean activateToggleOn(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		tickActive(player, data);
		return true;
	}

	@Override
	public void tickActive(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		grant(player, data, false);
	}

	private static void grant(ServerPlayer player, PlayerPowers.PlayerPowersData data, boolean hovering) {
		var abilities = player.getAbilities();
		if (!FlightRules.grant(player.isSpectator() || player.gameMode().isCreative(), abilities.mayfly)) return;
		data.setFlightSnapshot(GRANTED);
		abilities.mayfly = true;
		if (hovering) abilities.flying = true;
		player.onUpdateAbilities();
	}

	@Override
	public void activateToggleOff(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		if (!CombatRites.active(player, "stormheart")) restore(player);
	}

	/** Hand off permission when another source starts or ends while the player is airborne. */
	public static void externalGrantChanged(ServerPlayer player, boolean enabled, boolean wasFlying) {
		var data = PlayerPowers.get(player);
		if (enabled) {
			if (data.flightSnapshot() == GRANTED) data.setFlightSnapshot(-1);
		} else if (CombatRites.active(player, "stormheart")
				|| ToggleKeyRules.anyOwnsAbility(data.getActiveToggles(), PowersMod.id("flight"))) {
			grant(player, data, wasFlying);
		}
	}

	/** Vanilla saves ability flags, while toggles end on disconnect or respawn. */
	public static void restore(ServerPlayer player) {
		var data = PlayerPowers.get(player);
		boolean granted = data.flightSnapshot() == GRANTED;
		if (!granted) return;
		data.setFlightSnapshot(-1);
		if (!FlightRules.revoke(player.isSpectator() || player.gameMode().isCreative(), granted)) return;
		var abilities = player.getAbilities();
		abilities.mayfly = false;
		abilities.flying = false;
		player.resetFallDistance();
		player.onUpdateAbilities();
	}
}
