package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.BasilicaCraft.BLACK;
import static com.powers.realm.worldgen.BasilicaCraft.BONE;
import static com.powers.realm.worldgen.BasilicaCraft.CHAIN;
import static com.powers.realm.worldgen.BasilicaCraft.DUSK;
import static com.powers.realm.worldgen.BasilicaCraft.FLUTE;
import static com.powers.realm.worldgen.BasilicaCraft.KNOT;
import static com.powers.realm.worldgen.BasilicaCraft.LAMP;
import static com.powers.realm.worldgen.BasilicaCraft.LEAD;
import static com.powers.realm.worldgen.BasilicaCraft.RIM;
import static com.powers.realm.worldgen.BasilicaCraft.RUBY;
import static com.powers.realm.worldgen.BasilicaCraft.STONE;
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

/** Choir stalls, the stone organ, radiating chevet and four adjoining memorial courts. */
final class BasilicaChoir {
	private BasilicaChoir() {}

	static void stalls(CourtStone c, int d, int z, Direction inward) {
		if (z < 56 || z > 97 || d < 11) return;
		int post = repeat(z - 56, 8);
		c.set(1, d == 11 ? Blocks.DARK_OAK_SLAB : Blocks.DARK_OAK_PLANKS);
		if (d >= 15) c.set(2, d == 15 ? Blocks.DARK_OAK_SLAB : Blocks.DARK_OAK_PLANKS);
		if (d == 13 || d == 17) {
			stair(c, d == 13 ? 2 : 3, Blocks.DARK_OAK_STAIRS, inward.getOpposite(), false);
		}
		if (d < 18) return;
		if (post == 0 && d == 18) {
			c.shaft(3, 10, Blocks.STRIPPED_DARK_OAK_LOG);
			c.set(6, VEIN);
		}
		if (d == 23) {
			c.shaft(3, 11, post == 0 ? Blocks.DARK_OAK_LOG : Blocks.BOOKSHELF);
			c.set(8, Blocks.DARK_OAK_PLANKS);
		}
		if (d > 23) return;
		int hood = 11 + arch(4 - post, 4, 5);
		c.shaft(hood, hood + 3, post == 0 ? BLACK : Blocks.DARK_OAK_PLANKS);
		if (d == 18) c.set(hood, post == 4 ? VEIN : DUSK);
		if (post == 4 && d == 21) {
			c.shaft(10, hood - 1, CHAIN);
			c.set(9, LAMP);
			c.set(8, RUBY);
		}
	}

	static void apse(CourtStone c, int x, int tail) {
		int d = Math.abs(x), r = radius(d, tail);
		if (r > 82) {
			if (d >= 86) cloister(c, d, tail + 128);
			return;
		}
		double turn = Math.atan2(tail, d);
		double sector = Math.abs(Math.IEEEremainder(turn, Math.PI / 4));
		int bay = (int) Math.round(30 * sector);
		if (r <= 56) {
			c.set(0, r % 9 == 0 ? BONE : bay == 0 || r % 9 == 1 ? DUSK : LEAD);
			if (r < 29) {
				int high = 65 + arch(r, 30, 40);
				c.shaft(high, high + 2, bay == 0 ? KNOT : STONE);
				if (bay == 0) c.set(high - 1, BONE);
				c.shaft(127 - r, 129 - r, LEAD);
				c.set(130 - r, bay == 0 ? BLACK : Blocks.DEEPSLATE_TILE_SLAB);
				organ(c, d, tail, r);
			} else if (r <= 32) {
				int head = 24 + arch(12 - bay, 10, 20);
				ashlar(c, bay < 3 ? 1 : head, 130 - r, STONE);
				c.set(head, KNOT);
				c.set(48, BONE);
				if (bay > 1) lancet(c, Math.abs(7 - bay), 5, 59, 79, r - 30);
				if (bay < 2) c.shaft(26, 88, FLUTE);
			} else {
				int roof = 55 - (r - 32) / 2;
				c.shaft(roof - 2, roof, LEAD);
				c.shaft(20, 21, BLACK);
				c.set(22, STONE);
				if (r == 34) c.shaft(22, 24, DUSK);
				if (r >= 54) {
					ashlar(c, 1, roof - 2, BLACK);
					c.set(22, KNOT);
					int window = (int) Math.round(Math.abs(54 * sector - 11));
					if (window < 8) lancet(c, window, 7, 6, 21, r - 55);
				}
			}
			if (bay < 6) pier(c, r - 30, bay, 0, 26);
		}
		int width = (int) Math.round(r * sector);
		if (r > 32 && width <= 6) BlackBasilica.buttress(c, r, width, tail > d ? Direction.NORTH
				: x < 0 ? Direction.EAST : Direction.WEST);
		if (tail > 0 && r == 55 && width == 13) finial(c, 44, 13);
	}

	/** Pipes curve around the back of the sanctuary. Each group has its own descending pitch. */
	private static void organ(CourtStone c, int d, int tail, int r) {
		if (r >= 21 && r <= 24) {
			int bundle = repeat(d, 8);
			int tip = 56 - d / 2 + bundle * 3;
			c.shaft(1, 13, bundle == 0 ? FLUTE : Blocks.DARK_OAK_LOG);
			c.set(3, BONE);
			c.set(11, DUSK);
			if (r == 21) {
				c.set(14, KNOT);
				if (d % 2 == 0) {
					c.shaft(15, tip - 3, FLUTE);
					c.set(17, BLACK);
					c.set(27, VEIN);
					c.set(tip - 2, BONE);
					c.set(tip - 1, LAMP);
				}
			} else {
				c.shaft(14, tip, r == 22 ? BLACK : Blocks.STRIPPED_DARK_OAK_LOG);
				c.set(tip, DUSK);
				if (bundle == 0 && r == 23) finial(c, tip + 1, 9);
			}
		}
		if (tail <= 13 && d <= 15) {
			int h = Math.min(5, Math.min(16 - d, 14 - tail));
			c.shaft(1, h - 1, BLACK);
			c.set(h, h == 5 ? LEAD : BONE);
			if (d <= 7 && tail >= 3 && tail <= 6) {
				c.shaft(6, 8, tail == 3 && d % 3 == 0 ? KNOT : FLUTE);
				c.set(9, VEIN);
				c.set(10, BONE);
				if (d == 6 && tail == 4) candles(c, 11, 4);
			}
			if (tail == 10 && d <= 5) {
				int peak = 25 - 2 * d;
				c.shaft(6, peak, d % 2 == 0 ? BLACK : FLUTE);
				c.set(peak + 1, KNOT);
				if (d == 0) finial(c, peak + 2, 11);
			}
			if (tail == 9 && d <= 5) {
				c.shaft(6, 12, d == 5 ? KNOT : DUSK);
				c.shaft(13, 23 - d * 2, d == 0 ? LAMP : RUBY);
			}
		}
	}

	static void dais(CourtStone c, int d, int z) {
		if (d > 15 || z < 110) return;
		int h = Math.min(5, Math.min(16 - d, z - 109));
		c.shaft(1, h - 1, BLACK);
		if (z <= 114 && z - 109 <= 16 - d) stair(c, h, RIM, Direction.SOUTH, false);
		else c.set(h, h < 5 ? BONE : d == 5 ? KNOT : d < 5 ? Blocks.WOOL.red() : LEAD);
		if (h == 5 && d >= 7) shrine(c, radius(d - 9, z - 121), h);
	}

	/** The northern courts remember the dead. The two southern walks house the library. */
	static void cloister(CourtStone c, int d, int z) {
		int v = Math.abs(z);
		if (v < 86 || v > 198 || d > 174) return;
		int u = Math.abs(d - 130);
		int w = Math.abs(v - 142);
		int wall = Math.max(u - 40, w - 52);
		if (wall > 3) return;
		int bay = u - 40 > w - 52 ? repeat(w - 4, 16) : repeat(u - 8, 16);
		if (wall >= -13) {
			int top = 25 - Math.abs(wall + 5);
			c.shaft(top - 2, top, LEAD);
			if (wall == -5) c.set(top + 1, DUSK);
			if (wall <= -11 || wall >= -1 && wall <= 1) {
				int start = 10 + arch(8 - bay, 7, 7);
				ashlar(c, bay <= 1 ? 1 : start, top - 1, BLACK);
				c.set(start, BONE);
				if (bay == 0) {
					c.shaft(1, start - 1, FLUTE);
					c.set(4, KNOT);
					c.set(8, LAMP);
				}
			}
			if (wall == -5 && bay == 0) {
				c.shaft(15, top - 3, CHAIN);
				c.set(14, LAMP);
				c.set(13, DUSK);
			}
			if (wall == -3 && bay == 8) shrine(c, 0, 0);
			if (z > 0 && (wall == -9 || wall == -2) && bay < 5) {
				c.shaft(1, 8, bay == 4 ? Blocks.DARK_OAK_LOG : Blocks.BOOKSHELF);
				c.set(9, Blocks.DARK_OAK_SLAB);
			}
			int corner = radius(u - 40, w - 52);
			if (corner <= 3) {
				ashlar(c, 1, 27, STONE);
				pinnacle(c, corner, 28, 3, 18);
			}
			return;
		}
		int r = radius(u, w);
		if (r < 14) {
			c.set(0, r == 13 ? KNOT : r == 12 ? BONE : Blocks.OBSIDIAN);
			if (r <= 6) {
				int stem = 36 - 4 * r;
				ashlar(c, 1, stem, u == 0 || w == 0 ? FLUTE : BLACK);
				c.set(8, KNOT);
				c.set(stem, LAMP);
				pinnacle(c, r, stem + 1, 6, 19);
			}
		} else if (u >= 5 && repeat(u, 8) <= 1 && repeat(w, 10) <= 2) {
			c.set(1, z < 0 ? BLACK : Blocks.DARK_OAK_PLANKS);
			if (w % 10 == 2) {
				c.set(2, z < 0 ? KNOT : Blocks.BOOKSHELF);
				if (u % 8 == 0) candles(c, 3, 3);
			}
		}
	}
}
