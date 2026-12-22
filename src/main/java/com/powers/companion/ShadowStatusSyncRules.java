package com.powers.companion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Change detection and heartbeat cadence for owner Shadow snapshots. */
final class ShadowStatusSyncRules {
	record Snapshot(boolean active, int energy, String stance, boolean revealed,
			boolean suppressed, int recallTicks) {
	}

	private static final int HEARTBEAT_TICKS = 20;

	private final Map<UUID, Sent> lastSent = new HashMap<>();

	boolean publish(UUID owner, Snapshot current, int serverTick) {
		if (!shouldSend(lastSent.get(owner), current, serverTick)) return false;
		lastSent.put(owner, new Sent(current, serverTick));
		return true;
	}

	boolean dismiss(UUID owner) {
		return lastSent.remove(owner) != null;
	}

	void clear() {
		lastSent.clear();
	}

	private record Sent(Snapshot snapshot, int tick) {
	}

	/** Elapsed time also advances for bodies sampled at offsets 1–4 of the five-tick rotation. */
	private static boolean shouldSend(Sent last, Snapshot current, int serverTick) {
		if (last == null) return true;
		Snapshot previous = last.snapshot();
		boolean contextChanged = previous.active() != current.active()
				|| !previous.stance().equals(current.stance())
				|| previous.revealed() != current.revealed()
				|| previous.suppressed() != current.suppressed()
				|| (previous.recallTicks() > 0) != (current.recallTicks() > 0);
		return contextChanged || serverTick - last.tick() >= HEARTBEAT_TICKS;
	}
}
