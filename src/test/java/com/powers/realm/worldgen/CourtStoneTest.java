package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourtStoneTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void solarArcadeIsUnbrokenAndInsideTheTether() {
		var land = new RealmLandscape(RealmAtlas.LIGHT, 0, 0, (x, y, z, state) -> {
			assertTrue(y >= -64 && y < 320);
		}, Blocks.SEA_LANTERN);
		for (int i = 0; i < 8192; i++) {
			double angle = Math.TAU * i / 8192;
			int x = 8 + (int) Math.round(1032 * Math.cos(angle));
			int z = 8 + (int) Math.round(1032 * Math.sin(angle));
			assertTrue(CourtStone.place(land, x, z));
			assertTrue(Math.hypot(x - 8, z - 8) < com.powers.realm.RealmLayout.TETHER_RADIUS);
		}
		assertEquals(305, height(RealmAtlas.LIGHT, 8, -304));
	}

	@Test
	void northWalkLeadsToAnOpenJournalUnderSevenWindows() {
		var materials = new HashSet<Block>();
		for (int z = -42; z >= -108; z--) {
			var column = column(RealmAtlas.BETWEEN, 8, z);
			assertTrue(column[64] != null);
			for (int y = 65; y < 68; y++) assertTrue(column[y] == null || column[y] == Blocks.AIR, "Blocked at " + z);
		}
		assertEquals(Blocks.LODESTONE, column(RealmAtlas.BETWEEN, 8, -108)[64]);
		for (int i = 1; i <= 7; i++) {
			double angle = Math.PI / 4 * i;
			int x = 8 + (int) Math.round(23 * Math.sin(angle));
			int z = -108 + (int) Math.round(23 * Math.cos(angle));
			for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
				materials.add(column(RealmAtlas.BETWEEN, x + dx, z + dz)[77]);
			}
		}
		assertTrue(materials.containsAll(Set.of(Blocks.STAINED_GLASS.red(), Blocks.STAINED_GLASS.orange(),
				Blocks.STAINED_GLASS.yellow(), Blocks.STAINED_GLASS.lime(), Blocks.STAINED_GLASS.lightBlue(),
				Blocks.STAINED_GLASS.blue(), Blocks.STAINED_GLASS.magenta())));
	}

	@Test
	void abbeyHasAStainedRoseAndSpireOnBothSidesOfTheStreet() {
		for (int sign : new int[]{-1, 1}) {
			int x = 8 + sign * 56;
			assertEquals(228, height(RealmAtlas.DARK, x, 142));
			assertEquals(Blocks.STAINED_GLASS.red(), column(RealmAtlas.DARK, x, 115)[126]);
		}
	}

	private static int height(RealmAtlas realm, int x, int z) {
		var a = column(realm, x, z);
		for (int i = 319; i >= 0; i--) if (a[i] != null) return i;
		return -1;
	}

	private static Block[] column(RealmAtlas realm, int x, int z) {
		Block[] result = new Block[320];
		new RealmLandscape(realm, x - 8, z - 8, (a, y, b, state) -> {
			if (a == x && b == z && y >= 0) result[y] = state.getBlock();
		}, Blocks.SEA_LANTERN).paint();
		return result;
	}
}
