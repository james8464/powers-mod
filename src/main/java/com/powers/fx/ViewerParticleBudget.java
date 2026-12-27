package com.powers.fx;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Counts particles after recipient expansion, enforcing both a server-wide and
 * per-viewer ceiling. This prevents a nominal ten-particle burst from becoming
 * an unaccounted ten-times-player-count network spike.
 */
public final class ViewerParticleBudget {
	private final int serverLimit;
	private final int viewerLimit;
	private final double rangeSquared;
	private final Map<ViewerIdentity, Integer> viewerUse = new HashMap<>();
	private long tick = Long.MIN_VALUE;
	private int serverUse;

	public ViewerParticleBudget(int serverLimit, int viewerLimit, double range) {
		this.serverLimit = Math.max(1, serverLimit);
		this.viewerLimit = Math.max(1, viewerLimit);
		if (!Double.isFinite(range) || range <= 0.0) {
			throw new IllegalArgumentException("Particle range must be finite and positive");
		}
		this.rangeSquared = range * range;
	}

	/** Returns the number that may actually be sent to this recipient. */
	public int claim(long currentTick, UUID viewer, int requested, double distanceSquared) {
		return claim(currentTick, viewer, 0, requested, distanceSquared);
	}

	/** Distinguishes simultaneous connections even when a test or proxy reuses a profile UUID. */
	public int claim(long currentTick, UUID viewer, int sessionId,
			int requested, double distanceSquared) {
		Objects.requireNonNull(viewer, "viewer");
		if (exhausted(currentTick) || requested <= 0 || !Double.isFinite(distanceSquared) || distanceSquared > rangeSquared) return 0;
		ViewerIdentity identity = new ViewerIdentity(viewer, sessionId);
		int usedByViewer = viewerUse.getOrDefault(identity, 0);
		int granted = Math.min(requested,
				Math.min(serverLimit - serverUse, viewerLimit - usedByViewer));
		if (granted <= 0) return 0;
		serverUse += granted;
		viewerUse.put(identity, usedByViewer + granted);
		return granted;
	}

	/** Once exhausted, no subsequent ordinary particle recipient can receive samples this tick. */
	boolean exhausted(long currentTick) {
		if (tick != currentTick) {
			tick = currentTick;
			serverUse = 0;
			viewerUse.clear();
		}
		return serverUse >= serverLimit;
	}

	int serverUsed() {
		return serverUse;
	}

	int viewerUsed(UUID viewer) {
		return viewerUse.entrySet().stream()
				.filter(entry -> entry.getKey().profileId().equals(viewer))
				.mapToInt(Map.Entry::getValue).sum();
	}

	int serverLimit() {
		return serverLimit;
	}

	int viewerLimit() {
		return viewerLimit;
	}

	private record ViewerIdentity(UUID profileId, int sessionId) { }
}
