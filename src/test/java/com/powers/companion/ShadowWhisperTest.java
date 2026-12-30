package com.powers.companion;

import com.powers.companion.ShadowWhisper.Question;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShadowWhisperTest {
	private static ShadowRequest parse(String phrase) {
		return ShadowRequestParser.parse("Shadow, "+phrase,ShadowConversationMemory.empty(),
				ShadowNameResolver.from(Map.of("lightning","powers:lightning_strike"),Map.of()));
	}

	private static void asks(Question intent,String... phrases) {
		for (String phrase:phrases) {
			assertEquals(intent,ShadowWhisper.question(parse(phrase)),phrase);
			assertEquals(intent,ShadowWhisper.question(phrase),phrase);
		}
	}

	@Test void doubtAndSecrecyAreRecognisedThroughTheRealParser() {
		asks(Question.MIND,"Am I just imagining you?", "Is this all in my head?", "Are you in my head?",
				"Are you still inside my mind?", "Did I make you up?", "Am I hearing things?",
				"Are you real or am I just imagining things?", "Are you just a voice in my head?");
		asks(Question.CONFIDENCE,"Should I tell my friend about you?", "Does he know you’re here?",
				"Is this between us?", "Is our chat private?", "Will talking to you give you away?");
		asks(Question.PRESENCE,"Can my friend see you?", "Can other players see or hear you?",
				"Can anyone else hear you?", "Can someone nearby see you?", "Who else hears you?",
				"Can Delta_17 see you?", "Who can hear what I say?", "Can others read our chat?",
				"Can they see you or hear you?", "Am I the only one who can see you?",
				"Are you still hidden?", "Are you revealed right now?", "Are you back in the blade?",
				"Are you invisible?", "Please, are you dismissed?", "Is your voice audible to everyone?");
		asks(Question.WITNESS,"Who can see you?", "Can this player see you?",
				"Who else could notice you?", "Can you tell me who sees you right now?");
	}

	@Test void askingAboutAViewNeverStartsOne() {
		asks(Question.MY_EYES,"Can you see through my eyes?", "Are you watching through my eyes?",
				"Can you actually see what I see?", "Do you see what I’m looking at?", "Can you read my thoughts?");
		asks(Question.YOUR_EYES,"Can I see through your eyes?", "How do I borrow your eyes?", "Am I looking through your eyes?");
	}

	@Test void ordersAndUnrelatedRemarksStayOnTheirOwnPaths() {
		for (String phrase:List.of("Hide", "Reveal yourself", "Dismiss", "Can you please hide yourself?",
				"Can you attack the players who see you?", "Kill everyone who can see you", "Guard my friend",
				"Use lightning on anyone who can see you", "Can you see this?", "What do you see?",
				"Show me what you see", "Let me see through your eyes", "Give me back my eyes",
				"Who can see the hidden door?", "Can my friend see the boss?", "I think he saw you",
				"Hide then follow me", "I’m talking to my friend", "Is the sword real?"))
			assertEquals(Question.NONE,ShadowWhisper.question(parse(phrase)),phrase);
		assertEquals(ShadowRequest.Kind.HIDE,parse("Hide").kind());
		assertEquals(ShadowRequest.Kind.ATTACK,parse("Kill everyone who can see you").kind());
		assertEquals(ShadowRequest.Kind.VIEW,parse("Let me see through your eyes").kind());
		assertEquals(ShadowRequest.Kind.SENSE,parse("What do you see?").kind());
		assertEquals(Question.NONE,ShadowWhisper.question(" ".repeat(256)+"Are you real?"));
	}
}
