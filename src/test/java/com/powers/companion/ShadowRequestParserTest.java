package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowRequestParserTest {
	@Test
	void sightedOrdersComposeAQuantityASpeciesAndAView() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		var memory = ShadowConversationMemory.empty();
		for (String line : java.util.List.of("kill every mob I can see", "take care of those zombies in front of me",
				"use your darkness powers to kill all the creepers I see", "I want those skeletons gone",
				"deal with the two closest spiders", "use your magic to take out the mobs you can see",
				"I can see two zombies, kill them", "could you please get rid of the visible monsters?")) {
			var order = parse(line, memory);
			assertEquals(ShadowRequest.Kind.ATTACK, order.kind(), line);
			assertTrue(ShadowQuarry.parse(order.subject()).valid(), line);
		}
		assertEquals("marks zombies", parse("mark zombies", memory).subject());
		assertEquals(2, ShadowQuarry.parse("the closest two skeletons").count());
		assertEquals(1, ShadowQuarry.parse("a mob that I can see").count());
		assertTrue(ShadowQuarry.parse("every spider you can see").throughShadow());
		assertFalse(ShadowQuarry.parse("0 skeletons").valid());
		assertTrue(ShadowQuarry.parse("12 skeletons").valid());
		assertFalse(ShadowQuarry.parse("13 skeletons").valid());
		assertEquals(null, ShadowQuarry.parse("that mob"));
		assertTrue(ShadowQuarry.inView(new net.minecraft.world.phys.Vec3(1,0,0), new net.minecraft.world.phys.Vec3(2,0,2)));
		assertFalse(ShadowQuarry.inView(new net.minecraft.world.phys.Vec3(1,0,0), new net.minecraft.world.phys.Vec3(2,0,2.01)));
		for (String line : java.util.List.of("don't kill the mobs I can see", "should we kill these zombies?",
				"kill all mobs if they attack", "tell me how to attack them", "why did you attack them?"))
			assertFalse(parse(line, memory).kind() == ShadowRequest.Kind.ATTACK, line);
	}

	@Test
	void combatReferencesSurviveCasualPhrasingWithoutExecutingQuestionsOrConditions() {
		var memory = ShadowConversationMemory.empty();
		for (String order : java.util.List.of("hit what attacked you", "fight back", "defend yourself",
				"kill it", "hit the nearest zombie", "could you attack a mob?", "take down that skeleton",
				"please strike whoever just hit me", "engage the one I'm looking at")) {
			assertEquals(ShadowRequest.Kind.ATTACK, parse(order, memory).kind(), order);
		}
		assertEquals("your attacker", parse("fight back", memory).subject());
		var cast = parse("strike the closest zombie with lightning", memory);
		assertEquals(ShadowRequest.Kind.USE_POWER, cast.kind());
		assertEquals("closest zombie", cast.targetName());
		for (String line : java.util.List.of("don't attack that mob", "hit it if it moves", "should I attack it?",
				"would you hit it if I asked?", "did you retaliate?")) {
			assertEquals(ShadowRequest.Kind.CONVERSE, parse(line, memory).kind(), line);
		}
	}

	@Test
	void eyesAndSensingRequireExplicitAddress() {
		var memory = ShadowConversationMemory.empty();
		assertEquals(ShadowRequest.Kind.VIEW, parse("show me what you see", memory).kind());
		assertEquals(ShadowRequest.Kind.RETURN_VIEW, parse("stop viewing", memory).kind());
		assertEquals("sight", parse("what are you looking at?", memory).subject());
		assertEquals("players", parse("sense nearby players", memory).subject());
		assertEquals("diamond", parse("scan for diamond", memory).subject());
		assertFalse(ShadowRequestParser.parse("sense nearby players", memory, NAMES).addressed());
	}

	private static final ShadowNameResolver NAMES = ShadowNameResolver.from(
			Map.of("lightning", "powers:lightning", "void beam", "powers:void_beam",
					"flight", "powers:flight", "forcefield", "powers:forcefield",
					"ice manipulation", "powers:ice_manipulation", "energy beam", "powers:energy_beam"),
			Map.of("torch", "minecraft:torch", "dark crystal", "powers:dark_crystal"));

	@Test
	void recognizesEveryTaskFamilyWithoutConsumingOrdinaryChat() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty();
		assertFalse(ShadowRequestParser.parse("hello shadow", memory, NAMES).addressed());
		assertEquals(ShadowRequest.Kind.SUMMON, parse("come to me", memory).kind());
		assertEquals(ShadowRequest.Kind.DISMISS, parse("dismiss", memory).kind());
		assertEquals(ShadowRequest.Kind.REVEAL, parse("reveal yourself", memory).kind());
		assertEquals(ShadowRequest.Kind.HIDE, parse("hide yourself", memory).kind());
		assertEquals(ShadowRequest.Kind.FOLLOW, parse("follow me", memory).kind());
		assertEquals(ShadowRequest.Kind.STAY, parse("stay here", memory).kind());
		assertEquals(ShadowRequest.Kind.GUARD, parse("guard this place", memory).kind());
		assertEquals(ShadowRequest.Kind.GUARD, parse("guard", memory).kind());
		assertEquals("owner", parse("guard me", memory).subject());
		assertEquals(ShadowRequest.Kind.STOP, parse("stop", memory).kind());
		assertEquals(ShadowRequest.Kind.ATTACK, parse("attack that zombie", memory).kind());
		assertEquals(ShadowRequest.Kind.DEFEND, parse("defend me", memory).kind());
		assertEquals(ShadowRequest.Kind.USE_POWER, parse("use lightning", memory).kind());
		for (String join : java.util.List.of("on", "against", "at")) {
			var named = parse("cast lightning " + join + " Rival_2", memory);
			assertEquals(ShadowRequest.Kind.USE_POWER, named.kind());
			assertEquals("powers:lightning", named.subject());
			assertEquals("rival_2", named.targetName());
		}
		assertEquals("rival", parse("target Rival", memory).subject());
		assertEquals(ShadowRequest.Kind.ATTACK, parse("attack", memory).kind());
		assertEquals(ShadowRequest.Kind.STOP_POWER, parse("stop flight", memory).kind());
		assertEquals(ShadowRequest.Kind.GET_ITEM, parse("bring me 16 torches", memory).kind());
		assertEquals(ShadowRequest.Kind.CONJURE_ITEM, parse("conjure a torch", memory).kind());
		assertEquals(ShadowRequest.Kind.SCOUT, parse("scout ahead", memory).kind());
		assertEquals(ShadowRequest.Kind.REMEMBER_PLACE,
				parse("remember this place as camp", memory).kind());
		assertEquals(ShadowRequest.Kind.GO_TO_PLACE, parse("go to camp", memory).kind());
		assertEquals(ShadowRequest.Kind.FORGET_PLACE, parse("forget place camp", memory).kind());
		assertEquals(ShadowRequest.Kind.LIST_PLACES, parse("list places", memory).kind());
		assertEquals(ShadowRequest.Kind.CALLOUT_MODE, parse("callouts critical", memory).kind());
		assertEquals(ShadowRequest.Kind.DIAGNOSE, parse("why did it fail?", memory).kind());
		assertEquals(ShadowRequest.Kind.FEEDBACK_GOOD, parse("good", memory).kind());
		assertEquals(ShadowRequest.Kind.FEEDBACK_BAD, parse("don't do that", memory).kind());
		assertEquals(ShadowRequest.Kind.RESET_LEARNING,
				parse("reset what you learned", memory).kind());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("what do you want?", memory).kind());
	}

	@Test
	void feedbackPhrasesAreExactAndRemainExplicitlyAddressed() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty();
		assertFalse(ShadowRequestParser.parse("good", memory, NAMES).addressed());
		assertEquals(ShadowRequest.Kind.FEEDBACK_GOOD, parse("good job!", memory).kind());
		assertEquals(ShadowRequest.Kind.FEEDBACK_GOOD, parse("well done", memory).kind());
		assertEquals(ShadowRequest.Kind.FEEDBACK_BAD, parse("dont do that", memory).kind());
		assertEquals(ShadowRequest.Kind.FEEDBACK_BAD, parse("do not do that", memory).kind());
		assertEquals(ShadowRequest.Kind.RESET_LEARNING,
				parse("forget combat feedback", memory).kind());
		assertEquals(ShadowRequest.Kind.CONVERSE,
				parse("good creatures live here", memory).kind());
	}

	@Test
	void namedPlaceCommandsRequireExplicitUnambiguousSyntax() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty();
		assertEquals("north camp", parse("remember here as North Camp", memory).subject());
		assertEquals("north camp", parse("go to North Camp", memory).subject());
		assertEquals(ShadowRequest.Kind.CONVERSE,
				parse("remember the old battle", memory).kind());
		assertFalse(ShadowRequestParser.parse("go to camp", memory, NAMES).addressed());
	}

	@Test
	void calloutFrequencyModeIsExplicitAndBounded() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty();
		assertEquals("normal", parse("callouts normal", memory).subject());
		assertEquals("verbose", parse("callouts verbose", memory).subject());
		assertEquals(ShadowRequest.Kind.CONVERSE, parse("callouts constantly", memory).kind());
	}

	@Test
	void parsesCountsRegistryNamesAndRangePreferences() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty();
		ShadowRequest get = parse("please bring me 16 minecraft:torch", memory);
		assertEquals(16, get.count());
		assertEquals("minecraft:torch", get.subject());
		ShadowRequest power = parse("use void beam", memory);
		assertEquals("powers:void_beam", power.subject());
		ShadowRequest range = parse("fight that boss from farther away", memory);
		assertEquals(ShadowRequest.Kind.RANGE_PREFERENCE, range.kind());
		assertEquals(ShadowRequest.Range.FAR, range.range());
	}

	@Test
	void recentReferentsResolveAndAmbiguityNeverGuesses() {
		ShadowConversationMemory memory = ShadowConversationMemory.empty()
				.rememberReferent(ShadowConversationMemory.ReferentType.ENTITY, "Vessel")
				.rememberReferent(ShadowConversationMemory.ReferentType.POWER, "powers:void_beam");
		assertEquals("Vessel", parse("attack it", memory).subject());
		assertEquals("powers:void_beam", parse("use that power", memory).subject());
		ShadowNameResolver ambiguous = ShadowNameResolver.from(
				Map.of("void beam", "powers:void_beam", "energy beam", "powers:energy_beam"), Map.of());
		ShadowRequest request = ShadowRequestParser.parse("shadow, use beam", memory, ambiguous);
		assertEquals(ShadowRequest.Kind.CLARIFY, request.kind());
		assertTrue(request.reason().contains("powers:void_beam"));
	}

	@Test
	void naturalRequestsPreserveNamedTargetsAndFollowUpContext() {
		var memory = ShadowConversationMemory.empty()
				.rememberReferent(ShadowConversationMemory.ReferentType.ENTITY, "Rival_2")
				.rememberReferent(ShadowConversationMemory.ReferentType.POWER, "powers:void_beam")
				.rememberReferent(ShadowConversationMemory.ReferentType.TASK, "use_power");
		for (String question : java.util.List.of("could you please hit him with your void beam?",
				"throw a void beam at him", "do that again", "again")) {
			var order = parse(question, memory);
			assertEquals(ShadowRequest.Kind.USE_POWER, order.kind(), question);
			assertEquals("powers:void_beam", order.subject());
			assertEquals("Rival_2", order.targetName());
			assertEquals(question, order.original());
		}
		assertEquals(ShadowRequest.Kind.STOP, parse("stand down", memory).kind());
		assertEquals(ShadowRequest.Kind.FOLLOW, parse("come with me", memory).kind());
		assertEquals(ShadowRequest.Kind.GUARD, parse("watch my back", memory).kind());
		assertEquals(ShadowRequest.Kind.DEFEND, parse("protect Alex", memory).kind());
		assertEquals("alex", parse("protect Alex", memory).subject());
		assertEquals("Rival_2", parse("go after him", memory).subject());
		assertEquals("Rival_2", parse("finish him off", memory).subject());
		assertEquals("Rival_2", parse("one more time", memory).targetName());
		assertEquals("powers:ice_manipulation", parse("freeze them", memory).subject());
		assertEquals("powers:energy_beam", parse("now shatter them", memory).subject());
		for (String line : java.util.List.of("shield me", "give me a forcefield", "put a ward around me")) {
			assertEquals("me", parse(line, memory).targetName(), line);
			assertEquals("powers:forcefield", parse(line, memory).subject(), line);
		}
		assertEquals("minecraft:torch", parse("can you bring me 2 torches?", memory).subject());
	}

	@Test
	void questionsAndHypotheticalsDoNotBecomeOrders() {
		for (String question : java.util.List.of("what should I use?", "what did you do?", "what's the plan?",
				"should we fight from a distance?", "can you use lightning to help me?",
				"could you explain how to cast lightning?", "attack Alex if he moves", "again", "do that again")) {
			assertEquals(ShadowRequest.Kind.CONVERSE, parse(question, ShadowConversationMemory.empty()).kind(), question);
		}
	}

	private static ShadowRequest parse(String message, ShadowConversationMemory memory) {
		return ShadowRequestParser.parse("shadow, " + message, memory, NAMES);
	}
}
