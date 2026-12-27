package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Violet. Six chapels surround the seventh tower. Its open crown curls around a suspended seed. */
final class PetalCrown extends CrownLandmarks {
	private static final int Z = -15;
	private static final Block PEARL = Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block VIOLET = Blocks.STAINED_GLASS.magenta();

	PetalCrown(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(71, -67, 62, Blocks.PALE_OAK_PLANKS);
		for (int s : SIDES) {
			chapel(59*s, -54, 69);
			chapel(68*s, -2, 46);
			chapel(49*s, 48, 31);
			for (int z = -45; z <= 30; z += 15) {
				post(42*s, z, 0, 24, c.wall);
				if (z < 30) arch(42*s, 15, z+7, 8, true, c.trim);
				c.line(42*s, 23, z, 23*s, 44, Z+(z-Z)/2, c.trim);
				c.line(42*s, 24, z, 23*s, 45, Z+(z-Z)/2, c.glass);
			}
			for (int z = 26; z <= 66; z += 10) {
				post(14*s, z, 0, 8, c.wall);
				finial(14*s, 9, z, 5);
				c.line(14*s, 10, z, 21*s, 19, z, c.trim);
				c.line(14*s, 10, z, 17*s, 22, z, VIOLET);
			}
		}
		sanctum();
		petals();
	}

	private void chapel(int x, int z, int h) {
		if (!c.near(x-16, z-16, x+16, z+16)) return;
		for (int y = 1; y <= h; y++) {
			int d = y < 4 || y > h-3 ? 14 : 12;
			course(x, y, z, 10, d, y%13 < 2 ? c.trim : c.wall);
		}
		for (int s : SIDES) {
			for (int y = 5; y < h-11; y += 13) {
				c.box(x+s*10, y, z-2, x+s*12, y+8, z+2, c.glass);
				if (y > 5 || s < 0) c.box(x-2, y, z+s*10, x+2, y+8, z+s*12, VIOLET);
			}
			for (int t : SIDES) {
				post(x+s*9, z+t*9, 0, h+1, c.base);
				finial(x+s*9, h+2, z+t*9, 12);
			}
			bench(x+6*s, z, Blocks.CRAFTING_TABLE);
			c.box(x+8*s, 1, z-3, x+8*s, 7, z+3, Blocks.BOOKSHELF);
		}
		c.box(x-3, 1, z+9, x+3, 8, z+15, Blocks.AIR);
		arch(x, 8, z+14, 4, false, c.trim);
		for (int i = 0; i < 34; i++) {
			int d = i < 8 ? 11+i/2 : 1+(34-i)*(34-i)/48;
			course(x, h+i, z, Math.max(0,d-2), d, i%6==0 ? c.trim : i < 11 ? VIOLET : c.roof);
		}
		finial(x, h+34, z, 10);
		chandelier(x, h+31, z, h+22);
	}

	private void sanctum() {
		for (int i = 0; i < 12; i++) {
			double a = (i+.5) * Math.TAU / 12;
			int x = (int)Math.round(32*Math.sin(a)), z = Z+(int)Math.round(32*Math.cos(a));
			post(x, z, 0, 33, c.trim);
			if (Math.abs(x) > 14) bench(x*2/3, Z+(z-Z)*2/3, Blocks.CARTOGRAPHY_TABLE);
			for (int j = 0; j <= 9; j++) {
				double t = (j-4.5)*Math.PI/58 + a + Math.PI/12;
				int u = (int)Math.round(32*Math.sin(t)), v = Z+(int)Math.round(32*Math.cos(t));
				int y = 30 - Math.abs(j*2-9);
				c.box(u-1, y, v-1, u+1, 34, v+1, j%3==0 ? c.trim : c.glass);
				c.put(u, y-1, v, PEARL);
			}
		}
		for (int y = 35; y <= 65; y++) {
			int r = 9+(65-y)*(65-y)/34;
			course(0, y, Z, r-3, r, y%5==0 ? c.trim : y%5==1 ? c.accent : c.roof);
		}
		course(0, 65, Z, 0, 8, PEARL);
		chandelier(0, 64, Z, 43);
		for (int r = 4; r <= 30; r += 6) course(0, 0, Z, r-1, r, c.accent);
	}

	private void petals() {
		if (!c.near(-43, Z-43, 43, Z+43)) return;
		for (int i = 0; i < 7; i++) {
			double a = i*Math.TAU/7;
			double dx = Math.sin(a), dz = Math.cos(a);
			for (int j = 0; j <= 64; j++) {
				double f = j/64.0;
				double distance = 8 + 26*Math.sin(f*2.29);
				int width = (int)Math.round(11*Math.sin(f*Math.PI));
				int y = 57+j;
				int x = (int)Math.round(dx*distance), z = Z+(int)Math.round(dz*distance);
				if (!c.near(x-width-2,z-width-2,x+width+2,z+width+2)) continue;
				for (int w = -width; w <= width; w++) {
					int u = x+(int)Math.round(dz*w-dx*w*w*.035);
					int v = z-(int)Math.round(dx*w+dz*w*w*.035);
					Block tissue = w==0 ? c.accent : Math.abs(w)==width ? c.trim : w%4==0 ? c.wall : VIOLET;
					c.box(u-1, y, v-1, u+1, y+1, v+1, tissue);
				}
				if (j == 64) finial(x, y+1, z, 10);
			}
		}
		for (int h = -20; h <= 20; h++) {
			int d = 2+chord(20,h)*3/5;
			course(0, 91+h, Z, 0, d, h%7==0 ? c.trim : c.glass);
			course(0, 91+h, Z, 0, d-2, PEARL);
		}
	}
}
