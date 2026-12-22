package com.powers.progression;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class RankProfileServiceTest {
	private static final RankProfileService SERVICE = new RankProfileService();

	@Test
	void reusesEqualSnapshotsButSeparatesGraphFocusUnlockAndEviction() {
		var service = new RankProfileService();
		var light = RankGraphRegistry.light();
		var progress = RankProgress.migrateLegacy(light, 5);
		var original = service.profile(light, progress);
		assertSame(original, service.profile(light, RankProgress.migrateLegacy(light, 5)));
		assertNotSame(original, service.profile(new RankGraph(light.nodes()), progress));
		assertNotSame(original, service.profile(light, new RankProgress(progress.completed(), "")));
		assertNotSame(original, service.profile(light, RankProgress.migrateLegacy(light, 6)));
		for (int i = 0; i < 128; i++) {
			service.profile(light, new RankProgress(Set.of("stale_" + i), ""));
		}
		var rebuilt = service.profile(light, progress);
		assertNotSame(original, rebuilt);
		assertEquals(original, rebuilt);
	}

	@BeforeAll
	static void loadGraphs() {
		RankGraphRegistry.initialize();
	}

	@Test
	void everyNodeHasAtLeastOneMechanicalPerk() {
		var nodes = Stream.of(RankGraphRegistry.light(), RankGraphRegistry.darkness())
				.flatMap(graph -> graph.nodes().stream())
				.toList();
		assertEquals(56, nodes.size());
		nodes.forEach(node -> {
			assertFalse(node.perks().isEmpty(), node.id());
			node.perks().forEach(perk -> {
				assertFalse(perk.mechanicName().isBlank(), node.id());
				double baseline = 100.0;
				double applied = perk.execute(baseline, false);
				double focused = perk.execute(baseline, true);
				assertTrue(Double.isFinite(applied), node.id());
				assertTrue(Double.isFinite(focused), node.id());
				assertTrue(applied != baseline, node.id());
				assertTrue(Math.abs(focused - baseline) >= Math.abs(applied - baseline), node.id());
			});
		});
	}

	@Test
	void focusStrengthensOneNodeWithoutRemovingOtherUnlockedPaths() {
		RankGraph graph = new RankGraph(List.of(
				node("root", "origin", RankPerkType.ENERGY_CAPACITY, 0.02),
				node("might", "might", RankPerkType.POWER_DAMAGE, 0.10),
				node("motion", "motion", RankPerkType.MOVEMENT, 0.10)));
		RankProfile focused = SERVICE.profile(graph,
				new RankProgress(Set.of("root", "might", "motion"), "might"));
		RankProfile unfocused = SERVICE.profile(graph,
				new RankProgress(Set.of("root", "might", "motion"), "motion"));

		assertEquals(0.15, focused.value(RankPerkType.POWER_DAMAGE), 0.0001);
		assertEquals(0.10, focused.value(RankPerkType.MOVEMENT), 0.0001);
		assertTrue(focused.value(RankPerkType.POWER_DAMAGE)
				> unfocused.value(RankPerkType.POWER_DAMAGE));
		assertTrue(focused.branchWeight("motion") > 0);
	}

	@Test
	void aggregationAppliesExplicitSafetyCapsAfterFocus() {
		RankGraph graph = new RankGraph(List.of(
				node("root", "origin", RankPerkType.POWER_DAMAGE, 0.30),
				node("one", "might", RankPerkType.POWER_DAMAGE, 0.30),
				node("two", "might", RankPerkType.COOLDOWN_REDUCTION, 0.40)));
		RankProfile profile = SERVICE.profile(graph,
				new RankProgress(Set.of("root", "one", "two"), "one"));

		assertEquals(0.40, profile.value(RankPerkType.POWER_DAMAGE), 0.0001);
		assertEquals(0.25, profile.value(RankPerkType.COOLDOWN_REDUCTION), 0.0001);
		assertEquals(140.0, profile.execute(RankPerkType.POWER_DAMAGE, "", 100.0), 0.0001);
		assertEquals(75.0, profile.execute(RankPerkType.COOLDOWN_REDUCTION, "", 100.0), 0.0001);
		assertThrows(IllegalArgumentException.class,
				() -> profile.execute(RankPerkType.POWER_DAMAGE, "", Double.NaN));
	}

	private static RankNode node(String id, String branch, RankPerkType type, double amount) {
		return new RankNode(id, 0, branch, id, List.of(), false,
				List.of(new RankPerk(type, amount, "")));
	}
}
