package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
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
		if (!p.near(-w-2,-d-2,w+2,d+3)) return;
		var c = p.c;
		Block brick = switch (seed % 5) {
			case 0 -> Blocks.MUD_BRICKS;
			case 1 -> Blocks.BRICKS;
			case 2 -> Blocks.POLISHED_TUFF;
			default -> c.wall;
		};
		Block plaster = switch (seed % 4) {
			case 0 -> Blocks.CALCITE;
			case 1 -> Blocks.SMOOTH_SANDSTONE;
			case 2 -> Blocks.STRIPPED_OAK_WOOD;
			default -> c.wall;
		};
		p.box(-w,0,-d,w,0,d,c.base);
		p.box(-w+1,0,-d+1,w-1,0,d-1,Blocks.SPRUCE_PLANKS);
		for (int level = 0; level < levels; level++) {
			int y = level * 6;
			for (int turn = 0; turn < 4; turn++) {
				boolean front = turn == 0;
				int span = turn % 2 == 0 ? w : d;
				int reach = turn % 2 == 0 ? d : w;
				KingdomLot face = p.at(0,0,turn).at(0,reach,0);
				if (!face.near(-span-1,0,span+1,2)) continue;
				Block panel = level == 0 ? brick : plaster;
				face.box(-span,y+1,0,span,y+5,0,panel);
				face.box(-span,y+6,0,span,y+6,0,c.timber);
				for (int x = -span; x <= span; x++) {
					int a = Math.abs(x);
					if (a == span || a == 2 || a == span-4 && a > 3) {
						face.box(x,y+1,0,x,y+5,0,c.timber);
						face.put(x,y+1,1,level == 0 ? c.base : c.trim);
						face.stair(x,y+5,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					} else if (a > 2 || !front && a <= 1) {
						face.box(x,y+2,0,x,y+4,0,c.glass);
						if (a == 0 || a % 4 == 0) face.put(x,y+4,0,c.trim);
						face.put(x,y+1,1,Blocks.SPRUCE_SLAB);
					}
				}
				if (!front) continue;
				face.box(-1,y+1,0,1,y+3,0,Blocks.AIR);
				face.put(0,y+4,0,c.lamp);
				face.box(-2,y+5,1,2,y+5,2,c.roof);
				if (level > 0) {
					face.box(-3,y,1,3,y,2,Blocks.DARK_OAK_PLANKS);
					face.box(-3,y+1,2,3,y+1,2,Blocks.DARK_OAK_SLAB);
					face.put(-3,y+1,2,c.trim);
					face.put(3,y+1,2,c.trim);
				}
			}
			furnish(p,w,d,y,seed+level);
			if (level + 1 < levels) {
				p.box(-w+1,y+6,-d+1,w-1,y+6,d-1,Blocks.SPRUCE_PLANKS);
				p.box(-w+1,y+6,-2,-w+2,y+6,3,Blocks.AIR);
				for (int step = 0; step < 6; step++) {
					for (int x = -w+1; x <= -w+2; x++) {
						p.stair(x,y+1+step,3-step,Blocks.SPRUCE_STAIRS,Direction.NORTH);
					}
				}
			}
		}
		gable(p, w, d, levels*6, seed);
	}

	private static void furnish(KingdomLot p, int w, int d, int y, int seed) {
		var c = p.c;
		// A runner follows the open doorway. Keep the left bay free for the stairs.
		p.box(-1,y,1,1,y,d-1,p.cloth());
		p.box(0,y,1,0,y,d-1,c.trim);
		p.box(-1,y+1,-d+1,1,y+3,-d+1,Blocks.BOOKSHELF);
		p.put(-2,y+1,-d+1,Blocks.CRAFTING_TABLE);
		p.put(2,y+1,-d+1,switch (seed % 4) {
			case 0 -> Blocks.CARTOGRAPHY_TABLE;
			case 1 -> Blocks.SMITHING_TABLE;
			case 2 -> Blocks.LOOM;
			default -> Blocks.FLETCHING_TABLE;
		});
		p.box(w-1,y+1,-3,w-1,y+1,2,Blocks.SPRUCE_PLANKS);
		p.put(w-1,y+2,2,Blocks.LANTERN);
		p.box(1,y+1,-2,2,y+1,0,Blocks.DARK_OAK_SLAB);
		p.stair(0,y+1,-1,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.stair(3,y+1,-1,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.put(0,y+5,0,Blocks.IRON_CHAIN);
		p.put(0,y+4,0,c.lamp);
		if (w >= 8) {
			p.box(5,y+1,-d+1,w-1,y+3,-d+1,Blocks.BOOKSHELF);
			for (int i = 0; i < 3; i++) p.stair(5+i,y+1,3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		}
	}

	private static void gable(KingdomLot p, int w, int d, int y, int seed) {
		var c = p.c;
		Block tile = seed % 3 == 2 ? Blocks.DARK_OAK_STAIRS : p.tiles();
		for (int i = 0; i <= w+1; i++) {
			int h = y + i, width = w+1-i;
			if (i > 0) {
				for (int s = -1; s <= 1; s += 2) {
					p.box(-width,h,d*s,width,h,d*s,c.wall);
					p.put(0,h,d*s,c.timber);
					if (i <= 3 && width > 2) {
						p.put(-1,h,d*s,c.glass);
						p.put(1,h,d*s,c.glass);
					}
				}
			}
			for (int s = -1; s <= 1; s += 2) {
				int x = width * s;
				if (width == 0 && s > 0) continue;
				if (!p.near(x,-d-1,x,d+1)) continue;
				p.box(x,h,-d-1,x,h,d+1,c.roof);
				for (int z = -d-1; z <= d+1; z++) {
					if (width == 0 || Math.abs(z) == d+1) p.put(x,h+1,z,c.trim);
					else p.stair(x,h+1,z,tile,x < 0 ? Direction.EAST : Direction.WEST);
				}
				if (width == 0) {
					p.put(x,h+2,d+1,c.accent);
					p.put(x,h+2,-d-1,c.accent);
				}
			}
		}
		int x = seed % 2 == 0 ? w-2 : 2-w;
		p.box(x,y+2,-d+2,x+1,y+8,-d+3,Blocks.BRICKS);
		p.box(x,y+9,-d+2,x+1,y+9,-d+3,c.base);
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
