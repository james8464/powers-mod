package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.CouncilFavours;
import com.powers.realm.PigTrail;
import com.powers.realm.SecondColour;
import com.powers.realm.StillSeaTrial;
import com.powers.realm.SwordWatch;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.privateQuestion;
import static com.powers.companion.ShadowFieldGuide.route;
import static com.powers.companion.ShadowFieldGuide.topic;
import static com.powers.companion.ShadowJourneyGuide.ascent;
import static com.powers.companion.ShadowJourneyGuide.descent;
import static com.powers.companion.ShadowJourneyGuide.nearby;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowJourneyGuideTest {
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

	@Test void theWatchDistinguishesTheChallengeFromTheReward() {
		var rescued=List.of(SwordWatch.RESCUED);
		var done=List.of(SwordWatch.RESCUED,SwordWatch.COMPLETE);
		for (String q:List.of("Where’s the bell on the south bridge?", "How do we save both gates?",
				"Please tell me about Sword Watch", "How do I unlock Last Bell?")) {
			assertEquals(SwordWatch.guide(List.of()),ask(Topic.SWORD_WATCH,q,List.of()));
			assertEquals(SwordWatch.guide(rescued),ask(Topic.SWORD_WATCH,q,rescued));
		}
		assertTrue(ask(Topic.SWORD_WATCH,"Where is Sun Hall?",rescued).contains("-3122"));
		assertTrue(ask(Topic.SWORD_WATCH,"How do I use Last Bell?",done).contains("Telekinesis"));
		assertTrue(ask(Topic.SWORD_WATCH,"Why didn’t Last Bell work?",done).contains("amethyst"));
		assertTrue(ask(Topic.SWORD_WATCH,"Can I use Last Bell for my friend?",done).contains("six blocks"));
	}

	@Test void theNextFlightDependsOnTheLandingAndSide() {
		var log=List.of(SwordWatch.RESCUED);
		assertEquals(SwordWatch.guide(List.of()),descent(List.of(),1172,45));
		assertTrue(descent(log,1172,45).contains("1184"));
		assertTrue(descent(log,1136,30).contains("1148"));
		assertTrue(descent(log,1184,30).contains("1172"));
		assertTrue(descent(log,1148,15).contains("1136"));
		assertTrue(descent(log,1136,0).contains("east and west"));
		assertTrue(descent(log,1160,-10).contains("1160, -11, -3213"));
		assertTrue(ascent(1162,-10).contains("east"));
		assertTrue(ascent(1136,0).contains("1136"));
		assertTrue(ascent(1136,15).contains("1148"));
		assertTrue(ascent(1148,30).contains("1136"));
		assertTrue(ascent(1136,45).contains("throne"));
	}

	@Test void councilAdviceDoesNotReplaceTheHarbourOrTheStolenSeal() {
		String q="How do we help with the council favours?";
		assertEquals(CouncilFavours.guide(List.of()),ask(Topic.FAVOURS,q,List.of()));
		var done=List.of(CouncilFavours.COMPLETE);
		assertEquals(CouncilFavours.guide(done),ask(Topic.FAVOURS,q,done));
		assertTrue(ask(Topic.FAVOURS,"Where is the Orange council?",List.of()).contains("brick"));
		assertTrue(ask(Topic.FAVOURS,"Which tulip for the flower seller?",List.of()).contains("white"));
		assertTrue(ask(Topic.FAVOURS,"Where is the attic lectern?",List.of()).contains("-4455"));
		assertTrue(ask(Topic.FAVOURS,"How do I invite the clerk?",List.of()).contains("-4437"));
		assertTrue(ask(Topic.FAVOURS,"Where is the wool carrier?",List.of()).contains("-4445"));
		assertEquals(Topic.HARBOUR,topic("Where do I deliver orange tulips?"));
		assertEquals(Topic.INQUIRY,topic("Who stole the Warden’s seal?"));
	}

	@Test void onlyTheOwnersCarrotTrailOrReflectionIsRead() {
		for (String q:List.of("Where’s the runaway pig?", "Where do I take the carrot?", "Where is Gerald?",
				"How do I lure the pig home?", "The third pig", "Where is the pig pen?", "Where's the piglet?")) {
			for (var log:List.of(List.<String>of(),List.of(PigTrail.TRAIL),List.of(PigTrail.FOUND),List.of(PigTrail.COMPLETE)))
				assertEquals(PigTrail.guide(log),ask(Topic.PIG_TRAIL,q,log));
		}
		String trial=StillSeaTrial.COMPLETE;
		for (String q:List.of("Where do I find the second colour?", "What do I do with the seven prisms?",
				"How do I see the blue reflection?", "Who was the first bearer?", "How do I use Red against ice?",
				"Can I use Blue against his fireballs?", "Second color")) {
			for (var log:List.of(List.<String>of(),List.of(trial),List.of(trial,SecondColour.READ),List.of(trial,SecondColour.COMPLETE)))
				assertEquals(SecondColour.guide(log),ask(Topic.PRISMS,q,log));
		}
		assertEquals(Topic.INDIGO,topic("Where’s the Rain Stair?"));
		assertEquals(Topic.TEMPLE,topic("How do I open the temple door?"));
	}

	@Test void briefQuestionsAreLocalAndDoNotCaptureOtherConversations() {
		assertEquals(Topic.SWORD_WATCH,nearby("Which gate is left?",1165,65,-2813));
		assertEquals(Topic.SWORD_WATCH,nearby("How much time do I have?",1147,65,-2828));
		assertEquals(Topic.SWORD_WATCH,nearby("Which way down?",1172,45,-3169));
		assertEquals(Topic.SWORD_WATCH,nearby("How do I get out of here?",1160,-10,-3213));
		assertEquals(Topic.CINDERS,topic("How do I swim in under Sunspire’s south bridge?"));
		assertEquals(Topic.FAVOURS,nearby("What should I do here?",838,106,-4455));
		assertEquals(Topic.PIG_TRAIL,nearby("What’s next?",83,65,-3089));
		assertEquals(Topic.PIG_TRAIL,nearby("What do I do now?",1160,65,-4080));
		assertEquals(Topic.PRISMS,nearby("Which way now?",40,65,938));
		assertEquals(Topic.NONE,nearby("What's next?",8,67,-3064));
		assertEquals(Topic.NONE,nearby("Which gate is left?",1165,65,-2799));
		assertEquals(Topic.NONE,nearby("Which way down?",1172,65,-3169));
		assertEquals(Topic.NONE,nearby("What now? Then attack him",1165,65,-2813));
		assertEquals(Topic.NONE,nearby("Which way down?",1165,65,-2813));
	}

	@Test void theMeadowClueChangesFromTheLandingToTheTable() {
		assertTrue(ask(Topic.MEADOW,"How do I get to Ash Meadow?",List.of()).contains("Indigo"));
		assertTrue(ask(Topic.MEADOW,"Where is the cyan guide?",List.of()).contains("8, 74, 1994"));
		assertTrue(ask(Topic.MEADOW,"How do I dismiss the meadow allay?",List.of()).contains("Crouch"));
		assertTrue(ask(Topic.MEADOW,"Where are the snow steps?",List.of()).contains("8, 94, 2097"));
		assertTrue(ask(Topic.MEADOW,"Who’s the guest at the table?",List.of()).contains("white flower"));
		assertTrue(route(Topic.MEADOW,"What now?",List.of(),true,8,1992).contains("allay"));
		assertTrue(route(Topic.MEADOW,"Where is the guest?",List.of(),true,8,1992).contains("white flower"));
		assertTrue(route(Topic.MEADOW,"Which way?",List.of(),true,8,2040).contains("packed ice"));
		assertTrue(route(Topic.MEADOW,"Which way?",List.of(),true,8,2097).contains("8, 169, 2208"));
		assertTrue(route(Topic.MEADOW,"What next?",List.of(),true,8,2208).contains("chair"));
		assertTrue(route(Topic.MEADOW,"What next?",List.of(),false,8,2208).contains("Indigo"));
		assertEquals(Topic.MEADOW,nearby("What is the lapis for?",8,75,1994));
		assertEquals(Topic.MEADOW,nearby("Where did she go?",8,95,2097));
		assertEquals(Topic.MEADOW,nearby("Which seat?",8,169,2208));
		assertEquals(Topic.NONE,nearby("Which seat?",92,169,2208));
		assertEquals(Topic.NONE,nearby("What now?",8,120,1994));
		assertEquals(Topic.NONE,topic("Where is the allay?"));
		assertEquals(Topic.NONE,topic("What do I do with lapis?"));
	}

	@Test void theLastBearingFollowsTheVisitorAndKnowsTheWayOutOfTheWater() {
		assertEquals(Topic.MEADOW,topic("How do I use Second Breath?"));
		assertEquals(Topic.MEADOW,nearby("What next?",20,126,2229));
		assertTrue(ShadowJourneyGuide.stranded(20,126,2229));
		assertTrue(!ShadowJourneyGuide.stranded(20,169,2211));
		var west=List.of("bellwake_summit_host");
		assertTrue(route(Topic.MEADOW,"What next?",west,true,5,2208).contains("east bench"));
		var both=List.of("bellwake_summit_host","bellwake_summit_guest");
		assertTrue(route(Topic.MEADOW,"What now?",both,true,18,2201).contains("lodestone"));
		var below=List.of(com.powers.realm.SummitTable.BEARING);
		assertTrue(route(Topic.MEADOW,"Which way?",below,true,6,2217).contains("balcony"));
		assertTrue(ask(Topic.MEADOW,"Second Breath",List.of(com.powers.realm.SnowReturn.KEY)).contains("ten blocks"));
	}

	@Test void ordersStillReachTheCompanion() {
		for (String q:List.of("Kill the guard with the golden sword", "Attack the runaway pig", "Guard Sun Hall",
				"Find the wool carrier", "Use lightning on the third pig", "Where is the orange council, then follow me",
				"Could you attack the piglet?", "Attack the flower seller", "Cast lightning on the seven prisms",
				"Kill the cyan guide", "Guard the snow steps", "Where is Ash Meadow, then follow me")) {
			assertEquals(Topic.NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Kill the guard with the golden sword").kind());
		assertEquals(ShadowRequest.Kind.GUARD,parse("Guard Sun Hall").kind());
		assertEquals(ShadowRequest.Kind.SENSE,parse("Find the wool carrier").kind());
		assertEquals(ShadowRequest.Kind.USE_POWER,parse("Use lightning on the third pig").kind());
	}
}
