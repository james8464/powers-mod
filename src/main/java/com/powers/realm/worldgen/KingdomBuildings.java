package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Livable guild houses, mills and covered walks. Stories are six blocks high. */
final class KingdomBuildings {
	private KingdomBuildings() {}

	static void row(KingdomLot p, int style) {
		for (int i = 0; i < 4; i++) {
			int seed = style * 7 + i * 11;
			int x = (i % 2 == 0 ? -1 : 1) * (10 + seed % 3);
			int z = (i < 2 ? -1 : 1) * (11 + (seed / 4) % 2);
			KingdomLot plot = p.at(x, z, i < 2 ? 0 : 2);
			if (i == 3 && style % 3 == 1) {
				KingdomCourts.tree(plot, -2, -2, seed, 5);
				KingdomCourts.stall(plot.at(2, 6, 0), seed);
			} else {
				house(plot, 5 + seed % 3, 6 + (seed / 3) % 2, 1 + (seed / 5) % 3, seed);
			}
		}
	}

	static void guild(KingdomLot p, int style) {
		house(p.at(0,-8,0), 11, 10, 3, style);
		KingdomCourts.fountain(p.at(0,13,0), 4);
		for (int s = -1; s <= 1; s += 2) {
			house(p.at(14*s,13,s > 0 ? 1 : 3), 6, 6, 1, style+2+s);
			KingdomCourts.tree(p, 18*s, -13, style+s+2, 3);
		}
	}

	static void house(KingdomLot p, int w, int d, int levels, int seed) {
		if (!p.near(-w-1,-d-1,w+1,d+2)) return;
		var m=HouseStyle.of(p);
		p.box(-w,0,-d,w,0,d,m.foot());
		p.box(-w+1,0,-d+1,w-1,0,d-1,Blocks.SPRUCE_PLANKS);
		for (int level=0; level<levels; level++) {
			int y = level*6;
			for (int turn=0; turn<4; turn++) {
				int span = turn%2==0 ? w : d;
				int reach = turn%2==0 ? d : w;
				KingdomLot face = p.at(0,0,turn).at(0,reach,0);
				if (face.near(-span,0,span,turn==0 ? 2 : 1))
					HouseFront.wall(face,span,y,turn,seed,level+1<levels);
			}
			furnish(p,w,d,y,seed+level);
			if (level + 1 < levels) {
				p.box(-w+1,y+6,-d+1,w-1,y+6,d-1,Blocks.SPRUCE_PLANKS);
				flight(p,w,y);
			}
		}
		HouseRoof.build(p,w,d,levels*6,seed);
	}

	static void flight(KingdomLot p, int w, int y) {
		p.box(-w+1,y+6,-2,-w+2,y+6,3,Blocks.AIR);
		for (int step=0; step<6; step++) {
			for (int x=-w+1; x<=-w+2; x++)
				p.stair(x,y+1+step,3-step,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
	}

	private static void furnish(KingdomLot p, int w, int d, int y, int seed) {
		// The entry and both landings of the stair stay clear. A transverse ceiling beam
		// carries the light, in line with the external corbels rather than the glazing.
		var m=HouseStyle.of(p);
		p.box(-1,y,0,1,y,d-1,m.timber());
		p.box(0,y,0,0,y,d-1,p.cloth());
		p.box(-w+3,y+5,0,w-1,y+5,0,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.put(0,y+4,0,Blocks.IRON_CHAIN);
		p.hanging(0,y+3,0);
		p.box(w-1,y+1,1,w-1,y+1,d-1,m.timber());
		p.put(w-1,y+2,d-2,HouseFront.pot(p.c.index));
		p.put(w-1,y+2,1,Blocks.LANTERN);
		if (y==0) {
			p.put(-1,1,-d+1,Blocks.CRAFTING_TABLE);
			p.workstation(0,1,-d+1,switch(p.c.index) {
				case 0 -> Blocks.SMITHING_TABLE;
				case 1 -> Blocks.LOOM;
				case 2 -> Blocks.HAY_BLOCK;
				case 3 -> Blocks.FLETCHING_TABLE;
				case 4 -> Blocks.BARREL;
				case 5 -> Blocks.CARTOGRAPHY_TABLE;
				default -> Blocks.BOOKSHELF;
			});
			p.put(1,1,-d+1,m.timber());
			p.put(1,2,-d+1,Blocks.LANTERN);
			p.box(w-2,1,-d+1,w-1,4,-d+2,Blocks.BRICKS);
			p.box(w-2,5,-d+1,w-1,6,-d+2,m.foot());
			p.workstation(w-2,1,-d+2,Blocks.FURNACE);
			p.put(w-2,2,-d+2,Blocks.SHROOMLIGHT);
			p.shutter(w-2,2,-d+3,Blocks.IRON_TRAPDOOR);
			p.corbel(w-2,3,-d+3,m.stair(),Direction.NORTH);
		} else {
			p.box(-1,y+1,-d+1,w-1,y+3,-d+1,Blocks.BOOKSHELF);
			p.box(-1,y+4,-d+1,w-1,y+4,-d+1,m.slab());
			p.stair(w-2,y+1,2,m.stair(),Direction.WEST);
		}
		if (w>=5) {
			p.box(1,y+1,-1,2,y+1,0,m.timber());
			p.put(2,y+2,0,seed%2==0 ? HouseFront.pot(p.c.index) : Blocks.FLOWER_POT);
			p.stair(0,y+1,-1,m.stair(),Direction.WEST);
			p.stair(3,y+1,-1,m.stair(),Direction.EAST);
		}
		if (w>=8) {
			p.box(4,y+1,-d+1,w-3,y+3,-d+1,Blocks.BOOKSHELF);
			for (int i=0; i<3; i++) p.stair(5+i,y+1,3,m.stair(),Direction.SOUTH);
		}
	}

	static void windmill(KingdomLot p, int style) {
		var c = p.c;
		house(p.at(0,-7,0), 6, 6, 3, style);
		if (p.near(-15,0,15,5)) {
			p.box(-1,17,0,1,19,4,c.timber);
			for (int turn = 0; turn < 4; turn++) {
				int u = turn % 2 == 0 ? 1 : 0, v = 1-u;
				int sign = turn < 2 ? 1 : -1;
				for (int i = 2; i <= 15; i++) {
					for (int j = 0; j <= (i < 5 ? 0 : 4); j++) {
						int bend = i / 3 - j;
						int x = sign * (u * i - v * bend), y = 18 + sign * (v * i + u * bend);
						p.put(x,y,3,j == 0 ? c.timber : j == 4 ? p.cloth() : Blocks.WOOL.white());
					}
				}
			}
			p.put(0,18,5,c.lamp);
		}
		for (int s = -1; s <= 1; s += 2) {
			for (int x = 5; x <= 19; x++) {
				p.box(x*s,0,9,x*s,0,20,Blocks.DIRT);
				if (x % 4 == 0) p.box(x*s,0,9,x*s,0,20,Blocks.WATER);
				else p.box(x*s,1,9,x*s,1,20,x % 3 == 0 ? Blocks.MELON : Blocks.PUMPKIN);
			}
			p.box(12*s,1,-14,17*s,2,-11,Blocks.HAY_BLOCK);
			p.box(13*s,3,-13,16*s,3,-12,Blocks.HAY_BLOCK);
			KingdomCourts.tree(p, 16*s, -4, style+s+2, 3);
		}
	}

	static void cloister(KingdomLot p, int style) {
		var c = p.c;
		for (int turn = 0; turn < 4; turn++) {
			KingdomLot wing = p.at(0,0,turn);
			if (!wing.near(-21,12,21,21)) continue;
			wing.box(-20,0,13,20,0,20,Blocks.POLISHED_ANDESITE);
			wing.box(-20,1,20,20,7,20,c.wall);
			for (int x = -18; x <= 18; x += 6) {
				wing.box(x-1,1,13,x+1,1,15,c.base);
				wing.box(x,2,14,x,6,14,c.trim);
				wing.box(x-1,6,14,x+1,7,14,c.trim);
				wing.put(x,6,13,c.lamp);
				if (Math.abs(x) == 18 || x == 0) continue;
				wing.box(x-1,2,20,x+1,6,20,c.glass);
				wing.box(x,1,19,x,3,19,Blocks.BOOKSHELF);
			}
			wing.box(-2,1,19,2,5,20,Blocks.AIR);
			wing.box(-1,1,13,1,5,15,Blocks.AIR);
			wing.put(0,6,14,c.lamp);
			for (int i = 0; i < 5; i++) {
				wing.box(-21+i,8+i,12+i,21-i,8+i,21-i,i == 4 ? c.trim : c.roof);
			}
		}
		KingdomCourts.fountain(p,5);
		for (int i = 0; i < 4; i++) KingdomCourts.tree(p.at(0,0,i), 8, 8, style+i, 3);
	}
}
