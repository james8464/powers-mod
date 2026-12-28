package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The wheelwrights sell the same movement to seven cities. Each guild set its own
 * crossing out in WorldEdit. The bell, face, counterweights and lanterns are fitted here. */
final class HoursGate {
	private HoursGate() {}

	private static final String[] ARCHES={"portcullis","silkroad","meridian","greenway","breakwater","sidereal","swallow"};
	private static final byte[][] CUTS=load();

	private static byte[][] load() {
		byte[][] out=new byte[ARCHES.length][];
		for(int i=0;i<out.length;i++) out[i]=StoneAtlas.read(ARCHES[i],49,63,19,
				"air","stone_bricks","tuff_bricks","smooth_sandstone","dark_oak_wood[axis=y]",
				"deepslate_tiles","sea_lantern","gilded_blackstone");
		return out;
	}

	static void build(KingdomLot p) {
		var c=p.c;
		Block stone=switch(c.index) {
			case 1 -> Blocks.CUT_SANDSTONE;
			case 2 -> Blocks.SMOOTH_QUARTZ;
			case 3 -> Blocks.STRIPPED_SPRUCE_WOOD;
			case 4 -> Blocks.PRISMARINE_BRICKS;
			case 5 -> Blocks.DEEPSLATE_BRICKS;
			case 6 -> Blocks.STRIPPED_CHERRY_WOOD;
			default -> Blocks.STONE_BRICKS;
		};
		Block trim=switch(c.index) {
			case 0 -> Blocks.POLISHED_ANDESITE;
			case 3 -> Blocks.STRIPPED_OAK_WOOD;
			case 5 -> Blocks.POLISHED_TUFF;
			case 6 -> Blocks.CALCITE;
			default -> c.trim;
		};
		Block[] palette={Blocks.AIR,stone,c.base,trim,Blocks.DARK_OAK_WOOD,c.roof,c.lamp,c.accent};
		byte[] shape=CUTS[c.index];
		for(int u=-24;u<=24;u++) for(int v=-9;v<=9;v++) {
			if(!p.near(u,v,u,v)) continue;
			int cell=(v+9)*49+u+24;
			for(int h=1;h<=63;h++,cell+=49*19) {
				int id=shape[cell];
				if(id>0) p.put(u,h,v,palette[id]);
			}
		}
		for(int side=0;side<=2;side+=2) {
			KingdomLot f=p.at(0,0,side);
			int hand=side==0 ? 1 : -1;
			switch(c.index) {
				case 0 -> GateCraft.watch(f,hand);
				case 1 -> GateCraft.silk(f,hand);
				case 2 -> GateCraft.sun(f);
				case 3 -> GateCraft.bough(f);
				case 4 -> GateCraft.harbour(f,hand);
				case 5 -> GateCraft.eclipse(f,hand);
				default -> GateCraft.cranes(f);
			}
			dial(f);
		}
		int ridge=switch(c.index) {
			case 0 -> 42;
			case 1 -> 35;
			case 2 -> 54;
			case 3 -> 42;
			case 4 -> 40;
			case 5 -> 54;
			default -> 40;
		};
		if(c.index==5) {
			// The spar lands on the upper rim, keeping the crescent visible.
			p.box(-1,54,-1,1,55,1,c.trim);
		} else cupola(p,ridge);
		p.box(0,61,0,0,66,0,Blocks.DARK_OAK_FENCE);
		p.put(0,67,0,Blocks.GOLD_BLOCK);
		for(int i=1;i<=7;i++) {
			int y=i<4 ? 66 : 65;
			p.box(i,y-2,0,i,y,0,p.cloth());
			p.put(i,y-1,0,i==3 ? Blocks.GOLD_BLOCK : Blocks.WOOL.white());
		}
		if(c.index==5) p.box(0,56,0,0,60,0,Blocks.POLISHED_BLACKSTONE_WALL);
		GateQuarters.furnish(p);
	}

	private static void dial(KingdomLot p) {
		var c=p.c;
		for(int a=-8;a<=8;a++) for(int b=-8;b<=8;b++) {
			int r=a*a+b*b;
			if(r>64) continue;
			int y=25+b;
			int cut=StoneAtlas.clock(a+17,24+b,8);
			Block rim=c.index==1 || c.index==4 ? Blocks.CUT_COPPER.waxed().weathered() : c.trim;
			if(r>=49) {
				p.box(a,y,3,a,y,7,r>=57 ? c.base : rim);
				if(a==0 || b==0 || Math.abs(a)==Math.abs(b)) p.put(a,y,8,c.accent);
			} else {
				p.box(a,y,3,a,y,6,Blocks.STRIPPED_DARK_OAK_WOOD);
				if(cut==8 || r>=27 && r<=38 && (a*b==0 || Math.abs(a)==Math.abs(b)))
					p.put(a,y,6,c.lamp);
				if(r>=41) p.put(a,y,7,Blocks.GILDED_BLACKSTONE);
			}
		}
		int hour=c.index+1;
		double theta=hour*Math.PI/6;
		p.line(0,25,7,(int)Math.round(4*Math.sin(theta)),25+(int)Math.round(4*Math.cos(theta)),7,Blocks.GOLD_BLOCK);
		p.box(0,25,7,0,30,7,Blocks.GOLD_BLOCK);
		p.put(0,25,8,c.lamp);
		p.box(-7,17,6,7,17,7,c.trim);
		for(int a=-6;a<=6;a+=3) {
			p.corbel(a,16,6,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			if(a==0) p.hanging(a,15,6);
		}
	}

	private static void cupola(KingdomLot p,int y) {
		var c=p.c;
		int span=c.index==2 ? 3 : c.index==4 ? 4 : 5;
		int sill=y+1;
		for(int t=0;t<4;t++) {
			var g=p.at(0,0,t);
			g.box(-span,sill-1,span-1,span,sill,span,c.base);
			g.box(-span,sill+1,span,span,sill+1,span,c.trim);
			g.box(span-1,sill+1,span-1,span,54,span,Blocks.DARK_OAK_WOOD);
			for(int a=-span+2;a<=span-2;a++) g.across(a,sill+2,span,Blocks.DARK_OAK_FENCE);
			for(int s:new int[]{-1,1}) {
				g.line(s*(span-1),51,span,s,54,span,c.trim);
				g.put(s*(span-1),53,span+1,c.accent);
			}
			g.box(-span,54,span,span,54,span,c.timber);
		}
		p.box(-span,y-1,-span,span,sill,span,c.timber);
		p.box(-1,53,-1,1,54,1,Blocks.RAW_GOLD_BLOCK);
		p.box(-2,52,-2,2,52,2,Blocks.GOLD_BLOCK);
		p.put(0,51,0,c.lamp);
		int[][] caps={{6,5,4,3,2,1},{5,6,6,5,3,2},{5,5,4,3,3,2},{7,5,4,3,2,1},{5,5,5,4,3,2},{},{7,5,4,4,3,2}};
		for(int i=0;i<6;i++) {
			int r=caps[c.index][i];
			for(int a=-r;a<=r;a++) for(int b=-r;b<=r;b++) {
				boolean round=c.index==1 || c.index==4 || c.index==2;
				if(round && a*a+b*b>r*r+r) continue;
				int h=55+i+(i==0 && !round && Math.abs(a*b)>r*(r-2) ? 1 : 0);
				Block cover=c.index==1 ? Blocks.CUT_COPPER.waxed().weathered() : c.roof;
				p.put(a,h,b,a*b==0 && round ? c.accent : cover);
			}
		}
	}
}
