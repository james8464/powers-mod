package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.ExileRecord;
import com.powers.realm.LensLesson;
import com.powers.realm.StarSight;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.privateQuestion;
import static com.powers.companion.ShadowFieldGuide.route;
import static com.powers.companion.ShadowFieldGuide.topic;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowLandmarkGuideTest {
	@Test void theNightClerkKnowsWhichPageIHave() {
		assertTrue(ask(Topic.CINDERS,"Where is the Index of Night?",List.of()).contains("white tulip"));
		assertTrue(ask(Topic.CINDERS,"What is the sixth pane?",List.of("night_index")).contains("red"));
		assertTrue(ask(Topic.CINDERS,"How do I find the Still Sea chairs?",List.of()).contains("-60, 65, 920"));
		assertTrue(ask(Topic.CINDERS,"How do I use Long sight?",List.of("night_bound")).contains("40 blocks"));
	}

	@Test void findTheBendAndRememberTheGroundingLesson() {
		assertTrue(ask(Topic.CINDERS,"Where is Blackcap Bend?",List.of()).contains("spyglass"));
		assertTrue(ask(Topic.CINDERS,"How can I ground an energy drain?",List.of("blackcap_earthed")).contains("four ticks"));
	}

	@Test void separateTheNightWatchFromTheKeepersEscape() {
		assertTrue(ask(Topic.EXILE,"Where is Sunrefuge?",List.of()).contains("720, 71, -3147"));
		assertTrue(ask(Topic.EXILE,"What do I do with the night roll next?",List.of("refuge_night_roll")).contains("686, 97"));
		assertTrue(ask(Topic.EXILE,"How do I use the Refuge Bell?",List.of("refuge_two_places")).contains("12 blocks"));
	}

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static ShadowRequest parse(String q) {
		return ShadowRequestParser.parse("Shadow, "+q,ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning","powers:lightning_strike"),Map.of()));
	}

	private static String ask(Topic subject,String q,List<String> log) {
		assertEquals(subject,topic(q),q);
		assertTrue(privateQuestion(parse(q)),q);
		return route(subject,q,log,true,8,-3064);
	}

	@Test void aForgeryLessonIsSeparateFromDisarmingTheBombAndCountingCrystals() {
		for (String q:List.of("Where’s the hidden vault under the Hub?", "How do I tell a fake crystal?",
				"How can I tell if this crystal is genuine?", "Where is the lens vault?")) {
			assertEquals(LensLesson.guide(List.of()),ask(Topic.LENS,q,List.of()));
			var done=List.of(LensLesson.COMPLETE);
			assertEquals(LensLesson.guide(done),ask(Topic.LENS,q,done));
		}
		String disarm="How do I disarm the fake crystal?";
		assertTrue(ask(Topic.CINDERS,disarm,List.of()).contains("35 seconds"));
		assertTrue(ask(Topic.CINDERS,disarm,List.of(LensLesson.COMPLETE)).contains("45 seconds"));
		assertEquals(Topic.CINDERS,topic("How do I stop the false Orange Crystal?"));
		assertEquals(Topic.TREASURY,topic("Where is the crystal ledger?"));
		assertEquals(Topic.TREASURY,topic("Where is the treasury at the Hub?"));
		assertEquals(Topic.CHAMBER,topic("Where is the red vault?"));
		assertEquals(Topic.VAULT,topic("Where is the Blue vault?"));
	}

	@Test void theWestWatchRemembersWhoseGoldPaidForBoots() {
		String where="Where is the king in exile?";
		String opening=ask(Topic.EXILE,where,List.of());
		assertTrue(opening.contains("824, 75, -3142"));
		assertEquals(opening,ask(Topic.EXILE,where,List.of(ExileRecord.COMPLETE)));
		String benefit="What does gold armour do for lightning?";
		assertTrue(ask(Topic.EXILE,benefit,List.of()).contains("10%"));
		assertTrue(ask(Topic.EXILE,benefit,List.of(ExileRecord.READ)).contains("4 gold ingots"));
		var log=List.of(ExileRecord.READ,ExileRecord.COMPLETE);
		assertEquals(ExileRecord.guide(log),ask(Topic.EXILE,"Does golden armor help my lightning strike?",log));
		assertEquals(Topic.LOCKUP,topic("Where is Yellow’s lockup?"));
		assertEquals(Topic.KEEP,topic("Where is Larkspur’s drawbridge?"));
		assertEquals(Topic.CINDERS,topic("Where is the hidden throne room under Yellow?"));
	}

	@Test void theOrchardMillAndMeridianHaveDifferentRoads() {
		for (String q:List.of("Red observatory", "Where is the telescope in Red?", "Star sight", "How do I unlock star sight?"))
			assertTrue(ask(Topic.ALPINE,q,List.of()).contains("-397, 132, -4565"),q);
		var learned=List.of(StarSight.COMPLETE);
		assertTrue(ask(Topic.ALPINE,"How does Star Sight work?",learned).contains("24 blocks"));
		assertTrue(ask(Topic.ALPINE,"Where’s the observatory?",learned).contains("blue eyepiece"));
		assertTrue(ask(Topic.ALPINE,"Red mill",learned).contains("-305, 97, -4489"));
		assertTrue(ask(Topic.ALPINE,"Where is Red’s market?",learned).contains("-269, 102, -4611"));
		assertTrue(ask(Topic.ALPINE,"Where is the alpine village?",learned).contains("-231, 108, -4619"));
	}

	@Test void noTravelCombatOrCompoundOrderIsMistakenForADirection() {
		for (String q:List.of("Can you take me to the Red market?", "Where is the Red mill, then follow me",
				"Guard the hidden vault under the Hub", "Take me to the king in exile", "Use lightning on the gold armour",
				"How do I craft gold armour?", "Where is the Orange market?", "Why is lightning on cooldown?")) {
			assertEquals(Topic.NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Attack the guard at the Red observatory").kind());
		assertEquals(ShadowRequest.Kind.GUARD,parse("Guard the Red mill").kind());
	}
}
