package com.powers.power.abilities;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards Chronal Overdrive timing, finite motion, rank caps, and lifecycle. */
class SuperSpeedRulesTest {
	@Test
	void durationUsesExclusiveServerTickBoundary() {
		assertEquals(160, SuperSpeedRules.remainingTicks(100L, 260L, 100L));
		assertEquals(1, SuperSpeedRules.remainingTicks(100L, 260L, 259L));
		assertEquals(0, SuperSpeedRules.remainingTicks(100L, 260L, 260L));
		assertEquals(0, SuperSpeedRules.remainingTicks(100L, 260L, 999L));
	}

	@Test
	void ownedSpeedModifierIsFiniteAndWaterGrounded() {
		assertEquals(1.0, SuperSpeedRules.speedModifier(1.0, false), 0.0001);
		assertEquals(0.35, SuperSpeedRules.speedModifier(1.0, true), 0.0001);
		assertEquals(1.4, SuperSpeedRules.speedModifier(99.0, false), 0.0001);
		assertEquals(0.0, SuperSpeedRules.speedModifier(Double.NaN, false), 0.0001);
		assertEquals(0.0, SuperSpeedRules.speedModifier(-1.0, false), 0.0001);
	}

	@Test
	void trailRejectsStillnessAndTeleportDiscontinuities() {
		assertFalse(SuperSpeedRules.trailAllowed(0.0, 12.0));
		assertTrue(SuperSpeedRules.trailAllowed(4.0, 12.0));
		assertFalse(SuperSpeedRules.trailAllowed(144.1, 12.0));
		assertEquals(8, SuperSpeedRules.trailSegments(4.0));
		assertEquals(24, SuperSpeedRules.trailSegments(30.0));
		assertEquals(0, SuperSpeedRules.trailSegments(Double.NaN));
	}

	@Test
	void pathAwareWakeLodPreservesTurnsAndThinsStraightRuns() {
		assertEquals(3, SuperSpeedRules.wakeStride(1.0));
		assertEquals(2, SuperSpeedRules.wakeStride(0.8));
		assertEquals(1, SuperSpeedRules.wakeStride(0.2));
		assertEquals(1, SuperSpeedRules.wakeStride(Double.NaN));
		assertFalse(SuperSpeedRules.wakeDue(8, 3));
		assertTrue(SuperSpeedRules.wakeDue(9, 3));
		assertTrue(SuperSpeedRules.wakeDue(9, 1));
		var straight = SuperSpeedRules.wakeDecision(Vec3.ZERO, new Vec3(1.0, 0.0, 0.0),
				new Vec3(1.0, 0.0, 0.0), 8, 12.0);
		assertFalse(straight.emit());
		assertEquals(3, straight.stride());
		var corner = SuperSpeedRules.wakeDecision(new Vec3(1.0, 0.0, 0.0),
				new Vec3(1.0, 0.0, 1.0), new Vec3(1.0, 0.0, 0.0), 8, 12.0);
		assertTrue(corner.emit());
		assertEquals(1, corner.stride());
	}

	@Test
	void secondStepReboundMovesBackFromTheCollision() {
		assertEquals(new Vec3(0.0, 0.32, -0.85), SuperSpeedRules.rebound(
				new Vec3(0.0, 0.0, 1.0), 0.85, 0.32));
		assertEquals(Vec3.ZERO, SuperSpeedRules.rebound(Vec3.ZERO, 0.85, 0.32));
		assertEquals(Vec3.ZERO, SuperSpeedRules.rebound(
				new Vec3(Double.NaN, 0.0, 1.0), 0.85, 0.32));
	}

	@Test
	void pressureAndProjectileMotionStayCapped() {
		assertEquals(new Vec3(0.6, 0.18, 0.8), SuperSpeedRules.pressureImpulse(
				Vec3.ZERO, new Vec3(3.0, 8.0, 4.0), 1.0, 0.18));
		assertEquals(Vec3.ZERO, SuperSpeedRules.pressureImpulse(
				Vec3.ZERO, Vec3.ZERO, 1.0, 0.18));
		Vec3 curved = SuperSpeedRules.curveProjectile(
				new Vec3(3.0, 1.0, 4.0), new Vec3(0.0, 0.0, 1.0),
				Vec3.ZERO, 0.35, 2.2);
		assertTrue(curved.x > 0.0);
		assertTrue(curved.length() <= 2.2001);
		assertEquals(Vec3.ZERO, SuperSpeedRules.curveProjectile(
				Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, 0.35, 2.2));
	}

	@Test
	void pressureCounterplayUsesAStablePriority() {
		assertEquals(SuperSpeedRules.PressureDecision.MOVE,
				SuperSpeedRules.pressureDecision(true, false, false,
						false, false, false, true));
		assertEquals(SuperSpeedRules.PressureDecision.PROTECTED,
				SuperSpeedRules.pressureDecision(false, true, true,
						true, true, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.AMETHYST,
				SuperSpeedRules.pressureDecision(true, true, true,
						true, true, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.BODY_ANCHOR,
				SuperSpeedRules.pressureDecision(true, false, true,
						true, true, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.FORCEFIELD,
				SuperSpeedRules.pressureDecision(true, false, false,
						true, true, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.SPELL_WARD,
				SuperSpeedRules.pressureDecision(true, false, false,
						false, true, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.TIME_LOCK,
				SuperSpeedRules.pressureDecision(true, false, false,
						false, false, true, false));
		assertEquals(SuperSpeedRules.PressureDecision.OBSTRUCTED,
				SuperSpeedRules.pressureDecision(true, false, false,
						false, false, false, false));
	}

	@Test
	void rankWorkAndLifecycleHaveHardCaps() {
		assertEquals(8, SuperSpeedRules.pressureTargetLimit(true));
		assertEquals(0, SuperSpeedRules.pressureTargetLimit(false));
		assertEquals(8, SuperSpeedRules.afterimageTargetLimit(true));
		assertEquals(0, SuperSpeedRules.afterimageTargetLimit(false));
		assertEquals(16, SuperSpeedRules.projectileLimit(true));
		assertEquals(0, SuperSpeedRules.projectileLimit(false));

		assertTrue(SuperSpeedRules.overdriveContinues(
				true, true, true, false, false, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				false, true, true, false, false, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, false, true, false, false, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, true, false, false, false, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, true, true, true, false, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, true, true, false, true, true, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, true, true, false, false, false, 259L, 260L));
		assertFalse(SuperSpeedRules.overdriveContinues(
				true, true, true, false, false, true, 260L, 260L));
	}

	@Test
	void fastHeadOnAndOverheadShotsVeerClearWithoutReflecting() {
		for (var from : java.util.List.of(new Vec3(0, 0, 4), new Vec3(5, 0, 0),
				new Vec3(0, 4, 0), new Vec3(-3, 1, -2))) {
			Vec3 curved = SuperSpeedRules.curveProjectile(from, from.scale(-1), Vec3.ZERO, .35, 2.2);
			assertTrue(curved.dot(from) < 0 && curved.length() <= 2.200001);
			double closest = -from.dot(curved) / curved.lengthSqr();
			assertTrue(from.add(curved.scale(closest)).length() > 1.2);
		}
		for (double side : new double[] { -.1, .1 }) {
			var curved = SuperSpeedRules.curveProjectile(new Vec3(0, 0, 3), new Vec3(side, 0, -2),
					Vec3.ZERO, .35, 2.2);
			assertTrue(side * curved.x > 0);
		}
	}
}
