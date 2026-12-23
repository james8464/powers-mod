package com.powers.companion;

import com.powers.testing.TestingOverrides;
import com.powers.network.CompanionPackets;
import net.minecraft.server.level.ServerPlayer;

/** Builds authoritative owner-only HUD snapshots at lifecycle boundaries. */
final class ShadowStatusSync {
	private static final ShadowStatusSyncRules STATUS = new ShadowStatusSyncRules();

	private ShadowStatusSync() {
	}

	static boolean mayProceed(ServerPlayer owner, ShadowCompanionData data) {
		if (TestingOverrides.cooldownsDisabled(owner.getUUID())
				|| ShadowManifestationRules.mayRecall(data, owner.level().getGameTime())) return true;
		long remaining = Math.max(0L, data.recallReadyAt() - owner.level().getGameTime());
		publish(owner, new ShadowStatusSyncRules.Snapshot(false, data.energy(),
				data.stance().serializedName(), data.revealed(), false,
				(int) Math.min(Integer.MAX_VALUE, remaining)));
		return false;
	}

	static void active(ServerPlayer owner, ShadowCompanionEntity body) {
		publish(owner, new ShadowStatusSyncRules.Snapshot(true, body.energy(),
				ShadowCompanionStore.get(owner).stance().serializedName(), body.revealed(),
				ShadowMagicState.actionsSuppressed(body), 0));
	}

	static void inactive(ServerPlayer owner) {
		// Only a visible HUD needs dismissal. A disconnected client resets its own cache.
		if (!STATUS.dismiss(owner.getUUID())) return;
		ShadowCompanionData data = ShadowCompanionStore.get(owner);
		CompanionPackets.sendStatus(owner, false, data.energy(),
				data.stance().serializedName(), false, false, 0);
	}

	static void clear() {
		STATUS.clear();
	}

	private static void publish(ServerPlayer owner, ShadowStatusSyncRules.Snapshot snapshot) {
		int tick = owner.level().getServer().getTickCount();
		if (!STATUS.publish(owner.getUUID(), snapshot, tick)) return;
		CompanionPackets.sendStatus(owner, snapshot.active(), snapshot.energy(), snapshot.stance(),
				snapshot.revealed(), snapshot.suppressed(), snapshot.recallTicks());
	}
}
