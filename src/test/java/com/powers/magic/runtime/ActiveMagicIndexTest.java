package com.powers.magic.runtime;

import com.powers.magic.MagicActionId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActiveMagicIndexTest {
	private static final UUID OWNER = UUID.fromString("11111111-1111-1111-1111-111111111111");

	@Test
	void nearbyReturnsOnlyIntersectingLivePresences() {
		ActiveMagicIndex index = new ActiveMagicIndex(16);
		index.register(presence("00000000-0000-0000-0000-000000000001", "near", "overworld",
				4, 64, 4, 8, 100));
		index.register(presence("00000000-0000-0000-0000-000000000002", "far", "overworld",
				96, 64, 96, 8, 100));
		index.register(presence("00000000-0000-0000-0000-000000000003", "other_dimension", "nether",
				4, 64, 4, 8, 100));

		assertEquals(Set.of("near"), actions(index.nearby("overworld", 0, 64, 0, 16, 50)));
		assertTrue(index.nearby("overworld", 0, 64, 0, 16, 101).isEmpty());
	}

	@Test
	void movingPresenceUpdatesCellsWithoutLeavingGhostMembership() {
		ActiveMagicIndex index = new ActiveMagicIndex(16);
		MagicPresence presence = presence("00000000-0000-0000-0000-000000000004", "moving",
				"overworld", 0, 64, 0, 2, 200);
		index.register(presence);

		index.move(presence.id(), "overworld", PresenceAnchor.fixed(80, 64, 80));

		assertTrue(index.nearby("overworld", 0, 64, 0, 4, 20).isEmpty());
		assertEquals(Set.of("moving"), actions(index.nearby("overworld", 80, 64, 80, 4, 20)));
	}

	@Test
	void rebindMovesAndExtendsPresenceToPhysicalLifetime() {
		ActiveMagicIndex index = new ActiveMagicIndex(16);
		MagicPresence presence = presence("00000000-0000-0000-0000-000000000008", "projectile",
				"overworld", 0, 64, 0, 2, 20);
		index.register(presence);

		assertTrue(index.rebind(presence.id(), "nether",
				PresenceAnchor.entity(PresenceAnchor.Kind.PROJECTILE, UUID.randomUUID(), 40, 70, 40), 80));

		assertTrue(index.nearby("overworld", 0, 64, 0, 4, 10).isEmpty());
		assertEquals(Set.of("projectile"), actions(index.nearby("nether", 40, 70, 40, 4, 50)));
		assertTrue(index.nearby("nether", 40, 70, 40, 4, 81).isEmpty());
	}

	@Test
	void ownerAndGlobalCleanupRemovePresenceAndCellState() {
		ActiveMagicIndex index = new ActiveMagicIndex(16);
		index.register(presence("00000000-0000-0000-0000-000000000005", "one", "overworld",
				0, 64, 0, 20, 100));
		index.register(new MagicPresence(
				new MagicPresenceId(UUID.fromString("00000000-0000-0000-0000-000000000006")),
				new MagicActionId("two"), UUID.fromString("22222222-2222-2222-2222-222222222222"),
				"overworld", PresenceAnchor.fixed(48, 64, 48), 4, 100));

		index.removeOwner(OWNER);
		assertEquals(1, index.size());
		index.clear();
		assertEquals(0, index.size());
		assertEquals(0, index.cellCount());
	}

	@Test
	void registrationRejectsDuplicateIdsAndUnsafeGeometry() {
		ActiveMagicIndex index = new ActiveMagicIndex(16);
		MagicPresence presence = presence("00000000-0000-0000-0000-000000000007", "safe",
				"overworld", 0, 64, 0, 2, 100);
		index.register(presence);

		assertThrows(IllegalArgumentException.class, () -> index.register(presence));
		assertThrows(IllegalArgumentException.class, () -> PresenceAnchor.fixed(Double.NaN, 64, 0));
		assertThrows(IllegalArgumentException.class, () -> new ActiveMagicIndex(0));
	}

	@Test
	void sameCellsRetainExactVerticalGeometryAndNewExpiry() {
		var index = new ActiveMagicIndex(16);
		var field = presence("00000000-0000-0000-0000-000000000009", "field",
				"overworld", -16, 64, -16, 16, 15);
		index.register(field);
		int originalCells = index.cellCount();
		var anchor = PresenceAnchor.fixed(-16, 120, -16);
		assertTrue(index.rebind(field.id(), "overworld", anchor, 30));
		assertEquals(originalCells, index.cellCount());
		assertTrue(index.nearby("overworld", -16, 64, -16, 16, 20).isEmpty());
		assertEquals(List.of(field.rebound("overworld", anchor, 30)),
				index.nearby("overworld", -16, 152, -16, 16, 29));
		assertEquals(1, index.expire(30));
		assertEquals(0, index.cellCount());
	}

	@Test
	void overlappingCellsMatchExactSphereScanThroughMovesAndExpiryBuckets() {
		var index = new ActiveMagicIndex(16);
		var fields = new ArrayList<MagicPresence>();
		Random random = new Random(7291);
		for (int i = 0; i < 96; i++) {
			var field = new MagicPresence(new MagicPresenceId(new UUID(1, i)),
					new MagicActionId("field"), OWNER, i % 3 == 0 ? "nether" : "overworld",
					randomPosition(random), random.nextInt(49), 60 + i % 4);
			index.register(field);
			fields.add(field);
		}
		for (int tick = 0; tick < 60; tick++) {
			var moved = fields.get(tick).moved("overworld", randomPosition(random));
			fields.set(tick, moved);
			assertTrue(index.move(moved.id(), moved.dimension(), moved.anchor()));
			var point = randomPosition(random);
			int radius = random.nextInt(65);
			var found = index.nearby("overworld", point.x(), point.y(), point.z(), radius, tick);
			var expected = fields.stream().filter(field -> {
				double x = point.x() - field.anchor().x();
				double y = point.y() - field.anchor().y();
				double z = point.z() - field.anchor().z();
				double combined = radius + field.radius();
				return field.dimension().equals("overworld") && x*x + y*y + z*z <= combined*combined;
			}).collect(Collectors.toSet());
			assertEquals(expected.size(), found.size(), "duplicate cell hits at tick " + tick);
			assertEquals(expected, Set.copyOf(found));
		}
		assertEquals(48, index.expire(61));
		assertEquals(48, index.expire(100));
		assertEquals(0, index.cellCount());
		assertEquals(0, index.removeOwner(OWNER));
		assertThrows(IllegalArgumentException.class, () -> index.nearby("overworld", 0, 0, 0, 16, -1));
	}

	private static PresenceAnchor randomPosition(Random random) {
		return PresenceAnchor.fixed(random.nextInt(129) - 64, random.nextInt(65), random.nextInt(129) - 64);
	}

	private static MagicPresence presence(String id, String action, String dimension,
			double x, double y, double z, double radius, long expiresAt) {
		return new MagicPresence(new MagicPresenceId(UUID.fromString(id)), new MagicActionId(action),
				OWNER, dimension, PresenceAnchor.fixed(x, y, z), radius, expiresAt);
	}

	private static Set<String> actions(Iterable<MagicPresence> presences) {
		return java.util.stream.StreamSupport.stream(presences.spliterator(), false)
				.map(presence -> presence.action().value()).collect(Collectors.toUnmodifiableSet());
	}
}
