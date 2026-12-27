package com.powers.power.travel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TravelChunkLoaderTest {
	@Test
	void aColdKingdomHasTimeToGenerateWithoutExtendingTheTicket() {
		var city = TravelChunkLoader.budget("kingdom_passage");
		assertTrue(city.readyInTime(300,440));
		assertFalse(city.readyInTime(300,441));
		assertFalse(TravelChunkLoader.budget("waystep").readyInTime(300,381));
		assertEquals(TravelChunkLoader.DEFAULT_BUDGET.ticketTicks(), city.ticketTicks());
	}

	@Test
	void lateCompletionCannotSettleTheNextRequestByTheSameOwner() {
		var old = new TravelChunkLoader.RequestState();
		var current = new TravelChunkLoader.RequestState();
		old.resolve(TravelChunkLoader.Resolution.REPLACED);
		assertFalse(TravelChunkLoader.ownsCompletion(1, current, 1, old));
		assertFalse(TravelChunkLoader.ownsCompletion(1, current, 2, current));
		assertTrue(TravelChunkLoader.ownsCompletion(1, current, 1, current));
		current.resolve(TravelChunkLoader.Resolution.TIMEOUT);
		assertFalse(TravelChunkLoader.ownsCompletion(1, current, 1, current));
	}

	@Test
	void readinessMustArriveWithinTheServerTickDeadline() {
		TravelChunkLoader.Budget budget = new TravelChunkLoader.Budget(80, 200);

		assertTrue(budget.readyInTime(1000, 1080));
		assertFalse(budget.readyInTime(1000, 1081));
	}

	@Test
	void loadingTicketOutlivesTheWaitAndLongestTeleportStorm() {
		assertThrows(IllegalArgumentException.class, () -> new TravelChunkLoader.Budget(80, 120));
		assertTrue(TravelChunkLoader.DEFAULT_BUDGET.ticketTicks()
				>= TravelChunkLoader.DEFAULT_BUDGET.waitTicks() + TravelChunkLoader.MAX_FOLLOWUP_TICKS);
		assertEquals(TravelChunkLoader.MAX_FOLLOWUP_TICKS,
				TravelChunkLoader.releaseDelayTicks(TravelChunkLoader.Resolution.READY));
		assertEquals(0, TravelChunkLoader.releaseDelayTicks(TravelChunkLoader.Resolution.TIMEOUT));
	}

	@Test
	void requestStateSettlesExactlyOnceAcrossReadyTimeoutAndReplacement() {
		TravelChunkLoader.RequestState ready = new TravelChunkLoader.RequestState();
		assertTrue(ready.resolve(TravelChunkLoader.Resolution.READY));
		assertFalse(ready.resolve(TravelChunkLoader.Resolution.TIMEOUT));
		assertEquals(TravelChunkLoader.Resolution.READY, ready.resolution());

		TravelChunkLoader.RequestState replaced = new TravelChunkLoader.RequestState();
		assertTrue(replaced.resolve(TravelChunkLoader.Resolution.REPLACED));
		assertFalse(replaced.resolve(TravelChunkLoader.Resolution.READY));
		assertEquals(TravelChunkLoader.Resolution.REPLACED, replaced.resolution());
	}

	@Test
	void admissionAppliesGlobalAndPerDimensionBackpressureButAllowsReplacement() {
		assertTrue(TravelChunkLoader.mayAdmit(63, 23, false));
		assertFalse(TravelChunkLoader.mayAdmit(64, 0, false));
		assertFalse(TravelChunkLoader.mayAdmit(10, 24, false));
		assertTrue(TravelChunkLoader.mayAdmit(64, 24, true));
	}

	@Test
	void diagnosticReasonsAreBoundedAndControlFree() {
		assertEquals("realm_crystal", TravelChunkLoader.safeReason("realm_crystal"));
		assertEquals("unknown", TravelChunkLoader.safeReason("\u0000\n"));
		assertEquals(48, TravelChunkLoader.safeReason("x".repeat(100)).length());
	}
}
