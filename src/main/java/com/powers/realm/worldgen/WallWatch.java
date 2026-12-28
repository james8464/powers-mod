package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A working watch room with the same materials and roof line as its neighbours. */
final class WallWatch {
	private WallWatch() {}

	static void finish(KingdomLot p, int r, int top, int style) {
		var c=p.c;
		// Four stair flights end on the upper gallery. Keep the middle and landings open.
		p.box(-2,25,-r+1,2,25,-r+1,c.timber);
		p.put(-2,26,-r+1,Blocks.LANTERN);
		p.workstation(1,25,-r+1,style%2==0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.FLETCHING_TABLE);
		p.stair(0,25,-r+2,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		for (int face=0;face<4;face++) {
			var wall=p.at(0,0,face);
			wall.box(-3,24,r+1,3,24,r+1,c.base);
			for (int s : CrownLandmarks.SIDES) {
				wall.box(3*s,25,r+1,3*s,top-1,r+1,c.timber);
				wall.box(3*s,22,r+1,3*s,23,r+1,c.base);
				wall.put(2*s,26,r+1,Blocks.LANTERN);
				wall.box(2*s,top-2,r+1,3*s,top-2,r+1,c.trim);
			}
			wall.box(-2,25,r+1,2,25,r+1,c.base);
			wall.box(-2,top-1,r+1,2,top-1,r+1,c.trim);
			// Recessed lights at the guard posts are visible from the wall walk.
			for (int h=6;h<=18;h+=12) {
				wall.box(-2,h+3,r+1,2,h+3,r+1,c.base);
				wall.put(0,h+2,r+1,c.lamp);
			}
		}
		// Lookouts, roofed bastions and harbour signals have different silhouettes.
		boolean beacon=r==7 && (style+c.index)%3==0;
		int peak=beacon ? beacon(p,r,top) : switch (c.index) {
			case 0 -> style%2==0 || r==8 ? parapet(p,r,top) : spire(p,r,top,1);
			case 1 -> r==9 ? cupola(p,r,top) : parapet(p,r,top);
			case 2 -> r==7 ? gable(p,r,top) : spire(p,r,top,2);
			case 3 -> style%3==2 ? gable(p,r,top) : pavilion(p,r,top);
			case 4 -> r==9 ? spire(p,r,top,1) : cupola(p,r,top);
			case 5 -> style%2==1 ? parapet(p,r,top) : spire(p,r,top,2);
			default -> r==8 || style%2!=0 ? pavilion(p,r,top) : gable(p,r,top);
		};
		if (beacon || (r==7 && style%2==0)) {
			p.box(0,peak,0,0,peak+2,0,c.trim);
			p.put(0,peak+3,0,c.lamp);
			p.put(0,peak+4,0,HouseStyle.of(p).ridge());
			return;
		}
		int height=peak+5+(r==9 ? 4 : 0);
		p.box(0,peak,0,0,height,0,Blocks.DARK_OAK_FENCE);
		int wind=style%2==0 ? 1 : -1;
		for (int i=1;i<=5;i++) {
			int v=i<3 ? 0 : wind;
			p.box(i*wind,height-2-i/4,v,i*wind,height-1+(i==5 ? -1 : 0),v,p.cloth());
			if (i==3) p.box(i*wind,height-2,0,i*wind,height-1,0,p.cloth());
		}
		p.put(0,height+1,0,Blocks.LANTERN);
	}

	private static int beacon(KingdomLot p,int r,int y) {
		var m=HouseStyle.of(p);
		layer(p,r+1,y,p.c.timber,m.post());
		for (int face=0;face<4;face++) {
			var wall=p.at(0,0,face);
			wall.box(-4,y+1,r+1,4,y+1,r+1,m.foot());
			for (int i=-3;i<=3;i++) wall.across(i,y+2,r+1,Blocks.IRON_BARS);
			for (int s:CrownLandmarks.SIDES) {
				wall.box(3*s,y+1,3,3*s,y+9,3,m.post());
				wall.corbel(2*s,y+8,3,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
				wall.line(5*s,y+1,3,3*s,y+5,3,m.timber());
			}
			wall.box(-3,y+9,3,3,y+9,3,m.timber());
			wall.box(-1,y+4,2,1,y+7,2,p.c.glass);
		}
		layer(p,3,y+2,m.foot(),m.timber());
		layer(p,2,y+3,m.post(),m.foot());
		p.box(-1,y+4,-1,1,y+7,1,p.c.lamp);
		p.box(-2,y+8,-2,2,y+8,2,m.foot());
		for (int i=0;i<=5;i++) layer(p,5-i,y+10+i,m.roof(),i==0 ? m.post() : m.ridge());
		return y+16;
	}

	private static void layer(KingdomLot p,int reach,int y,Block inside,Block edge) {
		for (int x=-reach;x<=reach;x++) {
			if (!p.near(x,-reach,x,reach)) continue;
			int half=reach-Math.max(0,Math.abs(x)-(reach+1)/2);
			p.box(x,y,-half,x,y,half,Math.abs(x)==reach ? edge : inside);
			p.put(x,y,-half,edge);
			p.put(x,y,half,edge);
		}
	}

	private static int parapet(KingdomLot p,int r,int y) {
		layer(p,r+1,y,p.c.timber,p.c.trim);
		for (int x=-r-1;x<=r+1;x++) for (int z=-r-1;z<=r+1;z++) {
			int edge=Math.max(Math.abs(x),Math.abs(z));
			if (edge>r+1 || Math.abs(x)+Math.abs(z)>r+1+(r+2)/2) continue;
			if (edge==r+1 || Math.abs(x)+Math.abs(z)==r+1+(r+2)/2) {
				p.put(x,y+1,z,p.c.base);
				if (Math.floorMod(x+z,4)<2) p.put(x,y+2,z,p.c.wall);
			}
		}
		if (p.c.index==1) {
			for (int s : CrownLandmarks.SIDES) {
				for (int d : CrownLandmarks.SIDES) p.box(s*4,y+1,d*4,s*4,y+5,d*4,p.c.wall);
			}
			for (int n=5;n>=0;n--) layer(p,n,y+10-n,p.c.roof,n==5 ? p.c.trim : p.c.roof);
			return y+10;
		}
		return y+1;
	}

	private static int spire(KingdomLot p,int r,int y,int grade) {
		for (int h=0;h<=r+1;h++) {
			for (int j=0;j<grade;j++) {
				Block edge=h==0 || h==r ? p.c.trim : p.c.roof;
				layer(p,r+1-h,y+h*grade+j,p.c.roof,edge);
			}
		}
		return y+(r+2)*grade;
	}

	private static int cupola(KingdomLot p,int r,int y) {
		for (int h=0;h<=r;h++) {
			int a=CrownLandmarks.chord(r,h);
			layer(p,a,y+h,p.c.roof,h==0 || h==r ? p.c.trim : p.c.roof);
			p.put(a,y+h,0,p.c.wall);
			p.put(-a,y+h,0,p.c.wall);
			p.put(0,y+h,a,p.c.wall);
			p.put(0,y+h,-a,p.c.wall);
		}
		return y+r+1;
	}

	private static int pavilion(KingdomLot p,int r,int y) {
		for (int k=0;k<2;k++) {
			int width=r+1-k*3;
			int floor=y+k*6;
			for (int n=0;n<=4;n++) layer(p,width-n,floor+n,p.c.roof,n==0 ? p.c.timber : p.c.roof);
			if (k==0) layer(p,width-4,floor+5,p.c.glass,p.c.glass);
		}
		return y+11;
	}

	private static int gable(KingdomLot p,int r,int y) {
		layer(p,r,y,p.c.timber,p.c.trim);
		for (int x=-r-1;x<=r+1;x++) {
			int h=y+r+1-Math.abs(x);
			int reach=r+1-Math.max(0,Math.abs(x)-(r+2)/2);
			for (int s : CrownLandmarks.SIDES) {
				p.box(x,y,s*(reach-1),x,h,s*(reach-1),Math.abs(x)<=1 ? p.c.glass : p.c.timber);
				p.put(x,h,s*reach,p.c.trim);
			}
			for (int z=-reach+1;z<reach;z++) p.stair(x,h,z,p.tiles(),x<0 ? Direction.EAST : Direction.WEST);
		}
		return y+r+2;
	}
}
