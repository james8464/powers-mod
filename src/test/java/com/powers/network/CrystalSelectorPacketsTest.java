package com.powers.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CrystalSelectorPacketsTest {
	@Test
	void blueprintSelectionKeepsStableIdsAndServerAuthoredLabels() {
		var expected = new CrystalSelectorPackets.OptionsPayload(42L, "creativity_manifestation",
				List.of("powers:orange_chamber", "powers:scriptorium"),
				List.of("Amber Atelier", "Roseglass Library"), 1);
		ByteBuf bytes = Unpooled.buffer();
		try {
			RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes, RegistryAccess.EMPTY);
			CrystalSelectorPackets.OptionsPayload.STREAM_CODEC.encode(buffer, expected);
			assertEquals(expected, CrystalSelectorPackets.OptionsPayload.STREAM_CODEC.decode(buffer));
		} finally {
			bytes.release();
		}
		org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () ->
				new CrystalSelectorPackets.OptionsPayload(42L, "size_shift", List.of("0.5"), List.of(), 2));
	}

	@Test
	void discoveredModesSurviveTheRealSelectorPayloadCodec() {
		var expected = new CrystalSelectorPackets.OpenPayload(42L,
				List.of("inferno", "life_bloom", "middleworld"),
				List.of("life_bloom"), 2);
		ByteBuf bytes = Unpooled.buffer();
		try {
			RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes, RegistryAccess.EMPTY);
			CrystalSelectorPackets.OpenPayload.STREAM_CODEC.encode(buffer, expected);
			assertEquals(expected, CrystalSelectorPackets.OpenPayload.STREAM_CODEC.decode(buffer));
		} finally {
			bytes.release();
		}
	}
}
