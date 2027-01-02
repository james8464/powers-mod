package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The broken east road. Coordinates trace the two lips, not the centreline,
 * so one bank can retreat while the other still carries the old pavement. */
final class IrisfallFault {
	private IrisfallFault() {}

	// Easting, north lip, south lip.
	private static final int[][] ROAD={
			{113,355,355},{121,357,359},{128,354,360},{133,355,366},
			{139,358,370},{144,356,372},{149,353,368},{153,354,366},
			{159,359,365},{163,361,370},{171,362,368},{177,366,369},{185,362,362}
	};
	private static final int[][] NORTH={{127,349,349},{132,350,353},{143,358,363}};
	private static final int[][] SOUTH={{152,364,366},{157,369,374},{166,376,378},{171,378,378}};

	private static double cut(int[][] lip,int x,int z) {
		if (x<lip[0][0] || x>lip[lip.length-1][0]) return -10;
		for (int i=1;i<lip.length;i++) {
			var b=lip[i];
			if (x>b[0]) continue;
			var a=lip[i-1];
			double t=(x-a[0])/(double)(b[0]-a[0]);
			return Math.min(z-a[1]-t*(b[1]-a[1]),a[2]+t*(b[2]-a[2])-z);
		}
		return -10;
	}

	static void paint(KingdomCanvas c) {
		if (c.index!=6 || !c.near(113,348,185,379)) return;
		for (int x=Math.max(c.minX,113);x<=Math.min(c.minX+15,185);x++) {
			int south=x<=125?361:x<=128?362:379;
			for (int z=Math.max(c.minZ,348);z<=Math.min(c.minZ+15,south);z++) {
				double lip=Math.max(cut(ROAD,x,z),Math.max(cut(NORTH,x,z),cut(SOUTH,x,z)));
				if (lip< -4) continue;
				double edge=lip+noise(x,z,2)*1.18;
				if (edge< -2.6) continue;
				column(c,x,z,edge);
			}
		}
		// Splinters of the turf still caught in the tear.
		c.put(135,22,362,Blocks.DIRT);
		c.put(136,22,362,Blocks.GRASS_BLOCK);
		c.put(136,23,362,Blocks.ALLIUM);
		c.put(140,20,360,Blocks.ROOTED_DIRT);
		c.put(147,21,365,Blocks.DIRT);
		c.put(151,19,358,Blocks.COARSE_DIRT);
		c.put(166,22,364,Blocks.GRASS_BLOCK);
		stump(c,128,353,1);
		stump(c,154,352,-1);
		stump(c,173,371,1);
		shelf(c);
	}

	private static void column(KingdomCanvas c,int x,int z,double edge) {
		int ripple=(int)Math.round(3*noise(x,z,6)+noise(x,z,2));
		int floor=-3+ripple+Math.max(0,(int)(4-edge));
		int seam=hash(x,z);
		// Long tilted seams cross the break. The upper dark glass cuts
		// through the older limestone, down to a narrow glowing root.
		double tilt=(x-143)*.26+(z-364)*.37;
		for (int y=floor;y<=22;y++) {
			double depth=22-y;
			double split=edge+noise(x+z,y,4)*.94-depth*.066;
			if (y>floor && split>0) {
				c.put(x,y,z,Blocks.AIR);
				continue;
			}
			int layer=Math.floorMod((int)Math.floor(y+tilt+ripple),17);
			Block rock=layer<2?Blocks.CALCITE:layer<5?Blocks.DIORITE:
					layer<9?Blocks.ANDESITE:layer<14?Blocks.STONE:Blocks.TUFF;
			if (y==22 && edge< -1.55) continue;
			if (y==22 || (y>=18+ripple && split> -1.8) || layer>=15 || y==floor) {
				double vein=noise(x+z,y,3);
				rock=vein>.31 || y==floor && seam%4==0 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN;
			}
			c.put(x,y,z,rock);
		}
		if (edge>= -1.55) c.box(x,23,z,x,24,z,Blocks.AIR);
	}

	private static void stump(KingdomCanvas c,int x,int z,int side) {
		c.box(x,19,z,x,26,z,Blocks.OAK_LOG);
		c.box(x+side,21,z,x+side,24,z,Blocks.OAK_WOOD);
		c.box(x,21,z+1,x,23,z+1,Blocks.STRIPPED_OAK_LOG);
		c.put(x-side,23,z,Blocks.OAK_WOOD);
		c.put(x,24,z+1,Blocks.OAK_SLAB);
	}

	private static void shelf(KingdomCanvas c) {
		if (!c.near(138,368,145,377)) return;
		// A maintenance stair cut back into the bank. Two blocks wide
		// so there is room to carry someone up from the landing.
		for (int x=140;x<=141;x++) for (int i=0;i<5;i++) {
			int z=376-i,y=22-i;
			c.box(x,y-4,z,x,y-1,z,Blocks.TUFF);
			c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
			c.box(x,y+1,z,x,25,z,Blocks.AIR);
		}
		for (int x=138;x<=145;x++) {
			int front=x==138 || x==145?370:x==139 || x==144?369:368;
			for (int z=front;z<=371;z++) {
				c.box(x,15,z,x,16,z,Blocks.ANDESITE);
				c.put(x,17,z,z==front?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
				c.box(x,18,z,x,24,z,Blocks.AIR);
			}
			c.box(x,13,front+1,x,14,372,Blocks.TUFF);
			c.box(x,11,front+2,x,12,372,Blocks.STONE);
		}
		for (int x:new int[]{139,144}) {
			c.box(x,13,369,x,18,369,Blocks.DARK_OAK_WOOD);
			c.put(x,19,369,Blocks.LANTERN);
		}
		c.put(143,17,368,Blocks.AIR);
		c.put(144,18,371,Blocks.BARREL);
		c.put(143,18,371,Blocks.CRAFTING_TABLE);
		c.put(142,18,371,Blocks.SPRUCE_SLAB);
	}
}
