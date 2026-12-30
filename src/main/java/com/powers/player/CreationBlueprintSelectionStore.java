package com.powers.player;

import com.powers.power.crystals.CreationBlueprintRegistry;
import com.powers.power.crystals.CreationBlueprintSelection;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Persistent stable-key selection for the Orange Crystal blueprint catalogue. */
public final class CreationBlueprintSelectionStore {
	private CreationBlueprintSelectionStore() { }

	public static String selected(ServerPlayer player, List<String> available) {
		String stored = player.getAttachedOrElse(PlayerPowerAttachments.CREATION_BLUEPRINT_SELECTION, "");
		return CreationBlueprintRegistry.selectedId(stored, available);
	}

	public static boolean select(ServerPlayer player, List<String> available, String id) {
		if (!available.contains(id)) return false;
		player.setAttached(PlayerPowerAttachments.CREATION_BLUEPRINT_SELECTION, id);
		return true;
	}

	public static String advance(ServerPlayer player, List<String> available) {
		String next = CreationBlueprintSelection.next(selected(player, available), available);
		player.setAttached(PlayerPowerAttachments.CREATION_BLUEPRINT_SELECTION, next);
		return next;
	}
}
