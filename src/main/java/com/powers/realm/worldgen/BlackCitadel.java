package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;
import static com.powers.realm.worldgen.GraveStone.ASH;
import static com.powers.realm.worldgen.GraveStone.BRICK;
import static com.powers.realm.worldgen.GraveStone.CAP;
import static com.powers.realm.worldgen.GraveStone.COLD;
import static com.powers.realm.worldgen.GraveStone.DARK;
import static com.powers.realm.worldgen.GraveStone.EMBER;
import static com.powers.realm.worldgen.GraveStone.HEAT;
import static com.powers.realm.worldgen.GraveStone.INK;
import static com.powers.realm.worldgen.GraveStone.MASK;
import static com.powers.realm.worldgen.GraveStone.RIB;
import static com.powers.realm.worldgen.GraveStone.SEAL;
import static com.powers.realm.worldgen.GraveStone.STEP;

/** The Court's two flanking roads end at the Gloaming, a walled city built around the Black Basilica. */
final class BlackCitadel {
	static final int HALF_WIDTH = 1328;
	static final int NORTH = 360;
	static final int SOUTH = 1032;
	static final int BRIDGE = 233;
	static final int PLAZA = 468;
	static final int CHOIR = 756;
	private static final int WALL = 1292;

	private BlackCitadel() {}

	static boolean place(RealmLandscape land, int x, int z) {
		if (z < 8 || z > SOUTH || x < 8 - HALF_WIDTH || x > 8 + HALF_WIDTH) return false;
		int u = Math.abs(x - 8);
		var c = new CourtStone(land, x, z);
		if (z < NORTH) {
			int edge = Math.abs(u - BRIDGE);
			if (edge > 13 || z < 54 && edge > 6) return false;
			bridge(c, edge, z);
			return true;
		}
		int seed = RealmLandscape.hash(x, z);
		int north = z - 396, south = 996 - z, side = WALL - u;
		int depth = Math.min(north, south);
		int wall = Math.min(side, depth);
		int road = roadDistance(u);
		int lane = Math.min(road, Math.min(Math.abs(z - PLAZA), Math.abs(z - CHOIR)));
		c.foundation(floor(seed, x, z, lane, wall));
		if (u <= 192 && Math.abs(z - CHOIR) <= 224) {
			BlackBasilica.paint(c, x - 8, z - CHOIR);
			return true;
		}
		if (u <= 208 && z >= 981 && z <= 991) return true;
		// The four bastions meet both curtains, without a seam at their diagonals.
		int corner = radius(side, depth);
		if (corner <= 32) {
			GloamingWalls.keep(c, side, depth, corner, 31, z < 700 ? 128 : 156, seed);
			return true;
		}
		if (wall < 31) {
			if (side < depth) {
				int gateway = Math.min(Math.abs(z - PLAZA), Math.abs(z - CHOIR));
				GloamingWalls.curtain(c, side, z, gateway, false, seed);
			} else {
				GloamingWalls.curtain(c, depth, u, road, true, seed);
			}
			return true;
		}
		if (stairs(c, u, north, south)) return true;
		if (z < 512) {
			precinct(c, u, z, road, seed);
		} else if (Math.abs(z - CHOIR) <= 35) {
			choir(c, u, z, road);
		} else if (u >= 198) {
			GloamingWards.paint(c, u, z, road, seed);
		}
		return true;
	}

	static int roadDistance(int u) {
		return Math.min(Math.min(u, Math.abs(u - BRIDGE)),
				Math.min(Math.abs(u - 512), Math.min(Math.abs(u - 864), Math.abs(u - 1152))));
	}

	private static Block floor(int seed, int x, int z, int lane, int wall) {
		if (lane < 9) {
			int diamond = repeat(x - 8, 12) + repeat(z - PLAZA, 12);
			if (lane == 8 || diamond == 4) return INK;
			if (lane == 7 || diamond == 3) return MASK;
			if (diamond == 0 || lane == 0 && diamond == 6) return COLD;
			if (diamond == 1) return SEAL;
			return lane <= 2 ? EMBER : DARK;
		}
		if (wall <= -23) return seed % 5 == 0 ? Blocks.SMOOTH_BASALT : Blocks.BLACKSTONE;
		int weave = Math.abs(repeat(x - 8, 16) - repeat(z, 16));
		return weave == 0 ? SEAL : weave == 1 ? INK : weave == 8 ? MASK : GraveStone.masonry(seed, 3);
	}

	private static void bridge(CourtStone c, int edge, int z) {
		int span = repeat(z - 62, 36);
		if (z < 54) {
			c.foundation(edge <= 4 ? RealmAvenues.paving(c.land().p, z - 8, edge) : BRICK);
			if (edge > 4 && z > 15) GraveStone.slab(c, 1, CAP, false);
			return;
		}
		c.set(-17, Blocks.BEDROCK);
		c.shaft(-16, -15, Blocks.BLACKSTONE);
		c.set(-14, Blocks.OBSIDIAN);
		int rise = Math.max(0, 18 - span);
		int arch = -3 - rise * rise / 26;
		if (edge <= 9) {
			if (edge >= 7) c.shaft(arch, -2, RIB);
			c.shaft(-2, -1, BRICK);
			c.set(0, edge == 0 ? EMBER : edge == 7 ? MASK : edge % 3 == 2 ? BRICK : DARK);
		}
		if (edge == 9) {
			if (span == 0 || span == 9 || span == 18) {
				c.set(1, MASK);
				c.set(2, COLD);
				GraveStone.slab(c, 3, CAP, false);
			} else GraveStone.grate(c, 1, 1, false);
		}
		int pier = radius(edge - 10, span);
		if (pier <= 3) {
			c.shaft(-14, 0, BRICK);
			GraveStone.column(c, pier, 1, 1, 20);
			GraveStone.spire(c, pier, 3, 22, 14);
		}
		if (span <= 1 && edge < 10) {
			int y = 31 - edge * edge / 11;
			c.shaft(y, y + 2, span == 0 ? RIB : MASK);
			if (span == 0 && edge == 0) GraveStone.pendant(c, y, 13);
		}
	}

	// Paired runs climb from street level to the embattled walk. Visitors can cross each curtain on foot.
	private static boolean stairs(CourtStone c, int u, int north, int south) {
		int across = Math.abs(u - 302);
		int end = Math.min(north, south);
		if (across > 5 || end < 31 || end > 62) return false;
		int h = 63 - end;
		if (across == 5) {
			c.shaft(1, h, BRICK);
			c.set(h + 1, MASK);
		} else {
			c.shaft(1, h - 1, DARK);
			GraveStone.stair(c, h, STEP, north < south ? Direction.NORTH : Direction.SOUTH, false);
		}
		return true;
	}

	private static void precinct(CourtStone c, int u, int z, int road, int seed) {
		int dz = Math.abs(z - PLAZA);
		if (road <= 9 || dz <= 9) return;
		if (dz == 12) {
			if (u % 12 == 0) {
				c.shaft(1, 3, RIB);
				c.set(4, HEAT);
				GraveStone.slab(c, 5, CAP, false);
			} else GraveStone.slab(c, 1, CAP, false);
		}
		if (dz <= 12) return;
		int center = 52 + Math.floorDiv(u - 14, 76) * 76;
		if (roadDistance(center) < 26 || center > 1248 || Math.abs(center - 302) < 19) return;
		int axis = Math.abs(u - center);
		int distance = radius(axis, dz - 26);
		if (distance <= 13) {
			if (distance >= 10) {
				c.set(1, distance == 12 ? SEAL : BRICK);
				if (distance == 11) GraveStone.slab(c, 2, CAP, false);
			} else {
				c.set(0, seed % 7 == 0 ? HEAT : INK);
				c.set(1, Blocks.STAINED_GLASS.red());
			}
			if (distance <= 4) {
				GraveStone.column(c, distance, 2, 2, 9);
				int top = 15 + (4 - distance) * 8;
				c.shaft(12, top, distance == 1 ? EMBER : INK);
				c.set(top + 1, COLD);
			}
		}
	}

	private static void choir(CourtStone c, int u, int z, int road) {
		int d = Math.abs(z - CHOIR);
		// Each end of a bay meets stone rather than landing in a cross street.
		int offset = u < 372 ? 217 : u < 688 ? 496 : u < 1008 ? 848 : 1136;
		int step = repeat(u - offset, 32);
		int column = radius(d - 23, step);
		GraveStone.column(c, column, 3, 1, 49);
		int high = 80 - d - d * d / 65;
		if (d <= 26) {
			c.set(high - 1, step <= 2 || d == 0 ? SEAL : Blocks.STAINED_GLASS.gray());
			GraveStone.stair(c, high, STEP, z < CHOIR ? Direction.SOUTH : Direction.NORTH, false);
			if (step <= 1) {
				int bottom = 69 - d * d / 21;
				c.shaft(bottom, high - 2, step == 0 ? RIB : DARK);
				if (d == 0 && step == 0) GraveStone.pendant(c, bottom, 27);
			}
		}
		if (d >= 20 && d <= 26) {
			int lintel = 48 - (16 - step) * (16 - step) / 11;
			c.shaft(lintel, high, d == 23 ? RIB : BRICK);
			c.set(lintel, MASK);
			c.set(lintel + 2, COLD);
			if (step == 16 && road > 10) GraveStone.pendant(c, lintel, 6);
		}
		if (column <= 5) GraveStone.spire(c, column, 5, 50, step == 0 ? 29 : 21);
		if (d == 31 && road > 10 && step > 4) {
			c.set(1, BRICK);
			c.set(2, SEAL);
			if (step == 16) c.set(3, HEAT);
		}
	}
}
