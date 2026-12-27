package com.powers.util;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkSpatialIndexTest {
	@Test
	void sharedCellsPreserveFirstEncounterOrderAndCountEachCandidateOnce() {
		ChunkSpatialIndex<String, Integer> index = new ChunkSpatialIndex<>(16);
		index.put("east", "world", 16, 0, 16, 1);
		index.put("west", "world", -16, 0, 32, 2);
		index.put("edge", "world", 24, 0, 8, 3);
		assertEquals(java.util.List.of(2, 1, 3), index.nearby("world", 0, 0, 16));
		assertEquals(3, index.diagnostics().candidates());
		index.put("west", "other", 64, 64, 1, 4);
		assertEquals(java.util.List.of(1, 3), index.nearby("world", 0, 0, 16));
		assertEquals(5, index.diagnostics().candidates());
		index.remove("east");
		index.remove("edge");
		index.remove("west");
		assertEquals(0, index.cellCount());
	}

	@Test
	void finiteSaturatedCellCoordinatesDoNotWrapDuringLookupOrRemoval() {
		var index = new ChunkSpatialIndex<String, Integer>(1);
		index.put("a", "world", Integer.MAX_VALUE, Integer.MAX_VALUE, 1, 42);
		assertEquals(java.util.List.of(42), index.nearby("world", Integer.MAX_VALUE, Integer.MAX_VALUE, 1));
		assertTrue(index.remove("a"));
		assertEquals(0, index.cellCount());
	}

	@Test
	void nearbyUsesDimensionAndExactRadiusWhileReplacementRemovesGhostCells() {
		ChunkSpatialIndex<String, String> index = new ChunkSpatialIndex<>(16);
		index.put("near", "overworld", 8.0, 8.0, 3.0, "near-value");
		index.put("far", "overworld", 96.0, 96.0, 2.0, "far-value");
		index.put("other", "nether", 8.0, 8.0, 3.0, "other-value");

		assertEquals(Set.of("near-value"), Set.copyOf(index.nearby("overworld", 0.0, 0.0, 16.0)));

		index.put("near", "overworld", 80.0, 80.0, 2.0, "moved-value");
		assertTrue(index.nearby("overworld", 0.0, 0.0, 16.0).isEmpty());
		assertEquals(Set.of("moved-value"), Set.copyOf(index.nearby("overworld", 80.0, 80.0, 4.0)));
	}

	@Test
	void removalAndClearReleaseEveryMembership() {
		ChunkSpatialIndex<String, Integer> index = new ChunkSpatialIndex<>(16);
		index.put("wide", "overworld", 16.0, 16.0, 24.0, 1);
		index.put("small", "overworld", 64.0, 64.0, 1.0, 2);

		assertEquals(2, index.size());
		assertTrue(index.remove("wide"));
		assertEquals(1, index.size());
		index.clear();
		assertEquals(0, index.size());
		assertEquals(0, index.cellCount());
	}

	@Test
	void diagnosticsExposeBoundedQueryWorkAndStaleCleanup() {
		ChunkSpatialIndex<String, Integer> index = new ChunkSpatialIndex<>(16);
		index.put("a", "overworld", 0.0, 0.0, 1.0, 1);
		index.put("b", "overworld", 15.0, 15.0, 1.0, 2);

		assertEquals(Set.of(1), Set.copyOf(index.nearby("overworld", 0.0, 0.0, 1.0)));
		assertTrue(index.nearby("nether", 0.0, 0.0, 1.0).isEmpty());
		assertTrue(index.removeStale("b"));

		var diagnostics = index.diagnostics();
		assertEquals(2, diagnostics.queries());
		assertEquals(2, diagnostics.candidates());
		assertEquals(1, diagnostics.misses());
		assertEquals(1, diagnostics.staleRemovals());
		assertEquals(1, diagnostics.entries());
		assertTrue(diagnostics.estimatedBytes() > 0);
	}

	@Test
	void diagnosticsAreAttributedToTheQueriedDimension() {
		ChunkSpatialIndex<String, Integer> index = new ChunkSpatialIndex<>(16);
		index.put("overworld", "minecraft:overworld", 0.0, 0.0, 2.0, 1);
		index.put("nether", "minecraft:the_nether", 0.0, 0.0, 2.0, 2);

		index.nearby("minecraft:overworld", 0.0, 0.0, 4.0);
		index.nearby("minecraft:the_nether", 100.0, 100.0, 1.0);
		index.removeStale("nether");

		var dimensions = index.diagnosticsByDimension();
		assertEquals(1, dimensions.get("minecraft:overworld").queries());
		assertEquals(1, dimensions.get("minecraft:overworld").candidates());
		assertEquals(0, dimensions.get("minecraft:overworld").misses());
		assertEquals(1, dimensions.get("minecraft:overworld").entries());
		assertEquals(1, dimensions.get("minecraft:the_nether").queries());
		assertEquals(0, dimensions.get("minecraft:the_nether").candidates());
		assertEquals(1, dimensions.get("minecraft:the_nether").misses());
		assertEquals(1, dimensions.get("minecraft:the_nether").staleRemovals());
		assertEquals(0, dimensions.get("minecraft:the_nether").entries());
	}
}
