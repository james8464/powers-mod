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
			if (side==0) FirstStreet.shop(q.at(-16,101,3));
			else cottage(q,s,101+seed%3,5,seed,height(west,0,side),HousePlan.street(cross,side,0));
			KingdomCourts.tree(q,-9,114,seed,4);
			HouseYards.paint(q.at(-18,117,turn),side,false);
			cottage(q,s,134,4,seed+3,height(west,1,side),HousePlan.street(cross,side,1));
			KingdomCourts.tree(q,-8,142,seed+21,4);
			cottage(q,s,176,5,seed+8,height(west,2,side),HousePlan.street(cross,side,2));
			cottage(q,s,192,5,seed+5,height(west,3,side),HousePlan.street(cross,side,3));
			KingdomCourts.tree(q,-8,202,seed+7,4);
			cottage(q,s,210,4,seed+7,height(west,4,side),HousePlan.street(cross,side,4));
		} else {
			String east=EAST[cross];
			KingdomCourts.tree(q,9,97,seed,4);
			if (side==0) HouseTrades.paint(q.at(16,108,1));
			else cottage(q,s,108+seed%2,5,seed,height(east,0,side),HousePlan.street(cross,side,5));
			cottage(q,s,122,5,seed+2,height(east,1,side),HousePlan.street(cross,side,6));
			HouseYards.paint(q.at(17,136,turn),side,true);
			KingdomCourts.tree(q,9,145,seed+6,5);
			cottage(q,s,175,4,seed+1,height(east,2,side),HousePlan.street(cross,side,7));
			cottage(q,s,189,5,seed+9,height(east,3,side),HousePlan.street(cross,side,8));
			KingdomCourts.tree(q,15,209,seed+4,5);
			bench(q.at(8,210,turn));
		}
		if (side==0) {
			KingdomCourts.tree(q,s*19,155+s*3,seed+2,5);
			bench(q.at(s*15,155+s*4,turn));
		} else {
			cottage(q,s,154+s*2,5,seed+6,1+seed%2,HousePlan.street(cross,side,s<0 ? 9 : 10));
		}
		KingdomCourts.tree(q,s*7,165+s*2,seed+5,4);
	}

	private static int height(String row, int index, int side) {
		return row.charAt((index+side)%row.length())-'0';
	}

	private static void cottage(KingdomLot q, int s, int z, int w, int seed, int height, HousePlan plan) {
		if (!q.near(3*s,z-w-2,24*s,z+w+2)) return;
		int turn=s>0 ? 1 : 3;
		if (height==0) {
			plot(q.at(s*14,z,turn),seed);
			return;
		}
		// The shop setback leaves room for a lower shed facing the street.
		boolean shop=seed%4!=0;
		int x=shop ? 15+seed%3 : 14+seed/4%2;
		int d=x==17 ? 6 : 5;
		KingdomLot p=q.at(s*x,z,turn);
		plan.raise(p,w,d,height,seed);
		Block path=switch (q.c.index) {
			case 0 -> Blocks.STONE_BRICKS;
			case 1,2 -> Blocks.CUT_SANDSTONE;
			case 3 -> Blocks.ROOTED_DIRT;
			case 4 -> Blocks.SPRUCE_PLANKS;
			case 5 -> Blocks.TUFF_BRICKS;
			default -> Blocks.POLISHED_ANDESITE;
		};
		for (int u=-1; u<=1; u++) for (int v=d+1; v<x-2; v++) {
			p.put(u,0,v,path);
			p.put(u,1,v,Blocks.AIR);
		}
		int sign=seed%2==0 ? 1 : -1;
		int edge=x-7;
		KingdomLot forecourt=p.at(0,edge,0);
		if (shop) workshop(forecourt,sign,w,d-edge,seed);
		else {
			forecourt.stair(2*sign,1,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			forecourt.stair(3*sign,1,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			forecourt.put(4*sign,1,0,Blocks.SPRUCE_SLAB);
		}
		planter(forecourt,-sign,w,seed);
	}

	private static void planter(KingdomLot p, int s, int w, int seed) {
		var m=HouseStyle.of(p);
		boolean tall=seed%3!=0;
		for (int i=2; i<=w; i++) {
			int x=i*s;
			p.put(x,0,0,Blocks.ROOTED_DIRT);
			if (tall) {
				p.put(x,1,0,i==w ? m.foot() : Blocks.MOSS_BLOCK);
				p.shutter(x,1,1,m.screen());
			}
			Block bloom=flower(p.c.index);
			if (i< w || !tall) p.put(x,tall ? 2 : 1,0,i%2==0 ? bloom : Blocks.AZALEA_LEAVES);
		}
		if (tall) p.put(w*s,2,0,Blocks.LANTERN);
	}

	private static void workshop(KingdomLot p, int s, int w, int reach, int seed) {
		HouseStyle m=HouseStyle.of(p);
		int corner=w*s;
		p.box(2*s,0,reach+1,corner,0,0,m.foot());
		if (HouseFittings.at(p,seed).frontYard(p,s,w,reach,m)) return;
		switch (p.c.index) {
			case 0 -> {
				// A sloping pentice shelters the hearth, cooling trough and swage.
				p.box(2*s,1,reach+1,corner,2,reach+1,Blocks.BRICKS);
				p.workstation(3*s,1,reach+1,Blocks.BLAST_FURNACE);
				p.put(2*s,1,0,Blocks.ANVIL);
				p.put(3*s,1,0,Blocks.WATER_CAULDRON);
				p.put(corner,1,-1,Blocks.COAL_BLOCK);
				leanTo(p,s,w,reach,m);
			}
			case 1 -> {
				// A bolt is unwound between two spindles, over the vat.
				p.box(corner,1,0,corner,5,0,m.post());
				p.box(2*s,1,0,2*s,5,0,m.post());
				p.box(2*s,5,0,corner,5,0,m.timber());
				p.box(3*s,2,0,(w-1)*s,4,0,p.cloth());
				p.put(3*s,3,0,Blocks.WOOL.white());
				p.put(3*s,1,0,Blocks.WATER_CAULDRON);
				p.put(corner,6,0,Blocks.LANTERN);
			}
			case 2 -> {
				p.box(2*s,1,-1,corner,1,0,Blocks.SPRUCE_PLANKS);
				p.put(2*s,2,0,Blocks.CAKE);
				p.put(3*s,2,0,Blocks.FLOWER_POT);
				p.box(corner,2,-1,corner,3,-1,Blocks.HAY_BLOCK);
				p.put(corner,2,0,Blocks.PUMPKIN);
				leanTo(p,s,w,reach,m);
			}
			case 3 -> {
				p.box(corner,1,0,corner,4,0,Blocks.SPRUCE_FENCE);
				p.box(corner,5,reach+1,corner,5,0,m.post());
				p.box(2*s,4,0,corner,4,0,m.timber());
				p.box(2*s,5,0,corner,5,0,Blocks.AZALEA_LEAVES);
				p.box(3*s,4,1,corner,5,1,Blocks.OAK_LEAVES);
				p.box(corner,2,1,corner,4,1,Blocks.FLOWERING_AZALEA_LEAVES);
				p.hanging(2*s,3,0);
				p.box(2*s,1,0,corner,1,0,Blocks.SPRUCE_PLANKS);
				p.put(2*s,2,0,Blocks.POTTED_FERN);
				p.put(3*s,2,0,Blocks.POTTED_OAK_SAPLING);
			}
			case 4 -> {
				p.box(2*s,0,reach,corner,0,0,Blocks.SPRUCE_PLANKS);
				p.box(corner,1,-1,corner,5,-1,m.post());
				p.box(2*s,5,-1,corner,5,-1,m.post());
				p.line(corner,3,-1,2*s,5,-1,Blocks.SPRUCE_FENCE);
				p.box(2*s,3,-1,2*s,4,-1,Blocks.IRON_CHAIN);
				p.workstation(2*s,2,-1,Blocks.BARREL);
				p.workstation(corner,1,0,Blocks.BARREL);
				p.put(corner,2,0,Blocks.LANTERN);
			}
			case 5 -> {
				p.box(corner,1,0,corner,4,0,m.post());
				p.put(corner,5,0,Blocks.CHISELED_DEEPSLATE);
				p.put(corner,6,0,Blocks.SNOW);
				p.box(corner,4,reach+1,corner,4,0,m.timber());
				p.corbel((w-1)*s,4,0,m.stair(),s>0 ? Direction.EAST : Direction.WEST);
				p.put(2*s,1,0,Blocks.CARTOGRAPHY_TABLE);
				p.put(3*s,1,0,m.foot());
				p.put(3*s,2,0,Blocks.SOUL_LANTERN);
			}
			default -> {
				p.box(2*s,1,-1,corner,2,-1,Blocks.BOOKSHELF);
				p.box(2*s,3,-1,corner,3,-1,Blocks.CHERRY_SLAB);
				p.workstation(2*s,1,0,Blocks.LECTERN);
				p.put(3*s,1,0,Blocks.CHERRY_PLANKS);
				p.put(3*s,2,0,Blocks.POTTED_ALLIUM);
				leanTo(p,s,w,reach,m);
			}
		}
	}

	private static void leanTo(KingdomLot p, int s, int w, int reach, HouseStyle m) {
		p.box(w*s,1,0,w*s,4,0,m.post());
		p.box(2*s,4,0,w*s,4,0,m.timber());
		for (int i=2; i<=w; i++) {
			p.box(i*s,5,reach+1,i*s,5,-1,m.roof());
			p.stair(i*s,5,0,m.tile(),Direction.NORTH);
			p.put(i*s,4,1,m.ridge());
		}
		p.hanging(2*s,3,0);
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
