package com.powers.item.artifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArtifactWheelRulesTest {
	@Test
	void crystalPagesKeepEveryServerKeyReachableWithoutAnOrphanSlot() {
		assertEquals(0, new ArtifactWheelRules.Pages(0).slots(0));
		assertEquals(5, new ArtifactWheelRules.Pages(9).slots(0));
		assertEquals(4, new ArtifactWheelRules.Pages(9).slots(1));
		for (int total = 1; total <= 64; total++) {
			var pages = new ArtifactWheelRules.Pages(total);
			int index = 0;
			for (int page = 0; page < pages.count(); page++) {
				assertEquals(index, pages.start(page));
				assertTrue(pages.slots(page) >= Math.min(total, 4) && pages.slots(page) <= 8);
				for (int slot = 0; slot < pages.slots(page); slot++) {
					assertEquals(page, pages.containing(index));
					assertEquals(index, pages.start(page) + slot);
					index++;
				}
			}
			assertEquals(total, index);
		}
	}

	@Test
	void everyVisibleGlyphIsClickableInItsOwnSegmentAtEveryWheelSize() {
		for (int height : new int[]{180, 240, 360, 540}) {
			var layout = ArtifactWheelRules.layout(640, height);
			for (int count = 1; count <= 8; count++) {
				for (int slot = 0; slot < count; slot++) {
					double angle = 2 * Math.PI * slot / count;
					assertEquals(slot, ArtifactWheelRules.wheelTarget(640, height,
							320 + Math.round(Math.sin(angle) * layout.glyphRadius()),
							height / 2 - Math.round(Math.cos(angle) * layout.verticalGlyphRadius()), count));
				}
			}
			assertEquals(ArtifactWheelRules.CENTER, ArtifactWheelRules.wheelTarget(640, height, 320, height / 2, 7));
			assertEquals(ArtifactWheelRules.NONE, ArtifactWheelRules.wheelTarget(640, height, 0, 0, 8));
		}
	}

	@Test
	void eightSegmentsStartAtNorthAndAdvanceClockwise() {
		assertEquals(0, ArtifactWheelRules.targetAt(100, 100, 100, 50));
		assertEquals(2, ArtifactWheelRules.targetAt(100, 100, 150, 100));
		assertEquals(4, ArtifactWheelRules.targetAt(100, 100, 100, 150));
		assertEquals(6, ArtifactWheelRules.targetAt(100, 100, 50, 100));
	}

	@Test
	void centerAndOutsideAreDistinctFromFavouriteSlots() {
		assertEquals(ArtifactWheelRules.CENTER, ArtifactWheelRules.targetAt(100, 100, 110, 100));
		assertEquals(ArtifactWheelRules.NONE, ArtifactWheelRules.targetAt(100, 100, 190, 100));
	}

	@Test
	void topRowAndKeypadDigitsSelectTheMatchingFavourite() {
		for (int slot = 0; slot < 8; slot++) {
			assertEquals(slot, ArtifactWheelRules.numberSlot(com.mojang.blaze3d.platform.InputConstants.KEY_1 + slot));
			assertEquals(slot, ArtifactWheelRules.numberSlot(com.mojang.blaze3d.platform.InputConstants.KEY_NUMPAD1 + slot));
		}
		assertEquals(ArtifactWheelRules.NONE, ArtifactWheelRules.numberSlot(49));
		assertEquals(7, ArtifactWheelRules.numberSlot(37));
		assertEquals(0, ArtifactWheelRules.numberSlot(89));
		assertEquals(7, ArtifactWheelRules.numberSlot(96));
		assertEquals(ArtifactWheelRules.NONE, ArtifactWheelRules.numberSlot(38));
		assertEquals(true, ArtifactWheelRules.isShift(225));
		assertEquals(true, ArtifactWheelRules.isShift(229));
		assertEquals(3, ArtifactWheelRules.releasedSelection(225, 3));
		assertEquals(ArtifactWheelRules.NONE, ArtifactWheelRules.releasedSelection(65, 3));
		assertEquals(ArtifactWheelRules.NONE,
				ArtifactWheelRules.releasedSelection(225, ArtifactWheelRules.CENTER));
	}

	@Test
	void liveSegmentStatusKeepsEveryCombatDecisionVisible() {
		ArtifactWheelRules.SegmentStatus ready = ArtifactWheelRules.segmentStatus(
				12, 20, 0, 80, false, false, -1);
		assertEquals(new ArtifactWheelRules.SegmentStatus(12, true, 0, false, false, -1), ready);

		ArtifactWheelRules.SegmentStatus cooling = ArtifactWheelRules.segmentStatus(
				30, 12, 25, 40, true, false, 6);
		assertEquals(new ArtifactWheelRules.SegmentStatus(30, false, 5, true, false, 6), cooling);

		ArtifactWheelRules.SegmentStatus locked = ArtifactWheelRules.segmentStatus(
				4, -1, 200, 20, false, true, -1);
		assertEquals(new ArtifactWheelRules.SegmentStatus(4, false, 8, false, true, -1), locked);
	}

	@Test
	void authenticatedCooldownSnapshotCountsDownWhileWheelRemainsOpen() {
		assertEquals(80, ArtifactWheelRules.remainingCooldown(100, 20));
		assertEquals(0, ArtifactWheelRules.remainingCooldown(100, 140));
		assertEquals(0, ArtifactWheelRules.remainingCooldown(-1, 5));
	}

	@Test
	void releaseToCastIsExplicitlyOptInWhileSafeReleaseOnlySelects() {
		assertEquals(ArtifactWheelRules.ReleaseAction.SELECT,
				ArtifactWheelRules.releaseAction(false, 225, 2));
		assertEquals(ArtifactWheelRules.ReleaseAction.CAST,
				ArtifactWheelRules.releaseAction(true, 225, 2));
		assertEquals(ArtifactWheelRules.ReleaseAction.NONE,
				ArtifactWheelRules.releaseAction(true, 65, 2));
	}

	@Test
	void responsiveLayoutKeepsAdjacentSegmentLabelsDisjoint() {
		ArtifactWheelRules.Layout standard = ArtifactWheelRules.layout(640, 360);
		assertEquals(120, standard.outerRadius());
		assertEquals(114, standard.glyphRadius());
		assertEquals(82, standard.verticalGlyphRadius());
		assertTrue(standard.nameWidth() >= 80);
		assertTrue(ArtifactWheelRules.adjacentGlyphDistance(standard)
				> standard.nameWidth());

		ArtifactWheelRules.Layout compact = ArtifactWheelRules.layout(320, 240);
		assertEquals(95, compact.outerRadius());
		assertEquals(89, compact.glyphRadius());
		assertEquals(57, compact.verticalGlyphRadius());
		assertEquals(false, compact.showSegmentNames());

		ArtifactWheelRules.Layout highGuiScale = ArtifactWheelRules.layout(320, 180);
		assertEquals(false, highGuiScale.showSegmentNames());
		assertEquals(true, standard.showSegmentNames());
	}

	@Test
	void compactLabelsRemainRecognisableInsteadOfSilentlyClipping() {
		assertEquals("Fireball", ArtifactWheelRules.compactLabel("Fireball", 10));
		assertEquals("Lightning", ArtifactWheelRules.compactLabel("Lightning Strike", 10));
		assertEquals("Hollowed", ArtifactWheelRules.compactLabel("Call the Hollowed", 10));
		assertEquals("Nightfall", ArtifactWheelRules.compactLabel("Nightfall Dominion", 10));
	}
}
