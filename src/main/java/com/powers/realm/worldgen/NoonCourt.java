package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Yellow. The sun passes through a winged lintel to strike the calendar in the rotunda. */
final class NoonCourt extends CrownLandmarks {
	private static final int CENTER = -20;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block GOLD = Blocks.HONEYCOMB_BLOCK;

	NoonCourt(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(81, -70, 60, c.wall);
		rotunda();
		for (int s : SIDES) {
			wing(s);
			// The side galleries hold the calendars and the surveyors' tables.
			for (int z = -60; z <= 20; z += 10) {
				for (int x = 53; x <= 77; x += 12) post(x*s, z, 0, 17, Blocks.QUARTZ_PILLAR);
				if (z == 20) continue;
				arch(77*s, 11, z+5, 5, true, IVORY);
				arch(53*s, 11, z+5, 5, true, IVORY);
				c.box(53*s, 17, z, 77*s, 18, z+10, c.trim);
				c.box(57*s, 18, z+2, 73*s, 18, z+8, c.glass);
				c.box(74*s, 1, z+2, 75*s, 5, z+8, Blocks.BOOKSHELF);
				bench(70*s, z+5, Blocks.CARTOGRAPHY_TABLE);
				c.box(52*s, 19, z, 78*s, 19, z, IVORY);
				finial(77*s, 20, z, 7);
			}
			obelisk(67*s, 52, 40);
			obelisk(49*s, -63, 65);
			obelisk(26*s, 60, 25);
		}
	}

	private void rotunda() {
		if (!c.near(-49, CENTER-49, 49, CENTER+49)) return;
		for (int x = -49; x <= 49; x++) {
			if (!c.near(x, CENTER-49, x, CENTER+49)) continue;
			for (int dz = -49; dz <= 49; dz++) {
				int z = dz + CENTER;
				if (!c.near(x, z, x, z)) continue;
				int radius = (int)Math.round(Math.sqrt(x*x + dz*dz));
				if (radius > 49) continue;
				double angle = Math.atan2(x, dz) * 24 / Math.TAU;
				double bay = Math.abs(angle - Math.rint(angle));
				boolean rib = bay < .082;
				if (radius < 41) {
					boolean ray = bay * radius < 1.1;
					Block floor = radius % 8 == 0 ? c.trim : ray ? c.accent : radius % 8 == 1 ? c.base : IVORY;
					c.put(x, 0, z, radius % 8 == 0 && ray ? c.lamp : floor);
				}
				if (radius >= 41 && radius <= 43) {
					int gap = Math.min(Math.abs(x), Math.abs(dz));
					int floor = gap <= 8 ? 13 + chord(8, gap) : 1;
					c.box(x, floor, z, x, 32, z, rib ? c.trim : c.wall);
					if (gap > 9 && bay > .19) {
						c.box(x, 6, z, x, 24, z, c.glass);
						c.put(x, 15, z, GOLD);
					}
				}
				if (radius > 45) continue;
				int top = 35 + chord(45, radius);
				int low = radius == 45 ? 32 : 34 + chord(45, radius+1);
				c.box(x, low, z, x, top, z, rib ? c.trim : radius % 8 == 0 ? GOLD : c.roof);
				if (rib || radius % 13 == 0) c.put(x, top+1, z, radius % 13 == 0 && rib ? c.lamp : IVORY);
				if (radius < 10 || bay > .29 && radius >= 26 && radius <= 34) {
					c.box(x, low, z, x, top, z, c.glass);
				}
			}
		}
		course(0, 33, CENTER, 38, 46, c.trim);
		course(0, 34, CENTER, 38, 46, c.accent);
		course(0, 35, CENTER, 38, 46, IVORY);
		for (int i = 0; i < 24; i++) {
			double a = (i + .5) * Math.TAU / 24;
			int x = (int)Math.round(37*Math.sin(a)), z = CENTER+(int)Math.round(37*Math.cos(a));
			if (Math.abs(x) > 7 && Math.abs(z-CENTER) > 7) post(x, z, 0, 33, Blocks.QUARTZ_PILLAR);
			if (i % 3 == 0) chandelier(x, 33, z, 14);
		}
		for (int y = 80; y <= 99; y++) {
			int r = y < 91 ? 9 : 100-y;
			course(0, y, CENTER, Math.max(0, r-2), r, y%5==0 ? GOLD : y < 91 ? c.glass : c.trim);
		}
		finial(0, 100, CENTER, 16);
		chandelier(0, 79, CENTER, 49);
	}

	private void wing(int s) {
		post(15*s, 37, 0, 28, c.trim);
		arch(0, 12, 37, 15, false, IVORY);
		for (int i = 0; i <= 76; i++) {
			int x = s*i;
			if (i <= 16) {
				int h = chord(16, i);
				c.box(x, 44-h, 35, x, 44+h, 39, c.trim);
				if (i < 14) {
					int u = chord(13, i);
					c.box(x, 44-u, 35, x, 44+u, 39, i%6==0 ? GOLD : c.glass);
				}
				if (i < 6) {
					int u = chord(5, i);
					c.box(x, 44-u, 34, x, 44+u, 40, c.lamp);
				}
			}
			if (i < 13) continue;
			int h = 42 + (i-13)*(i-13)/300;
			c.box(x, h-3, 36, x, h, 38, c.trim);
			int tip = Math.min(14, (76-i)/2);
			c.box(x, h-3-tip+(i%4), 36, x, h-3, 38, i%4==0 ? IVORY : c.roof);
			c.put(x, h-2, 39, i%4==0 ? c.lamp : GOLD);
		}
	}

	private void obelisk(int x, int z, int h) {
		if (!c.near(x-7, z-7, x+7, z+7)) return;
		for (int y = 1; y <= h; y++) {
			int r = y < 5 ? 7-y/2 : 5-y*3/h;
			c.box(x-r, y, z-r, x+r, y, z+r, y % 9 == 0 ? c.trim : c.wall);
			c.put(x, y, z+r, y%5==0 ? c.lamp : c.accent);
			c.put(x-1, y, z+r, y%5 < 2 ? c.accent : c.trim);
		}
		finial(x, h+1, z, 6);
	}
}
