package com.powers.companion;

import com.powers.realm.CinderCountermand;
import com.powers.realm.StolenFace;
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
	@Test void theWorldBelowHasItsOwnExitAndClock() {
		assertTrue(ShadowCinderGuide.matches("where is the red gate"));
		assertTrue(ShadowCinderGuide.matches("how do i leave the world below"));
		assertTrue(ShadowCinderGuide.route("where is the red gate",List.of("hollow_wick"),true,-6353,98,-3079).contains("-3132"));
		assertTrue(ShadowCinderGuide.route("world below",List.of(),true,-6524,35,-3052).contains("-3094"));
		assertTrue(ShadowCinderGuide.route("leave the world below",List.of(),true,-6524,35,-3052).contains("-3052"));
	}

	private static ShadowRequest parse(String q) {
		return ShadowRequestParser.parse("Shadow, "+q,ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning","powers:lightning_strike"),Map.of()));
	}

	private static String ask(String q,List<String> log) {
		assertEquals(CINDERS,topic(q),q);
		assertTrue(privateQuestion(parse(q)),q);
		return route(CINDERS,q,log,true,1160,-3074);
	}

	@Test void theWatchRemembersYourPatrolAndDistinguishesBothVaults() {
		String city="What now in Union City?";
		assertTrue(ask("How can I find Union City?",List.of()).contains("paper"));
		assertTrue(route(CINDERS,city,List.of(),true,-2304,2333).contains("-2297"));
		assertTrue(route(CINDERS,city,List.of("union_watch"),true,-2304,2270).contains("patrol"));
		for (String bit:List.of("union_signal","union_sluice"))
			assertTrue(route(CINDERS,city,List.of("union_watch",bit),true,-2299,2104).contains("2032"));
		assertTrue(ask("How do I use the rally bell?",List.of("union_oath")).contains("gold hearts"));
		String vault="Where is the palace treasury?";
		assertEquals(CINDERS,topic(vault));
		assertTrue(privateQuestion(parse(vault)));
		assertTrue(route(CINDERS,vault,List.of(),true,-2304,2077).contains("-2321"));
		assertFalse(route(CINDERS,"Where is the library vault?",List.of(),true,-2304,2077).contains("-2321"));
	}

	@Test void theClockHintStopsAtTheNextUnheardBell() {
		assertTrue(ask("How do I reach the House of Hours?",List.of()).contains("feather"));
		assertTrue(ask("Where is the time realm?",List.of()).contains("-3155"));
		var query="Which of the four bells do I ring?";
		assertEquals(CINDERS,topic(query));
		assertTrue(route(CINDERS,query,List.of(),true,992,2056).contains("south"));
		assertTrue(route(CINDERS,query,List.of("meridian_ten"),true,992,2056).contains("west"));
		assertTrue(route(CINDERS,"How does the clock lift work?",List.of(),true,992,2056).contains("amber"));
		assertTrue(route(CINDERS,"How do I use Last Chime?",List.of("bellwake_last_chime"),false,0,0).contains("landing"));
		assertEquals(NONE,topic("Attack the guard at the House of Hours"));
	}

	@Test
	void aSupperAnswerFollowsTheVisitorFromTheLoftToTheStove() {
		assertTrue(ask("How do I find the underground Hub?",List.of()).contains("-3155"));
		assertTrue(ask("What is Last Loaf?",List.of()).contains("-3143"));
		assertTrue(ask("How do I feed a friend?",List.of("bellwake_last_loaf")).contains("Borrowed Seconds"));
		assertTrue(route(CINDERS,"How do I leave the buried Hub?",List.of(),true,-8280,-3064).contains("both hands empty"));
		assertTrue(route(CINDERS,"Where is the shelter kitchen?",List.of(),true,-8276,-3110).contains("smoker"));
		assertFalse(ShadowCinderGuide.matches("find the buried hub then strike with lightning"));
	}

	@Test
	void ruinedHubRoutesFollowThePlayerAndRespectOtherOrders() {
		assertTrue(ask("How do I get to the ruined Rainbow Hub?",List.of()).contains("torch"));
		assertTrue(ask("How do I use Return Shot?",List.of("scar_return_shot")).contains("Resistance II"));
		assertTrue(route(CINDERS,"What next?",List.of(),true,-5501,-3021).contains("Face west"));
		assertTrue(route(CINDERS,"How do I leave the ruined Hub?",List.of(),true,-5584,-3056).contains("-2978"));
		assertTrue(route(CINDERS,"How do I get down the crater?",List.of(),true,-5584,-3056).contains("iron"));
		assertFalse(ShadowCinderGuide.matches("find the ruined hub then strike with lightning"));
	}

	@Test
	void makersAndGlaziersGetSeparateAnswers() {
		for (var q:List.of("Who is the third maker?","Where is the copper compass?","How do I get the library key?"))
			assertTrue(ask(q,List.of()).contains("848, 78, -4516"),q);
		assertTrue(ask("How do I get to the library vault?",List.of()).contains("iron doors"));
		assertTrue(ask("Where is the hidden vault under the Great Library?",List.of()).contains("iron doors"));
		assertTrue(ask("How do I read the black carving?",List.of("bellwake_gold_sill")).contains("three blocks"));
		assertEquals(CINDERS,ShadowJourneyGuide.nearby("Who made nothing?",848,79,-4516));
		assertEquals(NONE,ShadowJourneyGuide.nearby("Who made nothing?",848,95,-4516));
		assertEquals(CINDERS,ShadowJourneyGuide.nearby("Which hand?",21,84,-3334));
		assertEquals(CINDERS,ShadowJourneyGuide.nearby("How do I get back?",6,95,-3273));
		assertEquals(NONE,ShadowJourneyGuide.nearby("Kill the third maker",848,79,-4516));
		assertFalse(privateQuestion(parse("Attack the third maker")));
		assertTrue(route(CINDERS,"Who is lying?",List.of(),true,848,-4516).contains("wages"));
		assertTrue(route(CINDERS,"Which hand?",List.of(),true,20,-3334).contains("torch"));
		assertTrue(route(CINDERS,"How do I get back?",List.of("bellwake_two_makers"),true,6,-3273).contains("Crouch"));
	}

	@Test
	void onlyWitnessesKnowHowToCatchTheTheft() {
		assertTrue(ask("How do I expose the infiltrator under Sunspire?",List.of()).contains("save the market"));
		assertTrue(ask("Where is the Yellow impostor?",List.of(CinderCountermand.COMPLETE)).contains("breath"));
		assertTrue(ask("Can I counter the First Vessel’s theft?",List.of(StolenFace.COMPLETE)).contains("24 blocks"));
	}

	@Test
	void hintsFollowTheOwnersProgressAndNeverChooseAPane() {
		var ready=List.of(CinderCountermand.COMPLETE);
		var clear=List.of(CinderCountermand.COMPLETE,StolenFace.COMPLETE);
		for (String q:List.of("Which watchman is the fake?", "What do I do about the two guys behind glass?",
				"Which cell moved second?", "How do I tell the two watchmen apart?", "Which watchman’s the copy?")) {
			assertTrue(ask(q,List.of()).contains("save the market"),q);
			assertEquals(StolenFace.guide(ready),ask(q,ready));
			String close=route(CINDERS,q,ready,true,1160.5,-3117.5);
			assertTrue(close.contains("four seconds") && close.contains("crouch"),close);
			assertFalse(close.contains("left") || close.contains("right") || close.contains("tinted"),close);
		}
		for (String q:List.of("How do I stop the Vessel taking my powers?", "How do we keep the First Vessel from stealing our magic?",
				"Why is the First Vessel taking my abilities?")) {
			assertFalse(ask(q,ready).contains("24 blocks"),q);
			assertEquals(StolenFace.guide(clear),ask(q,clear));
		}
		assertEquals(ShadowFieldGuide.Topic.VESSEL,topic("How do I interrupt the First Vessel’s attack?"));
	}

	@Test
	void theCopyistsDirectionsAndLocalFollowUpsStaySeparate() {
		for (String q:List.of("Where’s the copyist’s house?", "How do I get to Violet Lodge?", "Where is the scriptorium at the Hub?")) {
			String hint=ask(q,List.of());
			assertTrue(hint.contains("Violet and Red") && hint.contains("-4, 70, -3126") && hint.contains("empty main hand"),hint);
			assertFalse(hint.contains("spyglass"),hint);
		}
		for (String q:List.of("Which lantern?", "What do I do with this copper?", "What did the copyist mean?")) {
			assertEquals(CINDERS,ShadowJourneyGuide.nearby(q,-6,70,-3127),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,-6,80,-3127),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,1160,37,-3118),q);
		}
		for (String q:List.of("Which one?", "Who jumped second?", "Where should I stand?", "Do I need a spyglass?")) {
			assertEquals(CINDERS,ShadowJourneyGuide.nearby(q,1160,37,-3118),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,1160,65,-3118),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,-6,70,-3127),q);
		}
		var ready=List.of(CinderCountermand.COMPLETE);
		assertTrue(route(CINDERS,"Do I need a spyglass?",ready,true,1160,-3118).contains("breath"));
		assertTrue(route(CINDERS,"What did he mean?",ready,true,-6,-3127).contains("next step"));
	}

	@Test
	void ordinaryJumpsAndOrdersStayOutOfTheLesson() {
		for (String q:List.of("Jump!", "Jump after me", "Can you jump?", "What does jump boost do?",
				"How do I jump higher?", "Take me to Violet Lodge", "Attack the fake watchman", "Can you guard the copyist’s house?",
				"Which cell moved second, then follow me?", "Where is Violet Lodge, then attack the guard?")) {
			assertEquals(NONE,topic(q),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,1160,37,-3118),q);
			assertEquals(NONE,ShadowJourneyGuide.nearby(q,-6,70,-3127),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Kill the fake watchman").kind());
		assertEquals(ShadowRequest.Kind.GUARD,parse("Guard the copyist’s house").kind());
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
		for (String q:List.of("What does the library door want?", "How do I solve the library riddle?", "Where is the Great Library window?")) {
			assertEquals(LIBRARY,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertEquals(com.powers.realm.GreatRegister.door(q,List.of()),route(LIBRARY,q,List.of(),true,8,-3064));
		}
		for (String q:List.of("Attack the guard at the Great Library", "Where is the library, then follow me",
				"Take me to the Great Library", "Where is my librarian?", "Can you guard the Great Library?")) {
			assertEquals(NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
	}
	@Test
	void courtSeparatesTheVerdictFromTheOrder() {
		for (String q:List.of("Where is the Black Assize?", "How do I draw their fire?", "Where is the gallery rail?")) {
			assertEquals(CINDERS,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertTrue(route(CINDERS,q,List.of(),true,-3200,933).contains("-3194"),q);
		}
		assertTrue(route(CINDERS,"Where is the Black Assize?",List.of(),true,0,0).contains("iron nugget"));
		assertTrue(route(CINDERS,"How do I leave the Black Assize?",List.of(),true,-3200,958).contains("959"));
		assertTrue(route(CINDERS,"What next at the Black Assize?",List.of("assize_rail"),true,-3200,938).contains("861"));
		for (String q:List.of("draw their fire","get them off me","get all these mobs off my back","draw aggro","distract my attackers","take the heat off me","make them chase you instead")) {
			assertEquals("divert",ShadowOrders.action(q,ShadowConversationMemory.empty()),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		for (String q:List.of("draw a fireball","what is draw fire","can we attack my enemies","get them off John","get off me","get my pets off me","don't draw their fire"))
			assertFalse("divert".equals(ShadowOrders.action(q,ShadowConversationMemory.empty())),q);
	}
}
