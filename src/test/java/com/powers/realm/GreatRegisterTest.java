package com.powers.realm;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreatRegisterTest {
	@Test
	void aReadersOwnChoicesChangeTheRollWithoutRevealingFutureEvents() {
		var first=GreatRegister.entry(List.of());
		assertTrue(first.contains("eighth"));
		assertFalse(first.contains("guard") || first.contains("market") || first.contains("Still Sea"));
		assertTrue(GreatRegister.entry(List.of(StillSeaTrial.COMPLETE)).contains("8, 64, 966"));
		var keeper=List.of(WhiteWitness.KEEP,CinderCountermand.COMPLETE);
		String kept=GreatRegister.entry(keeper),lent=GreatRegister.entry(List.of(WhiteWitness.LEND));
		assertTrue(kept.contains("guard’s name") && kept.contains("market") && !kept.contains("lent"));
		assertTrue(lent.contains("light you lent") && !lent.contains("market"));
		assertTrue(GreatRegister.guide(keeper).contains("market roll"));
		assertTrue(GreatRegister.guide(List.of()).contains("8, 96, -3309"));
	}

	@Test
	void eachCrystalPointsToItsOwnSiteAndCompletedWatchesCanPointToMissingFares() {
		var destinations=new HashSet<String>();
		for (var k:ColourKingdom.ALL) {
			var route=GreatRegister.route(k,List.of());
			assertTrue(destinations.add(route));
			String target=switch (k) {
				case ORANGE -> GlassLesson.BELL.toShortString();
				case YELLOW -> SecondPulse.DESK.toShortString();
				case BLUE -> VaultWake.SEAL.toShortString();
				case INDIGO -> "-1262, 240, -3366";
				case RED, GREEN, VIOLET -> WatchPost.at(k.ordinal()).plate.toShortString();
			};
			assertTrue(route.contains(target),route);
		}
		var k=ColourKingdom.GREEN;
		String watch=WatchPost.HOSPICE.key();
		assertTrue(GreatRegister.route(k,List.of(watch)).contains(SevenFares.copper(k)));
		assertFalse(GreatRegister.route(k,List.of(watch,SevenFares.key(k))).contains("missing fare"));
	}
}
