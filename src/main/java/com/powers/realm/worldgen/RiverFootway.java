package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A timber crossing repaired with paler oak boards. The middle bay remains
 * navigable from either bank, even with both seats of a boat occupied. */
final class RiverFootway {
	private RiverFootway() {}
	private static final Block HEART=Blocks.DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block FASTENING=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block KEY=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block MOSS=Blocks.MOSSY_STONE_BRICKS, BROKEN=Blocks.COBBLESTONE;
	private static final int[] SIDES={-1,1};

	static void paint(KingdomCanvas c) {
		if (c.near(-14,65,-4,103)) bridge(c);
		if (c.near(2,135,14,150)) returnStone(c);
		if (c.near(-35,34,-5,52)) overlook(c);
	}

	static int deck(int z) {
		return z<71 || z>97?80:z<74 || z>94?81:82;
	}

	private static void bridge(KingdomCanvas c) {
		var rail=new KingdomLot(c,-9,0,1);
		for (int z=Math.max(65,c.minZ);z<=Math.min(103,c.minZ+15);z++) {
			int h=deck(z);
			boolean trestle=z==66 || z==75 || z==93 || z==102;
			Direction rise=deck(z-1)>h?NORTH:deck(z+1)>h?SOUTH:null;
			for (int d=-2;d<=2;d++) {
				int x=-9+d;
				boolean patch=(z==79 && d<1 || z==80 || z==81 && d<=0 || z==87 && d>0 || z==88 && d>=0);
				Block plank=trestle?BEAM:patch?Blocks.OAK_PLANKS:Math.abs(d)==2?Blocks.DARK_OAK_PLANKS:Blocks.SPRUCE_PLANKS;
				c.put(x,h,z,plank);
				if (rise!=null) c.stair(x,h+1,z,Blocks.SPRUCE_STAIRS,rise);
				if (trestle) c.put(x,h-1,z,HEART);
			}
			for (int s:SIDES) {
				int x=-9+s*3;
				c.put(x,h,z,HEART);
				if (trestle) {
					int ground=RiverWorks.surface(x,z);
					c.box(x,ground,z,x,h+2,z,BEAM);
					c.put(x,79,z,FASTENING);
					c.put(x,h+1,z,HEART);
					c.put(x,h+3,z,Blocks.DARK_OAK_SLAB);
					c.put(x+s,h-1,z,HEART);
					if (z==93 && s>0 || z==75 && s<0) signal(c,x,h,z,s);
					else if (z==102 || z==66) c.put(x,h+3,z,Blocks.LANTERN);
				} else {
					rail.across(z,h+1,-s*3,Blocks.SPRUCE_FENCE);
					if (rise!=null) rail.across(z,h+2,-s*3,Blocks.SPRUCE_FENCE);
				}
				int k=Math.min(Math.abs(75-z),Math.abs(93-z));
				if (!trestle && k<4) {
					int base=Math.max(79,h-4+k);
					c.box(x,base,z,x,h-1,z,k==2?BEAM:HEART);
					if (k==1) c.put(x,base,z,FASTENING);
				}
			}
		}
	}

	private static void signal(KingdomCanvas c,int x,int h,int z,int s) {
		h++;
		c.box(x,h+2,z,x,h+5,z,HEART);
		c.box(x-2*s,h+5,z,x+s,h+5,z,BEAM);
		c.put(x,h+5,z,KEY);
		c.put(x,h+6,z,Blocks.SPRUCE_SLAB);
		c.put(x-2*s,h+4,z,Blocks.IRON_CHAIN);
		var p=new KingdomLot(c,x,z,0);
		p.corbel(-s,h+4,0,Blocks.DARK_OAK_STAIRS,s>0?EAST:WEST);
		p.hanging(-2*s,h+3,0);
	}

	private static void returnStone(KingdomCanvas c) {
		c.box(6,94,140,10,94,144,Blocks.ANDESITE);
		for (int s:SIDES) {
			c.put(8+s,94,142,BEAM);
			c.put(8,94,142+s,BEAM);
			c.put(8+2*s,94,142,FASTENING);
			c.box(8+3*s,92,143,8+3*s,95,143,MOSS);
			c.put(8+3*s,96,143,Blocks.OAK_FENCE);
			c.put(8+3*s,97,143,Blocks.LANTERN);
		}
		c.put(8,94,142,Blocks.LODESTONE);
		c.box(6,93,145,10,94,145,HEART);
		c.put(8,94,145,KEY);
		c.put(8,94,139,Blocks.COBBLESTONE);
	}

	private static void overlook(KingdomCanvas c) {
		// This natural screen is thick enough to break sight from the tents.
		// The gap opens onto the yard just east of the root.
		for (int x=-29;x<=-23;x++) for (int z=38;z<=44;z++) {
			int h=RiverWorks.surface(x,z);
			boolean edge=z==38 || x==-29 || x==-23;
			c.box(x,h-2,z,x,98,z,edge?Blocks.TUFF:Blocks.GRASS_BLOCK);
			if (!edge && x>=-27 && x<=-25 && z>=42) c.put(x,98,z,Blocks.COARSE_DIRT);
			if (z==38 && x!=-26) {
				c.put(x,99,z,x==-27?MOSS:BROKEN);
				if (x!=-25) c.put(x,100,z,x<=-28?Blocks.AZALEA_LEAVES:Blocks.MOSS_BLOCK);
			}
		}
		c.put(-26,98,40,MOSS);
		c.put(-26,99,38,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.box(-29,99,39,-29,100,42,Blocks.DARK_OAK_WOOD);
		c.box(-29,101,40,-29,101,41,Blocks.AZALEA_LEAVES);
		c.box(-23,99,39,-23,99,41,Blocks.MOSS_BLOCK);
		c.put(-23,100,41,Blocks.AZALEA_LEAVES);
		for (int i=0;i<5;i++) {
			int x=-9-3*i;
			int y=RiverWorks.surface(x,44);
			c.put(x,y,44,i==3?BROKEN:Blocks.MOSS_BLOCK);
			c.put(x,y+1,44,i==3?Blocks.MOSSY_COBBLESTONE_SLAB:Blocks.FERN);
		}
	}
}
