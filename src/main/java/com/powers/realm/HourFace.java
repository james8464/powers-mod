package com.powers.realm;

import com.powers.realm.worldgen.DawnShore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A temporary dial on the south cheek of the arch. The three stepped
 * courses nest like a clock case, with the glassless hands proud of the pins. */
final class HourFace {
	private static final Vec3 AXLE=Vec3.atBottomCenterOf(DawnShore.ARCH).add(0,9.5,2.52);
	private static final float[] EDGE={2.5F,4.5F,5.5F,6.5F,7.5F,8.5F};
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block PIN=Blocks.CONCRETE.black();

	private HourFace() {}

	static void show(GlassFigures g) {
		// Eleven strips per course keep even the full seventeen-block dial to 74 pieces.
		course(g,Blocks.POLISHED_GRANITE,1,0,.25F);
		course(g,Blocks.DARK_OAK_WOOD,.93F,.24F,.09F);
		course(g,Blocks.STRIPPED_OAK_WOOD,.90F,.32F,.08F);
		for (int i=0;i<12;i++) {
			double angle=i*Math.PI/6;
			double x=6.55*Math.sin(angle),y=6.55*Math.cos(angle);
			boolean cardinal=i%3==0;
			if (cardinal) tile(g,BRASS,x,y,.39F,1.5F,1.5F,.07F);
			float size=cardinal?1.16F:.94F;
			tile(g,Blocks.SMOOTH_QUARTZ,x,y,.40F,size,size,.135F);
			tile(g,PIN,x,y,.53F,.28F,.28F,.06F);
		}
		// The hour hand is heavier and points just past ten.
		hand(g,-1,4,.90F,.60F,.56F);
		hand(g,1,6,.80F,.46F,.70F);
		tile(g,Blocks.DARK_OAK_WOOD,0,0,.72F,1.64F,1.64F,.10F);
		tile(g,BRASS,0,0,.81F,1.18F,1.18F,.09F);
		tile(g,Blocks.GOLD_BLOCK,0,0,.89F,.58F,.58F,.07F);
	}

	private static void course(GlassFigures g,Block b,float scale,float z,float depth) {
		tile(g,b,0,0,z,17*scale,5*scale,depth);
		for (int i=1;i<EDGE.length;i++) {
			float w=2*EDGE[EDGE.length-1-i]*scale;
			float y=(EDGE[i]+EDGE[i-1])*.5F*scale,h=(EDGE[i]-EDGE[i-1])*scale;
			tile(g,b,0,y,z,w,h,depth);
			tile(g,b,0,-y,z,w,h,depth);
		}
	}

	private static void hand(GlassFigures g,int side,int steps,float run,float rise,float z) {
		float thickness=side<0?1.08F:.82F;
		for (int i=1;i<=steps;i++) {
			// Slightly overlap the elbows, staggering their faces to avoid flicker.
			tile(g,Blocks.SPRUCE_WOOD,side*i*run,i*rise,z+i*.006F,run+.24F,thickness,.08F);
		}
	}

	private static void tile(GlassFigures g,Block block,double x,double y,float z,float w,float h,float d) {
		g.piece(AXLE.add(x-w*.5,y-h*.5,z),block,w,h,d);
	}
}
