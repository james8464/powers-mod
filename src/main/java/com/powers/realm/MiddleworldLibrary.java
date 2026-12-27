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
			"between_observatory", design(7, Blocks.LAPIS_BLOCK));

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
					: x == 0 || z == 0 ? Blocks.DARK_PRISMARINE : Blocks.CALCITE);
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
				blocks.put(new BlockPos(x, height + 1, z), diamond == 1 ? Blocks.STAINED_GLASS.cyan() : Blocks.SEA_LANTERN);
			}
		}
		// An octagonal ambulatory around the original reading well. All four
		// roads run beneath the galleries without steps or head-height fixtures.
		boolean archive = desk == Blocks.CHISELED_BOOKSHELF;
		boolean observatory = desk == Blocks.LAPIS_BLOCK;
		Block eave = archive ? Blocks.DARK_OAK_PLANKS : observatory ? Blocks.DEEPSLATE_TILES : Blocks.PRISMARINE_BRICKS;
		Block lens = archive ? Blocks.STAINED_GLASS.orange() : observatory ? Blocks.STAINED_GLASS.lightBlue()
				: Blocks.STAINED_GLASS.cyan();
		for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
			int a = Math.max(Math.abs(x), Math.abs(z)), b = Math.min(Math.abs(x), Math.abs(z));
			if (a + b > 12 || a < 4) continue;
			boolean edge = a == 8 || a + b == 12;
			blocks.put(new BlockPos(x, 0, z), edge ? Blocks.CHISELED_QUARTZ_BLOCK : b == 0 ? Blocks.DARK_PRISMARINE
					: b == 1 || a == 6 ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_DIORITE);
			if (a == 7 && (b == 2 || b == 4)) {
				for (int y = 1; y <= height + 2; y++) {
					blocks.put(new BlockPos(x, y, z), y == 1 || y == height ? Blocks.CHISELED_QUARTZ_BLOCK
							: y == height + 1 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_PILLAR);
				}
			} else if (edge && b >= 3) {
				blocks.put(new BlockPos(x, 1, z), Blocks.QUARTZ_BRICKS);
				for (int y = 2; y < height; y++) {
					blocks.put(new BlockPos(x, y, z), a == b ? Blocks.SEA_LANTERN : y == 2 && archive ? Blocks.BOOKSHELF : lens);
				}
			}
			if (a == 6 && b == 3) {
				blocks.put(new BlockPos(x, 1, z), archive ? Blocks.BOOKSHELF : desk);
				if (archive) blocks.put(new BlockPos(x, 2, z), Blocks.BOOKSHELF);
			}
			int roof = height + (8 - a) / 2;
			blocks.put(new BlockPos(x, roof, z), edge || b == 1 ? eave : b == 0 ? lens : Blocks.QUARTZ_BRICKS);
			if (a == 5 && b == 5) {
				int tip = archive ? 14 : observatory ? 12 : 10;
				for (int y = 1; y <= tip; y++) {
					blocks.put(new BlockPos(x, y, z), y == tip ? Blocks.END_ROD
							: y == tip - 1 ? Blocks.SEA_LANTERN : y % 4 == 0 ? eave : Blocks.QUARTZ_PILLAR);
				}
			}
			if (a == 4 && b == 4 && archive) blocks.put(new BlockPos(x, 1, z), Blocks.LECTERN);
		}
		// Separate roof profiles: a prismarine pagoda, an orrery and a lantern drum.
		for (int y = 0; y <= (observatory ? 10 : 6); y++) {
			int r = observatory ? (int) Math.round(Math.sqrt(25 - (y - 5) * (y - 5))) : 4 - y / 2;
			r = Math.max(1, r);
			for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
				if (Math.max(Math.abs(x), Math.abs(z)) != r) continue;
				boolean rib = x == 0 || z == 0;
				if (observatory && !rib && y != 5 && y != 0 && y != 10) continue;
				blocks.put(new BlockPos(x, height + 2 + y, z), rib ? Blocks.CHISELED_QUARTZ_BLOCK
						: y == 6 || y == 10 ? Blocks.SEA_LANTERN : archive && y % 2 == 1 ? lens : eave);
			}
		}
		return blocks.entrySet().stream().map(e -> new Tile(e.getKey(), e.getValue())).toList();
	}
}
