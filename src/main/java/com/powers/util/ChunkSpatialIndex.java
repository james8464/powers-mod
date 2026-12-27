package com.powers.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Server-thread-owned horizontal spatial index for bounded fields and anchors.
 * Entries occupy only the chunk-sized cells touched by their radius, while an
 * exact circle-intersection check prevents cell-edge false positives.
 */
public final class ChunkSpatialIndex<K, V> {
	private static final double MAX_RADIUS = 256.0;

	private record Cell(String dimension, int x, int z) {
	}

	private record Coverage(int minX, int minZ, int maxX, int maxZ) {
	}

	private record Entry<V>(String dimension, double x, double z, double radius, V value, Coverage coverage) {
	}

	private static final class WorkCounters {
		private long queries;
		private long candidates;
		private long misses;
		private long staleRemovals;
	}

	private final int cellSize;
	private final Map<K, Entry<V>> entries = new LinkedHashMap<>();
	private final Map<Cell, Set<K>> cells = new HashMap<>();
	private final Map<String, WorkCounters> workByDimension = new HashMap<>();

	/** Bounded operational counters; memory is an intentionally conservative estimate. */
	public record Diagnostics(long queries, long candidates, long misses, long staleRemovals,
			int entries, int cells, int memberships, long estimatedBytes) {
	}

	public ChunkSpatialIndex(int cellSize) {
		if (cellSize < 1 || cellSize > 128) {
			throw new IllegalArgumentException("Cell size must be within 1..128");
		}
		this.cellSize = cellSize;
	}

	/** Adds or atomically replaces one indexed value. */
	public void put(K key, String dimension, double x, double z, double radius, V value) {
		Objects.requireNonNull(key, "key");
		Objects.requireNonNull(dimension, "dimension");
		Objects.requireNonNull(value, "value");
		validateGeometry(x, z, radius);
		remove(key);
		Coverage area = coverage(x, z, radius);
		entries.put(key, new Entry<>(dimension, x, z, radius, value, area));
		// Long loop counters prevent a wrapped increment if a coordinate saturates at MAX_VALUE.
		for (long cx = area.minX(); cx <= area.maxX(); cx++) {
			for (long cz = area.minZ(); cz <= area.maxZ(); cz++) {
				Cell cell = new Cell(dimension, (int) cx, (int) cz);
				cells.computeIfAbsent(cell, ignored -> new LinkedHashSet<>()).add(key);
			}
		}
	}

	/** Returns stable, de-duplicated values intersecting a horizontal query circle. */
	public List<V> nearby(String dimension, double x, double z, double radius) {
		Objects.requireNonNull(dimension, "dimension");
		validateGeometry(x, z, radius);
		WorkCounters work = workByDimension.computeIfAbsent(dimension, ignored -> new WorkCounters());
		work.queries++;
		if (entries.isEmpty()) {
			work.misses++;
			return List.of();
		}
		Coverage area = coverage(x, z, radius);
		List<V> result = new ArrayList<>();
		for (long cx = area.minX(); cx <= area.maxX(); cx++) {
			for (long cz = area.minZ(); cz <= area.maxZ(); cz++) {
				Set<K> keys = cells.get(new Cell(dimension, (int) cx, (int) cz));
				if (keys == null) continue;
				for (K key : keys) {
					Entry<V> entry = entries.get(key);
					// Only the first shared cell contributes. This preserves encounter order
					// without allocating either a set of cells or a set of query candidates.
					Coverage occupied = entry.coverage();
					if (cx != Math.max(area.minX(), occupied.minX())
							|| cz != Math.max(area.minZ(), occupied.minZ())) continue;
					work.candidates++;
					double combined = radius + entry.radius();
					double dx = x - entry.x();
					double dz = z - entry.z();
					if (dx * dx + dz * dz <= combined * combined) result.add(entry.value());
				}
			}
		}
		if (result.isEmpty()) work.misses++;
		return List.copyOf(result);
	}

	/** Removes one key and all occupied-cell memberships. */
	public boolean remove(K key) {
		Entry<V> removed = entries.remove(key);
		if (removed == null) return false;
		Coverage area = removed.coverage();
		for (long cx = area.minX(); cx <= area.maxX(); cx++) {
			for (long cz = area.minZ(); cz <= area.maxZ(); cz++) {
				Cell cell = new Cell(removed.dimension(), (int) cx, (int) cz);
				Set<K> keys = cells.get(cell);
				if (keys == null) continue;
				keys.remove(key);
				if (keys.isEmpty()) cells.remove(cell);
			}
		}
		return true;
	}

	/** Removes an entry rejected by authoritative world state and records the repair. */
	public boolean removeStale(K key) {
		Entry<V> entry = entries.get(key);
		boolean removed = remove(key);
		if (removed && entry != null) {
			workByDimension.computeIfAbsent(entry.dimension(), ignored -> new WorkCounters())
					.staleRemovals++;
		}
		return removed;
	}

	public void clear() {
		entries.clear();
		cells.clear();
		workByDimension.clear();
	}

	public int size() {
		return entries.size();
	}

	public int cellCount() {
		return cells.size();
	}

	public Diagnostics diagnostics() {
		long queries = 0L, candidates = 0L, misses = 0L, stale = 0L, memory = 0L;
		for (Diagnostics value : diagnosticsByDimension().values()) {
			queries += value.queries();
			candidates += value.candidates();
			misses += value.misses();
			stale += value.staleRemovals();
			memory += value.estimatedBytes();
		}
		return new Diagnostics(queries, candidates, misses, stale,
				entries.size(), cells.size(), entries.size(), memory);
	}

	/** Per-dimension counters used by operator diagnostics without scanning world state. */
	public Map<String, Diagnostics> diagnosticsByDimension() {
		Set<String> dimensions = new java.util.TreeSet<>(workByDimension.keySet());
		entries.values().forEach(entry -> dimensions.add(entry.dimension()));
		Map<String, Diagnostics> result = new TreeMap<>();
		for (String dimension : dimensions) {
			WorkCounters work = workByDimension.getOrDefault(dimension, new WorkCounters());
			int entryCount = (int) entries.values().stream()
					.filter(entry -> entry.dimension().equals(dimension)).count();
			int cellCount = (int) cells.keySet().stream()
					.filter(cell -> cell.dimension().equals(dimension)).count();
			long membershipCount = cells.entrySet().stream()
					.filter(entry -> entry.getKey().dimension().equals(dimension))
					.mapToLong(entry -> entry.getValue().size()).sum();
			long estimatedBytes = entryCount * 96L + cellCount * 80L
					+ entryCount * 48L + membershipCount * 24L;
			result.put(dimension, new Diagnostics(work.queries, work.candidates, work.misses,
					work.staleRemovals, entryCount, cellCount, entryCount, estimatedBytes));
		}
		return Collections.unmodifiableMap(result);
	}

	private Coverage coverage(double x, double z, double radius) {
		return new Coverage(floorCell(x - radius), floorCell(z - radius),
				floorCell(x + radius), floorCell(z + radius));
	}

	private int floorCell(double coordinate) {
		return (int) Math.floor(coordinate / cellSize);
	}

	private static void validateGeometry(double x, double z, double radius) {
		if (!Double.isFinite(x) || !Double.isFinite(z)
				|| !Double.isFinite(radius) || radius < 0.0 || radius > MAX_RADIUS) {
			throw new IllegalArgumentException("Index geometry must be finite with radius within 0..256");
		}
	}
}
