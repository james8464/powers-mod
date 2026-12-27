package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Sunspire. A high timber-roofed throne hall between two crenellated courts of scholars. */
final class NoonCourt extends CastleStone {
	private static final Block GOLD = Blocks.DYED_TERRACOTTA.yellow();
	private static final Block CLOTH = Blocks.WOOL.yellow();
	private static final Block ASH = Blocks.COBBLESTONE;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;

	NoonCourt(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(31,-59,24,Blocks.ANDESITE);
		hall();
		apse();
		for (int s : SIDES) {
			library(s);
			watch(35*s,26,s<0 ? 77 : 89);
			watch(61*s,-62,54);
			garden(61*s,45,9,12,Blocks.YELLOW_POPLAR_LEAVES);
			garden(74*s,30,6,11,Blocks.OAK_LEAVES);
			garden(28*s,59,6,9,Blocks.YELLOW_POPLAR_LEAVES);
			for (int z=40;z<=58;z+=9) {
				c.box(45*s,1,z,45*s,5,z,OAK);
				c.put(45*s,6,z,c.lamp);
				c.put(45*s,7,z,Blocks.SPRUCE_SLAB);
			}
		}
	}

	private void hall() {
		for (int s : SIDES) {
			c.box(29*s,1,-58,31*s,39,19,STONE);
			c.box(28*s,1,-59,33*s,4,19,ASH);
			c.box(28*s,35,-59,33*s,36,19,BEAM);
			for (int z=-57;z<=15;z+=12) {
				post(20*s,z,0,31,ASH);
				if (z<15) {
					lancet(30*s,8,z+6,true,4,22,c.glass,Blocks.POLISHED_ANDESITE);
					arch(20*s,22,z+6,6,true,OAK);
					bench(15*s,z+6,Blocks.CARTOGRAPHY_TABLE);
				}
				// The outer piers stop short of the aisle between chapel and library.
				if (z>=15) continue;
				c.box(31*s,1,z-1,40*s,7,z+1,ASH);
				for (int i=0;i<=12;i++) {
					int x=(42-i)*s;
					c.box(x,7+i*2,z-1,x,13+i*2,z+1,STONE);
					c.put(x,14+i*2,z,Blocks.COBBLESTONE_WALL);
				}
				c.box(39*s,1,z-1,43*s,16,z+1,STONE);
				c.put(41*s,17,z,c.lamp);
			}
			c.box(11*s,1,17,31*s,41,20,STONE);
			post(11*s,21,0,18,Blocks.POLISHED_ANDESITE);
			lancet(17*s,9,19,false,3,17,c.glass,ASH);
			lancet(17*s,31,19,false,3,14,c.glass,ASH);
			standard(22*s,21,26);
		}
		c.box(-31,1,-59,31,39,-57,STONE);
		for (int x=-24;x<=24;x+=12) lancet(x,8,-58,false,4,25,c.glass,Blocks.POLISHED_ANDESITE);
		c.box(-11,26,17,11,41,20,STONE);
		arch(0,15,21,11,false,ASH);
		arch(0,15,18,11,false,OAK);
		for (int z=-57;z<=15;z+=12) {
			c.box(-30,31,z-1,30,32,z+1,OAK);
			for (int s : SIDES) {
				c.line(23*s,31,z,0,68,z,BEAM);
				c.line(24*s,31,z,0,70,z,OAK);
			}
			chandelier(0,31,z,11);
		}
		// Leaded lancets pass through both faces of the gable.
		for (int x=-34;x<=34;x++) {
			int d=Math.abs(x), y=82-(d*3)/2;
			if (y>=39) {
				c.box(x,39,17,x,y,19,d%7==0 ? ASH : STONE);
				c.box(x,39,-59,x,y,-57,STONE);
			}
			c.box(x,y,-63,x,y+2,24,d%7==0 ? Blocks.HONEYCOMB_BLOCK : GOLD);
			c.box(x,y-2,23,x,y+3,24,OAK);
			for (int z=-59;z<=21;z+=16) c.box(x,y-1,z,x,y+3,z,BEAM);
			if (d<=1) c.box(x,83,-63,x,85,24,OAK);
		}
		lancet(0,37,18,false,5,33,c.glass,Blocks.POLISHED_ANDESITE);
		for (int s : SIDES) lancet(10*s,36,18,false,3,20,c.glass,Blocks.POLISHED_ANDESITE);
		balcony(0,30,20,13);
		for (int side : SIDES) {
			// Small gables protect the three great windows and meet the choir roof.
			for (int center : new int[]{0,10*side,17*side}) {
				int peak=center==0 ? 73 : Math.abs(center)==10 ? 59 : 48;
				int span=center==0 ? 6 : 4;
				for (int i=0;i<=span;i++) {
					int x=center+side*i;
					int y=peak-i*2;
					c.box(x,y,20,x,y+2,22,Blocks.POLISHED_ANDESITE);
					c.box(x,y,23,x,y+1,23,i%3==0 ? c.trim : Blocks.SMOOTH_SANDSTONE);
					if (center!=0) {
						c.box(center-side*i,y,20,center-side*i,y+2,22,Blocks.POLISHED_ANDESITE);
						c.box(center-side*i,y,23,center-side*i,y+1,23,Blocks.SMOOTH_SANDSTONE);
					}
				}
			}
			for (int u : new int[]{6,14,21}) {
				int top=u==6 ? 65 : u==14 ? 53 : 43;
				c.box(side*u,32,20,side*u,top,22,ASH);
				c.box(side*u,34,23,side*u,top-2,23,Blocks.SMOOTH_SANDSTONE);
				finial(side*u,top-2,22,6);
			}
			for (int u : new int[]{9,13}) {
				post(side*u,24,0,16,Blocks.POLISHED_ANDESITE);
				c.line(side*u,15,24,side*4,25,24,STONE);
				c.line(side*u,16,24,side*4,26,24,Blocks.SMOOTH_SANDSTONE);
			}
		}
		arch(0,15,24,9,false,Blocks.CUT_SANDSTONE);
		for (int z=-56;z<=20;z+=19) finial(0,85,z,6);
	}

	// A rose in the west end sits above an ambulatory. Its smaller rays align with the stone mullions.
	private void apse() {
		if (!c.near(-32,-69,32,-54)) return;
		for (int x=-13;x<=13;x++) for (int j=-13;j<=13;j++) {
			int d=x*x+j*j;
			if (d>166) continue;
			int y=54+j;
			boolean spoke=x==0 || j==0 || Math.abs(x)==Math.abs(j);
			boolean border=d>=115 || d<23 || spoke;
			var tile=border ? Blocks.CUT_SANDSTONE : Math.abs(x*j)%5==1 ?
					Blocks.STAINED_GLASS.orange() : c.glass;
			c.box(x,y,-60,x,y,-57,tile);
			if (d>=142) c.box(x,y,-62,x,y,-60,STONE);
			else if (spoke || d>=119) c.put(x,y,-61,Blocks.SMOOTH_SANDSTONE);
			if (d>13 && d<24 || d>=81 && d<=100 && spoke) c.put(x,y,-61,c.lamp);
			if (d<=9) c.put(x,y,-61,Blocks.GOLD_BLOCK);
		}
		for (int i=-2;i<=2;i++) {
			int x=i*12;
			arch(x,9,-66,6,false,Blocks.POLISHED_ANDESITE);
			for (int s : SIDES) {
				int a=x+6*s;
				int h=75-Math.abs(a)*3/2;
				c.box(a-1,1,-67,a+1,9,-65,STONE);
				c.box(a-1,1,-62,a+1,Math.min(h,39),-59,ASH);
				c.box(a,4,-63,a,Math.min(h,35),-63,Blocks.CUT_SANDSTONE);
				c.line(a,9,-66,a,23,-61,STONE);
				c.line(a,10,-66,a,24,-61,Blocks.CUT_SANDSTONE);
				if (Math.abs(a)>12) {
					c.box(a-1,21,-61,a+1,h,-59,STONE);
					finial(a,h,-61,6);
				}
			}
		}
		c.box(-30,0,-68,30,0,-59,Blocks.ANDESITE);
		for (int t=0;t<7;t++) c.box(-31,16+t,-67+t,31,17+t,-67+t,t==0 ? BEAM : GOLD);
		for (int x=-24;x<=24;x+=12) {
			c.box(x,12,-64,x,18,-64,Blocks.IRON_CHAIN);
			c.put(x,11,-64,c.lamp);
		}
	}

	private void library(int s) {
		c.box(48*s,0,-50,81*s,0,20,Blocks.SPRUCE_PLANKS);
		c.box(78*s,1,-50,80*s,19,20,ASH);
		for (int z=-50;z<=20;z+=10) {
			post(51*s,z,0,19,STONE);
			post(63*s,z,0,19,BEAM);
			if (z==20) continue;
			arch(51*s,11,z+5,5,true,ASH);
			c.box(75*s,1,z+2,77*s,6,z+8,Blocks.BOOKSHELF);
			lancet(79*s,7,z+5,true,3,10,c.glass,STONE);
			bench(70*s,z+5,Blocks.CARTOGRAPHY_TABLE);
			chandelier(57*s,18,z+5,9);
		}
		c.box(48*s,19,-50,81*s,20,22,STONE);
		c.box(48*s,21,21,81*s,22,22,ASH);
		c.box(81*s,21,-50,81*s,22,21,ASH);
		for (int z=-48;z<=20;z+=4) c.box(81*s,23,z,81*s,24,z+1,STONE);
		for (int x=49;x<=80;x+=4) c.box(x*s,23,21,(x+1)*s,24,22,STONE);
		for (int x=55;x<=79;x+=12) standard(x*s,23,19);
		// A sheltered desk runs along the wall walk. The roof stops before the
		// north tower, leaving a clear passage behind the last reading bay.
		for (int z=-40;z<=10;z+=10) {
			for (int x : new int[]{58,72}) {
				c.box(x*s,21,z,x*s,28,z,OAK);
				c.line(x*s,25,z,(x+3)*s,28,z,BEAM);
				c.line(x*s,25,z,(x-3)*s,28,z,BEAM);
			}
			c.box(58*s,28,z,72*s,29,z,BEAM);
			chandelier(65*s,28,z,4);
			if (z<10) {
				c.box(69*s,21,z+1,70*s,21,z+8,BEAM);
				c.put(69*s,21,z+4,Blocks.CARTOGRAPHY_TABLE);
				c.put(69*s,22,z+1,Blocks.LANTERN);
				for (int i=3;i<=5;i++) c.stair(67*s,21,z+i,Blocks.SPRUCE_STAIRS,
						s==1 ? Direction.WEST : Direction.EAST);
			}
		}
		for (int x=-9;x<=9;x++) {
			int y=37-Math.abs(x);
			c.box((65+x)*s,y,-43,(65+x)*s,y+1,13,x%8==0 ? OAK : GOLD);
			for (int z=-42;z<=12;z+=18) c.box((65+x)*s,y-1,z,(65+x)*s,y+2,z,OAK);
		}
		for (int i=1;i<=20;i++) {
			if (i>1) c.box(46*s,1,20-i,49*s,i-1,20-i,ASH);
			for (int x=46;x<=49;x++) c.stair(x*s,i,20-i,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		}
	}

	private void watch(int x,int z,int h) {
		if (!c.near(x-15,z-15,x+15,z+15)) return;
		for (int s : SIDES) {
			c.box(x-11,1,z+9*s,x+11,h,z+11*s,STONE);
			c.box(x+9*s,1,z-11,x+11*s,h,z+11,STONE);
			for (int y=11;y<h-15;y+=18) {
				lancet(x,y,z+10*s,false,3,13,c.glass,Blocks.POLISHED_ANDESITE);
				lancet(x+10*s,y,z,true,3,13,c.glass,Blocks.POLISHED_ANDESITE);
				c.box(x-11,y-3,z+11*s,x+11,y-2,z+12*s,ASH);
				c.box(x+11*s,y-3,z-11,x+12*s,y-2,z+11,ASH);
			}
			for (int t : SIDES) {
				int u=x+10*s,v=z+10*t;
				c.box(u-2,1,v-2,u+2,h+4,v+2,ASH);
				c.box(u-3,1,v-3,u+3,6,v+3,STONE);
				spire(u,h+4,v,4,10,GOLD);
			}
			standard(x+6*s,z+12,h-9);
			bench(x+6*s,z,Blocks.CARTOGRAPHY_TABLE);
		}
		for (int a : SIDES) for (int b : SIDES) {
			int u=x+12*a, v=z+12*b;
			c.box(u,4,v,u,h-1,v,Blocks.CUT_SANDSTONE);
			c.box(u+a,4,v-b,u+a,h-2,v-b,Blocks.POLISHED_ANDESITE);
			c.box(u-a,4,v+b,u-a,h-2,v+b,Blocks.POLISHED_ANDESITE);
			for (int y=7;y<h-4;y+=18) {
				c.box(u-1,y,v-1,u+1,y+2,v+1,Blocks.POLISHED_ANDESITE);
				c.put(u+a,y+1,v+b,c.lamp);
				c.put(u+a,y+3,v+b,Blocks.STONE_BRICK_SLAB);
			}
			c.box(u-1,h-7,v-1,u+1,h+2,v+1,STONE);
			c.box(u-2,h-4,v-2,u+2,h-3,v+2,Blocks.SMOOTH_SANDSTONE);
			c.put(u+a,h+3,v+b,c.trim);
			for (int y=10;y<h-15;y+=18) {
				c.box(x+5*a,y,z+12*b,x+5*a,y+12,z+12*b,Blocks.CUT_SANDSTONE);
				c.box(x+12*a,y,z+5*b,x+12*a,y+12,z+5*b,Blocks.CUT_SANDSTONE);
				c.line(x+5*a,y+12,z+12*b,x,y+17,z+12*b,Blocks.CUT_SANDSTONE);
				c.line(x+12*a,y+12,z+5*b,x+12*a,y+17,z,Blocks.CUT_SANDSTONE);
			}
		}
		if (x==35) sunDial(x,53,z+13);
		balcony(x,26,z+11,9);
		c.box(x-2,27,z+9,x+2,31,z+11,Blocks.AIR);
		c.box(x-7,26,z+7,x+7,26,z+10,BEAM);
		c.box(x-7,13,z-8,x+7,13,z-6,BEAM);
		for (int i=1;i<=13;i++) for (int u=4;u<=6;u++) {
			c.stair(x+u,i,z+6-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			c.stair(x-u,i+13,z+i-6,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			c.put(x+u,i-1,z+6-i,BEAM);
			c.put(x-u,i+12,z+i-6,BEAM);
		}
		c.box(x-3,1,z+9,x+3,9,z+12,Blocks.AIR);
		arch(x,8,z+11,4,false,ASH);
		chandelier(x,h,z,h-14);
		battlements(x,h,z,13,STONE);
		spire(x,h+1,z,10,29,GOLD);
		pennon(x,h+30,z,CLOTH);
	}

	private void sunDial(int x,int y,int z) {
		for (int i=-8;i<=8;i++) for (int j=-8;j<=8;j++) {
			int d=i*i+j*j;
			if (d>72) continue;
			boolean hours=i==0 || j==0 || Math.abs(i)==Math.abs(j);
			Block face=d>54 ? OAK : d>42 ? c.trim : hours && d>=25 ? c.lamp : Blocks.SMOOTH_SANDSTONE;
			c.box(x+i,y+j,z-1,x+i,y+j,z,face);
		}
		c.line(x,y,z+1,x-3,y+2,z+1,OAK);
		c.line(x,y,z+1,x+2,y+5,z+1,OAK);
		c.put(x,y,z+1,c.trim);
	}

	private void balcony(int x,int y,int z,int r) {
		c.box(x-r,y,z,x+r,y,z+4,OAK);
		c.box(x-r,y+2,z+4,x+r,y+2,z+4,Blocks.SPRUCE_SLAB);
		for (int i=-r;i<=r;i+=2) c.put(x+i,y+1,z+4,Blocks.DARK_OAK_FENCE);
		for (int i=-r;i<=r;i+=6) {
			c.line(x+i,y-5,z,x+i,y-1,z+4,BEAM);
			c.put(x+i,y+3,z+4,Blocks.LANTERN);
		}
	}

	private void standard(int x,int z,int y) {
		c.box(x-2,y,z-1,x+2,y,z,OAK);
		for (int i=-2;i<=2;i++) {
			int tip=y-13+Math.abs(i);
			c.box(x+i,tip,z,x+i,y-1,z,CLOTH);
			c.put(x+i,tip+2,z,c.wall);
		}
	}
}
