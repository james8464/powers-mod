package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The bells pass under two watchmen. One carries the lamp of dawn, the other carries the key of dusk. */
final class SunspireGuardians {
	private static final Block GOLD=Blocks.GOLD_BLOCK, LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block AMBER=Blocks.DYED_TERRACOTTA.yellow(), SUN=Blocks.CONCRETE.yellow();
	private static final Block INK=Blocks.POLISHED_BLACKSTONE_BRICKS, DARK=Blocks.DEEPSLATE_TILES;
	private static final Block PALE=Blocks.SMOOTH_QUARTZ, ASH=Blocks.POLISHED_ANDESITE;
	private final KingdomCanvas c;
	private final int sign;

	private SunspireGuardians(KingdomCanvas c,int sign) {
		this.c=c;
		this.sign=sign;
	}

	static void paint(KingdomCanvas c) {
		for (int side:CrownLandmarks.SIDES) {
			if (!c.near(24*side-12,40,24*side+12,60)) continue;
			var statue=new SunspireGuardians(c,side);
			statue.arcade();
			statue.armour();
			statue.helm();
			statue.staff();
		}
	}

	private void cast(int a,int y,int front,int b,int top,int back,Block alloy) {
		c.box(sign*(24+a),y,49+front,sign*(24+b),top,49+back,alloy);
	}

	private void arcade() {
		for (int s:CrownLandmarks.SIDES) {
			for (int z:new int[]{-3,3}) {
				cast(s*5,1,z-1,s*6,13,z+1,ASH);
				cast(s*5,1,z-1,s*7,3,z+1,DARK);
				cast(s*7,4,z,s*7,12,z,Blocks.QUARTZ_PILLAR);
				cast(s*5,12,z-1,s*7,13,z+1,PALE);
				cast(s*5,11,z+1,s*6,11,z+1,BRASS);
			}
			for (int i=0;i<=5;i++) {
				int h=16-i-i*i/6;
				cast(i*s,h,-4,i*s,17,4,ASH);
				cast(i*s,h,5,i*s,h+1,5,PALE);
				cast(i*s,h+2,5,i*s,h+2,5,DARK);
			}
		}
		cast(-7,16,-4,7,17,4,INK);
		cast(-8,18,-5,8,18,5,PALE);
		cast(-7,19,-4,7,19,4,BRONZE);
		cast(-6,20,-3,6,20,5,INK);
		cast(0,15,5,0,17,5,LIGHT);
	}

	private void armour() {
		// The outer foot is set back. Three overlapping lames carry the light down to each boot.
		for (int s:CrownLandmarks.SIDES) {
			int u=3*s,v=-s;
			cast(u-2,21,v-2,u+2,22,v+3,BRONZE);
			cast(u-2,23,v-2,u+2,24,v+2,AMBER);
			cast(u-1,24,v-2,u+1,34,v+1,BRASS);
			cast(u-1,24,v+2,u+1,31,v+2,SUN);
			cast(u-2,29,v-2,u+2,30,v+2,GOLD);
			cast(u,28,v+3,u,31,v+3,GOLD);
			cast(u-1,23,v+3,u+1,23,v+3,GOLD);
			cast(u,24,v+3,u,27,v+3,SUN);
			cast(u-1,32,-3,u+1,36,3,AMBER);
			cast(u+s,33,4,u,35,4,GOLD);
			// Shoulders and vambraces.
			cast(5*s,38,-2,7*s,46,2,BRONZE);
			cast(5*s,44,-3,8*s,46,3,GOLD);
			cast(5*s,47,-2,7*s,47,2,SUN);
			cast(6*s,43,-3,8*s,43,3,AMBER);
			cast(6*s,37,0,8*s,41,3,SUN);
			cast(6*s,37,4,8*s,38,5,GOLD);
			cast(6*s,39,3,8*s,41,6,BRASS);
			cast(6*s,40,6,8*s,41,7,GOLD);
		}
		cast(-4,34,-3,4,44,3,AMBER);
		cast(-5,36,-3,5,37,3,INK);
		cast(-1,36,4,1,37,4,GOLD);
		cast(-4,39,-2,4,46,3,SUN);
		for (int a=-4;a<=4;a++) {
			int v=Math.abs(a);
			cast(a,39+v,4,a,40+v,4,GOLD);
			cast(a,44+v/2,4,a,44+v/2,4,BRONZE);
			cast(a,31+v,-4,a,45,-4,BRONZE);
		}
		cast(0,42,4,0,44,5,LIGHT);
		// A long kite shield hanging from the outside arm, emblazoned with a rising sun.
		for (int i=-4;i<=4;i++) {
			int d=Math.abs(i),lo=28+d+d*d/4,hi=43-d/2,z=9-d/2;
			cast(7+i,lo,6,7+i,hi,z,GOLD);
			if (d==4) continue;
			cast(7+i,lo+2,z,7+i,hi-1,z,DARK);
			cast(7+i,37-d/2,z+1,7+i,37+d/2,z+1,AMBER);
			cast(7+i,39-d,z+1,7+i,40-d,z+1,GOLD);
		}
		cast(7,32,10,7,38,10,GOLD);
		cast(7,37,11,7,38,11,LIGHT);
	}

	private void helm() {
		cast(-2,46,-2,2,49,2,INK);
		cast(-4,49,-4,4,54,3,AMBER);
		cast(-3,47,-3,3,50,3,BRONZE);
		cast(-3,50,4,3,52,4,INK);
		for (int s:CrownLandmarks.SIDES) {
			cast(s,51,4,2*s,51,4,LIGHT);
			cast(4*s,48,3,4*s,53,4,GOLD);
			cast(4*s,51,-3,5*s,53,1,BRASS);
			cast(5*s,52,-1,5*s,55,0,GOLD);
			cast(3*s,48,4,3*s,49,4,SUN);
		}
		cast(-4,53,4,4,53,5,GOLD);
		cast(0,49,5,0,55,5,GOLD);
		cast(-3,55,-3,3,55,4,SUN);
		cast(-1,56,-3,1,57,2,GOLD);
		cast(0,55,2,0,57,4,GOLD);
		cast(0,58,-5,0,59,1,BRONZE);
		cast(0,55,-6,0,58,-5,BRASS);
		cast(0,53,-6,0,55,-6,AMBER);
	}

	private void staff() {
		cast(-7,19,2,-6,21,5,INK);
		cast(-7,21,5,-7,53,5,BRONZE);
		cast(-7,22,6,-7,53,6,GOLD);
		cast(-8,40,5,-6,41,6,GOLD);
		cast(-8,52,4,-6,53,7,BRASS);
		if (sign>0) {
			cast(-9,54,4,-5,54,7,DARK);
			cast(-8,55,4,-6,58,7,LIGHT);
			for (int x:new int[]{-9,-5}) cast(x,55,5,x,58,6,GOLD);
			cast(-9,59,4,-5,59,7,DARK);
			cast(-8,60,5,-6,60,6,GOLD);
			cast(-7,61,5,-7,62,6,GOLD);
		} else {
			cast(-7,54,5,-7,56,6,GOLD);
			cast(-9,56,5,-5,56,6,SUN);
			for (int x:new int[]{-10,-4}) cast(x,56,5,x,60,6,GOLD);
			cast(-9,60,5,-5,60,6,SUN);
			cast(-7,58,5,-7,60,6,GOLD);
			cast(-7,58,7,-7,58,7,LIGHT);
			for (int y:new int[]{24,27}) cast(-6,y,5,-5,y+1,6,BRASS);
		}
	}
}
