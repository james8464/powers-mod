package com.powers.companion;

import com.powers.entity.FirstVessel;
import com.powers.realm.ColourKingdom;
import com.powers.realm.WatchPost;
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
		for (String phrase : List.of("what’s my next harbour delivery?", "any errands in Coppercross?",
				"which orange kingdom jobs are left?", "next harbor chore")) {
			assertEquals(HARBOUR, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		assertEquals(VAULT,topic("how do I wake the buried watch?"));
		assertTrue(privateQuestion(parse("where is the blue tomb?")));
		assertTrue(route(VAULT,"where is the blue tomb?",List.of(),true,0,0).contains("birches"));
		assertTrue(route(VAULT,"where is Ember Lodge?",List.of("bellwake_vault_blue"),true,0,0).contains("one way"));
		assertEquals(THRONE, topic("directions to the blue throne"));
		for (String phrase : List.of("where is the next watch post?", "where is the Blue watch?",
				"where’s the nearest watchpost?", "directions to Tidehaven’s watch station")) {
			assertEquals(WATCH, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		for (String phrase : List.of("which bells are linked?", "what bells can you hear?", "how many watches are connected?")) {
			assertEquals(LINKS, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		assertEquals(NONE, topic("How do I answer the third bell?"));
		for (String phrase : List.of("Who was the eighth passenger?", "Who carried Iven’s daughter?",
				"Tell me about the eighth fare.")) {
			assertEquals(NONE, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		assertFalse(privateQuestion(parse("watch over Finch")));
		assertFalse(privateQuestion(parse("check the hub bells")));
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
	void theTravellerRemembersWhichSideOfTheGateTheyAreOn() {
		var journal = List.of("bellwake_vault_blue","ember_lodge_arrival");
		String why = "why did the portal let me through?";
		assertEquals(ShadowRequest.Kind.DIAGNOSE, parse(why).kind());
		for (String phrase : List.of(why, "how did that gate let us in?", "why did the violet portal open for me?",
				"Please, tell me why this arch let us through.")) {
			assertTrue(privateQuestion(parse(phrase)), phrase);
			assertEquals(VAULT,topic(phrase), phrase);
			assertTrue(route(VAULT,phrase,journal,true,-62,-4538).contains("both of us"), phrase);
		}
		for (String phrase : List.of("where do I take these cookies?", "where do I deliver this parcel?",
				"Who should I bring the honey bottles to?", "where can we drop off our white wool?",
				"Please, where do I hand in my orange tulips?", "who needs these planks?", "who wants my raw cod?")) {
			assertEquals(HARBOUR,topic(phrase),phrase);
			assertTrue(privateQuestion(parse(phrase)),phrase);
		}
		assertEquals(ShadowRequest.Kind.DIAGNOSE, parse("why did it fail?").kind());
		assertFalse(privateQuestion(parse("why did it fail?")));
		assertEquals(ShadowRequest.Kind.GUARD, parse("guard Ember Lodge").kind());
		assertFalse(privateQuestion(parse("could you guard Ember Lodge?")));
		assertFalse(privateQuestion(parse("bring me 4 cookies")));
		assertFalse(privateQuestion(parse("take Finch to the portal")));
		assertFalse(route(VAULT,why,List.of(),true,-62,-4538).contains("both of us"));
		assertTrue(route(VAULT,"where is Ember Lodge?",journal,true,-62,-4538).contains("Go south"));
		assertTrue(route(VAULT,"where is Ember Lodge?",journal,true,8,-3064).contains("smoke"));
		assertFalse(route(VAULT,"where is Ember Lodge?",journal,false,-62,-4538).contains("Go south"));
		assertFalse(privateQuestion(parse("take me to the overworld")));
	}

	@Test
	void templeAnswersRevealOnlyWhatThisTravellerHasSeen() {
		assertTrue(privateQuestion(parse("how do I open the temple door?")));
		assertEquals(TEMPLE,topic("where are the seven lights?"));
		assertEquals(TEMPLE,topic("what are the coloured pedestals for?"));
		assertEquals(TEMPLE,topic("who were the seven figures?"));
		assertTrue(route(TEMPLE,"",List.of(),true,0,0).contains("lapis"));
		var log=new java.util.ArrayList<>(List.of("ember_lodge_arrival"));
		for (var city : ColourKingdom.ALL) {
			assertTrue(route(TEMPLE,"",log,true,0,0).contains(city.colourName()));
			log.add("bellwake_prism_"+city.id());
		}
		assertTrue(route(TEMPLE,"",log,true,0,0).contains("Face east"));
		log.add("bellwake_seven_lights");
		assertTrue(route(TEMPLE,"",log,true,0,0).contains("eighth"));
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
		var log = List.of("bellwake_watch_red", "bellwake_watch_blue", "bellwake_fare_orange");
		String post = route(WATCH, "where is the next watch post?", log, true, red.x(), red.z());
		assertTrue(post.contains("orange gate") && post.endsWith(WatchPost.MILL.directions()), post);
		String here = route(WATCH, "where's the watch?", log, true, red.x(), red.z());
		assertTrue(here.endsWith(WatchPost.ACADEMY.directions()) && !here.contains("gate"), here);
		for (String phrase : List.of("where is the Blue watch?", "directions to Tidehaven’s watch station")) {
			String blue = route(WATCH, phrase, log, true, red.x(), red.z());
			assertTrue(blue.contains("blue gate") && blue.endsWith(WatchPost.ORCHID.directions()), blue);
		}
		String heard = route(LINKS, "which bells are linked?", log, false, 0, 0);
		assertTrue(heard.contains("2/7") && heard.contains("Red, Blue") && !heard.contains("Orange"), heard);
		assertTrue(route(LINKS, "which bells are linked?", all, false, 0, 0).contains("No bells"));
		var linked = ColourKingdom.ALL.stream().map(k -> "bellwake_watch_" + k.id()).toList();
		assertTrue(route(WATCH, "next watch post", linked, false, 0, 0).contains("All seven"));
	}
}
