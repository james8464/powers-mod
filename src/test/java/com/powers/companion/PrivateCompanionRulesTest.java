package com.powers.companion;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrivateCompanionRulesTest {
	@Test
	void onlyTheLastThreeDarknessRanksAnswer() {
		for (int rank = -1; rank <= 11; rank++) {
			assertEquals(rank >= 8 && rank <= 10, PrivateCompanionRules.eligible(true, rank, true, true, false, true));
			assertFalse(PrivateCompanionRules.eligible(false, rank, true, true, false, true));
		}
	}

	@Test
	void eligibilityRequiresEveryShadowCondition() {
		assertTrue(PrivateCompanionRules.eligible(true, 8, true, true, false, true));
		assertFalse(PrivateCompanionRules.eligible(true, 8, true, true, false, false));
		assertFalse(PrivateCompanionRules.eligible(false, 8, true, true, false, true));
		assertFalse(PrivateCompanionRules.eligible(true, 8, false, true, false, true));
		assertFalse(PrivateCompanionRules.eligible(true, 8, true, false, false, true));
		assertTrue(PrivateCompanionRules.eligible(true, 8, true, true, true, true));
	}

	@Test
	void followPointStaysBehindAndTeleportsOnlyPastTwentyBlocks() {
		Vec3 point = PrivateCompanionRules.followPoint(new Vec3(10, 64, 10), new Vec3(0, 0, 1));
		assertEquals(new Vec3(11.75, 64, 7.25), point);
		assertFalse(PrivateCompanionRules.shouldTeleport(new Vec3(0, 0, 0), new Vec3(12, 0, 0)));
		assertTrue(PrivateCompanionRules.shouldTeleport(new Vec3(0, 0, 0), new Vec3(12.01, 0, 0)));
	}

	@Test
	void interactionAuthenticatesSessionDistanceAndViewRay() {
		assertTrue(PrivateCompanionRules.mayInteract(9, 9, 25, 0.9));
		assertFalse(PrivateCompanionRules.mayInteract(8, 9, 25, 0.9));
		assertFalse(PrivateCompanionRules.mayInteract(9, 9, 65, 0.9));
		assertFalse(PrivateCompanionRules.mayInteract(9, 9, 25, 0.4));
	}

	@Test
	void hiddenRepliesReachOnlyOwnerAndRevealedRepliesReachEveryone() {
		UUID owner = UUID.randomUUID();
		UUID other = UUID.randomUUID();
		assertEquals(List.of(owner), PrivateCompanionRules.recipients(
				owner, List.of(owner, other), false));
		assertEquals(List.of(owner, other), PrivateCompanionRules.recipients(
				owner, List.of(owner, other), true));
	}
}
