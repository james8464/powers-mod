package com.powers.power.abilities;

import com.powers.fx.CastPalette;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnergyDrainRulesTest {
	@Test
	void giftNeverOverdrawsOrCreatesEnergy() {
		for (int donor : new int[]{0, 1, 2, 37, 270, Integer.MAX_VALUE}) {
			for (int receiver : new int[]{0, 12, 245, 249, 250}) {
				int amount = EnergyDrainRules.giftAmount(donor, receiver, 250, 120);
				assertTrue(amount >= 0 && amount <= 120);
				assertTrue(amount < donor || amount == 0);
				assertTrue(receiver + amount <= 250);
				assertEquals((long) donor + receiver, (long) (donor - amount) + receiver + amount);
			}
		}
		assertEquals(1, EnergyDrainRules.giftAmount(50, 249, 250, 120));
		assertEquals(0, EnergyDrainRules.giftAmount(1, 0, 250, 120));
		assertEquals(9, EnergyDrainRules.giftAmount(10, 0, 250, 120));
		assertEquals(40, EnergyDrainRules.giftAmount(160, 0, 250, 40));
	}

	@Test
	void mobVitalityDrainScalesForModdedBossesButKeepsHardCaps() {
		assertEquals(30.0F, EnergyDrainRules.mobCompletionDamage(100.0F));
		assertEquals(1_200.0F, EnergyDrainRules.mobCompletionDamage(10_000.0F));
		assertEquals(2.0F, EnergyDrainRules.mobPulseDamage(100.0F));
		assertEquals(40.0F, EnergyDrainRules.mobPulseDamage(10_000.0F));
	}

	@Test
	void resistanceNeedsEightConsecutiveServerObservedTicks() {
		int progress = 0;
		for (int tick = 0; tick < 7; tick++) {
			progress = EnergyDrainRules.resistanceProgress(progress, true);
		}
		assertFalse(EnergyDrainRules.countered(progress));
		assertEquals(0, EnergyDrainRules.resistanceProgress(progress, false));
		assertTrue(EnergyDrainRules.countered(EnergyDrainRules.resistanceProgress(progress, true)));
	}

	@Test
	void fourGroundedTicksBreakTheTetherWithoutChangingTheOrdinaryThreshold() {
		int progress = 0;
		for (int tick = 1; tick <= 4; tick++) {
			progress = EnergyDrainRules.resistanceProgress(progress, true, true);
			assertEquals(2 * tick, progress);
			assertEquals(tick == 4, EnergyDrainRules.countered(progress));
			assertFalse(EnergyDrainRules.countered(tick));
		}
		assertEquals(0, EnergyDrainRules.resistanceProgress(6, false, true));
		assertEquals(8, EnergyDrainRules.resistanceProgress(7, true, true));
		assertEquals(8, EnergyDrainRules.resistanceProgress(Integer.MAX_VALUE, true, false));
	}

	@Test
	void liftingTheRodOrLosingFootingOnlyChangesFutureWork() {
		int progress = EnergyDrainRules.resistanceProgress(3, true, true);
		assertEquals(5, progress);
		progress = EnergyDrainRules.resistanceProgress(progress, true, false);
		assertEquals(6, progress);
		assertFalse(EnergyDrainRules.countered(progress));
		assertTrue(EnergyDrainRules.countered(EnergyDrainRules.resistanceProgress(progress, true, true)));
		assertEquals(0, EnergyDrainRules.resistanceProgress(progress, false, false));
	}

	@Test
	void resistanceBrightensTheBlackTetherWithoutIntroducingColor() {
		int previous = EnergyDrainRules.tetherStressColor(0);
		assertEquals(CastPalette.DARK, previous);
		for (int i = 1; i <= EnergyDrainRules.RESISTANCE_TICKS; i++) {
			int color = EnergyDrainRules.tetherStressColor(i);
			assertEquals((color & 0xFF) * 0x010101, color);
			assertTrue(color > previous);
			previous = color;
		}
		assertEquals(0xD8D8D8, previous);
	}

	@Test
	void mobConversionUsesOneHealthScaledAbsoluteBudget() {
		assertEquals(20, EnergyDrainRules.mobConversionCap(100.0F));
		assertEquals(120, EnergyDrainRules.mobConversionCap(10_000.0F));
		assertEquals(5, EnergyDrainRules.conversionGrant(5, 0, 20));
		assertEquals(3, EnergyDrainRules.conversionGrant(5, 17, 20));
		assertEquals(0, EnergyDrainRules.conversionGrant(120, 20, 20));
	}
}
