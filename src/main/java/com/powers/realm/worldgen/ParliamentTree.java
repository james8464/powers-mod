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
			// A split trunk bears the outer reading houses. Let the fork show below the sill.
			limb(51*s,34,22,54*s,21,27,6,4);
			limb(54*s,21,27,59*s,3,26,4,5);
			limb(63*s,34,21,54*s,21,27,3,4);
			limb(58*s,34,31,54*s,21,27,3,4);
			limb(54*s,21,27,43*s,26,39,4,2);
			limb(43*s,26,39,39*s,33,40,2,1);
			foliage(39*s,32,40,s>0 ? 8 : 13,7);
			foliage(60*s,18,26,11,7);
			limb(59*s, 3, 26, 74*s, 1, 49, 5, 1);
			limb(59*s, 3, 26, 49*s, 1, 57, 5, 1);
			foliage(48*s, 32, 22, 15, 5);
			foliage(62*s, 11, 29, 11, 5);
			foliage(34*s, 7, 44, 9, 4);
		}
		// The west fork reaches over the side path. The eastern one sweeps behind the lookout.
		limb(-44,58,1,-69,64,27,5,3);
		limb(-69,64,27,-62,83,43,3,1);
		foliage(-66,80,39,16,11);
		limb(-69,64,27,-75,55,37,3,1);
		foliage(-74,55,37,10,9);
		limb(38,61,4,62,76,30,5,3);
		limb(62,76,30,48,89,40,4,2);
		foliage(48,91,40,10,8);
		foliage(64,78,29,16,10);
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
		// Small lateral shoots carry the three fringe clusters above the paths.
		spray(66,18,30,2,2,3);
		spray(-35,31,51,2,2,4);
		spray(-71,75,26,3,3,3);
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
			// Two shoots open from the side lintel above the old root tunnel.
			for (int t:SIDES) {
				HallGlass.bud(c,25*s,Z+3*t);
				c.box(24*s,8,Z+t,24*s,8,Z+5*t,SAPWOOD);
				c.box(24*s,9,Z+5*t,24*s,14,Z+5*t,BARK);
				c.put(24*s,13,Z+4*t,c.trim);
			}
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
				for (int d=5;d<=11;d++) {
					int y=16+(d-5)*2;
					c.box(s*d,y,Z+t*d,s*d,y+2,Z+t*d,BARK);
					c.box(s*d,y,Z+t*(d-1),s*d,y+1,Z+t*d,c.trim);
				}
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
			int grain=RealmLandscape.hash(px>>1,(pz+px/3)>>1);
			Block wood=grain%6==0 ? Blocks.SPRUCE_WOOD : grain%10==1 ? SAPWOOD : BARK;
			c.box(px,lower[i],pz,px,upper[i],pz,wood);
			if (RealmLandscape.noise(px,pz,5)>.02) {
				c.put(px,upper[i]+1,pz,Blocks.MOSS_BLOCK);
				if (upper[i]<23 && grain%3==0) c.put(px,upper[i]+2,pz,Blocks.AZALEA_LEAVES);
			}
		}
	}

	// Each fork carries a shaded heart and a succession of uneven, sunlit sprays.
	// Clip the lobes to their parent envelope so gaps between branches stay open.
	private void foliage(int x,int y,int z,int r,int h) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		if (r<7) {
			spray(x,y,z,r,h,0);
			return;
		}
		int seed=RealmLandscape.hash(x,z);
		spray(x,y-2,z,r*3/5,Math.max(4,h*2/3),1);
		for (int i=0;i<8;i++) {
			double angle=i*2.4+seed%9;
			int radius=Math.max(4,r*(6+((seed>>i)&3))/17);
			int shift=i==0 ? 0 : r-radius;
			int u=x+(int)Math.round(Math.cos(angle)*shift);
			int v=z+(int)Math.round(Math.sin(angle)*shift);
			int height=Math.max(4,h*3/4);
			int top=i==0 ? y+h : y-2+h*((seed>>(2*i))&7)/7;
			spray(u,Math.max(height+2,top-height),v,radius,height,i+seed%9);
		}
	}

	private void spray(int x,int y,int z,int r,int h,int tone) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		Block shade=tone%3==1 ? Blocks.OAK_LEAVES : Blocks.DARK_OAK_LEAVES;
		for (int u=Math.max(x-r,c.minX);u<=Math.min(x+r,c.minX+15);u++) {
			for (int v=Math.max(z-r,c.minZ);v<=Math.min(z+r,c.minZ+15);v++) {
				int seed=RealmLandscape.hash(u,v);
				int d=r*r-(u-x)*(u-x)-(v-z)*(v-z)-seed%r;
				if (d<0) continue;
				int rise=(int)Math.round(h*Math.sqrt(d)/r);
				int low=Math.max(1,y-rise+seed%3-1), high=Math.min(136,y+rise+seed%2);
				if (low>high) continue;
				Block leaf=tone%5==0 && rise>=h-2 ? Blocks.FLOWERING_AZALEA_LEAVES
						: tone%3==0 ? Blocks.OAK_LEAVES : Blocks.AZALEA_LEAVES;
				// At the rim, the next column can be several blocks shorter. Thicken
				// the shell only there to bind the outer sprays into the canopy.
				int overlap=rise>=h*3/4 ? 2 : 4;
				c.box(u,low,v,u,Math.min(high,low+overlap),v,shade);
				c.box(u,Math.max(low,high-overlap),v,u,high,v,leaf);
				if (rise<h/2 && seed%5==0 && low>9) {
					int tail=Math.max(2,low-2-seed%9);
					c.box(u,tail,v,u,low,v,shade);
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
