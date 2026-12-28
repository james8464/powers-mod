package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;

/** Red. The bell tower rises behind a steep-roofed muster hall. Stairways on both flanks reach the battlements. */
final class BladeKeep extends CastleStone {
	static final Block ROOF = Blocks.DYED_TERRACOTTA.red();
	private static final Block RED = Blocks.RED_NETHER_BRICKS;

	private final KeepGallery galleries;

	BladeKeep(KingdomCanvas c) {
		super(c);
		galleries = new KeepGallery(c);
	}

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
			watchRoom(s*33,19);
			for (int z = -48; z <= 12; z += 12) {
				post(23*s, z, 0, 28, STONE);
				arch(23*s, 18, z+6, 6, true, RED);
				if (z < 12) {
					c.box(33*s, 1, z, 34*s, 30, z+12, PALE);
					c.box(33*s,6,z+3,33*s,22,z+9,Blocks.AIR);
					HallGlass.blade(c,34*s,z+6);
					c.box(33*s,5,z+2,35*s,5,z+10,c.base);
					c.box(33*s,15,z+2,35*s,16,z+10,c.base);
					c.box(33*s,23,z+3,35*s,23,z+9,RED);
					for (int t:SIDES) {
						int jamb=z+6+4*t;
						c.box(33*s,6,jamb,35*s,22,jamb,Blocks.POLISHED_ANDESITE);
						c.box(33*s,21,jamb,33*s,22,jamb-t,RED);
						c.put(33*s,16,jamb,Blocks.CHISELED_STONE_BRICKS);
					}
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
		for (int s : SIDES) {
			musterGallery(s);
			gatehouse(s);
			drawbridge(s);
		}
		for (int z=-48; z<=12; z+=12) truss(z);
		roseWindow();
		galleries.build();
	}

	// The trusses tie into the two lines of piers. A pair of short hammer beams
	// leaves the centre open for the bells and gives the pitched roof a visible load path.
	private void truss(int z) {
		if (!c.near(-33,z-2,33,z+2)) return;
		for (int s : SIDES) {
			for (int i=0; i<=13; i++) {
				int x=(23-i)*s, y=19+(i*i)/19;
				c.box(x,y,z-1,x,y+2,z+1,OAK);
				c.put(x,y+1,z+2,RED);
				c.put(x,y+1,z-2,RED);
				c.box(x,36+i,z-1,x,38+i,z+1,OAK);
			}
			c.box(23*s,27,z-1,12*s,28,z+1,OAK);
			c.box(13*s,26,z-1,15*s,46,z+1,OAK);
			c.box(14*s,30,z-2,14*s,44,z+2,RED);
			for (int y : new int[]{28,36,43}) c.box(12*s,y,z-2,16*s,y,z+2,STONE);
			for (int t : SIDES) {
				c.put(14*s,36,z+2*t,c.trim);
				c.line(13*s,31,z+t,0,45,z+t,OAK);
				c.line(13*s,30,z+t,0,44,z+t,c.timber);
			}
			if (z%24==0) {
				// The ensigns descend from the tie beam and can be read from either side.
				for (int dx=-2;dx<=2;dx++) {
					int x=(15+dx)*s;
					int hem=11-Math.abs(dx);
					c.box(x,hem,z,x,25,z,Math.abs(dx)==2 ? RED : Blocks.WOOL.red());
					c.put(x,hem,z,c.trim);
					c.put(x,19-Math.abs(dx),z,c.trim);
					c.put(x,15+Math.abs(dx),z,c.trim);
				}
				c.box(12*s,25,z,18*s,25,z,OAK);
				c.put(12*s,25,z,c.lamp);
			}
		}
		c.box(0,39,z,0,61,z,OAK);
		c.box(-9,42,z,9,43,z,OAK);
		c.box(-1,41,z-1,1,44,z+1,RED);
	}

	private void musterGallery(int s) {
		if (!c.near(s*30-10,-49,s*30+10,15)) return;
		c.box(24*s,12,-47,32*s,13,14,c.timber);
		c.box(24*s,14,-47,24*s,14,14,RED);
		c.box(24*s,15,-47,24*s,15,14,Blocks.DARK_OAK_SLAB);
		c.box(31*s,2,-47,32*s,4,14,STONE);
		for (int z=-48;z<=12;z+=12) {
			c.box(31*s,1,z-1,32*s,30,z+1,STONE);
			c.box(30*s,1,z,30*s,27,z,RED);
			c.line(31*s,9,z,25*s,12,z,OAK);
			c.line(31*s,8,z,25*s,11,z,OAK);
			c.box(24*s,10,z,33*s,12,z,OAK);
			c.box(24*s,26,z,32*s,27,z,OAK);
			c.box(31*s,3,z,31*s,30,z,OAK);
			c.box(23*s,18,z,23*s,22,z,OAK);
			if (z==12) break;
			int mid=z+6;
			// The raised walkway crosses the lower lights. Stone arches frame the upper row.
			arch(32*s,19,mid,5,true,STONE);
			c.box(32*s,12,mid,32*s,15,mid,c.wall);
			c.box(32*s,16,mid-3,32*s,16,mid+3,OAK);
			c.box(25*s,14,mid-2,25*s,14,mid+2,c.timber);
			c.put(25*s,15,mid,c.lamp);
			c.box(26*s,23,mid,26*s,28,mid,Blocks.IRON_CHAIN);
			c.box(26*s,28,mid,32*s,28,mid,OAK);
			c.box(25*s,22,mid-1,27*s,22,mid+1,RED);
			c.put(26*s,21,mid,c.lamp);
			if (mid>-10) continue;
			c.box(32*s,1,mid-3,32*s,4,mid+3,c.timber);
			for (int i=-2;i<=2;i+=2) {
				c.box(31*s,1,mid+i,31*s,3,mid+i,Blocks.DARK_OAK_FENCE);
				c.put(31*s,4,mid+i,s<0 ? Blocks.IRON_BLOCK : Blocks.POLISHED_ANDESITE);
			}
			c.put(30*s,1,mid,s<0 ? Blocks.SMITHING_TABLE : Blocks.FLETCHING_TABLE);
		}
		c.box(26*s,1,-2,29*s,16,11,Blocks.AIR);
		for (int i=1;i<=13;i++) {
			int z=12-i;
			for (int dx=26;dx<=29;dx++) c.stair(dx*s,i,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			if (i>1) c.box(26*s,i-1,z,29*s,i-1,z,c.timber);
			c.box(25*s,1,z,25*s,i+1,z,OAK);
			if (i%4==1) c.put(25*s,i+2,z,Blocks.LANTERN);
		}
		c.box(26*s,13,-3,29*s,13,-2,c.timber);
	}

	private void gatehouse(int s) {
		if (!c.near(-26,16,26,26)) return;
		c.box(1*s,29,19,22*s,30,23,STONE);
		c.box(1*s,31,23,21*s,31,23,RED);
		c.box(1*s,32,23,21*s,32,23,Blocks.STONE_BRICK_SLAB);
		for (int x=2;x<=20;x+=4) {
			c.box(x*s,27,19,x*s,28,22,OAK);
			c.box(x*s,26,19,x*s,26,21,OAK);
			c.box(x*s,31,23,(x+1)*s,33,23,STONE);
			c.put(x*s,34,23,Blocks.LANTERN);
		}
		// Lifted portcullis set behind the outer arch. Its teeth clear riders and mounts.
		for (int u=0;u<11;u++) {
			int top=12+chord(12,u);
			if (u%2==0) {
				c.box(u*s,13,19,u*s,top,19,OAK);
				c.put(u*s,12,19,Blocks.IRON_BARS);
			}
			c.put(u*s,15,19,Blocks.POLISHED_BLACKSTONE_BRICKS);
			c.put(u*s,18,19,OAK);
		}
		c.box(13*s,1,21,16*s,4,24,STONE);
		c.box(14*s,5,22,15*s,24,23,RED);
		c.box(13*s,11,21,16*s,12,24,OAK);
		c.box(13*s,13,21,16*s,13,24,c.lamp);
		c.box(13*s,14,21,16*s,14,24,RED);
		for (int i=0;i<12;i++) {
			int x=(15+i)*s, y=44-i;
			c.box(x,31,19,x,y,19,i%4==0 ? OAK : c.wall);
			c.box(x,y,20,x,y+1,21,RED);
			if (i%4==0) c.put(x,y,22,c.trim);
		}
	}

	// The red and gold leadwork surrounds an eight-pointed star over the main gate.
	private void roseWindow() {
		if (!c.near(-11,16,11,21)) return;
		for (int x = -11; x <= 11; x++) {
			for (int y = -11; y <= 11; y++) {
				int r = (int)Math.round(Math.hypot(x,y));
				if (r > 11) continue;
				boolean spoke = x==0 || y==0 || Math.abs(x)==Math.abs(y);
				Block edge = r==11 ? c.base : r==10 || r==4 ? Blocks.CUT_SANDSTONE : spoke ? OAK :
						r<5 ? Blocks.STAINED_GLASS.orange() : c.glass;
				if (r==7 && !spoke) c.put(x,43+y,16,c.lamp);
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
		// A vaulted postern beneath the walk joins the north tower doorway.
		// Keep the arrow ports on the outer face intact.
		c.box(x-1,1,-41,x+1,5,-36,Blocks.AIR);
		c.box(58*s,1,-38,x,5,-36,Blocks.AIR);
		c.box(58*s,0,-38,x,0,-36,Blocks.POLISHED_ANDESITE);
		c.box(x-1,0,-42,x+1,0,-36,Blocks.POLISHED_ANDESITE);
		arch(59*s,4,-37,2,true,RED);
		c.put(58*s,7,-37,c.lamp);
		c.put(x,6,-37,c.lamp);
		c.box(x+4*s, 11, -41, x+4*s, 12, 37, RED);
		for (int z = -40; z <= 36; z += 4) c.box(x+4*s, 13, z, x+4*s, 14, z+1, c.base);
		for (int i = 1; i <= 10; i++) {
			int u = (48+i)*s;
			if (i > 1) c.box(u, 1, -3, u, i-1, 3, c.base);
			for (int z = -3; z <= 3; z++) c.stair(u, i, z, Blocks.DEEPSLATE_BRICK_STAIRS,
					s > 0 ? Direction.EAST : Direction.WEST);
		}
		galleries.postern(s);
	}

	private void fort(int x, int z, int h) {
		if (!c.near(x-17, z-17, x+17, z+17)) return;
		for (int dx=-15; dx<=15; dx++) {
			if (!c.near(x+dx,z-15,x+dx,z+15)) continue;
			for (int dz=-15; dz<=15; dz++) {
				int u=x+dx, v=z+dz, r=(int)Math.round(Math.hypot(dx,dz));
				if (r<11 || r>15 || !c.near(u,v,u,v)) continue;
				int edge=5+(15-r)*2;
				if (r<=13) c.box(u,1,v,u,h,v,PALE);
				c.box(u,1,v,u,edge,v,STONE);
				c.put(u,edge+1,v,Blocks.POLISHED_ANDESITE);
				if (r<=13) c.box(u,h-5,v,u,h-4,v,OAK);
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
			// A single rib each side of the arrow slits, with a splayed stone footing.
			for (int t : SIDES) {
				int u=x+5*t;
				c.box(u,3,z+s*12,u,h-5,z+s*13,Blocks.POLISHED_ANDESITE);
				c.box(u-1,2,z+s*13,u+1,7,z+s*14,STONE);
				c.box(u-1,h-8,z+s*13,u+1,h-3,z+s*14,STONE);
			}
			bench(x+7*s, z, Blocks.FLETCHING_TABLE);
			c.box(x+9*s, 1, z-5, x+10*s, 4, z+5, Blocks.BOOKSHELF);
		}
		c.box(x-3, 1, z+9, x+3, 7, z+16, Blocks.AIR);
		arch(x, 6, z+14, 4, false, RED);
		chandelier(x, h, z, h-10);
		if (z!=50) {
			int rise = z<0 ? 34 : 28;
			spire(x,h+1,z,13,rise,ROOF);
			if (z<0) pennon(x,h+rise+1,z,Blocks.WOOL.red());
			else {
				c.box(x,h+rise+1,z,x,h+rise+5,z,OAK);
				c.put(x,h+rise+6,z,Blocks.END_ROD);
			}
			c.box(x-1,h+1,z-13,x+1,h+3,z-8,Blocks.AIR);
			c.box(x-2,h+4,z-11,x+2,h+4,z-9,OAK);
		}
		// Open galleries keep the hanging light visible from floor to roof. Guards
		// use the same ladder shaft to reach each level and the watch walk above.
		for (int y=16; y<=h-6; y+=12) {
			course(x,y,z,5,10,c.timber);
			course(x,y+1,z,5,5,OAK);
			for (int s : SIDES) {
				c.box(x+s*9,y+1,z-3,x+s*9,y+1,z+3,OAK);
				if (z<0 && y==40 && x*s<0) {
					// The inward-facing slit here is blocked by the high gallery.
					// The fletchers work under the north window instead.
					c.put(x+s*8,y+1,z-5,OAK);
					c.put(x+s*7,y+1,z-5,Blocks.FLETCHING_TABLE);
				} else {
					c.put(x+s*9,y+1,z,Blocks.FLETCHING_TABLE);
					// Recess the fletcher's rack beneath the arrow slit. Keep
					// the central pane clear for the lookout behind the bench.
					int frame=x+s*10;
					c.box(frame,y+1,z-4,frame,y+1,z+4,RED);
					c.box(frame,y+5,z-4,frame,y+5,z+4,OAK);
					for (int t:SIDES) {
						c.box(frame,y+2,z+4*t,frame,y+4,z+4*t,Blocks.STRIPPED_OAK_WOOD);
						c.box(frame,y+2,z+2*t,frame,y+4,z+3*t,Blocks.BOOKSHELF);
						c.put(frame,y+3,z+2*t,t==s ? Blocks.TARGET : Blocks.CHISELED_STONE_BRICKS);
						c.put(frame,y+4,z+t,RED);
					}
					c.put(frame,y+5,z,c.lamp);
				}
				c.put(x+s*9,y+2,z+3,Blocks.LANTERN);
				c.box(x+s*8,y-2,z,x+s*10,y-1,z,OAK);
			}
			galleries.lookout(x,y,z,h);
		}
		// Offset the inner shafts from the nave's two intersecting buttresses.
		int shaft=z==19 ? x+5*Integer.signum(x) : x;
		var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
		c.box(shaft,1,z-8,shaft,h,z-8,OAK);
		c.box(shaft,h+1,z-7,shaft,h+3,z-7,Blocks.AIR);
		for (int y=1;y<=h;y++) c.state(shaft,y,z-7,ladder);
		c.box(shaft-1,h+1,z-6,shaft+1,h+1,z-6,OAK);
		c.put(shaft,h+2,z-6,Blocks.LANTERN);
	}

	// The hoardings project beyond the curtain, with downward slots between paired braces.
	private void watchRoom(int x,int z) {
		if (!c.near(x-17,z-17,x+17,z+17)) return;
		course(x,40,z,13,14,OAK);
		course(x,41,z,14,15,Blocks.STRIPPED_SPRUCE_WOOD);
		course(x,42,z,14,15,OAK);
		course(x,46,z,14,16,OAK);
		course(x,47,z,14,17,RED);
		course(x,48,z,14,16,ROOF);
		for (int i=0;i<16;i++) {
			int dx=(int)Math.round(15*Math.sin(i*Math.PI/8));
			int dz=(int)Math.round(15*Math.cos(i*Math.PI/8));
			c.box(x+dx,40,z+dz,x+dx,46,z+dz,OAK);
			for (int j=0;j<3;j++) {
				int u=x+dx*(15-j)/15, v=z+dz*(15-j)/15;
				c.box(u,39-j,v,u,42-j,v,Blocks.STRIPPED_SPRUCE_WOOD);
			}
			if (i%4==0) c.put(x+dx,41,z+dz,Blocks.LANTERN);
		}
		for (int s : SIDES) {
			for (int t : SIDES) {
				c.box(x+s*4,40,z+t*14,x+s*6,47,z+t*14,OAK);
				c.box(x+s*14,40,z+t*4,x+s*14,47,z+t*6,OAK);
				c.box(x+s*5,43,z+t*15,x+s*5,45,z+t*15,ROOF);
			}
		}
	}

	// Deep stone reveals and two iron windlasses frame the moving grille.
	private void drawbridge(int s) {
		if (!c.near(-21,19,21,31)) return;
		for (int i=0;i<=12;i++) {
			int x=i*s, y=11+chord(12,i);
			int foot=i==12 ? 11 : 11+chord(12,i+1);
			c.box(x,foot,22,x,y+2,25,STONE);
			c.box(x,foot+2,25,x,y+3,26,i%3==0 ? Blocks.POLISHED_ANDESITE : PALE);
			c.box(x,foot+4,24,x,y+5,26,OAK);
			c.box(x,29,22,x,29,26,Blocks.POLISHED_ANDESITE);
			c.box(x,30,22,x,30,27,STONE);
			if (i%4==0) c.box(x,26,22,x,29,25,OAK);
		}
		int x=15*s;
		c.box(x-2,1,22,x+2,24,25,STONE);
		c.box(x-3,1,25,x+3,4,27,Blocks.POLISHED_TUFF);
		c.box(x-2,5,26,x+2,15,26,Blocks.POLISHED_ANDESITE);
		for (int j=-4;j<=4;j++) for (int k=-4;k<=4;k++) {
			int d=j*j+k*k;
			if (d>20) continue;
			if (d>=12) c.box(x+j,18+k,26,x+j,18+k,27,OAK);
			else if (j==0 || k==0 || Math.abs(j)==Math.abs(k)) c.put(x+j,18+k,26,Blocks.STRIPPED_SPRUCE_WOOD);
			if (d<=2) c.put(x+j,18+k,27,c.base);
		}
		c.box(x,18,28,x,18,28,Blocks.CHISELED_STONE_BRICKS);
		c.box(x-3*s,4,27,x-3*s,17,27,Blocks.IRON_CHAIN);
		c.box(x-3*s,4,28,x-3*s,4,29,OAK);
		c.put(x-3*s,5,29,Blocks.LANTERN);
		for (int k=0;k<=2;k++) {
			c.box(x-3+k,23+k,22,x+3-k,23+k,28-k,RED);
			c.put(x,23+k,29-k,Blocks.RED_NETHER_BRICK_SLAB);
		}
	}

	private void banner(int x, int z) {
		for (int i = -3; i <= 3; i++) {
			c.box(x+i, 6+Math.abs(i), z, x+i, 26, z, Math.abs(i)==3 ? c.trim : Blocks.WOOL.red());
			c.put(x+i, 17-Math.abs(i), z, c.trim);
			c.put(x+i, 11+Math.abs(i), z, c.trim);
		}
	}
}
