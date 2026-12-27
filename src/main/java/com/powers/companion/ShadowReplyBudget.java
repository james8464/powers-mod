package com.powers.companion;

/** Bound actual outstanding work even after the calling player's deadline expires. */
final class ShadowReplyBudget {
	private static final int TARGET_MS = 1600;
	private int outstanding;
	private long estimateMs = 800;

	synchronized boolean reserve() {
		// Always allow one turn so slower hosts can recover after a load spike.
		if (outstanding >= 3 || outstanding > 0 && (outstanding + 1) * estimateMs > TARGET_MS) return false;
		outstanding++;
		return true;
	}

	synchronized void release(long elapsedMs) {
		outstanding--;
		// Back off immediately on slowdown, allow more parallel requests gradually after recovery.
		if (elapsedMs > 0) estimateMs = Math.min(TARGET_MS, Math.max(elapsedMs, (estimateMs + elapsedMs) / 2));
	}
}
