package com.powers.command;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.testing.TestingOverrides;
import net.minecraft.server.level.ServerPlayer;

/** Applies the testing session and refreshes the player's real or temporary profile. */
final class TestingAccess {
	private TestingAccess() {}

	static void setAccess(ServerPlayer player, boolean enabled) {
		TestingOverrides.setUnrestricted(player.getUUID(), enabled);
		com.powers.player.SkillSystem.refreshPrefix(player);
		if (enabled) {
			refillPlayer(player);
		} else {
			PlayerPowers.get(player).reconcileAffinity(player);
			PowersPackets.syncTo(player);
		}
	}

	static void refillPlayer(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		data.forceRestoreEnergy();
		data.clearCooldowns();
		PowersPackets.syncTo(player);
	}
}
