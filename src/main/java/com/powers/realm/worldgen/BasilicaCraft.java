package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.CourtStone.repeat;

/** The carvers' patterns, shared by the three porches, choir and crossing. */
final class BasilicaCraft {
	static final Block STONE = Blocks.DEEPSLATE_BRICKS;
	static final Block BLACK = Blocks.POLISHED_BLACKSTONE_BRICKS;
	static final Block LEAD = Blocks.DEEPSLATE_TILES;
	static final Block FLUTE = Blocks.POLISHED_BASALT;
	static final Block DUSK = Blocks.CHISELED_POLISHED_BLACKSTONE;
	static final Block BONE = Blocks.POLISHED_TUFF;
	static final Block KNOT = Blocks.CHISELED_TUFF_BRICKS;
	static final Block VEIN = Blocks.GILDED_BLACKSTONE;
	static final Block LAMP = Blocks.PEARLESCENT_FROGLIGHT;
	static final Block GLASS = Blocks.STAINED_GLASS.gray();
	static final Block CLEAR = Blocks.STAINED_GLASS.lightGray();
	static final Block RUBY = Blocks.STAINED_GLASS.red();
	static final Block CHAIN = Blocks.IRON_CHAIN;
	static final Block SPIKE = Blocks.POLISHED_BLACKSTONE_WALL;
	static final Block TILE = Blocks.DEEPSLATE_TILE_STAIRS;
	static final Block RIM = Blocks.POLISHED_TUFF_STAIRS;
	static final Block TRIM = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;

	private BasilicaCraft() {}

	static void stair(CourtStone c, int y, Block stair, Direction rise, boolean inverted) {
		GraveStone.stair(c, y, stair, rise, inverted);
	}

	static void candles(CourtStone c, int y, int count) {
		c.state(y, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, count)
				.setValue(BlockStateProperties.LIT, true));
	}

	/** Two intersecting arcs with their centres on the spring line. */
	static int arch(int d, int width, int rise) {
		if (d >= width) return 0;
		double t = (double) d / width;
		return (int) Math.round(rise * Math.sqrt((1 - t) * (1 + t / 3)));
	}

	/** Broken courses and older exposed masonry collect below the ledges. */
	static void ashlar(CourtStone c, int lo, int hi, Block material) {
		// Dark mortar gives way to slate high above the same buttresses. Narrow
		// black reveals and lead roofs keep their own materials throughout.
		int seed = RealmLandscape.hash(c.x(), c.z());
		if (material == STONE) {
			GraveStone.wall(c, lo, hi, seed);
			return;
		}
		Block cracked = material == BLACK ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
				: Blocks.CRACKED_DEEPSLATE_TILES;
		for (int y = lo; y <= hi; y++) {
			c.set(y, ((seed + y * 71) & 31) == 0 ? cracked : material);
		}
	}

	static void finial(CourtStone c, int start, int length) {
		c.set(start, KNOT);
		c.set(start + 1, LAMP);
		c.set(start + 2, DUSK);
		c.shaft(start + 3, start + length - 2, SPIKE);
		c.shaft(start + length - 1, start + length, CHAIN);
	}

	/** A little octagonal lead roof on each corner of the big spires. */
	static void pinnacle(CourtStone c, int r, int base, int radius, int height) {
		if (r > radius) return;
		int tip = base + (radius - r) * height / radius;
		c.set(base, BONE);
		c.shaft(base + 1, tip + 1, r % 2 == 0 ? LEAD : BLACK);
		c.set(tip + 2, r == radius ? KNOT : DUSK);
		if (r == 0) finial(c, tip + 3, 8);
	}

	/** Four shafts bundled round a darker core with a corbelled head. */
	static void pier(CourtStone c, int dx, int dz, int floor, int spring) {
		int r = CourtStone.radius(dx, dz);
		if (r > 5) return;
		boolean rib = dx == 0 || dz == 0;
		int plinth = floor + 7 - r;
		c.shaft(floor + 1, plinth, r % 2 == 1 ? STONE : BLACK);
		c.set(plinth, rib ? KNOT : DUSK);
		if (r <= 3) {
			c.shaft(plinth + 1, spring, rib ? FLUTE : r == 3 ? Blocks.POLISHED_DEEPSLATE : BLACK);
			c.set(floor + 8, rib ? VEIN : DUSK);
			c.set(spring - 5, rib ? KNOT : DUSK);
		}
		int lip = spring - 6 + r;
		c.shaft(lip, spring, rib ? BONE : STONE);
		c.set(lip + 1, rib ? KNOT : DUSK);
		c.set(spring, BLACK);
		if (rib && r == 4) {
			c.set(plinth + 1, BONE);
			c.set(plinth + 2, LAMP);
			c.set(plinth + 3, DUSK);
			c.set(lip - 1, LAMP);
		}
	}

	/** Single tall light with a trefoil head, red border and a line of alternating lozenges. */
	static void lancet(CourtStone c, int offset, int width, int bottom, int spring, int layer) {
		int head = spring + arch(offset, width + 1, width * 2);
		c.set(bottom - 1, BONE);
		if (offset == width) {
			c.shaft(bottom, head, layer == 0 ? BLACK : FLUTE);
			c.set(bottom + 1, KNOT);
			c.set(spring, KNOT);
		} else {
			int eye = spring + width - 1;
			for (int y = bottom; y <= head; y++) {
				int d = offset + repeat(y - bottom - 3, 2 * width);
				int circle = CourtStone.radius(offset, y - eye);
				boolean lead = y > spring - 1 ? circle == width - 2 : d == width - 1;
				boolean lit = y > spring - 1 ? circle <= 1 : d <= 1 || d == 2 * width - 2;
				Block glass = offset == width - 1 || circle == width - 3 ? RUBY
						: d < width || y >= spring ? CLEAR : GLASS;
				if (lead && Math.abs(layer) <= 1) c.set(y, DUSK);
				else if (layer == 0) c.set(y, lit ? LAMP : glass);
				else if (Math.abs(layer) == 1) c.set(y, lit ? d == 0 ? RUBY : CLEAR : glass);
				else c.set(y, Blocks.AIR);
			}
		}
		c.shaft(head + 1, head + 2, layer == 0 ? BLACK : BONE);
		c.set(head + 3, KNOT);
	}

	static void shrine(CourtStone c, int r, int base) {
		if (r > 2) return;
		c.shaft(base + 1, base + 3 - r, BLACK);
		c.set(base + 4 - r, r == 2 ? DUSK : KNOT);
		if (r == 0) {
			c.shaft(base + 5, base + 9, FLUTE);
			c.set(base + 10, VEIN);
			c.shaft(base + 11, base + 12, LAMP);
			c.set(base + 13, DUSK);
			c.set(base + 14, SPIKE);
		}
		if (r == 1) candles(c, base + 4, 2 + Math.floorMod(c.x() + c.z(), 3));
	}
}
