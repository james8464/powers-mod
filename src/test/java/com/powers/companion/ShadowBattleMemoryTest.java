package com.powers.companion;

import com.powers.companion.combat.ShadowPowerCatalogue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowBattleMemoryTest {
	@Test
	void weaponComparisonsUseTheVisibleRangeAndSkipUnrelatedLookups() {
		String question = "Would you pick a sword over a bow in the rain?";
		assertTrue(ShadowBattleMemory.weaponChoice(question, () -> -1).contains("open ground"));
		assertTrue(ShadowBattleMemory.weaponChoice(question, () -> 3).startsWith("Use the sword"));
		assertTrue(ShadowBattleMemory.weaponChoice(question, () -> 3.1).contains("open with the bow"));
		assertTrue(ShadowBattleMemory.weaponChoice("Crossbow or axe?", () -> 8).contains("8 blocks"));
		assertEquals("", ShadowBattleMemory.weaponChoice("Which bow is this?", () -> { throw new AssertionError(); }));
	}

	@Test
	void suppressionFollowupsUseOnlyTheLastExchange() {
		var earlier = new ShadowConversationMemory.Turn("explain amethyst", "It binds us.");
		var other = new ShadowConversationMemory.Turn("what about my sword", "Draw it.");
		String next = "Would it suppress lightning as well?";
		assertTrue(ShadowBattleMemory.amethystQuestion(next, java.util.List.of(earlier)).contains("lightning"));
		assertEquals("", ShadowBattleMemory.amethystQuestion(next, java.util.List.of(earlier, other)));
		assertTrue(ShadowBattleMemory.amethystQuestion("Does amethyst stop my forcefield?", java.util.List.of()).contains("holds"));
	}

	@Test
	void recallTracksDistinctActionsPerSessionAndExpires() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		com.powers.power.PowerRegistry.initialize();
		var battle = new ShadowBattleMemory();
		battle.cast(ShadowPowerCatalogue.find("forcefield"), 80);
		battle.cast(ShadowPowerCatalogue.find("fireball"), 93);
		battle.cast(ShadowPowerCatalogue.find("fireball"), 108);
		assertTrue(battle.recall(120).contains("forcefield with fireball"));
		assertEquals(new ShadowBattleMemory().recall(120), battle.recall(1310));
		assertEquals("plan", ShadowBattleMemory.topic("What should I use?"));
		assertEquals("recall", ShadowBattleMemory.topic("What did you just do?"));
		assertEquals("mark", ShadowBattleMemory.topic("Are they still alive?"));
		assertEquals("", ShadowBattleMemory.topic("what did you tell me about fireball?"));
	}
}
