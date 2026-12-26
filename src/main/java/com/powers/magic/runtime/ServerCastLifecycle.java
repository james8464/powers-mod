package com.powers.magic.runtime;

import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Minecraft adapter that revalidates the physical owner of a delayed cast. */
public final class ServerCastLifecycle {
	private ServerCastLifecycle() {
	}

	/** Check the equipped power only for innate casts. Other sources retain their own authority. */
	public static boolean mayContinue(ServerPlayer player, CastSource source, Identifier powerId) {
		if (player == null || player.isRemoved() || !player.isAlive() || source == null) return false;
		if (source != CastSource.INNATE) return mayContinue(player, source, false);
		var data = PlayerPowers.get(player);
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			var power = data.getPower(slot);
			if (power != null && power.id().equals(powerId)) return true;
		}
		return false;
	}

	public static boolean mayContinue(ServerPlayer player, CastSource source, boolean innateOwned) {
		if (player == null || player.isRemoved() || !player.isAlive()) return false;
		if (source != CastSource.ARTIFACT) {
			return CastLifecycleOwnership.mayContinue(source, innateOwned, false, false);
		}
		boolean darknessCarried = ArtifactWeaponManager.carries(player, ArtifactAlignment.DARKNESS);
		boolean lightCarried = ArtifactWeaponManager.carries(player, ArtifactAlignment.LIGHT);
		boolean artifactOwned = darknessCarried || lightCarried;
		boolean artifactAuthorized = darknessCarried
				&& ArtifactWeaponManager.authorized(player, ArtifactAlignment.DARKNESS)
				|| lightCarried && ArtifactWeaponManager.authorized(player, ArtifactAlignment.LIGHT);
		return CastLifecycleOwnership.mayContinue(
				source, innateOwned, artifactOwned, artifactAuthorized);
	}
}
