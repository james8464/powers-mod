package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.BasilicaCraft.BLACK;
import static com.powers.realm.worldgen.BasilicaCraft.BONE;
import static com.powers.realm.worldgen.BasilicaCraft.CHAIN;
import static com.powers.realm.worldgen.BasilicaCraft.DUSK;
import static com.powers.realm.worldgen.BasilicaCraft.FLUTE;
import static com.powers.realm.worldgen.BasilicaCraft.GLASS;
import static com.powers.realm.worldgen.BasilicaCraft.KNOT;
import static com.powers.realm.worldgen.BasilicaCraft.LAMP;
import static com.powers.realm.worldgen.BasilicaCraft.LEAD;
import static com.powers.realm.worldgen.BasilicaCraft.RIM;
import static com.powers.realm.worldgen.BasilicaCraft.RUBY;
import static com.powers.realm.worldgen.BasilicaCraft.SPIKE;
import static com.powers.realm.worldgen.BasilicaCraft.STONE;
import static com.powers.realm.worldgen.BasilicaCraft.TILE;
import static com.powers.realm.worldgen.BasilicaCraft.TRIM;
import static com.powers.realm.worldgen.BasilicaCraft.VEIN;
import static com.powers.realm.worldgen.BasilicaCraft.arch;
import static com.powers.realm.worldgen.BasilicaCraft.ashlar;
import static com.powers.realm.worldgen.BasilicaCraft.candles;
import static com.powers.realm.worldgen.BasilicaCraft.finial;
import static com.powers.realm.worldgen.BasilicaCraft.lancet;
import static com.powers.realm.worldgen.BasilicaCraft.pier;
import static com.powers.realm.worldgen.BasilicaCraft.pinnacle;
import static com.powers.realm.worldgen.BasilicaCraft.shrine;
import static com.powers.realm.worldgen.BasilicaCraft.stair;
import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;

/**
 * The seat of the Hollow Court. A square crossing joins a four-bay nave,
 * two three-bay transepts and a choir with an ambulatory behind the organ.
 * Each invocation builds just the current column, including the vault overhead.
 */
final class BlackBasilica {
	private BlackBasilica() {}

	static void paint(CourtStone c, int x, int z) {
		int u = Math.abs(x), v = Math.abs(z);
		boolean longitudinal = v >= u;
		int d = Math.min(u, v), along = Math.max(u, v);
		int end = longitudinal && z < 0 ? 160 : 128;
		int bay = repeat(along, 32);
		boolean choir = longitudinal && z > 0;
		boolean north = longitudinal && z < 0;
		Direction inward = longitudinal ? Direction.SOUTH : x < 0 ? Direction.EAST : Direction.WEST;
		Direction ridge = longitudinal ? x < 0 ? Direction.EAST : Direction.WEST
				: z < 0 ? Direction.SOUTH : Direction.NORTH;

		if (along <= end && d <= 56 || !choir && d <= 10) floor(c, d, along);
		if (along < 32) {
			BasilicaCrown.crossing(c, u, v);
			pier(c, u - 30, v - 30, 0, 26);
			if (radius(u - 30, v - 30) <= 3) c.shaft(27, 85, u == 30 || v == 30 ? FLUTE : STONE);
			if (radius(u - 21, v - 21) < 3) shrine(c, radius(u - 21, v - 21), 0);
			return;
		}
		if (choir && along >= end) {
			BasilicaChoir.apse(c, x, z - end);
			return;
		}

		if (along < end - 3 || choir) {
			if (d <= 32) nave(c, d, bay, ridge);
			if (d >= 32 && d <= 56) aisle(c, d, along, bay, ridge, north);
			if (d >= 32 && d <= 81 && along >= 57 && (along <= end - 24 || choir)) {
				buttress(c, d, bay, ridge);
			}
			if (d < 27 && along >= 47 && along <= end - 24) {
				if (choir) BasilicaChoir.stalls(c, d, z, ridge);
				else pews(c, d, along, inward);
			}
			if (d == 37 && bay <= 4) banner(c, bay);
			if (choir) BasilicaChoir.dais(c, d, z);
		}
		if (!choir) {
			int depth = along - end;
			if (depth >= -3 && depth <= 16 && d < 34) BasilicaCrown.porch(c, d, depth, inward, north);
			if (Math.abs(d - 51) <= 19 && depth >= -19 && depth <= 21) {
				BasilicaCrown.belfry(c, d - 51, depth, north, inward);
			}
			if (depth > 21 && d <= 79) forecourt(c, d, depth);
		}
		if (d >= 86) BasilicaChoir.cloister(c, u, z);
	}

	private static void floor(CourtStone c, int d, int along) {
		int r = radius(d, along);
		if (r <= 22) {
			int point = Math.min(d, along - d);
			int blade = Math.max(point * 3, r - 9 + point * 2);
			Block stone = switch (r) {
				case 0, 5, 19 -> LAMP;
				case 1, 4 -> RUBY;
				case 6, 18, 20 -> DUSK;
				case 22 -> KNOT;
				default -> blade < 9 ? point == 0 ? BONE : FLUTE : BLACK;
			};
			c.set(0, stone);
			return;
		}
		int mark = d + repeat(along, 10);
		if (d <= 8) {
			c.set(0, switch (d) {
				case 8 -> BLACK;
				case 7 -> along % 10 == 0 ? LAMP : KNOT;
				case 6 -> DUSK;
				default -> mark == 4 ? Blocks.WOOL.black()
						: mark == 0 ? DUSK : Blocks.WOOL.red();
			});
		} else {
			int weave = Math.abs(repeat(d, 8) - repeat(along, 8));
			c.set(0, weave == 0 ? DUSK : weave == 4 ? BONE : d % 8 == 0 ? BLACK : LEAD);
		}
	}

	private static void nave(CourtStone c, int d, int bay, Direction ridge) {
		// A steep lead roof above a separate, lower intersecting rib vault.
		int top = 130 - d;
		c.shaft(top - 3, top - 1, bay <= 1 ? BLACK : LEAD);
		stair(c, top, bay == 0 ? RIM : TILE, ridge, false);
		if (d == 0) {
			c.set(top, BLACK);
			c.set(top + 1, DUSK);
			if (bay == 0) finial(c, top + 2, 12);
			else if (bay % 4 == 0) c.set(top + 2, SPIKE);
		}
		if (d >= 29) {
			clerestory(c, d, bay, top);
			pier(c, d - 30, bay, 0, 26);
		}
		if (d < 29) {
			int high = Math.max(65 + arch(d, 30, 40), 65 + arch(16 - bay, 16, 34));
			int rib = Math.min(bay, Math.abs(d - (16 - bay) * 2));
			c.shaft(high, high + 2, rib <= 1 ? DUSK : STONE);
			if (rib < 3) {
				c.set(high - 1, rib == 0 ? KNOT : BLACK);
				if (rib == 0) c.set(high - 2, BONE);
			}
			if (d <= 4 && Math.abs(bay - 16) <= 4) boss(c, d, 16 - bay, high);
			if (d >= 25) pier(c, d - 30, bay, 0, 26);
		}
		if (d == 28 || d == 32) {
			if (bay < 2) {
				c.shaft(26, 78, bay == 0 ? FLUTE : BLACK);
				c.set(43, KNOT);
				c.set(64, BONE);
			}
			if (d == 28) {
				stair(c, 45, TRIM, ridge.getOpposite(), true);
				c.set(46, DUSK);
				stair(c, 47, RIM, ridge.getOpposite(), false);
			}
		}
		if (d == 26 && bay == 0) {
			c.shaft(16, 25, CHAIN);
			c.set(15, DUSK);
			c.set(14, LAMP);
			c.set(13, SPIKE);
		}
	}

	private static void clerestory(CourtStone c, int d, int bay, int top) {
		int opening = 24 + arch(16 - bay, 14, 19);
		ashlar(c, bay < 3 ? 1 : opening, top - 2, d == 30 ? BLACK : STONE);
		c.set(opening, KNOT);
		c.set(opening + 1, BONE);
		c.set(46, BLACK);
		c.set(48, KNOT);
		c.set(56, DUSK);
		c.set(95, BONE);
		int small = repeat(bay, 6);
		if (bay > 3 && small < 2) {
			c.shaft(49, 53 - small, d == 30 && small == 0 ? LAMP : GLASS);
			c.set(54 - small, BLACK);
		}
		int window = Math.abs(9 - bay);
		if (window <= 6) lancet(c, window, 6, 59, 77, d - 30);
		if (bay == 16) c.shaft(58, 90, FLUTE);
	}

	private static void boss(CourtStone c, int d, int offset, int high) {
		int r = radius(d, offset);
		if (r > 4) return;
		c.shaft(high - 7 + r, high - 1, BLACK);
		c.set(high - 8 + r, r == 3 ? VEIN : KNOT);
		if (r == 0) c.shaft(63, high - 8, CHAIN);
		c.shaft(58, 60, r == 4 ? BONE : BLACK);
		if (r == 0 || r == 4 && (offset == 0 || d == 0)) {
			c.shaft(54, 57, LAMP);
			c.set(53, DUSK);
			c.set(52, SPIKE);
		}
		if (r == 0) c.shaft(61, 62, CHAIN);
	}

	private static void aisle(CourtStone c, int d, int along, int bay, Direction ridge, boolean north) {
		int roof = 55 - (d - 32) / 2;
		c.shaft(roof - 2, roof - 1, bay <= 1 ? DUSK : LEAD);
		c.set(roof, (d & 1) == 0 ? LEAD : Blocks.DEEPSLATE_TILE_SLAB);
		if (d >= 54) {
			ashlar(c, 1, roof - 2, STONE);
			c.set(4, DUSK);
			c.set(22, BONE);
			c.set(39, KNOT);
			int side = Math.abs(8 - bay);
			if (side <= 5) {
				lancet(c, side, 5, 6, 12, d - 55);
				lancet(c, side, 5, 25, 31, d - 55);
			}
			if (bay < 2 || bay == 16) c.shaft(1, roof, FLUTE);
			return;
		}
		if (bay <= 1 && d > 32) {
			int high = 30 + arch(Math.abs(d - 43), 12, 10);
			c.shaft(high, roof - 2, BLACK);
			c.set(high, BONE);
			if (d < 36 || d >= 52) c.shaft(22, high, FLUTE);
		}
		if (d >= 34) {
			// Two stairs up from the entrance to the continuous choir gallery.
			int step = 131 - along;
			if (north && d >= 41 && d <= 46 && step >= 1 && step <= 22) {
				c.shaft(Math.max(1, step - 3), step - 1, BLACK);
				stair(c, step, d == 41 || d == 46 ? RIM : TILE, Direction.SOUTH, false);
			} else {
				c.shaft(20, 21, BLACK);
				c.set(22, d == 34 || d == 53 ? BONE : LEAD);
			}
			if (d == 34) {
				stair(c, 19, TRIM, ridge.getOpposite(), true);
				c.set(23, DUSK);
				c.set(24, bay % 3 == 0 ? KNOT : Blocks.POLISHED_BLACKSTONE_SLAB);
				if (bay == 9) candles(c, 25, 3);
			}
			if (d == 51 && bay == 12) {
				c.shaft(13, 19, CHAIN);
				c.set(12, LAMP);
				c.set(11, RUBY);
			}
			if (d >= 49 && bay >= 3 && bay < 10) {
				c.shaft(1, 2, d >= 51 ? BLACK : STONE);
				c.set(3, d == 49 ? Blocks.DEEPSLATE_TILE_SLAB : DUSK);
				if (d == 50 && (bay == 3 || bay == 9)) candles(c, 4, 4);
			}
		}
	}

	/** Paired external arches carry the upper nave wall out onto a crowned pier. */
	static void buttress(CourtStone c, int d, int bay, Direction inward) {
		if (bay > 6) return;
		int pillar = radius(d - 75, bay);
		if (pillar <= 6) {
			int shoulder = 62 - pillar * 2;
			ashlar(c, 1, shoulder, bay == 0 || d == 75 ? BLACK : STONE);
			c.set(9 - pillar, BONE);
			c.set(33 - pillar, DUSK);
			c.set(45, KNOT);
			pinnacle(c, pillar, shoulder + 1, 6, 27);
		}
		if (d < 33 || d > 74 || bay > 2) return;
		int delta = d - 33;
		int top = 93 - delta;
		int arc = Math.min(top - 3, 48 + arch(delta, 41, 37));
		c.shaft(arc, top - 1, bay == 2 ? BLACK : STONE);
		stair(c, top, bay == 0 ? RIM : TILE, inward, false);
		if (bay == 2) {
			c.set(arc - 1, BONE);
			if (delta % 6 == 0) c.set(top + 1, SPIKE);
		}
		if (d >= 57) {
			int lower = 29 + arch(Math.abs(65 - d), 9, 12);
			c.shaft(lower, 45, bay == 0 ? STONE : BLACK);
			c.set(lower, BONE);
			c.set(46, Blocks.POLISHED_BLACKSTONE_SLAB);
			if (d == 57 && bay == 0) finial(c, 47, 13);
		}
	}

	private static void pews(CourtStone c, int d, int along, Direction inward) {
		if (d < 10 || d > 23 || repeat(along, 32) < 4) return;
		int row = (along % 32) % 6;
		if (row == 0) {
			stair(c, 1, Blocks.DARK_OAK_STAIRS, inward.getOpposite(), false);
			if (d == 10 || d == 23) {
				c.set(1, Blocks.DARK_OAK_LOG);
				c.set(2, Blocks.DARK_OAK_SLAB);
			}
		}
		if (row == 1) {
			c.set(1, Blocks.DARK_OAK_PLANKS);
			c.set(2, d == 10 || d == 23 ? DUSK : Blocks.DARK_OAK_SLAB);
			if (d == 10) candles(c, 3, 2);
		}
	}

	private static void banner(CourtStone c, int bay) {
		c.shaft(27, 36, bay == 4 ? Blocks.WOOL.black() : Blocks.WOOL.red());
		c.shaft(24 + Math.min(bay, 4 - bay), 26, Blocks.WOOL.black());
		for (int y = 27; y < 36; y++) {
			if (Math.abs(y - 31) + bay == 3) c.set(y, Blocks.WOOL.lightGray());
		}
		c.set(37, FLUTE);
		if (bay == 4) c.shaft(38, 52, CHAIN);
	}

	private static void forecourt(CourtStone c, int d, int depth) {
		int r = radius(d - 20, repeat(depth - 28, 14));
		if (r <= 2 && depth <= 59) shrine(c, r, 0);
		if (d >= 31 && d <= 67 && depth >= 28 && depth <= 54) {
			int frame = Math.min(Math.min(d - 31, 67 - d), Math.min(depth - 28, 54 - depth));
			if (frame == 0) c.set(1, Blocks.DEEPSLATE_TILE_SLAB);
			else if (frame < 3) c.set(0, DUSK);
			else {
				c.set(0, Blocks.OBSIDIAN);
				int ring = radius(d - 49, depth - 41);
				if (ring == 7) c.set(0, BONE);
				if (ring == 5) c.set(0, GLASS);
				if (ring < 4) {
					c.shaft(1, 9 - ring * 2, BLACK);
					pinnacle(c, ring, 10 - ring * 2, 3, 15);
				}
			}
		}
	}
}
