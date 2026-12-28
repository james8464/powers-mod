package com.powers.network;

import com.powers.fx.ShapeFxKind;
import com.powers.fx.HeatVision;
import com.powers.fx.BeamFxStyle;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FxPacketCoalescerTest {
	@Test
	void sharedTargetRenewsEachPairOfEyesOncePerTick() {
		var packets = new FxPacketCoalescer(8);
		var viewer = UUID.randomUUID();
		for (int tick=40;tick<=45;tick++) {
			for (int id : new int[]{7, 8}) {
				String phase = BeamFxStyle.HEAT_VISION.phaseKey(HeatVision.eventId(id,tick,tick-30));
				assertEquals("sustain/"+id,phase);
				assertTrue(packets.allow(tick,viewer,"world",0,0,"beam:HEAT_VISION",phase,64));
				assertFalse(packets.allow(tick,viewer,"world",0,0,"beam:HEAT_VISION",phase,64));
			}
		}
		assertEquals("sustain", BeamFxStyle.MOTE.phaseKey(123));
	}

	@Test
	void independentWardsInOneChunkRefreshTogether() {
		var first = new MagicFxPackets.ShapeFxPayload(1, ShapeFxKind.WARD, 0, 1, 0, 1.32, 0, 1, 0, 17);
		var second = new MagicFxPackets.ShapeFxPayload(2, ShapeFxKind.WARD, 1, 1, 0, 1.32, 0, 1, 0, 18);
		var coalescer = new FxPacketCoalescer(8);
		var viewer = java.util.UUID.randomUUID();
		assertTrue(coalescer.allow(1, viewer, "world", 0, 0, "shape:WARD", MagicFxPackets.shapePhase(first), 60));
		assertTrue(coalescer.allow(1, viewer, "world", 0, 0, "shape:WARD", MagicFxPackets.shapePhase(second), 60));
		assertFalse(coalescer.allow(1, viewer, "world", 0, 0, "shape:WARD", MagicFxPackets.shapePhase(first), 60));
	}

	@Test
	void spellRenewalAndReleaseInTheSameChunkKeepTheirOwnIdentity() {
		var renewal = new MagicFxPackets.ShapeFxPayload(1, ShapeFxKind.ASTRAL, 0, 0, 0, 2, -2, 12, 0, 4);
		var release = new MagicFxPackets.ShapeFxPayload(2, ShapeFxKind.ASTRAL, 0, 0, 0, 2, 3, 12, 0, 4);
		var coalescer = new FxPacketCoalescer(8);
		var viewer = new UUID(0L, 1L);
		assertTrue(coalescer.allow(1, viewer, "world", 0, 0, "shape:ASTRAL", MagicFxPackets.shapePhase(renewal), 60));
		assertTrue(coalescer.allow(1, viewer, "world", 0, 0, "shape:ASTRAL", MagicFxPackets.shapePhase(release), 60));
		assertFalse(coalescer.allow(1, viewer, "world", 0, 0, "shape:ASTRAL", MagicFxPackets.shapePhase(release), 60));
	}

	@Test
	void repeatedActionChunkObserverUpdatesCoalesceForOneTickOnly() {
		FxPacketCoalescer coalescer = new FxPacketCoalescer(8);
		UUID observer = new UUID(0L, 1L);
		assertTrue(coalescer.allow(10, observer, "overworld", 2, 3,
				"energy_beam", "sustain", 64));
		assertFalse(coalescer.allow(10, observer, "overworld", 2, 3,
				"energy_beam", "sustain", 64));
		assertTrue(coalescer.allow(10, observer, "overworld", 2, 3,
				"lightning", "sustain", 72));
		assertTrue(coalescer.allow(10, new UUID(0L, 2L), "overworld", 2, 3,
				"energy_beam", "sustain", 64));
		assertTrue(coalescer.allow(11, observer, "overworld", 2, 3,
				"energy_beam", "sustain", 64));
	}

	@Test
	void semanticPhasesRemainVisuallyDistinctAndTrafficIsMeasured() {
		FxPacketCoalescer coalescer = new FxPacketCoalescer(8);
		UUID observer = new UUID(0L, 1L);

		assertTrue(coalescer.allow(20, observer, "overworld", 4, 5,
				"energy_beam", "sustain", 64));
		assertFalse(coalescer.allow(20, observer, "overworld", 4, 5,
				"energy_beam", "sustain", 64));
		assertTrue(coalescer.allow(20, observer, "overworld", 4, 5,
				"energy_beam", "impact", 80));

		assertEquals(new FxPacketCoalescer.TrafficSnapshot(3, 2, 208, 144),
				coalescer.trafficSnapshot());
		assertEquals(33.333, coalescer.trafficSnapshot().packetReductionPercent(), 0.001);
		assertEquals(30.769, coalescer.trafficSnapshot().byteReductionPercent(), 0.001);

		coalescer.clear();
		assertEquals(new FxPacketCoalescer.TrafficSnapshot(0, 0, 0, 0),
				coalescer.trafficSnapshot());
	}

	@Test
	void boundedCapacityFailsOpenInsteadOfHidingNewMeaning() {
		FxPacketCoalescer coalescer = new FxPacketCoalescer(1);
		UUID observer = new UUID(0L, 1L);
		assertTrue(coalescer.allow(10, observer, "overworld", 0, 0,
				"one", "sustain", 32));
		assertTrue(coalescer.allow(10, observer, "overworld", 1, 0,
				"two", "sustain", 48));
	}
}
