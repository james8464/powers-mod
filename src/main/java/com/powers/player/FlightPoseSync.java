package com.powers.player;

import net.minecraft.world.entity.player.Player;

/** Publishes only changes in forward cruise speed to players tracking a pilot. */
public final class FlightPoseSync {
	private FlightPoseSync() {}

	/** Returns zero for a stationary or untracked pilot. */
	public static int band(Player player) {
		return player.getAttachedOrElse(PlayerPowerAttachments.FLIGHT_POSE, 0);
	}

	/** Removes the transient attachment on landing or deactivation. */
	public static void update(net.minecraft.server.level.ServerPlayer player, int band) {
		if (band == band(player)) return;
		if (band == 0) player.removeAttached(PlayerPowerAttachments.FLIGHT_POSE);
		else player.setAttached(PlayerPowerAttachments.FLIGHT_POSE, band);
	}
}
