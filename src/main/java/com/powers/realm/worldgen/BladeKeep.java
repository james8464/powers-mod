package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Red. A broken sword stands guard above the muster hall. Stairways on both flanks reach the battlements. */
final class BladeKeep extends CrownLandmarks {
	private static final Block IRON = Blocks.POLISHED_ANDESITE;
	private static final Block RED = Blocks.RED_NETHER_BRICKS;

	BladeKeep(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(70, -64, 52, Blocks.DEEPSLATE_TILES);
		for (int s : SIDES) {
			fort(s*62, -55, 56);
			fort(s*62, 50, 36);
			fort(s*33, 19, 48);
			for (int z = -48; z <= 12; z += 12) {
				post(23*s, z, 0, 28, c.base);
				arch(23*s, 18, z+6, 6, true, RED);
				if (z < 12) {
					c.box(33*s, 1, z, 34*s, 30, z+12, c.wall);
					c.box(33*s, 6, z+3, 34*s, 22, z+9, c.glass);
					c.box(33*s, 4, z+6, 35*s, 26, z+6, c.trim);
					c.box(33*s, 15, z+2, 35*s, 16, z+10, c.base);
					c.line(46*s, 1, z, 35*s, 24, z, RED);
					c.line(47*s, 1, z, 35*s, 26, z, c.trim);
					bench(18*s, z+6, s < 0 ? Blocks.FLETCHING_TABLE : Blocks.CRAFTING_TABLE);
				}
			}
			c.box(12*s, 1, 16, 32*s, 30, 19, c.base);
			c.box(12*s, 22, 19, 32*s, 24, 20, c.trim);
			post(12*s, 21, 0, 14, RED);
			banner(19*s, 20);
			wallWalk(s);
		}
		c.box(-33, 1, -53, 33, 30, -50, c.base);
		for (int x = -30; x <= 30; x += 10) {
			c.box(x-3, 5, -53, x+3, 25, -50, c.glass);
			post(x, -49, 0, 30, RED);
		}
		arch(0, 12, 21, 12, false, c.trim);
		arch(0, 12, 18, 12, false, RED);
		c.box(-13, 25, 16, 13, 30, 19, c.base);
		// The trusses criss-cross beneath a gabled roof with a separate copper ridge.
		for (int x = -37; x <= 37; x++) {
			int d = Math.abs(x), y = 62 - d;
			c.box(x, y, -55, x, y+1, 23, d % 9 == 0 ? c.trim : c.roof);
			if (y >= 30) {
				c.box(x, 30, -52, x, y, -51, RED);
				c.box(x, 30, 17, x, y, 18, d % 6 == 0 ? c.base : RED);
			}
			for (int z = -48; z <= 12; z += 12) {
				c.box(x, y-2, z, x, y+2, z, c.base);
				if (d <= 23) c.box(x, 28, z, x, 29, z, c.timber);
			}
		}
		for (int z = -36; z <= 12; z += 24) chandelier(0, 28, z, 11);
		roseWindow();
		blade();
	}

	// The red and gold leadwork surrounds an eight-pointed star over the main gate.
	private void roseWindow() {
		if (!c.near(-11,17,11,21)) return;
		for (int x = -11; x <= 11; x++) {
			for (int y = -11; y <= 11; y++) {
				int r = (int)Math.round(Math.hypot(x,y));
				if (r > 11) continue;
				boolean spoke = x==0 || y==0 || Math.abs(x)==Math.abs(y);
				Block edge = r==11 ? c.base : r==10 || r==4 ? c.trim : spoke ? c.lamp : c.glass;
				c.box(x, 43+y, 17, x, 43+y, 19, edge);
				if (r==11 || r==4) c.put(x,43+y,20,edge);
				if (r<=2) c.put(x,43+y,20,c.lamp);
			}
		}
	}

	private void wallWalk(int s) {
		int x = 62*s;
		c.box(x-3, 1, -41, x+3, 10, 37, c.base);
		c.box(x-4, 10, -41, x+4, 10, 37, c.trim);
		c.box(x+4*s, 11, -41, x+4*s, 12, 37, RED);
		for (int z = -40; z <= 36; z += 4) c.box(x+4*s, 13, z, x+4*s, 14, z+1, c.base);
		for (int i = 1; i <= 10; i++) {
			int u = (48+i)*s;
			if (i > 1) c.box(u, 1, -3, u, i-1, 3, c.base);
			for (int z = -3; z <= 3; z++) c.stair(u, i, z, Blocks.DEEPSLATE_BRICK_STAIRS,
					s > 0 ? Direction.EAST : Direction.WEST);
		}
	}

	private void fort(int x, int z, int h) {
		if (!c.near(x-17, z-17, x+17, z+17)) return;
		for (int y = 1; y <= h; y++) {
			int r = y < 5 || y > h-5 ? 15 : 13;
			Block face = y % 12 == 4 ? c.trim : y % 12 == 5 ? RED : c.base;
			course(x, y, z, 11, r, face);
		}
		course(x, h, z, 0, 15, c.wall);
		course(x, h+1, z, 14, 15, RED);
		for (int i = 0; i < 16; i++) {
			int u = x + (int)Math.round(14*Math.sin(i*Math.PI/8));
			int v = z + (int)Math.round(14*Math.cos(i*Math.PI/8));
			c.box(u-1, h+2, v-1, u+1, h+4, v+1, c.base);
			if (i % 4 == 0) finial(u, h+5, v, 6);
			else c.put(u, h+4, v, c.lamp);
		}
		for (int s : SIDES) {
			for (int y = 9; y < h-9; y += 12) {
				c.box(x-1, y, z+s*11, x+1, y+5, z+s*13, c.glass);
				c.box(x+s*11, y, z-1, x+s*13, y+5, z+1, c.glass);
				c.box(x, y, z+s*12, x, y+5, z+s*12, c.lamp);
				c.box(x+s*12, y, z, x+s*12, y+5, z, c.lamp);
				c.box(x-2, y-1, z+s*13, x+2, y-1, z+s*14, RED);
				c.box(x+s*13, y-1, z-2, x+s*14, y-1, z+2, RED);
				c.put(x, y+6, z+s*13, c.trim);
				c.put(x+s*13, y+6, z, c.trim);
			}
			// Split pennants hang on brackets clear of the archers' windows.
			int u = x+s*7;
			c.box(u-2, 19, z+10, u+2, 19, z+14, c.timber);
			for (int i = -2; i <= 2; i++) {
				c.box(u+i, 6+Math.abs(i), z+14, u+i, 18, z+14, Math.abs(i)==2 ? c.wall : Blocks.WOOL.red());
				c.put(u+i, 14-Math.abs(i), z+14, c.trim);
				c.put(u+i, 10+Math.abs(i), z+14, c.trim);
			}
			c.put(u, 20, z+14, c.lamp);
			bench(x+7*s, z, Blocks.FLETCHING_TABLE);
			c.box(x+9*s, 1, z-5, x+10*s, 4, z+5, Blocks.BOOKSHELF);
		}
		c.box(x-3, 1, z+9, x+3, 7, z+16, Blocks.AIR);
		arch(x, 6, z+14, 4, false, RED);
		chandelier(x, h, z, h-10);
	}

	private void banner(int x, int z) {
		for (int i = -3; i <= 3; i++) {
			c.box(x+i, 6+Math.abs(i), z, x+i, 26, z, Math.abs(i)==3 ? c.trim : Blocks.WOOL.red());
			c.put(x+i, 17-Math.abs(i), z, c.trim);
			c.put(x+i, 11+Math.abs(i), z, c.trim);
		}
	}

	private void blade() {
		if (!c.near(-25, -10, 25, 6)) return;
		for (int y = 46; y <= 100; y++) {
			int w = Math.min(8, (y-43)/3);
			c.box(-w, y, -5, w, y, 1, IRON);
			c.box(-w, y, 2, w, y, 2, Blocks.SMOOTH_QUARTZ);
			c.box(-2, y, -6, 2, y, 3, c.base);
			c.put(0, y, 3, y%9==0 ? c.lamp : c.accent);
		}
		for (int i = -24; i <= 24; i++) {
			int y = 100 - i*i/64;
			c.box(i, y-3, -6, i, y+3, 2, c.trim);
			c.box(i, y-1, -7, i, y+1, 3, RED);
		}
		c.box(-3, 103, -5, 3, 124, 1, c.timber);
		for (int y = 104; y < 124; y += 4) course(0, y, -2, 3, 5, c.base);
		for (int y = -5; y <= 5; y++) {
			course(0, 126+y, -2, 0, 7-Math.abs(y), y%4==0 ? c.trim : c.accent);
			c.box(-5+Math.abs(y), 100+y, 4, 5-Math.abs(y), 100+y, 5, c.glass);
			c.put(0, 100+y, 5, c.lamp);
		}
	}
}
