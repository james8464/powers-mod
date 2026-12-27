package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Masonry shared by the royal seats. All coordinates are relative to the capital's processional way. */
abstract class CrownLandmarks {
	static final int[] SIDES = {-1, 1};
	final KingdomCanvas c;

	CrownLandmarks(KingdomCanvas c) {
		this.c = c;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-85, -78, 85, 76)) return;
		CrownLandmarks seat = switch (c.index) {
			case 0 -> new BladeKeep(c);
			case 1 -> new RoyalFoundry(c);
			case 2 -> new NoonCourt(c);
			case 3 -> new ParliamentTree(c);
			case 4 -> new TidePalace(c);
			case 5 -> new MeridianHall(c);
			case 6 -> new PetalCrown(c);
			default -> throw new IllegalArgumentException("Unknown crown " + c.index);
		};
		seat.build();
		CrownForecourts.paint(c);
		seat.ceremonialWay();
	}

	abstract void build();

	/** The last three steps bring visitors to the foot of the throne at (0,4,-34). */
	private void ceremonialWay() {
		if (!c.near(-10, -43, 10, 76)) return;
		for (int i = -5; i <= 5; i++) {
			int d = Math.abs(i);
			c.box(i, 0, -27, i, 0, 76, d == 5 ? c.base : d == 4 ? c.trim : c.accent);
			for (int z = -24; z <= 76; z += 10) {
				if (d == 4) c.put(i, 0, z, c.lamp);
				if (d <= 3) c.put(i, 0, z + (3 - d) - 3, d == 0 ? c.trim : c.wall);
			}
		}
		if (!c.near(-10, -43, 10, -26)) return;
		for (int i = 1; i <= 3; i++) {
			int w = 11 - i, z = -26 - i;
			c.box(-w, i, -43, w, i, z, i == 2 ? c.trim : c.base);
			for (int x = -5; x <= 5; x++) c.stair(x, i, z, Blocks.POLISHED_TUFF_STAIRS, Direction.NORTH);
		}
		c.box(-4, 3, -39, 4, 3, -30, c.accent);
		for (int x = -5; x <= 5; x++) {
			int h = 14 - Math.abs(x) + (x % 2 == 0 ? 2 : 0);
			c.box(x, 4, -38, x, h, -38, x % 2 == 0 ? c.trim : c.timber);
			c.put(x, h + 1, -38, c.lamp);
			if (Math.abs(x) <= 2) {
				c.stair(x, 4, -36, Blocks.DARK_OAK_STAIRS, Direction.NORTH);
				c.box(x, 4, -37, x, 9 - Math.abs(x), -37, c.accent);
			}
		}
		for (int s : SIDES) {
			c.box(3*s, 4, -37, 3*s, 5, -35, c.trim);
			c.put(3*s, 6, -35, c.lamp);
			post(7*s, -31, 3, 6, c.trim);
		}
	}

	void paving(int half, int north, int south, Block tile) {
		if (!c.near(-half, north, half, south)) return;
		c.box(-half, 0, north, half, 0, south, tile);
		for (int x = -half; x <= half; x++) {
			if (!c.near(x, north, x, south)) continue;
			int d = Math.abs(x);
			for (int z = north; z <= south; z++) {
				int step = Math.floorMod(z + d, 12);
				if (step == 0 || Math.floorMod(z - d, 12) == 0) {
					c.put(x, 0, z, step == 0 && d % 6 == 0 ? c.lamp : c.base);
				} else if (d == half - 1 || z == north + 1 || z == south - 1) c.put(x, 0, z, c.trim);
			}
		}
	}

	/** Round horizontal course with an optional hollow core. */
	void course(int x, int y, int z, int inner, int r, Block stone) {
		if (!c.near(x-r, z-r, x+r, z+r)) return;
		for (int i = -r; i <= r; i++) {
			if (!c.near(x+i, z-r, x+i, z+r)) continue;
			int end = chord(r, i);
			if (Math.abs(i) >= inner) c.box(x+i, y, z-end, x+i, y, z+end, stone);
			else {
				int hole = chord(inner - 1, i);
				c.box(x+i, y, z-end, x+i, y, z-hole-1, stone);
				c.box(x+i, y, z+hole+1, x+i, y, z+end, stone);
			}
		}
	}

	static int chord(int radius, int offset) {
		return (int)Math.sqrt(radius * (radius + 1) - offset * offset);
	}

	void post(int x, int z, int floor, int h, Block stone) {
		if (!c.near(x-2, z-2, x+2, z+2)) return;
		c.box(x-1, floor+1, z-1, x+1, floor+h, z+1, stone);
		for (int i : SIDES) {
			c.box(x+i, floor+2, z, x+i, floor+h-1, z, c.trim);
			c.box(x, floor+2, z+i, x, floor+h-1, z+i, c.trim);
		}
		for (int y : new int[] {floor+1, floor+h}) c.box(x-2, y, z-2, x+2, y, z+2, c.base);
		for (int y = floor + 4; y <= floor + h - 2; y += 11) {
			c.box(x-1, y, z-1, x+1, y, z+1, c.accent);
			for (int i : SIDES) {
				c.put(x+i, y, z, c.lamp);
				c.put(x, y, z+i, c.lamp);
			}
		}
	}

	/** A two-deep voussoir band, stepped so that adjoining courses always meet. */
	void arch(int x, int y, int z, int radius, boolean alongZ, Block stone) {
		int dx = alongZ ? 0 : 1, dz = 1 - dx;
		if (!c.near(x-radius*dx-dz, z-radius*dz-dx, x+radius*dx+dz, z+radius*dz+dx)) return;
		for (int i = -radius; i <= radius; i++) {
			int u = x + i*dx, v = z + i*dz;
			int top = y + chord(radius, i);
			int foot = Math.abs(i) == radius ? y : y + chord(radius, Math.abs(i)+1);
			c.box(u-dz, foot, v-dx, u+dz, top+2, v+dx, stone);
			c.box(u-dz, top+1, v-dx, u+dz, top+1, v+dx, i % 4 == 0 ? c.lamp : c.trim);
		}
	}

	void finial(int x, int y, int z, int h) {
		c.box(x-1, y, z-1, x+1, y+2, z+1, c.trim);
		c.box(x, y+3, z, x, y+h, z, c.accent);
		c.put(x, y+h-2, z, c.lamp);
		c.put(x, y+h+1, z, Blocks.END_ROD);
	}

	/** A reading desk or workbench with a seat and a lit end panel. */
	void bench(int x, int z, Block station) {
		int s = Integer.signum(x);
		if (!c.near(x-2, z-2, x+2, z+2)) return;
		c.box(x, 1, z-2, x, 1, z+2, c.timber);
		c.put(x, 1, z, station);
		c.put(x, 2, z-2, c.lamp);
		for (int i = -1; i <= 1; i++) c.stair(x-2*s, 1, z+i, Blocks.DARK_OAK_STAIRS,
				s < 0 ? Direction.EAST : Direction.WEST);
	}

	void chandelier(int x, int ceiling, int z, int drop) {
		if (!c.near(x-4, z-4, x+4, z+4)) return;
		int y = ceiling - drop;
		c.box(x, y, z, x, ceiling, z, Blocks.IRON_CHAIN);
		c.box(x-3, y, z, x+3, y, z, c.trim);
		c.box(x, y, z-3, x, y, z+3, c.trim);
		course(x, y, z, 3, 3, c.accent);
		c.put(x, y-1, z, c.lamp);
		for (int s : SIDES) {
			c.put(x+s*3, y+1, z, c.lamp);
			c.put(x, y+1, z+s*3, c.lamp);
		}
	}
}
