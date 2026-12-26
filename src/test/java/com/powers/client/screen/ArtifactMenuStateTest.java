package com.powers.client.screen;

import com.powers.item.artifact.ArtifactActionCategory;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactActionSnapshot;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.magic.MagicSignificance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArtifactMenuStateTest {
	private static final ArtifactActionDefinition ACTION = new ArtifactActionDefinition(
			"innate/test", "test", ArtifactActionCategory.ROUTED_POWER, ArtifactAlignment.DARKNESS,
			6, 35, 200, MagicSignificance.MINIMAL);

	private static ArtifactMenuState menu(List<ArtifactActionSnapshot> snapshots) {
		return new ArtifactMenuState(103, ACTION.alignment(), ACTION.key(), 3, 3, 35,
				List.of(ACTION.key()), List.of(), List.of(ACTION), snapshots);
	}

	@Test
	void catalogueAndWheelShareElapsedTimeWithoutMutatingTheServerSnapshot() {
		var initial = new ArtifactActionSnapshot(ACTION.key(), ACTION.category(), 20, 15,
				65, 200, true, false, 2);
		var wheel = menu(List.of(initial));
		var catalogue = wheel.advanced(24);
		var returned = catalogue.advanced(50);
		assertEquals(65, wheel.cooldown(ACTION));
		assertEquals(41, catalogue.cooldown(ACTION));
		assertEquals(new ArtifactActionSnapshot(ACTION.key(), ACTION.category(), 20, 15,
				0, 200, true, false, 2), returned.status(ACTION));
		assertEquals(wheel.revision(), returned.revision());
		assertSame(returned, returned.advanced(100));
		assertSame(wheel, wheel.advanced(-1));
	}

	@Test
	void missingSnapshotUsesTheSameRankCostAndRecoveryAsTheCatalogue() {
		var menu = menu(List.of());
		var status = menu.status(ACTION);
		assertTrue(status.locked());
		assertEquals(menu.locked(ACTION), status.locked());
		assertEquals(menu.cost(ACTION), status.cost());
		assertEquals(menu.cooldownMaximum(ACTION), status.cooldownMaximumTicks());
		assertEquals(menu.variant(ACTION), status.variant());
	}
}
