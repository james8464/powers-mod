package com.powers.mind;

import com.powers.power.abilities.AstralProjectionAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import net.minecraft.server.level.ServerPlayer;

/** A voluntary return by the player on this connection. Never accepts a named target. */
public enum MindReturn {
	RELEASED, RETURNED, UNAVAILABLE;

	public static MindReturn request(ServerPlayer player) {
		ServerPlayer controller = VesselPossessionAbility.controllerOf(player);
		if (controller != null && VesselPossessionAbility.releaseControlledSession(controller)) return RELEASED;
		boolean returned = AstralProjectionAbility.isActive(player.getUUID())
				? AstralProjectionAbility.recall(player)
				: BodyProxyManager.returnToBody(player);
		return returned ? RETURNED : UNAVAILABLE;
	}
}
