package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Blue. The layered eaves of the tide tower curl up at the corners like breaking waves. */
final class TidePalace extends CrownLandmarks {
	private static final Block JADE = Blocks.DARK_PRISMARINE;
	private static final Block FOAM = Blocks.SMOOTH_QUARTZ;

	TidePalace(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(81, -68, 66, Blocks.PRISMARINE_BRICKS);
		pavilion(0, -20, 38, 5);
		for (int s : SIDES) {
			pavilion(65*s, -46, 19, 3);
			pavilion(65*s, 35, 18, 2);
			for (int z = -26; z <= 14; z += 8) {
				post(59*s, z, 0, 10, c.timber);
				post(71*s, z, 0, 10, c.timber);
			}
			for (int i = -9; i <= 9; i++) {
				int y = 15 - Math.abs(i)/2;
				c.box(65*s+i, y, -33, 65*s+i, y+1, 21, i%5==0 ? c.trim : c.roof);
			}
			for (int z = -42; z < 12; z += 12) {
				post(19*s, z, 0, 20, c.timber);
				bench(24*s, z, s < 0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.CRAFTING_TABLE);
				c.box(19*s, 20, z, 19*s, 21, z+12, c.trim);
			}
			for (int z = -29; z <= 9; z += 19) {
				c.box(9*s, 1, z, 15*s, 1, z+3, c.timber);
				for (int i = 0; i <= 5; i++) {
					c.stair((10+i)*s, 1, z+5, Blocks.DARK_OAK_STAIRS, Direction.SOUTH);
					c.stair((10+i)*s, 1, z-2, Blocks.DARK_OAK_STAIRS, Direction.NORTH);
				}
				c.put(14*s, 2, z+2, c.lamp);
			}
			pond(29*s, 40, s);
			gate(17*s);
		}
		for (int z = -41; z <= 8; z += 16) {
			c.box(-19, 19, z, 19, 21, z+1, c.timber);
			chandelier(0, 19, z, 8);
		}
		for (int x = -29; x <= 29; x++) {
			int y = 30 + x*x/122;
			c.box(x, y, 58, x, y+2, 62, c.roof);
			c.box(x, y, 57, x, y, 63, c.trim);
			if (x%5==0) c.put(x, y+2, 62, FOAM);
		}
		c.box(-25, 22, 59, 25, 24, 61, c.timber);
		c.box(-3, 23, 59, 3, 30, 62, JADE);
		c.box(-2, 25, 62, 2, 28, 62, c.accent);
		c.put(0, 26, 62, c.lamp);
	}

	private void gate(int x) {
		c.box(x-2, 1, 58, x+2, 33, 62, c.timber);
		c.box(x-3, 1, 57, x+3, 4, 63, c.base);
		for (int y = 6; y < 32; y += 11) c.box(x-3, y, 57, x+3, y, 63, c.trim);
		c.box(x-4, 27, 58, x+4, 30, 62, c.timber);
		c.box(x-7, 16, 60, x-7, 22, 60, Blocks.IRON_CHAIN);
		c.box(x-8, 14, 59, x-6, 16, 61, c.lamp);
	}

	private void pavilion(int x, int z, int half, int levels) {
		if (!c.near(x-half, z-half, x+half, z+half)) return;
		int y = 0;
		for (int i = 0; i < levels; i++) {
			int r = half - i*(half > 20 ? 5 : 3);
			int eaves = y + (i==0 && levels==5 ? 23 : 13);
			int d = r - (r >= 20 ? 7 : 5);
			c.box(x-d, y, z-d, x+d, y, z+d, i==0 ? c.timber : JADE);
			for (int s : SIDES) {
				for (int u = -d; u <= d; u++) {
					int j = Math.abs(u);
					int low = i==0 && j <= Math.min(d/2, 8) ? eaves-3 : y+1;
					if (low > y+1) {
						c.box(x+u, low, z+s*d, x+u, eaves, z+s*d, c.trim);
						c.box(x+s*d, low, z+u, x+s*d, eaves, z+u, c.trim);
					} else {
						Block b = j==d || u%6==0 ? c.timber : j%3==0 ? FOAM : c.glass;
						c.box(x+u, low, z+s*d, x+u, eaves, z+s*d, b);
						c.box(x+s*d, low, z+u, x+s*d, eaves, z+u, b);
						if (j%6==1) {
							c.put(x+u, low+4, z+s*d, c.lamp);
							c.put(x+s*d, low+4, z+u, c.lamp);
						}
					}
				}
				for (int t : SIDES) post(x+s*d, z+t*d, y, eaves-y, c.timber);
				c.box(x-d, eaves-1, z+s*d, x+d, eaves+1, z+s*d, c.trim);
				c.box(x+s*d, eaves-1, z-d, x+s*d, eaves+1, z+d, c.trim);
			}
			if (i==0 && half < 20) {
				for (int s : SIDES) {
					bench(x+s*8, z, Blocks.CARTOGRAPHY_TABLE);
					c.box(x+s*10, 1, z-5, x+s*11, 5, z+5, Blocks.BOOKSHELF);
				}
				chandelier(x, eaves+3, z, 8);
			}
			roof(x, eaves, z, r);
			y = eaves + r/4;
		}
		finial(x, y, z, 13);
	}

	private void roof(int x, int y, int z, int r) {
		for (int dx = -r; dx <= r; dx++) {
			if (!c.near(x+dx, z-r, x+dx, z+r)) continue;
			for (int dz = -r; dz <= r; dz++) {
				int u = x+dx, v = z+dz;
				if (!c.near(u,v,u,v)) continue;
				int d = Math.max(Math.abs(dx),Math.abs(dz));
				int corner = Math.max(0,Math.min(Math.abs(dx),Math.abs(dz))-r+10);
				int h = y + (r-d)*(r-d)/(4*r) + corner*corner/14;
				c.box(u, h-1, v, u, h, v, d==r ? c.trim : c.roof);
				if (Math.abs(dx)==Math.abs(dz) || Math.min(Math.abs(dx),Math.abs(dz))%6==0) {
					c.put(u, h+1, v, d==r ? c.lamp : JADE);
				}
			}
		}
	}

	private void pond(int x, int z, int s) {
		for (int r = 20; r >= 1; r--) {
			course(x, 0, z, r, r, r==20 ? FOAM : r%6==0 ? Blocks.PACKED_ICE : c.glass);
		}
		for (int i = -12; i <= 12; i++) {
			int h = 3+(int)Math.round(3*Math.sin(i*.25));
			int offset = (int)Math.round(4*Math.cos(i*.21));
			c.box(x+i, 1, z+offset, x+i, h+1, z+offset+1, c.glass);
			c.put(x+i, h+1, z+offset, FOAM);
			if (i%4==0) c.put(x+i, h+2, z+offset+s, c.lamp);
		}
	}
}
