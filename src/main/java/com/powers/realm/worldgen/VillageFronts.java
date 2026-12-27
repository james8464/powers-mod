package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Shop and cottage plots on the last stretch before the castle. Front doors face the wagon tracks. */
final class VillageFronts {
	private VillageFronts() {}

	static void bank(KingdomLot q, int s, int side, int seed) {
		if (!q.near(3*s,85,24*s,216)) return;
		int turn = s>0 ? 1 : 3;
		int cross = q.c.index;
		if (s < 0) {
			cottage(q, s, 101+seed%3, 5, seed);
			KingdomCourts.tree(q, -9, 114, seed, 4);
			plot(q.at(-18,117,turn), seed);
			cottage(q, s, 134, 4, seed+3);
			KingdomCourts.tree(q,-8,142,seed+21,4);
			cottage(q, s, 176, 5, seed+8);
			if (cross==3 || cross==4) plot(q.at(-15,191,turn),seed+5);
			else cottage(q,s,192,5,seed+5);
			KingdomCourts.tree(q,-8,202,seed+7,4);
			cottage(q,s,210,4,seed+7);
		} else {
			KingdomCourts.tree(q, 9, 97, seed, 4);
			cottage(q, s, 108+seed%2, 5, seed);
			cottage(q, s, 122, 5, seed+2);
			plot(q.at(17,136,turn), seed+3);
			KingdomCourts.tree(q,9,145,seed+6,5);
			cottage(q, s, 175, 4, seed+1);
			cottage(q, s, 189, 5, seed+9);
			KingdomCourts.tree(q,15,209,seed+4,5);
			bench(q.at(8,210,turn));
		}
		if (side==0) {
			KingdomCourts.tree(q,s*19,155+s*3,seed+2,5);
			bench(q.at(s*15,155+s*4,turn));
		} else {
			cottage(q,s,154+s*2,5,seed+6);
		}
		KingdomCourts.tree(q,s*7,165+s*2,seed+5,4);
		verge(q,s,side,seed);
	}

	private static void cottage(KingdomLot q, int s, int z, int w, int seed) {
		int x = 12+seed%5;
		if (!q.near(4*s,z-w-2,24*s,z+w+2)) return;
		var p = q.at(s*x,z,s>0 ? 1 : 3);
		int d = x > 14 ? 6 : 5;
		KingdomBuildings.house(p,w,d,seed%4==1 || seed%7==0 ? 2 : 1,seed);
		for (int u = -1; u <= 1; u++) {
			for (int v = d+1; v < x-2; v++) {
				int wear = RealmLandscape.hash(v+seed,u);
				p.put(u,0,v,wear%3==0 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
			}
		}
		for (int i = 0; i < 2; i++) {
			int a = (i==0 ? -1 : 1)*(w-1);
			p.put(a,0,d+2,Blocks.MOSS_BLOCK);
			p.put(a,1,d+2,i==0 ? Blocks.FLOWERING_AZALEA_LEAVES : flower(q.c.index));
			if (seed%3==i) {
				p.box(a,1,d+2,a,3,d+2,Blocks.DARK_OAK_FENCE);
				p.put(a,4,d+2,Blocks.LANTERN);
			}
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
