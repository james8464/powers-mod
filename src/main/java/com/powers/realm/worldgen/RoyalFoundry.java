package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;

/** Coppercross. White arcades open onto the orange grove. Two stairways lead to the raised loggias. */
final class RoyalFoundry extends CastleStone {
	private static final Block IVORY = Blocks.SMOOTH_QUARTZ;
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block TILE = Blocks.DYED_TERRACOTTA.orange();
	private static final Block GOLD = Blocks.GOLD_BLOCK;
	private static final int Z = -22;

	RoyalFoundry(KingdomCanvas c) { super(c); }

	@Override void build() {
		c.box(-31,0,-56,31,0,19,Blocks.QUARTZ_BRICKS);
		// Two lines of piers carry the lower gallery. Between them the council
		// sits in the shade, looking down the entire length of the garden.
		for (int s : SIDES) {
			for (int z=-49; z<=11; z+=12) {
				column(30*s,0,z,20);
				if (z<11) {
					arch(30*s,12,z+6,6,true,IVORY);
					// Just the head of each arch is glazed. Keep the garden open.
					HallGlass.fan(c,30*s,z+6);
				}
				bench(22*s,z,s<0 ? Blocks.CRAFTING_TABLE : Blocks.CARTOGRAPHY_TABLE);
			}
			for (int x=6; x<=30; x+=12) {
				column(x*s,0,17,20);
				if (x<30) arch((x+6)*s,12,17,6,false,IVORY);
			}
			colonnade(s);
			if (s>0) garden(31,48,8,11,Blocks.YELLOW_POPLAR_LEAVES);
			garden(47*s,57,6,10,Blocks.OAK_LEAVES);
			garden(54*s,-32,6,11,Blocks.YELLOW_POPLAR_LEAVES);
			garden(79*s,14,5,9,Blocks.FLOWERING_AZALEA_LEAVES);
			tower(65*s,50,29);
			c.box(18*s,0,18,44*s,0,33,STONE);
			for (int z=26;z<=59;z+=11) {
				int x=20*s;
				c.box(x,1,z,x,2,z,Blocks.COBBLESTONE);
				c.box(x,3,z,x,8,z,OAK);
				c.box(x,8,z,x-3*s,8,z,OAK);
				c.box(x-3*s,6,z,x-3*s,7,z,Blocks.IRON_CHAIN);
				c.put(x-3*s,5,z,c.lamp);
			}
			tower(67*s,-55,50);
			c.box(55*s,17,37,60*s,21,41,Blocks.AIR);
			c.box(55*s,16,39,60*s,16,45,IVORY);
			c.box(54*s,14,45,76*s,16,55,Blocks.QUARTZ_BRICKS);
			for (int i=0; i<3; i++) {
				int z=25+i*13;
				c.box(11*s,0,z-4,15*s,0,z+4,IVORY);
				c.box(12*s,0,z-3,14*s,0,z+3,Blocks.WATER);
				c.put(13*s,0,z,c.lamp);
				c.put(13*s,1,z,Blocks.QUARTZ_PILLAR);
				c.put(13*s,2,z,Blocks.LANTERN);
			}
		}
		arch(0,12,17,6,false,IVORY);
		c.box(-31,1,-56,31,20,-54,IVORY);
		for (int x=-25; x<=25; x+=10) lancet(x,5,-55,false,3,13,c.glass,c.trim);
		terrace(0,20,Z,34,41);
		vault();
		portico();
		residence();
		upperGarden();
		new CopperCanopy(c).build();
		CopperCampanile.paint(c);
	}

	// Paint the coffers and their reflections together. The central row of lamps
	// hangs from the copper rosettes. The side bays rise over the traders' desks.
	private void vault() {
		if (!c.near(-32,-56,32,18)) return;
		for (int z=-45;z<=9;z+=18) {
			for (int x=-20;x<=20;x+=20) {
				if (!c.near(x-10,z-9,x+10,z+9)) continue;
				for (int i=Math.max(-10,c.minX-x);i<=Math.min(10,c.minX+15-x);i++) {
					for (int j=Math.max(-9,c.minZ-z);j<=Math.min(9,c.minZ+15-z);j++) {
						int u=x+i, v=z+j;
						int a=Math.abs(i), b=Math.abs(j), d=Math.max(a,b);
						if (a==10 || b==9) {
							c.box(u,17,v,u,19,v,Blocks.CUT_SANDSTONE);
							c.put(u,16,v,a==10 && b==9 ? c.lamp : COPPER);
							c.put(u,0,v,c.base);
						} else if (a==9 || b==8 || a+b>=13) {
							c.box(u,18,v,u,19,v,Blocks.CHISELED_QUARTZ_BLOCK);
							c.put(u,17,v,a+b==13 ? COPPER : IVORY);
							c.put(u,0,v,a+b==13 ? c.lamp : COPPER);
						} else {
							int r=Math.max(2*d,a+b+2);
							if (r>12) continue;
							boolean petal=(a==b || a*b==0);
							Block face=r==12 ? COPPER : r==10 ? c.trim : r<=4 ? GOLD :
									petal ? c.lamp : Blocks.SMOOTH_SANDSTONE;
							c.put(u,19,v,face);
							if (petal || r==12) c.put(u,18,v,petal ? (d==2 ? GOLD : Blocks.CUT_SANDSTONE) : Blocks.QUARTZ_SLAB);
							if (r==12 || petal && r==8) c.put(u,0,v,r==12 ? Blocks.CUT_SANDSTONE : TILE);
						}
					}
				}
			}
			chandelier(0,18,z,7);
			for (int s : SIDES) {
				int x=s*10;
				// Narrow piers continue the edge of the painted ceiling into the room.
				int v=z-9;
				c.box(x-1,14,v-1,x+1,15,v+1,Blocks.CHISELED_QUARTZ_BLOCK);
				c.box(x,11,v,x,13,v,Blocks.IRON_CHAIN);
				c.put(x,10,v,c.lamp);
				c.put(x,9,v,Blocks.QUARTZ_SLAB);
				c.box(x-2,16,v-2,x+2,16,v+2,COPPER);
			}
		}
		for (int s : SIDES) {
			for (int z=-49;z<=11;z+=12) {
				int x=s*30;
				for (int j=0;j<6;j++) {
					int u=x-j*s;
					c.box(u,11+j,z-1,u,18,z+1,Blocks.QUARTZ_BRICKS);
					c.put(u,10+j,z,COPPER);
					c.put(u,11+j,z,c.lamp);
				}
			}
			for (int z : new int[]{-43,-19,5}) citrus(s*26,0,z);
		}
	}

	private void citrus(int x,int y,int z) {
		if (!c.near(x-3,z-3,x+3,z+3)) return;
		c.box(x-1,y+1,z-1,x+1,y+1,z+1,c.trim);
		c.box(x-2,y+2,z-2,x+2,y+2,z+2,Blocks.SMOOTH_SANDSTONE);
		c.box(x-1,y+2,z-1,x+1,y+2,z+1,Blocks.MOSS_BLOCK);
		c.box(x,y+3,z,x,y+7,z,Blocks.ACACIA_WOOD);
		course(x,y+6,z,0,2,Blocks.AZALEA_LEAVES);
		course(x,y+7,z,0,3,Blocks.OAK_LEAVES);
		course(x,y+8,z,0,2,Blocks.AZALEA_LEAVES);
		course(x,y+9,z,0,1,Blocks.AZALEA_LEAVES);
		for (int s : SIDES) {
			c.put(x+2*s,y+6,z+s,Blocks.SHROOMLIGHT);
			c.put(x-s,y+7,z+3*s,Blocks.SHROOMLIGHT);
			c.put(x+s,y+3,z+s,Blocks.AZALEA);
		}
	}

	private void portico() {
		if (!c.near(-34,6,34,28)) return;
		// The entrance projects beyond the arcade. A tiled pediment carries the sun
		// emblem above paired columns and two tall pleated hangings.
		for (int s : SIDES) {
			for (int x : new int[]{8,14}) {
				int u=x*s;
				column(u,0,23,20);
				c.box(u-2,19,17,u+2,20,25,Blocks.QUARTZ_BRICKS);
				c.box(u-2,18,20,u+2,18,25,COPPER);
				c.box(u,3,25,u,18,25,TILE);
				c.box(u-2,3,22,u+2,4,24,Blocks.CHISELED_SANDSTONE);
				for (int j : SIDES) c.put(u+j,5,24,Blocks.LANTERN);
			}
			for (int i=-2;i<=2;i++) {
				int u=(11+i)*s, z=24+Math.abs(i%2);
				c.box(u,6+Math.abs(i),z,u,18,z,Math.abs(i)==2 ? c.wall : Blocks.WOOL.orange());
				c.put(u,15-Math.abs(i),z,GOLD);
				c.put(u,11+Math.abs(i),z,GOLD);
				c.put(u,6+Math.abs(i),z,COPPER);
			}
			for (int x=18;x<=30;x+=12) {
				int u=x*s;
				c.box(u-2,1,18,u+2,3,20,STONE);
				c.box(u-1,4,18,u+1,15,20,COPPER);
				c.box(u,5,20,u,14,20,TILE);
				c.box(u-2,15,18,u+2,16,20,Blocks.CUT_SANDSTONE);
				c.put(u,10,20,c.lamp);
				c.put(u,17,20,Blocks.LANTERN);
			}
			c.box(17*s,20,20,34*s,20,20,COPPER);
			c.box(17*s,21,20,34*s,21,20,Blocks.CHISELED_QUARTZ_BLOCK);
			c.box(17*s,22,21,34*s,22,21,Blocks.QUARTZ_SLAB);
			for (int x=20;x<=32;x+=4) {
				c.box(x*s,18,19,x*s,20,21,IVORY);
				c.put(x*s,19,21,c.lamp);
			}
		}
		arch(0,11,23,7,false,Blocks.CUT_SANDSTONE);
		for (int x=-18;x<=18;x++) {
			int d=Math.abs(x), h=32-(2*d)/3;
			c.box(x,20,20,x,21,26,Blocks.CHISELED_QUARTZ_BLOCK);
			c.box(x,22,21,x,Math.max(22,h-1),25,d%4==0 ? TILE : c.wall);
			c.box(x,h,18,x,h+1,27,COPPER);
			c.put(x,h,28,IVORY);
			c.put(x,21,27,d%4==0 ? c.lamp : Blocks.QUARTZ_SLAB);
			if (d>5) continue;
			for (int i=-4;i<=4;i++) {
				int r=d*d+i*i;
				if (r<=21) c.put(x,26+i,26,r>=15 ? GOLD : r<=5 ? c.lamp :
						x==0 || i==0 || d==Math.abs(i) ? TILE : IVORY);
			}
		}
	}

	private void upperGarden() {
		if (!c.near(-24,-50,24,6)) return;
		// An enclosed winter garden, visible through the upper windows.
		for (int s : SIDES) {
			for (int z=-42;z<=-2;z+=10) {
				citrus(16*s,22,z);
				if (z==-2) continue;
				for (int j=-2;j<=2;j++) {
					c.stair(15*s,23,z+5+j,Blocks.QUARTZ_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
				}
			}
			c.box(10*s,22,-44,11*s,22,0,COPPER);
			c.box(5*s,22,-40,8*s,22,-4,Blocks.WATER);
			for (int z=-39;z<=-5;z+=6) c.put(6*s,21,z,c.lamp);
			for (int z=-39;z<=-5;z+=17) {
				c.box(5*s,22,z-1,8*s,22,z+1,Blocks.CHISELED_QUARTZ_BLOCK);
				c.put(6*s,23,z,c.lamp);
			}
			for (int z=-47;z<=3;z+=10) {
				c.box(20*s,23,z-1,21*s,47,z+1,Blocks.QUARTZ_PILLAR);
				c.box(19*s,26,z,21*s,27,z,COPPER);
				c.box(19*s,45,z,21*s,46,z,COPPER);
				c.line(21*s,44,z,5*s,60,z,IVORY);
				c.line(21*s,43,z,5*s,59,z,Blocks.CUT_SANDSTONE);
				c.box(0,55,z,10*s,56,z,COPPER);
			}
		}
		for (int z=-37;z<=-7;z+=10) chandelier(0,55,z,15);
	}

	private void column(int x, int floor, int z, int height) {
		if (!c.near(x-2,z-2,x+2,z+3)) return;
		c.box(x-2,floor+1,z-2,x+2,floor+1,z+2,Blocks.QUARTZ_BRICKS);
		c.box(x-1,floor+2,z-1,x+1,floor+height-1,z+1,Blocks.QUARTZ_PILLAR);
		if (floor==22 && Math.abs(x)<=18) {
			for (int s : SIDES) {
				c.box(x+s,floor+5,z+2,x+s,floor+height-4,z+2,Blocks.CUT_SANDSTONE);
				c.box(x+s,floor+height-4,z+1,x+s,floor+height-3,z+3,COPPER);
				c.put(x+s,floor+height-4,z+3,c.lamp);
			}
			c.box(x-2,floor+height-2,z-2,x+2,floor+height,z+3,IVORY);
		}
		c.box(x-2,floor+height,z-2,x+2,floor+height,z+2,IVORY);
		for (int h : new int[]{floor+3,floor+height-2}) {
			c.box(x-1,h,z-1,x+1,h,z+1,COPPER);
			for (int s : SIDES) {
				c.put(x+s,h,z,c.lamp);
				c.put(x,h,z+s,c.lamp);
			}
		}
	}

	private void terrace(int x, int y, int z, int w, int d) {
		c.box(x-w,y,z-d,x+w,y,z+d,IVORY);
		c.box(x-w,y+1,z-d,x+w,y+1,z+d,COPPER);
		c.box(x-w-1,y+2,z-d-1,x+w+1,y+2,z+d+1,Blocks.QUARTZ_BRICKS);
		for (int s : SIDES) {
			for (int i=-w;i<=w;i+=2) {
				c.put(x+i,y+3,z+d*s, i%6==0 ? c.lamp : Blocks.QUARTZ_PILLAR);
			}
			c.box(x-w,y+4,z+d*s,x+w,y+4,z+d*s,Blocks.QUARTZ_SLAB);
			for (int i=-d;i<=d;i+=2) c.put(x+w*s,y+3,z+i,Blocks.QUARTZ_PILLAR);
			c.box(x+w*s,y+4,z-d,x+w*s,y+4,z+d,Blocks.QUARTZ_SLAB);
		}
	}

	private void colonnade(int s) {
		for (int x=45;x<=57;x+=12) {
			for (int z=-51;z<=21;z+=12) {
				column(s*x,0,z,14);
				if (z<21) arch(s*x,6,z+6,6,true,IVORY);
			}
		}
		terrace(51*s,14,-15,9,39);
		c.box(43*s,15,-43,32*s,16,-32,IVORY);
		c.box(42*s,17,-41,42*s,18,-35,Blocks.AIR);
		c.box(34*s,23,-41,34*s,24,-35,Blocks.AIR);
		for (int i=1; i<=6; i++) {
			int x=(42-i)*s;
			if (i>1) c.box(x,17,-41,x,16+i,-35,IVORY);
			for (int z=-41; z<=-35; z++) c.stair(x,16+i,z,Blocks.QUARTZ_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
		}
		// The solid stair cheeks rise with the visitor and stop at the open balustrade.
		for (int i=1;i<=16;i++) {
			int z=40-i;
			if (i>1) c.box(48*s,1,z,54*s,i-1,z,STONE);
			for (int x=48;x<=54;x++) c.stair(x*s,i,z,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			for (int x : new int[]{47,55}) {
				c.box(x*s,1,z,x*s,i+1,z,IVORY);
				if (i%4==0) c.put(x*s,i+2,z,c.lamp);
			}
		}
		c.box(48*s,17,24,54*s,18,24,Blocks.AIR);
		c.box(55*s,16,23,60*s,18,24,Blocks.AIR);
		c.box(55*s,15,22,60*s,16,40,IVORY);
		c.box(54*s,16,25,54*s,17,36,COPPER);
		c.box(61*s,16,25,61*s,17,36,COPPER);
		for (int z : new int[]{25,35}) column(58*s,0,z,15);
		for (int z=-27;z<=9;z+=12) {
			column(56*s,16,z,9);
			column(46*s,16,z,9);
		}
		for (int j=-8;j<=8;j++) {
			int y=25+(8-Math.abs(j))/2;
			c.box((51+j)*s,y,-30,(51+j)*s,y,13,j%4==0 ? COPPER : TILE);
			// Sawn lintels tie the copper ridges to each pair of column capitals.
			for (int z=-27;z<=9;z+=12)
				c.box((51+j)*s,24,z,(51+j)*s,y-1,z,j==0 ? COPPER : Blocks.SMOOTH_SANDSTONE);
		}
	}

	private void residence() {
		for (int s : SIDES) {
			c.box(22*s,23,-49,24*s,48,5,IVORY);
			c.box(-23,23,Z+26*s,23,48,Z+28*s,IVORY);
			for (int x=-18;x<=18;x+=9) {
				lancet(x,27,Z+27*s,false,3,17,c.glass,Blocks.CUT_SANDSTONE);
				column(x,22,Z+34*s,23);
			}
			for (int z=-42;z<=-2;z+=10) lancet(23*s,27,z,true,3,16,c.glass,Blocks.CUT_SANDSTONE);
			c.box(-22,45,Z+32*s,22,47,Z+35*s,COPPER);
			c.box(-3,23,Z+26*s,3,31,Z+28*s,Blocks.AIR);
			// The jambs support the ends of the lintel across the centre bay.
			for (int t:SIDES) c.box(t*4,25,Z+25*s,t*4,27,Z+29*s,Blocks.CUT_SANDSTONE);
			for (int x : SIDES) {
				int u=26*s, v=Z+30*x;
				c.box(u-3,22,v-3,u+3,57,v+3,STONE);
				c.box(u-1,27,v-3,u+1,43,v+3,c.glass);
				c.box(u-4,56,v-4,u+4,57,v+4,Blocks.CUT_SANDSTONE);
			}
		}
		for (int i=0;i<=14;i++) {
			int w=29-i,d=37-i;
			Block block=i%5==0 ? COPPER : TILE;
			c.box(-w,48+i,Z-d,w,48+i,Z-d+1,block);
			c.box(-w,48+i,Z+d,w,48+i,Z+d-1,block);
			c.box(-w,48+i,Z-d,-w+1,48+i,Z+d,block);
			c.box(w,48+i,Z-d,w-1,48+i,Z+d,block);
		}
		terrace(0,62,Z,16,23);
		for (int s : SIDES) sideGallery(s);
	}

	// The outer arcade throws the tall windows into shadow. Each bay has a low
	// seat beneath the sill and a carved bracket at the turn of the copper roof.
	private void sideGallery(int s) {
		if (!c.near(28*s-5,-56,28*s+5,12)) return;
		for (int z=-47;z<=3;z+=10) {
			int x=29*s;
			column(x,22,z,23);
			c.box(x,25,z,x+s,43,z,COPPER);
			c.box(25*s,23,z,28*s,46,z,Blocks.QUARTZ_PILLAR);
			c.box(26*s,24,z,28*s,40,z,TILE);
			for (int i=0;i<=3;i++) c.box((29+i)*s,41+i,z,(29+i)*s,46,z,Blocks.CUT_SANDSTONE);
			c.put(32*s,45,z,c.lamp);
			if (z==3) break;
			arch(x,37,z+5,5,true,Blocks.CUT_SANDSTONE);
			c.box(26*s,23,z+2,26*s,23,z+8,Blocks.SMOOTH_SANDSTONE);
			c.box(27*s,23,z+3,27*s,23,z+7,Blocks.QUARTZ_SLAB);
			for (int d=2;d<=8;d+=6) c.put(26*s,24,z+d,Blocks.LANTERN);
			c.box(26*s,41,z+5,26*s,45,z+5,Blocks.IRON_CHAIN);
			c.put(26*s,40,z+5,c.lamp);
		}
		c.box(24*s,45,-47,31*s,46,3,Blocks.CHISELED_QUARTZ_BLOCK);
		c.box(24*s,47,-47,32*s,47,3,COPPER);
		c.box(29*s,48,-47,31*s,48,3,TILE);
		for (int z=-45;z<3;z+=3) c.box(30*s,44,z,31*s,45,z,IVORY);
		for (int t : SIDES) {
			int v=Z+t*30;
			c.box(29*s,24,v-2,29*s,54,v+2,IVORY);
			c.box(29*s,28,v-1,30*s,44,v+1,TILE);
			c.box(30*s,29,v,30*s,43,v,Blocks.QUARTZ_PILLAR);
			c.box(29*s,45,v-3,31*s,46,v+3,COPPER);
			c.box(29*s,50,v-2,29*s,54,v+2,c.glass);
			c.put(30*s,52,v,c.lamp);
		}
	}

	private void tower(int x, int z, int h) {
		if (!c.near(x-15,z-15,x+15,z+15)) return;
		for (int s : SIDES) {
			c.box(x-12,1,z+10*s,x+12,h,z+12*s,STONE);
			c.box(x+10*s,1,z-12,x+12*s,h,z+12,STONE);
			for (int y=4;y<=h-11;y+=12) {
				lancet(x,y,z+11*s,false,3,10,c.glass,IVORY);
				lancet(x+11*s,y,z,true,3,10,c.glass,IVORY);
			}
			for (int t : SIDES) {
				column(x+11*s,0,z+11*t,h);
				c.box(x+11*s,3,z+12*t,x+11*s,h-3,z+13*t,TILE);
				c.box(x+12*s,3,z+11*t,x+13*s,h-3,z+11*t,TILE);
			}
			bench(x+6*s,z,Blocks.CRAFTING_TABLE);
		}
		c.box(x-3,1,z+9,x+3,9,z+13,Blocks.AIR);
		arch(x,8,z+13,4,false,IVORY);
		battlements(x,h,z,14,IVORY);
		if (x>0 && z<0) pennon(x,h+1,z,Blocks.WOOL.orange());
		chandelier(x,h,z,h/2);
		for (int s : SIDES) {
			for (int t : SIDES) {
				int u=x+s*7, v=z+t*7;
				c.box(u-1,1,z+t*12,u+1,5,z+t*14,Blocks.TUFF_BRICKS);
				c.box(x+s*12,1,v-1,x+s*14,5,v+1,Blocks.TUFF_BRICKS);
				c.box(u,5,z+t*13,u,h-2,z+t*13,COPPER);
				c.box(x+s*13,5,v,x+s*13,h-2,v,TILE);
				for (int y=8;y<h-4;y+=12) {
					c.box(u-1,y,z+t*12,u+1,y+1,z+t*14,Blocks.CUT_SANDSTONE);
					c.box(x+s*12,y,v-1,x+s*14,y+1,v+1,Blocks.CUT_SANDSTONE);
					c.put(u,y,z+t*14,c.lamp);
					c.put(x+s*14,y,v,c.lamp);
				}
				c.box(x+s*12,h,z+t*12,x+s*14,h+6,z+t*14,IVORY);
				c.box(x+s*11,h+6,z+t*11,x+s*15,h+6,z+t*15,COPPER);
				c.box(x+s*12,h+7,z+t*12,x+s*14,h+8,z+t*14,TILE);
				c.put(x+s*13,h+9,z+t*13,c.lamp);
				c.put(x+s*13,h+10,z+t*13,Blocks.END_ROD);
			}
			for (int y=16;y<=h-6;y+=12) {
				c.box(x+s*5,y,z-9,x+s*9,y,z+9,c.timber);
				c.box(x-5,y,z+s*5,x+5,y,z+s*9,c.timber);
				c.box(x+s*5,y+1,z-5,x+s*5,y+1,z+5,COPPER);
				c.box(x-5,y+1,z+s*5,x+5,y+1,z+s*5,COPPER);
				c.box(x+s*8,y+1,z-3,x+s*8,y+3,z+3,Blocks.BOOKSHELF);
				c.put(x+s*8,y+4,z,Blocks.LANTERN);
			}
		}
		var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
		c.box(x,1,z-8,x,h,z-8,OAK);
		for (int y=1;y<=h;y++) c.state(x,y,z-7,ladder);
	}
}
