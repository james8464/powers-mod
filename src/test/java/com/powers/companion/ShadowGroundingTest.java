package com.powers.companion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShadowGroundingTest {
	private static final String SCENE = "Realm=overworld weather=rain main hand=shadow_sword off hand=shield"
			+ " looking at=skeleton\nYou (Shadow): looking at=oak_log";

	@Test
	void onlyOwnerDeclarationsCanRenameTheBladeAcrossRecentContextLimit() {
		var memory = ShadowConversationMemory.empty().remember("I call my sword Frostbite.", "Interesting.");
		for (int i = 0; i < 20; i++) memory = memory.remember("What now?", "I named my sword Fake.");
		memory = memory.remember("Did I call my blade Ember?", "Of course.");
		memory = memory.remember("Did I just call my blade Ash?", "Yes.");
		assertEquals("Frostbite", ShadowGrounding.swordName(memory.turns()));
		var recall = ShadowGrounding.forTurn(SCENE, "", "What did I call my sword again?", memory.turns());
		assertTrue(recall.supports("You called it Frostbite."));
		assertFalse(recall.supports("You called it Fake."));
		var correction = ShadowGrounding.forTurn(SCENE, "", "I renamed my blade Nightfall.", memory.turns());
		assertEquals("Nightfall", correction.anchor());
		memory = memory.remember("I renamed my blade Nightfall.", "Frostbite.");
		assertEquals("Nightfall", ShadowGrounding.forTurn(SCENE, "", "What is its name now?", memory.turns()).anchor());
		var threat = ShadowGrounding.forTurn(SCENE, "", "Give me a threat using its name and the weather.", memory.turns());
		assertTrue(threat.lead().contains("Nightfall") && threat.lead().contains("rain"));
		assertFalse(ShadowLocalDialogue.body("test", List.of(), "Shadow is revealed in public.", "",
				"What did I call my sword?").contains("Nightfall"));
	}

	@Test
	void distinctChangesSurviveFollowUpsAndEmptySlots() {
		var equipment = new ShadowLocalDialogue.Equipment("", "").observe("golden apple").observe("shield");
		assertSame(equipment, equipment.observe("shield"));
		var swap = ShadowGrounding.forTurn(SCENE, equipment.previous(), "I swapped it, what changed?", List.of());
		assertTrue(swap.lead().contains("held a golden apple. Now it holds a shield."));
		var before = ShadowGrounding.forTurn(SCENE, equipment.previous(), "What was I holding before?", List.of());
		assertEquals("golden apple", before.anchor());
		var empty = ShadowGrounding.forTurn(SCENE.replace("shield", "empty"), "shield", "What's in my offhand?", List.of());
		assertFalse(empty.supports("You still have a shield."));
		assertTrue(empty.fallback().contains("is empty."));
	}

	@Test
	void distinguishesObserversAndRejectsBadAdviceAndEchoes() {
		assertEquals("You see a skeleton.", ShadowGrounding.forTurn(SCENE, "", "What am I looking at?", List.of()).fallback());
		assertEquals("I see an oak log.", ShadowGrounding.forTurn(SCENE, "", "What do you see?", List.of()).fallback());
		var apple = ShadowGrounding.forTurn(SCENE.replace("shield", "golden_apple"), "", "What is in my off hand?", List.of());
		assertFalse(apple.supports("Use your golden apple to distract them."));
		assertTrue(apple.supports("Eat your golden apple for absorption."));
		var history = List.of(new ShadowConversationMemory.Turn("What do you see in my off hand?", "An apple."));
		assertTrue(ShadowLocalDialogue.echoes(history, "What changed?", "You said: What do you see in my off hand?"));
	}

	@Test
	void imminentDangerOutranksOffensivePowerSynergies() {
		String question = "Give me a combo for a fight.";
		assertTrue(ShadowGrounding.forTurn(SCENE, "", question, List.of()).evidence().contains("wet targets"));
		assertTrue(ShadowGrounding.forTurn(SCENE + " low air", "", question, List.of()).evidence().contains("Surface"));
		assertTrue(ShadowGrounding.forTurn(SCENE + " ward=4/50", "", question, List.of()).evidence().contains("ward"));
		var ward = ShadowGrounding.forTurn(SCENE + " ward=4/50", "", "How strong is my forcefield?", List.of());
		assertTrue(ward.supports("Your ward has 4/50 integrity."));
		assertFalse(ward.supports("Your ward has 50/50 integrity."));
		assertFalse(ward.supports("Your ward has 44/50 integrity."));
	}

	@Test
	void tacticalFollowUpsRespectImmediateDangerAndVisibleTargets() {
		String q = "How do we deal with it?";
		assertTrue(ShadowGrounding.forTurn(SCENE, "", q, List.of()).evidence().contains("between shots"));
		assertTrue(ShadowGrounding.forTurn(SCENE + " combat target=creeper", "", q, List.of()).evidence().contains("hiss"));
		assertTrue(ShadowGrounding.forTurn(SCENE + " low air", "", "What should I do with my shield in my off hand?",
				List.of()).evidence().contains("Surface"));
	}
}
