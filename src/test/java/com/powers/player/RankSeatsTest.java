package com.powers.player;

import com.mojang.serialization.JsonOps;
import com.powers.progression.RankGraphRegistry;
import com.powers.testing.TestingOverrides;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankSeatsTest {
	@Test
	void crownsAreIndependentExclusiveAndSurviveReload() {
		var a = UUID.randomUUID();
		var b = UUID.randomUUID();
		var save = new RankSeats();
		assertTrue(save.claim(a, true));
		assertFalse(save.claim(b, true));
		assertTrue(save.claim(b, false));
		var json = RankSeats.CODEC.encodeStart(JsonOps.INSTANCE, save).getOrThrow();
		var copy = RankSeats.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
		assertFalse(copy.claim(b, true));
		assertFalse(copy.claim(a, false));
		assertTrue(copy.claim(a, true));
		assertTrue(copy.claim(b, false));
	}

	@Test
	void testModeCanSelectEveryBranchWithoutDeedsAndDiscardsFreeNodes() {
		RankGraphRegistry.initialize();
		var owner = UUID.randomUUID();
		TestingOverrides.setUnrestricted(owner, true);
		try {
			for (boolean dark : new boolean[]{true, false}) {
				var graph = dark ? RankGraphRegistry.darkness() : RankGraphRegistry.light();
				for (var node : graph.nodes()) {
					assertTrue(TestingOverrides.focus(owner, dark, graph, node.id()));
					var maze = TestingOverrides.maze(owner, dark, graph);
					assertEquals(node.id(), maze.focus());
					assertTrue(maze.completed().containsAll(node.parents()));
				}
				assertEquals(graph.nodes().size(), TestingOverrides.maze(owner, dark, graph).completed().size());
				TestingOverrides.resetMaze(owner, dark);
				assertTrue(TestingOverrides.maze(owner, dark, graph).completed().size() < graph.nodes().size());
			}
		} finally {
			TestingOverrides.setUnrestricted(owner, false);
		}
	}
}
