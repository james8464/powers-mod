package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Three surviving records of the same experiment. Coordinates are relative to the crossing. */
final class PrismRelics {
	private static final Block[] SPECTRUM = {
			Blocks.STAINED_GLASS.red(), Blocks.STAINED_GLASS.orange(), Blocks.STAINED_GLASS.yellow(),
			Blocks.STAINED_GLASS.lime(), Blocks.STAINED_GLASS.lightBlue(), Blocks.STAINED_GLASS.blue(),
			Blocks.STAINED_GLASS.magenta()
	};

	private PrismRelics() {}

	static void paint(RuinCanvas c, RealmAtlas realm) {
		if (!c.near(-39, -40, 39, 38)) return;
		switch (realm) {
			case LIGHT -> {
				crucible(c, false);
				splitLight(c);
			}
			case DARK -> {
				crucible(c, true);
				breach(c);
			}
			case BETWEEN -> {
				lookingGlass(c, -14, false);
				lookingGlass(c, 14, true);
			}
		}
	}

	// Eight bevelled facets. The pressure broke the two nearest faces outwards.
	private static void crucible(RuinCanvas c, boolean broken) {
		if (!c.near(-12, -12, 12, 12)) return;
		for (int dy = -11; dy <= 11; dy++) {
			int y = 17 + dy, r = 7 - (Math.abs(dy) * 7 / 11);
			for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
				int a = Math.abs(x), b = Math.abs(z), cut = r + r / 2;
				if (a + b > cut) continue;
				boolean edge = a == r || b == r || a + b == cut;
				if (broken && z > 0 && Math.abs(x - dy / 3) < 5 - Math.abs(dy) / 3) {
					if (edge && Math.floorMod(x * 3 + y, 5) == 0) c.put(x + 2, y - 2, z + 4, c.p.lens());
					continue;
				}
				if (edge) {
					boolean strut = a + b == cut && Math.max(a, b) == r;
					Block skin = broken ? Blocks.TINTED_GLASS : dy < 0 ? Blocks.GLASS : c.p.lens();
					c.put(x, y, z, strut ? c.p.metal() : skin);
				} else if (a + b <= r / 2) {
					c.put(x, y, z, broken ? Blocks.COAL_BLOCK : c.p.lamp());
				}
			}
		}
		// A flanged equator clamps the crystal. Alternating pins face the road.
		for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
			int d = x * x + z * z;
			if (d < 66 || d > 89 || broken && z > 1 && x < 5) continue;
			c.put(x, 17, z, c.p.metal());
			if (x % 4 == 0 || z % 4 == 0) {
				c.put(x, 16, z, c.p.trim());
				c.put(x, 18, z, c.p.carving());
			}
		}
	}

	private static void splitLight(RuinCanvas c) {
		c.box(0, 28, 0, 0, 34, 0, Blocks.SEA_LANTERN);
		// Two parallel glass edges keep a refracted ray readable at grazing angles.
		for (int i = 0; i < SPECTRUM.length; i++) {
			int s = i - 3, x = s * 10, z = -34 + s * s * 2;
			int h = 10 + Math.abs(s) * 2;
			Block colour = SPECTRUM[i];
			c.line(0, 16, 0, x, h, z, colour);
			c.line(0, 17, 0, x, h + 1, z, colour);
			if (!c.near(x - 5, z - 4, x + 5, z + 4)) continue;
			// A tuning fork on either side of the light. The central fork straddles the road.
			for (int hand = -1; hand <= 1; hand += 2) {
				int u = x + hand * 4;
				c.box(u - 1, 1, z - 1, u + 1, 2, z + 1, c.p.trim());
				c.box(u, 3, z, u, h + 3, z, c.p.pillar());
				c.box(u, 3, z + 1, u, h - 3, z + 1, colour);
				c.put(u, h - 2, z + 1, c.p.metal());
				c.put(u, h + 4, z, c.p.lamp());
				c.line(u, h - 6, z, x, h - 2, z, c.p.metal());
			}
			for (int dy = -2; dy <= 3; dy++) {
				int w = 3 - Math.abs(dy);
				c.box(x - w, h + dy, z - 1, x + w, h + dy, z + 1, colour);
			}
			c.box(x, h - 1, z, x, h + 1, z, c.p.lamp());
			c.put(x, h - 3, z, c.p.lamp());
		}
	}

	// Author the roots separately. One reaches the taller spire, one doubles back through the glass.
	private static void breach(RuinCanvas c) {
		root(c, 0,17,1, -3,13,11, -12,20,15, -16,23,22, -19,19,28, -22,12,23, -21,3,19, -30,1,14);
		root(c, -12,20,15, -10,11,18, -12,4,26, -9,1,32, -4,0,36);
		root(c, 0,16,1, 5,9,9, 13,8,16, 17,13,20, 22,21,24, 20,26,28, 14,31,25, 17,43,21);
		root(c, 13,8,16, 19,3,13, 24,1,7, 31,1,10, 36,4,9);
		root(c, 0,18,0, 7,25,-6, 13,20,-10, 20,17,-14, 22,9,-19, 17,1,-22, 14,0,-30);
		root(c, 1,18,2, -7,21,-1, -15,18,-6, -21,23,-14, -22,27,-18, -18,31,-22, -15,38,-18);
		root(c, -15,18,-6, -17,11,-12, -14,6,-17, -15,2,-24, -22,0,-31);
	}

	private static void root(RuinCanvas c, int... path) {
		for (int j = 3; j < path.length; j += 3) {
			int x = path[j], y = path[j + 1], z = path[j + 2];
			int u = path[j - 3], v = path[j - 2], w = path[j - 1];
			boolean thick = j * 2 < path.length;
			c.line(u, v, w, x, y, z, Blocks.COAL_BLOCK);
			c.line(u, v + 1, w, x, y + 1, z, Blocks.BLACKSTONE);
			if (thick) {
				c.line(u + 1, v, w, x + 1, y, z, Blocks.TINTED_GLASS);
				c.line(u, v, w - 1, x, y, z - 1, Blocks.COAL_BLOCK);
			}
			if (j == 3 || y < 5) continue;
			// Filaments pull out below the graft, some breaking into individual falling beads.
			int drop = Math.min(y - 3, 3 + Math.abs(x + z) % 7);
			c.box(x, y - drop, z, x, y - 1, z, Blocks.STAINED_GLASS.black());
			c.put(x, y - drop - 2, z, Blocks.COAL_BLOCK);
		}
	}

	// Both mirrors have the same frame and silvering. Only one still remembers the ship.
	private static void lookingGlass(RuinCanvas c, int cx, boolean erased) {
		int z = -28;
		if (!c.near(cx - 11, z - 5, cx + 11, z + 9)) return;
		for (int hand = -1; hand <= 1; hand += 2) {
			int x = cx + hand * 9;
			c.box(x - 2, 1, z - 2, x + 2, 2, z + 2, c.p.trim());
			c.box(x - 1, 3, z - 1, x + 1, 14, z + 1, c.p.pillar());
			c.line(x, 12, z, x, 1, z - 5, c.p.trunk());
			c.box(x, 5, z + 2, x, 13, z + 2, c.p.seam());
			c.put(x, 15, z, c.p.lamp());
			c.line(x, 15, z, cx, 29, z, c.p.trim());
			c.line(x, 17, z, cx, 31, z, c.p.metal());
			c.box(x, 17, z, x, 21, z, Blocks.IRON_CHAIN);
			c.put(x, 22, z, c.p.lamp());
		}
		for (int dx = -10; dx <= 10; dx++) for (int dy = -13; dy <= 13; dy++) {
			int x = cx + dx, y = 15 + dy;
			int d = dx * dx * 16 + dy * dy * 10;
			if (d > 1700) continue;
			if (d > 1270) {
				c.box(x, y, z - 1, x, y, z + 1, d > 1490 ? c.p.trim() : c.p.metal());
				if (d < 1490 && (Math.abs(dx) + Math.abs(dy)) % 5 == 0) c.put(x, y, z + 2, c.p.lamp());
				continue;
			}
			c.put(x, y, z - 1, dy < -5 ? c.p.trim() : dy < -3 ? c.p.lamp() : c.p.metal());
			c.put(x, y, z, dy < -4 ? c.p.pool() : c.p.lens());
			// Bow, keel, twin spars and scalloped canvas. A few flecks drift outside the empty glass.
			boolean deck = dy >= -7 && dy <= -4 && Math.abs(dx) <= 11 + dy;
			boolean mast = (dx == -2 || dx == 4) && dy >= -4 && dy <= (dx < 0 ? 9 : 5);
			boolean sail = dy >= -2 && (dy <= 7 && dx > -6 && dx < 2 || dy <= 4 && dx > 2 && dx < 7)
					&& (dy == -2 || dy == 3 || dx != -5 && dx != 3);
			if (!deck && !mast && !sail) continue;
			Block image = mast ? c.p.trunk() : deck ? dy == -4 ? Blocks.HONEYCOMB_BLOCK : Blocks.MANGROVE_PLANKS
					: dy == 2 ? c.p.lamp() : Blocks.PALE_OAK_PLANKS;
			if (!erased) c.put(x, y, z + 1, image);
			else if (Math.floorMod(dx * 11 + dy * 7, 13) == 0) {
				int drift = 2 + Math.floorMod(dy, 7);
				c.put(x + drift / 2, y + drift, z + drift, image);
			}
		}
	}
}
