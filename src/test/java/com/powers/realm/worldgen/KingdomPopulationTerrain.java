package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Run the actual Middleworld painter once per occupied chunk. Keep just the three
 * blocks under and around each resident, including any decorations placed last. */
public final class KingdomPopulationTerrain {
	private KingdomPopulationTerrain() {}

	/** Capture the actual sill, door and lintel after the houses and yards have been placed. */
	public static BlockState[] doorway(BlockPos door) {
		return doorways(door,door).get(door);
	}

	/** Capture several adjacent columns at the same height with just one chunk paint. */
	public static Map<BlockPos,BlockState[]> doorways(BlockPos from,BlockPos to) {
		assertTrue(from.getX()>>4 == to.getX()>>4 && from.getZ()>>4 == to.getZ()>>4 && from.getY()==to.getY());
		var rows = new HashMap<BlockPos,BlockState[]>();
		for (var p : BlockPos.betweenClosed(from,to)) {
			var states = new BlockState[4];
			Arrays.fill(states, Blocks.AIR.defaultBlockState());
			rows.put(p.immutable(),states);
		}
		new RealmLandscape(RealmAtlas.BETWEEN, from.getX() & ~15, from.getZ() & ~15,
				StoneFinish.dress(RealmAtlas.BETWEEN, (x, y, z, state) -> {
					int i = y - from.getY() + 1;
					if (i<0 || i>=4 || x<from.getX() || x>to.getX() || z<from.getZ() || z>to.getZ()) return;
					rows.get(new BlockPos(x,from.getY(),z))[i] = state;
				}), Blocks.SEA_LANTERN).paint();
		return rows;
	}

	public static void check(Map<BlockPos, String> addresses) {
		var chunks = new HashMap<BlockPos, List<BlockPos>>();
		for (var pos : addresses.keySet()) {
			var origin = new BlockPos(pos.getX() & ~15, 0, pos.getZ() & ~15);
			chunks.computeIfAbsent(origin, ignored -> new ArrayList<>()).add(pos);
		}
		int[] at = new int[256];
		var cells = new BlockState[256 * 3];
		var failures = new ArrayList<String>();
		for (var entry : chunks.entrySet()) {
			var origin = entry.getKey();
			Arrays.fill(at, Integer.MIN_VALUE);
			Arrays.fill(cells, Blocks.AIR.defaultBlockState());
			for (var pos : entry.getValue()) {
				int column = index(pos.getX(), pos.getZ());
				assertTrue(at[column] == Integer.MIN_VALUE, "Overlapping addresses at " + pos);
				at[column] = pos.getY() - 1;
			}
			new RealmLandscape(RealmAtlas.BETWEEN, origin.getX(), origin.getZ(), (x, y, z, state) -> {
				int column = index(x, z);
				if (at[column] == Integer.MIN_VALUE) return;
				int dy = y - at[column];
				if (dy >= 0 && dy < 3) cells[column * 3 + dy] = state;
			}, Blocks.SEA_LANTERN).paint();
			for (var pos : entry.getValue()) {
				int i = index(pos.getX(), pos.getZ()) * 3;
				if (!cells[i].isSolidRender() || !cells[i + 1].isAir() || !cells[i + 2].isAir()) {
					failures.add(addresses.get(pos) + " at " + pos + " on " + cells[i]
							+ " with " + cells[i + 1] + " and " + cells[i + 2] + " above");
				}
			}
		}
		assertTrue(failures.isEmpty(), () -> failures.size() + " unsafe addresses\n" + String.join("\n", failures));
	}

	private static int index(int x, int z) { return (x & 15) * 16 + (z & 15); }
}
