package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Indigo. A working floor of chart desks under an enormous, inclined model of the heavens. */
final class MeridianHall extends CrownLandmarks {
	private static final int CY = 78, CZ = -16;
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block NIGHT = Blocks.TINTED_GLASS;

	MeridianHall(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(79, -70, 65, Blocks.DEEPSLATE_TILES);
		chartRoom();
		for (int s : SIDES) {
			archive(s*64, -48, 56);
			archive(s*64, 35, 34);
			for (int z = -28; z <= 12; z += 10) {
				post(64*s, z, 0, 22, BRASS);
				if (z < 12) arch(64*s, 15, z+5, 5, true, c.trim);
			}
			// The gimbal transfers the weight to the two stepped pylons.
			for (int i = 0; i < 12; i++) {
				int r = 10-i/2, x = s*(68-i);
				c.box(x-r, i*6+1, CZ-r, x+r, i*6+6, CZ+r, i%2==0 ? c.base : c.wall);
				c.box(x-r-1, i*6+6, CZ-r-1, x+r+1, i*6+6, CZ+r+1, c.trim);
				c.box(x-1, i*6+1, CZ+r, x+1, i*6+5, CZ+r, c.glass);
				c.put(x, i*6+3, CZ+r, c.lamp);
			}
			c.box(53*s, 73, CZ-4, 61*s, CY+4, CZ+4, BRASS);
			finial(57*s, CY+5, CZ, 11);
			c.box(13*s, CY-1, CZ-1, 60*s, CY+1, CZ+1, c.trim);
			ramp(s);
		}
		band(49, 0, 0, c.trim);
		band(43, 1.03, .64, BRASS);
		band(37, -1.13, -.4, c.accent);
		band(55, Math.PI/2, 0, c.trim);
		planet(0, CY, CZ, 16, c.glass);
		planet(-38, CY, CZ+40, 6, c.accent);
		planet(24, CY, CZ-49, 7, BRASS);
	}

	private void chartRoom() {
		for (int r = 1; r <= 48; r++) {
			Block tile = r%9==0 ? c.trim : r%9==1 ? c.wall : c.base;
			course(0, 0, CZ, r, r, tile);
		}
		for (int i = 0; i < 24; i++) {
			double a = i * Math.TAU / 24;
			int x = (int)Math.round(44*Math.sin(a)), z = (int)Math.round(44*Math.cos(a));
			c.line(x/3, 0, CZ+z/3, x, 0, CZ+z, i%3==0 ? c.accent : c.trim);
			if (Math.abs(x) > 7 || z < 0) post(x, CZ+z, 0, 18, c.wall);
			course(x, 19, CZ+z, 0, 3, BRASS);
			if (i%2==0) finial(x, 20, CZ+z, 6);
			int u = (int)Math.round(32*Math.sin(a)), v = CZ + (int)Math.round(32*Math.cos(a));
			if (Math.abs(u) > 14) bench(u, v, Blocks.CARTOGRAPHY_TABLE);
			if (i % 3 == 1) chandelier(u, 17, v, 8);
		}
		for (int y = 17; y <= 19; y++) course(0, y, CZ, 14, 47, y==18 ? c.trim : c.base);
		for (int r = 14; r <= 39; r += 5) course(0, 19, CZ, r, r, c.accent);
		course(0, 17, CZ, 0, 13, NIGHT);
		for (int y = 20; y <= 29; y++) {
			int r = 32 - (y-20)*2;
			course(0, y, CZ, r-3, r, y%2==0 ? c.trim : c.roof);
		}
		course(0, 30, CZ, 0, 12, c.lamp);
		course(0, 31, CZ, 0, 9, BRASS);
	}

	private void ramp(int s) {
		for (int i = 1; i <= 19; i++) {
			int x = s*20, z = 55-i;
			if (i > 1) c.box(x-3, 1, z, x+3, i-1, z, c.base);
			for (int u = x-3; u <= x+3; u++) c.stair(u, i, z, Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH);
			c.put(x+4*s, i, z, c.trim);
			c.put(x+4*s, i+1, z, i%4==0 ? c.lamp : c.base);
		}
		c.box(s*17, 18, 24, s*23, 19, 35, c.base);
		c.box(s*16, 20, 28, s*16, 20, 35, c.trim);
	}

	private void archive(int x, int z, int h) {
		if (!c.near(x-18, z-18, x+18, z+18)) return;
		for (int y = 1; y <= h; y++) {
			int d = y%12 < 2 ? 16 : 14;
			course(x, y, z, 13, d, d==16 ? c.trim : y%12<6 ? c.wall : c.glass);
		}
		for (int i = 0; i < 8; i++) {
			int u = x + (int)Math.round(14*Math.sin(i*Math.PI/4));
			int v = z + (int)Math.round(14*Math.cos(i*Math.PI/4));
			post(u, v, 0, h+1, c.base);
		}
		for (int i = 0; i <= 16; i++) {
			int d = chord(16, i);
			course(x, h+i, z, i==16 ? 0 : chord(16,i+1)-1, d, i%4==0 ? c.trim : c.roof);
		}
		c.box(x-4, 1, z+11, x+4, 9, z+17, Blocks.AIR);
		arch(x, 8, z+16, 5, false, c.trim);
		for (int s : SIDES) {
			c.box(x+s*10, 1, z-6, x+s*11, 9, z+6, Blocks.BOOKSHELF);
			bench(x+s*7, z, Blocks.CARTOGRAPHY_TABLE);
		}
		chandelier(x, h+15, z, h+4);
		finial(x, h+17, z, 6);
	}

	/** Rotate a meridian first about the polar axis, then around the vertical. */
	private void band(int r, double tilt, double yaw, Block material) {
		if (!c.near(-r-3, CZ-r-3, r+3, CZ+r+3)) return;
		double a = Math.cos(tilt), b = Math.sin(tilt), d = Math.cos(yaw), e = Math.sin(yaw);
		for (int i = 0; i < 360; i++) {
			double u = r*Math.cos(Math.toRadians(i)), v = r*Math.sin(Math.toRadians(i));
			int x = (int)Math.round(u*d-v*b*e), y = CY + (int)Math.round(v*a);
			int z = CZ+(int)Math.round(u*e+v*b*d);
			int w = i%15==0 ? 2 : 1;
			c.box(x-w, y-w, z-w, x+w, y+w, z+w, i%15==0 ? c.lamp : material);
		}
	}

	private void planet(int x, int y, int z, int r, Block face) {
		for (int i = -r; i <= r; i++) {
			int d = chord(r,i);
			course(x, y+i, z, 0, d, face);
			course(x, y+i, z, 0, d-2, c.lamp);
		}
	}
}
