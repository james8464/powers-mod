package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.InnerTerraces.height;

/** Surveyed walkways between the palace and guilds. The cart track follows the centre
 * line vertically. Stairs turn into the plots so carts never have to traverse sideways. */
final class StreetCut {
	private StreetCut() {}

	private static final int[] PLOTS = {48,123,187};

	static int level(int city,int x,int z) {
		int a=Math.abs(x),b=Math.abs(z),low=Math.min(a,b),high=Math.max(a,b);
		if (low<=24 || high<=86 || high>=217) return 0;
		int ax=a<123 ? 91 : 155,az=b<123 ? 91 : 155;
		int du=Math.abs(a-ax),dv=Math.abs(b-az);
		if (Math.min(du,dv)>6 || du==dv) return height(city,x,z);
		boolean horizontal=dv<du;
		int axis=horizontal ? az : ax, sign=Integer.signum(horizontal ? z : x);
		int along=horizontal ? a : b, offset=(horizontal ? b : a)-axis;
		int centre=horizontal ? height(city,x,sign*axis) : height(city,sign*axis,z);

		// End the spur exactly at the edge of its foundation. On the steepest
		// banks the first stair can start one step closer to the road.
		if (Math.abs(along-48)<=3 || Math.abs(along-123)<=3 || Math.abs(along-187)<=3) {
			int span=7;
			int edge=sign*(axis+Integer.signum(offset)*span);
			int end=horizontal ? height(city,x,edge) : height(city,edge,z);
			int run=Math.max(span-2,Math.abs(end-centre));
			int steps=Math.max(0, Math.abs(offset)+run-span);
			return centre+(int)Math.round((end-centre)*steps/(double)run);
		}

		// At crossings taper each cut into the other road. Keep the centres at
		// their original heights for registered residents and existing saves.
		int raw=height(city,x,z);
		int cut=Math.min(Math.abs(du-dv),6-Math.abs(offset));
		return raw+Math.clamp(centre-raw,-cut,cut);
	}

	static int front(int city,int turn,int u,int v) {
		return switch (turn) {
			case 0 -> level(city,u,v);
			case 1 -> level(city,-v,u);
			case 2 -> level(city,-u,-v);
			default -> level(city,v,-u);
		};
	}

	static Block tread(int city) {
		return switch (city) {
			case 1,2 -> Blocks.SMOOTH_SANDSTONE_STAIRS;
			case 3,4 -> Blocks.SPRUCE_STAIRS;
			case 5 -> Blocks.TUFF_BRICK_STAIRS;
			default -> Blocks.STONE_BRICK_STAIRS;
		};
	}

	static Block flagstone(int city) {
		return switch (city) {
			case 1,2 -> Blocks.SMOOTH_SANDSTONE;
			case 3,4 -> Blocks.SPRUCE_PLANKS;
			case 5 -> Blocks.TUFF_BRICKS;
			default -> Blocks.STONE_BRICKS;
		};
	}

	// Both signs on both rings, including the walk between the two houses at the mill.
	static void spurs(KingdomLot q,int radius,int turn) {
		int city=q.c.index;
		for (int sign : CrownLandmarks.SIDES) for (int anchor : PLOTS) {
			int u=sign*anchor;
			if (!q.near(u-3,radius-6,u+3,radius+6)) continue;
			for (int side : CrownLandmarks.SIDES) {
				int span=radius==91 && side<0 && anchor==48 ? 5 : 7;
				for (int t=1;t<span;t++) {
					int v=radius+side*t;
					int here=front(city,turn,u,v);
					int prev=front(city,turn,u,v-1),next=front(city,turn,u,v+1);
					Direction rise=here>prev ? Direction.SOUTH : here>next ? Direction.NORTH : null;
					int width=t==span-1 || t<=2 ? 2 : 1;
					for (int i=-width;i<=width;i++) {
						if (rise!=null) q.stair(u+i,0,v,tread(city),rise);
						else q.put(u+i,0,v,Math.abs(i)==2 ? q.c.base : flagstone(city));
					}
					if (t<=2) continue;
					for (int s:CrownLandmarks.SIDES) {
						int x=u+s*(width+1);
						q.box(x,-2,v,x,0,v,q.c.base);
						if (t==span-1 && Math.abs(prev-next)>0 && (s<0)==(((city+turn+u+radius/32)&1)==0)) {
							q.put(x,1,v,HouseStyle.of(q).post());
							q.put(x,2,v,Blocks.LANTERN);
						}
					}
				}
			}
		}
	}
}
