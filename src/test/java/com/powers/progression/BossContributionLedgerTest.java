package com.powers.progression;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossContributionLedgerTest {
	@Test
	void damageSupportAndControlResolveInStableOrderExactlyOnce() {
		BossContributionLedger ledger = new BossContributionLedger();
		UUID encounter = UUID.fromString("00000000-0000-0000-0000-000000000099");
		UUID damage = UUID.fromString("00000000-0000-0000-0000-000000000003");
		UUID support = UUID.fromString("00000000-0000-0000-0000-000000000001");
		UUID control = UUID.fromString("00000000-0000-0000-0000-000000000002");

		assertFalse(ledger.noteDamage(encounter, damage, 7.0, 100));
		assertTrue(ledger.noteDamage(encounter, damage, 1.0, 110));
		assertTrue(ledger.noteSupport(encounter, support, 6.0, 120));
		assertTrue(ledger.noteControl(encounter, control, 20, 130));

		assertEquals(List.of(support, control, damage),
				ledger.resolve(encounter, 200, player -> true));
		assertFalse(ledger.noteDamage(encounter, damage, 100.0, 201));
		assertEquals(List.of(), ledger.resolve(encounter, 201, player -> true));
	}

	@Test
	void inactiveStaleAndNoiseOnlyParticipantsNeverReceiveCredit() {
		BossContributionLedger ledger = new BossContributionLedger();
		UUID encounter = UUID.fromString("00000000-0000-0000-0000-000000000088");
		UUID active = UUID.fromString("00000000-0000-0000-0000-000000000001");
		UUID inactive = UUID.fromString("00000000-0000-0000-0000-000000000002");
		UUID stale = UUID.fromString("00000000-0000-0000-0000-000000000003");
		UUID noise = UUID.fromString("00000000-0000-0000-0000-000000000004");

		ledger.noteDamage(encounter, active, 8.0, 3_000);
		ledger.noteSupport(encounter, inactive, 6.0, 3_000);
		ledger.noteControl(encounter, stale, 20, 1_799);
		ledger.noteDamage(encounter, noise, 0.25, 3_000);

		assertEquals(List.of(active), ledger.resolve(encounter, 3_000,
				player -> !player.equals(inactive)));
		assertEquals(0, ledger.activeEncounters());
	}

	@Test
	void deterministicAwardListIsHardCapped() {
		BossContributionLedger ledger = new BossContributionLedger();
		UUID encounter = UUID.fromString("00000000-0000-0000-0000-000000000077");
		List<UUID> participants = IntStream.rangeClosed(1, 30)
				.mapToObj(index -> UUID.fromString(String.format(
						"00000000-0000-0000-0000-%012d", 31 - index)))
				.toList();
		participants.forEach(player -> ledger.noteDamage(encounter, player, 8.0, 100));

		List<UUID> expected = participants.stream().sorted()
				.limit(BossContributionRules.MAX_CONTRIBUTORS).toList();
		assertEquals(expected, ledger.resolve(encounter, 100, player -> true));
	}

	@Test
	void earlyChipDamageCannotLockOutALateRaidParty() {
		var ledger = new BossContributionLedger();
		UUID encounter = new UUID(1, 1);
		for (int i = 0; i < 600; i++) ledger.noteDamage(encounter, new UUID(0, i), 0.1, 90);
		UUID fighter = new UUID(1, 2);
		UUID healer = new UUID(1, 3);
		UUID controller = new UUID(1, 4);
		ledger.noteDamage(encounter, fighter, 4, 91);
		ledger.noteSupport(encounter, healer, 3, 91);
		ledger.noteControl(encounter, controller, 10, 91);
		assertTrue(ledger.noteDamage(encounter, fighter, 4, 92));
		assertTrue(ledger.noteSupport(encounter, healer, 3, 92));
		assertTrue(ledger.noteControl(encounter, controller, 10, 92));
		assertEquals(List.of(fighter, healer, controller), ledger.resolve(encounter, 93, id -> true));
	}

	@Test
	void activityAfterAnIdleMinuteStartsFreshInsteadOfRevivingBankedCredit() {
		var ledger = new BossContributionLedger();
		UUID encounter = new UUID(1, 1);
		UUID active = new UUID(1, 2);
		UUID stale = new UUID(1, 3);
		ledger.noteControl(encounter, active, 19, 22);
		ledger.noteControl(encounter, stale, 20, 21);
		assertTrue(ledger.noteControl(encounter, active, 1, 1_222));
		assertFalse(ledger.noteControl(encounter, stale, 1, 1_222));
		assertEquals(List.of(active), ledger.resolve(encounter, 1_222, id -> true));
	}

	@Test
	void meaningfulDamageHealingAndControlOutrankMinimumCreditInALargeRaid() {
		var ledger = new BossContributionLedger();
		UUID encounter = new UUID(1, 1);
		for (int i = 0; i < 300; i++) ledger.noteDamage(encounter, new UUID(0, i), 8, 120);
		UUID fighter = new UUID(1, 2);
		UUID healer = new UUID(1, 3);
		UUID controller = new UUID(1, 4);
		ledger.noteDamage(encounter, fighter, 16, 120);
		ledger.noteSupport(encounter, healer, 12, 120);
		ledger.noteControl(encounter, controller, 40, 120);
		var awarded = ledger.resolve(encounter, 120, id -> true);
		assertEquals(24, awarded.size());
		assertTrue(awarded.containsAll(List.of(fighter, healer, controller)));
	}

	@Test
	void supportRequiresActivityInsideTheInclusiveMinuteAndBelongsToThatBoss() {
		var ledger = new BossContributionLedger();
		UUID encounter = new UUID(1, 1);
		UUID player = new UUID(1, 2);
		ledger.noteDamage(encounter, player, 3, 73);
		assertTrue(ledger.hasRecentActivity(encounter, player, 1_273));
		assertFalse(ledger.hasRecentActivity(encounter, player, 1_274));
		assertFalse(ledger.hasRecentActivity(new UUID(1, 3), player, 73));
		assertFalse(ledger.noteDamage(encounter, player, 5, 1_274));
		assertTrue(ledger.noteDamage(encounter, player, 3, 1_275));
	}

	@Test
	void crowdedAndUntrackedFinishersCanOnlyTakeOneEligibleSeat() {
		var ledger = new BossContributionLedger();
		UUID finisher = new UUID(1, 5000);
		for (int round = 0; round < 3; round++) {
			UUID boss = new UUID(100, round);
			if (round == 0) ledger.noteDamage(boss, finisher, 8, 97);
			for (int i = 1; i <= 512; i++) ledger.noteDamage(boss, new UUID(0, i), 8, 98);
			boolean eligible = round != 2;
			var awarded = ledger.resolve(boss, 98, finisher, id -> eligible || !id.equals(finisher));
			assertEquals(24, awarded.size());
			assertEquals(24, awarded.stream().distinct().count());
			assertEquals(eligible, awarded.contains(finisher));
			assertTrue(ledger.resolve(boss, 99, finisher, id -> true).isEmpty());
		}
	}

	@Test
	void staleSeatsRecycleAndEvenAnEmptyResolutionRejectsLateCombatEvents() {
		var ledger = new BossContributionLedger();
		UUID encounter = new UUID(1, 1);
		UUID player = new UUID(1, 2);
		for (int i = 0; i < 512; i++) ledger.noteDamage(encounter, new UUID(0, i), 8, 60);
		assertTrue(ledger.noteDamage(encounter, player, 8, 1_261));
		assertEquals(List.of(player), ledger.resolve(encounter, 1_261, id -> true));
		UUID other = new UUID(1, 3);
		assertTrue(ledger.resolve(other, 200, id -> true).isEmpty());
		assertFalse(ledger.noteDamage(other, player, 8, 200));
		assertTrue(ledger.resolve(other, 201, player, id -> true).isEmpty());
	}

	@Test
	void concurrentFullRaidsResolveHalfAMillionEventsWithoutDuplicateAwards() {
		var ledger = new BossContributionLedger();
		var players = IntStream.range(0, 512).mapToObj(i -> new UUID(1, i)).toList();
		var raids = IntStream.range(0, 64).mapToObj(i -> new UUID(2, i)).toList();
		for (int tick = 0; tick < 16; tick++) {
			for (UUID raid : raids) {
				for (int i = 0; i < players.size(); i++) {
					UUID player = players.get(i);
					switch (i % 3) {
						case 0 -> ledger.noteDamage(raid, player, 1, tick);
						case 1 -> ledger.noteControl(raid, player, 2, tick);
						default -> ledger.noteSupport(raid, player, 0.5, tick);
					}
				}
			}
		}
		assertEquals(64, ledger.activeEncounters());
		for (UUID raid : raids) {
			UUID finisher = new UUID(3, raid.getLeastSignificantBits());
			var awarded = ledger.resolve(raid, 17, finisher, id -> true);
			assertEquals(24, awarded.size());
			assertEquals(24, awarded.stream().distinct().count());
			assertTrue(awarded.contains(finisher));
			assertTrue(ledger.resolve(raid, 18, finisher, id -> true).isEmpty());
		}
		assertEquals(0, ledger.activeEncounters());
	}
}
