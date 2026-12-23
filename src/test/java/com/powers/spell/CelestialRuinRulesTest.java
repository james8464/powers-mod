package com.powers.spell;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CelestialRuinRulesTest {
	@Test
	void capsPlayerLaunchWithoutBoostingDistantTargetsOrChangingMobImpulse() {
		assertEquals(4.5, CelestialRuinRules.impactImpulse(1, true));
		assertEquals(18, CelestialRuinRules.impactImpulse(0, false));
		assertEquals(CelestialRuinRules.knockback(5999), CelestialRuinRules.impactImpulse(5999, true));
		assertEquals(0, CelestialRuinRules.impactImpulse(6000, true));
	}

	@Test
	void ritualCountsDownForExactlyOneMinute() {
		assertEquals(1_200, CelestialRuinRules.COUNTDOWN_TICKS);
		assertEquals(50, CelestialRuinRules.BEAM_RADIUS);
	}

	@Test
	void chunkTicketsAreDeferredAndGrowOnlyDuringTheFinalFiveSeconds() {
		assertEquals(-1, CelestialRuinTicketRules.radiusForCountdown(1_200, false, 9));
		assertEquals(-1, CelestialRuinTicketRules.radiusForCountdown(101, false, 9));
		assertEquals(1, CelestialRuinTicketRules.radiusForCountdown(100, false, 9));
		assertEquals(5, CelestialRuinTicketRules.radiusForCountdown(50, false, 9));
		assertEquals(9, CelestialRuinTicketRules.radiusForCountdown(0, false, 9));
		assertEquals(9, CelestialRuinTicketRules.radiusForCountdown(900, true, 9));
	}

	@Test
	void outermostRingHasTimeToLoadBeforeImpact() {
		int[] intervals = new int[10];
		int previous = 0;
		for (int remaining = 100; remaining > 0; remaining--) {
			int radius = CelestialRuinTicketRules.radiusForCountdown(remaining, false, 9);
			assertTrue(radius == previous || radius == previous + 1);
			intervals[radius]++;
			previous = radius;
		}
		for (int radius = 1; radius <= 9; radius++) assertTrue(intervals[radius] >= 11);
		assertEquals(0, CelestialRuinTicketRules.radiusForCountdown(1, false, 0));
	}

	@Test
	void detonationIsAtLeastTwentyTimesTheLivingForcePeakDamage() {
		assertTrue(CelestialRuinRules.PEAK_DAMAGE >= 20_000.0f);
		assertEquals(6_000, CelestialRuinRules.DAMAGE_RADIUS);
		assertTrue(CelestialRuinRules.damage(0.0) >= 20_000.0f);
		assertTrue(CelestialRuinRules.damage(1_000.0) >= 100.0f);
		assertTrue(CelestialRuinRules.damage(5_999.0) > 0.0f);
		assertEquals(0.0f, CelestialRuinRules.damage(6_000.0), 0.001f);
	}

	@Test
	void damageAndKnockbackFollowTheExactAuthoredFalloff() {
		assertEquals(50_000.0f, CelestialRuinRules.damage(0.0), 0.001f);
		assertEquals(40_500.0f, CelestialRuinRules.damage(600.0), 0.01f);
		assertEquals(12_500.0f, CelestialRuinRules.damage(3_000.0), 0.01f);
		assertEquals(500.0f, CelestialRuinRules.damage(5_400.0), 0.01f);
		assertEquals(18.0, CelestialRuinRules.knockback(0.0), 0.000001);
		assertEquals(18.0 * Math.pow(0.5, 0.65), CelestialRuinRules.knockback(3_000.0), 0.000001);
		assertEquals(0.0f, CelestialRuinRules.damage(-1.0), 0.0f);
		assertEquals(0.0f, CelestialRuinRules.damage(Double.NaN), 0.0f);
		assertEquals(0.0, CelestialRuinRules.knockback(-1.0), 0.0);
		assertEquals(0.0, CelestialRuinRules.knockback(Double.POSITIVE_INFINITY), 0.0);
	}

	@Test
	void damageQueryCoversTheDimensionsEntireBuildHeight() {
		AABB bounds = CelestialRuinRules.damageBounds(new Vec3(12.5, 64.0, -8.5), -64, 320);
		assertEquals(-64.0, bounds.minY, 0.001);
		assertEquals(320.0, bounds.maxY, 0.001);
		assertEquals(12.5 - CelestialRuinRules.DAMAGE_RADIUS, bounds.minX, 0.001);
		assertEquals(12.5 + CelestialRuinRules.DAMAGE_RADIUS, bounds.maxX, 0.001);
		assertEquals(-8.5 - CelestialRuinRules.DAMAGE_RADIUS, bounds.minZ, 0.001);
		assertEquals(-8.5 + CelestialRuinRules.DAMAGE_RADIUS, bounds.maxZ, 0.001);
	}

	@Test
	void shockwaveThrowsBodiesAcrossTheFullDamageRadius() {
		assertTrue(CelestialRuinRules.knockback(0.0) >= 10.0);
		assertTrue(CelestialRuinRules.knockback(5_999.0) > 0.0);
		assertEquals(0.0, CelestialRuinRules.knockback(6_000.0), 0.0001);
	}

	@Test
	void destructionSphereHasAHardBoundary() {
		assertTrue(CelestialRuinRules.insideBlast(120, 0, 0));
		assertFalse(CelestialRuinRules.insideBlast(121, 0, 0));
		assertTrue(CelestialRuinRules.insideBlast(0, -120, 0));
		assertTrue(CelestialRuinRules.insideBlast(0, 0, 120));
		assertFalse(CelestialRuinRules.insideBlast(85, 85, 0));
		assertFalse(CelestialRuinRules.insideBlast(0, 0, -121));
	}

	@Test
	void surfaceFrontVisitsEveryColumnOnceAndResumesAtRayBoundaries() {
		int r = CelestialRuinRules.SURFACE_RADIUS;
		int width = 2 * r + 1;
		var seen = new java.util.BitSet(width * width);
		int previousRadius = 0;
		int scars = 0;
		int steps = CelestialRuinRules.aftershockTotalSteps();
		assertEquals(steps, CelestialRuinRules.SURFACE_TICKS * CelestialRuinRules.AFTERSHOCK_WORK_PER_TICK);
		for (int step = 0; step < steps; step++) {
			int start = CelestialRuinFront.start(step);
			int end = CelestialRuinFront.start(step + 1);
			assertTrue(end - start <= 3);
			for (int i = start; i < end; i++) {
				int x = CelestialRuinFront.x(i);
				int z = CelestialRuinFront.z(i);
				int distance = (int) Math.sqrt(x * x + z * z);
				assertTrue(distance >= previousRadius && x * x + z * z <= r * r);
				previousRadius = distance;
				int index = (x + r) * width + z + r;
				assertFalse(seen.get(index));
				seen.set(index);
				int depth = CelestialRuinFront.depth(x, z);
				assertTrue(depth >= 0 && depth <= 41);
				if (distance > CelestialRuinRules.BLAST_RADIUS && depth > 0) scars++;
			}
		}
		assertTrue(scars > 180_000);
		assertEquals(0, CelestialRuinFront.depth(r + 1, 0));
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				assertEquals(x * x + z * z <= r * r, seen.get((x + r) * width + z + r));
			}
		}
	}

	@Test
	void radialAftershockCreatesThousandsOfBlocksOfBoundedStreaks() {
		assertTrue(CelestialRuinRules.aftershockTotalSteps() >= 40_000);
		CelestialRuinRules.AftershockOffset first = CelestialRuinRules.aftershockOffset(0);
		CelestialRuinRules.AftershockOffset last = CelestialRuinRules.aftershockOffset(
				CelestialRuinRules.aftershockTotalSteps() - 1);
		assertTrue(Math.hypot(first.x(), first.z()) <= CelestialRuinRules.DAMAGE_RADIUS);
		assertTrue(Math.hypot(last.x(), last.z()) <= CelestialRuinRules.DAMAGE_RADIUS + 1.0);
		assertEquals(first, CelestialRuinRules.aftershockOffset(0));
		assertEquals(new CelestialRuinRules.AftershockOffset(4, 0), first);
		assertEquals(first, CelestialRuinRules.aftershockOffset(-100));
		assertEquals(last, CelestialRuinRules.aftershockOffset(Integer.MAX_VALUE));
		assertEquals(new CelestialRuinRules.AftershockOffset(0, 4),
				CelestialRuinRules.aftershockOffset(24));
		assertEquals(new CelestialRuinRules.AftershockOffset(-4, 0),
				CelestialRuinRules.aftershockOffset(48));
	}

	@Test
	void livingForceCleanupSurvivesOptionalTerrainSafetyPolicy() {
		assertTrue(CelestialRuinRules.shouldDestroy(true, true, false, false));
		assertTrue(CelestialRuinRules.shouldDestroy(true, false, false, false));
		assertFalse(CelestialRuinRules.shouldDestroy(false, false, false, true));
		assertFalse(CelestialRuinRules.shouldDestroy(false, true, true, false));
		assertTrue(CelestialRuinRules.shouldDestroy(false, true, true, true));
	}

	@Test
	void aftershockFireObeysTerrainAndSafeZoneProtection() {
		assertTrue(CelestialRuinRules.shouldIgnite(true, false));
		assertFalse(CelestialRuinRules.shouldIgnite(false, false));
		assertFalse(CelestialRuinRules.shouldIgnite(true, true));
	}

	@Test
	void structuralScarsLoseDepthAcrossTheSixThousandBlockReach() {
		assertEquals(6, CelestialRuinRules.structuralScarDepth(0.0, 5));
		// A sample of -1 selects the maximum depth in each band.
		assertEquals(4, CelestialRuinRules.structuralScarDepth(1_200.0, -1));
		assertEquals(2, CelestialRuinRules.structuralScarDepth(3_600.0, -1));
		assertEquals(1, CelestialRuinRules.structuralScarDepth(5_400.0, -1));
		assertEquals(1, CelestialRuinRules.structuralScarDepth(5_999.0, 99));
		assertEquals(0, CelestialRuinRules.structuralScarDepth(6_000.0, 0));
		assertEquals(0, CelestialRuinRules.structuralScarDepth(Double.NaN, 0));
	}
}
