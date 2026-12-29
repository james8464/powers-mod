package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecondPulseTest {
	@Test
	void aVisitorCanFindTheLecternAndComeBackAfterHearingTheHeart() {
		var first=SecondPulse.invitation(List.of());
		assertTrue(first.contains(SecondPulse.DESK.toShortString()) && first.contains("Yellow Crystal"));
		var directions=SecondPulse.guide(List.of());
		assertTrue(directions.contains(SecondPulse.HEART.toShortString()) && directions.contains("Yellow Crystal"));
		assertFalse(directions.contains("Obsidian"));
		var heard=List.of(SecondPulse.HEARD);
		String choice=SecondPulse.guide(heard);
		assertTrue(choice.contains("1173, 64, -2928") && choice.contains("offhand") && choice.contains("Choose once"));
		assertTrue(choice.contains("Left · Gold") && SecondPulse.GOLD.getZ()<SecondPulse.HEART.getZ());
		assertTrue(choice.contains("Right · Obsidian") && SecondPulse.DARK.getZ()>SecondPulse.HEART.getZ());
		assertTrue(choice.contains("in sight") && choice.contains("both unteamed"));
		assertFalse(SecondPulse.invitation(heard).isEmpty());
		for (var end:List.of(SecondPulse.BRACED,SecondPulse.DRAWN)) {
			var done=List.of(SecondPulse.HEARD,end);
			assertTrue(SecondPulse.invitation(done).isEmpty());
			assertFalse(SecondPulse.guide(done).contains("Choose once"));
		}
	}
}
