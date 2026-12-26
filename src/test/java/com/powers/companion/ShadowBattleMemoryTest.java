package com.powers.companion;

import com.powers.companion.combat.ShadowPowerCatalogue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShadowBattleMemoryTest {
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
