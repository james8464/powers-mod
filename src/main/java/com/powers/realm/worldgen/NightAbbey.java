package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;

/** Two mirrored abbeys flank the Hollow Court. Their broken rose windows stare down the crossing. */
final class NightAbbey {
	private static final Block ASH = Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block DARK = Blocks.DEEPSLATE_TILES;
	private static final Block TRACE = Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block ICE = Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block INK = Blocks.OBSIDIAN;
	private static final Block PANE = Blocks.STAINED_GLASS.gray();

	private NightAbbey() {}

	static boolean place(RealmLandscape land, int x, int z, int u, int v) {
		// The lit entrance district is left open so each memory remains independently buildable.
		if (v >= 49 && v <= 156 && u <= 198) {
			var c = new CourtStone(land, x, z);
			int side = Math.abs(v - 102);
			int aisle = u - 56;
			int bay = repeat(aisle, 24);
			int grid = repeat(aisle, 8) + repeat(side, 8);
			c.foundation(side <= 3 || u < 5 ? grid == 0 ? TRACE : INK
					: grid == 4 ? ASH : grid == 1 ? Blocks.POLISHED_BASALT : DARK);
			if (aisle >= -9 && aisle <= 132) {
				int tower = Math.min(radius(aisle, side - 32), radius(aisle - 120, side - 32));
				if (side <= 22 && aisle >= -9 && aisle <= -3) portico(c, side, -aisle);
				if (tower <= 8) steeple(c, tower, aisle < 60 ? 114 : 81, side, aisle);
				else if (side <= 23 && (Math.abs(aisle) <= 2 || Math.abs(aisle - 120) <= 2)) {
					facade(c, side, Math.min(Math.abs(aisle), Math.abs(aisle - 120)));
				}
				else if (aisle > 2 && aisle < 118) {
					nave(c, side, bay, aisle);
					if (side >= 46) buttress(c, side, bay);
					if (side <= 16 && aisle >= 95) altar(c, side, aisle - 105);
				}
				else if (side == 6 && aisle <= 0) c.shaft(1,3,TRACE);
			} else if (u > 5 && u < 47 && side >= 9 && v >= 56) {
				int post = radius(u - 21, side - 31);
				if (post <= 5) steeple(c, post, 51, side, u);
				else graves(c, u, side);
			}
			return true;
		}
		// Hooked buttresses enclosing the eastern and western roads.
		if (u < 49 || u > 268 || Math.abs(v) > 45) return false;
		var c = new CourtStone(land, x, z);
		int side = Math.abs(v), bay = repeat(u - 63, 34);
		c.foundation(side <= 4 ? RealmAvenues.paving(land.p, u, side)
				: side == 7 || side == 27 ? INK : DARK);
		int pillar = radius(side - 18, bay);
		if (pillar <= 4) steeple(c, pillar, 41 + (u / 34 % 2) * 10, side, u);
		else if (bay <= 2 && side < 18) {
			int height = 39 - side - side * side / 38;
			c.shaft(height, height + 4, bay == 0 ? TRACE : ASH);
			if (bay == 0 && side == 0) {
				c.shaft(23, height - 1, Blocks.IRON_CHAIN);
				c.set(22, ICE);
				c.set(21, Blocks.POLISHED_BLACKSTONE_WALL);
			}
		}
		if (side >= 29 && side <= 32) {
			int eave = 33 - (17 - bay) * (17 - bay) / 15;
			c.shaft(bay <= 2 ? 1 : eave, 39, ASH);
			c.set(38, TRACE);
			if (bay == 0) c.shaft(40, 49, Blocks.POLISHED_BLACKSTONE_WALL);
		}
		return true;
	}

	/** Paired tomb gardens, interrupted by the path to the bell towers. */
	private static void graves(CourtStone c, int u, int side) {
		int row = repeat(u - 12, 10);
		int slab = Math.floorMod(side - 9, 7);
		if (side == 9 || side == 49 || u == 6 || u == 46) {
			if (Math.abs(u - 21) <= 2 || Math.abs(side - 31) <= 2) return;
			boolean post = (side == 9 || side == 49) ? (u - 6) % 8 == 0 : (side - 9) % 8 == 0;
			c.set(1, post ? TRACE : DARK);
			if (post) {
				c.set(2, Blocks.POLISHED_BLACKSTONE_WALL);
				c.set(3, Blocks.SOUL_LANTERN);
			} else GraveStone.grate(c, 2, 2, side == 9 || side == 49);
		} else if (row <= 1 && slab >= 2 && slab <= 5 && side < 48 && Math.abs(side - 31) > 3) {
			int age = RealmLandscape.hash(c.x() / 3, c.z() / 4);
			c.set(1, GraveStone.masonry(age, slab));
			if (slab == 5) {
				c.set(2, row == 0 ? Blocks.CHISELED_DEEPSLATE : ASH);
				c.set(3, row == 0 ? TRACE : Blocks.POLISHED_BLACKSTONE_SLAB);
				if (row == 0 && (age & 3) == 0) c.set(4, Blocks.SOUL_LANTERN);
			} else c.set(2, row == 0 ? Blocks.POLISHED_TUFF_SLAB : Blocks.DEEPSLATE_BRICK_SLAB);
		}
	}

	private static void steeple(CourtStone c, int r, int h, int side, int axis) {
		int width = h < 70 ? 4 : 8;
		boolean flute = (side % 4 == 0 || axis % 4 == 0);
		int roof = h - 3 * r;
		c.shaft(1, 4, TRACE);
		if (r >= width - 2 || r <= 1) {
			if (flute) c.shaft(5, roof, INK);
			else GraveStone.wall(c, 5, roof, RealmLandscape.hash(c.x(), c.z()));
			for (int y = 10; y < roof; y += 19) {
				c.set(y, TRACE);
				c.set(y + 1, DARK);
				if (!flute && y + 9 < roof) c.shaft(y + 4, y + 9, r == width - 2 ? ICE : PANE);
			}
		}
		c.shaft(roof, h + 39 - r * 7, flute ? INK : DARK);
		c.set(h + 39 - r * 7, TRACE);
		if (r == 0) {
			c.shaft(h + 40, h + 49, Blocks.POLISHED_BLACKSTONE_WALL);
			c.set(h + 50, ICE);
		}
	}

	// Recessed lancets, a scalloped archivolt and suspended lamps frame the eye.
	private static void portico(CourtStone c, int side, int out) {
		int span = 9 + (out - 3);
		if (side <= span) {
			int y = 32 + out - side - side * side / 12;
			if (out % 2 == 1) {
				c.shaft(y, y + 1, out == 7 ? Blocks.POLISHED_BASALT : TRACE);
				if (side == 0) c.set(y - 1, ICE);
				if (side == span) c.shaft(1, y, INK);
			} else c.set(y, DARK);
		}
		int rib = Math.abs(side - 18);
		if (rib <= 2) {
			int h = 61 - rib * 6 - (out - 3) * 3;
			c.shaft(1, h, rib == 1 ? DARK : Blocks.POLISHED_BASALT);
			for (int band = 4; band < h; band += 11) c.set(band, TRACE);
			if (rib == 0 && out == 9) {
				c.shaft(10, 25, Blocks.STAINED_GLASS.red());
				c.set(26, ICE);
				c.shaft(h + 1, h + 8, Blocks.POLISHED_BLACKSTONE_WALL);
			}
		}
		if (out == 3 && side <= 21) {
			for (int y = 34; y < 77; y++) {
				if (radius(side, y - 55) == 20) c.set(y, Blocks.POLISHED_BASALT);
			}
		}
		if (side == 8 && out == 5) {
			c.shaft(10, 25, Blocks.IRON_CHAIN);
			c.set(9, TRACE);
			c.set(8, ICE);
			c.set(7, Blocks.POLISHED_BLACKSTONE_WALL);
		}
	}

	private static void facade(CourtStone c, int side, int depth) {
		int height = 94 - side;
		int base = side <= 10 ? 32 - side - side * side / 10 : 1;
		int seed = RealmLandscape.hash(c.x(), c.z());
		GraveStone.wall(c, base, 34, seed);
		GraveStone.wall(c, 76, height, seed);
		if (side <= 10) c.shaft(base, base + 2, depth == 1 ? Blocks.POLISHED_TUFF : TRACE);
		if (side > 11 && side < 19) {
			int arch = 29 - 2 * Math.abs(side - 15);
			c.set(5, Blocks.CHISELED_DEEPSLATE);
			c.set(6, Blocks.POLISHED_TUFF);
			if (side >= 13 && side <= 17) {
				if (depth == 0) c.shaft(7, arch, side == 15 ? ICE : Blocks.STAINED_GLASS.red());
				else if (depth == 1) GraveStone.grate(c, 7, arch, false);
				else c.shaft(7, arch, Blocks.AIR);
				c.shaft(arch + 1, arch + 2, TRACE);
			}
		}
		for (int y = 35; y <= 75; y++) {
			int d = radius(side, y - 55);
			if (d >= 20) {
				c.set(y, d == 20 ? Blocks.POLISHED_BASALT : GraveStone.masonry(seed, y));
				continue;
			}
			// Recess the glass two blocks behind a stone frame and eight openwork petals.
			double angle = Math.atan2(side, y - 55);
			double web = Math.abs(Math.sin(angle * 4));
			boolean petal = Math.abs(d - 6 - 10 * web) < .8;
			boolean spoke = Math.abs(Math.sin(angle * 8)) < .16;
			if (d == 19 || d == 6 || d == 2) c.set(y, depth == 1 ? TRACE : Blocks.POLISHED_TUFF);
			else if (d == 0) c.set(y, depth == 2 ? Blocks.STAINED_GLASS.red() : ICE);
			else if (depth == 0) c.set(y, d == 18 || d == 5 ? ICE : d < 6 ? Blocks.STAINED_GLASS.orange()
					: d < 13 ? Blocks.STAINED_GLASS.red() : PANE);
			else if (petal || depth == 1 && spoke) c.set(y, petal ? Blocks.CHISELED_DEEPSLATE : INK);
		}
		c.set(height, INK);
		c.set(height + 1, TRACE);
		if (side % 4 == 0) c.shaft(height + 2, height + 9, Blocks.POLISHED_BLACKSTONE_WALL);
	}

	private static void buttress(CourtStone c, int d, int bay) {
		if (bay > 3) return;
		int r = radius(bay, d - 49);
		if (r < 4) {
			c.shaft(1, 8, TRACE);
			c.shaft(9, 46 - r * 4, bay == 1 ? INK : DARK);
			c.set(14, TRACE);
			c.set(27, TRACE);
			c.set(47 - r * 4, ICE);
			if (r == 0) c.shaft(48, 56, Blocks.POLISHED_BLACKSTONE_WALL);
		}
		if (d < 49 && bay == 0) c.shaft(22, 36, INK);
	}

	private static void altar(CourtStone c, int d, int x) {
		int r = radius(x, d);
		if (r <= 9) {
			c.shaft(1, 1 + (9 - r) / 3, r == 8 ? TRACE : ASH);
			if (Math.abs(x) <= 2 && d <= 4) {
				c.shaft(3, 5, INK);
				c.set(6, d % 2 == 0 ? TRACE : DARK);
			}
		}
		if (x >= 4 && x <= 8 && d >= 5 && d <= 14) {
			int pipe = 44 - d * 2 + (d % 3) * 4;
			c.shaft(1, pipe, x == 4 ? d % 2 == 0 ? Blocks.POLISHED_BASALT : INK : DARK);
			c.set(pipe + 1, TRACE);
			if (d % 2 == 0) c.set(pipe + 2, ICE);
			c.set(9, TRACE);
		}
		if (r <= 7) {
			if (r == 0) c.shaft(34, 90, Blocks.IRON_CHAIN);
			int bottom = 20 + (7 - r) * 2;
			c.set(bottom, TRACE);
			c.set(bottom + 1, ICE);
			if (r == 7 && (x == 0 || d == 0)) c.shaft(bottom - 6, bottom - 1, Blocks.IRON_CHAIN);
			if (r == 0) {
				c.shaft(18, 33, Blocks.IRON_CHAIN);
				c.set(17, Blocks.STAINED_GLASS.red());
			}
		}
	}

	private static void nave(CourtStone c, int d, int bay, int along) {
		if (d <= 23) {
			int top = 93 - d;
			Direction uphill = c.z() > 110 ? Direction.NORTH : Direction.SOUTH;
			c.shaft(top - 2, top, bay <= 1 ? TRACE : DARK);
			if (d > 0 && bay > 1) GraveStone.stair(c, top, GraveStone.STEP, uphill, false);
			if (d == 0) {
				c.set(top + 1, INK);
				if (bay <= 2) c.shaft(top + 2, top + 16 - bay * 6, TRACE);
				if (bay == 0) c.set(top + 17, ICE);
			}
			if (bay > 4 && d >= 6 && d <= 15) {
				int window = radius(bay - 12, d - 10);
				if (window <= 4) c.shaft(top - 2, top, window == 4 ? TRACE : window == 0 ? ICE : PANE);
			}
			if (bay < 2) {
				int arch = 78 - d - d * d / 29;
				c.shaft(arch, top - 3, d % 5 == 0 ? TRACE : ASH);
				if (bay == 0 && d == 0) {
					c.shaft(39, arch - 1, Blocks.IRON_CHAIN);
					c.set(38, ICE);
				}
			}
			if (d >= 18) {
				int arch = 40 - (12 - bay) - (12 - bay) * (12 - bay) / 13;
				c.shaft(bay <= 2 ? 1 : arch, top - 2, d == 21 ? TRACE : ASH);
				c.set(arch, TRACE);
				if (bay >= 5 && bay != 8) c.shaft(45, 58 + bay / 2, d == 20 ? ICE : PANE);
			}
			if (d < 6) {
				int sigil = d + repeat(along - 12, 24);
				c.set(0, d == 5 || sigil == 4 ? TRACE : sigil == 0 ? ICE : d == 4 ? ASH : Blocks.WOOL.black());
			}
			if (d == 6 && along % 10 == 0 && along > 15 && along < 100) {
				c.shaft(1, 2, TRACE);
				c.set(3, Blocks.POLISHED_BLACKSTONE_WALL);
				c.set(4, Blocks.SOUL_LANTERN);
			}
			if (d == 17 && bay <= 4 && along > 16 && along < 99) {
				int hem = 10 + bay;
				c.shaft(hem, 34, bay == 4 ? TRACE : Blocks.WOOL.red());
				for (int y = 16; y < 30; y++) {
					int mark = Math.abs(y - 22) + 2 * bay;
					if (mark == 5 || bay == 0) c.set(y, INK);
					if (mark == 0) c.set(y, ICE);
				}
				c.shaft(35, 38, Blocks.IRON_CHAIN);
			}
			if (d >= 7 && d <= 15 && along < 98 && along > 16 && along % 5 < 2) {
				Direction back = c.x() > 8 ? Direction.WEST : Direction.EAST;
				if (along % 5 == 0) {
					c.set(1, Blocks.DARK_OAK_PLANKS);
					c.set(2, d == 7 || d == 15 ? Blocks.DARK_OAK_FENCE : Blocks.DARK_OAK_SLAB);
				} else GraveStone.stair(c, 1, Blocks.DARK_OAK_STAIRS, back, false);
			}
		} else if (d <= 45) {
			int y = 39 - (d - 24) / 2;
			c.set(y, DARK);
			c.set(y - 1, TRACE);
			if (bay < 2) {
				int high = 63 - (d - 24) * (d - 24) / 19;
				c.shaft(high - 4, high, ASH);
				c.set(high + 1, TRACE);
			}
			if (d >= 42) {
				c.shaft(1, y, DARK);
				if (bay >= 4 && bay != 8) {
					c.shaft(6, 12 + bay, d == 43 && bay % 3 == 0 ? ICE : PANE);
					c.set(12 + bay, TRACE);
					c.set(8, Blocks.STAINED_GLASS.red());
				}
				c.set(4, TRACE);
				c.set(27, TRACE);
				if (bay < 2) c.shaft(y, 47, TRACE);
			}
		}
	}
}
