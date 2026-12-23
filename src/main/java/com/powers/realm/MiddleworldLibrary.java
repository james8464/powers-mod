package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A clear central well keeps the Archivist's spawn column open in all three libraries. */
final class MiddleworldLibrary {
	record Tile(BlockPos offset, Block material) {}

	private static final Map<String, List<Tile>> PLANS = Map.of(
			"between_archive", design(5, Blocks.CHISELED_BOOKSHELF),
			"between_scriptorium", design(4, Blocks.LECTERN),
			"between_observatory", design(7, Blocks.AMETHYST_BLOCK));

	private MiddleworldLibrary() {}

	static List<Tile> plan(String id) {
		return PLANS.getOrDefault(id, List.of());
	}

	private static List<Tile> design(int height, Block desk) {
		Map<BlockPos, Block> blocks = new LinkedHashMap<>();
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
			int radius = Math.max(Math.abs(x), Math.abs(z));
			int diamond = Math.abs(x) + Math.abs(z);
			if (diamond > 6) continue;
			blocks.put(new BlockPos(x, 0, z), radius == 4 ? Blocks.SMOOTH_QUARTZ
					: x == 0 || z == 0 ? Blocks.AMETHYST_BLOCK : Blocks.CALCITE);
			if (radius == 3 && Math.min(Math.abs(x), Math.abs(z)) == 2) {
				for (int y = 1; y < height; y++) {
					blocks.put(new BlockPos(x, y, z), y == height - 1 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_PILLAR);
				}
			}
			if (Math.abs(x) == 2 && Math.abs(z) == 2) {
				blocks.put(new BlockPos(x, 1, z), Blocks.CHISELED_BOOKSHELF);
				blocks.put(new BlockPos(x, 2, z), desk);
				if (desk == Blocks.CHISELED_BOOKSHELF) blocks.put(new BlockPos(x, 3, z), Blocks.BOOKSHELF);
			}
			if (radius == 3) {
				blocks.put(new BlockPos(x, height, z), diamond == 3 ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ);
			} else if (radius == 2) {
				blocks.put(new BlockPos(x, height + 1, z), Blocks.GLASS);
			} else if (radius == 1) {
				blocks.put(new BlockPos(x, height + 1, z), diamond == 1 ? Blocks.AMETHYST_BLOCK : Blocks.SEA_LANTERN);
			}
		}
		if (desk == Blocks.AMETHYST_BLOCK) {
			// Meridian arch over the open centre of the observatory.
			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y < (Math.abs(x) == 3 ? 3 : 1); y++) {
					int rise = Math.abs(x) == 3 ? 1 + y : 5 - Math.abs(x);
					if (x != 0) blocks.put(new BlockPos(x, height + rise, 0), Blocks.QUARTZ_PILLAR);
				}
			}
		}
		return blocks.entrySet().stream().map(e -> new Tile(e.getKey(), e.getValue())).toList();
	}
}
