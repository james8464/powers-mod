package com.powers.power.rites;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Flight interpolation, edge falloff and every distinct light/dark phase on the observer channel. */
class CelestialMotionTest {
	@Test
	void flightAcceleratesAndNeverExtrapolatesPastRange() {
		assertEquals(0.0, CelestialMotion.distance(-1));
		double speed = 0;
		for (int tick = 0; tick < CelestialMotion.FLIGHT_TICKS; tick++) {
			double from = CelestialMotion.distance(tick);
			double middle = CelestialMotion.distance(tick + .5);
			double to = CelestialMotion.distance(tick + 1);
			assertTrue(from < middle && middle < to);
			assertTrue(speed < to - from && to - from < 4.5);
			speed = to - from;
		}
		assertEquals(112.0, CelestialMotion.distance(100), .000001);
		assertEquals(1.0, CelestialMotion.strength(0));
		assertEquals(.75, CelestialMotion.strength(9));
		assertEquals(0.0, CelestialMotion.strength(18));
		assertEquals(0.0, CelestialMotion.strength(200));
	}

	@Test
	void palettesAndBroadsidesSurviveTheWire() {
		var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
		try {
			for (var phase : CelestialRiteCue.Phase.values()) for (int mask = 0; mask < 4; mask++) {
				Vec3 v = phase == CelestialRiteCue.Phase.FLIGHT ? new Vec3(0, 0, -1) : Vec3.ZERO;
				var cue = new CelestialRiteCue(8256, phase, (mask & 1) != 0, (mask & 2) != 0,
						3, new Vec3(25000001.75, -10, -24.25), v);
				CelestialRiteCue.STREAM_CODEC.encode(buffer, cue);
				assertTrue(buffer.readableBytes() <= 42);
				assertEquals(cue, CelestialRiteCue.STREAM_CODEC.decode(buffer));
				assertEquals(0, buffer.readableBytes());
			}
		} finally {
			buffer.release();
		}
	}

	@Test
	void badAgesPositionsAndMotionAreRejected() {
		assertThrows(IllegalArgumentException.class, () -> new CelestialRiteCue(7,
				CelestialRiteCue.Phase.DRAW, false, true, -1, Vec3.ZERO, Vec3.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new CelestialRiteCue(7,
				CelestialRiteCue.Phase.IMPACT, true, false, 0, new Vec3(0, 0, Double.NaN), Vec3.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new CelestialRiteCue(7,
				CelestialRiteCue.Phase.FLIGHT, false, false, 1, Vec3.ZERO, new Vec3(2, 0, 0)));
	}
}
