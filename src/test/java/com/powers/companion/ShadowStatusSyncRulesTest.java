package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowStatusSyncRulesTest {
	private static final UUID OWNER = new UUID(0, 1);

	@Test
	void sendsOnSuppressionChangeLifecycleBoundaryOrBoundedHeartbeatOnly() {
		var status = new ShadowStatusSyncRules();
		assertTrue(status.publish(OWNER, snapshot(false), 0));
		assertTrue(status.publish(OWNER, snapshot(true), 1));
		assertFalse(status.publish(OWNER, snapshot(true), 20));
		assertTrue(status.publish(OWNER, snapshot(true), 21));
		var recall = new ShadowStatusSyncRules.Snapshot(false, 400, "downed", false, false, 100);
		assertTrue(status.publish(OWNER, recall, 22));
		assertTrue(status.dismiss(OWNER));
		assertFalse(status.dismiss(OWNER));
		assertTrue(status.publish(OWNER, snapshot(false), 23));
		status.clear();
		assertFalse(status.dismiss(OWNER));
	}

	@Test
	void allFiveSessionOffsetsRefreshOncePerSecondEvenAcrossTickWrap() {
		var status = new ShadowStatusSyncRules();
		for (int offset = 0; offset < 5; offset++) {
			var owner = new UUID(1, offset);
			int sent = 0;
			for (int tick = offset; tick < 200; tick += 5) {
				if (status.publish(owner, snapshot(false), Integer.MAX_VALUE - 100 + tick)) sent++;
			}
			assertEquals(10, sent);
		}
	}

	@Test
	void idleMultiplayerTicksNeverRepeatTheSingleDismissal() {
		var status = new ShadowStatusSyncRules();
		for (int index = 0; index < 100; index++) {
			var owner = new UUID(0, index);
			assertFalse(status.dismiss(owner));
			if (index % 2 == 0) status.publish(owner, snapshot(false), 7);
		}
		int packets = 0;
		for (int tick = 0; tick < 1200; tick++) {
			for (int index = 0; index < 100; index++) {
				if (status.dismiss(new UUID(0, index))) packets++;
			}
		}
		assertEquals(50, packets);
	}

	private static ShadowStatusSyncRules.Snapshot snapshot(boolean suppressed) {
		return new ShadowStatusSyncRules.Snapshot(
				true, 900, "follow", false, suppressed, 0);
	}
}
