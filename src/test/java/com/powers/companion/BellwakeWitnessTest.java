package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BellwakeWitnessTest {
	@org.junit.jupiter.api.BeforeAll
	static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		com.powers.power.PowerRegistry.initialize();
	}
	private static List<String> sites() {
		List<String> sites = new ArrayList<>();
		for (int i = 1; i <= 6; i++) {
			sites.add("light_memory_" + i);
			sites.add("dark_memory_" + i);
		}
		return sites;
	}

	@Test
	void everySiteMattersAndOnlyTheOwnersAnswerCounts() {
		var found = sites();
		for (String site : found) {
			List<String> partial = new ArrayList<>(found);
			partial.remove(site);
			partial.add(partial.getFirst());
			assertFalse(BellwakeWitness.answer("Where is Iven?", List.of(), () -> partial)
					.contains("inside the First Vessel"));
		}
		assertTrue(BellwakeWitness.answer("Where is Iven?", List.of(), () -> found)
				.contains("inside the First Vessel"));
		assertTrue(BellwakeWitness.answer("How do I answer the third bell?", List.of(), () -> found)
				.contains("off hand"));
		found.add("bellwake_answer_forcefield");
		assertTrue(BellwakeWitness.answer("Did I answer the third bell?", List.of(), () -> found)
				.contains("forcefield"));
	}

	@Test
	void followUpsTraceTheStoryAndStopWhenTheTopicChanges() {
		var memory = ShadowConversationMemory.empty();
		for (String clue : List.of("weathervane", "Concord", "stars", "quill", "0 in Light")) {
			String q = memory.turns().isEmpty() ? "Tell me about Bellwake." : "Go on.";
			String line = BellwakeWitness.answer(q, memory.turns(), List::of);
			assertTrue(line.contains(clue), line);
			memory = memory.remember(q, line);
		}
		memory = memory.remember("What is in my hand?", "A torch.");
		assertEquals("", BellwakeWitness.answer("Go on.", memory.turns(), () -> fail("unrelated question")));
		assertEquals("", BellwakeWitness.answer("I named my blade Mara", memory.turns(), () -> fail("blade")));
	}

	@Test
	void originsFollowTheInfectionWithoutInterceptingOrders() {
		var memory = ShadowConversationMemory.empty();
		for (String clue : List.of("Unseen", "crystals", "infection")) {
			String q = memory.turns().isEmpty() ? "Who created the Darkness?" : "Go on.";
			String line = BellwakeWitness.answer(q, memory.turns(), List::of);
			assertTrue(line.contains(clue), line);
			memory = memory.remember(q, line);
		}
		assertEquals("", BellwakeWitness.answer("Use darkness on Alex", memory.turns(), List::of));
	}

	@Test
	void theEighthPassengerStaysASecretUntilTheOwnerHasCollectedAllSevenAccounts() {
		var log=new ArrayList<String>();
		var question="Who was the eighth passenger?";
		assertEquals(ShadowFieldGuide.Topic.NONE,ShadowFieldGuide.topic("Who was the eighth fare?"));
		assertEquals(ShadowFieldGuide.Topic.FARE,ShadowFieldGuide.topic("Where is my next fare?"));
		for (var post : com.powers.realm.WatchPost.values()) {
			var hint=BellwakeWitness.answer(question,List.of(),()->log);
			assertTrue(hint.contains(post.place) && !hint.contains("daughter"),hint);
			log.add(post.key());
		}
		var memory=ShadowConversationMemory.empty();
		for(String clue : List.of("carried her","invited it in","order me to leave")) {
			var line=BellwakeWitness.answer(question,memory.turns(),()->log);
			assertTrue(line.contains(clue),line);
			memory=memory.remember(question,line);
			question="Go on.";
		}
		assertEquals("",BellwakeWitness.answer("Open the door",List.of(),()->fail("order")));
	}
}
