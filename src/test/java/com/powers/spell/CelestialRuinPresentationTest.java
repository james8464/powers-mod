package com.powers.spell;

import com.powers.fx.FxLodTier;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CelestialRuinPresentationTest {
	@org.junit.jupiter.api.Test
	void renewalsDoNotRepeatTheDescentOrRestartDuringAHold() {
		int previous = -1;
		int transitions = 0;
		for (int age = 0; age < 1400; age += CelestialRuinPresentation.BEAM_REFRESH_TICKS) {
			int stage = CelestialRuinPresentation.warningStage(age);
			if (stage >= 0 && stage != previous) transitions++;
			if (age >= 1080) org.junit.jupiter.api.Assertions.assertEquals(age < 1200 ? 5 : -1, stage);
			previous = stage;
		}
		org.junit.jupiter.api.Assertions.assertEquals(6, transitions);
	}

	@Test
	void distantColumnUsesTheAlwaysVisibleParticlePath() throws Exception {
		String source = Files.readString(Path.of(System.getProperty("user.dir"),
				"src/client/java/com/powers/client/fx/ClientCelestialRuinFx.java"));
		assertFalse(source.contains("client.level.addParticle("),
				"ordinary client particles are culled beyond 32 blocks");
		assertEquals(5, source.split("addAlwaysVisibleParticle\\(", -1).length - 1);
		assertEquals(5, source.split("true,", -1).length - 1,
				"always-visible particles must also override vanilla's 32-block limiter");
	}

	@Test
	void flashHoldsUntilExcavationFinishesWithMinimumAndFailsafe() {
		int pending = CelestialRuinPresentation.FLASH_TICKS;
		int clear = pending;
		for (int time = 1; time <= CelestialRuinPresentation.FLASH_TICKS; time++) {
			pending = CelestialRuinPresentation.advanceFlash(pending, true);
			clear = CelestialRuinPresentation.advanceFlash(clear, false);
			if (time <= 100) assertEquals(255, CelestialRuinPresentation.flashAlpha(clear));
			if (time <= 540) assertEquals(255, CelestialRuinPresentation.flashAlpha(pending));
			if (time >= 160) assertEquals(0, clear);
		}
		assertEquals(0, pending);
		assertEquals(60, CelestialRuinPresentation.advanceFlash(130, false));
	}

	@Test
	void beamPacketsRefreshBeforeTheirClientLeaseExpires() {
		assertTrue(CelestialRuinPresentation.BEAM_LEASE_TICKS
				> CelestialRuinPresentation.BEAM_REFRESH_TICKS);
		assertTrue(CelestialRuinPresentation.BEAM_VIEW_RADIUS >= 6_000);
		assertTrue(CelestialRuinPresentation.BEAM_VERTICAL_SLICES >= 10,
				"a four-band ring stack is not a sky-height column");
		assertTrue(CelestialRuinPresentation.clientBeamParticleCount() >= 64);
		assertTrue(CelestialRuinPresentation.clientBeamParticleCount() <= 128);
	}

	@Test
	void distanceTiersRetainTheFullColumnBoundaryWhileReducingDensity() {
		var near = CelestialRuinPresentation.columnDensity(FxLodTier.NEAR);
		var mid = CelestialRuinPresentation.columnDensity(FxLodTier.MID);
		var far = CelestialRuinPresentation.columnDensity(FxLodTier.FAR);
		assertEquals(124, near.particleCount());
		assertEquals(50, mid.particleCount());
		assertEquals(25, far.particleCount());
		assertEquals(24, near.boundaryParticles());
		assertEquals(16, mid.boundaryParticles());
		assertEquals(12, far.boundaryParticles());
		assertTrue(far.verticalSlices() >= 6,
				"far observers still need a sky-height event silhouette");
	}

	@Test
	void tinnitusOutlastsTheOpaqueFlashAndFadesCleanly() {
		assertTrue(CelestialRuinPresentation.RINGING_TICKS
				> CelestialRuinPresentation.FLASH_TICKS);
		assertEquals(1.0F, CelestialRuinPresentation.ringingVolume(
				CelestialRuinPresentation.RINGING_TICKS), 0.001F);
		assertTrue(CelestialRuinPresentation.ringingVolume(20) < 0.5F);
		assertEquals(0.0F, CelestialRuinPresentation.ringingVolume(0), 0.001F);
	}

	@Test
	void detonationAudioUsesARestrainedObserverTierGain() {
		assertEquals(1.0F, CelestialRuinPresentation.audioGain(FxLodTier.NEAR));
		assertEquals(0.55F, CelestialRuinPresentation.audioGain(FxLodTier.MID));
		assertEquals(0.28F, CelestialRuinPresentation.audioGain(FxLodTier.FAR));
		assertEquals(0.0F, CelestialRuinPresentation.audioGain(FxLodTier.HIDDEN));
	}

	@Test
	void falloutAndCloudDisplacementRemainFiniteAtEveryLod() {
		assertEquals(600, CelestialRuinPresentation.AFTERMATH_TICKS);
		assertEquals(4, CelestialRuinPresentation.MAX_AFTERMATH_EVENTS);
		for (FxLodTier tier : FxLodTier.values()) {
			var density = CelestialRuinPresentation.aftermathDensity(tier);
			assertTrue(density.ashParticles() >= 0 && density.ashParticles() <= 24);
			assertTrue(density.cloudParticles() >= 0 && density.cloudParticles() <= 32);
		}
		assertTrue(CelestialRuinPresentation.aftermathDensity(FxLodTier.NEAR).particleCount()
				> CelestialRuinPresentation.aftermathDensity(FxLodTier.FAR).particleCount());
		assertEquals(0, CelestialRuinPresentation.aftermathDensity(FxLodTier.HIDDEN).particleCount());
		assertEquals(1.0F, CelestialRuinPresentation.ashStrength(600), 0.001F);
		assertEquals(0.0F, CelestialRuinPresentation.ashStrength(0), 0.001F);
	}
}
