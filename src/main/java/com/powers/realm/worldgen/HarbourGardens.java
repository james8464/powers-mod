package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** A shaded landing on the long walk from the fish auction to the flower island. */
final class HarbourGardens {
	private HarbourGardens() {}

	static void plant(KingdomCanvas c) {
		if (c.near(-216,-355,-188,-326)) {
			reeds(c,-194,-349);
			reeds(c,-210,-335);
			reeds(c,-192,-346);
			c.box(-208,6,-350,-207,6,-350,Blocks.MELON);
			c.box(-208,5,-350,-207,5,-350,Blocks.GRASS_BLOCK);
			c.box(-210,6,-343,-210,6,-342,Blocks.SHORT_GRASS);
		}
		if (c.near(-220,-316,-158,-279)) {
			oak(c,-181,5,-294,1);
			oak(c,-192,5,-304,-1);
			oak(c,-205,5,-297,-1);
			c.box(-190,5,-296,-184,5,-294,Blocks.GRASS_BLOCK);
			for (int x=-189;x<=-185;x++) c.stair(x,6,-295,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			c.put(-184,6,-295,Blocks.OAK_LOG);
			c.put(-190,6,-295,Blocks.OAK_LOG);
			c.put(-190,7,-295,Blocks.POTTED_ORANGE_TULIP);
			c.put(-184,7,-295,Blocks.LANTERN);
		}
		if (c.near(-144,-316,-80,-279)) {
			oak(c,-96,5,-302,-1);
			oak(c,-116,5,-292,1);
			oak(c,-125,5,-284,1);
			c.box(-111,6,-307,-109,6,-306,Blocks.HAY_BLOCK);
			c.box(-111,7,-306,-110,7,-306,Blocks.HAY_BLOCK);
			c.put(-108,6,-307,Blocks.BARREL);
			c.put(-108,7,-307,Blocks.LANTERN);
			c.box(-111,5,-307,-108,5,-306,Blocks.COARSE_DIRT);
		}
		if (c.near(-60,-306,-30,-277)) {
			oak(c,-40,11,-295,1);
			oak(c,-57,11,-295,-1);
		}
	}

	private static void reeds(KingdomCanvas c,int x,int z) {
		// Put a fresh spring beneath each clump so the cane survives block updates.
		c.put(x,5,z,Blocks.SAND);
		c.put(x,4,z,Blocks.SANDSTONE);
		c.put(x+1,5,z,Blocks.WATER);
		c.put(x+1,4,z,Blocks.CLAY);
		c.box(x,6,z,x,8,z,Blocks.SUGAR_CANE);
	}

	private static void oak(KingdomCanvas c,int x,int y,int z,int lean) {
		if (!c.near(x-7,z-6,x+7,z+6)) return;
		c.box(x,y-2,z,x,y,z,Blocks.ROOTED_DIRT);
		c.box(x,y+1,z,x,y+6,z,Blocks.OAK_LOG);
		c.box(x+lean,y+4,z,x+lean,y+8,z,Blocks.OAK_LOG);
		c.line(x,y+4,z,x-lean*3,y+6,z+1,Blocks.OAK_WOOD);
		c.line(x+lean,y+6,z,x+lean*3,y+7,z-2,Blocks.OAK_WOOD);
		tuft(c,x-lean*3,y+6,z+1,3);
		tuft(c,x+lean*3,y+7,z-2,3);
		tuft(c,x,y+6,z-3,2);
		tuft(c,x+lean,y+9,z+1,3);
		c.put(x-lean,y+1,z,Blocks.MOSS_BLOCK);
		c.put(x-lean,y+2,z,Blocks.AZALEA);
	}

	private static void tuft(KingdomCanvas c,int x,int y,int z,int r) {
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int n=i*i+j*j;
			if(n>r*r+1 || n==0) continue;
			int top=y+(n<r*r-2 ? 1 : 0);
			int h=RealmLandscape.hash(x+i,z+j);
			if(n>=r*r && h%4==0) continue;
			c.box(x+i,y-(h%4==0?2:1),z+j,x+i,top,z+j,Blocks.OAK_LEAVES);
		}
		c.put(x,y+1,z,Blocks.OAK_LEAVES);
	}
}
