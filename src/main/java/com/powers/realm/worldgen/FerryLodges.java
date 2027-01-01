package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Workshops outside the Hub. In each workshop the public counter faces the ring path.
 * The steep roofs take their pitch from the trade inside, with different end profiles
 * for the drying loft, clock, hoist and glazed drafting room. */
final class FerryLodges {
	private FerryLodges() {}

	private record House(int x,int z,int turn,int w,int d,int eave,Block wall,Block roof,
						 Block lens,Block runner,int[] heights) {}
	private static final House[] LODGES = {
			new House(14,-71,0,5,6,10,Blocks.CALCITE,Blocks.BRICK_STAIRS,
					Blocks.STAINED_GLASS_PANE.red(),Blocks.CARPET.red(),new int[]{9,8,6,4,3,2,1}),
			new House(71,-15,1,4,7,5,Blocks.MUD_BRICKS,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),
					Blocks.STAINED_GLASS_PANE.orange(),Blocks.CARPET.orange(),new int[]{6,5,5,3,2,1}),
			new House(71,13,1,4,5,10,Blocks.SMOOTH_SANDSTONE,Blocks.SANDSTONE_STAIRS,
					Blocks.STAINED_GLASS_PANE.yellow(),Blocks.CARPET.yellow(),new int[]{7,6,5,4,2,1}),
			new House(14,71,2,5,6,10,Blocks.CALCITE,Blocks.DARK_PRISMARINE_STAIRS,
					Blocks.STAINED_GLASS_PANE.lime(),Blocks.CARPET.lime(),new int[]{6,6,5,5,4,3,1}),
			new House(-71,14,3,5,6,5,Blocks.STRIPPED_OAK_WOOD,Blocks.DARK_PRISMARINE_STAIRS,
					Blocks.STAINED_GLASS_PANE.lightBlue(),Blocks.CARPET.lightBlue(),new int[]{8,7,6,5,3,2,1}),
			new House(-71,-14,3,5,6,10,Blocks.SMOOTH_SANDSTONE,Blocks.DEEPSLATE_BRICK_STAIRS,
					Blocks.STAINED_GLASS_PANE.blue(),Blocks.CARPET.blue(),new int[]{8,7,5,4,3,2,1}),
			new House(-14,-71,0,5,5,5,Blocks.CALCITE,Blocks.DEEPSLATE_TILE_STAIRS,
					Blocks.STAINED_GLASS_PANE.purple(),Blocks.CARPET.purple(),new int[]{9,8,7,5,3,2,1}),
			new House(-13,71,2,4,5,5,Blocks.BRICKS,Blocks.SPRUCE_STAIRS,
					Blocks.GLASS_PANE,Blocks.CARPET.white(),new int[]{6,5,4,3,2,1})
	};
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};

	static void paint(KingdomCanvas c) {
		for (int i=0;i<LODGES.length;i++) {
			House h=LODGES[i];
			KingdomLot p=new KingdomLot(c,h.x,h.z,h.turn);
			if (!p.near(-h.w-3,-h.d-2,h.w+3,h.d+7)) continue;
			if (i==6) {
				VioletLodge.paint(c,h.x,h.z);
				continue;
			}
			frame(p,h);
			roof(p,h,i);
			rooms(p,h,i);
			FerryTrades.fit(p,h.w,h.d,i);
			FerryPorches.fit(p.at(0,h.d,0),i);
		}
	}

	private static void frame(KingdomLot p,House h) {
		int w=h.w,d=h.d;
		p.box(-w-1,1,-d-1,w+1,1,d+1,Blocks.AIR);
		p.box(-w,0,-d,w,0,d,Blocks.POLISHED_TUFF);
		p.box(-w+1,0,-d+1,w-1,0,d-1,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,d,1,0,d+4,Blocks.PACKED_MUD);
		p.box(-1,1,d,1,3,d+4,Blocks.AIR);
		for (int y=0;y<h.eave;y+=5) {
			if (y>0) p.box(-w+1,y,-d+1,w-1,y,d-1,Blocks.OAK_PLANKS);
			for (int turn=0;turn<4;turn++) {
				int a=turn%2==0?w:d;
				var f=p.at(0,0,turn).at(0,turn%2==0?d:w,0);
				f.box(-a,y+1,0,a,y+4,0,h.wall);
				f.box(-a,y+5,0,a,y+5,0,BEAM);
				if (y==0) f.box(-a,1,0,a,1,0,Blocks.TUFF_BRICKS);
				for (int s:SIDES) {
					int post=s*a;
					f.box(post,y+1,0,post,y+4,0,Blocks.SPRUCE_LOG);
					f.box(s*2,y+1,0,s*2,y+4,0,BEAM);
					f.corbel(post,y+4,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					f.corbel(2*s,y+4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
					if (y==0) {
						f.put(post,1,1,Blocks.POLISHED_TUFF);
						f.put(post,2,1,Blocks.SPRUCE_LOG);
						f.put(post,3,1,Blocks.SPRUCE_LOG);
						f.put(post,5,1,BRASS);
					}
					for (int x=3;x<a;x++) {
						f.across(x*s,y+2,0,Blocks.GLASS_PANE);
						f.across(x*s,y+3,0,h.lens);
						f.corbel(x*s,y+1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
						f.put(x*s,y+4,1,Blocks.DARK_OAK_SLAB);
					}
					if (turn!=0 || y!=0) {
						for (int n=2;n<=3;n++) f.across(s,y+n,0,h.lens);
						f.box(0,y+1,0,0,y+4,0,Blocks.STRIPPED_SPRUCE_LOG);
					}
				}
			}
		}
		p.box(-1,1,d,1,3,d,Blocks.AIR);
		p.box(-2,4,d,2,4,d+1,BEAM);
		for (int i=-3;i<=3;i++) p.stair(i,4,d+2,h.roof,Direction.NORTH);
		for (int s:SIDES) {
			p.box(2*s,1,d+2,2*s,3,d+2,Blocks.SPRUCE_LOG);
			p.put(2*s,1,d+2,Blocks.POLISHED_TUFF);
			p.corbel(s,3,d+2,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.shutter(s*2,2,d+1,Blocks.SPRUCE_TRAPDOOR);
			p.put(w*s,1,d+2,Blocks.POLISHED_TUFF_SLAB);
		}
		p.hanging(0,3,d+1);
	}

	private static void roof(KingdomLot p,House h,int trade) {
		int w=h.w,d=h.d,top=h.eave;
		for (int x=-w-1;x<=w+1;x++) {
			int a=Math.abs(x), y=top+h.heights[a];
			int prev=a==w+1?top:top+h.heights[a+1];
			for (int z=-d-1;z<=d+1;z++) {
				int b=Math.abs(z);
				boolean edge=b>d;
				if (b==d && a<w) {
					p.box(x,top+1,z,x,y-1,z,a==0?BEAM:h.wall);
					if (a==1) for (int j=2;j<=Math.min(4,y-top-2);j++) p.across(x,top+j,z,h.lens);
				}
				if (a==0) {
					p.put(0,y,z,BEAM);
					p.put(0,y+1,z,edge?BRASS:Blocks.DARK_OAK_SLAB);
				} else {
					Block spine=edge?Blocks.DARK_OAK_WOOD:Blocks.SPRUCE_PLANKS;
					p.box(x,Math.min(prev,y-1),z,x,y-1,z,spine);
					boolean light=trade==3 && a<=3 && b<d-1 && z%3!=0;
					if (light) p.box(x,y-1,z,x,y,z,Blocks.GLASS);
					else p.stair(x,y,z,edge?Blocks.DARK_OAK_STAIRS:h.roof,x>0?Direction.WEST:Direction.EAST);
				}
			}
		}
		// The deep gable ends are pegged into the roof truss. Keep the sign side
		// clear on the short buildings with their own projecting machinery.
		gable(p.at(0,-d,2),h);
		if (trade==0 || trade==3 || trade==5) gable(p.at(0,d,0),h);
		for (int s:SIDES) for (int z=-d;z<=d;z+=3)
			p.corbel((w+1)*s,top-1,z,Blocks.SPRUCE_STAIRS,s<0?Direction.EAST:Direction.WEST);
	}

	private static void gable(KingdomLot p,House h) {
		int y=h.eave;
		p.box(-h.w,y,1,h.w,y,1,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int s:SIDES) {
			int post=2*s;
			p.box(post,y+1,1,post,y+h.heights[2]-1,1,BEAM);
			p.put(post,y,1,BRASS);
			p.corbel(s,y+h.heights[2]-1,1,Blocks.SPRUCE_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.corbel(3*s,y+1,1,Blocks.DARK_OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
		}
		p.put(0,y+h.heights[2],1,BRASS);
		if (h.heights[0]>h.heights[2]+1) p.box(0,y+h.heights[2]+1,1,0,y+h.heights[0]-1,1,BEAM);
	}

	private static void rooms(KingdomLot p,House h,int trade) {
		int w=h.w,d=h.d;
		p.box(0,1,1,0,1,d-1,h.runner);
		p.box(-w+1,1,-d+1,-w+1,1,d-2,Blocks.SPRUCE_PLANKS);
		p.put(-w+1,2,d-2,Blocks.LANTERN);
		p.workstation(0,1,-d+1,FerryTrades.bench(trade));
		p.box(-w+1,4,0,w-2,4,0,BEAM);
		p.hanging(0,3,0);
		if (h.eave==5) return;
		// Leave a landing beyond the last tread, clear of the writing desk.
		for (int i=0;i<5;i++) {
			p.box(w-1,5,3-i,w-1,5,3-i,Blocks.AIR);
			p.stair(w-1,i+1,3-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			if (i!=0) p.box(w-1,1,3-i,w-1,i,3-i,Blocks.BOOKSHELF);
		}
		p.box(w-2,6,0,w-2,6,3,Blocks.SPRUCE_PLANKS);
		p.box(-2,6,d-1,trade==0?-1:1,6,d-1,Blocks.SPRUCE_PLANKS);
		p.put(-2,7,d-1,Blocks.LANTERN);
		// A low rail round the stairwell with a clear turn at the top.
		var rail=p.at(w-2,1,1);
		for (int x=-2;x<=1;x++) rail.across(x,7,0,Blocks.SPRUCE_FENCE);
		p.put(w-2,6,-1,Blocks.STRIPPED_SPRUCE_LOG);
		p.put(w-2,7,3,Blocks.SPRUCE_LOG);
		p.put(w-2,8,3,Blocks.LANTERN);
		p.box(-1,6,-2,0,6,2,h.runner);
		p.box(-w+1,6,0,-w+1,7,d-2,Blocks.BOOKSHELF);
		p.box(-w+1,10,0,w-1,10,0,BEAM);
		p.hanging(0,9,0);
	}

	static void counter(KingdomLot p,int i) {
		p.box(-1,1,-2,1,1,-2,Blocks.BARREL);
		p.box(-1,1,2,1,1,2,BEAM);
		p.put(0,2,-2,Blocks.LANTERN);
		p.workstation(-1,1,2,FerryTrades.bench(i));
		p.put(1,2,2,FerryTrades.good(i));
		p.put(1,2,-2,Blocks.FLOWER_POT);
	}
}
