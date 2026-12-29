package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.powers.realm.KeepersEscape.COMPLETE;
import static com.powers.realm.KeepersEscape.PLEA;
import static com.powers.realm.KeepersEscape.POPPY;
import static com.powers.realm.KeepersEscape.STEADY;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeepersEscapeTest {
	@Test
	void instructionsFollowTheSurvivorWithoutRevealingTheEnding() {
		var log=new ArrayList<String>();
		assertFalse(KeepersEscape.started(log));
		assertTrue(KeepersEscape.guide(log).contains("siege"));
		log.add(LarkspurSiege.COMPLETE);
		assertTrue(KeepersEscape.guide(log).contains("936, 100, -3549"));
		log.add(PLEA);
		assertTrue(KeepersEscape.started(log));
		assertTrue(KeepersEscape.guide(log).contains("one poppy"));
		log.add(POPPY);
		String gate=KeepersEscape.guide(log);
		assertTrue(gate.contains("Crouch") && gate.contains("961, 98, -3550") && !gate.contains("poppy"));
		log.add(STEADY);
		String refuge=KeepersEscape.guide(log);
		assertTrue(refuge.contains("934, 93, -3568") && refuge.contains("empty main hand") && !refuge.contains("rope"));
		log.add(COMPLETE);
		assertTrue(KeepersEscape.guide(List.copyOf(log)).contains("safe"));
	}
}
