package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.BIRCH_PLANKS;
import static net.minecraft.world.level.block.Blocks.BIRCH_SLAB;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.MANGROVE_PLANKS;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_WALL;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Bellwake's dry harbour. East is the light that failed, west is the ship it brought home. */
final class LastFerry {
	private static final Block OAK = DARK_OAK_WOOD;
	private static final Block BRASS = HONEYCOMB_BLOCK;
	private static final Block CORD = DARK_OAK_FENCE;
	private static final Block CANVAS = WOOL.white();
	private static final Block JADE = DARK_PRISMARINE;
	private static final int[] SIDES = {-1, 1};

	private LastFerry() {}

	static void paint(RuinCanvas c) {
		if (c.near(-123, -122, -28, -7)) hull(c);
		if (c.near(59, -83, 107, -35)) beacon(c);
		if (c.near(51, -26, 86, -6)) lens(c);
		if (c.near(-82, -8, -54, 27)) lantern(c);
		if (c.near(-42, -120, 42, -39)) archive(c);
		if (c.near(-123, 7, 123, 124)) quays(c);
		TideMarket.paint(c);
	}

	// Three waterproof belts rise from a narrow keel. A stair threads the missing starboard ribs.
	private static void hull(RuinCanvas c) {
		for (int j = -48; j <= 48; j++) {
			int z = j - 64;
			if (!c.near(-102, z, -54, z)) continue;
			int beam = Math.max(1, 15 - Math.max(0, j - 15) * (j - 15) / 76
					- Math.max(0, -j - 26) * (-j - 26) / 70);
			for (int y = 1; y <= 14; y++) {
				int width = Math.max(1, beam - (14 - y) * (14 - y) / 14);
				if (y == 14 || y == 4 || y == 1) {
					c.box(-78 - width, y, z, -78 + width, y, z,
							y == 1 ? OAK : j % 7 == 0 ? STRIPPED_DARK_OAK_WOOD : SPRUCE_PLANKS);
				}
				for (int sign : SIDES) {
					int x = -78 + sign * width;
					boolean hole = sign > 0 && Math.abs(j - 13) + Math.abs(y - 8) < 6;
					if (hole) continue;
					Block hull = y == 6 || y == 13 ? JADE : y == 12 ? BRASS
							: y == 10 && j % 4 == 0 ? c.p.lens() : y < 6 ? OAK : MANGROVE_PLANKS;
					c.box(Math.min(x, x - sign), y, z, Math.max(x, x - sign), y, z, hull);
					if (j % 6 == 0) c.put(x + sign, y, z, y == 12 ? SEA_LANTERN : OAK);
					if (y == 14 && !(sign > 0 && Math.abs(j) < 3)) {
						c.put(x, 15, z, j % 3 == 0 ? OAK : DARK_OAK_SLAB);
						if (j % 6 == 0) c.put(x, 16, z, SEA_LANTERN);
					}
				}
			}
			if (j % 12 == 0 && Math.abs(j) < 40) {
				c.box(-78 - beam, 11, z, -78 + beam, 11, z, OAK);
				for (int sign : SIDES) c.line(-78 + sign * (beam + 8), 1, z,
						-78 + sign * beam, 9, z, STRIPPED_SPRUCE_WOOD);
			}
		}
		for (int i = 0; i < 28; i++) {
			int x = -36 - i, y = i / 2;
			c.box(x, y + 1, -66, x, y + 1, -62, i % 2 == 0 ? SPRUCE_SLAB : SPRUCE_PLANKS);
			if (i % 4 == 2) for (int side : SIDES) {
				int z = -64 + side * 3;
				c.box(x, 1, z, x, y + 1, z, OAK);
				c.put(x, y + 2, z, BRASS);
			}
		}
		// Captain's gallery with illuminated stern windows and a central chart table.
		for (int h = 15; h <= 21; h++) {
			Block wall = h == 21 ? JADE : h == 15 || h == 20 ? OAK : c.p.lens();
			c.box(-86, h, -109, -70, h, -109, wall);
			for (int side : SIDES) {
				int x = -78 + side * 8;
				c.box(x, h, -109, x, h, -96, wall);
				c.box(Math.min(x, x - side * 6), h, -96, Math.max(x, x - side * 6), h, -96, wall);
			}
		}
		for (int x = -86; x <= -70; x += 4) c.box(x, 15, -109, x, 21, -109, OAK);
		c.box(-87, 22, -110, -69, 22, -95, DARK_OAK_SLAB);
		c.box(-80, 15, -104, -76, 15, -101, BOOKSHELF);
		c.box(-80, 16, -104, -76, 16, -101, BIRCH_SLAB);
		c.put(-78, 20, -102, SEA_LANTERN);
		mast(c, -87, 57, 18);
		mast(c, -57, 77, 27);
		mast(c, -31, 48, 16);
		c.line(-78, 56, -87, -78, 73, -57, CORD);
		c.line(-78, 73, -57, -78, 48, -31, CORD);
		c.line(-78, 48, -31, -78, 21, -8, CORD);
		c.line(-78, 13, -25, -78, 21, -8, OAK);
		for (int s : SIDES) c.line(-78 + s * 3, 14, -19, -78, 20, -10, BRASS);
	}

	private static void mast(RuinCanvas c, int z, int height, int span) {
		if (!c.near(-80 - span, z - 5, -76 + span, z + 5)) return;
		c.box(-79, 15, z - 1, -77, height - 13, z + 1, STRIPPED_SPRUCE_WOOD);
		c.box(-78, 15, z, -78, height, z, OAK);
		for (int i = 0; i < 13; i++) {
			int y = height - i / 5;
			c.box(-78 + i, y - 3 + i / 5, z, -78 + i, y, z, i % 4 == 0 ? BRASS : WOOL.cyan());
		}
		for (int s : SIDES) for (int k = -1; k <= 1; k++) {
			c.line(-78 + s * (z == -31 ? 10 : 14), 15, z + k * 5, -78, height - 12, z, CORD);
		}
		int count = height > 65 ? 3 : 2;
		for (int i = 0; i < count; i++) {
			int width = span - i * 5, y = 22 + (i + 1) * (height - 29) / count;
			c.box(-80 - width, y, z, -76 + width, y, z, OAK);
			for (int x = -width; x <= width; x++) {
				int drop = (height - 29) / count - 2;
				int torn = (x < 0 && z == -87 || x > 4 && z == -57 && i == 1)
						? Math.floorMod(x * 37 + i, 9) : 0;
				for (int t = 0; t < drop - torn; t++) {
					int wind = 1 + (int) Math.round(4 * Math.sin(Math.PI * t / drop)
							* (1 - .7 * Math.pow((double) x / width, 2)));
					int hem = x * x / (width * 7);
					boolean star = z == -57 && i == 0 && Math.abs(x) + Math.abs(t - 7) == 6;
					c.put(-78 + x, y - t - (t * hem / drop), z + wind,
							star ? BRASS : Math.abs(x) >= width - 1 || t == 0 ? WOOL.cyan()
							: x % 5 == 0 ? PALE_OAK_PLANKS : CANVAS);
				}
			}
		}
	}

	// The lighthouse has walkable half-steps around a square core inside the octagonal shell.
	private static void beacon(RuinCanvas c) {
		int cx = 83, cz = -59;
		for (int dx = -22; dx <= 22; dx++) for (int dz = -22; dz <= 22; dz++) {
			int x = cx + dx, z = cz + dz;
			if (!c.near(x, z, x, z)) continue;
			int a = Math.max(Math.abs(dx), Math.abs(dz)), b = Math.min(Math.abs(dx), Math.abs(dz));
			int r = a + b * 2 / 5;
			int fracture = Math.max(0, dz - dx) * 2 + RealmLandscape.hash(x, z) % 6;
			if (r > 21) continue;
			if (r >= 11) {
				int base = Math.max(0, (20 - r) * (b < 3 || a - b < 3 ? 3 : 1));
				if (!(dx < 0 && b < 3 && dz >= -2 && dz <= 2)) {
					c.box(x, 1, z, x, Math.max(1, base), z, r > 16 ? PRISMARINE : JADE);
					c.put(x, base + 1, z, c.p.cap());
				}
			}
			if (r >= 10 && r <= 12) for (int h = 1; h <= 88; h++) {
				if (h > 97 - fracture || h < 8 && dx < 0 && Math.abs(dz) < 3) continue;
				int course = h % 16;
				if (r == 12 && b > 1 && a - b > 2 && course > 1) continue;
				boolean slit = b <= 1 && course >= 6 && course <= 12;
				c.put(x, h, z, slit ? c.p.lens() : course == 0 ? BRASS : course < 3 || h > 78 ? JADE
						: b == 2 || a - b == 1 ? c.p.pillar() : h % 8 == 0 ? c.p.carving() : c.p.paving());
			}
			if (r >= 8 && r <= 15 && fracture < 34) {
				c.put(x, 72, z, JADE);
				c.put(x, 73, z, c.p.marble());
				if (r == 15) c.put(x, 74, z, b % 4 == 0 ? SEA_LANTERN : PRISMARINE_WALL);
			}
			if (fracture < 25 && r <= 13) {
				int y = 89 + (13 - r) * 2;
				c.box(x, y, z, x, y + 1, z, r % 4 == 0 ? BRASS : JADE);
			}
		}
		c.box(82, 1, -60, 84, 75, -58, c.p.pillar());
		for (int i = 0; i < 144; i++) {
			int f = i % 48, h = i / 2 + 1;
			int a = Math.clamp(f, 0, 12) - Math.clamp(f - 24, 0, 12) - 6;
			int b = Math.clamp(f - 12, 0, 12) - Math.clamp(f - 36, 0, 12) - 6;
			int x = cx + a, z = cz + b;
			c.box(x - 1, h - 1, z - 1, x + 1, h - 1, z + 1, JADE);
			c.box(x - 1, h, z - 1, x + 1, h, z + 1, i % 2 == 0 ? c.p.cap() : c.p.marble());
			if (i % 6 == 0) c.line(cx, h - 1, cz, x, h - 1, z, SEA_LANTERN);
		}
		c.box(79, 73, -63, 87, 73, -55, JADE);
		c.box(81, 74, -61, 85, 81, -57, SEA_LANTERN);
		c.box(82, 82, -60, 84, 83, -58, BRASS);
		c.box(83, 115, -59, 83, 123, -59, BRASS);
	}

	private static void lens(RuinCanvas c) {
		for (int x = -13; x <= 13; x++) for (int y = 1; y <= 25; y++) {
			int r = (int) Math.round(Math.hypot(x, y - 12));
			if (r > 13 || x > 2 && y > 16 && y + x > 25) continue;
			int depth = -10 - y / 3;
			Block glass = r % 4 == 0 ? SEA_LANTERN : r < 5 ? c.p.lens() : c.p.pool();
			c.box(68 + x, y, depth - 1, 68 + x, y, depth,
					r >= 12 ? r == 13 ? JADE : BRASS : glass);
		}
		for (int i = 0; i < 7; i++) {
			c.line(77 + i, 1, -8 - i, 79 + i, 2 + i % 5, -8 - i, c.p.lens());
		}
	}

	private static void lantern(RuinCanvas c) {
		c.box(-74, 1, 9, -62, 2, 21, OAK);
		c.box(-73, 3, 10, -63, 3, 20, BRASS);
		c.box(-72, 4, 11, -64, 13, 19, STAINED_GLASS.yellow());
		c.box(-71, 4, 12, -65, 12, 18, SEA_LANTERN);
		for (int s : SIDES) {
			for (int t : SIDES) c.box(-68 + s * 4, 4, 15 + t * 4, -68 + s * 4, 13, 15 + t * 4, OAK);
			c.line(-68 + s * 5, 17, 15, -68 + s * 5, 23, 15, BRASS);
			c.line(-68 + s * 5, 23, 15, -68, 26, 15, BRASS);
		}
		for (int i = 0; i <= 5; i++) c.box(-74 + i, 14 + i, 9 + i,
				-62 - i, 14 + i, 21 - i, i == 0 || i == 5 ? BRASS : JADE);
		c.line(-78, 21, -8, -68, 11, 1, CORD);
		c.line(-68, 11, 1, -56, 1, 7, CORD);
	}

	private static void archive(RuinCanvas c) {
		// Water damage has taken the east gallery and left half its roof on the stacks.
		for (int s : SIDES) {
			int x = s * 24;
			if (!c.near(x - 16, -119, x + 16, -38)) continue;
			c.box(x - 13, 0, -116, x + 13, 0, -44, c.p.marble());
			for (int j = 0; j <= 8; j++) {
				int z = -46 - 8 * j;
				int h = s > 0 && j > 1 && j < 6 ? j * 2 : 19;
				for (int v : SIDES) {
					int u = x + v * 11;
					c.box(u - 1, 1, z - 1, u + 1, 3, z + 1, JADE);
					c.box(u, 4, z, u, h, z, c.p.pillar());
					c.box(u - 1, h, z - 1, u + 1, h + 1, z + 1, c.p.carving());
					c.put(u, h + 2, z, SEA_LANTERN);
					if (h == 19) {
						c.line(u, 19, z, x, 30, z, OAK);
						c.line(u, 13, z, u, 19, z - 4, c.p.trim());
						c.line(u, 13, z, u, 19, z + 4, c.p.trim());
					}
				}
				if (j % 3 != 0) {
					c.box(x - 7, 1, z - 1, x + 7, 5, z, BOOKSHELF);
					c.box(x - 7, 6, z - 1, x + 7, 6, z, DARK_OAK_SLAB);
					for (int v = -7; v <= 7; v += 7) c.box(x + v, 1, z - 1, x + v, 5, z, OAK);
				} else {
					c.box(x - 2, 1, z - 1, x + 2, 1, z, OAK);
					c.box(x - 2, 2, z - 1, x + 2, 2, z, PALE_OAK_SLAB);
					c.put(x, 3, z, SEA_LANTERN);
				}
				if (j < 8 && h == 19) {
					for (int u = -14; u <= 14; u++) {
						int y = 32 - Math.abs(u);
						c.box(x + u, y, z - 8, x + u, y, z, Math.abs(u) < 4 ? c.p.lens()
								: u % 4 == 0 ? PRISMARINE : JADE);
					}
					c.box(x, 17, z, x, 30, z, IRON_CHAIN);
					c.box(x - 1, 16, z - 1, x + 1, 16, z + 1, SEA_LANTERN);
				} else if (h < 19) {
					c.line(x - 10, h, z, x + 8, 1, z - 4, OAK);
					for (int k = 0; k < j; k++) c.put(x + k, 6, z, MOSS_BLOCK);
				}
			}
		}
		// Two curled vellum pages. The twenty-third line remains empty.
		for (int u = -14; u <= 14; u++) {
			int bottom = 3 + Math.abs(u) / 4, z = -82 - Math.abs(u) / 4;
			c.box(u, 1, z - 1, u, bottom + 13, z - 1, MANGROVE_PLANKS);
			c.box(u, bottom, z, u, bottom + 12, z, u == 0 ? BRASS : BIRCH_PLANKS);
			for (int i = 0; i < 12; i++) {
				int a = Math.abs(u);
				if (a > 1 && a < 13 - (i * 7 % 5) && !(u > 0 && i > 9)) {
					c.put(u, bottom + 12 - i, z, (a + i) % 3 == 0 ? STRIPPED_OAK_WOOD : STRIPPED_SPRUCE_WOOD);
				}
			}
			c.put(u, bottom + 13, z, c.p.cap());
		}
		c.line(0, 17, -82, 0, 1, -77, WOOL.red());
	}

	private static void quays(RuinCanvas c) {
		// The cloth merchants have retreated from the waterline into the lee of the sheds.
		stall(c, -18, 44, 1, false);
		stall(c, -37, 36, 0, true);
		stall(c, -72, 39, 2, false);
		stall(c, -18, 106, 1, false);
		stall(c, -39, 111, 3, false);
		stall(c, 71, 34, 0, false);
		stall(c, 60, 58, 1, false);
		stall(c, 17, 111, 2, false);
		for (int s : SIDES) {
			int x = 100 * s;
			c.box(x - 13, 0, 9, x + 13, 0, 120, SPRUCE_PLANKS);
			for (int z = 11; z < 120; z += 8) {
				c.box(x - 13, 0, z, x + 13, 0, z, OAK);
				for (int side : SIDES) {
					int u = x + side * 12;
					c.box(u, 1, z, u, 3, z, STRIPPED_SPRUCE_WOOD);
					c.put(u, 4, z, SEA_LANTERN);
				}
			}
			for (int z : new int[] {25, 69, 105}) {
				if (!c.near(x - 22, z - 8, x + 22, z + 8)) continue;
				int h = z == 69 ? 38 : 24;
				c.box(x - 2, 1, z - 2, x + 2, 4, z + 2, JADE);
				c.box(x - 1, 5, z - 1, x + 1, h, z + 1, OAK);
				c.line(x, h / 2, z, x + s * 14, h - 7, z, STRIPPED_SPRUCE_WOOD);
				c.line(x - s * 9, h - 7, z, x + s * 17, h - 7, z, OAK);
				c.line(x - s * 9, h - 7, z, x, h, z, CORD);
				c.line(x, h, z, x + s * 17, h - 7, z, CORD);
				c.box(x - s * 9 - 1, h - 11, z - 1, x - s * 9 + 1, h - 7, z + 1, TUFF_BRICKS);
				int tip = x + s * 17;
				c.box(tip, 8, z, tip, h - 7, z, IRON_CHAIN);
				c.box(tip - 2, 4, z - 2, tip + 2, 7, z + 2, STRIPPED_OAK_WOOD);
				c.box(tip, 4, z - 2, tip, 7, z + 2, BRASS);
			}
		}
	}

	private static void stall(RuinCanvas c, int x, int z, int type, boolean ruined) {
		Block fabric = switch (type % 4) {
			case 0 -> WOOL.orange();
			case 1 -> WOOL.cyan();
			case 2 -> WOOL.blue();
			default -> WOOL.red();
		};
		for (int s : SIDES) for (int v : SIDES) {
			int h = ruined && s > 0 ? 3 : 8;
			c.box(x + s * 6, 1, z + v * 7, x + s * 6, h, z + v * 7, OAK);
			c.put(x + s * 6, h + 1, z + v * 7, SEA_LANTERN);
		}
		for (int i = -8; i <= 8; i++) {
			int y = 11 - Math.abs(i) / 2 - (ruined ? Math.max(0, i) : 0);
			if (y < 1) continue;
			c.box(x + i, y, z - 9, x + i, y, z + 9, Math.floorMod(i, 4) < 2 ? CANVAS : fabric);
			if (i % 2 == 0) c.put(x + i, y - 1, z + 9, fabric);
		}
		c.box(x - 4, 1, z + 4, x + 4, 1, z + 5, SPRUCE_PLANKS);
		c.box(x - 4, 2, z + 4, x + 4, 2, z + 5, PALE_OAK_SLAB);
		c.box(x - 5, 1, z - 6, x - 3, type % 3 + 1, z - 3,
				type % 2 == 0 ? BOOKSHELF : HAY_BLOCK);
		c.box(x + 3, 1, z - 5, x + 5, 2, z - 3, fabric);
	}
}
