package com.powers.companion;

import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Owner-only view of an existing tracked body. The server keeps the player's physics, reach and damage local. */
public final class ShadowSight {
	private ShadowSight() {}

	public static boolean active(ServerPlayer owner) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		return session != null && session.viewing != null;
	}

	/** Aim only through the current owner's own eyes, with server-side occlusion. */
	public static LivingEntity target(ServerPlayer owner, ShadowCompanionEntity body) {
		var session = PrivateCompanionManager.session(owner.getUUID());
		return session != null && session.viewing == body && canWatch(owner, body)
				? ShadowSenses.sightTarget(body) : null;
	}

	static String change(ServerPlayer owner, PrivateCompanionSession session, boolean end) {
		if (session != null && session.viewing != null) {
			close(owner, session);
			return "Your eyes are yours again.";
		}
		if (end) return "You already see through your own eyes.";
		if (session == null || session.body == null) return "Call me to your side first.";
		if (ShadowMagicState.blockedNow(owner, session.body)) return ShadowBattleMemory.suppression(owner);
		if (!canWatch(owner, session.body)) return "Come closer. I can’t lend you my eyes across that divide.";
		session.viewing = session.body;
		session.resendView = session.body.tickCount < 4;
		if (owner.connection != null) {
			// ServerPlayer.setCamera also relocates the player. Only switch the owner's rendered viewpoint.
			owner.connection.send(new ClientboundSetCameraPacket(session.body));
		}
		return "Look through my eyes. Your flesh stays behind. Crouch to return.";
	}

	private static boolean canWatch(ServerPlayer owner, ShadowCompanionEntity shadow) {
		return shadow != null && owner.isAlive() && !owner.isSpectator() && owner.getCamera() == owner
				&& owner.getUUID().equals(shadow.ownerId()) && owner.level() == shadow.level()
				&& shadow.isAlive() && !shadow.isRemoved() && owner.distanceToSqr(shadow) <= 32 * 32
				&& !ShadowMagicState.actionsSuppressed(shadow);
	}

	static void tick(ServerPlayer owner, PrivateCompanionSession session) {
		if (session.viewing == null) return;
		if (session.body != session.viewing || !canWatch(owner, session.body)
				|| owner.isShiftKeyDown() || owner.hurtTime > 0) {
			close(owner, session);
		} else if (session.resendView && session.body.tickCount >= 4 && owner.connection != null) {
			// A first-order manifestation can arrive before vanilla entity tracking starts.
			session.resendView = false;
			owner.connection.send(new ClientboundSetCameraPacket(session.body));
		}
	}

	static void close(ServerPlayer owner, PrivateCompanionSession session) {
		if (session == null || session.viewing == null) return;
		session.viewing = null;
		if (owner.connection != null && owner.getCamera() == owner && !owner.isRemoved()) {
			owner.connection.send(new ClientboundSetCameraPacket(owner));
		}
	}
}
