package com.powers.companion;

import com.powers.entity.FirstVessel;
import com.powers.realm.ChamberGifts;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KeepersEscape;
import com.powers.realm.LarkspurSiege;
import com.powers.realm.Lockup;
import com.powers.realm.SunspireDecoy;
import com.powers.realm.WatchPost;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.Topic.*;
import static com.powers.companion.ShadowFieldGuide.*;
import static com.powers.companion.ShadowWatchGuide.herald;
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
		var questions = Map.of("Did I let them out?", "splendid key", "What have I released?", "splendid key",
				"Who released the seven?", "splendid key", "What escaped from the temple?", "splendid key",
				"Why didn't the stone stop them?", "memory", "Can the shadows pass through walls?", "memory",
				"Are the seven shadows still here?", "First Vessel", "Where did those shades go?", "First Vessel");
		for (var question : questions.keySet()) {
			assertEquals(TEMPLE, topic(question), question);
			assertTrue(privateQuestion(parse(question)), question);
			assertTrue(route(TEMPLE,question,List.of(),false,0,0).contains("lapis"), question);
			assertEquals(route(TEMPLE,"",log,true,0,0), route(TEMPLE,question,log,true,0,0), question);
		}
		log.add("bellwake_seven_lights");
		questions.forEach((question, answer) ->
				assertTrue(route(TEMPLE,question,log,true,0,0).contains(answer), question));
		String release = "did I let them out?";
		assertTrue(route(TEMPLE,release,log,true,0,0).contains("east door"));
		assertFalse(route(TEMPLE,release,log,true,0,0).contains("stayed with you"));
		log.add("bellwake_eighth_step");
		log.add("bellwake_fare_red");
		assertTrue(route(TEMPLE,release,log,true,0,0).contains(ColourKingdom.ORANGE.capital()));
		assertTrue(route(TEMPLE,"",log,true,0,0).contains("eighth"));
		String gone = "Are the seven shadows still here?";
		assertTrue(route(TEMPLE,gone,log,true,0,0).contains("Brush"));
		for (var city : ColourKingdom.ALL) if (city != ColourKingdom.RED) log.add("bellwake_fare_" + city.id());
		assertTrue(route(TEMPLE,gone,log,true,0,0).contains("all seven counters"));
		assertEquals(ShadowRequest.Kind.ATTACK, parse("attack the seven shadows").kind());
		assertFalse(privateQuestion(parse("guard the temple door")));
		assertEquals(NONE, topic("why didn't my forcefield stop them?"));
		assertEquals(NONE, topic("can you walk through walls?"));
	}

	@Test
	void theDryStormOnlyRevealsTheReadersNextClue() {
		for (String phrase : List.of("Where is Wick House?", "Which lamp in Ember Lodge?",
				"What is the Dry Storm?", "Why did it thunder indoors?", "What happened to the Orange shipwright?")) {
			assertEquals(STORM, topic(phrase), phrase);
			assertTrue(privateQuestion(parse(phrase)), phrase);
		}
		var journal = new java.util.ArrayList<>(List.of("ember_lodge_arrival", "bellwake_seven_lights"));
		assertEquals(route(TEMPLE,"",journal,true,0,0), route(STORM,"",journal,true,0,0));
		journal.add("bellwake_eighth_step");
		String lamp = route(STORM,"",journal,true,0,0);
		assertTrue(lamp.contains("-73, 77, -4542") && !lamp.contains("Wick House"));
		journal.add("bellwake_dry_wick");
		String table = route(STORM,"",journal,true,0,0);
		assertTrue(table.contains("Wick House") && table.contains("-24, 75, -4538") && !table.contains("nail"));
		journal.add("bellwake_dry_storm");
		assertTrue(route(STORM,"",journal,true,0,0).contains("wrist"));
		assertFalse(privateQuestion(parse("guard Wick House")));
		assertEquals(NONE, topic("Why did my thunderclap fail?"));
	}

	@Test
	void missingSealUsesOnlyTheReadersWitnessesAndNeverSpoilsTheLedger() {
		for (String phrase : List.of("Someone here lost a seal.", "Where is the Orange village?",
				"Where do I knock?", "Which door should we knock on next?", "How does door knocking work?",
				"Who do I ask on the avenue?", "Directions to the Orange avenue", "Where’s the Warden’s hall?",
				"What happened in Orange?", "Orange infection", "How did Coppercross get infected?",
				"Where did the Darkness come from in Orange?", "Where did the Darkness in Orange come from?",
				"Did Darkness spread to the Orange Kingdom?", "Who stole the seal?")) {
			assertEquals(INQUIRY,topic(phrase),phrase);
			assertTrue(privateQuestion(parse(phrase)),phrase);
		}
		var log = new java.util.ArrayList<>(List.of("coppercross_baker","bellwake_dry_storm"));
		String follow = "Who else witnessed it?";
		assertEquals(INQUIRY,topic(follow));
		assertTrue(route(INQUIRY,follow,log,true,0,0).isEmpty());
		String ask = "Where is the missing seal?";
		String start = route(INQUIRY,ask,log,true,0,0);
		assertTrue(start.contains("894, 77, -4516") && start.contains("empty main hand") && !start.contains("lectern"),start);
		log.add("bellwake_orange_weaver");
		String second = route(INQUIRY,follow,log,true,0,0);
		assertTrue(second.contains("894, 77, -4506") && !second.contains("-4526"),second);
		log.add("bellwake_orange_baker");
		String desk = route(INQUIRY,ask,log,true,0,0);
		assertTrue(desk.contains("798, 92, -4516") && !desk.contains("wax"),desk);
		log.add("bellwake_orange_seal");
		assertTrue(route(INQUIRY,"What was stolen?",log,true,0,0).contains("wax"));
	}

	@Test
	void theInquiryLeavesOrdersBossSealsAndOtherStoriesAlone() {
		assertEquals(VESSEL,topic("How many seals does the First Vessel have left in Orange village?"));
		assertEquals(VAULT,topic("Where is the blue seal?"));
		assertEquals(TEMPLE,topic("How do I open the temple seal?"));
		assertEquals(STORM,topic("What happened to the Orange shipwright?"));
		assertEquals(HARBOUR,topic("Where do I deliver my orange tulips in Coppercross?"));
		assertEquals(NONE,topic("How do I knock back a player?"));
		assertEquals(NONE,topic("Where did the Darkness come from?"));
		assertEquals(NONE,topic("Why did my Darkness spell fail in Coppercross?"));
		for (String order : List.of("guard the Warden's hall","could you attack the Orange warden?",
				"take me to Orange village","knock on that door","cast lightning on the Warden"))
			assertFalse(privateQuestion(parse(order)),order);
	}

	@Test
	void glassWoodAnswersContainmentQuestionsOnlyFromTheOwnersJournal() {
		for (String phrase : List.of("Where is Glass Wood?", "Directions to the golden basin", "The gold-and-glass prison?",
				"Who built the gold and glass prison?", "Where's the quarantine house?",
				"How do I hold back Darkness spread?", "How can we stop the spread of the Darkness?",
				"How do I keep Darkness from spreading?", "How do I protect glass?",
				"Do gold blocks protect stained glass?", "Does the golden basin cure Darkness?")) {
			assertEquals(GLASS,topic(phrase),phrase);
			assertTrue(privateQuestion(parse(phrase)),phrase);
		}
		String rescue = "Who was rescued?";
		assertEquals(GLASS,topic(rescue));
		var log = new java.util.ArrayList<>(List.of("bellwake_orange_seal"));
		assertTrue(route(GLASS,rescue,log,true,0,0).isEmpty());
		String first = route(GLASS,"Where is Glass Wood?",log,true,0,0);
		assertTrue(first.contains("788, 92, -4579") && !first.contains("survived"),first);
		log.add("bellwake_glass_bell");
		String lesson = route(GLASS,"Does it cure Darkness?",log,true,0,0);
		assertTrue(lesson.contains("gold") && lesson.contains("glass") && !lesson.contains("survived"),lesson);
		log.add("bellwake_glass_west");
		String next = route(GLASS,rescue,log,true,0,0);
		assertTrue(next.contains("788, 85, -4591") && !next.contains("survived"),next);
		log.add("bellwake_glass_east");
		assertTrue(route(GLASS,rescue,log,true,0,0).contains("Both neighbours survived"));
		assertEquals(TEMPLE,topic("Who released the seven?"));
		assertEquals(VESSEL,topic("What's the Vessel casting in Glass Wood?"));
		assertEquals(INQUIRY,topic("How did Darkness spread to Orange?"));
		assertEquals(NONE,topic("How do I protect glass from Thunderclap?"));
		assertEquals(NONE,topic("How do I cure Darkness?"));
		for (String order : List.of("cast lightning on the golden basin", "guard Glass Wood",
				"take me to the glass prison", "could you protect the glass?"))
			assertFalse(privateQuestion(parse(order)),order);
	}

	@Test
	void sunspireDecoyReadsOnlyTheOwnersJournal() {
		var before=List.of("bellwake_watch_yellow","bellwake_glass_bell");
		var after=List.of(SunspireDecoy.COMPLETE);
		for (String question : List.of("Where's the snow bunker?", "The frozen pond?",
				"How do I get to the shelter buried under the snow?", "Where were we ambushed on the ice?",
				"Who set the trap in Sunspire?", "What happened by the frozen lake?", "Did we survive the pond ambush?",
				"The Yellow battery decoy?", "Tell me about the Sunspire decoy.", "How does the Sun Battery decoy work?",
				"Could you explain how to lure the Darkness into the battery?",
				"Why did the Darkness follow my energy into the battery?",
				"What do I do with the end rod in the iron cell?", "When should I press the button in the bunker?")) {
			assertEquals(DECOY,topic(question),question);
			assertTrue(privateQuestion(parse(question)),question);
			assertEquals(SunspireDecoy.guide(before),route(DECOY,question,before,true,1341,-3389),question);
			assertEquals(SunspireDecoy.guide(after),route(DECOY,question,after,false,0,0),question);
		}
		assertNotEquals(SunspireDecoy.guide(before),SunspireDecoy.guide(after));
	}

	@Test
	void theDecoyDoesNotStealBatteryDirectionsOrActualOrders() {
		assertEquals(WATCH,topic("Where is the Yellow watch post?"));
		assertEquals(THRONE,topic("How do I reach the Sunspire throne?"));
		assertEquals(VESSEL,topic("What's the First Vessel casting at the frozen pond?"));
		for (String question : List.of("Where is the Sun Battery?", "Where do I brush the Yellow battery?",
				"How do I use a forcefield?", "Why did my force field fail by the frozen pond?",
				"How do I charge my yellow crystal?", "Where was the ambush?", "What is an end rod for?"))
			assertEquals(NONE,topic(question),question);
		for (String order : List.of("guard the snow bunker", "could you attack the decoy by the pond?",
				"take me to the frozen lake", "Can you scout the frozen pond?", "cast lightning at the iron cell",
				"lure them into the battery", "press the button in the bunker")) {
			assertEquals(NONE,topic(order),order);
			assertFalse(privateQuestion(parse(order)),order);
		}
	}

	@Test
	void hubAdviceUsesTheNearestCrossingWithoutReadingAheadOrTakingOverOrders() {
		for (String phrase : List.of("How do I get back to the Rainbow Hub from Wick House?",
				"Where's the nearest launch?", "How do I get back from Wick House?", "What does the orange beam behind Wick House do?",
				"Does the orange beam take me to the Hub?", "Directions to the Rainbow Hub")) {
			assertEquals(HUB,topic(phrase),phrase);
			assertTrue(privateQuestion(parse(phrase)),phrase);
			var answer = route(HUB,phrase,List.of(),true,-24,-4538);
			assertTrue(answer.contains("-18, 80, -4566") && answer.contains("centre") && answer.contains("on foot"),answer);
			assertEquals(answer,route(HUB,phrase,List.of("bellwake_dry_storm"),true,-24,-4538));
			assertFalse(answer.contains("nail") || answer.contains("shipwright"));
		}
		String ask = "How do I get to the Rainbow Hub?";
		assertTrue(route(HUB,ask,List.of(),true,8,8).contains("22, 67, 52"));
		assertTrue(route(HUB,ask,List.of(),false,-24,-4538).contains("Indigo Crystal"));
		assertTrue(route(HUB,ask,List.of(),true,8,-3064).contains("already"));
		for (var city : ColourKingdom.ALL) {
			var answer = route(HUB,ask,List.of(),true,city.x(),city.z());
			assertTrue(answer.contains(city.x()+", 65, "+(city.z()+ColourKingdom.RETURN_Z))
					&& answer.contains("seven blocks"),answer);
		}
		for (String order : List.of("take me to the Rainbow Hub", "could you find me a way to the Rainbow Hub?")) {
			assertEquals("hub",ShadowOrders.action(order, ShadowConversationMemory.empty()));
			assertFalse(privateQuestion(parse(order)),order);
		}
		assertEquals(NONE,topic("Who built the Rainbow Hub?"));
		assertEquals(NONE,topic("What did my ice beam hit?"));
		assertEquals(NONE,topic("How much damage does the orange beam attack do?"));
		assertEquals(STORM,topic("Where is Wick House?"));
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

	@Test
	void yellowDefenceUsesTheRightControlsAndLeavesOrdersAlone() {
		for (var entry: Map.of("How do we lower the drawbridge?", "949, 100, -3478",
				"How do I repair my forcefield with gold?", "922, 100, -3547",
				"How do I fire the Yellow cannons?", "twelve seconds",
				"Where are the shield batteries?", "three banks",
				"Where is Larkspur?", "Z -3355").entrySet()) {
			String q=entry.getKey();
			assertEquals(KEEP,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertTrue(route(KEEP,q,List.of(),false,0,0).contains(entry.getValue()),q);
		}
		assertFalse(route(KEEP,"Where is the drawbridge?",List.of(),true,945,-3511).contains("3355"));
		assertTrue(route(KEEP,"Can I win the Yellow siege again?",
				List.of(com.powers.realm.LarkspurSiege.COMPLETE),true,973,-3495).contains("only once"));
		for (var command: List.of("Attack the guard on the drawbridge", "Take me to Larkspur", "Open the shield"))
			assertNotEquals(KEEP,topic(command));
	}

	@Test
	void aPrivateLeadFollowsTheTradersNoteThePulseAndTheTreasury() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (var entry:Map.of("Where's the shy trader?",TULIPS,
				"Which chest has the three orange tulips?",TULIPS,
				"Where is Yellow’s infirmary?",INFIRMARY,
				"How do I help the watchkeeper?",INFIRMARY,
				"Should I choose gold or obsidian?",INFIRMARY,
				"Where's the crystal treasury?",TREASURY,
				"What do the seven glass lenses do?",TREASURY,
				"Where can I store my crystals?",TREASURY,
				"Which crystals am I missing?",TREASURY).entrySet()) {
			assertEquals(entry.getValue(),topic(entry.getKey()),entry.getKey());
			assertTrue(privateQuestion(parse(entry.getKey())),entry.getKey());
		}
		String hunt="Where can we find three orange tulips?";
		assertTrue(route(TULIPS,hunt,List.of(),false,0,0).contains("804, 92, -4526"));
		assertTrue(route(TULIPS,hunt,List.of("coppercross_tulip_note"),true,0,0).contains("1045, 70, -4548"));
		assertTrue(route(TULIPS,hunt,List.of("coppercross_tulip_note","coppercross_tulip_stems"),true,0,0)
				.contains("10 orange tulips"));
		assertTrue(route(TULIPS,hunt,List.of("coppercross_flowers"),true,0,0).contains("at the gazebo"));
		assertEquals(HARBOUR,topic("Where do I hand in my orange tulips?"));
		String plea="What do I do about the second pulse?";
		assertTrue(route(INFIRMARY,plea,List.of(),true,0,0).contains("1195, 56, -2928"));
		String choice=route(INFIRMARY,plea,List.of("bellwake_pulse_heard"),true,0,0);
		assertTrue(choice.contains("offhand") && choice.contains("lapis") && choice.contains("glow"));
		assertTrue(route(INFIRMARY,plea,List.of("bellwake_pulse_heard","bellwake_pulse_gold"),true,0,0).contains("settled"));
		assertTrue(route(INFIRMARY,plea,List.of("bellwake_pulse_heard","bellwake_pulse_dark"),true,0,0).contains("sentry"));
		String check="Where is the crystal ledger?";
		assertTrue(route(TREASURY,check,List.of(),false,0,0).contains("-20, 65, -3078"));
		assertTrue(route(TREASURY,check,List.of(),false,-18,-3072).contains("-18, 65, -3072"));
		assertTrue(route(TREASURY,check,List.of(),true,-18,-3072).contains("gift claimed"));
		for (String order:List.of("Bring me three orange tulips", "Can you fetch the trader's flowers?",
				"Heal the watchkeeper", "Take me to the treasury", "Guard the crystal ledger")) {
			assertEquals(NONE,topic(order),order);
			assertFalse(privateQuestion(parse(order)),order);
		}
	}

	@Test
	void theWestTurnThePrisonersAndTheMapStayPrivate() {
		for (var q:List.of("Where’s Yellow’s border camp?", "How do I reach the tents outside Sunspire?",
				"Directions to the Yellow camp", "Which way to the border camp?", "Where is the map in Sunspire’s camp?")) {
			assertEquals(CAMP,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
		}
		var ask="Where is the Yellow camp?";
		assertTrue(route(CAMP,ask,List.of(),false,836,-3136).contains("Rainbow Hub"));
		assertTrue(route(CAMP,ask,List.of(),true,1160,-3064).contains("834, 78, -3064"));
		assertTrue(route(CAMP,ask,List.of(),true,834,-3064).contains("north"));
		assertTrue(route(CAMP,ask,List.of(),true,834,-3080).contains("834, -3104"));
		assertTrue(route(CAMP,ask,List.of(),true,834,-3104).contains("836, 86, -3136"));
		assertTrue(route(CAMP,ask,List.of(),true,836,-3136).contains("empty hand"));
		for (var q:List.of("How do we free the prisoners under the Yellow camp?", "Where is Yellow’s lockup?",
				"What do I do for the lockup escape?", "What does the middle switch do?", "Who are the camp prisoners?")) {
			assertEquals(LOCKUP,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertEquals(Lockup.guide(List.of()),route(LOCKUP,q,List.of(),true,834,-3104));
			var ready=List.of("sunspire_heard");
			assertEquals(Lockup.guide(ready),route(LOCKUP,q,ready,true,834,-3104));
			assertNotEquals(Lockup.guide(List.of()),Lockup.guide(ready));
		}
	}

	@Test
	void yellowCatchesAnotherPlayersBeamWhileOrangeParriesYourOwn() {
		for (var q:List.of("How do I protect a friend from the Dark Herald’s beam?",
				"Can I save Finch from the Veiled Regent?", "How can I intercept the beam with Yellow?",
				"How does a teammate catch the Herald of Darkness’s beam?")) {
			assertEquals(HERALD,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			var lesson=herald(q,false);
			for (var hint:List.of("offhand","Crouch","five blocks","sight","both crouch","40 energy"))
				assertTrue(lesson.contains(hint),q+" missing "+hint);
			assertTrue(herald(q,true).contains("keep Yellow"));
		}
		String own="How can I protect myself against the Dark Herald’s beam?";
		assertEquals(HERALD,topic(own));
		assertTrue(herald(own,false).contains("face him with Orange"));
		String miss="Why didn't Yellow catch the Dark Herald's beam for my ally?";
		assertTrue(privateQuestion(parse(miss)));
		assertTrue(herald(miss,true).contains("cooldown"));
		for (var q:List.of("Where is my camp?", "Where is the red border camp?", "How do I build a prison?",
				"Which switch powers my farm?", "What does a Yellow Crystal cost?", "How do I block a yellow beam?",
				"Can I protect someone from the Light Herald’s beam with Yellow?","How do I cast Energy Beam?"))
			assertEquals(NONE,topic(q),q);
		for (var q:List.of("Can you protect Finch from the Dark Herald’s beam?", "Guard the Yellow camp",
				"Take me to the border camp", "Free the camp prisoners", "Flip the middle switch",
				"Cast lightning on the Veiled Regent", "Where is Yellow’s camp, then guard me?")) {
			assertEquals(NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(ShadowRequest.Kind.DEFEND,parse("Can you protect Finch from the Dark Herald’s beam?").kind());
		assertEquals(ShadowRequest.Kind.GUARD,parse("Guard the Yellow camp").kind());
	}

	@Test
	void theChambersGiveDirectionsBeforeTrustAndKeepOrdersSeparate() {
		for (var entry:Map.of("Where is the Orange Crystal?", "880, 76, -4541",
				"How do I find the Ember Crypt?", "birches at -80, 73, -4538",
				"How can I reach the Red Crystal?", "rose walk",
				"How do we cross the lava in the Orange cavern?", "north passage",
				"What do the Orange pressure plates do?", "lamps at your feet",
				"Is the underwater glass safe?", "copper patch",
				"Why does Red come last?", "six other colour crystals",
				"How do I earn the Red Crystal?", "Coppercross").entrySet()) {
			String q=entry.getKey();
			assertEquals(CHAMBER,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertTrue(route(CHAMBER,q,List.of(),true,8,-3064).contains(entry.getValue()),q);
		}
		String earn="How do I unlock the Orange Crystal?";
		assertTrue(privateQuestion(parse(earn)));
		assertTrue(route(topic(earn),earn,List.of("bellwake_orange_seal"),true,0,0).contains("943, 45, -4551"));
		assertTrue(route(topic(earn),earn,List.of(ChamberGifts.key(ColourKingdom.ORANGE)),true,0,0).contains("Clone Swarm"));
		for (String q:List.of("Find the Orange Crystal", "Take me to the Ember Crypt", "Can you fetch the Red Crystal?",
				"How do I charge the Red Crystal?", "Where can I recharge my Orange Crystal?", "How do I craft the Orange Crystal?",
				"How do I use the Red Crystal?", "Cast Inferno in the Ember Crypt"))
			assertNotEquals(CHAMBER,topic(q),q);
	}

	@Test
	void theKeepersEscapeFollowsOnlyTheAskersProgress() {
		var journey=List.of(LarkspurSiege.COMPLETE,"bellwake_keeper_plea","bellwake_keeper_poppy",
				"bellwake_keeper_sally",KeepersEscape.COMPLETE);
		var questions=List.of("Where is the bridge keeper?", "What happens after the siege?",
				"Where do I take this poppy?", "How do I steady the charge?", "Where is the refuge bell?",
				"Is the keeper safe?");
		for (int i=0;i<questions.size();i++) {
			String q=questions.get(i);
			var log=journey.subList(0,i);
			assertEquals(KEEP,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			assertTrue(route(KEEP,q,log,true,936,-3549).endsWith(KeepersEscape.guide(log)),q);
		}
		var won=journey.subList(0,1);
		String bell=route(KEEP,"Where are the shield batteries?",won,true,946,-3547);
		assertTrue(bell.contains("turn west") && bell.contains("936, 100, -3549"));
		assertTrue(route(KEEP,"How do I repair my shield at Larkspur?",won,true,936,-3549).contains("922, 100, -3547"));
		assertNotEquals(KEEP,topic("Attack the bridge keeper"));
		assertNotEquals(KEEP,topic("Bring me a poppy"));
	}

	@Test
	void roseLandingDistinguishesDirectionsFromOrdersAndTheSeaTrial() {
		String q="Where is the pink house above the Still Sea?";
		assertEquals(INDIGO,topic(q));
		assertTrue(route(INDIGO,q,List.of(),true,8,928).contains("-112"));
		assertEquals(INDIGO,topic("Who lived at Rose Landing?"));
		assertTrue(route(INDIGO,"Who lived at Rose Landing?",List.of(),true,-112,890).contains("desks"));
		assertTrue(route(INDIGO,"How do I use the clock at Rose Landing?",List.of(),true,-112,890).contains("-106"));
		assertTrue(route(INDIGO,"How do I return to Rose Landing?",List.of(),true,8,1992).contains("1992"));
		assertTrue(route(INDIGO,"How do I leave Rose Landing?",List.of(),true,-112,890).contains("east"));
		assertEquals(NONE,topic("guard Rose Landing"));
	}

	@Test
	void theSeaRemembersRestraintWithoutSwallowingOrders() {
		assertEquals(INDIGO,topic("Where is the Rain Stair?"));
		assertEquals(INDIGO,topic("How can I leave the Still Sea?"));
		assertTrue(privateQuestion(parse("How do I pass the Indigo trial?")));
		assertEquals(NONE,topic("take me to the Still Sea"));
		assertEquals(NONE,topic("strike the Indigo tower with lightning"));
		assertTrue(route(INDIGO,"Where is the Still Sea?",List.of(),false,8,928).contains("Nightglass"));
		assertTrue(route(INDIGO,"Where is the Still Sea?",List.of(),true,-1260,-3370).contains("rim"));
		assertTrue(route(INDIGO,"What is this Still Sea?",List.of(),true,8,928).contains("three seconds"));
		for (var q: List.of("How do I leave the Still Sea?", "Where does the gold beam go?", "Where is the upper tower?")) {
			assertEquals(INDIGO,topic(q),q);
			assertTrue(privateQuestion(parse(q)),q);
			String answer=route(INDIGO,q,List.of(),true,8,928);
			assertTrue(answer.contains("63, 64, 928") && answer.contains("upper gallery"),q);
			assertTrue(answer.contains("8, 64, 920") && answer.contains("foot"),q);
		}
		assertNotEquals(INDIGO,topic("Take me to the upper gallery"));
		assertTrue(route(INDIGO,"What is the Still Sea trial?",List.of(com.powers.realm.StillSeaTrial.COMPLETE),
				true,8,928).contains("twice"));
	}
}
