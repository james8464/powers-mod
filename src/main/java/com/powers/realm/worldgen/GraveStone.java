package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Courses, corbels and connected metalwork shared by the southern city. */
final class GraveStone {
	static final Block BRICK = Blocks.POLISHED_BLACKSTONE_BRICKS;
	static final Block DARK = Blocks.DEEPSLATE_TILES;
	static final Block RIB = Blocks.POLISHED_BASALT;
	static final Block INK = Blocks.OBSIDIAN;
	static final Block MASK = Blocks.CHISELED_POLISHED_BLACKSTONE;
	static final Block SEAL = Blocks.CHISELED_DEEPSLATE;
	static final Block ASH = Blocks.TUFF_BRICKS;
	static final Block EMBER = Blocks.RED_NETHER_BRICKS;
	static final Block COLD = Blocks.PEARLESCENT_FROGLIGHT;
	static final Block HEAT = Blocks.SHROOMLIGHT;
	static final Block BLOOD = Blocks.STAINED_GLASS.red();
	static final Block GLASS = Blocks.STAINED_GLASS.gray();
	static final Block STEP = Blocks.DEEPSLATE_TILE_STAIRS;
	static final Block CAP = Blocks.POLISHED_BLACKSTONE_SLAB;

	private GraveStone() {}

	static Block masonry(int seed, int y) {
		return ((seed ^ y) & 15) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : BRICK;
	}

	/** Basalt damp course, black brick, charcoal and silver-grey. Boundaries
	 * follow the bed of stone across neighbouring columns instead of speckling each block. */
	static void wall(CourtStone c, int bottom, int top, int seed) {
		int seam = (int)Math.round(RealmLandscape.noise(c.x(), c.z(), 9) * 5);
		for (int y = bottom; y <= top; y++) {
			int height = y + seam + ((seed >>> (y & 15)) & 1);
			boolean cracked = ((seed ^ y * 17) & 31) == 0;
			Block stone;
			if (height <= 3) stone = Blocks.SMOOTH_BASALT;
			else if (height <= 15) stone = cracked ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : BRICK;
			else if (height <= 27) stone = cracked ? Blocks.CRACKED_DEEPSLATE_TILES : DARK;
			else if (height <= 69) stone = cracked ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
			else stone = height > 95 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
			c.set(y, stone);
		}
	}

	static void stair(CourtStone c, int y, Block type, Direction face, boolean top) {
		c.state(y, type.defaultBlockState().setValue(StairBlock.FACING, face)
				.setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM));
	}

	static void slab(CourtStone c, int y, Block type, boolean top) {
		c.state(y, type.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM));
	}

	static void grate(CourtStone c, int lo, int hi, boolean alongX) {
		var bars = Blocks.IRON_BARS.defaultBlockState()
				.setValue(alongX ? BlockStateProperties.WEST : BlockStateProperties.NORTH, true)
				.setValue(alongX ? BlockStateProperties.EAST : BlockStateProperties.SOUTH, true);
		for (int y = lo; y <= hi; y++) c.state(y, bars);
	}

	static void pendant(CourtStone c, int ceiling, int length) {
		int base = ceiling - length;
		c.shaft(base + 1, ceiling - 1, Blocks.IRON_CHAIN);
		c.state(base, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
	}

	static void column(CourtStone c, int r, int width, int base, int height) {
		if (r > width + 2) return;
		int top = base + height;
		c.set(base, MASK);
		c.set(top, MASK);
		if (r <= width + 1) {
			c.set(base + 1, DARK);
			c.set(top - 1, DARK);
			c.set(base + 2, SEAL);
			c.set(top - 2, SEAL);
		}
		if (r <= width) {
			c.shaft(base + 3, top - 3, r == width ? RIB : BRICK);
			for (int y = base + 8; y < top - 4; y += 12) {
				c.set(y, MASK);
				c.set(y + 1, INK);
			}
		}
	}

	static void spire(CourtStone c, int radius, int width, int base, int rise) {
		if (radius > width) return;
		int run = width - radius;
		int prev = Math.max(0, run - 1);
		int high = base + rise * run * (width + run) / (2 * width * width);
		int low = base + rise * prev * (width + prev) / (2 * width * width);
		c.shaft(low, high, radius % 3 == 1 ? RIB : DARK);
		c.set(high, radius % 4 == 0 ? SEAL : MASK);
		if (radius == 0) {
			c.shaft(high + 1, high + 6, Blocks.POLISHED_BLACKSTONE_WALL);
			c.set(high + 7, COLD);
			c.shaft(high + 8, high + 11, Blocks.IRON_CHAIN);
		}
	}
}
