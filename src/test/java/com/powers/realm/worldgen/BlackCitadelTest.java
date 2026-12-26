package com.powers.realm.worldgen;

import com.powers.realm.RealmKind;
import com.powers.realm.RealmLayout;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlackCitadelTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test
	void bridgesAndEastWestProcessionStayOpenThroughEveryGate() {
		for (int x = -1320; x <= 1336; x++) {
			clear(x, 468);
			if (Math.abs(x - 8) > 192) clear(x, 756);
		}
		for (int sign : new int[]{-1, 1}) {
			for (int z = 8; z <= 1032; z++) {
				clear(8 + sign * 233, z);
				if (z < 360) continue;
				clear(8 + sign * 512, z);
				clear(8 + sign * 864, z);
				clear(8 + sign * 1152, z);
			}
		}
		assertTrue(Math.hypot(1328, 1024) < RealmLayout.tetherRadius(RealmKind.DARK));
	}

	@Test
	void twoStaircasesAscendEachCurtainAndMeetItsWalk() {
		for (int sign : new int[]{-1, 1}) {
			int x = 8 + sign * 302;
			for (int rise = 1; rise <= 32; rise++) {
				assertEquals(Direction.NORTH, column(x, 459 - rise)[64 + rise].getValue(StairBlock.FACING));
				assertEquals(Direction.SOUTH, column(x, 933 + rise)[64 + rise].getValue(StairBlock.FACING));
			}
			assertEquals(SlabType.TOP, column(x, 426)[95].getValue(SlabBlock.TYPE));
			for (int z = 396; z <= 426; z++) {
				var a = column(x, z);
				assertNotNull(a[96]);
				for (int y = 97; y <= 99; y++) assertTrue(a[y] == null || a[y].isAir());
			}
		}
	}

	@Test
	void archiveAndCharnelCourtHaveRealEntrancesAndAccessibleFurnishings() {
		for (int z = 512; z <= 720; z++) clear(376, z);
		assertTrue(column(410, 612)[67].is(Blocks.BOOKSHELF));
		assertTrue(column(410, 612)[83].is(Blocks.BOOKSHELF));
		for (int i = 1; i <= 16; i++) {
			var steps = column(403, 587 + i);
			assertEquals(Direction.SOUTH, steps[64 + i].getValue(StairBlock.FACING));
			assertTrue(steps[65 + i] == null);
		}
		for (int z = 512; z < 602; z++) clear(1016, z);
		assertTrue(column(1016, 612)[82].is(Blocks.OBSIDIAN));
	}

	private static void clear(int x, int z) {
		var a = column(x, z);
		assertNotNull(a[64]);
		for (int y = 65; y <= 67; y++) {
			if (a[y] != null && !a[y].isAir()) throw new AssertionError("Blocked at " + x + ", " + y + ", " + z);
		}
	}

	private static BlockState[] column(int x, int z) {
		var states = new BlockState[320];
		var land = new RealmLandscape(RealmAtlas.DARK, x, z, (a, y, b, state) -> {
			assertEquals(a, x);
			assertEquals(b, z);
			states[y] = state;
		}, Blocks.SEA_LANTERN);
		assertTrue(BlackCitadel.place(land, x, z));
		return states;
	}
}
