package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CourtStone.radius;
import static com.powers.realm.worldgen.CourtStone.repeat;

/** A continuous 2,110-block solar arcade with a nave, twin galleries and a coronation hall on its north axis. */
final class DawnPalace {
	private static final Block GOLD = Blocks.GOLD_BLOCK;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block INLAY = Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block GLASS = Blocks.STAINED_GLASS.lightBlue();
	private static final Block SUN = Blocks.OCHRE_FROGLIGHT;
	private static final Block SHADE = Blocks.DARK_PRISMARINE;
	private static final int RING = 1032;

	private DawnPalace() {}

	static boolean place(RealmLandscape land, int x, int z, int u, int v) {
		if (v >= 49 && v <= 1008 && u <= 135) {
			var c = new CourtStone(land, x, z);
			int dz = Math.abs(v - 312);
			if (v < 140 && u > 45 + (v - 49) || v > 496 && u > 55) return false;
			int diamond = repeat(u, 16) + repeat(v - 8, 16);
			int r = radius(u, dz);
			c.foundation(u < 6 ? u == 5 ? GOLD : u == 0 && v % 6 == 0 ? SUN : Blocks.DYED_TERRACOTTA.blue()
					: r < 96 ? wheel(r, u, dz)
					: diamond == 0 ? SUN : diamond == 1 ? GOLD : diamond == 6 ? INLAY
					: diamond < 6 ? IVORY : Blocks.QUARTZ_BRICKS);
			if (r <= 97) hall(c, r, u, dz, v, Math.abs(x-8)==u ? x-8 : x-SovereignCourt.X);
			else if (u > 93) {
				if (v >= 148 && v <= 456) gallery(c, u - 114, v);
			} else {
				int bay = repeat(v - 74, 44);
				if (u <= 41) avenue(c, u, bay, v);
				else if (v < 486) pool(c, u, v);
			}
			return true;
		}
		int d2 = u * u + v * v;
		if (Math.abs(v) > 1055 || u > 1055 || d2 < 1009 * 1009 || d2 > 1055 * 1055) return false;
		var c = new CourtStone(land, x, z);
		int radial = radius(u, v) - RING;
		// Measure angles in bays so every corner closes exactly on the next gate.
		double bays = Math.atan2(u, Math.abs(v)) * (96 / Math.PI);
		int along = (int) Math.round((bays - Math.rint(bays)) * 34);
		int number = (int) Math.round(bays);
		peristyle(c, radial, Math.abs(along), number);
		return true;
	}

	private static Block wheel(int r, int x, int z) {
		if (r == 0) return SUN;
		int rays = Math.abs((int) Math.round(Math.sin(Math.atan2(x, z) * 12) * r / 5));
		if (r % 19 == 0 || rays == 0) return GOLD;
		if (r % 19 == 1) return SHADE;
		if (rays == 1) return SUN;
		return r % 19 <= 5 ? INLAY : IVORY;
	}

	private static void column(CourtStone c, int d, int h, int width) {
		if (d > width + 2) return;
		if (d <= width) {
			c.shaft(1, h, d == width ? Blocks.QUARTZ_PILLAR : IVORY);
			for (int y = 8; y < h - 5; y += 16) {
				c.set(y, GOLD);
				c.set(y + 1, INLAY);
			}
		}
		for (int i = 0; i <= 2; i++) {
			if (d > width + 2 - i) continue;
			c.set(i + 1, i == 1 ? INLAY : GOLD);
			c.set(h - i, i == 1 ? SUN : GOLD);
		}
	}

	private static void pinnacle(CourtStone c, int d, int base, int rise) {
		if (d > 7) return;
		int h = base + (7 - d) * rise / 7;
		c.shaft(base, h, d % 3 == 1 ? GOLD : d == 3 ? SUN : IVORY);
		c.set(h, GOLD);
		c.set(h + 1, SUN);
		if (d == 0) c.shaft(h + 2, h + 8, Blocks.END_ROD);
	}

	private static void peristyle(CourtStone c, int radial, int a, int n) {
		int d = Math.abs(radial), pier = radius(d - 14, a);
		boolean great = n % 6 == 0;
		int h = great ? 64 : 37;
		c.foundation(d == 20 ? GOLD : d < 4 ? a % 7 == 0 ? SUN : IVORY
				: repeat(a + d, 8) == 1 ? INLAY : Blocks.QUARTZ_BRICKS);
		column(c, pier, h, great ? 5 : 3);
		int vault = 34 - (17 - a) * (17 - a) / 32;
		if (d >= 11 && d <= 17) {
			c.shaft(vault, 38, d == 14 ? INLAY : IVORY);
			c.set(vault, GOLD);
			c.set(37, SUN);
			c.set(39, GOLD);
			if (d == 11 || d == 17) {
				// Carved, backlit tracery above each arch.
				c.set(vault + 1, SHADE);
				int medallion = Math.abs(a - 9) + Math.abs(vault - 33);
				if (medallion <= 5) c.set(36, medallion == 4 ? GOLD : INLAY);
				if (a == 17) c.shaft(vault - 5, vault - 1, Blocks.END_ROD);
			}
		}
		if (d <= 18) {
			int rise = 41 + (324 - d * d) / 24;
			c.set(rise - 1, a <= 1 || d == 0 ? SUN : GLASS);
			c.set(rise, a <= 1 || d == 18 ? GOLD : d % 5 == 0 ? IVORY : GLASS);
			if (a <= 1) c.shaft(rise - 4, rise - 2, INLAY);
			if (d == 0) c.set(rise + 1, GOLD);
		}
		if (great) pinnacle(c, pier, h, n % 12 == 0 ? 61 : 32);
		if (d >= 6 && d <= 9 && a <= 10) {
			int leaf = Math.abs(a - 5);
			c.set(1, d == 6 || d == 9 || a == 10 ? Blocks.QUARTZ_SLAB : SHADE);
			if ((d == 7 || d == 8) && a < 10) {
				c.set(2, leaf == 0 ? SUN : Blocks.MOSS_BLOCK);
				if (leaf <= 1) c.set(3, leaf == 0 ? Blocks.LANTERN : Blocks.MOSS_BLOCK);
			}
		}
		if (d == 21 && a > 6) c.set(1, a == 12 ? SUN : Blocks.QUARTZ_SLAB);
	}

	private static void avenue(CourtStone c, int u, int bay, int v) {
		int pier = radius(u - 24, bay);
		int height = v < 225 || v > 402 && v < 512 ? 54 : 35;
		column(c, pier, height, 4);
		pinnacle(c, pier, height, height / 2);
		if (u >= 21 && u <= 27) {
			int arch = height - 15 - (22 - bay) * (22 - bay) / 33;
			c.shaft(arch, height - 2, IVORY);
			c.set(arch, GOLD);
			c.set(arch + 2, INLAY);
			c.set(height - 1, SHADE);
			c.set(height, GOLD);
			if (bay == 22) c.shaft(arch - 3, arch + 1, SUN);
		}
		if (u < 22 && bay <= 2) {
			int roof = height + 12 - u * u / 29;
			c.shaft(roof - 1, roof + 1, bay == 2 ? GOLD : IVORY);
			c.set(roof - 2, SUN);
			if (u == 0 && bay == 0) {
				c.shaft(roof - 15, roof - 3, Blocks.END_ROD);
				c.shaft(roof - 18, roof - 16, SUN);
			}
		}
		if (u > 9 && u < 15 && bay > 4) {
			c.set(0, u == 10 || u == 14 ? GOLD : Blocks.SEA_LANTERN);
			c.set(1, u == 10 || u == 14 ? Blocks.QUARTZ_SLAB : GLASS);
		}
	}

	private static void pool(CourtStone c, int u, int v) {
		int d = radius(u - 66, repeat(v - 120, 76));
		if (d > 23) return;
		c.set(0, d < 20 ? Blocks.PRISMARINE_BRICKS : GOLD);
		c.set(1, d < 20 ? GLASS : d == 22 ? INLAY : Blocks.QUARTZ_SLAB);
		if (d == 19) c.set(0, SUN);
		if (d <= 7) {
			c.shaft(2, 10 - d, d % 2 == 0 ? GOLD : IVORY);
			c.set(11 - d, SUN);
			c.shaft(12 - d, 14 + (7 - d) * 2, GLASS);
		}
	}

	private static void gallery(CourtStone c, int dx, int v) {
		int d = Math.abs(dx), bay = repeat(v - 180, 24);
		column(c, radius(d - 13, bay), 44, 3);
		if (d > 17) return;
		int top = 45 + (289 - d * d) / 18;
		c.shaft(top - 1, top, bay == 0 || d == 0 ? GOLD : GLASS);
		if (d == 13) {
			c.shaft(31 - (12 - bay) * (12 - bay) / 16, 44, INLAY);
			c.set(43, GOLD);
		}
		if (d == 11 && bay >= 4 && v % 48 > 24) {
			c.shaft(1, 6, Blocks.BOOKSHELF);
			c.set(7, GOLD);
		}
	}

	// Eight ceremonial masks face the blue aisle. Their eyes line up with the beams in the cupola.
	private static void regalia(CourtStone c, int x, int z, int r, int rib, int signedX) {
		if (r < 23) {
			int equator = 95;
			int h = (int) Math.round(Math.sqrt(Math.max(0, 144 - r * r)));
			if (r <= 12) c.shaft(equator - h, equator + h, r <= 7 ? SUN : Blocks.STAINED_GLASS.yellow());
			if (r == 16 || r == 20) {
				int tilt = signedX / (r == 16 ? 2 : -2);
				c.shaft(equator + tilt, equator + tilt + 1, GOLD);
			}
			if (r == 0) c.shaft(equator + 12, 161, Blocks.IRON_CHAIN);
		}
		if (r >= 31 && r <= 66 && Math.abs(x - 39) <= 8) {
			// Four pairs of robed sentries with fluted skirts and forward-pointing swords.
			int along = Math.abs(z - (z < 27 ? 17 : 38));
			if (along <= 8) {
				int side = x - 39, d = Math.max(Math.abs(side), along);
				c.shaft(1, 3, d == 8 ? SHADE : IVORY);
				c.set(4, d == 8 || d == 5 ? GOLD : INLAY);
				if (d <= 6) {
					c.shaft(5, 19 - d, along % 3 == 0 ? INLAY : IVORY);
					c.set(5, GOLD);
				}
				if (Math.abs(side) <= 3 && along <= 4) {
					c.shaft(12, 29, side < -1 ? GOLD : IVORY);
					c.set(17, SHADE);
					c.set(24, INLAY);
					if (along <= 3) {
						c.shaft(30, 36, along == 3 ? GOLD : IVORY);
						if (side == -3 && along == 1) c.set(33, SUN);
						if (along == 3 || side == -3) c.shaft(37, along == 2 ? 40 : 38, GOLD);
					}
				}
				if (along >= 5 && along <= 6 && side >= -6 && side <= 3) {
					c.shaft(21, 24, GOLD);
					if (side > -2) c.shaft(25, 29, IVORY);
					if (side == -6) {
						c.shaft(6, 20, SUN);
						c.shaft(25, 27, SHADE);
					}
				}
				if (side == 4 && along < 5) c.shaft(6, 26, Blocks.WOOL.blue());
			}
		}
		if (r == 68 && rib <= 6) {
			// Long swallowtails suspended from the inner rail.
			int hem = 28 + Math.abs(rib - 5);
			if (x < 9 || z < 9) return;
			c.shaft(hem, 66, rib == 6 ? GOLD : Blocks.WOOL.blue());
			for (int y = hem; y <= 66; y++) {
				int ray = rib + Math.abs(y - 49);
				if (ray == 4 || ray == 1 || y == 65) c.set(y, GOLD);
				if (ray == 0) c.set(y, SUN);
			}
			if (rib == 0) c.shaft(67, 132, Blocks.IRON_CHAIN);
		}
	}

	// The throne backs onto a folded blue apse. Seven pairs of raised feathers meet a broken halo.
	private static void apse(CourtStone c, int x, int depth) {
		int plane = 37 - x * x / 135;
		int offset = plane - depth;
		if (Math.abs(offset) > 6) return;
		int arch = 76 - x * x / 72;
		int flute = repeat(x, 8);
		if (offset == 0 || offset == -1) {
			c.shaft(1, arch, flute == 0 ? Blocks.QUARTZ_PILLAR : flute == 1 ? SHADE : Blocks.WOOL.blue());
			c.shaft(1, 5, INLAY);
			c.set(6, GOLD);
			c.set(8, SUN);
			c.set(arch, GOLD);
			c.set(arch - 1, SUN);
		}
		if (offset < 1) return;
		if (flute == 0 && offset <= 2) {
			c.shaft(1, 11, Blocks.QUARTZ_PILLAR);
			c.shaft(12, 14, GOLD);
			c.set(15, SUN);
		}
		if (offset <= 2 && x >= 46) {
			c.shaft(1, arch, x % 2 == 0 ? INLAY : GOLD);
			c.set(arch + 1, SUN);
		}
		if (offset == 1) {
			for (int y = 16; y < arch; y++) {
				int distance = radius(x, y - 43);
				if (distance == 24 || distance == 21) c.set(y, GOLD);
				if (distance == 22 || distance == 23) c.set(y, Blocks.STAINED_GLASS.cyan());
				if (distance < 20 && repeat(x + y, 7) == 0 && repeat(x - y, 7) == 0) c.set(y, SUN);
				if (distance <= 11) c.set(y, distance == 11 ? GOLD : distance > 6 ? SUN : Blocks.HONEYCOMB_BLOCK);
			}
		}
		if (x < 6 || x > 45) return;
		for (int feather = 0; feather < 7; feather++) {
			int length = 45 - feather * 4;
			if (x > length) continue;
			int ridge = 37 - feather * 4 + (x - 6) * (x - 6) / 63;
			int taper = Math.min(3, length - x);
			if (offset <= 2 + feather % 3) {
				c.shaft(ridge - taper, ridge, IVORY);
				c.set(ridge, GOLD);
				if (taper == 3) c.set(ridge - 2, INLAY);
				if (taper == 0) c.set(ridge, SUN);
			}
		}
	}

	private static void hall(CourtStone c, int r, int x, int z, int v, int signedX) {
		double angle = Math.atan2(x, z);
		int rib = (int) Math.round(Math.abs(Math.cos(angle * 12)) * r / 12);
		regalia(c, x, z, r, rib, signedX);
		if (v > 319 && x <= 52) apse(c, x, z);
		int pillar = radius(r - 84, (int) Math.round(Math.cos(angle * 12) * 7));
		column(c, pillar, 77, 4);
		if (r >= 79 && r <= 90) {
			int lintel = 60 - (8 - rib) * (8 - rib) / 4;
			c.shaft(lintel, 80, IVORY);
			c.set(lintel, GOLD);
			c.set(73, SUN);
			c.set(77, GOLD);
			c.set(80, INLAY);
		}
		if (r <= 90) {
			int dome = 81 + (int) Math.round(Math.sqrt(8100 - r * r) * .92);
			boolean ring = r == 88 || r == 72 || r == 41 || r == 22;
			int next = 81 + (int) Math.round(Math.sqrt(Math.max(0, 8100 - (r + 1) * (r + 1))) * .92);
			c.shaft(next, dome, ring || rib == 0 ? GOLD : rib == 1 ? IVORY : GLASS);
			if (ring || rib == 0) c.set(next - 1, SUN);
			// Overlapping fans of blue glass. A thin raised rim catches the
			// light from the Sunbird while the oculus stays clear.
			if (r > 45 && r < 88) {
				double bay = Math.abs(Math.sin(12*angle));
				int scallop = (int)Math.round(r - 78 + 13*bay*bay);
				if (scallop >= 0 || scallop == -3) {
					Block enamel = scallop==0 ? SHADE : scallop==1 || scallop==-3 ? GOLD
							: rib==0 ? IVORY : scallop<7 ? Blocks.STAINED_GLASS.cyan() : GLASS;
					c.shaft(next,dome,enamel);
					if (scallop<=1) {
						c.set(next-1,scallop==0 ? SUN : INLAY);
						c.set(dome+1,scallop==0 ? GOLD : Blocks.QUARTZ_SLAB);
					}
				}
			}
			if (r == 18) {
				c.shaft(166, 184, INLAY);
				c.set(185, GOLD);
			}
			if (r <= 18) {
				c.shaft(183, 185, r == 0 ? SUN : GOLD);
				pinnacle(c, r / 2, 186, 47);
			}
		}
		if (pillar <= 6) pinnacle(c, pillar, 79, 46);
		if (r <= 30) {
			int y = (31 - r) / 3;
			c.shaft(1, y, IVORY);
			c.set(y, r % 3 == 1 ? GOLD : wheel(r, x, z));
			if (x <= 4 && v < 306 && v >= 300) {
				int stair = 14 - (306-v);
				c.shaft(y, stair, IVORY);
				c.set(stair, x == 4 ? GOLD : Blocks.WOOL.red());
			}
			if (x <= 6 && Math.abs(v-312) <= 6) {
				c.shaft(9, 13, Blocks.QUARTZ_BRICKS);
				c.set(14, Blocks.WOOL.red());
				if (x >= 5 || v >= 317) {
					int back = v >= 317 ? 29 + x * 2 : 17;
					c.shaft(14, back, x % 2 == 0 ? INLAY : GOLD);
					c.set(back + 1, SUN);
				}
			}
		}
	}
}
