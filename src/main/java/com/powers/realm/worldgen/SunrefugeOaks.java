package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The arch was cut into an oak hanger. The two veterans on the downhill
 * side lean over the lane, their lower limbs cut back to admit tall carts. */
final class SunrefugeOaks {
	private SunrefugeOaks() {}
	private static final Block SAP=Blocks.OAK_WOOD, LEAF=Blocks.OAK_LEAVES;
	private static final int[][] TREES={
			{-27,70,14,1},{-25,67,9,0},{-9,73,12,1},{-5,68,16,3},{-17,62,14,1},
			{-15,57,11,0},{-9,55,16,1},{5,59,11,0},{9,52,15,3},{-11,47,14,1},
			{-18,43,17,0},{-24,47,13,3},{-26,36,12,2},{-36,40,18,1},{-45,36,16,0},
			{-56,42,14,1},{-60,34,11,2},{-71,42,15,3},{-76,29,14,0},{-76,18,10,0},
			{-78,8,14,2},{-76,-7,19,2},{-78,-23,16,1},{-73,-36,13,0},{-67,-32,10,0},
			{-54,-38,16,2},{-38,-35,17,3},{-28,-31,11,1},{-16,-38,12,2},{-6,-41,15,0},
			{5,-37,13,0},{17,-39,10,1},{25,-37,17,3},{47,-39,15,1},{64,-38,10,0},
			{69,-40,14,1},{53,44,14,2},{62,39,13,3},{42,38,10,0},{33,42,16,1},
			{29,36,11,2},{21,47,14,0},{17,42,12,2},{17,36,17,0}
	};

	static void paint(KingdomCanvas c) {
		for (var tree:TREES) {
			int x=tree[0],z=tree[1],h=tree[2];
			if (!c.near(x-8,z-8,x+8,z+8)) continue;
			oak(new KingdomLot(c,x,z,tree[3]),Sunrefuge.ground(x,z),h,hash(x,z));
		}
		if (c.near(-21,7,11,30)) orchard(c);
	}

	private static void oak(KingdomLot p,int y,int height,int seed) {
		int top=y+height;
		boolean old=height>=14;
		int lean=old?1:0;
		crown(p,lean,top,0,old?4:3,seed);
		crown(p,3,top-2,2,3,seed+1);
		crown(p,-3,top-3,1,3,seed+2);
		crown(p,0,top-3,-3,old?4:3,seed+3);
		if (old) {
			crown(p,5,top-5,-1,3,seed+4);
			crown(p,-1,top-6,4,3,seed+5);
			p.box(1,top-8,0,2,top-7,0,SAP);
			p.box(2,top-7,-1,4,top-6,-1,SAP);
			p.box(4,top-6,-1,5,top-5,-1,SAP);
			p.box(0,top-8,0,0,top-8,2,SAP);
			p.box(-1,top-8,2,-1,top-7,4,SAP);
		}
		p.box(0,y,0,0,top-4,0,SAP);
		p.box(lean,top-5,0,lean,top,0,SAP);
		p.box(-2,top-6,0,0,top-5,0,SAP);
		p.box(-2,top-5,1,-2,top-4,1,SAP);
		p.box(0,top-5,-3,0,top-4,0,SAP);
		p.box(0,top-4,1,2,top-4,1,SAP);
		p.box(2,top-4,2,3,top-3,2,SAP);
		for (int i=0;i<4;i++) {
			if (!old && i%2==0) continue;
			var foot=p.at(0,0,i);
			foot.box(0,y-3,1,0,y+(i==1?3:1),1,SAP);
			if (old && i!=2) foot.box(0,y-3,2,0,y,2,Blocks.ROOTED_DIRT);
		}
	}

	private static void crown(KingdomLot p,int x,int y,int z,int r,int seed) {
		if (!p.near(x-r,z-r,x+r,z+r)) return;
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int t=hash(i+seed,j),d=i*i+j*j+(t%5)-2;
			if (d>r*r) continue;
			int top=d<=3?2:d<=(r-1)*(r-1)?1:0;
			int drop=d<r*r-3?1:t%4==0?2:0;
			p.box(x+i,y-drop,z+j,x+i,y+top,z+j,t%12==0?Blocks.AZALEA_LEAVES:LEAF);
		}
	}

	// A small sitting wall and cuttings of the yellow hedge by the fork.
	private static void orchard(KingdomCanvas c) {
		for (int x=-20;x<=-12;x++) {
			int base=Sunrefuge.ground(x,9);
			c.box(x,base-1,9,x,base+1,9,Blocks.COBBLESTONE);
			if (x==-20 || x==-15 || x==-12) {
				c.put(x,base+2,9,Blocks.STRIPPED_OAK_WOOD);
				c.put(x,base+3,9,x==-15?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
			} else c.put(x,base+2,9,Blocks.MOSSY_COBBLESTONE_SLAB);
			if (x<-12) {
				int y=Sunrefuge.ground(x,10);
				c.put(x,y,10,Blocks.MOSS_BLOCK);
				c.put(x,y+1,10,x%3==0?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
			}
		}
		for (int z=18;z<=26;z++) {
			int x=z<21?7:8;
			int y=Sunrefuge.ground(x,z);
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			c.put(x,y+1,z,z%3==2?Blocks.OXEYE_DAISY:Blocks.DANDELION);
			if (z>=21 && z<25) c.put(x+1,Sunrefuge.ground(x+1,z)+1,z,Blocks.AZALEA_LEAVES);
		}
		for (int z=21;z<=24;z++) {
			int y=Sunrefuge.ground(-8,z);
			c.box(-8,y-1,z,-8,y+1,z,Blocks.MOSSY_COBBLESTONE);
			c.put(-8,y+2,z,z==21?Blocks.LANTERN:Blocks.STONE_SLAB);
		}
	}
}
