package com.powers.power.state;

import com.powers.magic.participant.MagicParticipant.Alignment;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicShieldManagerTest {
	@Test
	void shardVolleyPaysEveryHitButOnlySoundsTheFirstContactAndEachFracture() {
		var manager = new MagicShieldManager();
		var owner = UUID.randomUUID();
		manager.raise(owner, 500, 1000);
		int sounds = 0;
		for (int i = 0; i < 100; i++) {
			var impact = manager.absorb(owner, 5, 10);
			assertTrue(impact.blocked());
			assertEquals(5, impact.integritySpent());
			if (impact.audible()) sounds++;
			assertEquals(i == 99, impact.shattered());
		}
		assertEquals(4, sounds);
		assertFalse(manager.absorb(owner, 1, 10).audible());
		manager.raise(owner, 100, 1000);
		assertTrue(manager.absorb(owner, 1, 10).audible());
	}

	@Test
	void volleyCadenceIsPerOwnerAndSurvivesRepairs() {
		var manager = new MagicShieldManager();
		for (int p = 0; p < 4; p++) {
			var owner = UUID.randomUUID();
			manager.raise(owner, 100, 1000);
			assertTrue(manager.absorb(owner, 1, 0).audible());
			assertEquals(1, manager.mend(owner, 1, false, 1));
			assertFalse(manager.absorb(owner, 1, 2).audible());
			manager.raise(owner, 100, 1000);
			assertFalse(manager.absorb(owner, 1, 3).audible());
			assertTrue(manager.absorb(owner, 1, 4).audible());
		}
	}

	@Test
	void sharingRequiresAPlayerCompatibleTarget() {
		assertTrue(com.powers.power.abilities.ForcefieldRules.mayShare(true, false, 1.0));
		assertFalse(com.powers.power.abilities.ForcefieldRules.mayShare(false, false, 1.0));
		assertFalse(com.powers.power.abilities.ForcefieldRules.mayShare(true, true, 1.0));
	}
	@Test
	void shieldConsumesFiniteIntegrityAndCollapses() {
		MagicShieldManager manager = new MagicShieldManager();
		UUID owner = UUID.randomUUID();
		manager.raise(owner, 20.0f, 100);

		MagicShieldManager.Impact first = manager.absorb(owner, 7.0f, 10);
		MagicShieldManager.Impact second = manager.absorb(owner, 20.0f, 11);

		assertTrue(first.blocked());
		assertEquals(13.0f, first.integrity(), 0.001f);
		assertTrue(second.blocked());
		assertTrue(second.shattered());
		assertEquals(20.0F, second.blockedDamage());
		assertEquals(13.0F, second.integritySpent());
		assertFalse(manager.active(owner, 11));
	}

	@Test
	void expiredUnknownAndInvalidImpactsCannotCreateImmortality() {
		MagicShieldManager manager = new MagicShieldManager();
		UUID owner = UUID.randomUUID();
		manager.raise(owner, 4.0f, 5);

		assertFalse(manager.absorb(owner, Float.NaN, 1).blocked());
		assertFalse(manager.active(owner, 5));
		assertFalse(manager.absorb(owner, 1.0f, 6).blocked());
		assertFalse(manager.absorb(UUID.randomUUID(), 10.0f, 1).blocked());
	}

	@Test
	void sharedShieldCarriesTheCastersReflectionVariant() {
		MagicShieldManager manager = new MagicShieldManager();
		UUID protectedPlayer = UUID.randomUUID();
		manager.raise(protectedPlayer, 20.0F, Long.MAX_VALUE, true);

		MagicShieldManager.Impact impact = manager.absorb(protectedPlayer, 3.0F, 20);

		assertTrue(impact.blocked());
		assertTrue(impact.reflective());
	}

	@Test
	void activeOwnerSnapshotIsBoundedByActualShieldsAndDropsExpiredEntries() {
		MagicShieldManager manager = new MagicShieldManager();
		UUID live = UUID.randomUUID();
		UUID expired = UUID.randomUUID();
		manager.raise(live, 20.0F, 100);
		manager.raise(expired, 20.0F, 5);

		assertEquals(Set.of(live), manager.activeOwners(5));
	}

	@Test void sameOwnerRecastsRepairAndMergeWithoutReplacingOwnership() {
		MagicShieldManager manager = new MagicShieldManager();
		UUID protectedPlayer = UUID.randomUUID();
		UUID caster = UUID.randomUUID();
		manager.raise(protectedPlayer, caster, 20.0F, 100, false);
		manager.absorb(protectedPlayer, 12.0F, 1);
		manager.raise(protectedPlayer, caster, 10.0F, 120, true);
		var snapshot = manager.snapshot(protectedPlayer, 2).orElseThrow();
		assertEquals(caster, snapshot.sourceOwner());
		assertEquals(18.0F, snapshot.integrity());
		assertTrue(snapshot.reflective());
	}

	@Test void alignmentChangesOnlyIntegrityCostEvenOnBreakingHit() {
		for (boolean dark : new boolean[] {false, true}) {
			var shields = new MagicShieldManager();
			UUID owner = UUID.randomUUID();
			UUID caster = UUID.randomUUID();
			assertTrue(shields.raise(owner, caster, 40, Long.MAX_VALUE, false, dark));
			assertTrue(shields.active(owner, 999_999));
			Alignment same = dark ? Alignment.DARKNESS : Alignment.RADIANT;
			Alignment opposed = dark ? Alignment.RADIANT : Alignment.DARKNESS;
			var resisted = shields.absorb(owner, 8, 1_000_000, same);
			assertEquals(6, resisted.integritySpent());
			assertEquals(8, resisted.blockedDamage());
			assertEquals(dark, resisted.dark());
			assertEquals(10, shields.absorb(owner, 8, 1_000_001, opposed).integritySpent());
			assertEquals(8, shields.absorb(owner, 8, 1_000_002).integritySpent());
			var broken = shields.absorb(owner, Float.MAX_VALUE, 1_000_003, opposed);
			assertTrue(broken.shattered());
			assertEquals(16, broken.integritySpent());
			assertEquals(Float.MAX_VALUE, broken.blockedDamage());
			assertTrue(shields.isEmpty());
		}
	}

	@Test void giftedWardCannotBeHijackedOrRecolouredAndSurvivesCasterDismissal() {
		var shields = new MagicShieldManager();
		UUID owner = UUID.randomUUID();
		UUID caster = UUID.randomUUID();
		shields.raise(caster, caster, 40, Long.MAX_VALUE, false, true);
		shields.raise(owner, caster, 40, Long.MAX_VALUE, false, true);
		shields.absorb(owner, 20, 1);
		shields.remove(caster);
		assertFalse(shields.raise(owner, UUID.randomUUID(), 500, Long.MAX_VALUE, true, true));
		assertFalse(shields.raise(owner, caster, 500, Long.MAX_VALUE, true, false));
		var ward = shields.snapshot(owner, 2).orElseThrow();
		assertEquals(caster, ward.sourceOwner());
		assertEquals(20, ward.integrity());
		assertTrue(ward.dark());
		assertFalse(ward.reflective());
		shields.remove(owner);
		assertTrue(shields.isEmpty());
	}
}
