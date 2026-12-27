package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Orange. A barrel-vaulted casting floor between a pair of counterweighted flywheels. */
final class RoyalFoundry extends CrownLandmarks {
	private static final Block METAL = Blocks.POLISHED_ANDESITE;
	private static final Block BRONZE = Blocks.CUT_COPPER.waxed().exposed();

	RoyalFoundry(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(77, -68, 67, Blocks.POLISHED_TUFF);
		for (int s : SIDES) {
			int x = s * 35;
			// The crane rails span the passage to the tapping floors.
			for (int z = -57; z <= 39; z += 16) {
				post(x, z, 0, 26, METAL);
				if (z < 39) arch(x, 15, z+8, 8, true, c.timber);
				c.box(x-2, 25, z-2, x+2, 26, z+2, BRONZE);
				c.line(x, 16, z, 23*s, 34, z, c.trim);
				c.line(x, 27, z, 25*s, 40, z, c.base);
				bench(22*s, z+4, s < 0 ? Blocks.CRAFTING_TABLE : Blocks.CARTOGRAPHY_TABLE);
			}
			c.box(x-2, 27, -60, x+2, 29, 42, c.base);
			c.box(17*s, 14, -58, 18*s, 16, 39, c.trim);
			for (int z = -49; z < 36; z += 16) post(17*s, z, 0, 14, METAL);
			for (int z = -53; z <= 27; z += 40) {
				int h = z < 0 ? 112 - (z+53) : 49;
				furnace(63*s, z, h);
				duct(35*s, z, s);
			}
			wheel(41*s, 34, 56, 22, 16, s);
			wheel(69*s, 16, 56, 10, 8, -s);
			c.box(38*s, 1, 48, 44*s, 36, 51, c.base);
			c.box(67*s, 1, 48, 71*s, 18, 51, c.base);
			c.box(39*s, 32, 34, 43*s, 36, 59, METAL);
			c.box(67*s, 14, 31, 71*s, 18, 59, METAL);
			c.box(11*s, 0, -46, 13*s, 0, 65, c.base);
			for (int z = -43; z < 65; z += 3) c.put(12*s, 0, z, c.lamp);
		}
		vault();
		for (int z = -43; z <= 33; z += 19) {
			c.box(-35, 26, z-1, 35, 27, z+1, METAL);
			chandelier(0, 26, z, 14);
			for (int s : SIDES) c.box(18*s, 17, z, 18*s, 25, z, Blocks.IRON_CHAIN);
		}
		// The orange core sits inside the back wall, above the copper casting mould.
		c.box(-35, 1, -59, 35, 29, -57, c.base);
		for (int i = -32; i <= 32; i++) {
			int y = 29 + chord(33, i)*2/3;
			c.box(i, 29, -59, i, y, -57, c.wall);
			if (i % 6 == 0) c.box(i, 1, -56, i, y, -56, c.trim);
		}
		wheel(0, 26, -53, 16, 12, 1);
		c.box(-3, 24, -57, 3, 28, -50, c.lamp);
	}

	private void vault() {
		for (int x = -37; x <= 37; x++) {
			if (!c.near(x, -62, x, 44)) continue;
			int y = 27 + chord(37, x)*2/3;
			int lower = Math.abs(x)==37 ? 25 : 27 + chord(37, Math.abs(x)+1)*2/3;
			c.box(x, lower, -62, x, y, 44, Math.abs(x) < 6 ? c.glass : c.roof);
			for (int z = -57; z <= 39; z += 8) {
				c.box(x, lower-1, z, x, y+2, z, c.base);
				c.put(x, y+2, z, x % 7 == 0 ? c.lamp : c.trim);
			}
		}
	}

	private void duct(int x, int z, int s) {
		c.box(x, 17, z-2, x+16*s, 20, z+2, BRONZE);
		c.box(x, 18, z-2, x+16*s, 18, z+2, c.accent);
		for (int i = 3; i < 16; i += 5) {
			c.box(x+i*s, 16, z-3, x+i*s, 21, z+3, c.base);
			c.put(x+i*s, 21, z, c.lamp);
		}
	}

	private void furnace(int x, int z, int h) {
		if (!c.near(x-16, z-16, x+16, z+16)) return;
		for (int y = 1; y <= h; y++) {
			int r = y <= 18 ? 14 : Math.max(6, 14 - (y-18)/3);
			int lip = y % 11 < 2 || y > h-4 ? 2 : 0;
			Block stone = lip > 0 ? c.trim : y < 27 ? c.base : y % 11 == 2 ? METAL : c.wall;
			course(x, y, z, r-2, r+lip, stone);
			if (y == 22 || y == h-3) course(x, y, z, 0, r-3, c.lamp);
		}
		for (int s : SIDES) {
			c.box(x+10*s, 1, z-3, x+16*s, 10, z+3, c.accent);
			c.box(x+16*s, 2, z-2, x+16*s, 7, z+2, c.lamp);
			c.box(x+16*s, 3, z, x+16*s, 7, z, Blocks.IRON_BARS);
			c.box(x+9*s, 1, z-5, x+9*s, 6, z+5, Blocks.CHISELED_COPPER.waxed().exposed());
			bench(x+5*s, z+3, Blocks.CRAFTING_TABLE);
		}
		c.box(x-3, 1, z+10, x+3, 7, z+16, Blocks.AIR);
		arch(x, 6, z+15, 4, false, BRONZE);
		chandelier(x, 21, z, 13);
	}

	private void wheel(int x, int y, int z, int r, int teeth, int hand) {
		int extent = r+3;
		if (!c.near(x-extent, z-2, x+extent, z+5)) return;
		for (int dx = -extent; dx <= extent; dx++) {
			if (!c.near(x+dx, z-2, x+dx, z+2)) continue;
			for (int dy = -extent; dy <= extent; dy++) {
				double distance = Math.sqrt(dx*dx + dy*dy);
				double a = Math.atan2(dy, dx)*teeth / Math.TAU;
				boolean tooth = Math.abs(a - Math.rint(a)) < .24;
				if (distance > r + (tooth ? 3 : 0)) continue;
				boolean spoke = Math.abs(a*.5 - Math.rint(a*.5)) * distance < 2.2;
				if (distance < r-4 && !spoke && distance > 5) continue;
				Block face = distance < 3 ? c.lamp : distance < 5 ? c.trim : distance > r ? c.base
						: distance > r-2 ? BRONZE : distance > r-4 ? c.accent : METAL;
				c.box(x+dx, y+dy, z-2, x+dx, y+dy, z+2, face);
			}
		}
		c.box(x+hand*r/2, y-2, z+3, x+hand*r/2, y+2, z+5, c.trim);
		c.box(x, y-1, z+4, x+hand*r/2, y+1, z+4, c.base);
	}
}
