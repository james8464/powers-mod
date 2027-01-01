package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The western repair shed. A glazed roof lantern runs between two banks of steam pipes. */
final class MeridianFoundry {
	private static final Block BRICK=Blocks.BRICKS, ROSE=Blocks.POLISHED_GRANITE, FOOT=Blocks.TUFF_BRICKS;
	private static final Block POST=Blocks.DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block SLATE=Blocks.DEEPSLATE_TILES, RAIL=Blocks.POLISHED_DEEPSLATE;
	private static final Block PIPE=Blocks.CUT_COPPER.waxed().unaffected(), RUST=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed(), GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT, GLASS=Blocks.STAINED_GLASS.yellow();
	private static final int[] SIDES={-1,1};

	private MeridianFoundry() {}

	static void paint(KingdomLot p) {
		if(!p.near(-28,-21,28,21)) return;
		p.box(-24,-3,-18,24,-1,18,FOOT);
		p.box(-24,0,-18,24,0,18,Blocks.OAK_PLANKS);
		for(int s:SIDES) {
			p.box(-24,0,s*16,24,0,s*18,POST);
			p.box(s*23,0,-16,s*24,0,16,POST);
			p.box(-24,0,3*s,24,0,3*s,BEAM);
			side(p.at(0,18*s,s>0?0:2));
			end(p.at(24*s,0,s>0?3:1),s>0);
		}
		for(int x=-16;x<=16;x+=8) bent(p.at(x,0,0));
		roof(p);
		for(int s:SIDES) {
			var duct=p.at(0,10*s,s>0?0:2);
			duct.box(-24,14,0,24,14,0,PIPE);
			for(int x=-24;x<=24;x+=4) {
				duct.put(x,14,0,SEAL);
				duct.put(x,15,0,RAIL);
			}
		}
		// Both chimneys feed the south main through an offset header.
		p.box(-17,13,10,-8,13,10,RUST);
		for(int x=-16;x<=-9;x+=7) {
			p.box(x,13,10,x,13,12,PIPE);
			p.put(x,13,11,SEAL);
			p.box(x,13,14,x,13,17,POST);
		}
		flue(p.at(-16,13,0),38);
		flue(p.at(-9,13,0),32);
	}

	private static void side(KingdomLot p) {
		if(!p.near(-25,-2,25,3)) return;
		p.box(-24,1,0,24,14,0,BRICK);
		p.box(-24,1,0,24,2,1,FOOT);
		p.box(-24,13,0,24,13,1,ROSE);
		for(int x=-24;x<=24;x+=8) {
			p.box(x,-1,-1,x,14,1,POST);
			p.box(x-1,1,1,x+1,3,2,FOOT);
			p.box(x,4,2,x,12,2,ROSE);
			p.box(x,5,3,x,11,3,RUST);
			p.put(x,8,3,SEAL);
			p.corbel(x,13,2,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,3,-2,SEAL);
			p.put(x,4,-2,Blocks.LANTERN);
			if(x<24) window(p.at(x+4,0,0));
		}
	}

	private static void window(KingdomLot p) {
		if(!p.near(-3,-1,3,1)) return;
		p.box(-3,3,1,3,3,1,Blocks.POLISHED_GRANITE_SLAB);
		for(int x=-3;x<=3;x++) {
			int a=Math.abs(x),top=12-a*a/3;
			if(a==3) {
				p.box(x,4,1,x,top,1,ROSE);
				continue;
			}
			for(int y=4;y<top;y++)
				p.put(x,y,0,x==0 || y==7?RAIL:y>=10?GLASS:Blocks.GLASS);
			p.put(x,top,1,a==0?SEAL:ROSE);
			p.put(x,top,0,a==0?LIGHT:ROSE);
		}
		p.box(-2,3,-1,2,3,-1,BEAM);
	}

	private static void end(KingdomLot p,boolean entry) {
		if(!p.near(-18,-2,18,4)) return;
		for(int x=-17;x<=17;x++) {
			int a=Math.abs(x), crown=a<=6?28-a/2:14+(20-a)/2;
			p.box(x,1,0,x,crown,0,BRICK);
			p.box(x,1,0,x,2,1,FOOT);
			p.put(x,crown,1,POST);
			if(a<=5) {
				int arch=10-a*a/6;
				if(entry) {
					p.box(x,1,0,x,arch,1,Blocks.AIR);
					p.box(x,0,0,x,0,4,a==5?RAIL:a==4?SEAL:Blocks.POLISHED_ANDESITE);
					p.box(x,-2,0,x,-1,4,FOOT);
				} else {
					for(int y=3;y<=arch;y++)
						p.put(x,y,0,a%3==0 || y==6?RAIL:GLASS);
				}
				p.box(x,arch+1,1,x,arch+2,1,a==0?SEAL:ROSE);
			}
		}
		for(int s:SIDES) {
			window(p.at(s*12,0,0));
			p.box(6*s,1,1,7*s,13,2,ROSE);
			p.box(6*s,1,2,7*s,3,3,FOOT);
			p.box(6*s,4,3,6*s,10,3,POST);
			p.box(7*s,11,3,7*s,11,4,RUST);
			p.box(7*s,9,4,7*s,10,4,Blocks.IRON_CHAIN);
			p.hanging(7*s,8,4);
			p.box(8*s,1,1,8*s,18,1,POST);
			p.box(8*s,1,2,8*s,15,2,PIPE);
			for(int y=3;y<=15;y+=4) p.put(8*s,y,2,SEAL);
			p.box(16*s,1,1,16*s,14,1,ROSE);
			p.box(9*s,14,1,15*s,14,1,BEAM);
		}
		// A brass escapement on the street side, lit through the workshop wall.
		for(int x=-7;x<=7;x++) for(int y=-7;y<=7;y++) {
			int d=x*x+y*y;
			if(d>49) continue;
			boolean tooth=x==0 || y==0 || Math.abs(x)==Math.abs(y);
			p.put(x,18+y,0,d<29?GLASS:RAIL);
			if(d>=29) p.put(x,18+y,1,d<=38?PIPE:tooth?SEAL:POST);
			if(d>17 && d<=29 && tooth) p.put(x,18+y,1,LIGHT);
		}
		if(entry) {
			p.line(-3,20,2,0,18,2,RAIL);
			p.line(0,18,2,2,14,2,RAIL);
			p.box(0,18,0,0,18,2,SEAL);
			p.put(0,18,3,Blocks.GOLD_BLOCK);
		} else {
			p.box(0,13,0,0,23,0,POST);
			p.box(-5,18,0,5,18,0,POST);
		}
	}

	private static void bent(KingdomLot p) {
		if(!p.near(-1,-17,1,17)) return;
		p.box(0,15,-17,0,15,17,POST);
		for(int s:SIDES) {
			p.line(0,15,16*s,0,21,4*s,BEAM);
			p.box(0,15,6*s,0,20,6*s,POST);
			p.line(0,15,7*s,0,19,12*s,POST);
			p.box(0,14,5*s,0,14,7*s,RUST);
			p.put(0,13,6*s,LIGHT);
		}
		p.box(0,16,0,0,26,0,POST);
		p.put(0,15,0,SEAL);
		p.put(0,14,0,Blocks.IRON_CHAIN);
		p.hanging(0,13,0);
	}

	private static void roof(KingdomLot p) {
		for(int z=-20;z<=20;z++) {
			if(!p.near(-26,z,26,z)) continue;
			int a=Math.abs(z), y=a<=7?29-a/2:14+(20-a)/2;
			if(a>=6) {
				int h=14+(20-a)/2;
				p.box(-26,h,z,26,h,z,a==20?GREEN:SLATE);
				if(a==6) {
					p.box(-23,22,z,23,25,z,Blocks.GLASS);
					for(int x=-24;x<=24;x+=4) p.box(x,21,z,x,26,z,POST);
				}
			}
			if(a<=7) p.box(-26,y,z,26,y,z,a==7?GREEN:SLATE);
			for(int x=-24;x<=24;x+=8) {
				p.put(x,y+1,z,RUST);
				if(a==6 || a==7) p.put(x,15+(20-a)/2,z,RUST);
			}
			for(int s:SIDES) p.put(26*s,y,z,GREEN);
		}
		p.box(-26,30,0,26,30,0,PIPE);
	}

	private static void flue(KingdomLot p,int top) {
		if(!p.near(-2,-2,2,2)) return;
		p.box(-1,13,-1,1,top,1,BRICK);
		for(int y=21;y<top-4;y+=6) {
			p.box(-1,y,-1,1,y,1,RAIL);
			for(int s:SIDES) {
				p.put(s,y,0,SEAL);
				p.put(0,y,s,SEAL);
			}
		}
		p.box(-2,top-3,-2,2,top-3,2,ROSE);
		p.box(-2,top-2,-2,2,top-2,2,Blocks.BRICK_SLAB);
		p.box(-1,top-2,-1,1,top,1,RAIL);
		p.box(0,top-3,0,0,top,0,Blocks.AIR);
	}
}
