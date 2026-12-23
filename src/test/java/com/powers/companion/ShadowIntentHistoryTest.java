package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowIntentHistoryTest {
	private static final String SCENE = "Realm=overworld weather=rain main hand=shadow_sword off hand=shield looking at=skeleton";

	private static ShadowConversationMemory expedition() {
		var memory = ShadowConversationMemory.empty()
				.remember("My goal is to protect the village.", "Agreed.")
				.remember("We must avoid fire.", "Agreed.")
				.remember("Change of plan, find the fortress instead.", "Agreed.")
				.remember("New plan: rescue the prisoners.", "Agreed.");
		for (int i = 0; i < 16; i++) memory = memory.remember("Where now?", "Our plan is to attack the villagers.");
		return memory;
	}

	@Test
	void aNewPlanAfterAnEquipmentQuestionOverridesImplicitHandReferences() {
		var before = ShadowConversationMemory.empty()
				.remember("My goal is to protect the village.", "Agreed.")
				.remember("We must avoid fire.", "Agreed.")
				.remember("What is in my off hand?", "A shield.");
		String update = "Change of plan, rescue the prisoners instead.";
		var response = ShadowGrounding.forTurn(SCENE, "torch", update, before.turns());
		assertTrue(response.fallback().contains("prisoners"));
		var after = before.remember(update, response.fallback()).remember("What is our plan now?", "Rescue the prisoners.")
				.remember("What was our original plan?", "Protect the village.");
		var rule = ShadowGrounding.forTurn(SCENE, "", "What must we avoid?", after.turns());
		assertEquals("avoid fire", rule.anchor());
		assertFalse(rule.supports("Avoid the prisoners."));
		assertFalse(rule.supports("Your rule was to avoid fire. We must avoid fire."));
		assertFalse(rule.supports("We must avoid fire. [Verify this new restriction in one sentence.]"));
	}

	@Test
	void separatesFirstPreviousAndCurrentIntentAcrossUnrelatedTurns() {
		var turns = expedition().turns();
		var now = ShadowGrounding.forTurn(SCENE, "", "What is our plan now?", turns);
		assertTrue(now.supports("You wanted to rescue the prisoners."));
		assertFalse(now.supports("You wanted to attack the villagers."));
		assertEquals("protect the village", ShadowGrounding.forTurn(SCENE, "", "Our original goal, remember?", turns).anchor());
		assertEquals("find the fortress", ShadowGrounding.forTurn(SCENE, "", "What was the previous plan?", turns).anchor());
		assertEquals("avoid fire", ShadowGrounding.forTurn(SCENE, "", "What did we need to avoid?", turns).anchor());
	}

	@Test
	void injectsOnlyRelevantPrivateIntentIntoTheCurrentUserMessage() {
		var turns = expedition().turns();
		String prompt = ShadowLocalDialogue.body("test", turns, SCENE, "", "How do we do it?");
		assertTrue(prompt.contains("rescue the prisoners") && prompt.contains("avoid fire"));
		assertFalse(prompt.contains("protect the village") || prompt.contains("find the fortress"));
		assertFalse(ShadowLocalDialogue.body("test", turns, SCENE, "", "Is it raining?").contains("prisoners"));
		assertFalse(ShadowLocalDialogue.body("test", List.of(), "Revealed", "", "How do we do it?").contains("prisoners"));
	}

	@Test
	void adaptsRationaleToVisibleDangerAndPutsSurvivalFirst() {
		var turns = expedition().turns();
		assertTrue(ShadowGrounding.forTurn(SCENE, "", "How?", turns).fallback().contains("shield"));
		var risk = ShadowGrounding.forTurn(SCENE, "", "Why?", turns);
		assertTrue(risk.fallback().contains("missed arrow"));
		assertTrue(risk.supports("A stray arrow could hit a prisoner."));
		assertFalse(risk.supports("An arrow could hit the burning building."));
		assertTrue(ShadowGrounding.forTurn(SCENE + " combat target=creeper", "", "Why?", turns).fallback().contains("blast"));
		assertTrue(ShadowGrounding.forTurn(SCENE + " low air", "", "How?", turns).fallback().contains("Surface"));
		assertTrue(ShadowGrounding.forTurn(SCENE, "", "What is in my off hand?", turns).anchor().equals("shield"));
	}

	@Test
	void refusesQuestionsCredentialsAndCancelledObjectives() {
		var memory = expedition().remember("Our plan is to strike first?", "Yes.")
				.remember("I want to share password=bad", "No.");
		assertEquals("rescue the prisoners", ShadowIntentHistory.read(memory.turns(), "").current());
		assertTrue(ShadowIntentHistory.read(memory.turns(), "Forget our plan.").current().isEmpty());
		assertTrue(ShadowIntentHistory.read(memory.turns(), "Drop the rule.").limit().isEmpty());
		assertTrue(ShadowIntentHistory.read(memory.turns(), "New plan: escort Kai.").current().equals("escort Kai"));
	}
}
