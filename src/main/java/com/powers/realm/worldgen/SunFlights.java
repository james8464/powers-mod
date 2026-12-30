package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SunHall.ASH;
import static com.powers.realm.worldgen.SunHall.BOSS;
import static com.powers.realm.worldgen.SunHall.BOTH;
import static com.powers.realm.worldgen.SunHall.BRASS;
import static com.powers.realm.worldgen.SunHall.CREAM;
import static com.powers.realm.worldgen.SunHall.DARK;
import static com.powers.realm.worldgen.SunHall.EDGE;
import static com.powers.realm.worldgen.SunHall.FLUTE;
import static com.powers.realm.worldgen.SunHall.GOLD;
import static com.powers.realm.worldgen.SunHall.LIGHT;
import static com.powers.realm.worldgen.SunHall.LIP;
import static com.powers.realm.worldgen.SunHall.MOON;
import static com.powers.realm.worldgen.SunHall.SEAL;
import static com.powers.realm.worldgen.SunHall.SILL;
import static com.powers.realm.worldgen.SunHall.SILVER;
import static com.powers.realm.worldgen.SunHall.STEP;
import static com.powers.realm.worldgen.SunHall.WHITE;

/** Two grand returns, a narrow high crossing and the sunken speakers' ring. */
final class SunFlights {
	private SunFlights() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		if (c.near(-40,14,40,40)) {
			crossing(c,p,20,30,2);
			for (int s:BOTH) {
				turn(c,p,s);
				descent(p.at(s*24,39,0),45);
				descent(p.at(s*12,25,2),30);
				descent(p.at(s*24,39,0),15);
			}
		}
		if (c.near(-40,-16,40,-8)) crossing(c,p,-12,45,1);
		if (c.near(-15,-40,15,-26)) tribunal(c,p);
		if (c.near(-27,-27,27,27)) well(c,p);
	}

	// Each flight descends fifteen blocks. Two continuous ivory stringers
	// enclose wide grey runners. Wedges under the nosings close the soffit.
	private static void descent(KingdomLot p,int start) {
		if (!p.near(-4,-14,4,0)) return;
		for (int j=0;j<15;j++) {
			int h=start-j;
			for (int x=-4;x<=4;x++) {
				int d=Math.abs(x);
				if (h>0) p.put(x,h-1,-j,d==4 ? SILL : ASH);
				if (h>1) p.corbel(x,h-2,-j,d==4 ? STEP : Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
				if (d<4) {
					p.stair(x,h,-j,d==3 ? STEP : d==0 ? Blocks.SANDSTONE_STAIRS : Blocks.POLISHED_ANDESITE_STAIRS,Direction.SOUTH);
					continue;
				}
				p.put(x,h,-j,j%5==2 ? BOSS : WHITE);
				p.put(x,h+1,-j,j%5==2 ? LIGHT : WHITE);
			}
		}
	}

	private static void crossing(KingdomCanvas c,KingdomLot p,int z,int h,int width) {
		for (int x=Math.max(-39,c.minX);x<=Math.min(39,c.minX+15);x++) {
			int u=Math.abs(x);
			int end=Math.min(u,40-u);
			int spring=Math.max(0,6-end);
			for (int b=-width-1;b<=width+1;b++) {
				int d=Math.abs(b);
				boolean rim=d>width;
				c.put(x,h,z+b,rim ? WHITE : d==0 && u%8==0 ? GOLD : h==45 ? CREAM : Blocks.POLISHED_DIORITE);
				c.box(x,h-1-spring/2,z+b,x,h-1,z+b,rim ? SILL : DARK);
				if (rim) {
					c.put(x,h-2-spring/2,z+b,end==0 ? BOSS : LIP);
					if (h==45 || u<8 || u>29) SunHall.rail(p,x,h,z+b);
				}
			}
		}
		if (c.near(-2,z-1,2,z+1)) {
			c.box(0,h-8,z,0,h-5,z,Blocks.IRON_CHAIN);
			c.put(0,h-9,z,BOSS);
			c.put(0,h-10,z,LIGHT);
			c.put(0,h-11,z,LIP);
		}
	}

	// Sweep from the outer stair to the inner flight. Each landing is also
	// a wide balcony out over the road. A second arch carries it to the wall.
	private static void turn(KingdomCanvas c,KingdomLot p,int s) {
		if (!p.near(s*8,14,s*29,25)) return;
		for (int u=8;u<=29;u++) {
			int x=u*s;
			int radius=Math.min(u-8,29-u);
			int rim=14+Math.max(0,4-radius);
			for (int z=rim;z<=24;z++) {
				boolean edge=z==rim || z==24 || u==8 || u==29;
				boolean path=z>=18 && z<=22;
				int d=Math.abs(18-u);
				int underside=27-Math.max(0,4-Math.abs(d-2))*Math.max(0,5-Math.abs(z-20))/4;
				c.box(x,underside,z,x,28,z,edge ? ASH : SILL);
				c.put(x,29,z,edge ? WHITE : SILL);
				c.put(x,30,z,edge ? WHITE : z==20 && u%4==0 ? BOSS : path ? Blocks.POLISHED_DIORITE : SILVER);
				if (edge && !(path && (u==8 || u==29)) && !(z==24 && (d>=2 && d<=10))) {
					c.put(x,31,z,u%4==0 && z==rim ? LIGHT : WHITE);
				}
			}
		}
		// The two feet straddle the lip of the well. The innermost is bedded
		// on the lower floor, with a pale band at the wall line.
		for (int u:new int[]{14,24}) {
			int h=u==14 ? -10 : 0;
			var leg=p.at(u*s,20,0);
			leg.box(-1,h, -1,1,27,1,ASH);
			for (int k=0;k<4;k++) {
				var f=leg.at(0,0,k);
				f.box(0,h+1,1,0,26,1,FLUTE);
				f.put(0,h+4,1,BOSS);
				f.box(0,20,1,0,22,1,LIGHT);
				f.corbel(0,24,2,STEP,Direction.NORTH);
				f.box(-1,25,2,1,27,2,SILL);
				f.corbel(0,26,3,STEP,Direction.NORTH);
				f.put(0,27,3,WHITE);
			}
			for (int y:new int[]{h+1,h+2,23}) leg.box(-1,y,-1,1,y,1,y==23 ? BRASS : DARK);
		}
	}

	/** The outer raised ring is intact except for the two side stairs. */
	static boolean basin(KingdomCanvas c,int x,int z) {
		int u=Math.abs(x),v=Math.abs(z);
		int r=(int)Math.round(Math.sqrt(u*u+v*v));
		if (r>26) return false;
		c.box(x,-12,z,x,-11,z,Blocks.DEEPSLATE);
		if (r>=25) {
			boolean seam=u*v==0 || u==v || u==10 || v==10;
			c.box(x,-10,z,x,-1,z,seam ? FLUTE : ASH);
			c.put(x,-9,z,DARK);
			c.put(x,-3,z,seam ? BOSS : SILL);
			c.put(x,-1,z,WHITE);
			c.put(x,0,z,r==25 ? WHITE : DARK);
			if (r==25 && v>3) {
				c.put(x,1,z,seam ? SEAL : CREAM);
			}
			if (r==25 && (u%7==0 || v%7==0)) {
				c.box(x,-7,z,x,-5,z,LIGHT);
				c.put(x,-4,z,BOSS);
			}
			return true;
		}
		int axis=Math.min(Math.min(u,v),Math.abs(u-v));
		int ray=r+axis*2;
		var tile=switch(r) {
			case 0 -> GOLD;
			case 1,6,11 -> axis==0 ? GOLD : BRASS;
			case 17,23 -> axis==0 ? LIGHT : EDGE;
			case 18,22 -> CREAM;
			case 19,20,21 -> axis==0 ? BOSS : SILVER;
			case 24 -> SILL;
			default -> r<6 ? (axis==0 ? MOON : WHITE) :
					ray<=14 ? (axis==0 ? GOLD : WHITE) : axis==0 ? BRASS : DARK;
		};
		c.put(x,-10,z,tile);
		return true;
	}

	private static void well(KingdomCanvas c,KingdomLot p) {
		for (int s:BOTH) {
			var side=p.at(0,0,s<0 ? 1 : 3);
			for (int j=0;j<10;j++) {
				int z=24-j,h=-j;
				for (int x=-3;x<=3;x++) {
					side.box(x,-10,z,x,h-1,z,ASH);
					if (Math.abs(x)<3) side.stair(x,h,z,x==0 ? Blocks.SANDSTONE_STAIRS : STEP,Direction.SOUTH);
					else {
						side.put(x,h,z,SILL);
						side.put(x,h+1,z,j==1 || j==7 ? LIGHT : WHITE);
					}
				}
			}
			// Leave the original processional axis clear between a pair of watch lights.
			for (int hand:BOTH) beacon(c,hand*6,s*24);
			for (int d:BOTH) {
				beacon(c,10*s,23*d);
				beacon(c,18*s,18*d);
				beacon(c,23*s,10*d);
			}
		}
	}

	private static void beacon(KingdomCanvas c,int x,int z) {
		c.box(x,1,z,x,2,z,SEAL);
		c.box(x,3,z,x,6,z,FLUTE);
		c.put(x,7,z,BRASS);
		c.put(x,8,z,MOON);
		c.put(x,9,z,LIP);
	}

	// The two front feet sit just beyond the speakers' circle. Carry the
	// overhang back to the desk piers and leave the central aisle open.
	private static void tribunalArcade(KingdomCanvas c,KingdomLot p) {
		for (int s:BOTH) {
			var foot=p.at(8*s,-29,0);
			foot.box(-1,1,-1,1,11,1,ASH);
			for (int u=-1;u<=1;u++) {
				foot.box(u,2,1,u,9,1,u==0 ? LIGHT : FLUTE);
				foot.put(u,10,1,SEAL);
			}
			foot.box(-1,1,-1,1,2,1,SILL);
			foot.box(-1,9,-1,1,9,1,BRASS);
			foot.box(-1,11,-1,1,12,1,WHITE);
			foot.box(-1,11,-5,1,12,-2,SILL);
			foot.corbel(0,10,-2,STEP,Direction.SOUTH);
			foot.corbel(0,10,-4,STEP,Direction.NORTH);
		}
		for (int x=Math.max(-13,c.minX);x<=Math.min(13,c.minX+15);x++) {
			int a=Math.abs(x);
			int front=-27-Math.max(0,a-8);
			int rise=Math.max(0,5-(a-1)*a/8);
			int bottom=a<=8 ? 7+rise : a;
			c.box(x,bottom,front-2,x,13,front,SILL);
			c.put(x,bottom,front,a==0 ? BOSS : WHITE);
			if (a==0) c.put(x,bottom-1,front,LIGHT);
			else if (a!=8) {
				boolean west=a<8 ? x<0 : x>0;
				p.corbel(x,bottom-1,front,STEP,west ? Direction.WEST : Direction.EAST);
			}
		}
	}

	private static void tribunal(KingdomCanvas c,KingdomLot p) {
		tribunalArcade(c,p);
		for (int x=Math.max(-14,c.minX);x<=Math.min(14,c.minX+15);x++) {
			int front=-27-Math.max(0,Math.abs(x)-8);
			c.box(x,13,-39,x,14,front,ASH);
			c.box(x,15,-39,x,15,front,Blocks.POLISHED_DIORITE);
			c.put(x,14,front,BOSS);
			c.put(x,15,front,WHITE);
			SunHall.rail(p,x,15,front);
			if (Math.abs(x)==14) c.box(x,16,-39,x,16,front,WHITE);
		}
		for (int s:BOTH) {
			p.box(s*4,16,-35,s*12,16,-35,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.at(s*6,-35,0).workstation(0,16,0,Blocks.LECTERN);
			p.put(s*10,17,-35,Blocks.LANTERN);
			p.put(s*4,17,-35,Blocks.POTTED_DANDELION);
			for (int u=5;u<=11;u+=2) p.stair(s*u,16,-34,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.box(s*8,0,-34,s*8,12,-34,FLUTE);
			p.box(s*8,10,-34,s*8,12,-34,SEAL);
		}
	}
}
