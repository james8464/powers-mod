package com.powers.realm.worldgen;

/** WorldEdit's two intersecting combes, folded at the edges and sampled at two scales.
 * Read only the topmost stone in each column. The full 615,717 voxels are transient. */
final class Quarry {
	private Quarry() {}

	private static final byte[] RIDGE=survey();

	private static byte[] survey() {
		byte[] stone=StoneAtlas.read("combes",129,37,129,"air","stone");
		byte[] h=new byte[129*129];
		for(int i=0;i<h.length;i++) {
			int y=36;
			while(y>0 && stone[i+y*h.length]==0) y--;
			h[i]=(byte)(y-14);
		}
		return h;
	}

	private static int fold(int a) {
		return Math.abs((a&255)-128);
	}

	private static int sample(int x,int z) {
		return RIDGE[fold(x)+129*fold(z)];
	}

	static double relief(int city,int x,int z) {
		// Oblique sampling keeps the fold lines out of alignment with either street axis.
		int a=x+city*53,b=z-city*79;
		int u=(5*a+2*b)>>2,v=(5*b-2*a)>>2;
		int broad=sample(u,v);
		int narrow=sample(2*a-b+71,a+2*b-27);
		return Math.clamp((broad*3+narrow)/40.,-1.,1.);
	}
}
