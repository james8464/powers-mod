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

/** Twin gatehouses, stepped watch keeps, a processional entrance and a pair of continuous wall walks. */
final class GloamingWalls {
	private GloamingWalls() {}

	static void curtain(CourtStone c, int inside, int along, int gate, boolean alongX, int seed) {
		int d = Math.abs(inside);
		int bay = repeat(along - 12, 24);
		int turret = 92 + Math.floorDiv(along - 20, 144) * 144;
		int keep = Math.abs(along - turret);
		boolean stairs = alongX && Math.abs(along - 302) <= 5 && inside >= 4;
		int outer = Math.abs(gate - 36);
		int r = radius(inside, outer);
		if (r <= 19 && !stairs) {
			keep(c, inside, gate - 36, r, 18, along < 292 && alongX ? 145 : 118, seed);
			return;
		}
		int clearance = alongX ? BlackCitadel.roadDistance(turret)
				: Math.min(Math.abs(turret - BlackCitadel.PLAZA), Math.abs(turret - BlackCitadel.CHOIR));
		boolean beyondCorner = alongX ? turret > 1242 : turret < 446 || turret > 946;
		if (!beyondCorner && clearance > 74 && !stairs && radius(d, keep) <= 17) {
			keep(c, inside, keep, radius(d, keep), 16, alongX ? 81 : 99, seed);
			return;
		}
		if (gate <= 21 && d <= 16) gate(c, d, gate, alongX);
		if (gate > 16 && d <= 5) {
			// The lower gallery stays hollow. Cross-vaults carry the fighting walk.
			if (d >= 3 || bay == 0 && d >= 2) {
				GraveStone.wall(c, 1, 30, seed);
				c.set(3, INK);
				c.set(8, ASH);
				c.set(26, MASK);
				if (bay >= 7 && bay <= 9) {
					c.shaft(12, 20 - Math.abs(bay - 8) * 2, d == 4 ? COLD : GLASS);
					c.set(11, SEAL);
				}
			}
			c.shaft(29 - d, 32, DARK);
			c.set(31, RIB);
		}
		if (d <= 5) {
			c.set(32, d == 0 && bay % 4 == 0 ? COLD : BRICK);
			if (d == 5 && !stairs) {
				c.set(33, MASK);
				int tooth = repeat(along, 6);
				if (tooth < 2) {
					c.set(34, BRICK);
					GraveStone.slab(c, 35, CAP, false);
				} else {
					GraveStone.grate(c, 34, 35, alongX);
				}
			}
		}
		if (stairs) {
			if (inside > 5) {
				c.set(32, BRICK);
				GraveStone.slab(c, 31, CAP, true);
				if (inside % 12 <= 2) GraveStone.wall(c, 1, 30, seed);
				if (Math.abs(along - 302) == 5) GraveStone.grate(c, 33, 34, false);
			}
			return;
		}
		if (d >= 6 && d <= 12 && gate > 20) {
			var out = out(c, alongX, inside);
			if (bay <= 2) {
				int h = 42 - (d - 6) * 5 - 2 * bay;
				c.shaft(1, h, bay == 0 ? RIB : BRICK);
				c.set(5, MASK);
				c.set(h, SEAL);
				GraveStone.stair(c, h + 1, STEP, out.getOpposite(), false);
				if (bay == 0 && d == 6) {
					c.shaft(h + 2, h + 9, Blocks.DEEPSLATE_BRICK_WALL);
					c.set(h + 10, HEAT);
				}
			} else if (d == 6) {
				for (int sill : new int[]{3, 8, 26, 31}) {
					GraveStone.stair(c, sill, STEP, out.getOpposite(), true);
					GraveStone.stair(c, sill + 1, STEP, out.getOpposite(), false);
				}
				if (bay == 8) GraveStone.pendant(c, 26, 4);
			}
		}
		if (inside < -14 && inside > -30 && gate > 21) {
			// A molten moat under red glass, including the weirs beneath each main approach.
			int k = Math.abs(inside + 22);
			if (k == 7) {
				c.set(1, MASK);
				GraveStone.slab(c, 2, CAP, false);
			} else {
				c.set(-1, seed % 6 == 0 || bay <= 1 ? HEAT : Blocks.MAGMA_BLOCK);
				c.set(0, k == 0 ? BLOOD : GLASS);
				if (bay == 0 && k == 4) {
					c.shaft(1, 7, RIB);
					c.set(8, HEAT);
					c.set(9, SEAL);
				}
			}
		}
	}

	private static Direction out(CourtStone c, boolean alongX, int inside) {
		Direction front = alongX ? c.z() < 696 ? Direction.NORTH : Direction.SOUTH
				: c.x() < 8 ? Direction.WEST : Direction.EAST;
		return inside < 0 ? front : front.getOpposite();
	}

	private static void gate(CourtStone c, int d, int gate, boolean alongX) {
		int arc = 30 - gate * gate / 19;
		if (d <= 7) {
			c.shaft(gate >= 17 ? 1 : arc, 31, d == 7 ? RIB : BRICK);
			c.set(arc, MASK);
			if (d == 6 && gate < 15) GraveStone.grate(c, arc - (gate % 2 == 0 ? 3 : 1), arc, alongX);
			if (d == 7 && gate == 0) GraveStone.pendant(c, arc, 7);
		}
		if (d <= 11) {
			if (d >= 6) {
				int crown = 82 - gate;
				c.shaft(33, crown, DARK);
				for (int y = 38; y <= 70; y++) {
					int wheel = radius(gate, y - 54);
					if (wheel > 15) continue;
					double angle = Math.atan2(gate, y - 54);
					boolean spoke = Math.abs(Math.sin(angle * 8)) <= .21;
					c.set(y, wheel == 15 || wheel == 9 || spoke ? SEAL : wheel == 13 ? COLD
							: d == 8 ? HEAT : wheel > 10 ? GLASS : BLOOD);
				}
				if (gate < 4) c.set(54, INK);
				c.set(crown + 1, MASK);
				if (gate % 5 == 0) c.shaft(crown + 2, crown + 8, Blocks.POLISHED_BLACKSTONE_WALL);
			} else {
				c.shaft(74 - gate, 80 - gate, BRICK);
				if (gate == 0 && d == 0) GraveStone.pendant(c, 74, 30);
			}
		}
		if (d >= 8 && gate >= 14 && d + gate <= 36) {
			int pier = radius(d - 12, gate - 17);
			GraveStone.column(c, pier, 2, 1, 59);
			GraveStone.spire(c, pier, 4, 60, 37);
		}
	}

	static void keep(CourtStone c, int dx, int dz, int r, int width, int h, int seed) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int spoke = Math.min(x, z);
		int fluting = Math.min(spoke, Math.abs(x - z));
		boolean rib = fluting <= 1;
		boolean wall = r >= width - 4 && r <= width;
		if (wall) {
			int start = spoke <= 4 ? 16 - spoke : 1;
			GraveStone.wall(c, start, h, seed);
			if (rib) c.shaft(start, h, RIB);
			if (spoke <= 4) c.shaft(33, 44 - spoke, Blocks.AIR);
			for (int story = 1; story < h - 12; story += 24) {
				if (story < 45 && spoke <= 4) continue;
				c.set(story + 2, MASK);
				c.set(story + 3, INK);
				if (fluting >= 3 && fluting <= 5) {
					int peak = story + 19 - Math.abs(fluting - 4) * 4;
					c.shaft(story + 7, peak, r == width - 2 ? COLD : (story / 24) % 2 == 0 ? BLOOD : GLASS);
					c.set(peak + 1, SEAL);
				}
			}
		}
		if (r <= width) {
			for (int y = 32; y < h - 5; y += 24) {
				c.set(y, DARK);
				if (spoke > 4 && fluting <= 2) c.shaft(y - 3, y - 1, RIB);
			}
			if (r < width - 4 && r >= width - 9 && spoke > 5) {
				c.shaft(1, 3, DARK);
				if (fluting == 2) {
					c.shaft(4, 11, Blocks.BOOKSHELF);
					c.set(12, HEAT);
				} else if (fluting == 0) c.shaft(4, 30, RIB);
			}
			c.set(h, MASK);
		}
		if (r == width + 1) {
			for (int y = 15; y < h; y += 24) {
				if (spoke > 4 && y < h - 15) GraveStone.slab(c, y, CAP, true);
			}
		}
		if (r <= width + 1) {
			int height = Math.min(75, 3 * width);
			GraveStone.spire(c, r, width + 1, h + 1, height);
			if (r == 0) GraveStone.pendant(c, 32, 14);
			if (width >= 16) {
				// Four subsidiary needles and an open bell stage break the outline of the high keeps.
				int turret = radius(Math.max(x, z) - width + 4, spoke);
				if (turret <= 5) {
					GraveStone.column(c, turret, 3, h - 16, 27);
					GraveStone.spire(c, turret, 5, h + 12, width == 31 ? 32 : 22);
				}
				if (r >= width - 4 && r <= width && fluting >= 2 && h > 95) {
					int window = Math.min(fluting - 2, 4);
					c.shaft(h - 15, h - 8 + window, Blocks.AIR);
					c.set(h - 16, MASK);
					c.set(h - 7 + window, SEAL);
					if (window == 0) c.shaft(h - 15, h - 8, RIB);
				}
				if (r <= 4 && h > 95) {
					c.shaft(h - 14 + r, h - 12, r == 0 ? HEAT : SEAL);
					if (r == 0) c.shaft(h - 11, h - 1, Blocks.IRON_CHAIN);
				}
			}
		}
	}
}
