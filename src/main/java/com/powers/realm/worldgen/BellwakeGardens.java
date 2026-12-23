package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The ferry basin, the clockmakers' blossom orchards, and their burnt counterparts. */
final class BellwakeGardens {
	private BellwakeGardens() {}

	static Block floor(RealmLandscape land, int x, int z, int seed) {
		var p = land.p;
		int a = Math.abs(x), b = Math.abs(z);
		// Cut paving follows the alleys between houses instead of crossing through their interiors.
		if (land.realm == RealmAtlas.BETWEEN) {
			boolean pier = x < -34 && x > -105 && Math.abs(z+64) <= 3;
			boolean bay = x <= -43 && z < -10 && a < 126 && b < 126;
			boolean inlet = a >= 114 && a < 126 && z > -107 && z < 126;
			boolean river = a < 10 && z > 11 && z < 125;
			if (pier) return z % 3 == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS;
			if (bay || inlet || river) {
				int depth = 1 + Math.floorMod(x/9 + z/7, 3);
				land.put(x+BellwakeRoad.X,63-depth,z+BellwakeRoad.Z,
						seed%29==0 ? p.lamp() : seed%4==0 ? Blocks.TUFF : Blocks.DARK_PRISMARINE);
				land.fill(x+BellwakeRoad.X,z+BellwakeRoad.Z,64-depth,63,Blocks.WATER);
				return Blocks.WATER;
			}
			if (z>15 && Math.abs(Math.floorMod(a-8,19)-9)>6) return p.seam();
			if (x>44 && z < -20 && Math.abs(z+59) <= 2) return Blocks.POLISHED_TUFF;
			if (a>42 && z < -42 && a+b>170) return p.turf();
			return seed%23==0 ? p.seam() : seed%5==0 ? p.marble() : p.paving();
		}
		if (land.realm == RealmAtlas.DARK) {
			// Black glass exposes the buried lanterns of the first street plan.
			double vein = Math.abs(RealmLandscape.noise(x,z,14) + .09*RealmLandscape.noise(x,z,3));
			if (vein < .12 && a>7 && b>7) {
				land.put(x+BellwakeRoad.X,63,z+BellwakeRoad.Z,vein < .021 ? p.lamp() : Blocks.OBSIDIAN);
				return p.lens();
			}
			if (b % 28 < 3) return p.trim();
			return seed%17 == 0 ? p.cliff() : seed%8==0 ? p.seam() : p.paving();
		}
		if (Math.abs(a-38)<3 || Math.abs(b-38)<3 || Math.abs(a-116)<3 || Math.abs(z-80)<3) {
			return seed%7==0 ? Blocks.CUT_SANDSTONE : p.seam();
		}
		if (a>39 && b>39 || RealmLandscape.noise(x,z,13)>.36) return seed%8==0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
		return seed%12==0 ? Blocks.CALCITE : p.paving();
	}

	static void paint(RuinCanvas c, RealmAtlas realm) {
		if (realm == RealmAtlas.BETWEEN) {
			// The lamp oil washed ashore in a line of blue-green fire.
			for (int z=-115; z<=-14; z+=11) {
				int x = -121 + Math.floorMod(z,5);
				c.box(x,0,z,x+1,2,z+1,Blocks.STRIPPED_DARK_OAK_WOOD);
				c.put(x,3,z,c.p.lamp());
				c.put(x,4,z,c.p.cap());
			}
			tree(c,41,-29,16,3,realm);
			tree(c,58,-92,12,4,realm);
			tree(c,83,-109,18,6,realm);
			tree(c,101,-97,11,5,realm);
			tree(c,27,15,13,1,realm);
			tree(c,-35,18,16,2,realm);
			for (int z=19; z<116; z+=24) {
				c.box(-11,0,z-2,11,0,z+2,Blocks.STRIPPED_SPRUCE_WOOD);
				for (int x : new int[]{-10,-5,5,10}) {
					c.box(x,1,z-2,x,2,z-2,Blocks.DARK_OAK_WOOD);
					c.put(x,3,z-2,c.p.lamp());
				}
			}
		} else {
			boolean dawn = realm == RealmAtlas.LIGHT;
			int[][] trees = dawn ? new int[][]{{-43,-40},{-52,-55},{-58,-81},{-108,-18},{-111,30},{-74,41},
					{-80,74},{-42,86},{-69,117},{-100,93},{36,59},{43,93},{84,93},{92,32},{109,78},
					{107,-28},{50,-42},{76,-46},{73,-117},{112,-116},{83,-68},{-112,-108}}
					: new int[][]{{-114,-17},{-114,37},{-79,42},{-32,39},{26,39},{109,39},{116,-27},{90,-38},{64,-38},{-95,-38}};
			for (int[] xy : trees) {
				int seed = RealmLandscape.hash(xy[0],xy[1]);
				tree(c,xy[0],xy[1],10+seed%11,seed%8,realm);
			}
		}
	}

	private static void tree(RuinCanvas c, int x, int z, int h, int phase, RealmAtlas realm) {
		if (!c.near(x-15,z-15,x+15,z+15)) return;
		boolean dead = realm==RealmAtlas.DARK;
		Block bark = dead ? Blocks.BLACKSTONE : c.p.trunk();
		c.box(x-1,1,z,x+1,h/2,z+1,bark);
		c.line(x,1,z,x+2,h-2,z-1,bark);
		for (int i=0; i<6; i++) {
			double a = phase + i*2.4;
			int u = x+(int)Math.round(Math.cos(a)*(4+i%3));
			int v = z+(int)Math.round(Math.sin(a)*(4+i%3));
			int y = h-i;
			c.line(x+1,h/2,z,u,y,v,bark);
			c.line(x,3,z,u,0,v,bark);
			c.line(u,y,v,u+2,y+3,v-1,bark);
			if (dead) {
				if (i%2==1) {
					c.box(u, y-4,v,u,y-1,v,Blocks.IRON_CHAIN);
					c.put(u,y-5,v,Blocks.SOUL_LANTERN);
				}
				continue;
			}
			for (int r=-4;r<=4;r++) for (int s=-4;s<=4;s++) {
				int hash=RealmLandscape.hash(u+r,v+s);
				int q=17-r*r-s*s-hash%4;
				if (q<=0) continue;
				int depth=realm==RealmAtlas.BETWEEN && q<5 ? hash%7 : 0;
				c.box(u+r,y-depth,v+s,u+r,y+q/7,v+s,hash%7==0 ? c.p.flower() : c.p.crown());
				if (q<4 && hash%11==0) c.put(u+r,y-depth-1,v+s,c.p.lamp());
			}
		}
	}
}
