package com.powers.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoundedEntityCandidatesTest {
	@Test
	void zeroBudgetSkipsWorldAccessAndLeavesOrdinaryResultsMutable() {
		var results = BoundedEntityCandidates.living(null, null, 0, entity -> {
			throw new AssertionError("Unexpected inspection");
		});
		results.clear();
		assertEquals(List.of(), results);
		assertEquals(new BoundedEntityCandidates.Batch<>(List.of(), 0),
				BoundedEntityCandidates.collectBatch(null, null, null, -1, entity -> true));
	}

	@Test
	void batchReportsActualInspectionsAndProtectsItsSnapshot() {
		BoundedEntityCandidates.Batch<String> batch =
				new BoundedEntityCandidates.Batch<>(List.of("eligible"), 3);
		assertEquals(List.of("eligible"), batch.candidates());
		assertEquals(3, batch.inspected());
		assertThrows(UnsupportedOperationException.class,
				() -> batch.candidates().add("late mutation"));
	}
}
