package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.BitSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlackBasilicaTest {
	// One cell of padding on all six sides keeps flood-fill neighbours in bounds.
	private static final int EAST = 258;
	private static final int SOUTH = EAST * 387;
	private static final int[] FACES = {1, -1, EAST, -EAST, SOUTH, -SOUTH};

	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static int index(int x, int y, int z) {
		return (z + 225) * SOUTH + (x + 193) * EAST + y + 1;
	}

	@Test
	void theBasilicaHasNoFloatingIslandsAndThreeOpenRoutesToTheChoir() {
		BitSet solid = new BitSet(451 * SOUTH);
		var landscape = new RealmLandscape(RealmAtlas.DARK, 0, 0, (x, y, z, state) -> {
			if (y < 64 || y > 319) throw new AssertionError("Basilica left build height at " + y);
			solid.set(index(x - 8, y - 64, z - 756), !state.isAir());
		}, Blocks.SEA_LANTERN);
		for (int z = -224; z <= 224; z++) {
			for (int x = -192; x <= 192; x++) {
				solid.set(index(x, 0, z));
				BlackBasilica.paint(new CourtStone(landscape, 8 + x, 756 + z), x, z);
			}
		}
		assertTrue(solid.get(index(0, 252, 0)), "Crossing finial missing");
		for (int x = -192; x <= 192; x++) clearPassage(solid, x, 0, 0);
		for (int z = -224; z <= 127; z++) clearPassage(solid, 0, Math.clamp(z - 109, 0, 5), z);
		for (int sign : new int[] {-1, 1}) {
			for (int step = 0; step <= 23; step++) {
				clearPassage(solid, sign * 44, Math.min(step, 22), step - 131);
			}
		}

		int[] queue = new int[solid.cardinality()];
		int tail = 1;
		queue[0] = index(0, 0, 0);
		solid.clear(queue[0]);
		for (int i = 0; i < tail; i++) {
			for (int offset : FACES) {
				int neighbour = queue[i] + offset;
				if (solid.get(neighbour)) {
					solid.clear(neighbour);
					queue[tail++] = neighbour;
				}
			}
		}
		assertTrue(solid.isEmpty(), () -> {
			int first = solid.nextSetBit(0);
			return "Unanchored masonry near local " + (first % SOUTH / EAST - 193) + ", "
					+ (first % EAST - 1) + ", " + (first / SOUTH - 225);
		});
	}

	private static void clearPassage(BitSet solid, int x, int y, int z) {
		int id = index(x, y, z);
		assertTrue(solid.get(id), () -> "Missing step at " + x + ", " + y + ", " + z);
		for (int i = 1; i <= 3; i++)
			assertFalse(solid.get(id + i), () -> "Blocked path at " + x + ", " + y + ", " + z);
	}
}
