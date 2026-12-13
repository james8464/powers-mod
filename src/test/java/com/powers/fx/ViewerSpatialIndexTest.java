package com.powers.fx;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewerSpatialIndexTest {
	@Test
	void sparseScanPreservesBudgetOrderAndInvalidatesOnMutation() {
		var index = new ViewerSpatialIndex<String>(16);
		index.put("last", 17, -1);
		index.put("second", -2, 1);
		index.put("third", -4, 0);
		var snapshot = index.nearby(0, 0, 64);
		index.put("first", -2, -1);
		assertEquals(List.of("first", "second", "third", "last"), index.nearby(0, 0, 64));
		assertEquals(List.of("second", "third", "last"), snapshot);
		assertEquals(List.of("last", "second", "third", "first"), index.nearby(0, 0, 512));
		index.clear();
		assertEquals(List.of(), index.nearby(0, 0, 64));
	}

	@Test
	void denseAndSparseQueriesAgreeAtCellBoundaries() {
		var index = new ViewerSpatialIndex<Integer>(16);
		index.put(1, 16, 0);
		index.put(2, -16, 0);
		index.put(3, 0, -16);
		var sparse = index.nearby(0, 0, 16);
		for (int i = 0; i < 12; i++) index.put(4 + i, 15, 15);
		assertEquals(List.of(2, 3, 1), sparse);
		assertEquals(sparse, index.nearby(0, 0, 16));
	}

	@Test
	void returnsOnlyViewersInsideTheExactHorizontalRange() {
		ViewerSpatialIndex<String> index = new ViewerSpatialIndex<>(16);
		index.put("near", 8.0, 8.0);
		index.put("edge", 128.0, 0.0);
		index.put("far", 129.0, 0.0);

		assertEquals(Set.of("near", "edge"), Set.copyOf(index.nearby(0.0, 0.0, 128.0)));
	}

	@Test
	void clearDropsEveryCachedViewer() {
		ViewerSpatialIndex<Integer> index = new ViewerSpatialIndex<>(16);
		index.put(1, -17.0, -17.0);
		index.clear();
		assertEquals(0, index.size());
		assertEquals(0, index.nearby(-17.0, -17.0, 1.0).size());
	}

	@Test
	void rareEventRangeUsesBoundedViewerScanBeyondOrdinaryCellRadius() {
		ViewerSpatialIndex<String> index = new ViewerSpatialIndex<>(16);
		index.put("near", 32.0, 0.0);
		index.put("event-far", 1_800.0, 0.0);
		index.put("outside", 2_049.0, 0.0);

		assertEquals(Set.of("near", "event-far"),
				Set.copyOf(index.nearby(0.0, 0.0, 2_048.0)));
	}
}
