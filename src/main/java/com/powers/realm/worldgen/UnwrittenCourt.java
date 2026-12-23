package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The House of Unwritten Names. The flood came through the south gate, the fire from the west. */
final class UnwrittenCourt {
	private static final Block INK = Blocks.POLISHED_BLACKSTONE;
	private static final Block ASH = Blocks.CRACKED_DEEPSLATE_TILES;
	private static final Block FACE = Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block IRON = Blocks.POLISHED_ANDESITE;
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PATINA = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block EDGE = Blocks.COPPER_GRATE.waxed().oxidized();
	private static final Block WICK = Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block WOOD = Blocks.DARK_OAK_WOOD;
	private static final Block CHAIN = Blocks.IRON_CHAIN;
	private static final int[] SIDES = {-1, 1};

	private UnwrittenCourt() {}

	static void paint(RuinCanvas c) {
		if (c.near(-39, -109, 39, -30)) belfry(c);
		if (c.near(-113, -36, -23, 36)) registry(c);
		if (c.near(24, -45, 113, 45)) tribunal(c);
		if (c.near(-122, 47, 122, 123)) harbour(c);
		if (c.near(-125, -123, 125, -39)) backs(c);
		if (c.near(-24, -27, 24, 36)) crossing(c);
	}

	/** Vertical fluting, split plinths and copper collars. Height includes the terminal point. */
	private static void needle(RuinCanvas c, int x, int z, int h) {
		if (!c.near(x - 4, z - 4, x + 4, z + 4)) return;
		c.box(x - 3, 1, z - 3, x + 3, 2, z + 3, c.p.marble());
		c.box(x - 2, 3, z - 2, x + 2, h - 8, z + 2, c.p.pillar());
		for (int s : SIDES) {
			c.box(x + 3*s, 3, z, x + 3*s, h - 11, z, c.p.seam());
			c.box(x, 3, z + 3*s, x, h - 11, z + 3*s, c.p.seam());
			for (int t : SIDES) {
				int a = x + 2*s, b = z + 2*t;
				c.box(a, 3, b, a, h - 5, b, INK);
				c.put(a, h - 4, b, BRASS);
				c.put(a, h - 3, b, c.p.finial());
			}
		}
		for (int y = 4; y < h - 9; y += 11) {
			c.box(x - 3, y, z - 3, x + 3, y, z + 3, ASH);
			for (int s : SIDES) {
				c.put(x, y, z + s*3, FACE);
				c.put(x, y + 1, z + s*3, WICK);
				c.put(x + s*3, y, z, BRASS);
			}
		}
		c.box(x - 1, h - 7, z - 1, x + 1, h - 5, z + 1, PATINA);
		c.box(x, h - 4, z, x, h - 1, z, c.p.finial());
		c.put(x, h, z, WICK);
	}

	/** High pointed ribs over the empty nave, also used turned sideways over the tower aisles. */
	private static void arch(RuinCanvas c, int x, int z, int radius, int spring, boolean alongZ) {
		for (int i = -radius; i <= radius; i++) {
			int a = x + (alongZ ? 0 : i), b = z + (alongZ ? i : 0);
			int drop = i*i/radius;
			int y = spring + radius - drop;
			c.box(a, y, b, a, y + 2, b, Math.abs(i) % 6 == 0 ? FACE : c.p.marble());
			c.put(a, y + 3, b, IRON);
			if (i % 7 == 0) {
				c.box(a, y - 4, b, a, y - 1, b, CHAIN);
				c.put(a, y - 5, b, WICK);
				c.put(a, y - 6, b, EDGE);
			}
		}
	}

	private static void belfry(RuinCanvas c) {
		for (int s : SIDES) {
			int x = 24*s;
			needle(c, x, -92, s < 0 ? 118 : 87);
			needle(c, x, -44, s < 0 ? 73 : 96);
			arch(c, x, -68, 24, 29, true);
			arch(c, 0, -68 + x, 24, 29, false);
			for (int t : SIDES) {
				int z = -68 + 24*t;
				// Flying buttresses and the remains of a four-sided spire.
				for (int j = -1; j <= 1; j++) {
					c.line(x, 41, z + j, 36*s, 4, z + j, c.p.marble());
					c.line(x, 32, z + j, 36*s, 3, z + j, c.p.pillar());
					c.line(x + j, 57, z, 10*s + j, 88, -68 + 10*t, ASH);
				}
				needle(c, 35*s, z, 20);
				c.line(x, 47, z, 6*s, 56, -68 + 6*t, INK);
				// Broken ropes on the tower's outer faces.
				for (int n = 0; n < 5; n++) {
					int a = (30 + n)*s;
					int top = 41 - (6 + n)*3;
					c.box(a, 6 + Math.floorMod(z*s + 5*n, 6), z, a, top, z, CHAIN);
				}
			}
			c.box(x - 1, 55, -92, x + 1, 57, -44, INK);
			c.box(-24, 55, -68 + x - 1, 24, 57, -68 + x + 1, INK);
			c.line(x, 56, -68, 0, 70, -68, BRASS);
			c.line(0, 56, -68 + x, 0, 70, -68, BRASS);
		}
		// The north-west pinnacle alone still carries the broken lantern of the tower.
		c.box(-10, 86, -78, 10, 89, -58, c.p.marble());
		for (int i = -9; i <= 9; i += 3) {
			int h = 108 - i + Math.floorMod(i*5, 7);
			c.box(i, 90, -77, i, h, -76, c.p.pillar());
			c.box(i, 92, -75, i, h - 5, -75, c.p.lens());
			c.put(i, h + 1, -77, FACE);
			c.line(i, h, -77, -3, h + 14, -70, ASH);
		}
		c.box(-4, 116, -71, -2, 128, -69, BRASS);
		c.box(-3, 129, -70, -3, 138, -70, c.p.finial());
		c.put(-3, 139, -70, WICK);
		if (!c.near(-18, -86, 18, -50)) return;
		// Hollow bronze casting. The lightning strike tore a wedge out of its southern lip.
		for (int x = -17; x <= 17; x++) {
			if (!c.near(x, -85, x, -51)) continue;
			for (int z = -17; z <= 17; z++) {
				if (!c.near(x, z - 68, x, z - 68)) continue;
				int radius = (int) Math.round(Math.sqrt(x*x + z*z));
				int streak = Math.floorMod(17*x + 13*z, 19);
				for (int y = 17; y <= 44; y++) {
					int r = y < 23 ? 17 - (y - 17) : y < 40 ? 12 - (y - 23)/5 : 9 - (y - 40);
					if (radius > r || radius < r - 1 && y < 43) continue;
					if (z > 0 && y < 38 && Math.abs(x - (y - 21)/2 + y%3) <= (38 - y)/4) continue;
					Block b = y == 17 || y == 24 || y == 39 ? IRON : y == 25 && streak % 3 == 0 ? WICK
							: streak < 4 || y < 21 ? PATINA : BRASS;
					c.put(x, y, z - 68, b);
				}
			}
		}
		c.box(-2, 45, -70, 2, 46, -66, INK);
		c.box(-1, 47, -69, 1, 69, -67, IRON);
		c.box(0, 14, -68, 0, 43, -68, c.p.pillar());
		c.box(-2, 11, -70, 2, 14, -66, FACE);
		c.box(-1, 10, -69, 1, 10, -67, WICK);
		c.line(0, 9, -68, 5, 5, -68, WOOD);
		c.box(5, 2, -68, 5, 5, -68, CHAIN);
		c.put(5, 1, -68, Blocks.STRIPPED_SPRUCE_WOOD);
	}

	private static void registry(RuinCanvas c) {
		for (int bay = -3; bay <= 3; bay++) {
			int x = -68 + bay*12;
			if (!c.near(x - 7, -35, x + 11, 35)) continue;
			int loss = Math.max(0, 2 - bay);
			for (int s : SIDES) {
				int z = 26*s;
				needle(c, x, z, 39 - loss*3 + (s > 0 ? 0 : 7));
				// Alcoves for the ledgers, collapsing from the west.
				if (bay < 3) {
					for (int i = 3; i <= 9; i++) {
						int height = 15 - loss*2 + Math.floorMod(i*3 + bay + s, 5);
						c.box(x+i, 1, z, x+i, height, z, c.p.marble());
						c.box(x+i, 1, z-s, x+i, height - 1, z-s, i%3 == 0 ? WOOD : Blocks.BOOKSHELF);
						for (int y = 4; y < height; y += 5) c.put(x+i, y, z-s, Blocks.DARK_OAK_SLAB);
						c.put(x+i, height, z-s, i%2 == 0 ? Blocks.GLOWSTONE : ASH);
					}
				}
				if (bay >= -1) {
					c.line(x, 22, z, x, 43, 0, WOOD);
					c.line(x, 17, z, x, 31, 0, INK);
					c.line(x, 23, z, x, 44, 0, IRON);
					c.box(x, 31, 0, x, 43, 0, WOOD);
					for (int i = 2; i <= 26; i++) {
						int y = 44 - 21*i/26;
						if (bay < 3 && i > 8 + (2 - bay)*4 + Math.floorMod(i*bay + s, 5)) {
							c.box(x+1, y, s*i, x+11, y, s*i, i%4 == 0 ? c.p.lens() : c.p.paving());
						}
					}
				} else {
					c.line(x, 13, z, x+5, 1, 8*s, Blocks.BASALT);
					c.line(x, 11, z, x-5, 7, 15*s, WOOD);
				}
				if (bay != -3 && bay != 3) {
					c.box(x-3, 1, 18*s, x+3, 1, 18*s, Blocks.DARK_OAK_SLAB);
					c.box(x-3, 1, 20*s, x+3, 2, 20*s, WOOD);
					c.put(x-2, 3, 20*s, Blocks.SOUL_LANTERN);
					c.put(x+2, 3, 20*s, Blocks.SMOOTH_STONE_SLAB);
				}
			}
		}
		// A gigantic ledger facing the aisle. Ink ends one line before the gilt edge.
		if (!c.near(-84, -16, -52, -4)) return;
		for (int x = -15; x <= 15; x++) {
			int a = -68 + x, ridge = Math.abs(x)/5;
			c.box(a, 1, -16, a, 3 + ridge, -5, WOOD);
			for (int row = 0; row < 12; row++) {
				int y = 4 + ridge + row/3;
				int z = -5 - row;
				c.box(a, 4 + ridge, z, a, y, z, Blocks.BONE_BLOCK);
				boolean ink = row % 2 == 0 && Math.abs(x) > 2 && Math.abs(x) < 14 && (x + row)%5 != 0;
				c.put(a, y, z, x == 0 || Math.abs(x) == 15 ? BRASS
						: ink && !(row == 0 && x > 0) ? INK : Blocks.CALCITE);
			}
		}
	}

	private static void tribunal(RuinCanvas c) {
		// Interrupted horseshoe of occupied and empty seats.
		for (int i = 0; i < 26; i++) {
			if (i == 0 || i == 13 || i == 17 || i == 18 || i == 19) continue;
			double a = Math.TAU*i/26;
			int x = 68 + (int) Math.round(37*Math.cos(a)), z = (int) Math.round(37*Math.sin(a));
			if (!c.near(x-17, z-17, x+17, z+17)) continue;
			needle(c, x, z, 46 + i%3*7 - (i < 5 ? 20 : 0));
			for (int k = 1; k < 6; k++) {
				int u = 68 + (int) Math.round((37-k*3)*Math.cos(a));
				int v = (int) Math.round((37-k*3)*Math.sin(a));
				if (Math.abs(v) < 5) break;
				c.box(u-1, 1, v-1, u+1, 7-k, v+1, k == 5 ? Blocks.NETHER_BRICKS : c.p.paving());
				c.put(u, 8-k, v, k == 5 ? FACE : c.p.cap());
			}
		}
		for (int s : SIDES) {
			c.box(66, 1, 8*s-2, 70, 42, 8*s+2, INK);
			c.box(68, 2, 8*s-3, 68, 41, 8*s-3, BRASS);
			c.line(68, 41, 8*s, 68, 49, 0, IRON);
			// The loaded pan hangs lower. Each has three suspension cables.
			int x = 68 + 17*s, top = 36 - s*4, floor = 13 - s*4;
			c.line(68, 36, 0, x, top, 0, BRASS);
			c.line(68, 41, 0, x, top, 0, PATINA);
			c.line(68, 42, 0, x, top + 1, 0, IRON);
			c.box(x, top-3, 0, x, top, 0, CHAIN);
			for (int t : SIDES) {
				c.line(x, top-3, 0, x+5*t, floor+1, 4, EDGE);
				c.line(x, top-3, 0, x, floor+1, -5, EDGE);
			}
			for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) {
				int d = i*i+j*j;
				if (d <= 33) c.put(x+i, floor+(d > 18 ? 1 : 0), j, d > 18 ? BRASS : FACE);
			}
			if (s > 0) {
				c.box(x-1, floor+1, -1, x+1, floor+5, 1, Blocks.CALCITE);
				c.put(x, floor+3, 1, WICK);
			}
		}
		c.box(67, 35, -8, 69, 38, 8, FACE);
		c.box(68, 43, 0, 68, 51, 0, WICK);
	}

	/** Behind the belfry, the old homes retain their chimneys and their empty doorways. */
	private static void backs(RuinCanvas c) {
		for (int s : SIDES) {
			for (int i = 0; i < 3; i++) {
				int x = s*(54 + i*27);
				house(c, x, -108 + s*i, 13 + 3*i, i == 0 && s < 0);
				house(c, x + 3*s, -78 + i, 9 + 5*i, i == 1 || s > 0 && i == 2);
				house(c, x - 4*s, -54, 10 + i, i != 0);
			}
			for (int n = 1; n <= 4; n++) {
				int x = n*s*9;
				needle(c, x, -118, 21 + n*3);
				c.box(x-4, 1, -118, x+4, 15-n, -118, ASH);
				c.box(x-3, 3, -117, x+3, 7, -117, EDGE);
			}
		}
	}

	private static void house(RuinCanvas c, int x, int z, int h, boolean gutted) {
		if (!c.near(x-10, z-10, x+10, z+10)) return;
		c.box(x-8, 0, z-8, x+8, 0, z+8, Blocks.SPRUCE_PLANKS);
		for (int s : SIDES) {
			for (int i = -8; i <= 8; i++) {
				int height = gutted ? Math.max(2, h/2 - i/2 + Math.floorMod(i*13 + x, 4)) : h;
				Block material = i%4 == 0 ? WOOD : gutted ? ASH : c.p.seam();
				c.box(x+i, 1, z+s*8, x+i, height, z+s*8, material);
				c.box(x+s*8, 1, z+i, x+s*8, height, z+i, material);
				if (Math.abs(i)%4 == 2) {
					for (int y = 3; y <= height - 3; y += 6) {
						c.box(x+i, y, z+s*8, x+i, y+2, z+s*8, gutted ? Blocks.IRON_BARS : c.p.lens());
						c.put(x+i, y-1, z+s*9, Blocks.SPRUCE_SLAB);
						c.box(x+s*8, y, z+i, x+s*8, y+2, z+i, gutted ? Blocks.AIR : EDGE);
					}
				}
				if (!gutted) c.box(x+i, h, z+s*8, x+i, h+8-Math.abs(i), z+s*8, WOOD);
			}
			c.box(x-1, 1, z+s*8, x+1, 4, z+s*8, Blocks.AIR);
			c.box(x-2, 5, z+s*9, x+2, 5, z+s*9, Blocks.DARK_OAK_SLAB);
			c.put(x, 5, z+s*8, gutted ? FACE : WICK);
			c.box(x+s*6, 1, z-6, x+s*6, 1, z-2, Blocks.DARK_OAK_SLAB);
			c.box(x+s*6, 1, z+5, x+s*6, 5, z+6, gutted ? ASH : Blocks.BOOKSHELF);
		}
		if (!gutted) {
			for (int i = -10; i <= 10; i++) {
				int y = h + 9 - Math.abs(i);
				c.box(x+i, y, z-10, x+i, y+1, z+10, i%5 == 0 ? INK : Blocks.DEEPSLATE_BRICKS);
				c.put(x+i, y+2, z+10, c.p.cap());
			}
			for (int j = 0; j < 10; j++) {
				c.box(x-7, j+1, z+6-j, x-6, j+1, z+6-j, Blocks.DARK_OAK_PLANKS);
			}
			c.box(x-7, 10, z-7, x+7, 10, z-4, Blocks.DARK_OAK_PLANKS);
			c.box(x-4, 10, z-3, x+7, 10, z+7, Blocks.DARK_OAK_PLANKS);
			c.box(x-1, 1, z-6, x+2, 2, z-5, Blocks.SPRUCE_PLANKS);
			c.put(x+1, 3, z-5, Blocks.SOUL_LANTERN);
		} else {
			c.line(x-7, h/2+3, z-7, x+5, 1, z+6, Blocks.BASALT);
			c.box(x-6, 1, z-4, x-3, 1, z-1, Blocks.COAL_BLOCK);
			c.put(x-5, 1, z-3, Blocks.SHROOMLIGHT);
		}
		c.box(x+4, 1, z-6, x+6, h+9, z-4, Blocks.CRACKED_NETHER_BRICKS);
		c.box(x+3, h+9, z-7, x+7, h+9, z-3, Blocks.NETHER_BRICK_SLAB);
		c.put(x+5, h+9, z-5, INK);
	}

	private static void harbour(RuinCanvas c) {
		for (int s : SIDES) {
			int x = 62*s;
			if (!c.near(x-60, 47, x+60, 123)) continue;
			// Silt, black ice and the lights of the cellars just beneath the surface.
			c.box(x-55, 0, 48, x+55, 0, 119, c.p.pool());
			for (int i = -49; i < 51; i += 11) {
				for (int j = 50; j <= 115; j += 8) {
					int k = RealmLandscape.hash(x+i,j);
					c.box(x+i, 0, j, x+i+k%5, 0, j+1, k%3 == 0 ? c.p.lens() : c.p.crown());
					if (k%5 == 0) c.put(x+i, 0, j, WICK);
				}
			}
			for (int i = 0; i < 4; i++) {
				house(c, s*(32+i*24), 60, 10+2*i, (s+i)%3 == 0);
			}
			for (int i = 0; i < 6; i++) {
				int a = s*(17+i*18);
				c.box(a-1, 0, 69, a+1, 0, 81+i*5, Blocks.SPRUCE_PLANKS);
				for (int j = 72; j < 81+i*5; j += 6) {
					c.box(a-2, 1, j, a-2, 2, j, WOOD);
					c.put(a-2, 3, j, j%12 == 0 ? Blocks.SOUL_LANTERN : Blocks.DARK_OAK_SLAB);
				}
			}
			c.box(x-52, 0, 71, x+52, 0, 75, Blocks.DARK_OAK_PLANKS);
			needle(c, 12*s, 111, s > 0 ? 49 : 34);
			needle(c, 12*s, 87, 29);
			// Tattered black banners with the erased pale names woven in.
			for (int j = 0; j < 5; j++) {
				int b = (9+j)*s;
				c.box(b, 10+(j*7)%5, 107, b, 24, 107, c.p.crown());
				c.put(b, 20-Math.abs(j-2), 107, c.p.flower());
			}
			c.box(9*s, 25, 107, 13*s, 25, 108, WOOD);
		}
		arch(c, 0, 111, 12, 17, false);
		arch(c, 0, 87, 12, 11, false);
		if (!c.near(-88, 82, -34, 115)) return;
		// A stranded ferry and a torn sail, caught on the last pier.
		for (int i = -20; i <= 20; i++) {
			int w = 6 - Math.max(0, Math.abs(i)-10)/2;
			int x = -61+i;
			c.box(x, 1, 98-w, x, 1, 98+w, Blocks.SPRUCE_PLANKS);
			for (int s : SIDES) {
				c.box(x, 2, 98+s*w, x, 3+Math.abs(i)/12, 98+s*w, WOOD);
				if (i%4 == 0) c.put(x, 4, 98+s*w, BRASS);
			}
			if (i%5 == 0) c.box(x, 2, 99-w, x, 2, 97+w, Blocks.DARK_OAK_SLAB);
		}
		c.box(-60, 2, 98, -60, 31, 98, WOOD);
		c.box(-60, 26, 88, -60, 26, 108, WOOD);
		c.line(-81, 4, 98, -60, 30, 98, EDGE);
		c.line(-41, 4, 98, -60, 30, 98, EDGE);
		for (int j = -8; j <= 8; j++) {
			int bottom = 8 + Math.floorMod(j*17, 5) + (j > 1 ? j : 0);
			for (int y = bottom; y < 26; y++) {
				int bulge = (26-y)*(y-7)/24;
				c.put(-61-bulge, y, 98+j, Math.abs(j)==8 ? PATINA : c.p.flower());
			}
		}
	}

	/** The few chains still anchored over the procession cross at unequal heights. */
	private static void crossing(RuinCanvas c) {
		for (int s : SIDES) {
			needle(c, 18*s, 24, 39 + s*7);
			needle(c, 18*s, -18, 33 - s*8);
			for (int j = 0; j <= 42; j++) {
				int x = (18-36*j/42)*s, z = 24-j;
				int y = 13 + s*3 + (j-21)*(j-21)/33;
				c.put(x, y, z, IRON);
				if (j%4 == 0) {
					c.box(x-1, y-2, z, x+1, y+2, z, INK);
					c.box(x, y-1, z, x, y+1, z, EDGE);
				}
			}
		}
	}
}
