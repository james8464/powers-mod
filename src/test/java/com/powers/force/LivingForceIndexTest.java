package com.powers.force;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.powers.force.LivingForceKind.DARKNESS;
import static com.powers.force.LivingForceKind.PURE_LIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LivingForceIndexTest {
	@Test
	void rangeQueriesReturnOnlyMatchingInSpherePositions() {
		LivingForceIndex index = new LivingForceIndex();
		long closeDarkness = BlockPos.asLong(3, 64, 4);
		long farDarkness = BlockPos.asLong(20, 64, 0);
		long closeLight = BlockPos.asLong(1, 64, 1);
		index.add(closeDarkness, DARKNESS);
		index.add(farDarkness, DARKNESS);
		index.add(closeLight, PURE_LIGHT);

		assertEquals(List.of(closeDarkness), index.within(0.5, 64.5, 0.5, 5.0, DARKNESS));
		assertEquals(List.of(closeLight), index.within(0.5, 64.5, 0.5, 5.0, PURE_LIGHT));
	}

	@Test
	void movingAForceUpdatesItsKindWithoutDuplicatingPosition() {
		LivingForceIndex index = new LivingForceIndex();
		long position = BlockPos.asLong(-1, 20, -1);
		index.add(position, DARKNESS);
		index.add(position, PURE_LIGHT);

		assertTrue(index.within(-0.5, 20.5, -0.5, 1.0, DARKNESS).isEmpty());
		assertEquals(List.of(position), index.within(-0.5, 20.5, -0.5, 1.0, PURE_LIGHT));
		assertEquals(1, index.size());
	}

	@Test
	void removalAndChunkEvictionDiscardStalePositions() {
		LivingForceIndex index = new LivingForceIndex();
		long first = BlockPos.asLong(1, 64, 1);
		long second = BlockPos.asLong(17, 64, 1);
		index.add(first, DARKNESS);
		index.add(second, DARKNESS);

		index.remove(first);
		assertEquals(1, index.size());
		index.removeChunk(ChunkPos.pack(1, 0));
		assertEquals(0, index.size());
	}

	@Test
	void auraIterationVisitsOnlyChunkBucketsContainingTheRequestedForce() {
		LivingForceIndex index = new LivingForceIndex();
		index.add(BlockPos.asLong(1, 64, 1), DARKNESS);
		index.add(BlockPos.asLong(2, 64, 2), DARKNESS);
		index.add(BlockPos.asLong(33, 64, 1), PURE_LIGHT);
		index.add(BlockPos.asLong(49, 64, 1), DARKNESS);

		assertEquals(List.of(ChunkPos.pack(0, 0), ChunkPos.pack(3, 0)),
				index.chunksWith(DARKNESS).stream().sorted().toList());
		assertEquals(List.of(ChunkPos.pack(2, 0)), index.chunksWith(PURE_LIGHT));
	}

	@Test
	void boundedQueriesStopAfterTheirInspectionLimit() {
		LivingForceIndex index = new LivingForceIndex();
		for (int x = 0; x < 20; x++) index.add(BlockPos.asLong(x, 64, 0), DARKNESS);

		assertEquals(3, index.within(8.5, 64.5, 0.5, 32.0, DARKNESS, 3).size());
		assertTrue(index.within(8.5, 64.5, 0.5, 32.0, DARKNESS, 0).isEmpty());
	}

	@Test
	void forecastSamplingStopsAtTheEntryInspectionBudget() {
		LivingForceIndex index = new LivingForceIndex();
		index.add(BlockPos.asLong(1, 64, 1), DARKNESS);
		for (int y = -64; y < 320; y++) {
			index.add(BlockPos.asLong(2, y, 2), PURE_LIGHT);
		}

		LivingForceIndex.Sample sample = index.sampleWithin(
				8.0, 128.0, 8.0, 256.0, DARKNESS, 128, 10);

		assertEquals(10, sample.inspectedEntries());
		assertTrue(sample.truncated());
		assertEquals(1, index.diagnostics().queries());
		assertEquals(10, index.diagnostics().candidates());
	}

	@Test
	void forecastSamplingSkipsBucketsWithoutTheRequestedKind() {
		LivingForceIndex index = new LivingForceIndex();
		for (int y = -64; y < 320; y++) {
			index.add(BlockPos.asLong(2, y, 2), PURE_LIGHT);
		}
		long darkness = BlockPos.asLong(17, 64, 1);
		index.add(darkness, DARKNESS);

		LivingForceIndex.Sample sample = index.sampleWithin(
				16.0, 64.0, 8.0, 64.0, DARKNESS, 128, 1);

		assertEquals(List.of(darkness), sample.positions());
		assertEquals(1, sample.inspectedEntries());
		assertTrue(!sample.truncated());
	}

	@Test
	void crowdedAuraPulsesResumeAfterTheLastVisitedPlayer() {
		var index = new LivingForceIndex();
		for (int i = 0; i < 260; i++) assertEquals(i % 130, index.nextAuraAnchor(130));
		assertEquals(0, index.nextAuraAnchor(3));
		assertEquals(1, index.nextAuraAnchor(3));
		assertEquals(0, index.nextAuraAnchor(1));
		index.clear();
		assertEquals(0, index.nextAuraAnchor(130));
	}

	@Test
	void aurasStopAtFirstLiveCellAndSkipOpposingChunks() {
		var index = new LivingForceIndex();
		for (int y = 0; y < 128; y++) {
			index.add(BlockPos.asLong(1, y, 1), PURE_LIGHT);
			index.add(BlockPos.asLong(17, y, 1), DARKNESS);
		}
		assertTrue(index.anyWithin(16.5, 64.5, 1.5, 80, DARKNESS, 32,
				ignored -> LivingForceIndex.Presence.PRESENT));
		assertEquals(1, index.diagnostics().candidates());
	}

	@Test
	void aurasPruneStaleCellsButRetainUnloadedOnesAndRespectProbeLimit() {
		var index = new LivingForceIndex();
		long unloaded = BlockPos.asLong(1, 64, 1);
		index.add(unloaded, DARKNESS);
		for (int x = 16; x < 22; x++) index.add(BlockPos.asLong(x, 64, 1), DARKNESS);
		assertFalse(index.anyWithin(16.5, 64.5, 1.5, 24, DARKNESS, 3, pos ->
				pos == unloaded ? LivingForceIndex.Presence.UNLOADED : LivingForceIndex.Presence.STALE));
		assertEquals(3, index.diagnostics().candidates());
		assertEquals(2, index.diagnostics().staleRemovals());
		assertEquals(5, index.size());
		assertFalse(index.anyWithin(16.5, 64.5, 1.5, 24, DARKNESS, 32, pos ->
				pos == unloaded ? LivingForceIndex.Presence.UNLOADED : LivingForceIndex.Presence.STALE));
		assertEquals(1, index.diagnostics().chunks());
		assertEquals(List.of(unloaded), index.within(16.5, 64.5, 1.5, 24, DARKNESS));
	}

	@Test
	void diagnosticsExposeQueryCandidatesMissesStaleRepairsAndMemory() {
		LivingForceIndex index = new LivingForceIndex();
		long position = BlockPos.asLong(1, 64, 1);
		index.add(position, DARKNESS);
		assertEquals(List.of(position), index.within(0.5, 64.5, 0.5, 4.0, DARKNESS));
		assertTrue(index.within(500.0, 64.0, 500.0, 4.0, DARKNESS).isEmpty());
		index.removeStale(position);

		var diagnostics = index.diagnostics();
		assertEquals(2, diagnostics.queries());
		assertEquals(1, diagnostics.candidates());
		assertEquals(1, diagnostics.misses());
		assertEquals(1, diagnostics.staleRemovals());
		assertEquals(0, diagnostics.entries());
		assertTrue(diagnostics.estimatedBytes() >= 0);
	}
}
