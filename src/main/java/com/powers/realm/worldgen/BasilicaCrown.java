package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.BasilicaCraft.BLACK;
import static com.powers.realm.worldgen.BasilicaCraft.BONE;
import static com.powers.realm.worldgen.BasilicaCraft.CHAIN;
import static com.powers.realm.worldgen.BasilicaCraft.CLEAR;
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
import static com.powers.realm.worldgen.BasilicaCraft.TRIM;
import static com.powers.realm.worldgen.BasilicaCraft.VEIN;
import static com.powers.realm.worldgen.BasilicaCraft.arch;
import static com.powers.realm.worldgen.BasilicaCraft.ashlar;
import static com.powers.realm.worldgen.BasilicaCraft.finial;
import static com.powers.realm.worldgen.BasilicaCraft.lancet;
import static com.powers.realm.worldgen.BasilicaCraft.pier;
import static com.powers.realm.worldgen.BasilicaCraft.pinnacle;
import static com.powers.realm.worldgen.BasilicaCraft.shrine;
import static com.powers.realm.worldgen.BasilicaCraft.stair;
import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;

/** Three carved fronts and the lantern above the crossing. Coordinates above the nave floor. */
final class BasilicaCrown {
	private BasilicaCrown() {}

	/** The recessed oculus is sandwiched between two independently carved faces. */
	private static void rose(CourtStone c, int u, int layer, int petals) {
		for (int v = -27; v <= 27; v++) {
			int r = radius(u, v);
			if (r > 27) continue;
			int y = 80 + v;
			int depth = Math.abs(layer);
			if (r >= 23) {
				if (depth <= (r == 25 ? 6 : r == 23 ? 3 : 4)) {
					c.set(y, switch (r) {
						case 23 -> BONE;
						case 25 -> KNOT;
						case 27 -> DUSK;
						default -> BLACK;
					});
				}
				continue;
			}
			if (depth > 2) continue;
			// Fold each sector to a single petal, then inscribe a circular foil in its head.
			double sector = 2 * Math.PI / petals;
			double angle = Math.IEEEremainder(Math.atan2(u, v), sector);
			double distance = Math.hypot(u, v);
			double lateral = Math.abs(Math.sin(angle) * distance);
			double length = Math.cos(angle) * distance;
			int foil = (int) Math.round(Math.hypot(lateral, length - 17));
			int rim = petals == 12 ? 4 : 5;
			boolean bar = r == 5 || r == 21 || r > 5 && (foil == rim ||
					(length < 15 && lateral > distance * Math.sin(sector / 2) - 0.8));
			boolean heart = r <= 1 || r == 3;
			boolean lit = heart || foil <= 1 || r == 22 || r >= 8 && r <= 12 && lateral < 1;
			if (bar && depth <= 1) c.set(y, r == 5 || r == 21 ? KNOT : BONE);
			else if (depth == 0) c.set(y, lit ? LAMP : r <= 4 || foil == rim - 1 || r == 7 ? RUBY : GLASS);
			else if (depth == 1 && lit) c.set(y, heart || r == 22 ? RUBY : CLEAR);
			else if (depth == 2 && (r == 5 || r == 21)) c.set(y, BLACK);
		}
	}

	/** Positive depth looks out onto the square. Setbacks expose four carved archivolts. */
	static void porch(CourtStone c, int u, int depth, Direction inward, boolean north) {
		if (u >= 34 || depth < -3 || depth > 16) return;
		int top = 134 - u;
		int throat = 10 + Math.max(0, depth) / 2;
		int crown = u <= throat ? 17 + arch(u, throat + 1, 20 + throat - 10) : 0;
		if (depth <= 3) {
			// The rose is a real hole through seven courses of wall.
			int slit = u < 27 ? (int) Math.sqrt(27 * 27 - u * u) : 0;
			ashlar(c, crown + 1, 79 - slit, BLACK);
			ashlar(c, 81 + slit, top, STONE);
			if (u > 27) c.set(80, BLACK);
			if (crown > 0) c.set(crown + 1, BONE);
			c.set(49, DUSK);
			c.set(51, KNOT);
			if (u <= 25) c.set(108, KNOT);
			int light = repeat(u, 6);
			if (light <= 2 && u < 18) lancet(c, light, 2, 110, top - 9, depth);
		}
		if (u <= 27 && depth <= 6) rose(c, u, depth, north ? 12 : 8);
		if (depth == 4 || depth == 5) {
			stair(c, 48, TRIM, inward, true);
			c.set(49, depth == 4 ? KNOT : DUSK);
			stair(c, 50, RIM, inward, false);
			if (u > 26 && u < 34) lancet(c, Math.abs(u - 30), 3, 58, 86, depth - 4);
		}
		if (depth <= 7) {
			c.shaft(top - 2, top, BLACK);
			c.set(top + 1, depth == 7 ? KNOT : LEAD);
			c.set(top + 2, Blocks.DEEPSLATE_TILE_SLAB);
			if (depth == 6 && u % 5 == 0) finial(c, top + 3, u == 0 ? 17 : 6);
		}
		if (depth < 4) return;
		if (depth <= 11 && u <= 20) {
			int gable = 51 - u;
			int lip = throat + 1;
			boolean bevel = depth % 2 == 0;
			if (u <= lip) {
				c.shaft(crown + 1, Math.max(gable, crown + 3), bevel ? FLUTE : BLACK);
				c.set(crown + 1, bevel ? KNOT : DUSK);
				if (u == lip) c.set(7, BONE);
			} else ashlar(c, 1, gable, BLACK);
			if (depth == 11) {
				c.set(gable, BONE);
				c.set(gable + 1, KNOT);
				if (u == 0) finial(c, gable + 2, 8);
			}
		}
		int buttress = radius(u - 24, depth - 8);
		if (buttress <= 5) {
			pier(c, u - 24, depth - 8, 0, 32);
			pinnacle(c, buttress, 33, 5, 23);
		}
		if (depth >= 12 && depth <= 16 && u >= 18 && u <= 30) {
			int r = radius(u - 24, depth - 14);
			if (r <= 2) shrine(c, r, 0);
		}
	}

	static void belfry(CourtStone c, int dx, int dz, boolean north, Direction inward) {
		int x = Math.abs(dx), z = Math.abs(dz);
		int edge = Math.max(x, z), along = Math.min(x, z);
		int high = north ? 137 : 111;
		int spring = high - 22;
		int corner = radius(x - 15, z - 15);
		if (edge <= 17) {
			if (edge >= 14) {
				int low = z >= 14 && x < 8 ? 14 + arch(x, 8, 14) : 0;
				int silhouette = along >= 8 ? spring + 13 : spring + arch(along, 8, 13);
				ashlar(c, low + 1, 38, BLACK);
				ashlar(c, 39, spring - 14, STONE);
				ashlar(c, Math.min(high, silhouette + 1), high, BLACK);
				if (low > 0) {
					c.set(low + 1, KNOT);
					c.set(low + 2, BONE);
				}
				if (along >= 8) c.shaft(spring - 13, high, FLUTE);
				int opening = Math.abs(along - 5);
				if (opening <= 4) lancet(c, opening, 4, 51, spring - 27, edge - 15);
				if (along < 8) c.set(silhouette + 1, KNOT);
				c.set(38, BONE);
				c.set(40, DUSK);
			}
			c.shaft(41, 43, BLACK);
			c.shaft(spring - 15, spring - 13, BLACK);
			c.shaft(high, high + 2, BLACK);
			if (edge == 17) c.set(high + 1, KNOT);
			if (edge <= 6) bell(c, radius(x, z), high);
		}
		if (edge == 18) {
			for (int y = 43; y <= high; y += spring - 56) {
				c.set(y - 2, DUSK);
				c.set(y - 1, along % 4 == 0 ? KNOT : BONE);
				c.set(y, Blocks.POLISHED_BLACKSTONE_SLAB);
			}
			if (along == 0 || along == 10) {
				c.shaft(1, spring - 14, FLUTE);
				c.set(40, KNOT);
				c.set(48, LAMP);
				c.set(spring - 16, KNOT);
				c.set(spring - 15, LAMP);
			}
		}
		if (corner <= 4) {
			int height = high + 7 - corner;
			ashlar(c, 1, height, x == 15 || z == 15 ? BLACK : STONE);
			c.shaft(1, 8 - corner, BLACK);
			c.set(9 - corner, BONE);
			c.set(40, KNOT);
			c.set(43, DUSK);
			c.set(spring - 14, KNOT);
			pinnacle(c, corner, height + 1, 4, north ? 28 : 18);
		}
		if (edge <= 14) needle(c, x, z, high + 3, 14, north ? 77 : 53);
		if (dz >= 18 && dz <= 21 && x < 12) {
			int lip = 36 - x;
			c.shaft(x >= 9 ? 1 : 15 + arch(x, 9, 16), lip, BLACK);
			c.set(lip + 1, BONE);
			stair(c, lip + 2, TRIM, inward, false);
		}
	}

	private static void bell(CourtStone c, int r, int high) {
		if (r == 0) {
			c.shaft(high - 14, high - 1, CHAIN);
			c.shaft(high - 31, high - 16, FLUTE);
			c.set(high - 32, VEIN);
		}
		if (r <= 3) c.shaft(high - 17, high - 15, Blocks.RAW_GOLD_BLOCK);
		if (r >= 3 && r <= 6) {
			int start = high - 21 - r;
			c.shaft(start, start + (r == 3 ? 8 : 2), Blocks.CUT_COPPER.waxed().exposed());
			c.set(start, Blocks.GOLD_BLOCK);
		}
	}

	private static void needle(CourtStone c, int x, int z, int base, int width, int height) {
		int major = Math.max(x, z), minor = Math.min(x, z);
		int q = Math.max(major, (7 * (x + z) + 5) / 10);
		if (q > width) return;
		boolean seam = Math.abs(2 * major - 5 * minor) <= 2;
		int y = base + height * (width - q) / width;
		int thickness = height / width + 3;
		c.shaft(Math.max(base, y - thickness), y, seam ? FLUTE : LEAD);
		if (seam) c.set(y + 1, q % 4 == 0 ? KNOT : STONE);
		if (q == 0) finial(c, y + 1, 12);
		if (q == width && minor == 0) finial(c, y + 2, 8);
	}

	/** An annular curb joins the eight sides of the drum to four square crossing arches. */
	static void crossing(CourtStone c, int x, int z) {
		int major = Math.max(x, z), minor = Math.min(x, z);
		int diagonal = (7 * (x + z) + 5) / 10;
		int q = Math.max(major, diagonal);
		int u = major >= diagonal ? minor : (7 * (major - minor) + 5) / 10;
		if (q >= 26) {
			int arch = 66 + arch(minor, 32, 42);
			if (major >= 30 || diagonal >= 30) ashlar(c, arch, 121, STONE);
			if (major >= 30) c.set(arch, BONE);
			c.shaft(120, 125, BLACK);
			if (q <= 30) {
				ashlar(c, 126, 159, STONE);
				if (u <= 8) lancet(c, Math.abs(u - 4), 4, 129, 145, q - 28);
				if (u == 10) c.shaft(126, 158, FLUTE);
				c.set(156, KNOT);
				c.set(160, BONE);
			} else if (q == 31) {
				c.set(127, DUSK);
				c.set(157, DUSK);
				c.shaft(158, 160, BLACK);
			}
		}
		int corner = radius(major - 28, minor - 28);
		if (corner <= 4) {
			ashlar(c, 121, 147, BLACK);
			pinnacle(c, corner, 148, 4, 28);
		}
		if (q <= 30) needle(c, x, z, 161, 30, 78);
		chandelier(c, x, z, q);
	}

	private static void chandelier(CourtStone c, int x, int z, int q) {
		int r = radius(x, z);
		boolean chain = x == 0 || z == 0 || x == z;
		if (r > 16) return;
		if (chain && (r == 15 || r == 16 && x == z))
			c.shaft(50, 161 + 78 * (30 - q) / 30, CHAIN);
		if (r >= 14 || r == 8 || r == 9) {
			int y = r <= 9 ? 39 : 49;
			c.set(y, DUSK);
			c.set(y + 1, r == 15 || r == 8 ? VEIN : BLACK);
			if (chain || (x + z) % 5 == 0) {
				c.shaft(y - 5, y - 1, CHAIN);
				c.set(y - 6, LAMP);
				c.set(y - 7, RUBY);
				c.shaft(y + 2, y + 4, SPIKE);
				c.set(y + 5, LAMP);
			}
		}
		if ((chain || Math.abs(x - z) == 1) && r < 15) {
			int y = 33 + r;
			c.shaft(y, y + 2, DUSK);
			if (r == 0) {
				c.shaft(21, 239, CHAIN);
				c.set(20, LAMP);
				c.set(19, RUBY);
			}
		}
	}
}
