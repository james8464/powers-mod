package com.powers.client.fx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeatVisionAudioTest {
	@Test
	void delayedPacketsCanReuseTheSameVoiceWhileItsFadeIsAudible() {
		assertFalse(ClientHeatVision.expired(2, false));
		assertTrue(ClientHeatVision.expired(3, false));
		assertFalse(ClientHeatVision.expired(3, true));
		assertFalse(ClientHeatVision.expired(4, true));
		assertTrue(ClientHeatVision.expired(5, true));
		assertTrue(ClientHeatVision.expired(-1, true));
	}

	@Test
	void aReloadCanRecoverWithoutRetryingEveryPacketInABatch() {
		assertTrue(ClientHeatVision.checkPlayback(0, -4));
		assertFalse(ClientHeatVision.checkPlayback(42, 42));
		assertFalse(ClientHeatVision.checkPlayback(45, 42));
		assertTrue(ClientHeatVision.checkPlayback(46, 42));
		assertTrue(ClientHeatVision.checkPlayback(1, 42));
	}
}
