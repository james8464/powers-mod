package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;

/** A lamp-lit village nestles around seven coloured lancets. The missing eighth is the public entrance. */
final class WitnessVillage {
	private static final Block[] WINDOWS = {
			Blocks.STAINED_GLASS.red(), Blocks.STAINED_GLASS.orange(), Blocks.STAINED_GLASS.yellow(),
			Blocks.STAINED_GLASS.lime(), Blocks.STAINED_GLASS.lightBlue(), Blocks.STAINED_GLASS.blue(),
			Blocks.STAINED_GLASS.magenta()
	};
	private static final Block MOON = Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block GOLD = Blocks.GOLD_BLOCK;
	private static final Block WOOD = Blocks.STRIPPED_PALE_OAK_WOOD;
	private static final Block JADE = Blocks.DARK_PRISMARINE;
	private static final Block STONE = Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block IVORY = Blocks.CALCITE_PILLAR;
	private static final Block SKY = Blocks.STAINED_GLASS.cyan();

	private WitnessVillage() {}

	static boolean place(RealmLandscape land, int x, int z, int u, int v) {
		if (v > 170 || v < -137 || u > 132) return false;
		var c = new CourtStone(land, x, z);
		int depth = v - 116;
		int r = radius(u, depth);
		if (r <= 47) {
			court(c, x - 8, depth, r);
			return true;
		}
		if (u < 49 && v > 48 && v < 90) {
			int d = radius(u - 17, v - 63);
			c.foundation(u <= 4 ? v % 7 == 0 && u == 0 ? MOON : u == 4 ? GOLD : STONE
					: u < 8 ? JADE : Blocks.MOSS_BLOCK);
			if (d <= 9) wishingTree(c, d);
			else if (u > 9) {
				int pond = radius(u - 36, (v - 66) / 2);
				if (pond < 8) {
					c.set(0, pond == 7 ? STONE : SKY);
					c.set(-1, pond == 5 ? MOON : JADE);
				} else if (RealmLandscape.hash(x, z) % 3 == 0) {
					c.set(1, (x + 2 * z) % 4 == 0 ? Blocks.ALLIUM : Blocks.AZURE_BLUET);
				}
			}
			if (u == 6 && v % 8 == 0) {
				c.shaft(1, 3, IVORY);
				c.set(4, MOON);
				c.set(5, Blocks.POLISHED_CALCITE_SLAB);
			}
			return true;
		}
		if (u < 49 || Math.abs(v) > 137) return false;
		int row = Math.floorDiv(v + 20, 40);
		int dx = u - (u < 88 ? 66 : 110), dz = v - row * 40;
		boolean lane = Math.abs(v) <= 5 || Math.abs(dx) >= 15 || dz >= 14 || dz <= -15;
		int star = repeat(u, 12) + repeat(v, 12);
		c.foundation(lane ? star == 0 ? MOON : star == 1 ? GOLD : star < 5 ? STONE : Blocks.PRISMARINE_BRICKS
				: Blocks.MOSS_BLOCK);
		if (row != 0 && Math.abs(dx) <= 12 && Math.abs(dz) <= 13) {
			int style = Math.floorMod(row + (u < 88 ? 1 : 0) + (x < 8 ? 3 : 0), WINDOWS.length);
			if (style == 0 || style == 4) skyDial(c, dx, dz, WINDOWS[style]);
			else if (style == 2) windmill(c, dx, dz);
			else if (style == 6) market(c, dx, dz, WINDOWS[style]);
			else house(c, dx, dz, style);
		} else if (row == 0 && radius(dx, Math.abs(v) - 13) <= 6) {
			wishingTree(c, radius(dx, Math.abs(v) - 13));
		} else if (Math.abs(v) > 6 && star == 0 && Math.abs(dx) >= 14) {
			c.shaft(1, 3, Blocks.PRISMARINE_WALL);
			c.set(4, MOON);
			c.set(5, Blocks.PRISMARINE_SLAB);
		}
		return true;
	}

	private static void court(CourtStone c, int x, int z, int r) {
		double segment = Math.atan2(x, -z) * 4 / Math.PI;
		int index = Math.floorMod((int) Math.round(segment), 8);
		int arc = (int) Math.round(Math.abs(segment - Math.rint(segment)) * r * Math.PI / 4);
		Block glass = index == 0 ? SKY : WINDOWS[index - 1];
		boolean rim = r == 46 || r == 36 || r == 21 || r == 9;
		c.foundation(r == 0 ? Blocks.LODESTONE : rim ? GOLD : arc == 0 ? glass
				: arc == 1 ? JADE : r % 5 == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : STONE);
		if (arc == 0 && r != 0) c.set(-1, MOON);
		// The lectern is installed once the chunk is live, alongside its written book.
		if (Math.abs(x) == 3 && Math.abs(z) == 2) {
			c.set(1, Blocks.POLISHED_CALCITE_SLAB);
		}
		int pier = radius(r - 35, (int) Math.round((.5 - Math.abs(segment - Math.rint(segment))) * 27));
		if (pier <= 3) {
			c.shaft(1, 42, pier == 3 ? IVORY : STONE);
			for (int h : new int[]{1, 4, 22, 37, 41}) c.set(h, h == 22 ? MOON : GOLD);
			c.shaft(43, 62 - pier * 6, pier == 2 ? glass : IVORY);
			c.set(63 - pier * 6, MOON);
			if (pier == 0) c.shaft(64, 68, Blocks.END_ROD);
		}
		if (r >= 34 && r <= 36 && pier > 3) {
			int crown = 37 - arc * arc / 11;
			c.shaft(crown, 43, STONE);
			c.set(crown, GOLD);
			c.set(42, MOON);
			if (index != 0) {
				c.shaft(1, 4, STONE);
				c.shaft(5, crown - 1, arc == 5 || arc == 9 ? IVORY : glass);
				for (int h = 6; h < crown; h++) {
					int rose = radius(arc, h - 22);
					if (rose == 8 || rose == 4 || arc + Math.abs(h - 22) == 3) c.set(h, GOLD);
					if (rose == 0 || rose == 7) c.set(h, MOON);
				}
			}
		}
		if (r <= 35 && r >= 5) {
			int dome = 44 + (int) Math.round(Math.sqrt(1225 - r * r) * .82);
			int next = 44 + (int) Math.round(Math.sqrt(Math.max(0, 1225 - (r + 1) * (r + 1))) * .82);
			c.shaft(next, dome, r == 5 || r == 25 ? GOLD : arc == 0 ? glass : arc == 1 ? IVORY : SKY);
			if (r == 5 || r == 25) c.set(next - 1, MOON);
		}
		if (index > 0 && arc <= 3 && r >= 20 && r <= 26) {
			int d = Math.max(arc, Math.abs(23 - r));
			c.shaft(1, 5 - d, d == 1 ? GOLD : IVORY);
			int half = 5 - d;
			c.shaft(13 - half, 13 + half, d == 0 ? MOON : glass);
			if (d == 0) {
				c.shaft(19, 29, Blocks.END_ROD);
				c.set(30, GOLD);
			}
		}
		if (index > 0 && r == 32 && arc <= 8) {
			c.shaft(1, 3, Blocks.BOOKSHELF);
			c.set(4, Blocks.PALE_OAK_SLAB);
		}
		if (r == 14 && arc == 0 && index > 0) c.set(1, Blocks.CHISELED_QUARTZ_BLOCK);
	}

	private static void wishingTree(CourtStone c, int d) {
		if (d <= 2) c.shaft(1, 10, d == 0 ? Blocks.CHERRY_WOOD : WOOD);
		if (d <= 6) {
			int h = 16 - (d * d / 5);
			c.shaft(h - 2, h - 1, d == 4 ? MOON : Blocks.CHERRY_WOOD);
			for (int i = h; i <= h + 2; i++) {
				c.land().plant(c.x(), 64 + i, c.z(),
						Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
			}
			if (d == 5 && RealmLandscape.hash(c.x(), c.z()) % 3 == 0) {
				c.shaft(h - 5, h - 3, Blocks.IRON_CHAIN);
				c.set(h - 6, MOON);
			}
		}
		if (d == 8) c.set(1, Blocks.POLISHED_CALCITE_SLAB);
	}

	private static void windmill(CourtStone c, int x, int z) {
		int r = radius(x, z);
		if (r <= 8) {
			c.set(0, Blocks.PALE_OAK_PLANKS);
			for (int y = 1; y <= 29; y++) {
				int width = 8 - y / 8;
				if (r != width || y <= 5 && Math.abs(x) < 2) continue;
				boolean frame = y % 8 == 0 || x == 0 || z == 0;
				c.set(y, frame ? WOOD : y % 8 >= 4 && Math.min(Math.abs(x), Math.abs(z)) == 2 ? SKY : STONE);
			}
			if (r <= 6) {
				c.set(28, Blocks.PALE_OAK_PLANKS);
				c.shaft(29, 31, r == 5 ? MOON : r == 6 ? WOOD : SKY);
			}
			c.shaft(32, 33 + (8 - r) * 2, r % 4 == 0 ? GOLD : JADE);
			if (r == 0) c.shaft(50, 53, Blocks.END_ROD);
		}
		if (x == 0 && z >= 4 && z <= 10) c.set(21, WOOD);
		if (z != 10) return;
		for (int y = -12; y <= 12; y++) {
			int along = Math.abs(2 * x + y), blade = Math.abs(2 * y - x);
			int reach = Math.max(along, blade), width = Math.min(along, blade);
			if (reach > 25 || width > 6) continue;
			if (width <= 1) c.set(21 + y, WOOD);
			else if (reach > 9 && (2 * x + y) * (2 * y - x) * (along - blade) > 0) {
				c.set(21 + y, reach > 23 ? GOLD : Blocks.WOOL.white());
			}
		}
		if (r == 10 && Math.abs(x) <= 1) c.set(21, MOON);
	}

	private static void skyDial(CourtStone c, int x, int z, Block glass) {
		int r = radius(x, z);
		int axis = Math.min(Math.abs(x), Math.abs(z));
		boolean compass = axis <= 1 || Math.abs(Math.abs(x) - Math.abs(z)) <= 1;
		if (r <= 12) c.set(0, compass || r == 12 ? GOLD : JADE);
		if (r >= 8 && r <= 10 && compass) {
			c.shaft(1, 20, r == 9 ? IVORY : STONE);
			c.set(6, GOLD);
			c.set(17, MOON);
		}
		if (r <= 11) {
			c.set(20, r == 11 || compass ? GOLD : SKY);
			c.set(21, r == 11 ? MOON : glass);
			if (r == 11 && compass) c.shaft(22, 26, Blocks.END_ROD);
		}
		if (r <= 7) {
			c.set(1, r == 7 ? IVORY : SKY);
			if (r == 0) c.shaft(1, 10, MOON);
			if (r == 3 || r == 6) c.set(11 + x / 2, r == 3 ? glass : GOLD);
		}
		for (int y = -11; y <= 11; y++) {
			if (radius(r, y) != 11) continue;
			if (Math.abs(y + x) <= 1 || Math.abs(z - y) <= 1) c.set(34 + y, GOLD);
			else if (y == 0 || x == 0) c.set(34 + y, MOON);
		}
		if (r <= 4) {
			int height = (int) Math.round(Math.sqrt(16 - r * r));
			c.shaft(34 - height, 34 + height, r < 3 ? MOON : glass);
		}
	}

	private static void market(CourtStone c, int x, int z, Block cloth) {
		int dx = Math.abs(x), dz = Math.abs(z);
		if (dx < 4 && dz < 5) {
			c.set(0, GOLD);
			c.set(1, dx == 3 || dz == 4 ? Blocks.POLISHED_CALCITE_SLAB : SKY);
			if (dx + dz == 0) c.shaft(2, 5, MOON);
			return;
		}
		if (dx < 5 || dx > 12 || dz > 8) return;
		if (dz == 7 && (dx == 6 || dx == 11)) c.shaft(1, 6, WOOD);
		if (dx == 6 && dz < 5) {
			c.set(1, dz == 0 ? Blocks.CARTOGRAPHY_TABLE : WOOD);
			if (dz == 3) c.set(2, Blocks.BOOKSHELF);
		}
		int height = 9 - Math.abs(8 - dx);
		c.set(height, dz % 3 == 0 ? Blocks.WOOL.white() : cloth);
		if (dz == 8 && dx == 8) c.set(height - 1, MOON);
	}

	private static void house(CourtStone c, int x, int z, int style) {
		int dx = Math.abs(x), dz = Math.abs(z);
		int eave = 8 + style % 3 * 2;
		if (dx > 10 || dz > 11) return;
		if (dx <= 8 && dz <= 9) {
			c.set(0, Blocks.PALE_OAK_PLANKS);
			if (dx == 8 || dz == 9) {
				boolean post = dx == 8 && (dz == 9 || dz % 6 == 0) || dz == 9 && dx % 4 == 0;
				int gable = dz == 9 ? 9 - dx : 0;
				c.shaft(1, eave + gable, post ? WOOD : STONE);
				c.set(1, JADE);
				c.set(eave - 1, WOOD);
				if (!post) {
					c.shaft(3, 5, WINDOWS[style]);
					if (eave >= 10) c.shaft(7, eave - 2, SKY);
				}
				if (dz == 9 && dx <= 1) {
					c.shaft(1, 4, Blocks.AIR);
					c.set(5, MOON);
					c.set(eave + 3, WINDOWS[style]);
				}
			} else if (dx == 7 && dz <= 3) {
				c.shaft(1, 3, Blocks.BOOKSHELF);
				c.set(4, Blocks.PALE_OAK_SLAB);
			} else if (dx == 5 && dz == 7) {
				c.set(1, x < 0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.FLETCHING_TABLE);
			}
		}
		int y = eave + 10 - dx;
		c.set(y - 1, WOOD);
		c.set(y, dz >= 10 || dx == 0 ? GOLD : dx == 3 ? WINDOWS[style]
				: style == 1 ? Blocks.PRISMARINE_BRICKS : style == 3 ? JADE : Blocks.WARPED_PLANKS);
		if (dx == 6 && z == 4) {
			c.shaft(y, y + 7, Blocks.CHISELED_STONE_BRICKS);
			c.set(y + 8, MOON);
		}
		if (dx == 10 && dz % 5 == 0) {
			c.shaft(y - 4, y - 2, Blocks.IRON_CHAIN);
			c.set(y - 5, MOON);
		}
	}
}
