package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** A steep lower pitch clears the outer stair. The upper roof is shallow enough
 * for a working loft to span the entire building below the ridge. */
final class HouseLoft {
	private HouseLoft() {}

	static boolean fits(int city,int w,int y,int seed,boolean twin) {
		if (twin || w<5 || y<12) return false;
		return switch(city) {
			case 0 -> seed%4==1;
			case 2 -> seed%3==2;
			case 4 -> seed%3!=0;
			case 5 -> seed%4==2;
			default -> false;
		};
	}

	static void raise(KingdomLot p,int w,int d,int y,int seed,HouseStyle m) {
		var field=HouseTiles.field(m);
		for (int x=-w-1;x<=w+1;x++) {
			if (!p.near(x,-d-1,x,d+1)) continue;
			int t=w+1-Math.abs(x);
			int rise=rise(t);
			int low=y+Math.min(rise,t==0 ? 0 : rise(t-1)+1);
			int h=y+rise;
			if (t>0) for (int end:CrownLandmarks.SIDES) {
				p.box(x,y,end*d,x,h,end*d,m.upper());
				p.put(x,y,end*(d+1),m.timber());
				p.put(x,y+1,end*d,m.timber());
				if (Math.abs(x)%4==0) p.box(x,y+1,end*d,x,h,end*d,m.post());
			}
			for (int z=-d-1;z<=d+1;z++) {
				boolean edge=Math.abs(z)>d;
				var tile=field.course(p.c.index,t,z,seed+Integer.signum(x));
				p.box(x,low,z,x,h,z,edge || t==0 ? m.post() : tile.block());
				if (x==0 || t>=3 && t%2==1)
					p.put(x,h+1,z,edge ? m.slab() : tile.slab());
				else p.stair(x,h+1,z,edge ? m.stair() : tile.stair(),x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		for (int end:CrownLandmarks.SIDES) {
			var face=p.at(0,end*d,end<0 ? 2 : 0);
			for (int x=1;x<=w-3;x++) {
				if (x%4==0) continue;
				for (int s:CrownLandmarks.SIDES) {
					face.across(x*s,y+2,0,Blocks.GLASS_PANE);
					face.across(x*s,y+3,0,m.transom());
					face.corbel(x*s,y+1,1,m.stair(),Direction.NORTH);
				}
			}
			face.box(-w+3,y+4,1,w-3,y+4,1,m.post());
			face.shutter(3-w,y+3,1,m.screen());
			face.shutter(w-3,y+3,1,m.screen());
			face.put(0,y+3,1,p.c.lamp);
			face.put(0,y+2,1,m.slab());
		}
		// The descending pitch leaves the full width of the flight clear.
		KingdomBuildings.flight(p,w,y-6);
		for (int z=-1;z<=2;z++) p.at(3-w,z,1).across(0,y+1,0,Blocks.SPRUCE_FENCE);
		p.put(3-w,y+1,-2,m.post());
		p.put(3-w,y+1,3,m.post());
		p.put(3-w,y+2,-2,Blocks.LANTERN);
		p.box(0,y+1,1-d,0,y+3,1-d,Blocks.BOOKSHELF);
		p.box(1,y+1,1-d,w-3,y+1,1-d,m.timber());
		p.put(1,y+2,1-d,HouseFront.pot(p.c.index));
		p.workstation(w-3,y+1,1-d,Blocks.BARREL);
		p.box(w-2,y+1,-1,w-2,y+1,d-2,m.timber());
		p.put(w-2,y+2,d-2,Blocks.LANTERN);
		p.workstation(w-2,y+2,0,switch(p.c.index) {
			case 0 -> Blocks.GRINDSTONE;
			case 2 -> Blocks.CAKE;
			case 4 -> Blocks.CARTOGRAPHY_TABLE;
			default -> Blocks.LECTERN;
		});
		p.stair(w-3,y+1,0,m.stair(),Direction.WEST);
		if (w>=7) {
			p.box(4-w,y+1,0,-1,y+1,1,m.post());
			p.put(4-w,y+2,0,Blocks.LANTERN);
			p.put(-1,y+2,1,seed%2==0 ? Blocks.CAKE : Blocks.FLOWER_POT);
		}
	}

	private static int rise(int t) {
		if (t<=2) return t*2;
		return 5+(t-3)/2;
	}
}
