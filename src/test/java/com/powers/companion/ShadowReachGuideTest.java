package com.powers.companion;

import com.powers.realm.StillSeaTrial;
import com.powers.realm.WhiteWitness;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.powers.companion.ShadowFieldGuide.Topic.INDIGO;
import static com.powers.companion.ShadowFieldGuide.Topic.NONE;
import static com.powers.companion.ShadowFieldGuide.Topic.REACH;
import static com.powers.companion.ShadowFieldGuide.privateQuestion;
import static com.powers.companion.ShadowFieldGuide.route;
import static com.powers.companion.ShadowFieldGuide.topic;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowReachGuideTest {
	private static ShadowRequest parse(String q) {
		return ShadowRequestParser.parse("Shadow, "+q, ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning","powers:lightning_strike"),Map.of()));
	}

	private static String ask(String q,List<String> log) {
		assertEquals(REACH,topic(q),q);
		assertTrue(privateQuestion(parse(q)),q);
		return route(REACH,q,log,true,8,928);
	}

	@Test
	void arrivalAndRevisitsAreDistinctFromAnUnconditionalExit() {
		String first=ask("Where is White Reach?",List.of());
		assertTrue(first.contains("Indigo") && first.contains("three seconds") && first.contains("8, 64, 966"));
		String ready=ask("How do I get to the white horizon?",List.of(StillSeaTrial.COMPLETE));
		assertTrue(ready.contains("Brush") && ready.contains("8, 64, 966"));
		String revisit=ask("How do we get back to the White Reach?",List.of(StillSeaTrial.COMPLETE, WhiteWitness.KEEP));
		assertTrue(revisit.contains("8, 64, 966"));
		for (String q:List.of("How do I leave the White Reach?", "Where’s the exit from White Reach?",
				"How can we get back from the white horizon?")) {
			String exit=ask(q,List.of());
			assertTrue(exit.contains("empty main hand") && exit.contains("8, 64, 1256"),q);
			assertFalse(exit.contains("966"),q);
		}
	}

	@Test
	void theSevenTakingTheirCrystalsBackIsLoreAndNotAnExitRequest() {
		for (String q:List.of("What did I choose at the white horizon?", "What happened to the witness on the Still Sea?",
				"Why did the seven take their crystals back?", "Why did the seven rulers reclaim their crystals?")) {
			for (String choice:List.of(WhiteWitness.KEEP,WhiteWitness.LEND)) {
				var log=List.of(StillSeaTrial.COMPLETE,choice);
				assertEquals(WhiteWitness.guide(log),ask(q,log),q);
			}
		}
	}

	@Test
	void rescueUsesTheWitnessChoiceAndNeverReplacesTheExit() {
		String request="How do I bring the guard home from the White Reach?";
		assertTrue(ask(request,List.of()).contains("Indigo"));
		for (var choice:List.of(WhiteWitness.KEEP,WhiteWitness.LEND)) {
			var log=List.of(StillSeaTrial.COMPLETE,choice);
			assertTrue(ask(request,log).contains("8, 65, 1262"));
			assertTrue(ask("Where does my helper stand at White Reach?",log).contains("10, 64, 1256"));
			assertTrue(ask("How do I leave the White Reach rescue?",log).contains("8, 64, 1256"));
		}
		assertFalse(privateQuestion(parse("Bring the guard home from White Reach")));
	}

	@Test
	void ordersAndUnrelatedWitnessesStayWithTheirOwnHandlers() {
		for (String q:List.of("Take me to White Reach", "Can you guard the White Reach?",
				"Cast lightning on the witness on the Still Sea", "Where is White Reach, then follow me?",
				"Why did Finch take my crystals back?", "Where is the Aureate Witness?")) {
			assertEquals(NONE,topic(q),q);
			assertFalse(privateQuestion(parse(q)),q);
		}
		assertEquals(INDIGO,topic("How do I leave the Still Sea?"));
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Attack the witness on the Still Sea").kind());
	}
}
