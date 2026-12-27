package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Shop and cottage plots on the last stretch before the castle. Front doors face the wagon tracks. */
final class VillageFronts {
	private VillageFronts() {}

	// From palace to rampart on each bank. Zero leaves a working yard between neighbours.
	// The shop streets use a different run of heights on the three quieter approaches.
	private static final String[] WEST={"21213","32121","11201","20112","12002","31221","21201"};
	private static final String[] EAST={"1212","2301","2011","1120","2112","2231","1210"};

	static void bank(KingdomLot q, int s, int side, int seed) {
		if (!q.near(2*s,85,24*s,216)) return;
		int turn=s>0 ? 1 : 3;
		int cross=q.c.index;
		// Paint the verge first so paths can cut through it.
		verge(q,s,side,seed);
		if (s<0) {
			String west=WEST[cross];
			cottage(q,s,101+seed%3,5,seed,height(west,0,side));
			KingdomCourts.tree(q,-9,114,seed,4);
			plot(q.at(-18,117,turn),seed);
			cottage(q,s,134,4,seed+3,height(west,1,side));
			KingdomCourts.tree(q,-8,142,seed+21,4);
			cottage(q,s,176,5,seed+8,height(west,2,side));
			cottage(q,s,192,5,seed+5,height(west,3,side));
			KingdomCourts.tree(q,-8,202,seed+7,4);
			cottage(q,s,210,4,seed+7,height(west,4,side));
		} else {
			String east=EAST[cross];
			KingdomCourts.tree(q,9,97,seed,4);
			cottage(q,s,108+seed%2,5,seed,height(east,0,side));
			cottage(q,s,122,5,seed+2,height(east,1,side));
			plot(q.at(17,136,turn),seed+3);
			KingdomCourts.tree(q,9,145,seed+6,5);
			cottage(q,s,175,4,seed+1,height(east,2,side));
			cottage(q,s,189,5,seed+9,height(east,3,side));
			KingdomCourts.tree(q,15,209,seed+4,5);
			bench(q.at(8,210,turn));
		}
		if (side==0) {
			KingdomCourts.tree(q,s*19,155+s*3,seed+2,5);
			bench(q.at(s*15,155+s*4,turn));
		} else {
			cottage(q,s,154+s*2,5,seed+6,1+seed%2);
		}
		KingdomCourts.tree(q,s*7,165+s*2,seed+5,4);
	}

	private static int height(String row, int index, int side) {
		return row.charAt((index+side)%row.length())-'0';
	}

	private static void cottage(KingdomLot q, int s, int z, int w, int seed, int height) {
		if (!q.near(3*s,z-w-2,24*s,z+w+2)) return;
		int turn=s>0 ? 1 : 3;
		if (height==0) {
			plot(q.at(s*14,z,turn),seed);
			return;
		}
		int x=13+seed%4;
		var p=q.at(s*x,z,turn);
		int d=x>14 ? 6 : 5;
		KingdomBuildings.house(p,w,d,height,seed);
		for (int u=-1; u<=1; u++) {
			for (int v=d+1; v<x-2; v++) {
				int wear=RealmLandscape.hash(v+seed,u);
				Block path=switch(q.c.index) {
					case 0, 5 -> wear%4==0 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
					case 1, 2 -> wear%4==0 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE;
					case 4 -> Blocks.SPRUCE_PLANKS;
					default -> wear%3==0 ? Blocks.COARSE_DIRT : Blocks.GRAVEL;
				};
				p.put(u,0,v,path);
				p.put(u,1,v,Blocks.AIR);
			}
		}
		int sign=seed%2==0 ? 1 : -1;
		int a=sign*(w-1);
		for (int i=w-1; i<=w; i++) {
			int b=-i*sign;
			p.put(b,0,d+2,Blocks.MOSS_BLOCK);
			p.put(b,1,d+2,i==w ? Blocks.FLOWERING_AZALEA_LEAVES : flower(q.c.index));
		}
		// Trade goods spill onto just one side of the landing, keeping the path open.
		var yard=p.at(a,d+2,0);
		if (seed%4==1) {
			yard.put(0,1,0,q.c.base);
			yard.box(0,2,0,0,3,0,Blocks.DARK_OAK_FENCE);
			yard.put(0,4,0,Blocks.LANTERN);
		} else {
			yard.put(0,1,0,switch(q.c.index) {
				case 0 -> Blocks.POLISHED_ANDESITE;
				case 1 -> p.cloth();
				case 2 -> Blocks.HAY_BLOCK;
				case 3 -> Blocks.MOSS_BLOCK;
				case 4 -> Blocks.SPRUCE_LOG;
				case 5 -> Blocks.CHISELED_STONE_BRICKS;
				default -> Blocks.BOOKSHELF;
			});
			yard.put(0,2,0,switch(q.c.index) {
				case 0 -> Blocks.ANVIL;
				case 1 -> Blocks.WOOL.yellow();
				case 2 -> Blocks.PUMPKIN;
				case 3 -> Blocks.AZALEA;
				case 4 -> Blocks.LANTERN;
				default -> HouseFront.pot(q.c.index);
			});
		}
	}

	private static Block flower(int index) {
		return switch(index) {
			case 0, 1 -> Blocks.POPPY;
			case 2 -> Blocks.DANDELION;
			case 3, 4 -> Blocks.AZURE_BLUET;
			default -> Blocks.ALLIUM;
		};
	}

	private static void verge(KingdomLot q, int s, int side, int seed) {
		for (int z = 86; z <= 215; z++) {
			if (!q.near(3*s,z,6*s,z) || Math.abs(z-124)<5 || Math.abs(z-201)<5
					|| Math.abs(z-135)<3 || side==0 && Math.abs(z-156)<6) continue;
			int width = 2+(int)Math.round(Math.sin(z*.21+seed) + .75*Math.cos(z*.31+side));
			for (int i = 6-width; i <= 5; i++) {
				if (i<3) continue;
				int sample = RealmLandscape.hash(i*7+seed,z);
				if (sample%4==0) continue;
				int x = i*s;
				q.put(x,0,z,sample%5==1 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
				if (sample%6==1) q.put(x,1,z,flower(q.c.index));
				else if (sample%3==0) q.put(x,1,z,Blocks.SHORT_GRASS);
			}
		}
	}

	static void bench(KingdomLot p) {
		for (int i = -1; i <= 1; i++) p.stair(i,1,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		for (int i = -2; i <= 2; i += 4) p.put(i,1,0,Blocks.DARK_OAK_SLAB);
		p.put(-3,1,0,p.c.timber);
		p.put(-3,2,0,Blocks.LANTERN);
	}

	// Small trades spill outdoors. Residents have room to work behind the counter.
	private static void plot(KingdomLot p, int seed) {
		if (!p.near(-6,-6,6,6)) return;
		var c = p.c;
		switch (c.index) {
			case 0 -> {
				KingdomCourts.stall(p, seed);
				p.put(0,1,2,Blocks.SMITHING_TABLE);
				p.box(3,1,-2,4,6,-1,Blocks.BRICKS);
				p.box(3,7,-2,4,7,-1,Blocks.STONE_BRICKS);
				p.put(3,2,0,c.lamp);
			}
			case 1 -> {
				KingdomCourts.stall(p, seed);
				p.box(-4,1,5,4,1,5,c.timber);
				p.put(0,1,5,Blocks.LOOM);
				p.box(-3,2,5,-2,3,5,Blocks.WOOL.yellow());
				p.box(1,2,5,3,2,5,p.cloth());
			}
			case 2 -> {
				KingdomCourts.tree(p,-2,-2,seed,4);
				for (int x = 1; x <= 5; x++) {
					p.box(x,1,-3,x,1+seed%2,1,Blocks.HAY_BLOCK);
					p.put(x,1,3,x%2==0 ? Blocks.MELON : Blocks.PUMPKIN);
				}
				bench(p.at(-2,4,0));
			}
			case 3, 6 -> {
				KingdomCourts.tree(p,0,-1,seed,5);
				bench(p.at(0,4,0));
				for (int i = -4; i<=4; i+=2) {
					p.put(i,0,2,Blocks.MOSS_BLOCK);
					p.put(i,1,2,flower(c.index));
				}
			}
			case 4 -> {
				p.box(-5,-1,-5,5,0,4,Blocks.PRISMARINE);
				p.box(-4,0,-4,4,0,3,Blocks.WATER);
				p.box(-1,0,0,1,0,6,Blocks.SPRUCE_PLANKS);
				for (int x = -4; x <= 4; x += 8) {
					p.box(x,0,3,x,3,3,Blocks.DARK_OAK_LOG);
					p.put(x,4,3,Blocks.LANTERN);
				}
			}
			case 5 -> {
				KingdomCourts.stall(p,seed);
				p.box(-3,1,-2,-1,3,-2,Blocks.BOOKSHELF);
				p.put(0,1,2,Blocks.CARTOGRAPHY_TABLE);
			}
		}
	}
}
