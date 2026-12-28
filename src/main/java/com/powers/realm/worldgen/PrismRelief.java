package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Carving on the courtyard side of the ferry arches. Positive depth runs out of the court. */
final class PrismRelief {
	private static final Block INK=Blocks.DEEPSLATE_TILES;
	private static final Block SLATE=Blocks.POLISHED_DEEPSLATE;
	private static final Block STONE=Blocks.POLISHED_ANDESITE;
	private static final Block SALT=Blocks.POLISHED_CALCITE_BRICKS;
	private static final Block BONE=Blocks.SMOOTH_QUARTZ;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block TEAL=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block GLOW=Blocks.OCHRE_FROGLIGHT;
	private static final Block FRET=Blocks.CHISELED_TUFF_BRICKS;

	private PrismRelief() {}

	static void carve(KingdomCanvas c,int x,int z,int u,int depth,int spring,Block cloth,Block glass) {
		if (depth>4 || u>16) return; // The two portal slices start at depth five.
		if (u<=8) {
			int seams=Math.abs(depth-1);
			if (u==8 && depth>=-3) {
				c.box(x,1,z,x,spring,z,seams==1 ? SALT : SLATE);
				c.put(x,1,z,FRET);
				c.put(x,3,z,BRONZE);
				if (seams==0 || seams==3) c.box(x,4,z,x,spring-2,z,cloth);
				c.put(x,spring-1,z,BRONZE);
			}
			if (depth>=-3) {
				// Three bands running over the soffit, starting at the jamb returns.
				int low=spring-1;
				Block trim=depth==4 || depth==0 ? BRONZE : depth==3 || depth==-1 ? INK : STONE;
				c.box(x,low,z,x,spring+Math.max(0,-depth),z,trim);
				if (depth==2 || depth==-2) c.put(x,low-1,z,u==0 || u==6 ? GLOW : SALT);
				if (depth==1) c.put(x,low,z,u%3==0 ? GLOW : cloth);
			}
			if (depth>=-6 && depth<=-4) {
				int y=spring+(depth==-4 ? 0 : 1);
				c.box(x,y,z,x,y+1,z,depth==-5 ? INK : depth==-4 ? SALT : BRONZE);
				c.put(x,y+2,z,depth==-6 ? Blocks.POLISHED_DEEPSLATE_SLAB : SLATE);
				if (depth==-5 && u<=5) {
					if (u>=4) c.box(x,y+2,z,x,24,z,INK);
					if (u==5) c.box(x,25,z,x,34,z,BRONZE);
					c.put(x,35,z,TEAL);
					c.put(x,36,z,Blocks.DEEPSLATE_TILE_SLAB);
				}
				if (depth==-6 && u<=5) {
					int bottom=22+u/2;
					c.put(x,bottom,z,u==0 ? GLOW : BRONZE);
					c.box(x,bottom+1,z,x,25,z,u==0 || u==5 ? BRONZE : cloth);
				}
			}
		}

		// Deep spreading plinth, paired pilasters and a lit window with a copper hood.
		if (u>=6 && u<=10 && depth>=-9 && depth<=-3) {
			int edge=Math.abs(u-8), fore=Math.max(0,-depth-6);
			int bevel=edge+fore;
			if (bevel<=4) {
				c.box(x,1,z,x,5-bevel,z,bevel>=3 ? Blocks.TUFF_BRICKS : SLATE);
				c.put(x,6-bevel,z,bevel==4 ? Blocks.POLISHED_TUFF_SLAB : STONE);
			}
			if (edge<=1 && depth>=-7) {
				c.box(x,5,z,x,13,z,edge==0 ? INK : SALT);
				c.put(x,5,z,BRONZE);
				c.put(x,12,z,BRONZE);
				if (edge==0) c.box(x,6,z,x,11,z,depth==-7 ? glass : GLOW);
			}
			if (depth>=-7 && bevel<=2) {
				c.put(x,14,z,SLATE);
				c.put(x,15,z,BRONZE);
				c.box(x,16,z,x,19-edge*2,z,edge==0 ? cloth : INK);
			}
			if (depth==-8 && edge==0) {
				c.box(x,4,z,x,5,z,FRET);
				c.put(x,6,z,Blocks.LANTERN);
				c.box(x,13,z,x,14,z,INK);
				c.put(x,15,z,TEAL);
				c.put(x,16,z,Blocks.DEEPSLATE_TILE_SLAB);
			}
		}

		// A second, taller buttress carries a projecting lantern. Its cut corners leave
		// the narrow side arches readable instead of walling off the ring walk.
		if (u>=10 && u<=15 && depth<=-6) {
			int flank=Math.abs(u-12), out=-depth-7;
			int step=flank+Math.max(0,out);
			if (step>4) return;
			c.box(x,1,z,x,5-step,z,Blocks.TUFF_BRICKS);
			c.put(x,6-step,z,step==4 ? Blocks.POLISHED_TUFF_SLAB : FRET);
			if (step<=2) {
				int cap=23-flank*2;
				c.box(x,5,z,x,cap,z,flank==0 ? SLATE : STONE);
				c.put(x,6,z,BRONZE);
				c.put(x,cap,z,TEAL);
				if (flank==1) c.box(x,8,z,x,18,z,SALT);
				if (flank==0) {
					c.box(x,9,z,x,20,z,out==2 ? glass : out==1 ? GLOW : cloth);
					c.put(x,14,z,BRONZE);
				}
				c.put(x,cap+1,z,Blocks.DEEPSLATE_TILE_SLAB);
			}
			if (flank==0 && out==3) {
				c.box(x,3,z,x,4,z,INK);
				c.put(x,5,z,Blocks.LANTERN);
				c.put(x,21,z,FRET);
				c.box(x,17,z,x,20,z,Blocks.IRON_CHAIN);
				c.put(x,16,z,BRONZE);
				c.put(x,15,z,GLOW);
				c.put(x,14,z,Blocks.DEEPSLATE_TILE_SLAB);
			}
		}
	}
}
