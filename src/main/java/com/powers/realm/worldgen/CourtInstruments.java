package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Kiln fittings, quay machinery and sky instruments on the off-road courts. */
final class CourtInstruments {
	private CourtInstruments() {}

	// The iron shop has a raised draft hood, the assay furnace has two
	// smaller flues and the bell founder hangs his mould from a jib.
	static void chargingFloor(KingdomLot p,int style) {
		int shop=style%3,h=22+Math.floorMod(style*7+p.c.index,11);
		int neck=style%2==0 ? 1 : -1;
		var m=HouseStyle.of(p);
		var iron=Blocks.POLISHED_BLACKSTONE_BRICKS;
		var copper=Blocks.CHISELED_COPPER.waxed().exposed();
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,8,7,5*s,12,7,m.post());
			p.corbel(5*s,11,8,m.stair(),Direction.NORTH);
			p.put(5*s,12,8,copper);
			if (shop==0) {
				p.box(neck+s*2,h,0,neck+s*2,h+4,0,iron);
				for (int x=0;x<=3;x++) {
					int y=h+5-x/2;
					p.box(neck+x*s,y,-3,neck+x*s,y,3,m.roof());
					p.box(neck+x*s,y+1,-3,neck+x*s,y+1,3,m.ridge());
				}
				p.put(neck+s*2,h+2,0,Blocks.COPPER_GRATE.waxed().exposed());
			} else if (shop==1) {
				int x=neck+2*s,top=h+(s<0?4:8);
				for(int a=-1;a<=1;a++) for(int b=-1;b<=1;b++) {
					if (a==0 && b==0) continue;
					p.box(x+a,h,b,x+a,top,b,Blocks.BRICKS);
					p.put(x+a,top-1,b,iron);
					p.put(x+a,top+1,b,Blocks.BRICK_SLAB);
				}
			} else {
				p.box(4*s,9,4,4*s,16,4,m.post());
				p.box(4*s,15,4,4*s,16,9,m.timber());
				p.put(4*s,16,9,copper);
			}
		}
		if (shop==2) {
			p.box(-4,15,9,4,15,9,iron);
			p.box(0,10,9,0,14,9,Blocks.IRON_CHAIN);
			p.box(-1,8,9,1,9,9,copper);
			p.box(-2,7,9,2,7,9,Blocks.CUT_COPPER.waxed().exposed());
			p.put(0,6,9,Blocks.POLISHED_BLACKSTONE_WALL);
		}
		p.box(-2,5,8,2,5,8,iron);
		p.put(0,5,9,copper);
		p.workstation(-4,1,8,shop==0 ? Blocks.SMITHING_TABLE : shop==1 ? Blocks.BLAST_FURNACE : Blocks.BELL);
		p.put(4,1,8,shop==0 ? Blocks.WATER_CAULDRON : shop==1 ? Blocks.RAW_IRON_BLOCK : Blocks.CLAY);
	}

	static void quayCrane(KingdomLot p,int rig) {
		var m=HouseStyle.of(p);
		Block copper=Blocks.CHISELED_COPPER.waxed().exposed();
		int pivot=rig==1 ? 16 : rig==4 ? 9 : 12;
		int reach=rig==2 ? 9 : 11;
		p.box(-2,1,-2,2,2,2,m.foot());
		p.box(-1,3,-1,1,pivot,1,m.post());
		p.box(-2,4,-2,2,4,2,m.timber());
		p.box(-2,pivot-2,-2,2,pivot-2,2,m.timber());
		// A low loading derrick over the deck or a raised jib for tall cargo.
		int tip=0;
		for(int i=-5;i<=reach;i++) {
			int rise=rig==0 ? i/3 : rig==2 ? i/2 : rig==4 ? (i+4)/4 : 0;
			tip=pivot+rise;
			p.box(0,tip-1,i,0,tip,i,m.post());
			if (i>0 && i<=7) p.box(0,pivot-8+i,i,0,pivot-7+i,i,m.timber());
			if (i%3==0) p.put(0,tip,i,copper);
		}
		for(int s:CrownLandmarks.SIDES) {
			for(int u=-3;u<=3;u++) for(int y=-3;y<=3;y++) {
				int r=u*u+y*y;
				if (r>=5 && r<=11 || y==0 || u==0)
					p.put(2*s,7+y,u,r>=5 ? m.post() : m.timber());
			}
			p.put(3*s,7,0,copper);
		}
		p.box(-1,pivot-5,-4,1,pivot-1,-3,m.foot());
		p.put(0,pivot+1,0,p.c.lamp);
		p.box(0,7,reach,0,tip-2,reach,Blocks.IRON_CHAIN);
		Block load=switch(rig) {
			case 0 -> Blocks.HAY_BLOCK;
			case 1 -> Blocks.CLAY;
			case 2 -> Blocks.BRICKS;
			case 3 -> p.cloth();
			default -> Blocks.STRIPPED_OAK_WOOD;
		};
		p.box(-1,4,reach-1,1,4,reach+1,m.timber());
		p.box(-1,5,reach-1,1,6,reach+1,load);
		p.box(-5,1,-5,-3,2,-1,load);
		p.workstation(-3,1,0,rig==3 ? Blocks.LOOM : Blocks.CARTOGRAPHY_TABLE);
	}

	static void observatory(KingdomLot p,HouseStyle m,int style) {
		if (!p.near(-10,-10,10,10)) return;
		for (int x=-10;x<=10;x++) for (int z=-10;z<=10;z++) {
			int r=x*x+z*z;
			if(r>=76 && r<=95) p.put(x,0,z,x*z==0 ? p.c.lamp : m.foot());
			if(r<=14) p.put(x,1,z,r>=8 ? m.slab() : m.foot());
		}
		p.box(-1,1,-1,1,3,1,m.post());
		p.box(-1,2,-1,1,2,1,Blocks.CHISELED_COPPER.waxed().exposed());
		if (p.c.index==6) {
			if (style%2==0) crescent(p,m);
			else lantern(p,m);
		} else if (style%5==1) spyglass(p,m);
		else meridian(p,m,style%5==2);
	}

	// The lens hood and eyepiece are separate bands. The bore climbs on a
	// single axis and sits between bronze trunnions on the timber cradle.
	private static void spyglass(KingdomLot p,HouseStyle m) {
		Block brass=Blocks.CUT_COPPER.waxed().exposed();
		for(int s:CrownLandmarks.SIDES) {
			p.box(-1,1,s*3,1,11,s*3,m.post());
			p.box(-1,10,s*3,1,12,s*2,brass);
			p.put(0,11,4*s,p.c.lamp);
		}
		for(int x=-9;x<=9;x++) {
			int y=11+Math.floorDiv(x,3);
			int r=x<=-7 ? 1 : x<1 ? 2 : x<6 ? 3 : 4;
			for(int a=-r;a<=r;a++) for(int b=-r;b<=r;b++) {
				int d=a*a+b*b;
				if(d>r*r+r) continue;
				Block rim=x==-9 || x==-6 || x==0 || x==6 || x==9 ? brass : m.roof();
				if (x==9 && d<=r*r-r) rim=Blocks.STAINED_GLASS.lightBlue();
				if (x==8 && d<=r*r-r) rim=d<5 ? p.c.lamp : Blocks.LAPIS_BLOCK;
				p.put(x,y+a,b,rim);
			}
		}
	}

	// The arc needs full courses at both vertical ends. Sampling points
	// around a circle left holes and visibly detached blocks on the diagonals.
	private static void meridian(KingdomLot p,HouseStyle m,boolean binary) {
		Block bronze=Blocks.CUT_COPPER.waxed().exposed();
		int r=binary ? 9 : 8,y=r+4;
		p.box(0,3,0,0,y,0,m.post());
		for(int x=-r;x<=r;x++) {
			int a=Math.abs(x),high=CrownLandmarks.chord(r,a);
			int low=a==r ? 0 : CrownLandmarks.chord(r,a+1);
			for(int s:CrownLandmarks.SIDES) {
				p.box(x,y+s*low,0,x,y+s*high,0,bronze);
				p.box(x,y+x/3,s*low,x,y+x/3+1,s*high,m.timber());
				if(a==0 || a==r) p.put(x,y+s*high,0,p.c.lamp);
			}
			p.put(x,y,0,a%4==0 ? bronze : m.post());
		}
		for(int u=-3;u<=3;u++) for(int z=-3;z<=3;z++) {
			int distance=10-u*u-z*z;
			if(distance<0) continue;
			int h=(int)Math.sqrt(distance);
			p.box(u-(binary ? 3 : 0),y-h,z,u-(binary ? 3 : 0),y+h,z,
					Math.abs(u-z)<2 ? p.c.lamp : p.c.glass);
			if(binary && distance>=5) {
				h=(int)Math.sqrt(distance-5);
				p.box(5+u,y-h,z,5+u,y+h,z,z==0 ? Blocks.GOLD_BLOCK : Blocks.STAINED_GLASS.orange());
			}
		}
	}

	private static void crescent(KingdomLot p,HouseStyle m) {
		p.box(-2,3,0,1,5,0,m.post());
		for (int x=-9;x<=9;x++) for (int y=-9;y<=9;y++) {
			int outer=x*x+y*y,inner=(x-4)*(x-4)+(y-2)*(y-2);
			if (outer>90 || inner<65) continue;
			Block stone=outer>72 ? m.post() : inner<79 ? p.c.lamp : Blocks.CHERRY_PLANKS;
			p.box(x,13+y,-1,x,13+y,1,stone);
		}
		p.box(-6,19,-2,4,19,-2,m.post());
		for(int x:new int[]{-3,0,3}) {
			int y=x==0 ? 12 : x>0 ? 15 : 10;
			p.box(x,y+1,-2,x,18,-2,Blocks.IRON_CHAIN);
			p.put(x,y,-2,p.c.lamp);
			p.put(x,y-1,-2,Blocks.CHERRY_PLANKS);
			p.hanging(x,y-2,-2);
		}
	}

	private static void lantern(KingdomLot p,HouseStyle m) {
		for(int s:CrownLandmarks.SIDES) {
			p.box(7*s,0,0,7*s,21,0,m.post());
			p.box(7*s,19,-1,7*s,19,1,m.timber());
			for(int i=0;i<=8;i++) {
				int y=20+Math.max(0,i-5);
				p.box(i*s,y-1,-2,i*s,y,2,m.roof());
				p.box(i*s,y+1,-2,i*s,y+1,2,m.ridge());
				p.put(i*s,y-1,3,m.timber());
			}
			p.box(5*s,15,2,5*s,19,2,Blocks.IRON_CHAIN);
			p.hanging(5*s,14,2);
		}
		p.box(0,4,0,0,19,0,Blocks.IRON_CHAIN);
		for(int y=-6;y<=6;y++) {
			int r=4-y*y/12;
			for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) {
				if(x*x+z*z>r*r+r) continue;
				Block shade=Math.abs(y)>=5 ? m.timber() : x==0 || z==0 ? m.post() : p.c.glass;
				p.put(x,11+y,z,x*x+z*z<4 ? p.c.lamp : shade);
			}
		}
	}
}
