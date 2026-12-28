package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Sunspire. A high timber-roofed throne hall between two crenellated courts of scholars. */
final class NoonCourt extends CastleStone {
	private static final Block GOLD = Blocks.DYED_TERRACOTTA.yellow();
	private static final Block CLOTH = Blocks.WOOL.yellow();
	private static final Block ASH = Blocks.CUT_SANDSTONE;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;

	NoonCourt(KingdomCanvas c) { super(c); }

	@Override void build() {
		paving(31,-59,24,Blocks.ANDESITE);
		hall();
		apse();
		new SunspireFront(c).build();
		for (int s : SIDES) {
			library(s);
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
			c.box(29*s,1,-58,31*s,39,19,Blocks.SMOOTH_SANDSTONE);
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
			c.box(11*s,1,17,31*s,41,20,Blocks.SMOOTH_SANDSTONE);
			post(11*s,21,0,18,Blocks.POLISHED_ANDESITE);
			lancet(17*s,9,19,false,3,17,c.glass,ASH);
			lancet(17*s,31,19,false,3,14,c.glass,ASH);
			standard(22*s,21,26);
		}
		c.box(-31,1,-59,31,39,-57,Blocks.SMOOTH_SANDSTONE);
		for (int x=-24;x<=24;x+=12) lancet(x,8,-58,false,4,25,c.glass,Blocks.POLISHED_ANDESITE);
		c.box(-11,26,17,11,41,20,Blocks.SMOOTH_SANDSTONE);
		arch(0,15,21,11,false,ASH);
		arch(0,15,18,11,false,OAK);
		for (int z=-57;z<=15;z+=12) {
			c.box(-30,31,z-1,30,32,z+1,OAK);
			for (int s : SIDES) {
				// Tied rafters meet both the ceiling and the ridge through a central king post.
				for (int i=1;i<=24;i++) {
					int h=70-39*i/24;
					c.box(i*s,h-2,z,i*s,h,z,BEAM);
					c.box(i*s,h,z,i*s,h+1,z,OAK);
				}
				c.box(13*s,33,z,13*s,49,z,BEAM);
			}
			c.box(0,68,z,0,81,z,BEAM);
			chandelier(0,31,z,11);
		}
		// Leaded lancets pass through both faces of the gable.
		for (int x=-34;x<=34;x++) {
			int d=Math.abs(x), y=82-(d*3)/2;
			if (y>=39) {
				c.box(x,39,17,x,y,19,d%7==0 ? ASH : Blocks.SMOOTH_SANDSTONE);
				c.box(x,39,-59,x,y,-57,Blocks.SMOOTH_SANDSTONE);
			}
			c.box(x,y,-63,x,y+2,24,d>27 ? Blocks.STRIPPED_SPRUCE_WOOD : GOLD);
			c.box(x,y-2,23,x,y+3,24,OAK);
			for (int z=-59;z<=21;z+=16) c.box(x,y-1,z,x,y+3,z,BEAM);
			if (d<=1) c.box(x,83,-63,x,85,24,OAK);
		}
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
		// Bed the two north ribs in the library roof.
		for (int x : new int[]{56,68}) {
			c.box(x*s,21,-49,x*s,22,-48,Blocks.CUT_SANDSTONE);
			c.box(x*s,21,-50,x*s,21,-47,ASH);
		}
		c.box(48*s,21,21,81*s,22,22,ASH);
		c.box(81*s,21,-50,81*s,22,21,ASH);
		for (int z=-48;z<=20;z+=4) c.box(81*s,23,z,81*s,24,z+1,STONE);
		for (int x=49;x<=80;x+=4) c.box(x*s,23,21,(x+1)*s,24,22,STONE);
		for (int x=55;x<=79;x+=12) standard(x*s,23,19);
		// A sandstone path in the roof keeps the reading gallery legible
		// from the top of the steps. The sun inlay repeats between bays.
		for (int z=-41;z<=12;z++) {
			int phase=Math.abs(Math.floorMod(z,10)-5);
			for (int u=-3;u<=3;u++) {
				int d=Math.abs(u);
				Block tile=d==3 ? BEAM : d==2 ? ASH : d+phase==0 ? c.lamp :
						d+phase==1 ? GOLD : Blocks.SMOOTH_SANDSTONE;
				c.put((63+u)*s,20,z,tile);
			}
		}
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
				c.box(72*s,21,z+1,72*s,23,z+3,Blocks.BOOKSHELF);
				c.box(72*s,24,z+1,72*s,24,z+3,Blocks.SPRUCE_SLAB);
				c.put(70*s,22,z+6,z%20==0 ? Blocks.POTTED_DANDELION : Blocks.POTTED_OAK_SAPLING);
				c.put(70*s,22,z+2,Blocks.FLOWER_POT);
				for (int i=3;i<=5;i++) c.stair(67*s,21,z+i,Blocks.SPRUCE_STAIRS,
						s==1 ? Direction.WEST : Direction.EAST);
			}
		}
		for (int x=-9;x<=9;x++) {
			int y=37-Math.abs(x);
			c.box((65+x)*s,y,-43,(65+x)*s,y+1,13,x%8==0 ? OAK : GOLD);
			for (int z=-42;z<=12;z+=18) c.box((65+x)*s,y-1,z,(65+x)*s,y+2,z,OAK);
		}
		// The library stair enters beside the bell tower, then cuts through
		// the cornice at the top. The outer two treads rest on an open gallery.
		c.box(46*s,0,20,54*s,0,21,ASH);
		c.box(46*s,1,20,54*s,4,21,Blocks.AIR);
		c.box(46*s,5,20,53*s,5,21,BEAM);
		c.put(51*s,5,20,c.lamp);
		c.box(46*s,19,-1,48*s,20,-1,STONE);
		for (int i=1;i<=20;i++) {
			c.box(46*s,i+1,20-i,49*s,i+4,20-i,Blocks.AIR);
			if (i>1) c.box(46*s,1,20-i,49*s,i-1,20-i,ASH);
			for (int x=46;x<=49;x++) c.stair(x*s,i,20-i,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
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
