package com.powers.companion;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShadowTurnSceneTest {
	@Test
	void snapshotIsLazyAndSharedOnlyWithinTheCurrentTurn() {
		var captures = new AtomicInteger();
		var first = ShadowCompanionMessaging.turnScene(() -> "torch " + captures.incrementAndGet());
		var other = ShadowCompanionMessaging.turnScene(() -> "bow " + captures.incrementAndGet());
		assertEquals(0, captures.get());
		assertEquals("torch 1", first.get());
		assertEquals("bow 2", other.get());
		assertEquals("torch 1", first.get());
		assertEquals("bow 2", other.get());

		var next = ShadowCompanionMessaging.turnScene(() -> "shield " + captures.incrementAndGet());
		assertEquals("shield 3", next.get());
		assertEquals(3, captures.get());
	}
}
