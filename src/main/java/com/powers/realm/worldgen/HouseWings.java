package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Jettied upper rooms set over a covered counter. A second, shallow gable cuts
 * into the main roof; the workshop door is always on the recessed side. */
final class HouseWings {
	private HouseWings() {}

	static void build(KingdomLot p,int w,int d,int levels,int seed,boolean project) {
		var m=HouseStyle.of(p);
		int city=p.c.index;
		int y=6*levels;
		if (project && levels>=2 && w>=5 && p.near(-w-1,d-2,w+1,d+2)) {
			// Extend one room into the street. A half-width gallery remains open on the other side.
			int sign=seed%3==0 ? (seed%2==0 ? -1 : 1) : (seed%2==0 ? 1 : -1);
			int inner=w>=7 ? 3 : 2;
			int outer=Math.min(w,inner+5);
			var face=p.at(0,d,0);
			boolean enclosed=city==0 || city==5 || city==4 || seed%4==0;
			int start=levels>2 && !enclosed ? y-6 : 6;
			for (int base=start;base<y;base+=6) {
				face.box(sign*inner,base,0,sign*outer,base,2,m.post());
				face.box(sign*(inner+1),base+1,0,sign*(outer-1),base+5,1,Blocks.AIR);
				for (int a=inner;a<=outer;a++) {
					int x=sign*a;
					face.put(x,base-1,1,m.post());
					face.corbel(x,base-1,2,m.stair(),Direction.NORTH);
					if (a==inner || a==outer) {
						face.box(x,base+1,0,x,base+5,2,m.post());
						face.box(x,base+2,2,x,base+4,2,m.timber());
						face.shutter(x,base+3,1,m.screen());
					} else {
						face.put(x,base+1,2,m.timber());
						if (enclosed) {
							face.across(x,base+2,2,Blocks.GLASS_PANE);
							face.across(x,base+3,2,Blocks.GLASS_PANE);
							face.across(x,base+4,2,m.transom());
						} else {
							face.box(x,base+2,2,x,base+4,2,Blocks.AIR);
							if (a==inner+1) face.put(x,base+2,2,HouseFront.pot(city));
							if (a==outer-1) face.hanging(x,base+4,2);
						}
						face.put(x,base+5,2,m.post());
					}
				}
				face.box(sign*inner,base+6,0,sign*outer,base+6,2,m.post());
			}
			int centre=(inner+outer)/2;
			for (int a=inner-1;a<=outer+1;a++) {
				int top=y+Math.min(a-inner+1,outer+1-a);
				int x=a*sign;
				face.box(x,y,1,x,top,2,m.upper());
				if (a==centre) face.put(x,y+1,2,m.transom());
				for (int v=-2;v<=2;v++) {
					face.put(x,top,v,v==2 ? m.post() : m.roof());
					if (a==centre || a==inner+outer-centre) face.put(x,top+1,v,m.ridge());
					else face.stair(x,top+1,v,m.tile(),x<centre*sign ? Direction.EAST : Direction.WEST);
				}
			}
		}

		if (city==1 && seed%4!=0) {
			if (w>=5 && seed%3==0) windcatcher(p.at(0,1-d,0),y,m);
			return;
		}
		// The hearth is at the north-east corner. Light comes in from the opposite slope.
		switch (city) {
			case 0 -> {
				if (levels>=2 && seed%2==0) vent(p.at(2-w,2-d,0),y,7,m);
				else if (w>=6) loftHoist(p.at(0,d,0),y,m);
			}
			case 1,2 -> {
				if (levels>=2 && seed%3!=2) lantern(p.at(0,-1,0),y+Math.min(w,d)/2,m);
			}
			case 3 -> {
				if (w>=5) bough(p.at(-w,-1,1),y,m);
			}
			case 4 -> {
				if (seed%3!=1 && seed%7!=3) loftHoist(p.at(0,d,0),y,m);
			}
			case 5 -> {
				if (seed%2!=0) vent(p.at(2-w,3-d,0),y,10,m);
			}
			case 6 -> {
				if (levels>=2) pavilion(p,w,d,y,m);
			}
		}
	}

	private static void windcatcher(KingdomLot p,int y,HouseStyle m) {
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			wall.box(-1,y+1,1,1,y+8,1,m.upper());
			wall.box(-1,y+4,1,1,y+4,1,m.timber());
			wall.box(0,y+5,1,0,y+7,1,Blocks.DARK_OAK_WOOD);
			for (int h=5;h<=7;h++) wall.shutter(0,y+h,2,m.screen());
			wall.box(-2,y+9,2,2,y+9,2,m.ridge());
		}
		p.box(-1,y+9,-1,1,y+9,1,m.roof());
		p.box(0,y+10,0,0,y+11,0,Blocks.CUT_SANDSTONE);
		p.put(0,y+12,0,m.ridge());
	}

	private static void vent(KingdomLot p,int y,int rise,HouseStyle m) {
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			wall.box(-1,y+1,1,1,y+rise,1,m.lower());
			wall.box(-1,y+rise-3,1,1,y+rise-3,1,m.post());
			wall.box(0,y+rise-2,1,0,y+rise-1,1,m.transom());
			wall.box(-2,y+rise,2,2,y+rise,2,m.post());
			for (int x=-2;x<=2;x++) wall.stair(x,y+rise+1,2,m.tile(),Direction.NORTH);
		}
		p.box(-1,y+rise,-1,1,y+rise+1,1,m.roof());
		p.box(0,y+rise+2,0,0,y+rise+3,0,m.post());
		p.put(0,y+rise+4,0,Blocks.LANTERN);
	}

	private static void lantern(KingdomLot p,int y,HouseStyle m) {
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			wall.box(-2,y,2,2,y+4,2,m.timber());
			for (int x=-1;x<=1;x++) {
				wall.across(x,y+2,2,Blocks.GLASS_PANE);
				wall.across(x,y+3,2,m.transom());
			}
			wall.box(-3,y+4,3,3,y+4,3,m.slab());
		}
		p.box(0,y+2,0,0,y+3,0,p.c.lamp);
		p.box(-2,y+5,-2,2,y+5,2,m.roof());
		p.box(-1,y+6,-1,1,y+6,1,m.roof());
		p.put(0,y+7,0,m.post());
		p.put(0,y+8,0,Blocks.LANTERN);
	}

	private static void loftHoist(KingdomLot p,int y,HouseStyle m) {
		p.box(0,y+5,-2,0,y+5,2,m.post());
		p.box(0,y+3,2,0,y+4,2,Blocks.IRON_CHAIN);
		p.put(0,y+2,2,p.c.index==4 ? Blocks.BARREL : Blocks.STRIPPED_OAK_WOOD);
		p.put(0,y+1,2,m.slab());
	}

	private static void bough(KingdomLot p,int y,HouseStyle m) {
		p.box(-2,y-1,1,2,y-1,1,m.post());
		for (int x=-2;x<=2;x++) {
			int length=x==1 ? 4 : x==-2 ? 2 : 1;
			p.box(x,y-length,1,x,y,1,x==-1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
			p.put(x,y+1,1,x==0 ? Blocks.MOSS_BLOCK : Blocks.MOSS_CARPET);
		}
	}

	private static void pavilion(KingdomLot p,int w,int d,int y,HouseStyle m) {
		int h=y+Math.min(w,d)-1;
		for (int s:CrownLandmarks.SIDES) {
			p.box(-2,h-2,s*2,2,h+1,s*2,m.upper());
			p.box(-2,h-2,s*2,-2,h+1,s*2,m.post());
			p.box(2,h-2,s*2,2,h+1,s*2,m.post());
			p.box(2*s,h-2,-1,2*s,h+1,1,m.timber());
			p.box(-1,h,s*2,1,h,s*2,p.c.glass);
			p.box(-3,h+2,s*3,3,h+2,s*3,m.post());
			p.box(3*s,h+2,-3,3*s,h+2,3,m.post());
			p.put(3*s,h+3,3,m.ridge());
			p.put(3*s,h+3,-3,m.ridge());
		}
		p.box(-2,h+2,-2,2,h+2,2,m.roof());
		p.box(-2,h+3,-1,2,h+3,1,m.roof());
		p.box(-2,h+4,0,2,h+4,0,m.ridge());
	}
}
