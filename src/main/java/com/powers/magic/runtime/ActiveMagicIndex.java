package com.powers.magic.runtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Server-thread-owned spatial index for active magic. Horizontal cells mirror
 * Minecraft's chunk-oriented lookup while an exact three-dimensional sphere
 * test filters candidates. Reverse maps make player and server cleanup
 * deterministic rather than relying on a future expiry scan.
 */
public final class ActiveMagicIndex {
	private record CellKey(String dimension, int x, int z) {
	}

	// A sphere covers a rectangular range of horizontal cells. Retain only its four bounds.
	private record Coverage(String dimension, int minX, int maxX, int minZ, int maxZ) {
	}

	// Cells share one stable handle per cast. Moving it within its cells updates
	// every reader without another hash lookup per candidate or a change of order.
	private static final class Entry {
		private MagicPresence presence;
		private Coverage coverage;

		Entry(MagicPresence presence, Coverage coverage) {
			this.presence = presence;
			this.coverage = coverage;
		}
	}

	private final int cellSize;
	private final Map<CellKey, Set<Entry>> cells = new HashMap<>();
	private final Map<MagicPresenceId, Entry> presences = new HashMap<>();
	private final Map<UUID, Set<MagicPresenceId>> byOwner = new HashMap<>();
	private final TreeMap<Long, Set<MagicPresenceId>> byExpiry = new TreeMap<>();

	/**
	 * Creates an index whose cells have the supplied horizontal block size.
	 * Sixteen aligns with chunks and is the production default.
	 */
	public ActiveMagicIndex(int cellSize) {
		if (cellSize <= 0 || cellSize > 128) {
			throw new IllegalArgumentException("Cell size must be within 1..128");
		}
		this.cellSize = cellSize;
	}

	/** Registers a new presence and rejects accidental owner-token reuse. */
	public void register(MagicPresence presence) {
		Objects.requireNonNull(presence, "presence");
		var entry = new Entry(presence, coverage(presence.dimension(), presence.anchor(), presence.radius()));
		if (presences.putIfAbsent(presence.id(), entry) != null) {
			throw new IllegalArgumentException("Duplicate magic presence: " + presence.id());
		}
		addCellMembership(entry);
		byOwner.computeIfAbsent(presence.owner(), ignored -> new LinkedHashSet<>()).add(presence.id());
		scheduleExpiry(presence.id(), presence.expiresAt());
	}

	/**
	 * Moves a registered presence atomically between cells. Returns false when
	 * the token no longer exists, allowing entity-removal races to end quietly.
	 */
	public boolean move(MagicPresenceId id, String dimension, PresenceAnchor anchor) {
		Objects.requireNonNull(id, "id");
		Entry current = presences.get(id);
		if (current == null) return false;
		return replace(current, current.presence.moved(dimension, anchor));
	}

	/** Reanchors a residue to a physical object and adopts its authoritative expiry. */
	public boolean rebind(MagicPresenceId id, String dimension, PresenceAnchor anchor, long expiresAt) {
		Objects.requireNonNull(id, "id");
		Entry current = presences.get(id);
		if (current == null) return false;
		return replace(current, current.presence.rebound(dimension, anchor, expiresAt));
	}

	private boolean replace(Entry entry, MagicPresence moved) {
		MagicPresenceId id = moved.id();
		MagicPresence previous = entry.presence;
		Coverage next = coverage(moved.dimension(), moved.anchor(), moved.radius());
		if (!next.equals(entry.coverage)) {
			removeCellMembership(entry);
			entry.coverage = next;
			addCellMembership(entry);
		}
		if (previous.expiresAt() != moved.expiresAt()) {
			unscheduleExpiry(id, previous.expiresAt());
			scheduleExpiry(id, moved.expiresAt());
		}
		entry.presence = moved;
		return true;
	}

	/**
	 * Returns live presences whose spheres intersect the query sphere. Expired
	 * state is removed before lookup, making reads authoritative for the tick.
	 */
	public List<MagicPresence> nearby(String dimension, double x, double y, double z,
			double radius, long gameTime) {
		Objects.requireNonNull(dimension, "dimension");
		PresenceAnchor query = PresenceAnchor.fixed(x, y, z);
		if (!Double.isFinite(radius) || radius < 0.0 || radius > 128.0) {
			throw new IllegalArgumentException("Query radius must be finite and within 0..128");
		}
		expire(gameTime);
		if (presences.isEmpty()) return List.of();
		Coverage area = coverage(dimension, query, radius);
		List<MagicPresence> result = new ArrayList<>();
		for (int cx = area.minX(); cx <= area.maxX(); cx++) {
			for (int cz = area.minZ(); cz <= area.maxZ(); cz++) {
				var entries = cells.get(new CellKey(dimension, cx, cz));
				if (entries == null) continue;
				for (var entry : entries) {
					// A pair of rectangles has one first shared cell. Test the sphere only there.
					Coverage occupied = entry.coverage;
					if (cx != Math.max(area.minX(), occupied.minX())
							|| cz != Math.max(area.minZ(), occupied.minZ())) continue;
					MagicPresence presence = entry.presence;
					double combined = radius + presence.radius();
					double dx = x - presence.anchor().x();
					double dy = y - presence.anchor().y();
					double dz = z - presence.anchor().z();
					if (dx * dx + dy * dy + dz * dz <= combined * combined) result.add(presence);
				}
			}
		}
		return List.copyOf(result);
	}

	/** Removes a specific presence and every reverse-index entry it owns. */
	public boolean remove(MagicPresenceId id) {
		Entry entry = presences.remove(Objects.requireNonNull(id, "id"));
		if (entry == null) return false;
		MagicPresence removed = entry.presence;
		removeCellMembership(entry);
		unscheduleExpiry(id, removed.expiresAt());
		Set<MagicPresenceId> ownerEntries = byOwner.get(removed.owner());
		if (ownerEntries != null) {
			ownerEntries.remove(id);
			if (ownerEntries.isEmpty()) byOwner.remove(removed.owner());
		}
		return true;
	}

	/** Removes every presence owned by a disconnecting or dying player. */
	public int removeOwner(UUID owner) {
		Set<MagicPresenceId> owned = byOwner.get(Objects.requireNonNull(owner, "owner"));
		if (owned == null) return 0;
		List<MagicPresenceId> copy = List.copyOf(owned);
		copy.forEach(this::remove);
		return copy.size();
	}

	/** Removes every presence whose expiry tick has been reached. */
	public int expire(long gameTime) {
		if (gameTime < 0L) throw new IllegalArgumentException("Game time cannot be negative");
		int removed = 0;
		while (!byExpiry.isEmpty() && byExpiry.firstKey() <= gameTime) {
			var due = byExpiry.pollFirstEntry().getValue();
			for (var id : due) {
				if (remove(id)) removed++;
			}
		}
		return removed;
	}

	/** Clears all state during server stop or full runtime reload. */
	public void clear() {
		cells.clear();
		presences.clear();
		byOwner.clear();
		byExpiry.clear();
	}

	/** Returns active presence count for diagnostics and invariant tests. */
	public int size() {
		return presences.size();
	}

	/** Returns allocated cell count for diagnostics and leak tests. */
	public int cellCount() {
		return cells.size();
	}

	/** Exact lookup used by the physical-handle bridge on the server thread. */
	MagicPresence get(MagicPresenceId id) {
		Entry entry = presences.get(id);
		return entry == null ? null : entry.presence;
	}

	private Coverage coverage(String dimension, PresenceAnchor anchor, double radius) {
		return new Coverage(dimension, floorCell(anchor.x() - radius), floorCell(anchor.x() + radius),
				floorCell(anchor.z() - radius), floorCell(anchor.z() + radius));
	}

	private int floorCell(double coordinate) {
		return (int) Math.floor(coordinate / cellSize);
	}

	private void addCellMembership(Entry entry) {
		var area = entry.coverage;
		for (int x = area.minX(); x <= area.maxX(); x++) {
			for (int z = area.minZ(); z <= area.maxZ(); z++) {
				var cell = new CellKey(area.dimension(), x, z);
				cells.computeIfAbsent(cell, ignored -> new LinkedHashSet<>()).add(entry);
			}
		}
	}

	private void removeCellMembership(Entry entry) {
		var area = entry.coverage;
		for (int x = area.minX(); x <= area.maxX(); x++) {
			for (int z = area.minZ(); z <= area.maxZ(); z++) {
				var cell = new CellKey(area.dimension(), x, z);
				Set<Entry> entries = cells.get(cell);
				if (entries == null) continue;
				entries.remove(entry);
				if (entries.isEmpty()) cells.remove(cell);
			}
		}
	}

	private void scheduleExpiry(MagicPresenceId id, long expiresAt) {
		byExpiry.computeIfAbsent(expiresAt, ignored -> new LinkedHashSet<>()).add(id);
	}

	private void unscheduleExpiry(MagicPresenceId id, long expiresAt) {
		Set<MagicPresenceId> bucket = byExpiry.get(expiresAt);
		if (bucket == null) return;
		bucket.remove(id);
		if (bucket.isEmpty()) byExpiry.remove(expiresAt);
	}
}
