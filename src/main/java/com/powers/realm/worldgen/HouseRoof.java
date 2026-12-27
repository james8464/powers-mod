package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Roof families are drawn in section, with the ridge either across the street or facing it.
 * The chimney follows the hearth even when the roof above turns a quarter turn. */
final class HouseRoof {
	private HouseRoof() {}

	static void build(KingdomLot p, int w, int d, int y, int seed) {
		HouseStyle m=HouseStyle.of(p);
		int city=p.c.index;
		p.box(-w+1,y,-d+1,w-1,y,d-1,Blocks.SPRUCE_PLANKS);
		if (city==1 && seed%4!=0) {
			KingdomBuildings.flight(p,w,y-6);
			terrace(p,w,d,y,seed,m);
		} else {
			boolean hip=switch (city) {
				case 1, 2, 6 -> true;
				case 3 -> seed%3!=0;
				default -> seed%7==3;
			};
			if (hip) hip(p,w,d,y,seed,m);
			else if (seed%3==1) {
				gable(p.at(0,0,1),d,w,y,seed,m);
				dormer(p.at(0,d,0),y,seed,m);
			} else {
				gable(p,w,d,y,seed,m);
				if (d>=6) dormer(p.at(-w,0,1),y,seed,m);
			}
			// Small hidden wells of light keep the space above the plaster ceiling safe.
			for (int x=-w+2; x<=w-2; x+=5)
				for (int z=-d+2; z<=d-2; z+=5) p.put(x,y,z,p.c.lamp);
		}
		chimney(p,w,d,y,seed);
	}

	private static void terrace(KingdomLot p, int w, int d, int y, int seed, HouseStyle m) {
		for (int side=0; side<4; side++) {
			int width=side%2==0 ? w : d;
			KingdomLot edge=p.at(0,0,side).at(0,side%2==0 ? d : w,0);
			for (int x=-width; x<=width; x++) {
				boolean post=x==width || x==-width || x%4==0;
				edge.put(x,y+1,0,post ? m.post() : Blocks.SMOOTH_SANDSTONE_SLAB);
				edge.put(x,y+1,1,m.ridge());
				if (post) edge.put(x,y+2,0,Blocks.SMOOTH_SANDSTONE_SLAB);
			}
		}
		// Keep the stair and upper landing on the west free. Some roofs are cloth workshops,
		// others open dining rooms with a low copper awning overlooking the market.
		KingdomLot shade=p.at(1,1,0);
		for (int s=-1; s<=1; s+=2) {
			shade.box(2*s,y+1,-2,2*s,y+4,-2,Blocks.ACACIA_FENCE);
			shade.box(2*s,y+1,2,2*s,y+4,2,Blocks.ACACIA_FENCE);
			shade.box(2*s,y+4,-2,2*s,y+4,2,m.timber());
		}
		if (seed%2==0) {
			for (int z=-2; z<=2; z+=4) {
				shade.box(-2,y+4,z,2,y+4,z,m.timber());
				shade.box(-1,y+2,z,1,y+3,z,z<0 ? p.cloth() : Blocks.WOOL.white());
				shade.put(1,y+1,z,p.cloth());
			}
			shade.workstation(0,y+1,0,Blocks.LOOM);
		} else {
			shade.box(-3,y+5,-3,3,y+5,3,m.ridge());
			shade.box(-2,y+5,-2,2,y+5,2,m.roof());
			shade.box(-1,y+6,-1,1,y+6,1,m.ridge());
			shade.hanging(0,y+4,0);
			shade.box(-1,y+1,0,1,y+1,0,m.timber());
			shade.put(1,y+2,0,HouseFront.pot(1));
			shade.stair(0,y+1,1,Blocks.ACACIA_STAIRS,Direction.SOUTH);
		}
	}

	private static void hip(KingdomLot p, int w, int d, int y, int seed, HouseStyle m) {
		boolean curved=p.c.index==3 || p.c.index==6;
		int depth=Math.min(w,d)+1;
		for (int i=0; i<depth; i++) {
			int a=w+1-i, b=d+1-i;
			int h=y+(curved ? Math.max(0,i-2) : i/2);
			for (int s=-1; s<=1; s+=2) {
				for (int x=-a; x<=a; x++) {
					boolean tip=curved && i==0 && Math.abs(x)>=a-1;
					hipTile(p,x,h,s*b,s<0 ? Direction.SOUTH : Direction.NORTH,i,curved,tip,m);
				}
				for (int z=1-b; z<b; z++) {
					boolean tip=curved && i==0 && Math.abs(z)==b-1;
					hipTile(p,s*a,h,z,s<0 ? Direction.EAST : Direction.WEST,i,curved,tip,m);
				}
				if (curved) {
					p.put(a*s,h+1,b,m.post());
					p.put(a*s,h+1,-b,m.post());
				}
			}
		}
		int a=w+1-depth,b=d+1-depth,h=y+(curved ? depth-2 : depth/2);
		p.box(-a,h,-b,a,h,b,m.roof());
		p.box(-a,h+1,-b,a,h+1,b,m.ridge());
		if (curved) {
			for (int s=-1; s<=1; s+=2) {
				p.put(s*(w+1),y+2,d+1,m.ridge());
				p.put(s*(w+1),y+2,-d-1,m.ridge());
			}
		}
		if (seed%3!=1) dormer(p.at(0,d,0),y,seed,m);
	}

	private static void hipTile(KingdomLot p, int x, int y, int z, Direction face, int i,
	                            boolean curved, boolean tip, HouseStyle m) {
		if (i==0) p.corbel(x,y-1,z,m.stair(),face);
		p.put(x,y,z,i==0 ? m.post() : m.roof());
		if (tip) p.put(x,y+1,z,m.post());
		else if (curved && i>=2) p.stair(x,y+1,z,m.tile(),face);
		else if (curved ? i==1 : i%2==1) p.put(x,y+1,z,m.ridge());
	}

	private static void gable(KingdomLot p, int w, int d, int y, int seed, HouseStyle m) {
		int colour=p.c.index;
		boolean steep=colour==0 || colour==5;
		boolean stepped=colour==5 || colour==4 && seed%2==0;
		int previous=y-1;
		for (int i=0; i<=w+1; i++) {
			int rise=i+(steep ? Math.max(0,i-2)/2 : 0);
			if (colour==4) rise+=Math.min(i,2);
			int h=y+rise,a=w+1-i;
			for (int s=-1; s<=1; s+=2) {
				int z=s*d;
				if (i>0) {
					p.box(-a,previous+1,z,a,h,z,m.upper());
					p.box(0,previous+1,z,0,h,z,m.post());
					if (i<=3 && a>=3) {
						p.put(-a+1,h,z,m.post());
						p.put(a-1,h,z,m.post());
					}
				}
				if (a==0 && s==1) continue;
				int x=a*s;
				if (!p.near(x,-d-1,x,d+1)) continue;
				p.box(x,previous+1,-d-1,x,h,d+1,m.roof());
				for (int v=-d-1; v<=d+1; v++) {
					boolean edge=Math.abs(v)==d+1;
					if (edge) {
						p.box(x,previous,v,x,h,v,m.post());
						p.corbel(x,previous-1,v,m.stair(),s<0 ? Direction.EAST : Direction.WEST);
					}
					if (edge && stepped) {
						p.put(x,h+1,v,m.upper());
						p.put(x,h+2,v,colour==5 ? Blocks.SNOW : m.ridge());
					} else if (a==0) {
						p.put(x,h+1,v,m.post());
						p.put(x,h+2,v,colour==5 ? Blocks.SNOW : m.ridge());
					} else {
						p.stair(x,h+1,v,edge ? m.stair() : m.tile(),s<0 ? Direction.EAST : Direction.WEST);
					}
				}
			}
			previous=h;
		}
		for (int s=-1; s<=1; s+=2) {
			KingdomLot face=p.at(0,d*s,s<0 ? 2 : 0);
			face.box(-w+1,y+1,1,w-1,y+1,1,m.post());
			for (int sign=-1; sign<=1; sign+=2) {
				face.across(sign,y+2,0,Blocks.GLASS_PANE);
				face.across(sign,y+3,0,m.transom());
				face.shutter(2*sign,y+2,1,m.screen());
				face.shutter(2*sign,y+3,1,m.screen());
				face.corbel(sign,y+4,1,m.stair(),sign<0 ? Direction.WEST : Direction.EAST);
			}
			face.put(0,y+4,1,m.timber());
			if (colour==4 && s>0) {
				face.box(0,y+6,0,0,y+6,1,m.post());
				face.box(0,y+3,1,0,y+5,1,Blocks.IRON_CHAIN);
				face.hanging(0,y+2,1);
			} else face.hanging(0,y+3,1);
		}
	}

	/** One set-back dormer cuts across the roof. The outer two cheeks slope back into the tiles. */
	private static void dormer(KingdomLot p, int y, int seed, HouseStyle m) {
		int shift=seed%2==0 ? -1 : 1;
		KingdomLot bay=p.at(shift,0,0);
		bay.box(-1,y+1,-1,1,y+3,0,m.upper());
		bay.box(-1,y+1,0,-1,y+3,0,m.post());
		bay.box(1,y+1,0,1,y+3,0,m.post());
		bay.across(0,y+2,0,Blocks.GLASS_PANE);
		bay.across(0,y+3,0,m.transom());
		bay.put(0,y+1,1,m.slab());
		for (int x=-2; x<=2; x++) {
			int h=y+5-Math.abs(x);
			bay.box(x,h-1,-2,x,h-1,0,m.post());
			if (x==0) bay.box(x,h,-2,x,h,1,m.roof());
			else for (int v=-2; v<=1; v++) bay.stair(x,h,v,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
		}
	}

	private static void chimney(KingdomLot p, int w, int d, int y, int seed) {
		int x=w-2, z=1-d;
		boolean stone=p.c.index==5 || p.c.index==3;
		int top=y+(p.c.index==4 ? 9 : 5)+seed%3;
		Block brick=stone ? Blocks.STONE_BRICKS : p.c.index==1 ? Blocks.CUT_RED_SANDSTONE : Blocks.BRICKS;
		p.box(x,1,z,x+1,top-1,z,brick);
		p.box(x,top,z,x+1,top,z,stone ? Blocks.POLISHED_TUFF : Blocks.POLISHED_GRANITE);
		p.put(x,top+1,z,stone ? Blocks.STONE_BRICK_WALL : Blocks.BRICK_WALL);
		if (seed%3==0) p.put(x+1,top+1,z,Blocks.BRICK_WALL);
		if (p.c.index==5) p.put(x+1,top+1,z,Blocks.SNOW);
	}
}
