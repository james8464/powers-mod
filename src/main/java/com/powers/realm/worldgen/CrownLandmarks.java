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
		PalaceGrounds.lay(c);
		seat.build();
		CastleRoof.fit(c);
		CrownSculpture.fit(c);
		new PalaceRoofs(c).build();
		CrownForecourts.paint(c);
		new PalaceThresholds(c).build();
		new PalaceGatecraft(c).build();
		CrownWing.fit(c);
		if (c.index==2) SunspireGuardians.paint(c);
		RoyalDais.paint(c);
	}

	abstract void build();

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

	/** Tie adjacent slices of a sloping beam together across the face, including steep pitches. */
	void brace(int x,int y,int z,int u,int v,int w,Block timber) {
		int steps=Math.max(1,Math.max(Math.abs(x-u),Math.abs(z-w)));
		int previous=y;
		for (int i=0;i<=steps;i++) {
			double t=(double)i/steps;
			int a=x+(int)Math.round((u-x)*t), b=y+(int)Math.round((v-y)*t), d=z+(int)Math.round((w-z)*t);
			c.box(a,previous,d,a,b,d,timber);
			previous=b;
		}
	}

	void post(int x, int z, int floor, int h, Block stone) {
		if (!c.near(x-2, z-2, x+2, z+2)) return;
		c.box(x-1, floor+1, z-1, x+1, floor+h, z+1, stone);
		for (int i : SIDES) {
			c.box(x+i, floor+2, z, x+i, floor+h-1, z, c.trim);
			c.box(x, floor+2, z+i, x, floor+h-1, z+i, c.trim);
		}
		for (int y : new int[] {floor+1, floor+h}) c.box(x-2, y, z-2, x+2, y, z+2, c.base);
		for (int y = floor + 4; y <= floor + h - 2; y += 17) {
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

	void chandelier(int x,int ceiling,int z,int drop) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		int y=ceiling-drop;
		c.box(x,y,z,x,ceiling,z,Blocks.IRON_CHAIN);
		c.put(x,y,z,c.base);
		c.put(x,y-1,z,c.lamp);
		switch (c.index) {
			case 4 -> {
				// A school of hanging glass drops, at different heights on the two sides.
				for (int i=-3;i<=3;i++) {
					int bend=i<0 ? -1 : i==0 ? 0 : 1;
					int h=y+1+Math.abs(i)/2;
					c.box(x+i,h,z-1,x+i,h,z+1,Blocks.DARK_PRISMARINE_SLAB);
					if (i==0) continue;
					int low=y-(i+5)%3;
					c.box(x+i,low+1,z+bend,x+i,h-1,z+bend,Blocks.IRON_CHAIN);
					c.put(x+i,low,z+bend,Blocks.SEA_LANTERN);
					c.put(x+i,low-1,z+bend,c.glass);
				}
				c.put(x,y-2,z,Blocks.PRISMARINE_BRICK_SLAB);
			}
			case 5 -> {
				// A suspended brass armillary with two intersecting bands.
				for (int i=-3;i<=3;i++) {
					int span=Math.abs(i)==3 ? 1 : Math.abs(i)==2 ? 2 : 3;
					for (int s : SIDES) {
						int shoulder=Math.min(3,span+1);
						c.box(x+i,y+span*s,z,x+i,y+shoulder*s,z,Blocks.CUT_COPPER.waxed().exposed());
						c.box(x+i,y+i/2,z+span*s,x+i,y,z+shoulder*s,Blocks.POLISHED_DEEPSLATE_SLAB);
						if(Math.abs(i)==3) c.box(x+i,y-1,z,x+i,y+1,z,Blocks.CUT_COPPER.waxed().exposed());
					}
				}
				c.box(x,y-2,z,x,y+2,z,Blocks.IRON_CHAIN);
				c.put(x,y,z,Blocks.SEA_LANTERN);
				for (int s:SIDES) c.put(x,y,z+3*s,Blocks.SEA_LANTERN);
			}
			case 6 -> {
				// Pairs of paper lights hang off alternating branches in the library.
				c.box(x-3,y,z,x+3,y,z,Blocks.DARK_OAK_SLAB);
				for (int s:SIDES) {
					int u=x+3*s;
					c.box(u,y,z-1,u,y,z+1,Blocks.STRIPPED_DARK_OAK_WOOD);
					c.put(u,y+1,z,Blocks.CHERRY_LEAVES);
					for (int b:SIDES) {
						int low=y-(s==b ? 2 : 4);
						c.box(u,low+1,z+b,u,y-1,z+b,Blocks.IRON_CHAIN);
						c.put(u,low,z+b,Blocks.PEARLESCENT_FROGLIGHT);
						c.put(u,low-1,z+b,Blocks.CHERRY_SLAB);
					}
				}
			}
			default -> {
				Block metal=c.index==0 ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB :
						c.index==1 ? Blocks.RED_SANDSTONE_SLAB : Blocks.SANDSTONE_SLAB;
				c.box(x-3,y,z,x+3,y,z,metal);
				c.box(x,y,z-3,x,y,z+3,metal);
				course(x,y,z,2,3,metal);
				int pin=y+Math.min(4,drop);
				c.box(x-2,pin,z,x+2,pin,z,metal);
				c.box(x,pin,z-2,x,pin,z+2,metal);
				for (int s:SIDES) {
					c.put(x+s*3,y,z,c.base);
					c.put(x,y,z+s*3,c.base);
					c.put(x+s*3,y+1,z,Blocks.LANTERN);
					c.put(x,y+1,z+s*3,Blocks.LANTERN);
					if(pin>y+1) {
						c.box(x+2*s,y+1,z,x+2*s,pin-1,z,Blocks.IRON_CHAIN);
						c.box(x,y+1,z+2*s,x,pin-1,z+2*s,Blocks.IRON_CHAIN);
					}
				}
			}
		}
	}
}
