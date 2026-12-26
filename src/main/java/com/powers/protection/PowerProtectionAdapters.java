package com.powers.protection;

import com.powers.PowersMod;
import com.powers.power.abilities.VesselPossessionAbility;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Thread-safe registry for optional claim/protection integrations. */
public final class PowerProtectionAdapters {
	private static final CopyOnWriteArrayList<Entry> ENTRIES = new CopyOnWriteArrayList<>();

	private record Entry(String id, int priority, PowerProtectionAdapter adapter) {
	}

	private PowerProtectionAdapters() {
	}

	/** Registers one stable provider identity; duplicate IDs are rejected. */
	public static boolean register(String id, int priority, PowerProtectionAdapter adapter) {
		if (id == null || !id.matches("[a-z0-9_.-]{1,64}") || adapter == null) return false;
		if (ENTRIES.stream().anyMatch(entry -> entry.id().equals(id))) return false;
		ENTRIES.add(new Entry(id, priority, adapter));
		ENTRIES.sort(Comparator.comparingInt(Entry::priority).reversed().thenComparing(Entry::id));
		return true;
	}

	/** Requires unanimous provider approval and fails closed on adapter faults. */
	public static boolean allows(ProtectionQuery query) {
		if (query == null) return false;
		if (ENTRIES.isEmpty()) return true;
		var owner = VesselPossessionAbility.controllerId(query.actor());
		var controllerQuery = owner == null ? null : new ProtectionQuery(
				query.action(), query.level(), query.position(), owner, query.target());
		for (Entry entry : ENTRIES) {
			try {
				if (!entry.adapter().allows(query)) return false;
				if (controllerQuery != null && !entry.adapter().allows(controllerQuery)) return false;
			} catch (RuntimeException | LinkageError failure) {
				PowersMod.LOGGER.error("Protection adapter {} failed closed for {}",
						entry.id(), query.action(), failure);
				return false;
			}
		}
		return true;
	}

	/** Removes one provider by identity for integration lifecycle cleanup. */
	public static boolean unregister(String id) {
		return id != null && ENTRIES.removeIf(entry -> entry.id().equals(id));
	}

	/** Stable provider IDs for diagnostics without leaking claim contents. */
	public static List<String> registeredIds() {
		return ENTRIES.stream().map(Entry::id).toList();
	}

	/** Bounded deterministic identity of the unanimous block-protection policy snapshot. */
	public static long blockWorkPolicyId() {
		long hash = 0xcbf29ce484222325L;
		for (Entry entry : ENTRIES) {
			for (int index = 0; index < entry.id().length(); index++) {
				hash ^= entry.id().charAt(index);
				hash *= 0x100000001b3L;
			}
			hash ^= 0xff;
			hash *= 0x100000001b3L;
		}
		return hash;
	}

	static void clearForTests() {
		ENTRIES.clear();
	}
}
