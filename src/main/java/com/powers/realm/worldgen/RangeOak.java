package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The downhill limb was cut back to keep the archery flags visible. */
final class RangeOak {
	private RangeOak() {}

	static void build(KingdomLot p) {
		if (!p.near(-5,-5,8,6)) return;
		var wood=Blocks.OAK_WOOD;
		// The stone toe carries the exposed eastern roots over the edge of the cut.
		for(int x=-1;x<=2;x++) for(int z=-1;z<=2;z++) {
			if(x==2 && (z==-1 || z==2)) continue;
			int y=x==2?-1:0;
			p.box(x,-5,z,x,y-2,z,x==2?Blocks.MOSSY_COBBLESTONE:Blocks.TUFF);
			p.put(x,y-1,z,Blocks.ROOTED_DIRT);
			p.put(x,y,z,Blocks.MOSS_BLOCK);
			p.put(x,1,z,Blocks.AIR);
		}
		p.stair(-1,1,0,Blocks.OAK_STAIRS,Direction.EAST);
		p.stair(0,1,2,Blocks.OAK_STAIRS,Direction.NORTH);
		p.stair(2,0,1,Blocks.OAK_STAIRS,Direction.WEST);
		p.put(1,1,-1,Blocks.POPPY);
		p.put(-1,1,1,Blocks.AZALEA);
		p.put(1,1,2,Blocks.FLOWERING_AZALEA);
		// Five connected sprays leave a window over the lantern and the flight.
		spray(p,-3,8,1);
		spray(p,0,10,-2);
		spray(p,3,11,-1);
		spray(p,5,9,2);
		spray(p,3,8,4);
		p.box(0,1,0,0,5,0,Blocks.OAK_LOG);
		p.box(0,1,1,1,2,1,wood);
		p.box(1,2,0,1,8,0,wood);
		p.box(-2,5,0,0,5,0,wood);
		p.box(-2,5,1,-2,7,1,wood);
		p.box(-3,7,1,-2,7,1,wood);
		p.box(0,8,-1,1,8,0,wood);
		p.box(0,8,-2,0,10,-2,wood);
		p.box(2,7,0,2,10,0,wood);
		p.box(2,10,-1,3,10,-1,wood);
		p.box(1,6,1,3,6,1,wood);
		p.box(3,6,2,3,8,2,wood);
		p.box(3,8,2,5,8,2,wood);
		p.box(3,7,2,3,7,4,wood);
	}

	private static void spray(KingdomLot p,int x,int y,int z) {
		p.box(x-1,y-1,z-1,x+1,y,z+1,Blocks.OAK_LEAVES);
		p.box(x-2,y,z,x+2,y,z+1,Blocks.AZALEA_LEAVES);
		p.put(x,y,z+2,Blocks.OAK_LEAVES);
		p.put(x+1,y,z-2,Blocks.OAK_LEAVES);
		p.put(x-1,y+1,z,Blocks.RED_POPLAR_LEAVES);
		p.put(x,y+1,z,Blocks.AZALEA_LEAVES);
		p.put(x+1,y+1,z+1,Blocks.RED_POPLAR_LEAVES);
	}
}
