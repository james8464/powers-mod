package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The trade road ends at a different kind of public space in each city. Keep the five
 * central blocks either side of the axis clear for the procession and the return journey. */
final class PalaceWalks {
	private PalaceWalks() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-34,21,34,76)) return;
		for (int s:CrownLandmarks.SIDES) {
			switch (c.index) {
				case 0 -> brazier(c,s);
				case 1 -> waterSteps(c,s);
				case 2 -> bellWalk(c,s);
				case 3 -> fernBank(c,s);
				case 4 -> tideGauge(c,s);
				case 5 -> milestone(c,s);
				case 6 -> lanternWalk(c,s);
			}
		}
	}

	private static void brazier(KingdomCanvas c,int s) {
		int x=s*9;
		if (!c.near(x-3,41,x+3,47)) return;
		c.box(x-2,1,42,x+2,1,46,Blocks.POLISHED_TUFF);
		c.box(x-1,2,43,x+1,3,45,Blocks.TUFF_BRICKS);
		for (int i=0;i<4;i++) {
			var f=new KingdomLot(c,x,44,i);
			f.stair(0,2,2,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
			f.corbel(0,4,2,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.NORTH);
			f.box(-1,5,2,1,5,2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
			f.put(1,5,1,Blocks.CHISELED_POLISHED_BLACKSTONE);
			f.across(0,6,2,Blocks.IRON_BARS);
			f.put(1,6,1,Blocks.LANTERN);
		}
		c.box(x-1,4,43,x+1,4,45,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.box(x-1,5,44,x+1,5,44,Blocks.MAGMA_BLOCK);
		c.box(x,5,43,x,5,45,Blocks.MAGMA_BLOCK);
		c.put(x,6,44,Blocks.SHROOMLIGHT);
		c.put(x,7,44,Blocks.STAINED_GLASS.orange());
	}

	private static void waterSteps(KingdomCanvas c,int s) {
		// Three basins separated by crossing stones. The return path bends around a
		// low orange hedge, winding between the basins and the shade trees.
		if (!c.near(-23,21,23,65)) return;
		for (int z=21;z<=58;z++) {
			int panel=(z-21)%13, bend=panel<2 || panel>6 ? 1 : 0;
			for (int a=6;a<=19;a++) {
				int x=a*s;
				if (a>=11 && a<=15 && panel<=8 && z<=55) {
					if (a==13 && panel==4) continue;
					int d=Math.max(Math.abs(13-a),Math.abs(panel-4)-2);
					if (d<2) {
						c.put(x,0,z,Blocks.WATER);
					} else {
						c.put(x,0,z,Blocks.CUT_SANDSTONE);
						if (panel!=4) c.put(x,1,z,Blocks.QUARTZ_SLAB);
					}
				} else if (a==7+bend && panel<=8 && z<=55) {
					c.put(x,0,z,Blocks.MOSS_BLOCK);
					c.put(x,1,z,panel==4 ? Blocks.ORANGE_TULIP : Blocks.AZALEA_LEAVES);
					if (panel==1 || panel==7) c.put(x,2,z,Blocks.AZALEA_LEAVES);
				} else c.put(x,0,z,a==6 || a==18 || panel==10 ? Blocks.BRICKS : Blocks.SMOOTH_SANDSTONE);
			}
		}
		for (int z=32;z<=58;z+=13) {
			int x=(s>0 ? 17 : 18)*s;
			c.box(x-1,1,z-1,x+1,1,z+1,Blocks.CUT_SANDSTONE);
			c.box(x,2,z,x,9,z,Blocks.SPRUCE_LOG);
			int tip=z==45 ? 17 : s>0 ? 13 : 15;
			for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) {
				int d=i*i+j*j;
				if (d>4) continue;
				int h=tip-(d==0 ? 0 : d==1 ? 2 : d+5);
				c.box(x+i,4+(d>2?1:0),z+j,x+i,h,z+j,Blocks.SPRUCE_LEAVES);
			}
		}
	}

	private static void bellWalk(KingdomCanvas c,int s) {
		// The two open cloisters end at different lengths. Recessed soffits, paired
		// half-columns and a slate shadow under the eaves break up the pale stone.
		int centre=24*s, last=s<0 ? 66 : 56;
		if (!c.near(centre-6,35,centre+6,last+2)) return;
		for (int x=-5;x<=5;x++) {
			int u=centre+x, a=Math.abs(x), top=16+(5-a)*2/3;
			c.box(u,0,36,u,0,last,a==4 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
			c.box(u,1,36,u,4,last,Blocks.AIR);
			c.box(u,14,35,u,14,last+1,Blocks.STRIPPED_SPRUCE_WOOD);
			c.box(u,15,35,u,top,last+1,Blocks.DYED_TERRACOTTA.yellow());
			if (a==5) c.box(u,15,35,u,15,last+1,Blocks.SANDSTONE_SLAB);
			if (x==0) c.box(u,top+1,35,u,top+1,last+1,Blocks.SANDSTONE_SLAB);
		}
		for (int z=36;z<=last;z+=10) {
			for (int b:CrownLandmarks.SIDES) {
				int x=centre+b*4;
				c.box(x-1,1,z-1,x+1,2,z+1,Blocks.CUT_SANDSTONE);
				c.box(x,3,z,x,13,z,Blocks.SMOOTH_SANDSTONE);
				c.box(x+b,3,z,x+b,11,z,Blocks.CUT_SANDSTONE);
				c.box(x-1,11,z-1,x+1,12,z+1,Blocks.CUT_SANDSTONE);
				c.put(x+b,10,z,Blocks.OCHRE_FROGLIGHT);
				if (z<last) for (int j=0;j<=10;j++) {
					int arch=13-(j-5)*(j-5)/5;
					c.box(x,arch,z+j,x,13,z+j,Blocks.SMOOTH_SANDSTONE);
					c.put(x+b,arch,z+j,Blocks.SANDSTONE_SLAB);
				}
			}
			for (int i=-4;i<=4;i++) {
				int x=centre+i;
				c.box(x,13-i*i/5,z,x,14,z,Blocks.SMOOTH_SANDSTONE);
			}
			if (z<last) {
				c.box(centre,10,z+5,centre,14,z+5,Blocks.IRON_CHAIN);
				c.put(centre,9,z+5,Blocks.OCHRE_FROGLIGHT);
				c.put(centre,8,z+5,Blocks.GOLD_BLOCK);
				c.put(centre,7,z+5,Blocks.END_ROD);
			}
		}
	}

	private static void fernBank(KingdomCanvas c,int s) {
		for (int z=38;z<68;z++) {
			int x=s*(19+(int)Math.round(2*Math.sin(z*.29)));
			if (!c.near(x-4,z,x+4,z)) continue;
			for (int i=-4;i<=4;i++) {
				int u=x+i;
				double rise=RealmLandscape.noise(u,z,5);
				int h=(int)Math.round((1-i*i/20.0)*(3+rise*3));
				if (h<=0 || z==51 || z==52) continue;
				c.box(u,0,z,u,h-1,z,Blocks.MOSSY_COBBLESTONE);
				c.put(u,h,z,Blocks.MOSS_BLOCK);
				int sample=RealmLandscape.hash(u,z);
				if (sample%5==0) c.put(u,h+1,z,Blocks.FERN);
				if (sample%9==1) c.put(u,h+1,z,Blocks.LILY_OF_THE_VALLEY);
			}
		}
	}

	private static void tideGauge(KingdomCanvas c,int s) {
		// The seawall has tide marks on the inland faces and a pair of shaded
		// beacon niches flanking the lock. Preserve the water line along the path.
		int x=15*s;
		if (!c.near(x-4,42,x+4,65)) return;
		for (int z=43;z<=64;z++) {
			int u=(12+(z-43)/9)*s;
			c.box(u,0,z,u+s,1,z,Blocks.DARK_PRISMARINE);
			c.put(u,2,z,Blocks.PRISMARINE_BRICK_SLAB);
			if (z%4==0) {
				c.put(u+s,2,z,Blocks.SEA_LANTERN);
				c.put(u+s,3,z,Blocks.PRISMARINE_BRICK_SLAB);
			}
		}
		for (int z:new int[]{47,60}) {
			for (int i=-3;i<=3;i++) {
				int h=12-Math.abs(i)*2, d=Math.abs(i)<3 ? 2 : 1;
				c.box(x+i,1,z-d,x+i,4,z+d,Blocks.DARK_PRISMARINE);
				if (d<2) continue;
				c.box(x+i,5,z-1,x+i,h,z+1,Blocks.QUARTZ_BRICKS);
				c.box(x+i,h+1,z-2,x+i,h+2,z+2,c.roof);
				c.put(x+i,h+3,z,Blocks.DARK_PRISMARINE_SLAB);
			}
			c.box(x,3,z-1,x,10,z+1,Blocks.SEA_LANTERN);
			for (int y=4;y<=9;y++) c.put(x-2*s,y,z,y%2==0 ? Blocks.DARK_PRISMARINE : Blocks.PRISMARINE_BRICKS);
			c.box(x,5,z+1,x,9,z+1,c.glass);
			c.put(x,4,z+2,Blocks.QUARTZ_SLAB);
		}
	}

	private static void milestone(KingdomCanvas c,int s) {
		int x=14*s, z=s<0 ? 59 : 61;
		if (!c.near(x-3,z-3,x+3,z+3)) return;
		for (int h=0;h<=15;h++) {
			int r=h<=1 ? 3 : h<6 ? 2 : h<13 ? 1 : 0;
			for (int i=-r;i<=r;i++) {
				int d=r-(Math.abs(i)==r && r>=2 ? 1 : 0);
				c.box(x+i,h,z-d,x+i,h,z+d,h==5 || h==12 ? Blocks.POLISHED_ANDESITE :
						h>12 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_BASALT);
			}
		}
		c.box(x,7,z+1,x,10,z+1,c.glass);
		c.box(x,7,z,x,10,z,c.lamp);
		c.put(x,11,z+1,Blocks.SEA_LANTERN);
		c.put(x,12,z+2,Blocks.DEEPSLATE_TILE_SLAB);
		c.put(x,16,z,Blocks.SNOW);
	}

	private static void lanternWalk(KingdomCanvas c,int s) {
		int x=7*s;
		for (int z=40;z<=70;z+=15) {
			c.put(x,1,z,c.base);
			c.box(x,2,z,x,4,z,Blocks.DARK_OAK_FENCE);
			c.put(x,5,z,Blocks.STRIPPED_CHERRY_WOOD);
			c.put(x,6,z,Blocks.PEARLESCENT_FROGLIGHT);
			c.put(x,7,z,Blocks.DARK_OAK_SLAB);
			for (int i=0;i<4;i++) new KingdomLot(c,x,z,i).shutter(0,6,1,Blocks.CHERRY_TRAPDOOR);
		}
	}
}
