package com.powers.network;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** At most one new authoritative control frame per server tick and current session. */
public final class VesselControlSequence {
	private record Frame(long sequence, long tick) { }
	private record Pending(long newest, VesselControlPackets.InputPayload payload) { }
	private final Map<UUID, Pending> pending = new HashMap<>();
	private final Map<UUID, Frame> latest = new HashMap<>();

	/** Preserve a single click if the server receives it between two movement updates in one tick. */
	boolean offer(UUID owner, VesselControlPackets.InputPayload input) {
		if (owner == null || input == null || !input.valid()) return false;
		Frame previous = latest.get(owner);
		if (previous != null && input.sequence() <= previous.sequence()) return false;
		Pending waiting = pending.get(owner);
		if (waiting != null && (input.sequence() <= waiting.newest()
				|| !input.sessionId().equals(waiting.payload().sessionId()))) return false;
		// Keep the aim and equipment from the actual click. Still supersede older sequence numbers.
		var chosen = waiting != null && action(waiting.payload()) && !action(input) ? waiting.payload() : input;
		pending.put(owner, new Pending(input.sequence(), chosen));
		return true;
	}

	private static boolean action(VesselControlPackets.InputPayload input) {
		return input.attackEntityId() != -1 || input.powerSlot() >= 0 || input.useHeld();
	}

	List<UUID> pendingOwners() {
		return pending.isEmpty() ? List.of() : List.copyOf(pending.keySet());
	}

	VesselControlPackets.InputPayload poll(UUID owner, long tick) {
		Pending next = pending.get(owner);
		if (next == null || !accept(owner, next.newest(), tick)) return null;
		pending.remove(owner);
		return next.payload();
	}

	public boolean accept(UUID owner, long sequence, long serverTick) {
		if (owner == null || sequence < 0L || serverTick < 0L) return false;
		Frame previous = latest.get(owner);
		if (previous != null && (sequence <= previous.sequence || serverTick <= previous.tick)) return false;
		latest.put(owner, new Frame(sequence, serverTick));
		return true;
	}

	public void clear(UUID owner) {
		latest.remove(owner);
		pending.remove(owner);
	}

	public void clearAll() {
		latest.clear();
		pending.clear();
	}
}
