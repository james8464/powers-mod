package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A hollow open to the morning sun between two shoulders of meadow.
 * The first cornflowers are sparse, then gather just short of the spark. */
final class DawnMeadow {
	// Roots in local coordinates. Signed trunk height, negative for birch.
	private static final int[][] ROOTS={
			{-36,-17,5},{-43,-21,-7},{-41,-9,-6},
			{-29,-46,-8},{-22,-49,5},{-16,-54,6},
			{8,-61,-7},{31,-39,6},{38,-36,5},{42,-42,-8},
			{53,-13,-7},{50,-6,-6},{29,21,6},
			{3,37,5},{-4,40,-7},{-47,28,6}
	};

	private DawnMeadow() {}

	// Each knoll has a broad crest and feathers into the adjacent pasture.
	private static double knoll(double x,double z,int rise) {
		double t=Math.max(0,1-x*x-z*z);
		return rise*t*t;
	}

	static int height(int x,int z) {
		double u=x+3*noise(x,z,17);
		double v=z+4*noise(z,x,21);
		double hills=knoll((u+43)/49,(v+12)/36,10)
				+knoll((u+18)/47,(v+56)/32,8)
				+knoll((u-36)/37,(v+41)/38,11)
				+knoll((u-51)/37,(v-7)/43,6)
				+knoll((u+7)/54,(v-42)/40,8);
		// Distance to the walk between the two markers. Both ends
		// have a level patch large enough for a party to stand together.
		double edge=Math.max(Math.abs(x),Math.max(z,-24-z));
		double t=Math.clamp((edge-4)/20.,0.,1.);
		double swell=2.8*noise(x-9,z,24)+.82*noise(x,z,7);
		return (int)Math.round((hills+swell)*t*t*(3-2*t));
	}

	static void bloom(KingdomCanvas c,int x,int y,int z) {
		int a=Math.abs(x);
		if (a<=2 && (Math.abs(z)<=2 || Math.abs(z+24)<=2)) return;
		if (a<=1 && z>=-24 && z<=0) return;
		int seed=hash(x+127,z);
		if (z<=-4 && z>=-20 && a<=4) {
			boolean group=z<=-16?x>0:z>=-13 && z<=-9?x<0:a==2;
			if (group && (seed%3==0 || z==-5 || z==-18 || z==-11 && a<4)) {
				c.put(x,y,z,Blocks.CORNFLOWER);
				return;
			}
		}
		// A small wedge of poppies breaks the pale swathe on the left.
		if (x==-6 && (z==-7 || z==-8) || x==-7 && z==-9 || x==-9 && z==-8) {
			c.put(x,y,z,Blocks.POPPY);
			return;
		}
		boolean hollow=a<24 && z>=-36 && z<18;
		if (seed%11>(hollow?8:5)) return;
		double patch=noise(x-13,z+3,5);
		if (seed%11>(hollow?4:1) || patch<(hollow?-.62:-.28)) {
			if (patch>-.66 || a<9) c.put(x,y,z,Blocks.SHORT_GRASS);
			return;
		}
		double band=noise(x+17,z-8,8)+.38*noise(x,z,2);
		Block flower;
		if (band<-.43) flower=seed%4==0?Blocks.RED_TULIP:Blocks.POPPY;
		else if (band<-.09) flower=seed%3==0?Blocks.WHITE_TULIP:Blocks.OXEYE_DAISY;
		else if (band<.21) flower=seed%5==0?Blocks.POPPY:Blocks.DANDELION;
		else if (band<.52) flower=seed%3==0?Blocks.ALLIUM:Blocks.PINK_TULIP;
		else flower=seed%4==0?Blocks.OXEYE_DAISY:Blocks.CORNFLOWER;
		c.put(x,y,z,flower);
	}

	static void trees(KingdomCanvas c) {
		for (int[] root:ROOTS) {
			int x=root[0],z=root[1];
			if (!c.near(x-4,z-4,x+4,z+4)) continue;
			boolean birch=root[2]<0;
			int ground=height(x,z),y=ground+Math.abs(root[2]);
			Block leaf=birch?Blocks.BIRCH_LEAVES:Blocks.OAK_LEAVES;
			int lean=x<0?1:-1;
			for (int i=-2;i<=1;i++) {
				int r=i<0?2:1;
				for (int u=-r;u<=r;u++) for (int v=-r;v<=r;v++) {
					if (Math.abs(u)+Math.abs(v)==2*r && (i==1 || hash(x+u,z+v+i)%3!=0)) continue;
					c.put(x+u,y+i,z+v,leaf);
				}
			}
			if (!birch) {
				// Low branch facing the hollow, with a second crown.
				int b=x+2*lean;
				c.box(b-1,y-3,z-1,b+1,y-1,z+1,leaf);
				c.box(b-1,y-2,z+2,b+1,y-1,z+2,leaf);
				c.put(b+2*lean,y-2,z,leaf);
				c.put(b,y,z,leaf);
				c.box(x,y-2,z,b,y-2,z,Blocks.OAK_WOOD);
			}
			c.put(x,ground,z,Blocks.DIRT);
			c.box(x,ground+1,z,x,y,z,birch?Blocks.BIRCH_LOG:Blocks.OAK_LOG);
		}
	}
}
