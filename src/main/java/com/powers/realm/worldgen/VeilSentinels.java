package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.GraveStone.ASH;
import static com.powers.realm.worldgen.GraveStone.BLOOD;
import static com.powers.realm.worldgen.GraveStone.BRICK;
import static com.powers.realm.worldgen.GraveStone.CAP;
import static com.powers.realm.worldgen.GraveStone.COLD;
import static com.powers.realm.worldgen.GraveStone.DARK;
import static com.powers.realm.worldgen.GraveStone.EMBER;
import static com.powers.realm.worldgen.GraveStone.GLASS;
import static com.powers.realm.worldgen.GraveStone.INK;
import static com.powers.realm.worldgen.GraveStone.MASK;
import static com.powers.realm.worldgen.GraveStone.RIB;
import static com.powers.realm.worldgen.GraveStone.SEAL;

/** Two funeral effigies at the foot of the basilica. The vestry inside each pedestal opens to the square. */
final class VeilSentinels {
	private static final Block STEEL = Blocks.POLISHED_TUFF;
	private static final Block SILVER = Blocks.SMOOTH_STONE;
	private static final Block SHADOW = Blocks.CONCRETE.black();
	private static final Block MANTLE = Blocks.NETHER_BRICKS;

	private VeilSentinels() {}

	static void carve(CourtStone c, int x, int z) {
		int a = Math.abs(x);
		int r = Math.max(a - 5, Math.max(Math.abs(z + 5) + 1, (a + Math.abs(z + 5) - 3) * 2 / 3));
		if (r <= 18) pedestal(c, x, z, r);

		// Uneven folds drag on the step. The first mourner holds the sword,
		// the second has a brass-bound book clutched between both gauntlets.
		boolean knight = c.x() < SovereignCourt.X;
		if (a <= 20 && z >= -12 && z <= 13) {
			int pleat = CourtStone.repeat(x + (x < 0 ? 2 : 0), 7);
			int hem = radius(x, (z - 2) * 3 / 2);
			int inner = 13 - pleat / 2;
			if (hem <= 18 - pleat / 2) {
				int top = Math.min(66, 55 - Math.max(0, hem - inner) * 8);
				int foot = 10 + Math.max(0, hem - 14);
				c.shaft(10, foot, INK);
				c.shaft(foot + 1, top, z >= 2 ? pleat == 0 ? DARK : MANTLE
						: a < 5 ? MANTLE : pleat == 0 ? SHADOW : BRICK);
				if (hem > 12 || z < -2) {
					int seam = foot + 2 + pleat;
					c.set(seam, pleat == 0 ? INK : EMBER);
					c.set(seam + 2, MASK);
				}
			}
			// Lamellar cuirass and a V-shaped collar.
			if (radius(x, z * 4 / 3) <= 13) {
				int neck = 63 - a / 3;
				c.shaft(43, neck, z > 3 ? MANTLE : DARK);
				for (int y = 44 + a / 3; y <= 56; y += 4) {
					c.set(y, z > 3 ? BRICK : SEAL);
					c.set(y + 1, z > 3 ? MANTLE : RIB);
				}
				c.set(55 + a / 2, a <= 2 ? COLD : ASH);
				c.set(56 + a / 2, MASK);
				c.set(neck, BRICK);
			}
		}
		shoulder(c, a, z, knight);
		if (knight) blade(c, a, z);
		else ledger(c, x, z);
		head(c, x, z + 2, knight);
	}

	private static void pedestal(CourtStone c, int x, int z, int r) {
		int u = Math.abs(x);
		boolean entry = u <= 4 && z < 0;
		if (r == 18) {
			if (u == 7 && z < 0) BasilicaCraft.shrine(c, 0, 0);
			else if (!entry) c.set(1, CAP);
			return;
		}
		if (r == 17 && !entry) c.set(1, MASK);
		if (r == 16 && !entry) {
			c.shaft(1, 2, BRICK);
			GraveStone.slab(c, 3, CAP, false);
		}
		if (r > 15) return;
		int vault = 3 + BasilicaCraft.arch(Math.min(11, u), 12, 5);
		int door = 4 + BasilicaCraft.arch(u, 5, 3);
		int bottom = r <= 11 ? vault : entry ? door : 1;
		c.shaft(bottom, 10, r == 14 ? DARK : BRICK);
		c.set(bottom, r < 12 ? RIB : SEAL);
		c.set(9, r <= 13 ? MASK : STEEL);
		if (r >= 12 && r <= 14 && u > 4) {
			boolean slit = CourtStone.repeat(x + z, 8) < 2;
			c.shaft(4, 6, slit ? r == 13 ? COLD : GLASS : DARK);
		}
		if (r > 11) return;
		c.set(0, u <= 3 ? MANTLE : DARK);
		if (u == 0 && (z == -10 || z == -1)) GraveStone.pendant(c, vault, 2);
		if (u > 7 && u <= 9 && z > -12 && z < 0) {
			c.set(1, Blocks.DARK_OAK_PLANKS);
			if (u == 9) c.set(2, Blocks.BOOKSHELF);
			else if (z % 4 == 0) BasilicaCraft.candles(c, 2, 3);
		}
	}

	private static void shoulder(CourtStone c, int a, int z, boolean knight) {
		if (a > 25) return;
		int plate = radius(a - 15, z);
		if (plate <= 9) {
			int high = 68 - plate * plate / 10;
			c.shaft(55 - plate / 2, high, BRICK);
			c.set(high, plate >= 7 ? RIB : SEAL);
			c.set(high - 2, plate >= 7 ? STEEL : RIB);
			c.set(55 - plate / 2, INK);
			if (plate == 0 && knight) {
				c.shaft(69, 73, RIB);
				c.shaft(74, 76, Blocks.DEEPSLATE_BRICK_WALL);
			}
		}
		int joint = radius(a - 17, z + 3);
		if (joint <= 6) {
			c.shaft(38 + joint, 58, joint > 4 ? DARK : BRICK);
			c.set(46 - joint / 2, SEAL);
			c.set(48 - joint / 2, MASK);
		}
		// Radiused elbows turn forward. Angled vambraces overlap the grip.
		int stop = knight ? 1 : 8;
		if (a > 21 || a < stop) return;
		int bend = Math.max(0, (a - 4) * (a - 4) / 16);
		int h = 49 - a / 3;
		int offset = Math.abs(z + 15 - bend);
		if (offset <= 5) {
			int low = h - 5 + offset * offset / 8;
			int high = h + 5 - offset * offset / 8;
			c.shaft(low, high, a == stop + 4 ? ASH : a < stop + 4 ? RIB : DARK);
			c.set(high, a % 4 == 0 ? MASK : SEAL);
			c.set(low, a % 4 == 0 ? STEEL : RIB);
		}
	}

	private static void blade(CourtStone c, int x, int z) {
		int d = Math.abs(z + 15);
		if (d > 4 || x > 15) return;
		if (d < 3 && x <= 4) {
			int tip = 10 + x * 2;
			c.shaft(tip, 37, x == 4 ? STEEL : x == 0 ? COLD : RIB);
			if (d == 2) c.shaft(tip, 37, x > 2 ? SILVER : x == 0 ? BLOOD : ASH);
		}
		if (d <= 3) {
			int guard = 38 - x * x / 38;
			c.shaft(guard, guard + 3, d == 3 ? ASH : DARK);
			c.set(guard + 1, x >= 13 ? COLD : d == 3 ? SEAL : MASK);
			if (x <= 2) c.shaft(39, 54, RIB);
		}
		int stone = radius(x, d);
		if (stone < 5) {
			c.shaft(53 + stone / 2, 60 - stone / 2, stone > 2 ? SEAL : BLOOD);
			c.set(56, stone > 2 ? BLOOD : COLD);
		}
	}

	private static void ledger(CourtStone c, int x, int z) {
		int a = Math.abs(x);
		int d = z + 14 - a / 4;
		if (a > 12 || d < -4 || d > 2) return;
		int base = 36 + a / 3;
		c.shaft(base, base + 19, d == -4 ? MANTLE : d == 2 ? BRICK : STEEL);
		if (d == -4) {
			c.set(base + 1, ASH);
			c.set(base + 18, ASH);
			if (a == 10 || a == 1) c.shaft(base, base + 19, SEAL);
			if (x > 1) for (int y = 2; y <= 17; y++) {
				int seal = Math.abs(x - 6) * 2 + Math.abs(y - 10);
				if (seal <= 5) c.set(base + y, seal == 5 ? STEEL : seal <= 1 ? COLD : DARK);
			}
		}
	}

	private static void head(CourtStone c, int x, int z, boolean knight) {
		int a = Math.abs(x);
		if (a > 12 || z < -13 || z > 12) return;
		int shell = radius(x, z);
		if (shell <= 11) {
			int high = 87 - (shell * shell) / 12;
			int chin = 61 + a / 3;
			Block material = knight ? DARK : MANTLE;
			c.shaft(chin, high, shell == 11 ? material : BRICK);
			c.set(high, shell <= 4 ? SEAL : material);
			if (z < -2 && a < 8) {
				int brow = 73 + a / 2;
				c.shaft(chin, brow, a == 0 ? RIB : SHADOW);
				if (a >= 2 && a <= 6) {
					if (z >= -9) c.shaft(brow - 3, brow - 2, COLD);
					else c.shaft(brow - 3, brow - 2, BLOOD);
				}
				c.set(brow, knight ? STEEL : EMBER);
				c.set(brow + 1, SEAL);
			}
		}
		if (knight && a >= 6 && Math.abs(z) <= 3) {
			int base = 80 + (a - 6) * 2;
			c.shaft(base - 6, base, RIB);
			c.set(base, a < 11 ? STEEL : ASH);
		}
		if (a == 0 && z < -10) {
			c.shaft(67, 79, knight ? SEAL : MANTLE);
			c.set(73, COLD);
		}
	}
}
