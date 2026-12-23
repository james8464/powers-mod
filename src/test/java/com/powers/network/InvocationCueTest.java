package com.powers.network;

import com.powers.testing.network.PacketFaultFamilies;
import com.powers.testing.network.PacketFaultFamily;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvocationCueTest {
	@Test
	void keepsTheSeedAndRgbDistinctFromThePattern() {
		for (int pattern = 0; pattern <= 5; pattern++) {
			var cue = InvocationCue.unpack(pattern << 24 | 0xff8040, Integer.MIN_VALUE);
			assertEquals(new InvocationCue(0xff8040, Integer.MIN_VALUE, pattern), cue);
			assertEquals(PacketFaultFamily.MAGIC_FX, PacketFaultFamilies.classify(cue));
		}
		assertThrows(IllegalArgumentException.class, () -> InvocationCue.unpack(-1, 0));
		assertThrows(IllegalArgumentException.class, () -> new InvocationCue(0x1000000, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> new InvocationCue(0, 0, 6));
	}
}
