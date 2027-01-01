package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The surviving west walk and the torn eastern half of the chain court. */
final class FetterGate {
	private static final Block RED=Blocks.RED_NETHER_BRICKS, DARK=Blocks.NETHER_BRICKS;
	private static final Block CAP=Blocks.NETHER_BRICK_SLAB, STAIR=Blocks.RED_NETHER_BRICK_STAIRS;
	private static final Block IRON=Blocks.POLISHED_BLACKSTONE_BRICKS, SEAL=Blocks.CHISELED_NETHER_BRICKS;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed(), LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private FetterGate() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-23,44,23,74)) return;
		for (int z=44;z<=74;z++) for (int x=-21;x<=21;x++) {
			int a=Math.abs(x), ring=a+Math.abs(z-62);
			if (a>4 && Math.abs(a-18)>2 && Math.abs(z-48)>2 && Math.abs(z-68)>2 && ring>6) continue;
			Block tile=a<=2?Blocks.DYED_TERRACOTTA.red():a==3?RED:a==4?DARK:Blocks.CUT_SANDSTONE;
			if (ring<=6) tile=ring==6?IRON:ring==5 || ring==1?BRONZE:ring==3?SEAL:RED;
			else if (a==3 && z%5==3) tile=SEAL;
			else if (a==4 && z%5==3) tile=BRONZE;
			c.put(x,80,z,tile);
		}
		for (int s:SIDES) {
			for (int z=48;z<=68;z+=10) {
				pier(new KingdomLot(c,18*s,z,0),s>0 && z==58?5:13);
				if (z!=58) pier(new KingdomLot(c,6*s,z,0),z==48?16:20);
			}
			arc(new KingdomLot(c,12*s,68,0),6,89,false);
			arc(new KingdomLot(c,12*s,48,0),6,89,s>0);
			for (int z=53;z<=63;z+=10) arc(new KingdomLot(c,18*s,z,1),5,88,s>0);
			garden(c,s);
		}
		arc(new KingdomLot(c,0,68,0),6,95,false);
		// Two short stumps frame the open view north. The lost keystone lies in the east bed.
		for (int s:SIDES) {
			c.box(4*s,91,48,5*s,93,48,RED);
			c.put(4*s,94,48,CAP);
			c.put(4*s,90,48,Blocks.IRON_CHAIN);
			c.put(4*s,89,48,Blocks.IRON_CHAIN);
			new KingdomLot(c,4*s,48,0).hanging(0,88,0);
		}
	}

	private static void pier(KingdomLot p,int height) {
		int top=80+height;
		p.box(-1,81,-1,1,top,1,DARK);
		p.box(-2,81,-2,2,81,2,IRON);
		p.box(-1,82,-1,1,82,1,SEAL);
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.box(0,83,1,0,top,1,RED);
			face.stair(0,82,2,STAIR,Direction.NORTH);
			face.put(0,83,1,BRONZE);
			if (height<6) continue;
			face.corbel(0,top-4,2,STAIR,Direction.NORTH);
			face.put(0,top-3,2,SEAL);
			face.put(0,top-2,2,CAP);
			face.put(0,top-1,1,LIGHT);
			face.put(1,top+1,1,Blocks.RED_NETHER_BRICK_SLAB);
		}
		if (height<6) {
			p.put(1,top+1,-1,Blocks.CRACKED_NETHER_BRICKS);
			p.put(-1,top+1,0,CAP);
			return;
		}
		p.box(-1,top,-1,1,top,1,IRON);
		p.put(0,top+1,0,BRONZE);
		p.put(0,top+2,0,Blocks.RED_NETHER_BRICK_WALL);
		p.put(0,top+3,0,LIGHT);
		p.put(0,top+4,0,CAP);
	}

	private static void arc(KingdomLot p,int span,int spring,boolean broken) {
		for (int s:SIDES) for (int d=span-2;d>=1;d--) {
			int x=d*s, y=spring+span-d-2;
			if (broken) {
				if (d!=span-2) continue;
				// Leave the short stump at the centre of the east walk low.
				p.put(x,84,0,Blocks.CRACKED_NETHER_BRICKS);
				p.put(x,85,0,CAP);
				continue;
			}
			p.box(x,y,0,x,y+2,0,RED);
			p.corbel(x,y-1,0,STAIR,s>0?Direction.EAST:Direction.WEST);
			for (int side:SIDES) p.stair(x,y+1,side,Blocks.NETHER_BRICK_STAIRS,side>0?Direction.NORTH:Direction.SOUTH);
			p.put(x,y+3,0,CAP);
		}
		if (broken) return;
		int key=spring+span-2;
		p.box(0,key-1,0,0,key+1,0,BRONZE);
		p.box(0,key,-1,0,key,1,SEAL);
		p.put(0,key+2,0,DARK);
		p.put(0,key+3,0,Blocks.RED_NETHER_BRICK_WALL);
		p.box(0,key-5,0,0,key-2,0,Blocks.IRON_CHAIN);
		p.hanging(0,key-6,0);
	}

	private static void garden(KingdomCanvas c,int s) {
		for (int u=6;u<=15;u++) for (int z=51;z<=65;z++) {
			int x=u*s, d=Math.abs(u-11)+Math.abs(z-58);
			if (d>8 || s>0 && z+u>73) continue;
			c.put(x,80,z,d==8?Blocks.COARSE_DIRT:Blocks.MOSS_BLOCK);
			if (d==7 && z%3!=0) c.put(x,81,z,Blocks.AZALEA_LEAVES);
			else if (d==6) c.put(x,81,z,Blocks.SHORT_GRASS);
			else if (d==5 && u%2==0) c.put(x,81,z,Blocks.POPPY);
		}
		if (s<0) {
			c.box(-13,81,54,-9,81,62,Blocks.SMOOTH_SANDSTONE);
			c.box(-12,81,55,-10,81,61,Blocks.WATER);
			c.box(-11,81,58,-11,82,58,IRON);
			c.put(-11,83,58,BRONZE);
			c.put(-11,84,58,Blocks.LANTERN);
		} else {
			c.line(9,81,54,14,81,59,Blocks.CRACKED_NETHER_BRICKS);
			c.line(9,81,53,13,81,57,RED);
			c.put(12,82,56,SEAL);
			c.put(13,82,57,BRONZE);
			c.put(9,82,53,CAP);
			c.box(14,81,61,16,81,61,DARK);
			c.put(15,82,61,Blocks.RED_NETHER_BRICK_SLAB);
		}
	}
}
