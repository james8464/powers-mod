package com.powers.companion;

import com.powers.companion.ShadowFieldGuide.Topic;
import com.powers.realm.BeaconRescue;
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
	@Test
	void firstHourAdviceFollowsTheTraveller() {
		assertEquals(Topic.LAST_MOUNTAIN,topic("How do I close the loop?"));
		assertEquals(Topic.LAST_MOUNTAIN,topic("Where is Hour Grove?"));
		var route=Topic.LAST_MOUNTAIN;
		assertTrue(ShadowCrossingGuide.answer(route,"How do I close the loop?",List.of(),true,-9203,80,-2992).contains("echo"));
		assertTrue(ShadowCrossingGuide.answer(route,"How do I close the loop?",List.of("bellwake_last_stand"),true,-9203,80,-2992).contains("clock offhand"));
		assertTrue(ShadowCrossingGuide.answer(route,"What now?",List.of(),true,-10232,85,-3052).contains("both hands"));
		assertTrue(ShadowCrossingGuide.answer(route,"What now?",List.of(),true,-11256,85,-3052).contains("Nether Star"));
		assertTrue(ShadowCrossingGuide.answer(route,"How do I leave?",List.of(),true,-11256,85,-3052).contains("-11256"));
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

	@Test
	void shadowKnowsTheServiceExitOnlyOnTheLowerFloor() {
		assertEquals(Topic.PURSUIT,topic("How do I use the tower pulse?"));
		assertEquals(Topic.HEART_FORGE,ShadowCrossingGuide.topic("can i charge my iron armour"));
		assertTrue(ShadowCrossingGuide.answer(Topic.HEART_FORGE,"What now?",List.of("scarlet_quiet_ward"),true,2354,-15,2068).contains("2395"));
		assertEquals(Topic.QUIET_WARD,ShadowCrossingGuide.topic("how do i mask my pulse"));
		assertEquals(Topic.QUIET_WARD,ShadowCrossingGuide.topic("how to reach the sky vault"));
		assertTrue(ShadowCrossingGuide.answer(Topic.QUIET_WARD,"sky vault",List.of(),true,0,0,0).contains("2009"));
		assertTrue(ShadowCrossingGuide.answer(Topic.QUIET_WARD,"sky vault",List.of("scarlet_sky_vault"),true,0,0,0).contains("clock offhand"));
		assertTrue(ShadowCrossingGuide.answer(Topic.QUIET_WARD,"What now?",List.of("scarlet_clock_rescue"),true,2311,15,2070).contains("2362"));
		assertTrue(ShadowCrossingGuide.answer(Topic.PURSUIT,"What now?",List.of("scarlet_clock_rescue","scarlet_towers_online"),true,2309,93,2094).contains("2309"));
		assertEquals(Topic.WEST_MILL,topic("How do I repair the automaton?"));
		assertTrue(ShadowCrossingGuide.answer(Topic.WEST_MILL,"What now?",List.of("scarlet_fourth_signal"),true,900,65,2056).contains("880"));
		assertEquals(Topic.FOURTH_SIGNAL,topic("How do I stop the shutdown?"));
		assertTrue(ShadowCrossingGuide.answer(Topic.FOURTH_SIGNAL,"What now?",List.of("fetter_apprentice"),true,2296,15,2026).contains("2294"));
		assertEquals(Topic.FETTER,topic("Where is the frozen apprentice?"));
		assertTrue(ShadowCrossingGuide.answer(Topic.FETTER,"What now?",List.of("fetter_apprentice"),true,4016,87,2066).contains("Compass"));
		assertEquals(Topic.GLASS_KEEP,topic("How do I use Twin Veil?"));
		assertTrue(ShadowCrossingGuide.answer(Topic.GLASS_KEEP,"What now?",List.of("scarlet_exchange"),true,3200,72,2266).contains("arch"));
		assertEquals(Topic.EXCHANGE,topic("How do I retune the watches?"));
		assertEquals(Topic.EXCHANGE,nearby("How do I use this dial?",2196,94,2100));
		assertTrue(ShadowCrossingGuide.answer(Topic.EXCHANGE,"What now?",List.of("scarlet_four_watches","scarlet_sun_online"),true,2196,94,2100).contains("visor"));
		assertEquals(Topic.RED_SUN,topic("How do I restart the core?"));
		assertEquals(Topic.RED_SUN,nearby("Which button?",2296,15,2024));
		assertTrue(ShadowCrossingGuide.answer(Topic.RED_SUN,"Which one?",List.of("scarlet_four_watches"),true,2296,15,2024).contains("copper"));
		assertEquals(Topic.FOUR_WATCHES,topic("How do I use the rescue compass?"));
		assertEquals(Topic.FOUR_WATCHES,topic("Where is the vacant chair?"));
		assertEquals(Topic.RETURN_BENCH,topic("How do we get to First Hearth?"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"What next?",List.of(),true,2392,87,2112).contains("west track"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"What next?",List.of(),true,102,67,-4530).contains("First Hearth"));
		assertEquals(Topic.RETURN_BENCH,topic("Where is the chain lab?"));
		assertEquals(Topic.RETURN_BENCH,nearby("Which lever?",101,67,-4534));
		assertFalse(nearby("Which lever?",101,86,-4534)==Topic.RETURN_BENCH);
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"How do I get out?",List.of(),true,96,67,-4536).contains("ladder"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"What next?",List.of(),true,96,67,-4536).contains("Four sockets"));
	}

	@Test
	void returnBenchExplainsBothRefillsAndTheExitOnlyBelowTheRange() {
		assertEquals(Topic.RETURN_BENCH,topic("Where can I recharge my Miniportal?"));
		assertEquals(Topic.NONE,topic("Bring me a Miniportal"));
		assertEquals(Topic.RETURN_BENCH,nearby("Which lever?",82,75,-4534));
		assertFalse(nearby("Which lever?",82,87,-4534)==Topic.RETURN_BENCH);
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"What does this cost?",List.of(),true,85,75,-4534).contains("redstone block"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RETURN_BENCH,"How do I get out?",List.of(),true,85,75,-4534).contains("south post"));
	}

	@Test
	void directionsDependOnWhichSideOfTheHollowYouAreOn() {
		assertEquals(Topic.TWINE,topic("Where is Twine Hollow?"));
		assertEquals(Topic.TWINE,nearby("How do we regroup?",801,87,-4565));
		assertEquals(Topic.TWINE,nearby("Where is the exit?",803,80,-4589));
		assertFalse(nearby("Where is the exit?",803,91,-4589)==Topic.TWINE);
		assertTrue(ShadowCrossingGuide.answer(Topic.TWINE,"How do we regroup?",List.of(),true,801,87,-4565).contains("compass"));
		assertTrue(ShadowCrossingGuide.answer(Topic.TWINE,"Where is the exit?",List.of(),true,803,80,-4589).contains("climb south"));
		assertTrue(ShadowCrossingGuide.answer(Topic.TWINE,"Where is the exit?",List.of(),false,803,80,-4589).contains("Coppercross"));
	}

	@Test
	void fieldRelayAdviceStaysOutOfTheLectureHall() {
		assertEquals(Topic.FIELD_RELAY,topic("Where is the signal meadow?"));
		assertEquals(Topic.FIELD_RELAY,nearby("What does the lever do?",86,87,-4547));
		assertFalse(nearby("What does the lever do?",86,87,-4534)==Topic.FIELD_RELAY);
		assertTrue(ShadowCrossingGuide.answer(Topic.FIELD_RELAY,"Which lever?",List.of(),true,86,87,-4547).contains("note blocks"));
		assertTrue(ShadowCrossingGuide.answer(Topic.FIELD_RELAY,"Which lever?",List.of(),false,86,87,-4547).contains("Emberwatch"));
	}

	@Test
	void recoveryAdviceBelongsToTheUpperRoom() {
		assertEquals(Topic.RECOVERY,topic("How do I read the night register?"));
		assertEquals(Topic.RECOVERY,nearby("Where is the lectern?",79,119,-4534));
		assertFalse(nearby("Where is the lectern?",79,111,-4534)==Topic.RECOVERY);
		assertTrue(ShadowCrossingGuide.answer(Topic.RECOVERY,"Where is the lectern?",List.of(),true,79,119,-4534).contains("both hands empty"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RECOVERY,"Where is the night register?",List.of(),false,79,119,-4534).contains("Signal School"));
		assertEquals(Topic.RECOVERY,topic("Where is the recovery loft?"));
		assertEquals(Topic.RECOVERY,nearby("How can I heal my friend?",77,119,-4534));
		assertFalse(nearby("How can I heal my friend?",66,111,-4530)==Topic.RECOVERY);
		assertTrue(ShadowCrossingGuide.answer(Topic.RECOVERY,"What now?",List.of(),true,77,119,-4534).contains("Crouch"));
		assertTrue(ShadowCrossingGuide.answer(Topic.RECOVERY,"What now?",List.of(),false,77,119,-4534).contains("Emberwatch"));
	}

	@Test void returnFromStillwaterDistinguishesThreeFloorsAndTheVisit() {
		var none=List.<String>of();
		var heard=List.of("stillwater_return_wake","ferry_unpaired_lamp");
		assertTrue(ask(Topic.CROSSING,"How do I get to Stillwater Hollow?",none).contains("83, 88, -4523"));
		assertTrue(ask(Topic.CROSSING,"Where are the catacombs?",none).contains("Emberwatch"));
		assertTrue(ask(Topic.WARD,"Where's the bedside bell?",none).contains("Emberwatch"));
		assertTrue(ask(Topic.WARD,"How do we help the seventh miner?",List.of("ferry_released")).contains("827, 89"));
		assertTrue(ask(Topic.WARD,"Where's the empty bed?",List.of("ferry_released","copper_ward_stone")).contains("818, 95"));
		assertTrue(ask(Topic.WARD,"How do I use the ward bell?",List.of("copper_ward_bell")).contains("30 seconds"));
		assertTrue(ask(Topic.SHIP,"How do I repair the ferry mural?",List.of("copper_ward_bell")).contains("garden"));
		assertEquals(Topic.SHIP,nearby("Which window?",-4325,49,-579));
		assertEquals(Topic.CROSSING,nearby("Which torch?",-4325,50,-510));
		assertEquals(Topic.PRACTICE,nearby("What next?",-4352,78,-517));
		assertEquals(Topic.CROSSING,nearby("Which shore?",-5418,76,-657));
		assertEquals(Topic.WARD,nearby("What do I do with this cobblestone?",827,90,-4406));
		assertEquals(Topic.NONE,nearby("Which torch?",827,90,-4406));
		assertEquals(Topic.NONE,topic("Take me to Stillwater Hollow"));
		assertEquals(Topic.NONE,topic("Strike the seventh miner with lightning"));
		assertTrue(ShadowCrossingGuide.answer(Topic.CROSSING,"What now?",none,true,-5418,76,-657).contains("split oak"));
		assertTrue(ShadowCrossingGuide.answer(Topic.CROSSING,"What now?",heard,true,-5418,76,-657).contains("lodestone"));
		assertTrue(ShadowCrossingGuide.answer(Topic.CROSSING,"Which switch?",heard,true,-4325,50,-510).contains("-4329"));
		assertTrue(ShadowCrossingGuide.answer(Topic.CROSSING,"How do we get out?",heard,true,-4325,50,-510).contains("stairs"));
		assertTrue(ShadowCrossingGuide.answer(Topic.CROSSING,"What now?",heard,false,-4325,50,-510).contains("Emberwatch"));
	}

	@Test void rescueAndStudioFollowProgressAndKeepCombatOrdersFree() {
		assertTrue(ask(Topic.FURNACE,"Where is Furnace Reach?",List.of()).contains("Ember Lodge"));
		assertTrue(ask(Topic.PRACTICE,"How do I practise lightning?",List.of()).contains("83, 88, -4523"));
		assertTrue(ask(Topic.GUARDIAN,"How do I summon the Ferryman?",List.of("bellwake_lamp_at_noon")).contains("eight seconds"));
		assertTrue(ask(Topic.HUNT,"Where's the public mine?",List.of("copper_under_rose")).contains("gravel"));
		assertTrue(route(Topic.FURNACE,"How do I get out?",List.of(),true,-3200,910).contains("lodestone"));
		assertTrue(route(Topic.PRACTICE,"What next?",List.of(),true,-4352,-617).contains("south dock"));
		assertEquals(Topic.FURNACE,nearby("Which hand?",-3200,93,855));
		assertEquals(Topic.PRACTICE,nearby("What next?",-4352,88,-614));
		assertEquals(Topic.HUNT,nearby("Where is the rose?",1071,58,-3898));
		assertEquals(Topic.HUNT,nearby("Which lever?",1491,94,-4274));
		assertEquals(Topic.NONE,topic("Strike him at the training ring"));
		assertEquals(Topic.NONE,topic("Take me to Furnace Reach"));
	}

	@Test void irisfallRemembersTheGiverAndNeverSwallowsCommands() {
		assertTrue(ask(Topic.GLEN,"Where is the pink sheep?",List.of()).contains("43, 64, 928"));
		assertTrue(ask(Topic.FUSION,"How do I fuse all seven crystals?",List.of()).contains("Nether Star"));
		assertEquals(Topic.FUSION,nearby("Which one?",1,65,-3034));
		assertEquals(Topic.GLEN,nearby("What do I give her?",-1900,79,922));
		assertEquals(Topic.GLEN,nearby("What next?",-1171,65,-3957));
		assertEquals(Topic.NONE,topic("Kill the pink sheep"));
		assertEquals(Topic.NONE,topic("Take me to the fusion bench"));
		assertEquals(Topic.NONE,nearby("Which one?",400,78,100));
		assertTrue(ShadowJourneyGuide.glen("What now?",List.of(),true,-1900,921).contains("dye"));
		assertTrue(ShadowJourneyGuide.glen("What now?",List.of("irisfall_pink_dye"),true,-1900,921).contains("veil"));
		assertTrue(ShadowJourneyGuide.glen("What now?",List.of("irisfall_lectern"),true,-1084,-3884).contains("quartz"));
	}

	@Test void theKeeperNeedsOneNameAndAPlaceToSendUs() {
		assertTrue(ask(Topic.TIDE,"How do I reach the sea temple?",List.of()).contains("1428"));
		assertEquals(Topic.TIDE,topic("How do I stop the tsunami?"));
		assertTrue(ask(Topic.TIDE,"Where is the stilt council?",List.of("bellwake_borrowed_seconds")).contains("1579"));
		assertTrue(ask(Topic.TIDE,"Reed Quay",List.of(com.powers.realm.TideKeeper.GIFT)).contains("twice"));
		assertTrue(ask(Topic.TIDE,"Where is the tide keeper?",List.of()).contains("lever"));
		assertEquals(Topic.TIDE,nearby("Which name?",3160,94,11));
		assertEquals(Topic.TIDE,nearby("How do I get back?",3160,94,10));
		assertEquals(Topic.NONE,nearby("Which name?",10,64,12));
		assertEquals(Topic.NONE,topic("Attack the tide keeper"));
		assertTrue(ShadowJourneyGuide.tide("What now?",List.of(),true,3098,67,173).contains("button"));
		assertTrue(ShadowJourneyGuide.tide("Which name?",List.of(),true,3160,94,11).contains("bell"));
		assertTrue(ShadowJourneyGuide.tide("Now?",List.of("tide_chart"),true,3160,94,11).contains("3160, 96"));
		assertTrue(ShadowJourneyGuide.tide("Next?",List.of("bellwake_chamber_green"),true,3160,94,11).contains("jetty"));
		assertTrue(ShadowJourneyGuide.tide("Home?",List.of(),true,3160,193,45).contains("ladder"));
	}

	@Test void boatAdviceFollowsBothSeatsAndBothWaysUpTheTree() {
		assertTrue(ask(Topic.RIVER,"Where do I get the boat to Green?",List.of()).contains("834, 81, -3184"));
		assertTrue(ask(Topic.RIVER,"How do I reach the treetop library?",List.of()).contains("watch tree"));
		assertEquals(Topic.RIVER,ShadowJourneyGuide.nearby("Which light?",834,59,-3259));
		assertEquals(Topic.NONE,ShadowJourneyGuide.nearby("Which light?",834,94,-3259));
		assertEquals(Topic.RIVER,ShadowJourneyGuide.nearby("Which way now?",1496,67,-1555));
		assertEquals(Topic.NONE,ShadowJourneyGuide.topic("attack the green boat",false));
		assertTrue(ShadowJourneyGuide.river("Which light?",true,834,59,-3259).contains("Each rider"));
		assertTrue(ShadowJourneyGuide.river("Which way?",true,1496,67,-1555).contains("North"));
		assertTrue(ShadowJourneyGuide.river("Which way?",true,1497,106,-1639).contains("Cross west"));
		assertTrue(ShadowJourneyGuide.river("Where are the books?",true,1432,109,-1640).contains("1428"));
		assertTrue(ShadowJourneyGuide.river("Which way?",true,1428,104,-1640).contains("north wall"));
	}

	@Test void theLampFollowsTheOwnerAcrossTwoJourneysAndIntoTheLight() {
		var ash=List.of(com.powers.realm.SnowReturn.KEY);
		var both=List.of(ash.getFirst(),BeaconRescue.COMPLETE);
		assertTrue(ask(Topic.BORROWED_LIGHT,"Borrowed Light",List.of()).contains("Ash Meadow"));
		assertTrue(ask(Topic.BORROWED_LIGHT,"How do I use the light bench?",ash).contains("Quiet Exit"));
		assertTrue(ask(Topic.BORROWED_LIGHT,"Where is the Ferryman's lamp?",both).contains("0, 64, -3095"));
		assertTrue(ask(Topic.BORROWED_LIGHT,"Where is the lamp at noon?",
				List.of(com.powers.realm.LightBenchRite.COMPLETE)).contains("21, 66, -3026"));
		var road=List.of(com.powers.realm.FerrymanLamp.MEMORY,"light_memory_1");
		assertTrue(ask(Topic.BORROWED_LIGHT,"Where is the next Light memory?",road).contains("22, 32"));
		assertEquals(Topic.BORROWED_LIGHT,ShadowJourneyGuide.nearby("Which crystal?",.5,65,-3094.5));
		assertEquals(Topic.NONE,ShadowJourneyGuide.nearby("Which crystal?",.5,65,40));
		assertEquals(Topic.NONE,topic("Pull the lever and take me to the light bench"));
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

	@Test void theIslandRouteStopsAtTheCurrentLandmark() {
		for (String q:List.of("The Quiet Exit","Where is Beacon Coast?","How do I reach the island lab?",
				"How do I free the Orange prisoners?","Where is the lucky fish?")) {
			String answer=ask(Topic.BEACON,q,List.of());
			assertTrue(answer.contains("Indigo") && answer.contains("Beacon Coast"),q);
			assertFalse(answer.contains("lever") || answer.contains("captain") || answer.contains("copper eye"),q);
		}
		assertTrue(ask(Topic.BEACON,"Can I walk to the island laboratory?",List.of()).contains("1584, 65, -177"));
		assertTrue(ask(Topic.BEACON,"Where is the island sewer?",List.of()).contains("1784, 62, 32"));
		assertTrue(ask(Topic.BEACON,"How do we avoid the lab sentries?",List.of()).contains("two seconds"));
		assertTrue(route(Topic.BEACON,"What next?",List.of(),true,1584,-326).contains("due south"));
		assertTrue(route(Topic.BEACON,"Which way?",List.of(),true,1584,-177).contains("1608, 86, -45"));
		assertTrue(route(Topic.BEACON,"Which way?",List.of(),true,1608,-45).contains("1630"));
		assertTrue(route(Topic.BEACON,"What now?",List.of(),true,1704,29).contains("1678"));
		assertTrue(route(Topic.BEACON,"Which way?",List.of(),true,1664,42).startsWith("Climb west"));
		assertTrue(route(Topic.BEACON,"What now?",List.of(),true,1645,42).contains("1646, 86, 42"));
		assertTrue(route(Topic.BEACON,"Where is the island lab?",List.of(),false,1645,42).contains("Indigo"));
		var escaped=List.of(BeaconRescue.COMPLETE);
		assertEquals(BeaconRescue.guide(escaped),ask(Topic.BEACON,"Quiet Exit",escaped));
		assertTrue(ask(Topic.BEACON,"Where is the lucky fish?",escaped).contains("1540, 71, -444"));
		assertTrue(route(Topic.BEACON,"What now?",escaped,true,1645,42).contains("1542, 68, -424"));
	}

	@Test void shortIslandQuestionsRequireALocalLandmark() {
		assertEquals(Topic.BEACON,nearby("What now?",1584,66,-326));
		assertEquals(Topic.BEACON,nearby("How do I get across?",1584,66,-326));
		assertEquals(Topic.BEACON,nearby("Which way now?",1608.5,87,-44.5));
		assertEquals(Topic.BEACON,nearby("Where is the sewer?",1584,66,-177));
		assertEquals(Topic.BEACON,nearby("Which lever do I pull?",1608,87,-8));
		assertEquals(Topic.BEACON,nearby("How do I stop the alarm?",1608,87,-8));
		assertEquals(Topic.BEACON,nearby("Which cell?",1572,87,1));
		assertEquals(Topic.BEACON,nearby("Where’s the captain?",1572,87,1));
		assertEquals(Topic.NONE,nearby("Which lever?",1584,66,-326));
		assertEquals(Topic.NONE,nearby("Which cell?",1608,160,-8));
		assertEquals(Topic.NONE,nearby("How do I hide?",8,66,-3064));
		assertEquals(Topic.NONE,nearby("Which lever? Then guard me",1608,87,-8));
		assertEquals(Topic.NONE,topic("How do I craft a beacon?"));
		assertEquals(Topic.LOCKUP,topic("Where is the Sunspire prison?"));
	}

	@Test void ordersStillReachTheCompanion() {
		for (String q:List.of("Kill the guard with the golden sword", "Attack the runaway pig", "Guard Sun Hall",
				"Find the wool carrier", "Use lightning on the third pig", "Where is the orange council, then follow me",
				"Could you attack the piglet?", "Attack the flower seller", "Cast lightning on the seven prisms",
				"Kill the cyan guide", "Guard the snow steps", "Where is Ash Meadow, then follow me",
				"Attack the island patrol", "Find the Orange captain", "Use lightning on the island lab",
				"Guard Beacon Coast", "Could you attack the lab sentries?", "Where is Beacon Coast, then follow me")) {
			assertEquals(Topic.NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Kill the guard with the golden sword").kind());
		assertEquals(ShadowRequest.Kind.GUARD,parse("Guard Sun Hall").kind());
		assertEquals(ShadowRequest.Kind.SENSE,parse("Find the wool carrier").kind());
		assertEquals(ShadowRequest.Kind.USE_POWER,parse("Use lightning on the third pig").kind());
	}
}
