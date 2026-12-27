package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The palace orangery has a long, glazed barrel vault. Its curved ribs continue into
 * the arcade below. Exposed copper roof tiles weather to green only along the drains. */
final class CopperCanopy extends CrownLandmarks {
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block TILE=Blocks.DYED_TERRACOTTA.orange();
	private static final Block DARK=Blocks.DARK_PRISMARINE;
	private static final Block GUTTER=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ;
	private static final Block STONE=Blocks.CUT_SANDSTONE;
	private static final Block GLASS=Blocks.STAINED_GLASS.orange();
	private static final int Z=-22;

	CopperCanopy(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-33,-61,33,18)) return;
		for (int s : SIDES) {
			for (int t : SIDES) lantern(26*s,Z+t*30);
			gable(s);
			arcade(s);
			for (int i=0;i<15;i++) {
				int width=29-i, depth=37-i;
				Block tile=i<=1 || i==14 ? BRONZE : TILE;
				c.box(s*width,49+i,Z-depth,s*width,49+i,Z+depth,tile);
				c.box(-width,49+i,Z+depth*s,width,49+i,Z+depth*s,tile);
				for (int t : SIDES) {
					int x=width*t, v=Z+depth*s;
					c.box(x,49+i,v,x+t,50+i,v+s,DARK);
					c.put(x,51+i,v,GUTTER);
					c.box(9*t,49+i,v,9*t,50+i,v,GUTTER);
					c.box(x,49+i,Z+15*s,x,50+i,Z+15*s,GUTTER);
				}
			}
		}
		for (int x : new int[]{-16,0,16}) dormer(x,x==0 ? 6 : 4);
		vault();
	}

	private void lantern(int x,int z) {
		if (!c.near(x-6,z-6,x+6,z+6)) return;
		c.box(x-4,55,z-4,x+4,56,z+4,STONE);
		c.box(x-5,57,z-5,x+5,57,z+5,DARK);
		c.box(x-5,58,z-5,x+5,58,z+5,GUTTER);
		for (int s : SIDES) for (int t : SIDES) {
			int u=x+s*3, v=z+t*3;
			c.box(u,59,v,u,66,v,Blocks.QUARTZ_PILLAR);
			c.box(u-1,65,v-1,u+1,66,v+1,Blocks.CHISELED_SANDSTONE);
		}
		c.box(x-1,59,z-1,x+1,62,z+1,c.lamp);
		c.box(x,63,z,x,66,z,Blocks.IRON_CHAIN);
		for (int i=0;i<10;i++) {
			int r=Math.max(1,6-i*2/3);
			course(x,67+i,z,0,r,i<2 ? DARK : i<4 ? GUTTER : BRONZE);
		}
		c.box(x,77,z,x,79,z,STONE);
		c.put(x,80,z,Blocks.END_ROD);
	}

	private void gable(int s) {
		int z=Z+19*s;
		if (!c.near(-19,z-5,19,z+5)) return;
		for (int x=-16;x<=16;x++) {
			int d=Math.abs(x), top=78+chord(16,d);
			int foot=d==16 ? 78 : 78+chord(16,d+1);
			c.box(x,78,z,x,top,z,GLASS);
			if (d%4==0) c.box(x,78,z+s,x,top,z+s,BRONZE);
			if (d<=13) {
				int r=chord(13,d);
				c.box(x,78+r,z+s,x,78+r,z+2*s,IVORY);
				if (d<=10) c.box(x,78+chord(10,d),z+s,x,78+chord(10,d),z+2*s,STONE);
				for (int i=0;i<=r;i++) {
					if ((d==i || d==0 || i==0) && d*d+i*i<=125) c.box(x,78+i,z+s,x,78+i,z+2*s,IVORY);
					if (d*d+i*i<12) c.put(x,78+i,z+s,c.lamp);
				}
			}
			c.box(x,foot,z,x,top+1,z+2*s,STONE);
			c.box(x,foot+2,z+2*s,x,top+3,z+3*s,DARK);
			c.put(x,top+4,z+3*s,GUTTER);
		}
		for (int x=-12;x<=12;x+=8) {
			c.box(x-1,65,z-1,x+1,77,z+1,Blocks.QUARTZ_PILLAR);
			c.box(x-2,65,z-2,x+2,66,z+2,STONE);
			c.box(x-2,76,z-2,x+2,77,z+2,IVORY);
			if (x<12) arch(x+4,71,z,4,false,IVORY);
		}
		c.box(-15,78,z-2,15,78,z+2,STONE);
		c.box(-15,79,z+2*s,15,79,z+2*s,BRONZE);
	}

	private void arcade(int s) {
		int x=13*s;
		for (int z=Z-18;z<=Z+18;z+=9) {
			c.box(x-1,65,z-1,x+1,77,z+1,Blocks.QUARTZ_PILLAR);
			c.box(x-2,65,z-2,x+2,66,z+2,STONE);
			c.box(x-2,76,z-2,x+2,77,z+2,IVORY);
			c.box(15*s,66,z,15*s,78,z,TILE);
			if (z<Z+18) arch(x,71,z+4,4,true,IVORY);
		}
		c.box(12*s,78,Z-20,16*s,79,Z+20,STONE);
		c.box(12*s,80,Z-21,17*s,80,Z+21,DARK);
		c.box(12*s,81,Z-21,17*s,81,Z+21,GUTTER);
	}

	// The three attic vents are cut into the street-facing slope of the roof.
	private void dormer(int x,int r) {
		if (!c.near(x-r,1,x+r,17)) return;
		for (int i=-r;i<=r;i++) {
			int u=x+i, d=Math.abs(i), y=54+r-d;
			int end=64-y;
			c.box(u,49,13,u,y-1,14,d==r ? IVORY : STONE);
			if (d<r-1) {
				c.box(u,50,13,u,y-2,14,i%3==0 ? IVORY : GLASS);
				c.put(u,51,13,c.lamp);
			}
			c.box(u,y,end,u,y+1,16,DARK);
			c.box(u,y,16,u,y+1,16,GUTTER);
			c.put(u,y-1,16,IVORY);
			c.box(u,49,14,u,49,16,BRONZE);
		}
	}

	private void vault() {
		if (!c.near(-17,Z-21,17,Z+21)) return;
		for (int x=-15;x<=15;x++) {
			int d=Math.abs(x), y=79+chord(15,d);
			int foot=d==15 ? 79 : 79+chord(15,d+1);
			for (int z=Math.max(c.minZ,Z-18);z<=Math.min(c.minZ+15,Z+18);z++) {
				boolean rib=(z-Z)%9==0;
				c.box(x,foot,z,x,y+1,z,rib ? DARK : d<=3 ? GLASS : BRONZE);
				if (rib) c.put(x,y+2,z,GUTTER);
				if (d==4) c.put(x,y+2,z,STONE);
			}
		}
		for (int z=Z-16;z<=Z+16;z+=8) {
			c.box(-2,94,z,2,96,z,BRONZE);
			c.box(0,83,z,0,94,z,Blocks.IRON_CHAIN);
			c.box(-1,82,z-1,1,83,z+1,c.lamp);
		}
		int x=0,z=Z+17;
		course(x,96,z,0,4,DARK);
		course(x,97,z,0,3,BRONZE);
		for (int s : SIDES) {
			c.box(x+s*2,98,z,x+s*2,104,z,Blocks.QUARTZ_PILLAR);
			c.box(x,98,z+s*2,x,104,z+s*2,Blocks.QUARTZ_PILLAR);
		}
		c.box(x-1,98,z-1,x+1,104,z+1,STONE);
		c.box(x,98,z+2,x,104,z+2,BRONZE);
		c.box(x-2,101,z,x+2,102,z,c.lamp);
		for (int i=0;i<7;i++) course(x,105+i,z,0,4-i/2,i<2 ? DARK : BRONZE);
		c.put(x,112,z,Blocks.END_ROD);
	}
}
