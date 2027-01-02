package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The last stroke has sheared the crown off its axle. Both hands stopped short of twelve. */
final class FractureClock {
	private static final Block RIB=Blocks.POLISHED_BASALT, ASH=Blocks.DEEPSLATE_BRICKS;
	private static final Block INK=Blocks.POLISHED_BLACKSTONE, SHADE=Blocks.DEEPSLATE_TILES;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PATINA=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block FIRE=Blocks.STAINED_GLASS.orange();
	private static final int[] SIDES={-1,1};
	private static final int[] TEETH={222,237,211,225};

	private FractureClock() {}

	static void paint(KingdomCanvas c) {
		if (c.index!=5 || !c.near(16,-21,54,21)) return;
		for (int face=0;face<4;face++) {
			var p=new KingdomLot(c,35,0,face);
			if (!p.near(-12,0,12,15)) continue;
			foot(p,face);
			bay(p,105,139,8);
			course(p,143,10);
			p.box(-9,146,9,9,172,10,ASH);
			for (int u:new int[]{-10,10}) {
				p.box(u,145,9,u,173,11,RIB);
				p.box(u,150,12,u,169,12,Blocks.POLISHED_TUFF);
				p.put(u,149,12,BOSS);
				p.put(u,170,12,BOSS);
			}
			face(p);
			course(p,175,11);
			crown(p,face);
		}
		var west=new KingdomLot(c,35,0,1);
		gear(west,8,133,14,10,false);
		gear(west,-6,122,14,6,true);
		chain(west,-14,142,5);
		var north=new KingdomLot(c,35,0,2);
		gear(north,-9,191,13,9,true);
		chain(north,14,175,8);
		chain(new KingdomLot(c,35,0,3),10,106,6);
	}

	private static void foot(KingdomLot p,int side) {
		// Ragged skirts cut across the courses below the lowest gallery.
		for (int u=-7;u<=7;u++) {
			int cut=74+side*3+Math.abs(u-2)+Math.floorMod(u*7+side,5);
			int d=7-Math.max(0,Math.abs(u)-4);
			p.box(u,cut,d-2,u,100,d,Math.abs(u)==4?RIB:SHADE);
			if (Math.abs(u)<3) {
				p.box(u,cut+3,d,u,98,d,Blocks.SHROOMLIGHT);
				p.box(u,cut+3,d+1,u,98,d+1,FIRE);
			}
			if (u==-4 || u==4) p.box(u,cut-4,d+1,u,99,d+1,Blocks.POLISHED_TUFF);
		}
		course(p,101,8);
	}

	private static void course(KingdomLot p,int y,int r) {
		p.box(-r+1,y-3,r-2,r-1,y+2,r,INK);
		p.box(-r,y-2,r-1,r,y-2,r+1,Blocks.POLISHED_TUFF);
		p.box(-r,y,r,r,y,r+1,BRONZE);
		p.box(-r-1,y+1,r-1,r+1,y+1,r+2,ASH);
		p.box(-r,y+2,r,r,y+2,r+1,Blocks.DEEPSLATE_TILE_SLAB);
		for (int u=-r+1;u<r;u+=3) {
			p.corbel(u,y-3,r+1,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
			p.put(u,y,r+1,BOSS);
		}
	}

	private static void bay(KingdomLot p,int y,int top,int r) {
		p.box(-r,y-2,r-1,r,top+1,r,ASH);
		for (int s:SIDES) {
			int u=s*(r-1);
			p.box(u-s,y-2,r,u+s,top+1,r+1,INK);
			p.box(u,y-2,r+2,u,top+1,r+2,RIB);
			p.box(u,y+3,r+3,u,top-3,r+3,Blocks.POLISHED_TUFF);
			p.put(u,y+2,r+3,BOSS);
			p.put(u,top-2,r+3,PATINA);
			for (int w=-1;w<=1;w++) {
				int x=s*3+w,h=top-2-2*Math.abs(w);
				p.box(x,y,r,x,h,r,Blocks.SHROOMLIGHT);
				p.box(x,y,r+1,x,h,r+1,FIRE);
				p.put(x,y+4,r+2,BRONZE);
				p.put(x,h+1,r+1,Blocks.POLISHED_TUFF);
			}
			p.box(s,y-2,r+1,s,top-3,r+1,RIB);
			p.line(s,top-3,r+2,s*3,top-1,r+2,Blocks.STONE_BRICKS);
			p.line(s*5,top-3,r+2,s*3,top-1,r+2,Blocks.STONE_BRICKS);
		}
		p.box(0,y-2,r+1,0,top+1,r+2,SHADE);
	}

	private static void face(KingdomLot p) {
		int y=159;
		for (int u=-10;u<=10;u++) for (int h=-10;h<=10;h++) {
			int r=u*u+h*h;
			if (r>110) continue;
			int depth=r>92?11:r>78?12:11;
			p.put(u,y+h,depth,r>92?INK:r>78?BRONZE:r>65?SHADE:
					r<16?Blocks.SEA_LANTERN:Blocks.PEARLESCENT_FROGLIGHT);
			if (r>65 && r<=78) p.put(u,y+h,12,PATINA);
		}
		for (int i=0;i<12;i++) {
			double angle=i*Math.PI/6;
			int x=(int)Math.round(7*Math.sin(angle)),h=(int)Math.round(7*Math.cos(angle));
			p.put(x,y+h,12,INK);
			if (i%3==0) {
				p.put(x*6/7,y+h*6/7,12,INK);
				p.put(x*9/7,y+h*9/7,13,Blocks.GOLD_BLOCK);
			}
		}
		p.line(0,y,13,1,y+7,13,INK);
		p.line(0,y,13,4,y+3,13,INK);
		p.put(0,y,14,BOSS);
	}

	private static void crown(KingdomLot p,int side) {
		int high=TEETH[side];
		bay(p,179,197,8);
		for (int u=-8;u<=8;u++) {
			int torn=201+(8-Math.abs(u))*2+Math.floorMod(u*5+side,7)-side*3;
			for (int y=198;y<=torn;y++) {
				int r=8-(y-198)/4;
				if (Math.abs(u)>r) break;
				p.put(u,y,r,Math.abs(u)==r?RIB:Math.abs(u)==r-1?PATINA:SHADE);
			}
		}
		// One corner survives each turn. Only the west needle still carries its finial.
		p.box(7,177,7,10,high-15,10,ASH);
		p.box(8,182,8,10,high-10,10,RIB);
		p.box(8,high-13,8,10,high-12,10,PATINA);
		p.box(8,high-11,8,10,high-11,10,Blocks.OCHRE_FROGLIGHT);
		p.box(9,high-10,9,9,high-1,9,INK);
		p.put(9,high,9,side==1?Blocks.GOLD_BLOCK:Blocks.POLISHED_TUFF);
	}

	private static void gear(KingdomLot p,int x,int y,int z,int radius,boolean broken) {
		if (!p.near(x-radius,z-4,x+radius,z+2)) return;
		for (int i=-radius;i<=radius;i++) for (int j=-radius;j<=radius;j++) {
			int r=i*i+j*j;
			if (r>radius*radius || broken && j>2 && i>0) continue;
			boolean tooth=Math.cos(16*Math.atan2(j,i))>0;
			if (r>(radius-1)*(radius-1) && !tooth) continue;
			boolean rim=r>=(radius-3)*(radius-3);
			if (!rim && i!=0 && j!=0 && Math.abs(i)!=Math.abs(j)) continue;
			int plane=z+Math.floorDiv(i+2,5);
			p.put(x+i,y+j,plane,rim?BRONZE:PATINA);
			p.put(x+i,y+j,plane-1,INK);
			if (r<=4) p.put(x+i,y+j,z+1,BOSS);
		}
		p.box(x,y,8,x,y,z+2,Blocks.POLISHED_BASALT);
	}

	private static void chain(KingdomLot p,int x,int y,int count) {
		if (!p.near(x-3,7,x+3,13)) return;
		p.box(x,y,8,x-Integer.signum(x)*6,y+1,10,INK);
		p.put(x,y,11,BOSS);
		for (int i=0;i<count;i++) for (int j=-4;j<=4;j++) for (int k=-2;k<=2;k++) {
			if (Math.abs(j)+Math.abs(k)>5 || Math.abs(j)<4 && Math.abs(k)<2) continue;
			p.put(x+(i%2==0?k:0),y-3-6*i+j,10+(i%2==0?0:k),Math.abs(j)==4?RIB:INK);
		}
	}
}
