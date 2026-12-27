package com.powers.companion;

import com.powers.knowledge.KnowledgeAnswer;
import net.minecraft.network.chat.TextColor;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowDialogueEngineTest {
	@Test
	void changingAirborneTargetsKeepsTheOwnersDialogueHistory() {
		var dialogue = new ShadowDialogueEngine();
		var memory = ShadowConversationMemory.empty();
		var heard = new HashSet<String>();
		for (String target : List.of("Ghast", "Phantom", "Wither")) {
			String line = dialogue.engage(target, false, false, true, true, false, memory);
			assertTrue(line.contains(target));
			assertTrue(heard.add(line.replace(target, "")));
			memory = memory.remember("attack that mob", line);
		}
		assertTrue(dialogue.engage("Finch", false, true, true, true, true, memory).contains("ward"));
		assertTrue(dialogue.engage("Finch", false, false, false, true, true, memory).contains("sight"));
	}

	@Test
	void asksForRecentFailureWithoutMistakingGeneralQuestionsForAnAttempt() {
		assertTrue(ShadowDialogueEngine.failureQuestion("Why didn’t that work?"));
		assertTrue(ShadowDialogueEngine.failureQuestion("why did it fail"));
		assertFalse(ShadowDialogueEngine.failureQuestion("Why did the Herald attack?"));
	}

	@Test
	void repeatedGreetingsVaryByOwnerWithoutReroutingCommandsOrFactualQuestions() {
		var initial = ShadowConversationMemory.empty();
		var owner = initial;
		var greetings = new HashSet<String>();
		for (int i = 0; i < 3; i++) {
			String line = ShadowDialogueEngine.conversation("  Hello?! ", owner);
			assertFalse(line.isBlank());
			assertTrue(greetings.add(line));
			owner = owner.remember("Hello", line);
		}
		assertEquals(ShadowDialogueEngine.conversation("hello", initial),
				ShadowDialogueEngine.conversation("hello", owner));
		assertEquals("", ShadowDialogueEngine.conversation("hello, what is hearth sanctuary?", owner));
		assertEquals("", ShadowDialogueEngine.conversation("attack Morgan", owner));
		assertNotEquals(ShadowDialogueEngine.conversation("can I trust you?", initial),
				ShadowDialogueEngine.conversation("can I trust you?", owner.withInfluence(90)));
		assertTrue(ShadowDialogueEngine.conversation("can I see what you see?", owner)
				.contains("shadow, return my sight"));
	}

	@Test
	void personalVoicePreservesSafetyFactsAndDoesNotInventUnknownAnswers() {
		String diagnostic = "The last cast failed because your target was protected.";
		assertEquals(diagnostic, ShadowCompanionMessaging.spokenAnswer(new KnowledgeAnswer(
				"recent_magic_diagnostic", diagnostic, 1.0, List.of(), List.of())));
		String unknown = ShadowCompanionMessaging.spokenAnswer(new KnowledgeAnswer(
				"", "I cannot verify that from loaded registries.", 0, List.of(), List.of()));
		assertFalse(unknown.contains("registries"));
		assertFalse(unknown.isBlank());
		var engine = new ShadowDialogueEngine();
		assertTrue(engine.failure("ambiguous_target").contains("name"));
		assertTrue(engine.failure("protected_target").contains("protection"));
		assertTrue(engine.failure("gifted_ward").contains("borrowed ward"));
	}

	@Test
	void chatNameIsBlackAndOwnerLabelledWhileSpeechStaysReadable() {
		var line = ShadowCompanionMessaging.chatLine("Morgan", "At your word.");
		assertEquals("Shadow of Morgan: At your word.", line.getString());
		assertEquals(TextColor.BLACK, line.getStyle().getColor());
		assertTrue(line.getStyle().isBold());
		assertFalse(line.getSiblings().getFirst().getStyle().applyTo(line.getStyle()).isBold());
		assertEquals(TextColor.GRAY, line.getSiblings().getFirst().getStyle().getColor());
	}

	@Test
	void wardOrdersReportOnlyRealOutcomesAndKeepPersuasionOutOfCommands() {
		var engine = new ShadowDialogueEngine();
		var memory = ShadowConversationMemory.empty().withInfluence(16);
		String cast = engine.powerResult("forcefield", true, "cast");
		assertTrue(cast.contains("ward is up"));
		assertTrue(ShadowAgendaVoice.forTurn("use forcefield", cast, memory).equals(cast));
		assertTrue(engine.powerResult("forcefield", false, "no_target").contains("target"));
		assertTrue(engine.powerResult("forcefield", true, "power_stopped").contains("ward is down"));
		assertTrue(engine.powerResult("forcefield", false, "inactive_power").contains("already down"));
		assertTrue(!ShadowAgendaVoice.forTurn("Why?", cast, memory).equals(cast));
	}

	@Test
	void mechanicsStayTruthfulWhileTheVoiceRetainsAQuietAgenda() {
		ShadowDialogueEngine engine = new ShadowDialogueEngine();
		String failure = engine.failure("no_target");
		assertTrue(failure.toLowerCase().contains("target"));
		String accepted = engine.accepted(ShadowRequest.simple(ShadowRequest.Kind.GUARD, "owner"));
		assertTrue(accepted.toLowerCase().contains("guard"));
		assertTrue(accepted.toLowerCase().contains("dark"));
	}

	@Test
	void vulnerabilityAndTrustHaveDistinctFollowUpsWithoutLeakingAcrossOwners() {
		var fresh = ShadowConversationMemory.empty();
		var fear = fresh.remember("What do you fear?", "Amethyst.");
		var trust = fresh.remember("Can I trust you?", "Yes.");
		assertTrue(ShadowDialogueEngine.conversation("why?", fear).contains("amethyst"));
		assertTrue(ShadowDialogueEngine.conversation("How so?", trust).contains("my name"));
		assertEquals("", ShadowDialogueEngine.conversation("Why?", fresh));
		String first = ShadowDialogueEngine.conversation("Are we friends?", fresh);
		assertFalse(first.isBlank());
		assertNotEquals(first, ShadowDialogueEngine.conversation("Are we friends?",
				fresh.remember("Are we friends?", first)));
	}

	@Test
	void modelReceivesImmediateDangerBeforeWitAndPublicRepliesHaveNoPrivateSnapshot() {
		String question = "I’m scared";
		String danger = ShadowLocalDialogue.body("test", List.of(), "HP=1/20 critically hurt", "", question);
		assertTrue(danger.contains("Immediate danger"));
		assertFalse(danger.contains("Speak quietly"));
		String calm = ShadowLocalDialogue.body("test", List.of(), "HP=20/20", "", question);
		assertTrue(calm.contains("Speak quietly"));
		String publicBody = ShadowLocalDialogue.body("test", List.of(), "Shadow is revealed in public.", "", question);
		assertTrue(publicBody.contains("Reveal no private details"));
		assertFalse(publicBody.contains("Speak quietly"));
		assertTrue(ShadowLocalDialogue.echoes(List.of(new ShadowConversationMemory.Turn("hello", "Go on.")),
				"are you there?", "Go on."));
	}
}
