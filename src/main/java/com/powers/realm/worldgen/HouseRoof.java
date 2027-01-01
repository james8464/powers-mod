package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Roof families are drawn in section, with the ridge either across the street or facing it.
 * The chimney follows the hearth even when the roof above turns a quarter turn. */
final class HouseRoof {
	private HouseRoof() {}

	static void build(KingdomLot p, int w, int d, int y, int seed, boolean twin) {
		HouseStyle m=HouseStyle.of(p);
		int city=p.c.index;
		p.box(-w+1,y,-d+1,w-1,y,d-1,Blocks.SPRUCE_PLANKS);
		if (HouseLoft.fits(city,w,y,seed,twin)) {
			HouseLoft.raise(p,w,d,y,seed,m);
		} else if (city==1 && seed%4!=0) {
			KingdomBuildings.flight(p,w,y-6);
			terrace(p,w,d,y,seed,m);
		} else {
			boolean hip=switch (city) {
				case 1, 2, 6 -> true;
				case 3 -> seed%3!=0;
				default -> seed%7==3;
			};
			if (twin) pair(p,w,d,y,seed,m);
			else if (hip) hip(p,w,d,y,seed,m);
			else if (seed%3==1) {
				gable(p.at(0,0,1),d,w,y,seed,m);
				windows(p.at(0,d,0),w,y,seed,m);
				if (w>=7) dormer(p.at(0,-d,2),y,seed+1,m);
				else if (seed%2==0) HouseTiles.eyebrow(p.at(0,-d,2),y,m,city,false);
			} else {
				gable(p,w,d,y,seed,m);
				if (d>=6) windows(p.at(-w,0,1),d,y,seed,m);
				if (d>=7) dormer(p.at(w,0,3),y,seed+1,m);
				else if (w>=5 || seed%2==0) HouseTiles.eyebrow(p.at(w,1,3),y,m,city,false);
			}
			// Small hidden wells of light keep the space above the plaster ceiling safe.
			for (int x=-w+2; x<=w-2; x+=5)
				for (int z=-d+2; z<=d-2; z+=5) p.put(x,y,z,p.c.lamp);
		}
	}

	// Two working bays under independent roofs. The tally loft over the stair is
	// taller than the store. Their gutters meet one block east of the entrance.
	private static void pair(KingdomLot p,int w,int d,int y,int seed,HouseStyle m) {
		int join=w>5 ? 1 : 0;
		int overlap=seed%2==0 ? 1 : 2;
		loft(p,-w-1,join,d,overlap,y,2,m,seed);
		loft(p,join,w+1,d,3-overlap,y,0,m,seed+3);
		for (int z=1-d;z<=d;z++) p.put(join,y+1,z,m.ridge());
		p.put(join,y,d+1,m.post());
		// On a one-storey shop the canopy already carries a lantern at y=3.
		// A second lantern under the gutter would knock out its bracket.
		if (y>6) {
			p.put(join,y-1,d+1,Blocks.IRON_CHAIN);
			p.hanging(join,y-2,d+1);
		}
	}

	private static void loft(KingdomLot p,int left,int right,int d,int projection,int y,int lift,HouseStyle m,int seed) {
		if (!p.near(left,-d-1,right,d+projection)) return;
		int front=d+projection-1;
		var tile=HouseTiles.field(m);
		int centre=(left+right)/2;
		boolean steep=p.c.index==0 || p.c.index==5;
		boolean stepped=p.c.index==4 || p.c.index==5;
		boolean curl=p.c.index==3 || p.c.index==6;
		for (int x=left;x<=right;x++) {
			if(!p.near(x,-d-1,x,front+1)) continue;
			int i=Math.min(x-left,right-x);
			int rise=(steep ? i+i/2 : i)+(i>0 ? lift : 0);
			int h=y+rise;
			if (i>0) {
				p.box(x,y,-d,x,h,-d,m.upper());
				p.box(x,y,d,x,h,front,m.upper());
				if (i==1 || x==centre) p.box(x,y,front,x,h,front,m.post());
				if (i>=2) {
					p.across(x,y+1,front,Blocks.GLASS_PANE);
					p.across(x,y+2,front,m.transom());
					p.put(x,y,front+1,m.timber());
					if (lift>0) p.across(x,y+3,front,m.transom());
				}
				if (i==1) {
					p.box(x,y-1,d+1,x,y,front+1,m.post());
					if (y==6 && Math.abs(x)<=2) p.put(x,y-2,front+1,m.post());
					else p.corbel(x,y-2,front+1,m.stair(),Direction.NORTH);
				}
			}
			int prev=Math.max(0,i-1);
			int base=y+(steep ? prev+prev/2 : prev)+(prev>0 ? lift : 0);
			for (int z=-d-1;z<=front+1;z++) {
				boolean edge=z==front+1 || z==-d-1;
				var course=tile.course(p.c.index,i,z,seed);
				p.box(x,Math.min(base+1,h),z,x,h,z,edge || i==0 ? m.post() : course.block());
				if (edge && stepped && i>0) {
					p.put(x,h+1,z,m.upper());
					p.put(x,h+2,z,m.slab());
				} else if (i==(right-left)/2) {
					p.put(x,h+1,z,m.post());
					p.put(x,h+2,z,m.ridge());
				} else if (curl && i==0 && edge) {
					p.put(x,h+1,z,m.post());
					p.put(x,h+2,z,m.ridge());
				} else if (i==0 && (x==left && left>=0 || x==right && right<=1)) {
					p.put(x,h+1,z,m.ridge());
				} else p.stair(x,h+1,z,edge ? m.stair() : course.stair(),x<centre ? Direction.EAST : Direction.WEST);
			}
		}
		if(p.c.index==6) {
			for(int x=left;x<=right;x++) {
				int rise=x==left || x==right ? 1 : 0;
				p.put(x,y+rise,front+1,Blocks.STRIPPED_MANGROVE_WOOD);
				p.put(x,y+rise+1,front+1,Blocks.CHERRY_SLAB);
			}
			for(int x:new int[]{left+1,right-1}) {
				p.put(x,y-1,front+1,Blocks.OCHRE_FROGLIGHT);
				// A short gable may share its foot with the porch lantern hook.
				if (y==6 && Math.abs(x)<=2) p.put(x,y-2,front+1,Blocks.CHERRY_PLANKS);
				else p.topSlab(x,y-2,front+1,Blocks.CHERRY_SLAB);
			}
		}
		int apex=(right-left)/2;
		int top=y+lift+apex+(steep ? apex/2 : 0);
		// Turn the blank back of the loft into a glazed, timbered hay door.
		if (top>=y+4) {
			p.box(left+1,y,-d-1,right-1,y,-d-1,m.post());
			p.box(centre,y+1,-d,centre,top-2,-d,p.c.lamp);
			p.box(centre,y+1,-d-1,centre,top-2,-d-1,p.c.glass);
			for(int side:CrownLandmarks.SIDES) {
				p.box(centre+side,y+1,-d,centre+side,top-3,-d,m.post());
				p.at(centre+side,-d-1,2).shutter(0,y+1,0,m.screen());
			}
			p.put(centre,top-1,-d-1,m.post());
		}
		if (lift>0 && apex>=3 && seed%2==0)
			HouseTiles.eyebrow(p.at(left+1,1,1),y,m,p.c.index,true);
		if (apex>=3) {
			if (p.c.index!=6) p.put(centre,y+1,front+1,HouseFront.pot(p.c.index));
			p.box(centre,top-1,front+1,centre,top,front+1,m.post());
			if (top>y+4) p.hanging(centre,top-2,front+1);
		}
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
		var field=HouseTiles.field(m);
		for (int i=0; i<depth; i++) {
			int a=w+1-i, b=d+1-i;
			int h=y+(curved ? Math.max(0,i-2) : i/2);
			for (int s=-1; s<=1; s+=2) {
				for (int x=-a; x<=a; x++) {
					boolean tip=curved && i==0 && Math.abs(x)>=a-1;
					hipTile(p,x,h,s*b,s<0 ? Direction.SOUTH : Direction.NORTH,i,curved,tip,m,field.course(p.c.index,i,x,seed+s));
				}
				for (int z=1-b; z<b; z++) {
					boolean tip=curved && i==0 && Math.abs(z)==b-1;
					hipTile(p,s*a,h,z,s<0 ? Direction.EAST : Direction.WEST,i,curved,tip,m,field.course(p.c.index,i,z,seed-s));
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
		if (w>=5 && seed%2!=0) HouseTiles.eyebrow(p.at(-w,1,1),y,m,p.c.index,false);
	}

	private static void hipTile(KingdomLot p, int x, int y, int z, Direction face, int i,
	                            boolean curved, boolean tip, HouseStyle m, HouseTiles tile) {
		if (i==0) p.corbel(x,y-1,z,m.stair(),face);
		p.put(x,y,z,i==0 ? m.post() : tile.block());
		if (tip) p.put(x,y+1,z,m.post());
		else if (curved && i>=2) p.stair(x,y+1,z,tile.stair(),face);
		else if (curved ? i==1 : i%2==1) p.put(x,y+1,z,tile.slab());
	}

	private static void gable(KingdomLot p, int w, int d, int y, int seed, HouseStyle m) {
		int colour=p.c.index;
		boolean steep=colour==0 || colour==5;
		boolean stepped=colour==5 || colour==4 && seed%2==0;
		int previous=y-1;
		var field=HouseTiles.field(m);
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
						p.put(x,h+2,v,colour==5 ? Blocks.POLISHED_TUFF_SLAB : m.ridge());
					} else if (a==0) {
						p.put(x,h+1,v,m.post());
						p.put(x,h+2,v,colour==5 ? Blocks.SNOW : m.ridge());
					} else if (colour==5 && !edge && drift(seed,i,v,s,w)) {
						p.put(x,h+1,v,Blocks.SNOW);
					} else {
						var course=field.course(colour,i,v,seed+s);
						if (!edge && course!=field) p.box(x,previous+1,v,x,h,v,course.block());
						p.stair(x,h+1,v,edge ? m.stair() : course.stair(),s<0 ? Direction.EAST : Direction.WEST);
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
			HouseTiles.truss(face,y,w,previous-y,m);
			if (colour==4 && s>0) {
				face.box(0,y+6,0,0,y+6,1,m.post());
				face.box(0,y+3,1,0,y+5,1,Blocks.IRON_CHAIN);
				face.hanging(0,y+2,1);
			} else face.hanging(0,y+3,1);
		}
	}

	// Keep actual snow above the dormers and outside the path of the flues.
	// At the lower eaves their counterflashing can change a full block into a slab.
	private static boolean drift(int seed,int course,int v,int side,int span) {
		int offset=side*(seed%5-2);
		if (course<Math.max(5,span-1)) return false;
		int reach=span-course+1;
		return Math.abs(v+offset)<reach+1 && StoneAtlas.tone(seed,32+course,v)<=5;
	}

	private static void windows(KingdomLot p,int half,int y,int seed,HouseStyle m) {
		if (half<7) {
			dormer(p,y,seed,m);
			return;
		}
		int offset=(half+1)/2;
		dormer(p.at(-offset,0,0),y,1,m);
		dormer(p.at(offset,0,0),y,0,m);
		if (p.c.index==5) {
			p.box(-offset+2,y+1,1,offset-2,y+1,1,m.post());
			p.box(-offset+2,y+2,1,offset-2,y+2,1,Blocks.POLISHED_TUFF_SLAB);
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

	static void chimney(KingdomLot p, int w, int d, int y, int seed) {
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
