package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Red. The bell tower rises behind a steep-roofed muster hall. Stairways on both flanks reach the battlements. */
final class BladeKeep extends CastleStone {
	private static final Block ROOF = Blocks.DYED_TERRACOTTA.red();
	private static final Block RED = Blocks.RED_NETHER_BRICKS;

	BladeKeep(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(34,-52,16,Blocks.POLISHED_ANDESITE);
		for (int s : SIDES) {
			garden(74*s,-23,9,15,Blocks.OAK_LEAVES);
			garden(77*s,9,7,12,Blocks.FLOWERING_AZALEA_LEAVES);
			garden(50*s,23,5,10,Blocks.OAK_LEAVES);
			garden(48*s,-32,6,12,Blocks.OAK_LEAVES);
			garden(39*s,-62,7,12,Blocks.OAK_LEAVES);
		}
		for (int s : SIDES) {
			fort(s*62, -55, s<0 ? 67 : 59);
			fort(s*62, 50, 36);
			fort(s*33, 19, 46);
			for (int z = -48; z <= 12; z += 12) {
				post(23*s, z, 0, 28, STONE);
				arch(23*s, 18, z+6, 6, true, RED);
				if (z < 12) {
					c.box(33*s, 1, z, 34*s, 30, z+12, PALE);
					c.box(33*s, 6, z+3, 34*s, 22, z+9, c.glass);
					c.box(33*s, 4, z+6, 35*s, 26, z+6, c.trim);
					c.box(33*s, 15, z+2, 35*s, 16, z+10, c.base);
					c.line(46*s, 1, z, 35*s, 24, z, RED);
					c.line(47*s, 1, z, 35*s, 26, z, c.trim);
					bench(18*s, z+6, s < 0 ? Blocks.FLETCHING_TABLE : Blocks.CRAFTING_TABLE);
				}
			}
			c.box(12*s, 1, 16, 32*s, 30, 19, STONE);
			c.box(12*s, 22, 19, 32*s, 24, 20, c.trim);
			post(12*s, 21, 0, 14, RED);
			banner(19*s, 20);
			wallWalk(s);
		}
		c.box(-33, 1, -53, 33, 30, -50, STONE);
		for (int x = -30; x <= 30; x += 10) {
			c.box(x-3, 5, -53, x+3, 25, -50, c.glass);
			post(x, -49, 0, 30, RED);
		}
		arch(0, 12, 21, 12, false, PALE);
		arch(0, 12, 18, 12, false, RED);
		c.box(-13, 25, 16, 13, 30, 19, STONE);
		// The trusses criss-cross beneath a gabled roof with a separate copper ridge.
		for (int x = -37; x <= 37; x++) {
			int d = Math.abs(x), y = 62 - d;
			c.box(x, y, -55, x, y+1, 23, d % 9 == 0 ? RED : ROOF);
			if (y >= 30) {
				c.box(x, 30, -52, x, y, -51, PALE);
				c.box(x, 30, 17, x, y, 18, d % 6 == 0 ? OAK : PALE);
			}
			c.box(x, y-1, 23, x, y+1, 23, OAK);
			for (int z = -48; z <= 12; z += 12) {
				c.box(x, y-2, z, x, y+2, z, OAK);
				if (d <= 23) c.box(x, 28, z, x, 29, z, c.timber);
			}
		}
		for (int z = -36; z <= 12; z += 24) chandelier(0, 28, z, 11);
		roseWindow();
		belfry();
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
		c.box(x-3, 1, -41, x+3, 10, 37, STONE);
		c.box(x-4, 10, -41, x+4, 10, 37, Blocks.COBBLESTONE);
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
		for (int dx=-15; dx<=15; dx++) {
			if (!c.near(x+dx,z-15,x+dx,z+15)) continue;
			for (int dz=-15; dz<=15; dz++) {
				int u=x+dx, v=z+dz, r=(int)Math.round(Math.hypot(dx,dz));
				if (r<11 || r>15 || !c.near(u,v,u,v)) continue;
				int seed = RealmLandscape.hash(u,v);
				if (r<=13) c.box(u,1,v,u,h,v,seed%7==0 ? Blocks.SMOOTH_QUARTZ : PALE);
				int skirt = 4 + (15-r)*2 + seed%3;
				c.box(u,1,v,u,skirt,v,seed%6==0 ? Blocks.MOSSY_STONE_BRICKS : STONE);
				c.put(u,skirt+1,v,Blocks.COBBLESTONE);
				if (r<=13) {
					for (int j=skirt+3+seed%5; j<h-5; j+=5+seed%4) {
						c.put(u,j,v,(j+seed)%5==0 ? Blocks.CRACKED_STONE_BRICKS : STONE);
					}
				}
				c.box(u,h-3,v,u,h,v,STONE);
			}
		}
		for (int y=16; y<h-5; y+=12) {
			course(x,y,z,11,14,STONE);
			course(x,y+1,z,11,13,OAK);
			for (int s : SIDES) for (int t : SIDES) {
				// Deep diagonal recesses catch the sun on either side of the entrance.
				c.box(x+s*8,y+3,z+t*8,x+s*9,Math.min(h-3,y+9),z+t*9,c.glass);
				c.box(x+s*8,y+3,z+t*8,x+s*8,Math.min(h-3,y+7),z+t*8,c.lamp);
				c.box(x+s*8,y+2,z+t*8,x+s*10,y+2,z+t*10,Blocks.SMOOTH_QUARTZ);
			}
		}
		course(x,h,z,0,15,STONE);
		course(x,h+1,z,14,15,PALE);
		for (int i = 0; i < 16; i++) {
			int u = x + (int)Math.round(14*Math.sin(i*Math.PI/8));
			int v = z + (int)Math.round(14*Math.cos(i*Math.PI/8));
			c.box(u-1, h+2, v-1, u+1, h+4, v+1, STONE);
			if (i % 4 == 0) c.put(u, h+5, v, Blocks.LANTERN);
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
		if (z==50) pennon(x,h+1,z,Blocks.WOOL.red());
		else {
			int rise = z<0 ? 34 : 28;
			spire(x,h+1,z,13,rise,ROOF);
			pennon(x,h+rise+1,z,Blocks.WOOL.red());
		}
	}

	private void banner(int x, int z) {
		for (int i = -3; i <= 3; i++) {
			c.box(x+i, 6+Math.abs(i), z, x+i, 26, z, Math.abs(i)==3 ? c.trim : Blocks.WOOL.red());
			c.put(x+i, 17-Math.abs(i), z, c.trim);
			c.put(x+i, 11+Math.abs(i), z, c.trim);
		}
	}

	private void belfry() {
		if (!c.near(-19,-77,19,-43)) return;
		for (int s : SIDES) {
			c.box(-13,1,-60+13*s,13,83,-60+14*s,PALE);
			c.box(13*s,1,-74,14*s,83,-46,PALE);
			for (int h=14; h<=80; h+=16) {
				lancet(0,h,-60+13*s,false,3,12,c.glass,STONE);
				lancet(13*s,h,-60,true,3,12,c.glass,STONE);
			}
			for (int t : SIDES) {
				int x=13*s, z=-60+13*t;
				c.box(x-2,1,z-2,x+2,88,z+2,STONE);
				spire(x,88,z,4,14,ROOF);
			}
		}
		c.box(-4,1,-54,4,10,-45,Blocks.AIR);
		arch(0,8,-46,5,false,STONE);
		for (int s : SIDES) {
			c.box(10*s,1,-69,11*s,6,-51,Blocks.BOOKSHELF);
			bench(s*7,-60,Blocks.CARTOGRAPHY_TABLE);
		}
		chandelier(0,82,-60,65);
		battlements(0,83,-60,15,PALE);
		for (int x=-10;x<=10;x+=5) for (int s : SIDES) {
			c.box(x-1,84,-60+s*10,x+1,95,-60+s*10,OAK);
			c.box(s*10,84,-60+x-1,s*10,95,-60+x+1,OAK);
		}
		c.box(-11,95,-71,11,96,-49,OAK);
		c.box(-3,87,-63,3,91,-57,c.trim);
		c.box(-4,86,-64,4,87,-56,Blocks.RAW_GOLD_BLOCK);
		c.box(0,91,-60,0,95,-60,Blocks.IRON_CHAIN);
		spire(0,97,-60,16,26,ROOF);
		pennon(0,123,-60,Blocks.WOOL.red());
	}
}
