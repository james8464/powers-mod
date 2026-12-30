package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** An old limestone dome split along a crooked fault. All heights are above the island floor. */
final class BuriedVault {
	private BuriedVault() {}

	// From east, clockwise. The long north recess cuts back between two spurs.
	private static final int[] TOE={97,98,108,106,100,101,96,102,108,104,100,96,97,104,100,97,109,108,97,99};
	private record Section(int low,int high,int bedding,double grain) {}
	private static final Section OPEN=new Section(0,0,0,0);

	/** The first solid block above the hall. Zero marks the skylight and the open shore. */
	static int roof(int x,int z) {
		return section(x,z).low;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-131,-131,131,131)) return;
		int dx=Math.max(0,Math.max(c.minX,-c.minX-15));
		int dz=Math.max(0,Math.max(c.minZ,-c.minZ-15));
		if (dx*dx+dz*dz>=132*132) return;
		var bed=new Section[18*18];
		for (int i=0;i<bed.length;i++) bed[i]=section(c.minX+i/18-1,c.minZ+i%18-1);
		for (int u=1;u<=16;u++) for (int v=1;v<=16;v++) {
			int i=u*18+v;
			Section s=bed[i];
			if (s==OPEN) continue;
			// A broken scarp can drop much faster than the thickness of the crust.
			// A one-block overlap keeps skylight out across chunk edges.
			int neighbour=Math.max(Math.max(bed[i-18].low,bed[i+18].low),Math.max(bed[i-1].low,bed[i+1].low));
			int top=Math.max(s.high,neighbour>1?neighbour+1:0);
			stone(c,c.minX+u-1,c.minZ+v-1,s,top);
		}
	}

	private static Section section(int x,int z) {
		int rr=x*x+z*z;
		if (rr>=132*132 || Math.abs(x)<=1 && Math.abs(z)<=1) return OPEN;
		double r=Math.sqrt(rr);
		double fold=noise(x+41,z-58,21), weather=noise(x-11,z+37,8), grain=noise(x+1,z,3);
		double shore=Math.min(131.9,127+4*fold+2.8*weather+grain);
		if (r>=shore) return OPEN;
		int bedding=(int)Math.round(.14*x-.22*z+7*fold+2.5*weather+.8*grain);
		double toe=115;
		if (r>81) {
			double turn=(1+Math.atan2(z,x)/Math.PI)*TOE.length*.5+TOE.length*.5;
			int i=(int)turn%TOE.length;
			double a=TOE[i],b=TOE[(i+1)%TOE.length];
			toe=Math.clamp(a+(b-a)*ease(turn-(int)turn)+4*weather+1.8*grain,95,111);
		}
		double wall=toe-r;
		int low=1;
		if (wall>0) {
			// A high rent forks into two hollow bays. Long, broken ribs of
			// harder stone stand proud on the low side of each fracture.
			double split=x-.63*z+9*fold+2*weather;
			double cross=z+.34*x-5*weather+1.4*grain;
			double cut=9*ridge(split-11,8)-9*ridge(split-22,13)
					+7*ridge(cross+33,9)-6*ridge(cross+45,14)
					-5*ridge(split+47,10)*ease((40-z)/26);
			double h=91-.00655*rr+cut+4.4*fold+2.5*weather+grain;
			h+=(9-3*fold)*ease((r-40+3*weather)/18)*ease((77-r+2*fold)/17);
			double run=Math.max(89,toe-10+3*fold);
			if (r>run) h=1+(h-1)*ease(wall/(toe-run));
			low=Math.clamp((int)Math.round(h),r<=88?31:1,100);
		}
		// Beyond the spring line a broken collar falls into fans of scree.
		int top=low+5+(int)Math.round(4+2*fold-1.5*weather+grain);
		if (r>81) {
			double collar=6+15*ease((wall+10)/13)+13*ease((wall+1)/10);
			double apron=ease((shore-r)/(shore-toe));
			int bluff=(int)Math.round((collar+5*weather+3*fold+2*grain)*apron);
			top=low==1?Math.max(1,bluff):Math.max(top,bluff);
		}
		return new Section(low,top,bedding,grain);
	}

	private static double ease(double x) {
		double t=Math.clamp(x,0,1);
		return t*t*(3-2*t);
	}

	private static double ridge(double distance,double width) {
		return Math.max(0,1-Math.abs(distance)/width);
	}

	private static void stone(KingdomCanvas c,int x,int z,Section s,int top) {
		// Four narrow, copper-stained joints face different quarters of the old court.
		int seam=0;
		if (s.low<=34 && s.low>=8) {
			if (x< -79 && z>=-37 && z<=-12) seam=z+24;
			else if (z< -82 && x>=8 && x<=28) seam=x-18;
			else if (x>80 && z>=21 && z<=43) seam=z-31;
			else if (z>80 && x>=-16 && x<=-3) seam=x+10;
		}
		int vein=seam==0? -50:20+seam/2+(int)Math.round(1.5*s.grain);
		for (int y=s.low;y<=top;y++) {
			int band=Math.floorMod(y-s.bedding,33);
			Block b;
			if (Math.abs(y-vein)<=1 && y<=s.low+3) {
				if (y==vein && Math.abs(seam)%6==2) b=Blocks.SHROOMLIGHT;
				else b=y==vein?Blocks.TERRACOTTA:band<15?Blocks.DRIPSTONE_BLOCK:Blocks.GRANITE;
			} else if (y==top && y<12) {
				b=s.grain>.42?Blocks.COBBLESTONE:band<10?Blocks.TUFF:band<21?Blocks.ANDESITE:Blocks.STONE;
			} else if (y<4+s.grain*2) b=Blocks.COBBLED_DEEPSLATE;
			else if (y<14-s.grain*4) b=band<=5?Blocks.SMOOTH_BASALT:Blocks.TUFF;
			else if (band<3) b=band==1 && s.grain>.12?Blocks.CALCITE:Blocks.DIORITE;
			else if (band<=9) b=Blocks.ANDESITE;
			else if (band<=17 || band>=29) b=Blocks.STONE;
			else if (band<=20) b=Blocks.TUFF;
			else if (band<=25) b=band==22 && s.grain<-.14?Blocks.SMOOTH_BASALT:Blocks.DEEPSLATE;
			else b=Blocks.ANDESITE;
			c.put(x,y,z,b);
		}
	}
}
