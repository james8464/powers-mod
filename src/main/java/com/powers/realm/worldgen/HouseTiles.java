package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Weathering follows the gutter and runs back up the valleys of a roof.
 * Each tile family has the same step, slab and solid shapes so its joints still meet. */
record HouseTiles(Block block,Block stair,Block slab) {
	private static final HouseTiles[] EAVES={
			new HouseTiles(Blocks.NETHER_BRICKS,Blocks.NETHER_BRICK_STAIRS,Blocks.NETHER_BRICK_SLAB),
			new HouseTiles(Blocks.CUT_COPPER.waxed().weathered(),Blocks.CUT_COPPER_STAIRS.waxed().weathered(),Blocks.CUT_COPPER_SLAB.waxed().weathered()),
			new HouseTiles(Blocks.MUD_BRICKS,Blocks.MUD_BRICK_STAIRS,Blocks.MUD_BRICK_SLAB),
			new HouseTiles(Blocks.DEEPSLATE_TILES,Blocks.DEEPSLATE_TILE_STAIRS,Blocks.DEEPSLATE_TILE_SLAB),
			new HouseTiles(Blocks.DARK_PRISMARINE,Blocks.DARK_PRISMARINE_STAIRS,Blocks.DARK_PRISMARINE_SLAB),
			new HouseTiles(Blocks.POLISHED_BLACKSTONE_BRICKS,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB),
			new HouseTiles(Blocks.POLISHED_BLACKSTONE,Blocks.POLISHED_BLACKSTONE_STAIRS,Blocks.POLISHED_BLACKSTONE_SLAB)
	};

	private static final HouseTiles[] WEATHER={
			new HouseTiles(Blocks.MANGROVE_PLANKS,Blocks.MANGROVE_STAIRS,Blocks.MANGROVE_SLAB),
			new HouseTiles(Blocks.CUT_COPPER.waxed().exposed(),Blocks.CUT_COPPER_STAIRS.waxed().exposed(),Blocks.CUT_COPPER_SLAB.waxed().exposed()),
			new HouseTiles(Blocks.GRANITE,Blocks.GRANITE_STAIRS,Blocks.GRANITE_SLAB),
			new HouseTiles(Blocks.PRISMARINE_BRICKS,Blocks.PRISMARINE_BRICK_STAIRS,Blocks.PRISMARINE_BRICK_SLAB),
			new HouseTiles(Blocks.CUT_COPPER.waxed().weathered(),Blocks.CUT_COPPER_STAIRS.waxed().weathered(),Blocks.CUT_COPPER_SLAB.waxed().weathered()),
			new HouseTiles(Blocks.DEEPSLATE_BRICKS,Blocks.DEEPSLATE_BRICK_STAIRS,Blocks.DEEPSLATE_BRICK_SLAB),
			new HouseTiles(Blocks.DEEPSLATE_BRICKS,Blocks.DEEPSLATE_BRICK_STAIRS,Blocks.DEEPSLATE_BRICK_SLAB)
	};

	static HouseTiles field(HouseStyle m) {
		return new HouseTiles(m.roof(),m.tile(),m.ridge());
	}

	// A wet corner and a single repaired patch on the opposite pitch. Mutable
	// noise or a per-chunk origin would leave a cut down the centre of the roof.
	HouseTiles course(int city,int row,int z,int key) {
		int wet=(key&7)-4;
		if (row<=1 || row==2 && Math.abs(z-wet)<=3 || row==3 && z==wet) return EAVES[city];
		if (row>=3 && Math.abs(row-4)+Math.abs(z+wet)<=2 && key%3!=0) return WEATHER[city];
		return this;
	}

	// A projecting attic with a real recess and a short flashing over each cheek.
	// The ledge stays within the old eaves, even when the house is turned.
	static void eyebrow(KingdomLot p,int y,HouseStyle m,int city,boolean high) {
		if (!p.near(-2,-3,2,1)) return;
		int top=y+(high ? 7 : 5);
		for (int x=-2;x<=2;x++) {
			int a=Math.abs(x);
			int h=top-a;
			if (a<2) {
				p.box(x,y+1,-2,x,h-1,-1,a==0 ? m.upper() : m.post());
				p.box(x,y+1,0,x,h-1,0,m.post());
			}
			for (int v=-3;v<=1;v++) {
				p.put(x,h-1,v,v==1 ? m.post() : m.roof());
				if (a==0) p.put(x,h,v,m.ridge());
				else p.stair(x,h,v,v==1 ? m.stair() : m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		p.box(0,top-3,-1,0,top-2,-1,p.c.lamp);
		p.box(0,top-3,0,0,top-2,0,p.c.glass);
		p.put(0,top-4,1,m.timber());
		for(int side:CrownLandmarks.SIDES) {
			p.shutter(side,top-3,1,m.screen());
			p.corbel(side,top-4,1,m.stair(),Direction.NORTH);
		}
		if(city==3 || city==6) {
			p.put(-1,top-3,1,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(-2,top-3,1,city==6 ? Blocks.CHERRY_LEAVES : Blocks.OAK_LEAVES);
		}
	}

	// The eastern and western gables share a beam line. Wide trusses carry a
	// second row of vents and a light shaft directly above the stair.
	static void truss(KingdomLot face,int y,int w,int rise,HouseStyle m) {
		if (!face.near(1-w,0,w-1,1)) return;
		for(int sign:CrownLandmarks.SIDES) {
			face.put(sign,y+2,0,Blocks.STAINED_GLASS.white());
			face.put(sign,y+3,0,face.c.glass);
			for(int i=0;i<Math.min(3,w-3);i++) {
				int x=(w-2-i)*sign;
				face.put(x,y+2+i,0,m.timber());
				if (i>0) face.put(x,y+1+i,0,m.post());
			}
		}
		if (rise<8) return;
		face.box(-2,y+5,0,2,y+5,0,m.post());
		face.box(-1,y+5,1,1,y+5,1,m.slab());
		face.box(0,y+6,0,0,y+rise-2,0,face.c.lamp);
		face.box(0,y+6,1,0,y+rise-2,1,face.c.glass);
		if (w>=7) for(int sign:CrownLandmarks.SIDES) {
			face.box(sign,y+6,0,sign,y+rise-3,0,m.post());
			face.put(sign*2,y+6,0,m.timber());
		}
	}
}
