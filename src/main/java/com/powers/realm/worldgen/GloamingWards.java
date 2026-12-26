package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;
import static com.powers.realm.worldgen.GraveStone.ASH;
import static com.powers.realm.worldgen.GraveStone.BLOOD;
import static com.powers.realm.worldgen.GraveStone.BRICK;
import static com.powers.realm.worldgen.GraveStone.CAP;
import static com.powers.realm.worldgen.GraveStone.COLD;
import static com.powers.realm.worldgen.GraveStone.DARK;
import static com.powers.realm.worldgen.GraveStone.EMBER;
import static com.powers.realm.worldgen.GraveStone.GLASS;
import static com.powers.realm.worldgen.GraveStone.HEAT;
import static com.powers.realm.worldgen.GraveStone.INK;
import static com.powers.realm.worldgen.GraveStone.MASK;
import static com.powers.realm.worldgen.GraveStone.RIB;
import static com.powers.realm.worldgen.GraveStone.SEAL;
import static com.powers.realm.worldgen.GraveStone.STEP;

/** The outer city. Each column resolves one plot, even inside the dense tenements. */
final class GloamingWards {
	private GloamingWards() {}

	static void paint(CourtStone c, int u, int z, int road, int seed) {
		boolean south = z > BlackCitadel.CHOIR;
		boolean west = c.x() < 8;
		int dz = z - (south ? 876 : 612);
		if (road < 11) return;
		if (road == 11) {
			int span = repeat(dz, 24);
			if (span < 2) {
				c.shaft(1, 3, BRICK);
				if (span == 0) {
					c.shaft(4, 7, RIB);
					c.set(8, COLD);
					GraveStone.slab(c, 9, CAP, false);
				}
			} else if (span <= 7) GraveStone.slab(c, 1, CAP, false);
			return;
		}
		if (u < 233) {
			if (Math.abs(dz) <= 72) {
				int r = radius(u - 211, repeat(dz, 21));
				GraveStone.column(c, r, 2, 1, 28);
				GraveStone.spire(c, r, 4, 29, 22);
			}
		} else if (u < 512 || u >= 864 && u < 1152) {
			int dx = (west ? -1 : 1) * (u - (u < 512 ? 368 : 1008));
			if ((u < 512) ^ south ^ west) hall(c, dx, dz, south, west, seed);
			else cemetery(c, dx, dz, south, west, seed);
		} else if (u < 864) {
			tenements(c, (west ? -1 : 1) * (u - 688), dz, south, west);
		} else {
			int dx = u - 1210;
			int d = Math.abs(dz);
			int r = radius(dx, d - 45);
			if (r <= 32) {
				int h = (west ? 112 : 96) + (dz < 0 ? 26 : 0) + (south ? 9 : 0);
				GloamingWalls.keep(c, dx, d - 45, r, 31, h, seed);
			} else if (d < 18 && Math.abs(dx) <= 13) {
				c.shaft(56, 59, DARK);
				if (Math.abs(dx) >= 12) {
					c.shaft(38 - d * d / 15, 56, BRICK);
					GraveStone.grate(c, 60, 62, false);
				}
			}
		}
	}

	// Both ends open into a double-height nave. Two stairs serve the balcony along each wall.
	private static void hall(CourtStone c, int dx, int dz, boolean south, boolean west, int seed) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int length = south ? 60 : 72;
		int eaves = west ? 55 : 46;
		int bay = repeat(dz, 12);
		boolean archive = south == west;
		int r = radius(x - 55, z - (length - 10));
		if (r <= 19) {
			GloamingWalls.keep(c, x - 55, z - length + 10, r, 18, (dz > 0 ? 80 : 110) + eaves / 3, seed);
			return;
		}
		if (z > length + 5) return;
		if (x <= 43) {
			int peak = eaves + 54 - x - x * x / 96;
			boolean truss = bay <= 1 || z >= length || x == 0;
			var inward = dx < 0 ? Direction.EAST : Direction.WEST;
			c.shaft(peak - 2, peak, truss ? SEAL : archive ? INK : EMBER);
			GraveStone.stair(c, peak + 1, STEP, inward, false);
			if (truss) GraveStone.stair(c, peak - 3, STEP, inward, true);
			if (x >= 9 && x <= 32 && bay >= 4 && z < length - 14) {
				int rosette = radius((x - 20) / 2, bay - 6);
				if (rosette <= 4) {
					c.shaft(peak - 2, peak + 1, rosette == 4 ? SEAL : bay == 6 ? BLOOD : GLASS);
					if (x == 20 && bay == 6) c.set(peak, HEAT);
				}
			}
			if (x == 0 && bay == 0) {
				int height = z == length ? 19 : 5;
				c.shaft(peak + 1, peak + height, Blocks.POLISHED_BLACKSTONE_WALL);
				c.set(peak + height + 1, HEAT);
			}
			if (z >= length - 2 && z <= length && x <= 38) {
				gable(c, x, peak, eaves, seed, archive);
				return;
			}
			if (z > length) {
				if (x >= 12 && x <= 15) {
					int h = peak - (z - length) * 5;
					c.shaft(1, h, x == 14 ? RIB : BRICK);
					c.set(h + 1, SEAL);
				} else if (x < 12) {
					int arc = 24 - x * x / 10;
					c.shaft(arc, arc + 2, z == length + 5 ? MASK : DARK);
					if (x == 0 && z == length + 4) GraveStone.pendant(c, arc, 7);
				}
				return;
			}
			if (x >= 36 && x <= 38) {
				GraveStone.wall(c, 1, eaves, seed);
				c.shaft(eaves, peak - 2, MASK);
				if (bay >= 3) {
					int point = eaves - 4 - (6 - bay) * 3;
					c.shaft(9, point, bay == 6 ? RIB : x == 37 ? COLD : archive ? GLASS : BLOOD);
					c.set(point + 1, MASK);
					c.set(22, SEAL);
				}
				c.set(5, INK);
			}
			if (x < 36) gallery(c, dx, dz, length, eaves, archive);
		}
		if (x > 38 && x <= 77 && z <= length && bay < 3) {
			// Two curved flying struts, landing on a pinacled outer pier.
			int run = x - 38;
			int y = eaves - 5 - run * run / 44;
			for (int offset = 0; offset <= 13; offset += 13) {
				if (y > offset) {
					c.shaft(y - offset, y - offset + 3, bay == 0 ? RIB : BRICK);
					c.set(y - offset + 4, MASK);
				}
			}
			if (run <= 7 || run >= 31) {
				int top = run <= 7 ? eaves + 5 - 2 * run : 34 - 2 * Math.abs(run - 35);
				c.shaft(1, top, bay == 2 ? SEAL : BRICK);
				c.set(top + 1, DARK);
				c.set(8, MASK);
				if (run == 35 && bay == 0) {
					c.shaft(top + 2, top + 11, Blocks.DEEPSLATE_TILE_WALL);
					c.set(top + 12, HEAT);
				}
			}
		}
	}

	private static void gable(CourtStone c, int x, int peak, int eaves, int seed, boolean archive) {
		int start = x <= 11 ? 24 - x * x / 10 : 1;
		GraveStone.wall(c, start, peak - 2, seed);
		int lancet = Math.abs(x - 25);
		if (lancet < 6) {
			c.shaft(6, eaves - lancet * 3, lancet == 0 ? RIB : archive ? GLASS : BLOOD);
			c.set(16, MASK);
			c.set(17, COLD);
		}
		if (x <= 19) {
			for (int y = -19; y <= 19; y++) {
				int r = radius(x, y);
				if (r > 19) continue;
				int spoke = Math.min(Math.min(x, Math.abs(y)), Math.abs(x - Math.abs(y)));
				int petal = radius(Math.min(x, Math.abs(y)), Math.max(x, Math.abs(y)) - 10);
				c.set(y + eaves + 3, r >= 18 || r == 6 || spoke == 0 ? MASK
						: r == 1 || r == 16 || petal == 5 ? COLD : r < 6 || petal < 5 ? BLOOD : GLASS);
			}
		}
	}

	private static void gallery(CourtStone c, int dx, int dz, int length, int eaves, boolean archive) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int bay = repeat(dz, 12);
		int r = radius(x - 22, bay);
		GraveStone.column(c, r, 2, 1, eaves - 3);
		if (bay <= 1 && x <= 26) {
			int vault = eaves + 23 - x * x / 17;
			c.shaft(vault, vault + 7, bay == 0 ? SEAL : RIB);
			if (x == 0 && bay == 0) GraveStone.pendant(c, vault, eaves - 1);
		}
		if (x >= 22) {
			boolean flight = x >= 25 && x <= 29 && z >= 9 && z <= 24;
			if (flight) {
				int step = 25 - z;
				GraveStone.stair(c, step, STEP, dz < 0 ? Direction.SOUTH : Direction.NORTH, false);
				GraveStone.slab(c, step - 1, CAP, true);
			} else {
				c.set(16, DARK);
				if (x == 22 && r > 2) GraveStone.grate(c, 17, 18, false);
				if (x == 34 && bay <= 3) {
					for (int base = 1; base <= 17; base += 16) {
						c.shaft(base, base + 6, archive ? Blocks.BOOKSHELF : RIB);
						c.set(base + 7, SEAL);
						if (bay == 0) c.set(base + 8, HEAT);
					}
				}
			}
		}
		if (x < 18) {
			c.set(0, x == 4 ? SEAL : x == 5 ? INK : x <= 3 ? EMBER : Blocks.DARK_OAK_PLANKS);
			if (x >= 7 && z <= length - 12) {
				if (bay == 0) {
					c.set(1, x % 4 == 0 ? RIB : DARK);
					GraveStone.slab(c, 2, Blocks.DARK_OAK_SLAB, false);
				} else if (bay == 2 && x % 3 != 0) {
					GraveStone.stair(c, 1, Blocks.DARK_OAK_STAIRS,
							Math.floorMod(dz, 12) == 2 ? Direction.SOUTH : Direction.NORTH, false);
				}
			}
		}
	}

	private static void cemetery(CourtStone c, int dx, int dz, boolean south, boolean west, int seed) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int length = south ? 67 : 79;
		int r = radius(x, z);
		if (r <= 40) {
			rotunda(c, dx, dz, r, west, seed);
			return;
		}
		int edge = Math.min(109 - x, length - z);
		if (edge < -6) return;
		if (edge <= 11) {
			int corner = radius(x - 105, z - (length - 4));
			if (corner <= 10) {
				GloamingWalls.keep(c, x - 105, z - length + 4, corner, 9, south ? 55 : 68, seed);
				return;
			}
			if (x >= 109 && z >= length) return;
			int along = 109 - x < length - z ? z : x;
			int bay = repeat(along - 8, 16);
			int pitch = Math.abs(edge - 3);
			int roof = 29 - pitch;
			c.shaft(roof - 2, roof, pitch == 0 ? RIB : INK);
			if (edge == -2 || edge == 8) {
				int arch = bay < 2 ? 1 : 18 - (8 - bay) * (8 - bay) / 4;
				c.shaft(arch, roof, bay == 0 ? RIB : BRICK);
				c.set(arch, MASK);
				if (bay == 8) GraveStone.pendant(c, arch, 4);
			}
			if (edge == 3 && bay == 0) c.set(0, COLD);
			return;
		}
		if (x < 9 || z < 8) return;
		int row = (x - 9) / 12, aisle = (z - 8) / 12;
		int center = radius(15 + row * 12, 14 + aisle * 12);
		if (center < 44 || 15 + row * 12 > 93 || 14 + aisle * 12 > length - 16) return;
		int a = Math.abs((x - 9) % 12 - 6), b = (z - 8) % 12 - 6;
		int erosion = RealmLandscape.hash(dx < 0 ? -row : row, dz < 0 ? -aisle : aisle) & 7;
		c.set(0, seed % 5 == 0 ? Blocks.COARSE_DIRT : Blocks.SOUL_SOIL);
		if (a <= 2 && Math.abs(b) <= 4) {
			c.set(1, a == 2 || Math.abs(b) == 4 ? ASH : DARK);
			if (a < 2 && Math.abs(b) < 4) {
				if (b == 3) {
					int peak = erosion < 2 ? 2 : a == 0 ? 5 + erosion / 3 : 4;
					c.shaft(2, peak, a == 0 ? MASK : RIB);
					GraveStone.slab(c, peak + 1, CAP, false);
					if (a == 0 && erosion >= 3) c.set(4, COLD);
				} else if (erosion > 1 || b < 0) {
					GraveStone.slab(c, 2, CAP, false);
				}
			}
		}
	}

	private static void rotunda(CourtStone c, int dx, int dz, int r, boolean west, int seed) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int spoke = Math.min(Math.min(x, z), Math.abs(x - z));
		int rise = west ? 62 : 46;
		if (r >= 29 && r <= 33) {
			int low = spoke <= 6 ? 25 - spoke * spoke / 3 : 1;
			GraveStone.wall(c, low, rise, seed);
			c.set(low, MASK);
			c.set(28, SEAL);
			if (spoke >= 5 && spoke <= 9) {
				c.shaft(32, rise - 5 - Math.abs(spoke - 7) * 3, r == 31 ? HEAT : BLOOD);
			}
		}
		int post = radius(Math.min(x, z) - 13, Math.max(x, z) - 32);
		if (post <= 5) {
			GraveStone.column(c, post, 3, 1, rise);
			GraveStone.spire(c, post, 5, rise + 1, 28);
		}
		if (r <= 36) {
			int height = rise + 32 - r * r / 39;
			c.shaft(height - 3, height, spoke <= 1 || r % 8 == 0 ? RIB : west ? GLASS : BLOOD);
			if (r <= 6) GraveStone.spire(c, r, 6, rise + 32, 32);
			if (r <= 28) {
				c.set(0, r == 17 || r == 18 ? COLD : spoke <= 1 ? EMBER : DARK);
				if (r <= 10) {
					// A broken circle of stone chains pins a luminous reliquary under the cupola.
					int shell = 10 - r;
					c.set(1, MASK);
					GraveStone.slab(c, 2, CAP, false);
					c.shaft(18 - shell, 18 + shell, r % 3 == 0 ? INK : HEAT);
					if (r == 10 && spoke == 0) c.shaft(19, height - 4, Blocks.IRON_CHAIN);
				}
			}
		}
	}

	private static void tenements(CourtStone c, int dx, int dz, boolean south, boolean west) {
		int row = Math.floorDiv(dz + 28, 56), lot = Math.floorDiv(dx + 32, 64);
		if (Math.abs(row) > 1 || Math.abs(lot) > 2) return;
		int plot = RealmLandscape.hash(lot + (west ? 13 : 46), row + (south ? 86 : 8));
		int width = 11 + (plot & 7), length = 16 + (plot >>> 5 & 7);
		int across = dx - lot * 64 - (plot >>> 9 & 7) + 4;
		int depth = dz - row * 56;
		int x = Math.abs(across), z = Math.abs(depth);
		int height = 15 + (plot >>> 12 & 15);
		if (x > width + 3 || z > length + 3) return;
		if (lot == 0 && row == 0) {
			int r = radius(x, z);
			if (r <= 14) GloamingWalls.keep(c, across, depth, r, 13, south ? 116 : 86, plot);
			return;
		}
		int roof = height + width - x;
		boolean trim = z >= length || x == 0 || repeat(depth, 8) == 0;
		var roofBlock = (plot & 128) == 0 ? Blocks.DEEPSLATE_BRICK_STAIRS : Blocks.RED_NETHER_BRICK_STAIRS;
		c.shaft(roof, roof + 1, trim ? RIB : DARK);
		GraveStone.stair(c, roof + 2, trim ? STEP : roofBlock, across > 0 ? Direction.WEST : Direction.EAST, false);
		if (x > width || z > length) {
			if (x == 0 && z == length + 2) GraveStone.pendant(c, roof, width + 2);
			if (x == 5 && z == length + 2) {
				c.shaft(1, roof, RIB);
				c.set(4, MASK);
				c.set(10, SEAL);
			}
			return;
		}
		if (across == width - 4 && depth < -3 && depth >= -6) {
			c.shaft(1, roof + 7, BRICK);
			c.set(roof + 5, MASK);
			GraveStone.slab(c, roof + 8, CAP, false);
		} else if (z == length || x == width) {
			int bay = repeat(z == length ? x : depth, 8);
			int start = z == length && x <= 3 ? 10 - x : 1;
			c.shaft(start, roof, bay == 0 || x == width && z == length ? RIB : BRICK);
			c.set(start, MASK);
			for (int sill = 4; sill < roof - 6; sill += 9) {
				if (sill < start || bay < 2) continue;
				c.shaft(sill, sill + bay, bay == 3 ? HEAT : GLASS);
				c.set(sill + bay + 1, SEAL);
			}
		} else {
			c.set(0, x == 4 ? EMBER : Blocks.DARK_OAK_PLANKS);
			if (x == width - 1 && z < length - 2) {
				c.shaft(1, 2, Blocks.DARK_OAK_PLANKS);
				if (depth % 4 == 0) {
					c.set(3, across > 0 ? Blocks.CRAFTING_TABLE : Blocks.BOOKSHELF);
					c.set(4, HEAT);
				}
			}
			if (depth == 0 && x == 0) GraveStone.pendant(c, roof, width + 1);
			if (x == 7 && z <= 5) {
				c.set(1, BRICK);
				GraveStone.slab(c, 2, Blocks.DARK_OAK_SLAB, false);
			}
			if (x == 9 && z <= 5 && z % 2 == 1) {
				GraveStone.stair(c, 1, Blocks.DARK_OAK_STAIRS, across > 0 ? Direction.EAST : Direction.WEST, false);
			}
		}
	}
}
