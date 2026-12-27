package com.powers.performance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerTickProfilerTest {
	@Test
	void percentilesUseNearestRankAndConvertNanosToMspt() {
		List<Long> samples = java.util.stream.LongStream.rangeClosed(1, 100)
				.map(value -> value * 1_000_000L).boxed().toList();
		assertEquals(95.0, ServerTickProfiler.percentileMs(samples, 0.95), 0.0001);
		assertEquals(99.0, ServerTickProfiler.percentileMs(samples, 0.99), 0.0001);
		assertEquals(1.0, ServerTickProfiler.percentileMs(samples, -1.0), 0.0001);
		assertEquals(100.0, ServerTickProfiler.percentileMs(samples, 2.0), 0.0001);
	}

	@Test
	void onlyTicksOverTheTwentyTpsBudgetCountAsMisses() {
		assertEquals(0, ServerTickProfiler.overBudgetTicks(List.of()));
		assertEquals(1, ServerTickProfiler.overBudgetTicks(List.of(49_999_999L, 50_000_000L, 50_000_001L)));
	}

	@Test
	void minuteProfilesRetainTheLastPartialWindowInTimeOrder() {
		var samples = new java.util.ArrayList<>(java.util.Collections.nCopies(1_200, 7_000_000L));
		samples.addAll(java.util.Collections.nCopies(1_200, 4_000_000L));
		samples.add(67_000_000L);
		assertEquals(List.of(7.0, 4.0, 67.0), ServerTickProfiler.minuteP95(samples));
	}

	@Test
	void emptyProfilesHaveZeroPercentiles() {
		assertEquals(0.0, ServerTickProfiler.percentileMs(List.of(), 0.95));
	}

	@Test
	void realTimeHarnessUsesACumulativeTwentyTpsDeadlineWithoutDrift() {
		assertEquals(1_000_000_000L,
				ServerTickProfiler.profileDeadlineNanos(1_000_000_000L, 0));
		assertEquals(1_050_000_000L,
				ServerTickProfiler.profileDeadlineNanos(1_000_000_000L, 1));
		assertEquals(1_100_000_000L,
				ServerTickProfiler.profileDeadlineNanos(1_000_000_000L, 2));
	}

	@Test
	void duplicateLifecycleCallbacksCannotSampleOneLogicalTickTwice() {
		assertEquals(true, ServerTickProfiler.isNewLogicalTick(41L, 42L));
		assertEquals(false, ServerTickProfiler.isNewLogicalTick(42L, 42L));
		assertEquals(false, ServerTickProfiler.isNewLogicalTick(43L, 42L));
	}

	@Test
	void completionRequiresBothTheExactSampleCountAndFullWallDuration() {
		long thirtyMinutes = 1_800_000_000_000L;
		assertFalse(ServerTickProfiler.profileComplete(36_000, 36_000,
				thirtyMinutes - 1L));
		assertFalse(ServerTickProfiler.profileComplete(35_999, 36_000,
				thirtyMinutes));
		assertTrue(ServerTickProfiler.profileComplete(36_000, 36_000,
				thirtyMinutes));
	}

	@Test
	void samplingStopsAtTheRequestedCountWhileWallTimeCatchesUp() {
		assertTrue(ServerTickProfiler.shouldSample(35_999, 36_000));
		assertFalse(ServerTickProfiler.shouldSample(36_000, 36_000));
		assertFalse(ServerTickProfiler.shouldSample(36_001, 36_000));
	}
}
