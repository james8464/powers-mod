package com.powers.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerLikeMobRulesTest {
	@Test
	void darknessCreaturesNeverRetaliateAgainstTheirOwnAffinity() {
		assertFalse(PlayerLikeMobRules.mayRetaliate(true, true));
		assertTrue(PlayerLikeMobRules.mayRetaliate(true, false));
		assertFalse(PlayerLikeMobRules.mayRetaliate(false, true));
	}
	@Test
	void darknessCreaturesIgnoreTheirOwnFaction() {
		assertTrue(PlayerLikeMobRules.mayTarget(true, false));
		assertFalse(PlayerLikeMobRules.mayTarget(true, true));
		assertFalse(PlayerLikeMobRules.mayTarget(false, false));
	}

	@Test
	void combatCadenceAlternatesReadablePlayerPowers() {
		assertEquals(PlayerLikeMobRules.Cast.LIGHTNING, PlayerLikeMobRules.castAt(0));
		assertEquals(PlayerLikeMobRules.Cast.FIREBALL, PlayerLikeMobRules.castAt(80));
		assertEquals(PlayerLikeMobRules.Cast.NONE, PlayerLikeMobRules.castAt(20));
	}

	@Test
	void guardiansReactToTheLiveBarrierAndLeadStrafingTargets() {
		var bolt = PlayerLikeMobRules.Cast.LIGHTNING;
		var ball = PlayerLikeMobRules.Cast.FIREBALL;
		assertEquals(ball, PlayerLikeMobRules.volley(bolt, true, false, 100));
		assertEquals(bolt, PlayerLikeMobRules.volley(bolt, true, true, 100));
		assertEquals(bolt, PlayerLikeMobRules.volley(ball, false, false, 16));
		var delta = new net.minecraft.world.phys.Vec3(12, 0, 0);
		var sideways = new net.minecraft.world.phys.Vec3(0, 0, .5);
		assertEquals(delta.add(0, 0, 3).normalize(), PlayerLikeMobRules.lead(delta, sideways));
		assertEquals(delta.normalize(), PlayerLikeMobRules.lead(delta, sideways.scale(10)));
	}
}
