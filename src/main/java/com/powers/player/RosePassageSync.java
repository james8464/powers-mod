package com.powers.player;

import com.powers.PowersMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Transient presentation flag. The server's realm memory alone authorizes travel. */
public final class RosePassageSync {
	private static final AttachmentType<Boolean> OPEN = AttachmentRegistry.create(
			PowersMod.id("rose_passage_veil"), builder -> builder.syncWith(
					ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));

	private RosePassageSync() {}

	/** Both logical sides register the same visibility flag during initialization. */
	public static void initialize() {}

	/** True when this player can see the veil at the Rose Gate. */
	public static boolean offered(Player player) {
		return player.getAttachedOrElse(OPEN, false);
	}

	/** Only the traveller receives changes to the veil. */
	public static void update(ServerPlayer player, boolean offered) {
		if (offered == offered(player)) return;
		if (offered) player.setAttached(OPEN, true);
		else player.removeAttached(OPEN);
	}
}
