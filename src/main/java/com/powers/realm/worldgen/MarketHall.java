package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The sale floor is open to the cart lane. A stepped roof lights the middle from
 * above and leaves the service alleys open behind the produce stands. */
final class MarketHall {
	private MarketHall() {}

	static void build(KingdomLot p,int style) {
		var m=HouseStyle.of(p);
		int city=p.c.index;
		boolean cloth=city==1 || city==2;
		boolean garden=city==3 || city==6;
		int end=style%3==0 ? 18 : 6;
		Block paving=city==4 ? Blocks.SPRUCE_PLANKS : cloth ? Blocks.CUT_SANDSTONE : m.foot();
		for (int z=-23;z<=23;z++) {
			if (!p.near(-7,z,7,z)) continue;
			for (int x=-7;x<=7;x++) {
				int wear=RealmLandscape.hash(x+style,z);
				int a=Math.abs(x);
				p.put(x,0,z,a==6 ? m.post() : a==3 || a==0 && z%6==0 ? m.timber() :
						a<=2 && wear%13<3 ? Blocks.GRAVEL : paving);
			}
		}
		for (int s:CrownLandmarks.SIDES) {
			int turn=s>0 ? 1 : 3;
			// One side contains the tally office and the other a raised bank of stock.
			boolean office=(style%2==0)==(s>0);
			for (int z=-12;z<end;z+=12) {
				int key=style+z+31+s;
				if (z==-12 && office) {
					KingdomBuildings.house(p.at(14*s,-13,turn),6,6,city==0 || city==5 ? 3 : 2,key);
				} else {
					KingdomCourts.stall(p.at(10*s,z,turn),key);
					MarketWares.stock(p.at(18*s,z,turn),s,key+1);
				}
			}
			if (end==6) {
				if (office) KingdomCourts.tree(p,14*s,15,style+s+8,6);
				else KingdomCourts.stall(p.at(12*s,14,turn),style+6);
			}
			p.box(s*6,10,-19,s*6,10,end+1,m.post());
			for (int z=-18;z<=end;z+=12) {
				var bay=p.at(0,z,0);
				bay.box(s*6,1,0,s*6,2,0,m.foot());
				bay.box(s*6,3,0,s*6,11,0,m.post());
				bay.box(s*6,8,-1,s*6,9,1,m.timber());
				bay.corbel(s*5,8,0,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				bay.box(s*5,9,0,s*5,10,0,m.post());
				bay.corbel(s*4,9,0,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				bay.box(s*6,11,-1,s*6,11,1,m.timber());
				bay.box(s*4,6,0,s*4,8,0,Blocks.IRON_CHAIN);
				bay.hanging(s*4,5,0);
				if (garden) {
					bay.box(s*6,8,-2,s*6,11,-2,Blocks.FLOWERING_AZALEA_LEAVES);
					bay.box(s*6,10,-4,s*6,11,-2,city==6 ? Blocks.CHERRY_LEAVES : Blocks.AZALEA_LEAVES);
				}
			}
		}
		if (!p.near(-8,-20,8,end+2)) return;
		if (cloth) awnings(p,end,m);
		else {
			for (int z=-18;z<=end;z+=12) truss(p.at(0,z,0),m,garden);
			for (int x=-8;x<=8;x++) {
				int a=Math.abs(x), h=13+Math.max(0,6-a);
				if (a>=3) {
					p.box(x,h-1,-19,x,h-1,end+1,a==8 ? m.post() : m.roof());
					for (int z=-19;z<=end+1;z++) {
						if (a>6) p.put(x,h,z,m.ridge());
						else p.stair(x,h,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
					}
				} else {
					p.box(x,h-1,-19,x,h-1,end+1,a==0 ? m.post() : garden ? p.c.glass : Blocks.GLASS);
					if (a==0) p.box(0,h,-19,0,h,end+1,m.ridge());
				}
			}
			lintel(p.at(0,end+1,0),m);
			lintel(p.at(0,-19,2),m);
		}
	}

	private static void lintel(KingdomLot p,HouseStyle m) {
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x), h=18-a;
			p.box(x,11,0,x,h,0,m.upper());
			p.box(x,h,0,x,h+1,0,m.post());
			if (a==0 || a==4) p.box(x,11,1,x,h-1,1,m.post());
			else if (a<=3) {
				p.box(x,12,0,x,h-1,0,p.c.glass);
				p.corbel(x,h-1,1,m.stair(),x<0 ? Direction.WEST : Direction.EAST);
			}
		}
		p.box(-6,10,1,6,10,1,m.post());
		p.box(-1,8,1,1,11,1,p.cloth());
		p.put(0,9,1,m.timber());
		p.put(0,7,1,p.cloth());
	}

	private static void truss(KingdomLot p,HouseStyle m,boolean planted) {
		p.box(-6,10,0,6,10,0,m.post());
		p.box(0,11,0,0,18,0,m.post());
		p.box(-3,14,0,3,14,0,m.timber());
		for (int s:CrownLandmarks.SIDES) {
			p.line(6*s,11,0,0,17,0,m.post());
			p.line(0,11,0,3*s,14,0,m.timber());
			if (planted) p.box(s*3,9,-1,s*4,10,0,Blocks.OAK_LEAVES);
		}
		p.put(0,9,0,Blocks.IRON_CHAIN);
		p.hanging(0,8,0);
	}

	private static void awnings(KingdomLot p,int end,HouseStyle m) {
		// Roped shade panels dip towards their centres. A gap between each pair admits light.
		for (int z=-18;z<=end;z+=12) {
			p.box(-6,13,z,6,13,z,m.post());
			for (int s:CrownLandmarks.SIDES) p.box(6*s,11,z,6*s,14,z,m.post());
			if (z>=end) continue;
			for (int i=0;i<=10;i++) {
				int h=13-Math.min(i,10-i)/2;
				for (int x=-6;x<=6;x++) {
					Block fabric=(Math.abs(x)==4 || i==1 || i==9) ? Blocks.WOOL.white() : p.cloth();
					p.put(x,h+(Math.abs(x)>=5 ? 1 : 0),z+i,fabric);
				}
			}
			p.box(0,9,z+5,0,10,z+5,Blocks.IRON_CHAIN);
			p.hanging(0,8,z+5);
		}
	}
}
