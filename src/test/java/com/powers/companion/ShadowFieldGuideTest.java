package com.powers.companion;

import com.powers.entity.FirstVessel;
import com.powers.realm.ColourKingdom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.Topic.*;
import static com.powers.companion.ShadowFieldGuide.*;
import static org.junit.jupiter.api.Assertions.*;

class ShadowFieldGuideTest {
	private static ShadowRequest parse(String text) {
		return ShadowRequestParser.parse("Shadow, " + text, ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning", "powers:lightning_strike"), Map.of()));
	}

	@Test
	void questionsArePrivateButCommandsStillUseTheNormalRouter() {
		for (String phrase : List.of("what’s the Vessel casting?", "how do I stop him?",
				"How many seals are left?", "Can we interrupt the First Vessel?",
				"what spell is he preparing?", "what is the boss up to?")) {
			assertEquals(VESSEL, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		for (String phrase : List.of("where is the next fare?", "which fares am I missing?",
				"tell me where the ferry ticket is")) {
			assertEquals(FARE, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		assertEquals(THRONE, topic("directions to the blue throne"));
		assertEquals(CREATURE, topic("how badly hurt is the mob I'm aiming at?"));
		assertEquals(NEAREST, topic("nearby creature status"));
		assertEquals(NONE, topic("How are you holding up?"));
		assertEquals(NONE, topic("Who created the First Vessel?"));
		assertEquals(NONE, topic("How much health does James have?"));
		assertEquals(ShadowRequest.Kind.ATTACK, parse("attack the First Vessel").kind());
		assertEquals(ShadowRequest.Kind.USE_POWER, parse("cast lightning on the Vessel").kind());
		assertFalse(privateQuestion(parse("could you attack him?")));
		assertFalse(privateQuestion(parse("guard the throne")));
		assertFalse(privateQuestion(parse("stop")));
	}

	@Test
	void aLiveWarningOnlyOffersStormCountersWhenThereAreSealsToBreak() {
		assertTrue(warning(null).contains("quiet"));
		var suture = warning(new FirstVessel.Telegraph("world_suture", 2, false));
		assertTrue(suture.contains("World Suture") && suture.contains("2 seals"));
		var last = warning(new FirstVessel.Telegraph("last_firmament", 1, false));
		assertTrue(last.contains("Last Firmament") && last.contains("One seal") && last.contains("Lightning Strike"));
		var healing = warning(new FirstVessel.Telegraph("reconstitution", 0, false));
		assertTrue(healing.contains("8%") && healing.contains("Light field"));
		assertTrue(warning(new FirstVessel.Telegraph("void_beam", 0, true)).contains("line of sight"));
		assertFalse(warning(new FirstVessel.Telegraph("forcefield", 0, false)).contains("line of sight"));
	}

	@Test
	void theOwnersReceiptsChooseTheNextCityAndTheHubLegIsSkippedInsideIt() {
		var red = ColourKingdom.RED;
		var orange = ColourKingdom.ORANGE;
		String first = route(FARE, "where is my next fare?", List.of(), false, 0, 0);
		assertTrue(first.contains(red.title()) && first.contains("8, 65, -3116") && first.contains("8, 67, -4251"));
		String next = route(FARE, "next fare", List.of("bellwake_fare_red", "bellwake_fare_blue"),
				true, orange.x(), orange.z() + ColourKingdom.RETURN_Z);
		assertTrue(next.contains(orange.title()) && next.contains("Brush") && !next.contains("gate"));
		assertTrue(route(THRONE, "where is the throne?", List.of(), true, orange.x(), orange.z()).contains(orange.title()));
		assertTrue(route(THRONE, "where is the Tidehaven throne?", List.of(), true, red.x(), red.z())
				.contains(ColourKingdom.BLUE.title()));
		assertTrue(route(THRONE, "where is the throne?", List.of(), false, red.x(), red.z()).contains("colour"));
		var all = ColourKingdom.ALL.stream().map(k -> "bellwake_fare_" + k.id()).toList();
		assertTrue(route(FARE, "next fare", all, false, 0, 0).contains("all seven"));
	}
}
