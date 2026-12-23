package com.powers.network;

import com.powers.fx.FxLodTier;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Guards the observer-specific Celestial Ruin tier carried to the client renderer. */
class CelestialRuinPacketsTest {
	@Test
	void observerTierSurvivesNetworkRoundTrip() {
		var expected = new CelestialRuinPackets.Payload(
				CelestialRuinPackets.Phase.SUSTAIN, 10.5, -20.0, 30.25, 87, FxLodTier.FAR);
		ByteBuf bytes = Unpooled.buffer();
		try {
			RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes, RegistryAccess.EMPTY);
			CelestialRuinPackets.Payload.STREAM_CODEC.encode(buffer, expected);
			assertEquals(expected, CelestialRuinPackets.Payload.STREAM_CODEC.decode(buffer));
		} finally {
			bytes.release();
		}
	}

	@Test
	void darkPaletteSurvivesEveryPhaseIncludingAgeZero() {
		ByteBuf bytes = Unpooled.buffer();
		try {
			RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes, RegistryAccess.EMPTY);
			for (var phase : CelestialRuinPackets.Phase.values()) {
				for (int age : new int[]{0, 1, 1_200, 1_390}) {
					var cue = new CelestialRuinPackets.Payload(phase, 0, 100, 0, age, FxLodTier.NEAR, true);
					CelestialRuinPackets.Payload.STREAM_CODEC.encode(buffer, cue);
					assertEquals(cue, CelestialRuinPackets.Payload.STREAM_CODEC.decode(buffer));
					assertEquals(0, buffer.readableBytes());
				}
			}
		} finally {
			bytes.release();
		}
	}

	@Test
	void nonFiniteAndHiddenCuesFailClosed() {
		assertThrows(IllegalArgumentException.class, () -> new CelestialRuinPackets.Payload(
				CelestialRuinPackets.Phase.BEGIN, Double.NaN, 0.0, 0.0, 0, FxLodTier.NEAR));
		assertThrows(IllegalArgumentException.class, () -> new CelestialRuinPackets.Payload(
				CelestialRuinPackets.Phase.END, 0.0, 0.0, 0.0, 0, FxLodTier.HIDDEN));
	}
}
