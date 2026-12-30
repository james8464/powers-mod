package com.powers.companion;

import com.powers.realm.CinderCountermand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.Topic.CINDERS;
import static com.powers.companion.ShadowFieldGuide.Topic.KEEP;
import static com.powers.companion.ShadowFieldGuide.Topic.NONE;
import static com.powers.companion.ShadowFieldGuide.Topic.LIBRARY;
import static com.powers.companion.ShadowFieldGuide.privateQuestion;
import static com.powers.companion.ShadowFieldGuide.route;
import static com.powers.companion.ShadowFieldGuide.topic;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowCinderGuideTest {
	private static ShadowRequest parse(String q) {
		return ShadowRequestParser.parse("Shadow, "+q,ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning","powers:lightning_strike"),Map.of()));
	}

	private static String ask(String q,List<String> log) {
		assertEquals(CINDERS,topic(q),q);
		assertTrue(privateQuestion(parse(q)),q);
		return route(CINDERS,q,log,true,1160,-3074);
	}

	@Test
	void onlyWitnessesKnowHowToCatchTheTheft() {
		assertTrue(ask("How do I expose the infiltrator under Sunspire?",List.of()).contains("save the market"));
		assertTrue(ask("Where is the Yellow impostor?",List.of(CinderCountermand.COMPLETE)).contains("breath"));
		assertTrue(ask("Can I counter the First Vessel’s theft?",List.of(com.powers.realm.StolenFace.COMPLETE)).contains("24 blocks"));
	}

	@Test
	void theSouthMoatHasASeparateWaterEntrance() {
		for (var q:List.of("How do I swim into Yellow from outside?", "Where is Sunspire’s river gate?",
				"Can I get into Yellow without crossing the bridge?")) {
			String reply=ask(q,List.of());
			assertTrue(reply.contains("1202, 62, -2810") && reply.contains("1192, 63, -2842"),q);
			assertFalse(reply.contains("lodestone"));
		}
		String near="Where’s the swim-in route by the bridge?";
		assertTrue(ShadowCinderGuide.nearby(near,1160,65,-2806).contains("east"));
		assertTrue(ShadowCinderGuide.nearby(near,1201,62,-2811).startsWith("Swim north"));
		assertTrue(ShadowCinderGuide.nearby(near,1160,65,-3355).isEmpty());
	}

	@Test
	void directionsRemainAvailableAfterSavingTheMarket() {
		var done=List.of(CinderCountermand.COMPLETE);
		for (String q:List.of("Where is the Cinder Stair?", "Where is the hidden throne room under Yellow?")) {
			String entry=ask(q,done);
			assertTrue(entry.contains("1170, 65, -2993") && entry.contains("split sun"),q);
		}
		for (String q:List.of("How do I stop the false Orange Crystal?", "How do I disarm the fake crystal?",
				"How do I show the assistant the real Orange Crystal?")) {
			String actions=ask(q,List.of());
			assertTrue(actions.contains("35 seconds") && actions.contains("Brush") && actions.contains("1.5 seconds"),q);
		}
		assertEquals(CinderCountermand.guide(done),ask("What happened to the false Orange?",done));
		assertTrue(ask("How do we leave the Court of Cinders?",done).contains("1160, 10, -2993"));
	}

	@Test
	void fallingOffTheBridgeCallsForTheNearerLitLedge() {
		assertTrue(ask("I fell off Cinder Bridge",List.of()).contains("west to X 1144"));
		assertTrue(ask("How do I get out of the pool below Cinder Bridge?",List.of()).contains("1141"));
		String plea="How do I get out of here?";
		assertTrue(ShadowCinderGuide.nearby(plea,1173,-32,-3074).contains("east to X 1176"));
		assertTrue(ShadowCinderGuide.nearby(plea,1150,-32,-3074).contains("Z -3054"));
		assertTrue(ShadowCinderGuide.nearby(plea,1150,65,-3074).isEmpty());
		assertTrue(ShadowCinderGuide.nearby("Get me out of here",1150,-32,-3074).isEmpty());
	}

	@Test
	void anOrderStillGoesToTheCommandParser() {
		for (String q:List.of("Take me to Cinder Bridge","Can you guard the Cinder court?",
				"Where is Cinder Stair, then follow me?", "Can I swim faster in Yellow?",
				"How do I swim in yellow armour?", "Where is the moat in Orange?", "Where is the false orange wool?")) {
			assertEquals(NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(KEEP,topic("How do we lower Yellow’s drawbridge?"));
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Attack the assistant on Cinder Bridge").kind());
	}

	@Test
	void findingTheLecternNeverTakesPriorityOverAnOrder() {
		for (String q:List.of("Where is the Great Library?", "What does the Great Register do?",
				"How do I get to the library?", "Where is the classroom at the hub?")) {
			assertEquals(LIBRARY,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertEquals(com.powers.realm.GreatRegister.guide(List.of()),route(LIBRARY,q,List.of(),true,8,-3064));
		}
		for (String q:List.of("Attack the guard at the Great Library", "Where is the library, then follow me",
				"Take me to the Great Library", "Where is my librarian?", "Can you guard the Great Library?")) {
			assertEquals(NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
	}
}
