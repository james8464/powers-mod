package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Green. Delegates meet inside the old tree. The two root stairs lead to its reading gallery. */
final class ParliamentTree extends CrownLandmarks {
	private static final Block BARK = Blocks.DARK_OAK_WOOD;
	private static final Block SAPWOOD = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final int Z = -17;
	// Convex bough sections occupy a single vertical span per column.
	private final int[] lower = new int[256], upper = new int[256];
	// Junctions are placed individually. The oldest boughs spread low over the court.
	private static final int[][] BOUGHS = {
			{-37,58,6, -63,74,9, 20}, {32,49,9, 60,68,7, 24},
			{15,58,12, 36,87,14, 18}, {-20,49,16, -36,62,11, 18},
			{-41,66,-34, -58,88,-52, 21}, {32,61,-39, 54,74,-53, 23},
			{10,75,-34, 18,98,-52, 23}, {-15,77,-4, -29,103,15, 25},
			{28,78,-8, 48,96,2, 27}, {-12,79,-29, -20,109,-39, 28},
			{-5,98,-9, 5,119,-5, 26}
	};

	ParliamentTree(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(44, -60, 39, Blocks.MOSS_BLOCK);
		for (int s : SIDES) {
			limb(20*s, 36, -9, 51*s, 6, 14, 8, 4);
			limb(51*s, 6, 14, 76*s, 1, 22, 4, 1);
			limb(20*s, 29, -28, 74*s, 2, -50, 8, 2);
			limb(19*s, 32, 4, 33*s, 3, 54, 8, 3);
			limb(33*s, 3, 54, 28*s, 1, 72, 3, 1);
		}
		trunk();
		// The outer houses rest on low forks, with knotted roots exposed below the masonry.
		for (int s : SIDES) {
			limb(23*s, 16, -1, 51*s, 34, 22, 8, 5);
			limb(51*s, 34, 22, 59*s, 3, 26, 6, 4);
			limb(59*s, 3, 26, 74*s, 1, 49, 5, 1);
			limb(59*s, 3, 26, 49*s, 1, 57, 5, 1);
			foliage(48*s, 32, 22, 15, 5);
			foliage(62*s, 11, 29, 11, 5);
			foliage(34*s, 7, 44, 9, 4);
		}
		for (int[] arm : BOUGHS) {
			int u = arm[0], h = arm[1], v = arm[2];
			int x = arm[3], y = arm[4], z = arm[5], width = arm[6];
			limb(0, Math.min(h-20, 70), Z, u, h, v, 9, 5);
			limb(u, h, v, x, y, z, 5, 2);
			foliage(x, y, z, width, width/2);
			int split = Integer.signum(x);
			limb(u, h, v, u-10*split, y+3, v+4, 4, 2);
			foliage(u-10*split, y+3, v+4, width/2+3, 8);
			if (h < 75 && v < 0) lantern(u, h, v);
		}
		for (int s : SIDES) {
			gallery(s);
			for (int z = -28; z <= -4; z += 12) bench(18*s, z, Blocks.CARTOGRAPHY_TABLE);
			for (int z = 25; z < 70; z += 14) {
				post(22*s, z, 0, 5, SAPWOOD);
				c.put(22*s, 6, z, c.lamp);
				foliage(22*s, 9, z, 5, 3);
			}
		}
		archive();
		new BoughPalace(c).build();
	}

	// Leave a high lantern well beneath the canopy. Hold the reading deck up on the roots
	// between the desks, leaving the two gaps for the stair landings and the dais open.
	private void archive() {
		if (!c.near(-26,Z-26,26,Z+26)) return;
		for (int x=-18; x<=18; x++) {
			int d=chord(18,x);
			c.box(x,18,Z-d,x,29,Z+d,Blocks.AIR);
			c.box(x,30,Z-d,x,30,Z+d,BARK);
		}
		for (int r=5; r<=18; r++) {
			int y=29-(r-5)*(r-5)/26;
			course(0,y,Z,r-1,r,r%4==1 ? c.roof : SAPWOOD);
		}
		for (int s : SIDES) {
			// Root brackets curve in under the open floor. The forest side keeps a wider passage.
			for (int dz : new int[]{-16,-6,6,16}) {
				int x=(Math.abs(dz)==16 ? 14 : 21)*s, z=Z+dz;
				c.box(x-1,1,z-1,x+1,2,z+1,c.base);
				c.box(x-1,3,z-1,x+1,14,z+1,BARK);
				c.box(x-s,3,z,x-s,10,z,c.trim);
				c.put(x-s,6,z,c.lamp);
				for (int t : SIDES) {
					c.box(x,2,z+2*t,x,4,z+2*t,Blocks.MOSS_BLOCK);
					c.put(x,5,z+2*t,Blocks.FLOWERING_AZALEA_LEAVES);
					c.line(x,8,z,x,14,z+5*t,SAPWOOD);
					c.line(x,9,z,x,15,z+5*t,c.trim);
				}
			}
			for (int dz : new int[]{-15,-9,-2,5,11}) {
				int x=chord(18,dz)*s, z=Z+dz;
				int length=3+Math.floorMod(x*3+dz,6);
				c.box(x,15,z,x,17,z,Blocks.DARK_OAK_WOOD);
				c.put(x,18,z,Blocks.LANTERN);
				c.box(x-s,16-length,z,x-s,16,z,Blocks.AZALEA_LEAVES);
				c.box(x-s,14,z-1,x-s,16,z+1,Blocks.FLOWERING_AZALEA_LEAVES);
				c.put(x-s,15-length,z,Blocks.SHROOMLIGHT);
			}
			for (int dz : new int[]{-19,-12,0,12,19}) {
				int x=(chord(24,dz)-1)*s, z=Z+dz;
				c.box(x,7,z,x,14,z,c.trim);
				c.box(x-1,9,z-1,x+1,10,z+1,c.roof);
				c.put(x,8,z,c.lamp);
				c.box(x,16,z,x,21,z,Blocks.BOOKSHELF);
				c.put(x,22,z,c.lamp);
			}
			for (int t : SIDES) {
				c.line(s*5,17,Z+t*5,s*11,28,Z+t*11,BARK);
				c.line(s*5,16,Z+t*5,s*11,27,Z+t*11,c.trim);
				c.box(s*5,12,Z+t*5,s*5,16,Z+t*5,Blocks.IRON_CHAIN);
				c.put(s*5,11,Z+t*5,Blocks.SHROOMLIGHT);
			}
		}
		// A luminous acorn over the open aisle with a cupped crown of overlapping leaves.
		c.box(0,18,Z,0,30,Z,BARK);
		for (int h=0; h<=9; h++) {
			int r=h<=4 ? 1+h : 8-h/2;
			course(0,10+h,Z,0,r-1,h>=7 ? BARK : c.lamp);
			course(0,10+h,Z,r,r,h>=7 ? c.roof : h==6 ? c.trim : Blocks.STAINED_GLASS.lime());
			for (int s : SIDES) {
				c.put(r*s,10+h,Z,SAPWOOD);
				c.put(0,10+h,Z+r*s,SAPWOOD);
			}
		}
		course(0,17,Z,5,7,Blocks.AZALEA_LEAVES);
		course(0,18,Z,4,6,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(0,9,Z,Blocks.SHROOMLIGHT);
	}

	private void trunk() {
		if (!c.near(-38, Z-38, 38, Z+38)) return;
		for (int x = -38; x <= 38; x++) {
			if (!c.near(x, Z-38, x, Z+38)) continue;
			for (int dz = -38; dz <= 38; dz++) {
				int z = Z+dz;
				if (!c.near(x, z, x, z)) continue;
				int r = (int)Math.round(Math.sqrt(x*x + dz*dz));
				double a = Math.atan2(x, dz);
				int edge = 29 + (int)Math.round(2*Math.cos(9*a) + Math.sin(15*a));
				if (r < 26) {
					c.put(x, 0, z, r%6==0 ? SAPWOOD : r%6==1 ? c.trim : c.timber);
					if (r > 17) c.put(x, 15, z, r==18 ? c.trim : c.timber);
					if (r == 18 && Math.abs(x) > 5) c.put(x, 16, z, c.base);
				}
				if (r > edge+6) continue;
				if (r <= edge) c.box(x, 57, z, x, 71, z, r < 10 ? c.glass : BARK);
				if (r < 25) continue;
				int gap = Math.abs(x);
				int base = dz > 0 && gap <= 16 ? 23 + chord(16, gap)
						: Math.abs(dz) < 6 ? 8 : 1;
				int top = r > edge ? 40 - (r-edge)*6 : 57;
				if (top < base) continue;
				c.box(x, base, z, x, top, z, r == edge || (x+z)%7==0 ? SAPWOOD : BARK);
				if (r == 25 && base == 1) {
					c.box(x, 2, z, x, 6, z, Blocks.BOOKSHELF);
					c.box(x, 17, z, x, 20, z, Blocks.BOOKSHELF);
				}
				if (Math.sin(12*a) > .7 && r <= edge) c.box(x, Math.max(32, base), z, x, 46, z, c.glass);
			}
		}
	}

	private void gallery(int s) {
		int x = 11*s;
		for (int i = 1; i <= 15; i++) {
			int z = 41-i;
			if (i > 1) c.box(x-2, 1, z, x+2, i-1, z, BARK);
			for (int dx = -2; dx <= 2; dx++) c.stair(x+dx, i, z, Blocks.DARK_OAK_STAIRS, Direction.NORTH);
			c.box(x+3*s, 1, z, x+3*s, i+1, z, i%4==0 ? c.trim : SAPWOOD);
		}
		c.box(x-2, 14, 0, x+2, 15, 25, c.timber);
		for (int i : SIDES) {
			c.box(x+3*i, 15, 5, x+3*i, 16, 25, SAPWOOD);
			for (int z = 6; z <= 25; z += 6) c.put(x+3*i, 17, z, c.lamp);
		}
		post(x, 21, 0, 13, BARK);
	}

	private void limb(int x, int y, int z, int u, int v, int w, int start, int end) {
		if (!c.near(Math.min(x,u)-start, Math.min(z,w)-start, Math.max(x,u)+start, Math.max(z,w)+start)) return;
		java.util.Arrays.fill(upper, 0);
		int length = Math.max(Math.abs(y-v), Math.max(Math.abs(x-u), Math.abs(z-w)));
		for (int step = 0; step <= length; step++) {
			int d = start + (end-start)*step/length;
			int a = x + (u-x)*step/length, b = y+(v-y)*step/length, f = z+(w-z)*step/length;
			if (!c.near(a-d, f-d, a+d, f+d)) continue;
			for (int px = Math.max(c.minX,a-d); px <= Math.min(c.minX+15,a+d); px++) {
				int depth = Math.abs(px-a) <= d/2 ? d : d/2;
				for (int pz = Math.max(c.minZ,f-depth); pz <= Math.min(c.minZ+15,f+depth); pz++) {
					int i = (px-c.minX)*16+pz-c.minZ;
					if (upper[i] == 0 || lower[i] > b-depth) lower[i] = Math.max(1,b-depth);
					upper[i] = Math.max(upper[i], b+depth);
				}
			}
		}
		for (int i = 0; i < 256; i++) {
			if (upper[i] == 0) continue;
			int px = c.minX+i/16, pz = c.minZ+i%16;
			c.box(px, lower[i], pz, px, upper[i], pz, BARK);
			if ((px*31+pz*41 & 7) < 3) c.put(px, upper[i]+1, pz, Blocks.MOSS_BLOCK);
		}
	}

	private void foliage(int x, int y, int z, int r, int h) {
		if (!c.near(x-r, z-r, x+r, z+r)) return;
		for (int u = Math.max(c.minX,x-r); u <= Math.min(c.minX+15,x+r); u++) {
			for (int w = Math.max(c.minZ,z-r); w <= Math.min(c.minZ+15,z+r); w++) {
				int hash = (u*149 + w*217 + u*w*7) & 31;
				double curl = Math.sin(u*.43+w*.16) + Math.cos(w*.55-u*.24) + .7*Math.sin((u+w)*.74);
				double edge = r + Math.min(0, curl*2.4) - hash*.04;
				double d = edge*edge - (u-x)*(u-x) - (w-z)*(w-z);
				if (d < 0 || edge <= 0) continue;
				int rise = (int)Math.round(Math.sqrt(d)*h/r);
				int top = y + rise + (int)Math.round(curl*.6);
				int low = Math.min(top, y-rise/2-hash%3);
				var leaf = curl > 1.1 || hash == 7 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
				c.box(u, low, w, u, Math.min(low+1,top), w, Blocks.AZALEA_LEAVES);
				c.box(u, Math.max(low,top-2), w, u, top, w, leaf);
				if (hash == 4 && h > 5 && rise < h*2/3) {
					int tail = low-4-Math.floorMod(11*u+5*w,13);
					c.box(u, tail, w, u, low, w, leaf);
					c.put(u, tail-1, w, c.lamp);
				}
			}
		}
	}

	private void lantern(int x, int y, int z) {
		c.box(x, y-23, z, x, y, z, Blocks.IRON_CHAIN);
		for (int i = -4; i <= 4; i++) {
			int r = 4-Math.abs(i)*3/4;
			course(x, y-23+i, z, 0, r, Math.abs(i)==4 ? c.trim : c.glass);
			course(x, y-23+i, z, 0, r-1, c.lamp);
		}
	}
}
