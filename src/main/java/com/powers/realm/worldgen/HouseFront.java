package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The frame is one block proud of the infill. Glazed shop bays sit under a separate canopy. */
final class HouseFront {
	private HouseFront() {}

	static Block pot(int colour) {
		return switch (colour) {
			case 0 -> Blocks.POTTED_POPPY;
			case 1 -> Blocks.POTTED_ORANGE_TULIP;
			case 2 -> Blocks.POTTED_DANDELION;
			case 3 -> Blocks.POTTED_FERN;
			case 4 -> Blocks.POTTED_BLUE_ORCHID;
			case 5 -> Blocks.POTTED_CORNFLOWER;
			default -> Blocks.POTTED_ALLIUM;
		};
	}

	static Block frame(int colour) {
		return switch (colour) {
			case 0 -> Blocks.POLISHED_ANDESITE;
			case 1 -> Blocks.DYED_TERRACOTTA.orange();
			case 2 -> Blocks.STRIPPED_OAK_LOG;
			case 4 -> Blocks.STRIPPED_SPRUCE_LOG;
			case 5 -> Blocks.POLISHED_BASALT;
			case 6 -> Blocks.STRIPPED_DARK_OAK_LOG;
			default -> Blocks.SPRUCE_LOG;
		};
	}

	static Block panel(int colour, int seed) {
		return switch (colour) {
			case 0 -> seed%2==0 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
			case 1 -> seed%3==0 ? Blocks.SMOOTH_SANDSTONE : Blocks.SMOOTH_QUARTZ;
			case 2 -> seed%2==0 ? Blocks.END_STONE_BRICKS : Blocks.SMOOTH_SANDSTONE;
			case 3 -> seed%3==0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.CALCITE;
			case 4 -> seed%3==0 ? Blocks.PRISMARINE_BRICKS : Blocks.QUARTZ_BRICKS;
			case 5 -> seed%2==0 ? Blocks.TUFF_BRICKS : Blocks.STONE_BRICKS;
			default -> seed%3==0 ? Blocks.CHERRY_PLANKS : Blocks.DYED_TERRACOTTA.white();
		};
	}

	static void wall(KingdomLot p, int w, int y, int side, int seed, boolean overhang) {
		int colour=p.c.index;
		Block beam=frame(colour);
		Block panel=panel(colour,seed);
		Block stone=switch (colour) {
			case 1, 2 -> Blocks.CUT_SANDSTONE;
			case 3 -> Blocks.MOSSY_COBBLESTONE;
			case 4 -> Blocks.PRISMARINE;
			case 5 -> Blocks.DEEPSLATE_BRICKS;
			default -> Blocks.COBBLESTONE;
		};
		p.box(-w,y+1,0,w,y+5,0,panel);
		p.box(-w,y+1,0,w,y+1,0,y==0 ? stone : p.c.timber);
		p.box(-w,y+6,0,w,y+6,0,p.c.timber);
		p.box(-w,y+6,1,w,y+6,1,beam);
		if (side==0) {
			// A shifted entry leaves a broad bay for goods on one side of a shop.
			int door=w<5 || seed%3==0 ? 0 : (seed%2==0 ? 1 : -1);
			bays(p,-w,door-2,y,seed,stone);
			bays(p,door+2,w,y,seed+1,stone);
			porch(p.at(door,0,0),y,seed,overhang);
		} else {
			bays(p,-w,w,y,seed+side,stone);
		}
	}

	private static void bays(KingdomLot p, int start, int end, int y, int seed, Block stone) {
		int count=Math.max(1,(end-start+2)/5);
		int a=start;
		post(p,a,y,stone);
		for (int i=1; i<=count; i++) {
			int b=start+(end-start)*i/count;
			post(p,b,y,stone);
			window(p,a+1,b-1,y,seed+i);
			a=b;
		}
	}

	private static void post(KingdomLot p, int x, int y, Block stone) {
		int colour=p.c.index;
		Block beam=frame(colour);
		p.box(x,y+1,0,x,y+5,0,beam);
		p.put(x,y+1,1,y==0 ? stone : p.c.timber);
		p.box(x,y+2,1,x,y+4,1,beam);
		p.stair(x,y+5,1,colour==0 || colour==5 ? Blocks.STONE_BRICK_STAIRS
				: colour==1 ? Blocks.QUARTZ_STAIRS : Blocks.DARK_OAK_STAIRS,Direction.NORTH);
	}

	private static void window(KingdomLot p, int a, int b, int y, int seed) {
		int colour=p.c.index;
		boolean wide=b-a>=3;
		boolean shop=y==0 && b-a>=2 && seed%3==0;
		Block sill=colour==0 || colour==5 ? Blocks.POLISHED_ANDESITE : p.c.timber;
		for (int x=a; x<=b; x++) {
			boolean shutter=wide && (x==a || x==b) && !shop;
			p.put(x,y+1,1,sill);
			p.box(x,y+2,0,x,y+4,0,shutter ? Blocks.SPRUCE_PLANKS : Blocks.GLASS);
			if (shutter) {
				p.stair(x,y+2,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				p.stair(x,y+4,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			} else {
				p.put(x,y+4,0,p.c.glass);
				if (x==(a+b)/2 && seed%3!=0) p.put(x,y+2,1,pot(colour));
				if (shop) {
					p.put(x,y+4,1,(x-a)%2==0 ? p.cloth() : Blocks.WOOL.white());
					if (x==a) p.put(x,y+2,1,Blocks.LANTERN);
				}
			}
			if (!shop) p.stair(x,y+5,1,p.tiles(),Direction.NORTH);
		}
		// The gardens in the canopy and orchard wards climb onto the eaves.
		if ((colour==3 || colour==6) && !shop) {
			p.box(a,y+5,1,b,y+5,1,colour==3 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES);
			p.box(a,y+3+seed%2,1,a,y+4,1,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	private static void porch(KingdomLot p, int y, int seed, boolean overhang) {
		int colour=p.c.index;
		p.box(-1,y+1,0,1,y+3,0,Blocks.AIR);
		p.box(-1,y+4,0,1,y+4,0,p.c.glass);
		p.put(0,y+4,0,p.c.lamp);
		p.box(-2,y+5,1,2,y+5,1,p.c.timber);
		if (y>0) {
			p.box(-2,y,1,2,y,2,Blocks.DARK_OAK_PLANKS);
			p.box(-2,y+1,2,2,y+1,2,Blocks.SPRUCE_SLAB);
			for (int s=-1; s<=1; s+=2) {
				p.put(2*s,y+1,2,p.c.timber);
				p.put(2*s,y+2,2,s<0 ? Blocks.LANTERN : pot(colour));
			}
		}
		if (overhang) {
			// Corbels below the balcony, clear of the way in.
			for (int s=-1; s<=1; s+=2) p.stair(2*s,y+5,2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		} else if (colour==1 || colour==6 || seed%4==0) {
			for (int x=-2; x<=2; x++) {
				Block stripe=x%2==0 ? p.cloth() : Blocks.WOOL.white();
				p.put(x,y+5,1,stripe);
				p.put(x,y+4,2,stripe);
			}
		} else {
			for (int x=-2; x<=2; x++) {
				int h=y+6-Math.abs(x);
				if (x==0) p.put(0,h,2,p.c.roof);
				else p.stair(x,h,2,p.tiles(),x<0 ? Direction.EAST : Direction.WEST);
				if (h>y+4) p.box(x,y+4,2,x,h-1,2,x==0 ? p.c.lamp : p.c.timber);
			}
		}
	}
}
