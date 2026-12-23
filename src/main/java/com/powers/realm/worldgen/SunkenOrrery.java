package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The Concord froze the city mid-collapse. From the south the hands, sun and processional way align. */
final class SunkenOrrery {
	private static final Block JADE = Blocks.DARK_PRISMARINE, PATINA = Blocks.PRISMARINE_BRICKS;
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ, RIB = Blocks.QUARTZ_PILLAR;
	private static final Block GOLD = Blocks.HONEYCOMB_BLOCK, OCHRE = Blocks.CUT_SANDSTONE;
	private static final Block CORAL = Blocks.DYED_TERRACOTTA.red(), INK = Blocks.DARK_OAK_WOOD;
	private static final Block LIGHT = Blocks.SEA_LANTERN, BLUE = Blocks.STAINED_GLASS.lightBlue();
	private static final Block MIST = Blocks.STAINED_GLASS.cyan(), SUN = Blocks.STAINED_GLASS.yellow();
	private static final Block CARVED = Blocks.CHISELED_QUARTZ_BLOCK;
	private final RuinCanvas c;

	private SunkenOrrery(RuinCanvas c) { this.c = c; }

	static void paint(RuinCanvas c) {
		SunkenOrrery city = new SunkenOrrery(c);
		if (c.near(-49, -126, 49, -42)) city.belfry();
		if (c.near(-37, -37, 37, 37)) city.planetarium();
		if (c.near(32, -47, 104, 37)) city.observatory();
		if (c.near(-110, -46, -29, 37)) city.kite();
		if (c.near(-37, 36, 37, 127)) city.promenade();
		// The western market follows the river bend. The east block faces the school.
		city.house(-57, 57, 13, 10, 8, 3);
		city.house(-96, 61, 16, 13, 6, 12);
		city.house(-77, 99, 12, 11, 11, 0);
		city.house(-110, 112, 9, 8, 7, 5);
		city.house(-52, 110, 8, 9, 6, 0);
		city.house(64, 76, 18, 12, 11, 8);
		city.house(103, 56, 12, 11, 9, 0);
		city.house(106, 104, 14, 12, 8, 11);
		city.house(56, 109, 12, 7, 6, 2);
		city.house(-86, -93, 17, 14, 10, 4);
		city.house(-109, -59, 10, 8, 6, 5);
		city.house(90, -97, 19, 13, 11, 9);
		city.house(65, -62, 10, 7, 7, 0);
		city.aqueduct(-1);
		city.aqueduct(1);
	}

	// Orders of dressed stone, fluting, chequered collar and a weathered capital.
	private void pier(int x, int z, int h, boolean intact) {
		if (!c.near(x-2, z-2, x+2, z+2)) return;
		c.box(x-2, 1, z-2, x+2, 1, z+2, JADE);
		c.box(x-1, 2, z-1, x+1, h, z+1, RIB);
		c.box(x-1, 2, z-1, x+1, 3, z+1, CARVED);
		for (int y = 5; y < h-2; y += 9) {
			c.box(x-1, y, z-1, x+1, y, z+1, OCHRE);
			c.put(x, y, z+1, LIGHT);
			c.put(x, y, z-1, GOLD);
		}
		if (intact) {
			c.box(x-2, h-1, z-2, x+2, h-1, z+2, GOLD);
			c.box(x-2, h, z-2, x+2, h, z+2, CARVED);
			c.put(x, h+1, z, LIGHT);
		} else {
			c.box(x-1, h+1, z, x, h+2, z+1, Blocks.CALCITE);
			c.put(x, h+3, z, Blocks.MOSS_BLOCK);
			c.box(x, h+8, z-2, x+1, h+9, z-1, CARVED);
			c.put(x, h+12, z-2, SUN);
		}
	}

	private void belfry() {
		for (int side : new int[]{-1,1}) {
			int x = side*29;
			for (int i = 0; i < 4; i++) {
				int z = -114+i*10;
				int h = side < 0 ? 98-i*13 : 106-i*4;
				pier(x, z, h, i == 0 || side > 0);
				if (i > 0) {
					c.box(x-1, 16, z-10, x+1, h-3, z, JADE);
					for (int y = 20; y < h-9; y += 14) {
						c.box(x-2, y, z-7, x+2, y+8, z-3, MIST);
						c.box(x-2, y-1, z-8, x+2, y-1, z-2, OCHRE);
						c.box(x-2, y, z-5, x+2, y+10, z-5, RIB);
					}
				}
			}
			// The outer buttresses catch the broken crown above the choir.
			for (int j = 0; j < 3; j++) {
				int z = -110+12*j;
				pier(43*side, z, 24+5*j, j != 1);
				for (int dz = -1; dz <= 1; dz++) {
					c.line(43*side, 24+j*5, z+dz, x, 54+j*5, z+dz, dz == 0 ? GOLD : IVORY);
					c.line(43*side, 21+j*5, z+dz, x, 31+j*5, z+dz, PATINA);
				}
			}
			// Unequal needle roofs, with pierced faces.
			for (int y = 0; y < 42; y++) {
				int r = 8-y/5;
				int base = side > 0 ? 102 : 91;
				for (int i = -r; i <= r; i++) {
					int offset = r-Math.abs(i);
					Block b = offset == 0 || i == 0 ? GOLD : y%9 == 1 ? PATINA : JADE;
					c.put(x+i, base+y, -107-offset, b);
					c.put(x+i, base+y, -107+offset, b);
				}
			}
			for (int z = -98; z <= -86; z += 12) {
				pier(13*side, z, 32, true);
				c.line(13*side, 28, z, 0, 39, z, IVORY);
				c.line(13*side, 29, z, 0, 40, z, GOLD);
			}
			for (int i = 0; i < 3; i++) pier(side*18, -64+9*i, i == 0 ? 32 : 19-i*6, i == 0);
		}
		c.box(-28, 37, -113, 28, 39, -83, JADE);
		c.box(-28, 40, -112, 28, 40, -84, OCHRE);
		for (int i = -24; i <= 24; i += 8) pier(i, -117, 43-Math.abs(i/2), i < 16);
		// Sunburst dial. A missing wedge has split off and hangs above its own shadow.
		for (int x = -29; x <= 29; x++) {
			if (!c.near(x-4, -84, x+4, -77)) continue;
			for (int dy = -29; dy <= 29; dy++) {
				int r = (int)Math.round(Math.hypot(x, dy));
				if (r > 29) continue;
				boolean torn = x < -8 && dy > 6 && dy+x < 14 && dy*2+x > 0;
				int u = torn ? x-4 : x;
				int y = 68+dy+(torn ? 7 : 0);
				int z = torn ? -80 : -83;
				int ray = (int)Math.round(120*Math.atan2(x, dy)/Math.TAU);
				Block b = r == 29 || r == 23 || r == 13 ? GOLD : r > 23 ? IVORY
						: r == 21 || r == 6 ? LIGHT : ray%5 == 0 ? MIST : JADE;
				c.box(u, y, z, u, y, z+1, b);
				if (r > 23 && r < 29 && ray%10 == 0) c.put(u, y, z+2, INK);
				if (r > 12 && r < 20 && ray%10 == 0) c.put(u, y, z+1, SUN);
			}
		}
		for (int i = -1; i <= 1; i++) {
			c.line(i, 68, -78, i+9, 85, -78, i == 0 ? LIGHT : GOLD);
			c.line(0, 68+i, -78, -14, 63+i, -78, i == 0 ? LIGHT : GOLD);
		}
		pearl(0,68,-77,3,CARVED);
		for (int x = -1; x <= 1; x++) c.line(x, 43, -76, x-6, 9, -73, x == 0 ? INK : GOLD);
		pearl(-6, 9, -73, 5, GOLD);
		pearl(-6, 9, -69, 2, LIGHT);
		wheel(11, 12, -71, 10);
		wheel(22, 6, -70, 5);
	}

	private void wheel(int x, int y, int z, int radius) {
		if (!c.near(x-radius-1, z-1, x+radius+1, z+1)) return;
		for (int a = -radius-1; a <= radius+1; a++) for (int b = -radius-1; b <= radius+1; b++) {
			int r = (int)Math.round(Math.hypot(a,b));
			if (r > radius+1) continue;
			if (r > radius && Math.cos(12*Math.atan2(a,b)) < 0) continue;
			if (r >= radius-1 || a == 0 || b == 0 || Math.abs(a) == Math.abs(b))
				c.box(x+a, y+b, z-1, x+a, y+b, z, r == radius ? GOLD : OCHRE);
		}
		pearl(x, y, z, 1, LIGHT);
	}

	private void pearl(int x, int y, int z, int radius, Block skin) {
		if (!c.near(x-radius, z-radius, x+radius, z+radius)) return;
		for (int i = -radius; i <= radius; i++) for (int j = -radius; j <= radius; j++) {
			int square = radius*radius-i*i-j*j;
			if (square < 0) continue;
			int h = (int)Math.sqrt(square);
			c.box(x+i, y-h, z+j, x+i, y+h, z+j, skin);
			if (i == 0 || j == 0) c.put(x+i, y+h, z+j, LIGHT);
		}
	}

	private void planetarium() {
		pearl(0, 40, 0, 8, SUN);
		pearl(0, 40, 0, 6, LIGHT);
		for (int orbit = 0; orbit < 3; orbit++) {
			int radius = 15+orbit*9;
			int pitch = orbit == 1 ? -18 : 11+orbit*5;
			for (int i = 0; i < 256; i++) {
				double a = Math.TAU*i/256;
				int x = (int)Math.round(radius*Math.cos(a));
				int z = (int)Math.round(radius*Math.sin(a));
				if (!c.near(x-3,z-3,x+3,z+3)) continue;
				int y = 40+(int)Math.round(pitch*Math.sin(a+orbit));
				if (i < 178 || i > 192 || orbit != 2) {
					c.put(x, y, z, i%8 == 0 ? LIGHT : GOLD);
					c.put(x, y-1, z, JADE);
				}
				// Five, seven, eleven. One satellite for each act remembered in the ledger.
				int count = orbit == 0 ? 5 : orbit == 1 ? 7 : 11;
				if (i != 0 && i*count/256 == (i-1)*count/256) continue;
				c.box(x, y+1, z, x, y+4, z, RIB);
				pearl(x,y+6,z, i == 0 ? 3 : 2, orbit == 0 ? BLUE : orbit == 1 ? CORAL : IVORY);
			}
		}
		for (int a : new int[]{-1,1}) for (int b : new int[]{-1,1}) {
			pier(a*19,b*19,20,true);
			c.line(a*19,21,b*19,a*7,34,b*7,IVORY);
			c.line(a*19,20,b*19,a*7,33,b*7,GOLD);
			c.line(a*19,1,b*19,a*9,1,b*9,Blocks.SMOOTH_QUARTZ_SLAB);
		}
	}

	private void observatory() {
		// Frost climbs from the equatorial gallery up the ribs. The northern slit admits the tube.
		for (int x = -30; x <= 30; x++) {
			if (!c.near(68+x,-30,68+x,30)) continue;
			for (int z = -30; z <= 30; z++) {
				int u = 68+x;
				if (!c.near(u,z,u,z)) continue;
				double d = Math.hypot(x,z);
				int r = (int)Math.round(d);
				int ray = (int)Math.round(Math.atan2(x,z)*128/Math.TAU);
				if (r == 17 || r == 18 || r == 25 || r == 30)
					c.put(u,0,z, ray%4 == 0 ? LIGHT : JADE);
				if (r == 28 || r == 29) {
					c.box(u,16,z,u,18,z, r == 28 ? PATINA : IVORY);
					c.put(u,19,z,GOLD);
					if (Math.min(Math.abs(x),Math.abs(z)) > 5) {
						c.box(u,1,z,u,2,z,CARVED);
						if (r == 28) c.box(u,3,z,u,15,z,ray%8 == 0 ? IVORY : BLUE);
						if (r == 29 && ray%4 != 0) c.box(u,15,z,u,15-Math.abs(ray%6),z,Blocks.PACKED_ICE);
					}
				}
				if (d > 28 || z < 0 && Math.abs(x) <= 8 || x > 8 && z > 11 && x+z < 32) continue;
				int y = 20+(int)Math.round(Math.sqrt(784-d*d));
				double inner = Math.max(0,d-1);
				int next = 20+(int)Math.round(Math.sqrt(784-inner*inner));
				c.box(u,y,z,u,next,z,ray%8 == 0 || r%8 == 0 ? IVORY : r == 27 ? MIST : BLUE);
				if (ray%8 == 0) c.put(u,next+1,z,r%8 == 0 ? LIGHT : GOLD);
			}
		}
		for (int i = 0; i < 16; i++) {
			double t = Math.TAU*(i+.5)/16;
			int x = 68+(int)Math.round(28*Math.sin(t)), z = (int)Math.round(28*Math.cos(t));
			pier(x,z,i == 2 ? 7 : 17,i != 2);
			if (Math.abs(z) > 15 && Math.abs(x-68) > 10) {
				int desk = z > 0 ? z-6 : z+6;
				c.box(x-2,1,desk,x+2,2,desk,Blocks.BOOKSHELF);
				c.put(x,3,desk,LIGHT);
				c.box(x-1,1,desk-2,x+1,1,desk-2,Blocks.DARK_OAK_PLANKS);
			}
		}
		// Massive brass refractor with a luminous sapphire lens and a narrow eyepiece.
		for (int side : new int[]{-1,1}) {
			int x = 68+side*8;
			for (int z : new int[]{-13,9}) {
				c.box(x-2,1,z-2,x+2,2,z+2,JADE);
				for (int j = -1; j <= 1; j++) c.line(x+j,2,z,x+j,21,-4,GOLD);
			}
			pearl(x,21,-4,3,JADE);
			c.line(x,21,-4,68,21,-4,GOLD);
		}
		for (int i = -12; i <= 33; i++) {
			int z = -4-i;
			int r = i < -6 ? 2 : i < 11 ? 4 : i < 25 ? 5 : 6;
			boolean band = i == -6 || i == 0 || i == 11 || i == 25 || i == 32;
			if (band) r++;
			for (int x = -r; x <= r; x++) {
				int h = (int)Math.sqrt(r*r-x*x);
				int y = 21+(int)Math.round(i*.7);
				c.box(68+x,y-h,z,68+x,y+h,z, i == 33 ? MIST : band ? GOLD : Math.abs(x) == r ? OCHRE : JADE);
				c.put(68+x,y+h,z,band ? LIGHT : OCHRE);
			}
		}
		pearl(68,44,-38,3,BLUE);
		// Frozen notebooks, composing desk, a displaced chair.
		c.box(74,1,-8,80,2,-5,Blocks.PACKED_ICE);
		c.box(74,3,-8,80,3,-6,Blocks.DARK_OAK_PLANKS);
		c.box(77,4,-7,79,4,-6,Blocks.SMOOTH_QUARTZ_SLAB);
		c.box(76,1,-4,77,2,-4,INK);
		c.put(75,4,-7,LIGHT);
	}

	private void kite() {
		// A patched silk diamond rides the updraft above its own unfinished copy.
		for (int y = -24; y <= 18; y++) {
			int width = (int)Math.round(18*(1-Math.abs(y)/(y < 0 ? 24.0 : 18.0)));
			for (int x = -width; x <= width; x++) {
				int u = -68+x+y/5, z = -12-Math.abs(x)/4+y/4;
				int border = width-Math.abs(x);
				Block silk = x*y > 0 ? Blocks.WOOL.red() : Blocks.WOOL.orange();
				if (border == 2 || border == 3) silk = IVORY;
				if (x == 0 || y == 0 || border == 0) silk = INK;
				if (Math.abs(x)+Math.abs(y) < 7) silk = Math.abs(x*y) < 3 ? LIGHT : GOLD;
				if (x < -7 && y < -3 && y > -9 && border < 5) continue;
				c.put(u,60+y,z,silk);
			}
		}
		c.line(-68,60,-12,-62,23,-4,IVORY);
		c.line(-62,23,-4,-74,2,-6,IVORY);
		int x = -72, z = -18;
		for (int i = 1; i <= 32; i++) {
			int nx = -72-(int)Math.round(i*.76+Math.sin(i*.32)*5);
			int nz = -18+i;
			c.line(x,37-i,z,nx,36-i,nz,GOLD);
			if (i%6 == 0) {
				c.line(nx-3,37-i,nz,nx+3,35-i,nz,Blocks.WOOL.red());
				c.line(nx-3,35-i,nz,nx+3,37-i,nz,Blocks.WOOL.orange());
			}
			x = nx;
			z = nz;
		}
		for (int i = 0; i < 5; i++) {
			int px = -98+i*14;
			pier(px,-28, i == 2 ? 5 : 18+i*2,i == 0 || i == 4);
			pier(px,23,i == 1 ? 12 : 20-i*2,i < 3);
			if (i > 0 && i != 2) c.line(px-14,20+(i-1)*2,-28,px,20+i*2,-28,INK);
			for (int j = 0; j < 8-i; j++) {
				c.box(px-5,1,17+j,px-5,4,17+j,INK);
				c.put(px-4,4,17+j,j%2 == 0 ? Blocks.WOOL.yellow() : Blocks.WOOL.red());
			}
		}
		for (int px : new int[]{-80,-57}) c.box(px-1,1,-10,px+1,17,-8,INK);
		c.box(-80,2,-10,-57,3,-8,OCHRE);
		c.line(-80,16,-9,-68,14,-9,INK);
		c.line(-65,10,-9,-57,16,-9,INK);
		for (int px = -78; px <= -59; px++) {
			int v = Math.abs(px+69);
			c.box(px,4,-9,px,Math.max(5,13-v/2),-9, v%4 == 0 ? Blocks.WOOL.orange() : Blocks.WOOL.white());
			if ((px&1) == 0) c.box(px,4,-8,px,Math.max(5,9-v/2),-8,CORAL);
		}
		wheel(-85,8,-6,6);
		for (int i = 0; i < 3; i++) {
			int px = -76+i*7;
			c.box(px-1,1,7,px+1,1,9,INK);
			c.box(px-1,2,7,px+1,5,9,i == 0 ? CORAL : i == 1 ? GOLD : IVORY);
			c.box(px-1,6,7,px+1,6,9,INK);
			c.put(px,7,8,OCHRE);
		}
	}

	private void promenade() {
		for (int side : new int[]{-1,1}) {
			int x = 21*side;
			for (int i = 0; i <= 5; i++) {
				int z = 41+i*16;
				boolean whole = i != (side < 0 ? 3 : 1);
				int h = i == 5 ? 39 : i == 0 ? 27 : whole ? 19 : 8;
				pier(x,z,h,whole);
				if (whole) {
					for (int j = 0; j < 11; j++) {
						int r = (10-j)/4;
						c.box(x-r,h+j+1,z-r,x+r,h+j+1,z+r,j == 10 ? LIGHT : j%4 == 0 ? GOLD : JADE);
					}
				}
				if (i == 5) continue;
				for (int n = 2; n < 15; n++) {
					int a = Math.abs(8-n);
					int y = 17-(a*a)/6;
					if (whole || n > 10) {
						c.box(x-1,y,z+n,x+1,18,z+n,IVORY);
						c.put(x,19,z+n,GOLD);
					}
					if (n < 7 || n > 10) {
						c.box(side*7,1,z+n,side*14,1,z+n,MIST);
						c.put(side*7,1,z+n,CARVED);
						c.put(side*14,1,z+n,CARVED);
					}
				}
				c.box(side*8,1,z+4,side*13,1,z+4,LIGHT);
			}
			for (int i = 0; i <= 21; i++) {
				int y = 39-(i*i)/26;
				c.box(i*side,y,120,i*side,y+2,122,i%7 == 0 ? GOLD : IVORY);
				c.put(i*side,y+3,121,PATINA);
			}
		}
		pearl(0,39,121,3,LIGHT);
	}

	private void aqueduct(int side) {
		int x = 123*side;
		if (!c.near(x-3,-124,x+3,117)) return;
		for (int i = 0; i < 15; i++) {
			int z = -121+16*i;
			if (!c.near(x-3,z-3,x+3,z+16)) continue;
			boolean gap = i == 5 || side > 0 && i == 10;
			pier(x,z,gap ? 9 : 25,!gap);
			if (i == 14) continue;
			for (int j = 1; j <= 15; j++) {
				if (gap && j < 9) continue;
				int a = Math.abs(j-8);
				c.box(x-1,22-a*a/6,z+j,x+1,24,z+j,OCHRE);
				c.box(x-2,25,z+j,x+2,25,z+j,CARVED);
				c.box(x-1,26,z+j,x+1,26,z+j,BLUE);
				c.put(x-2,26,z+j,JADE);
				c.put(x+2,26,z+j,JADE);
			}
		}
	}

	private void house(int x, int z, int w, int d, int h, int ruin) {
		if (!c.near(x-w-3,z-d-3,x+w+3,z+d+5)) return;
		int front = z+d;
		Block tile = x > 0 ? PATINA : CORAL;
		c.box(x-w,0,z-d,x+w,0,front,Blocks.DARK_OAK_PLANKS);
		for (int u = -w; u <= w; u++) {
			int cut = Math.max(0,ruin+u-w);
			int ridge = h+1+(w-Math.abs(u))/2;
			for (int j : new int[]{-1,1}) {
				int v = z+j*d;
				boolean door = Math.abs(u) <= 1 && j == 1;
				int height = j == 1 ? ridge : Math.max(2,ridge-cut*2);
				if (door && height <= 4) continue;
				c.box(x+u,door ? 5 : 1,v,x+u,height,v, u%5 == 0 ? INK : IVORY);
				if (!door && height > 5 && u%5 != 0) {
					c.box(x+u,3,v,x+u,5,v,BLUE);
					c.put(x+u,2,v+j,Blocks.SMOOTH_SANDSTONE_SLAB);
				}
				if (height >= h) c.put(x+u,h,v,INK);
				if (height > h+2 && Math.abs(u) < 3) c.put(x+u,h+2,v,SUN);
			}
			int start = z-d-2+cut*2;
			if (start <= front+2) {
				c.box(x+u,ridge,start,x+u,ridge,front+2,(u+1)%6 == 0 ? JADE : tile);
				c.put(x+u,ridge,front+2,u%3 == 0 ? OCHRE : INK);
			}
		}
		for (int side : new int[]{-1,1}) {
			int u = x+side*w;
			for (int i = -d; i <= d; i++) {
				int top = side == 1 ? Math.max(1,h-Math.max(0,ruin-3-i)) : h;
				c.box(u,1,z+i,u,top,z+i,i%4 == 0 ? INK : OCHRE);
				if (i%4 != 0 && top >= 5) c.box(u,3,z+i,u,5,z+i,MIST);
			}
			c.box(x+side*3,1,front+3,x+side*3,5,front+3,INK);
			c.put(x+side*2,4,front+1,LIGHT);
			c.box(x+side*4,1,front+1,x+side*7,1,front+1,JADE);
			c.box(x+side*4,2,front+1,x+side*7,2,front+1,c.p.flower());
		}
		c.box(x-4,6,front+1,x+4,6,front+4,tile);
		c.box(x-3,7,front+1,x+3,7,front+2,JADE);
		c.box(x-w+1,1,z-d+1,x-3,4,z-d+1,Blocks.BOOKSHELF);
		c.box(x-w+2,1,z-2,x-w+3,1,z+2,INK);
		c.box(x-w+4,1,z-2,x-w+5,2,z+2,OCHRE);
		c.put(x-w+5,3,z,LIGHT);
		c.box(x+2,1,z+2,x+5,1,z+3,Blocks.WOOL.white());
		c.box(x+1,1,z+2,x+1,2,z+3,INK);
		c.box(x-2,0,z-3,x+2,0,z+4,tile);
		for (int i = -2; i <= 2; i++) c.put(x+i,0,z+Math.abs(i),GOLD);
		c.box(x-w+2,1,z+3,x-w+3,h+5,z+4,Blocks.TUFF_BRICKS);
		c.box(x-w+1,h+5,z+2,x-w+4,h+5,z+5,CARVED);
		for (int i = 0; i < ruin; i++) {
			int dx = x+w-i, dz = z-d+2+i%5;
			c.box(dx,1,dz,dx+1,1+i%3,dz+1,i%2 == 0 ? Blocks.MOSS_BLOCK : tile);
			if (i%3 == 0) c.put(dx,h+i+3,dz,CARVED);
		}
	}
}
