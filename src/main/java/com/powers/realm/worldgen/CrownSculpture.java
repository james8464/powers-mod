package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

/** Three-dimensional stone and timber carving. The profile of a rib is specified at its joints. */
abstract class CrownSculpture extends CrownLandmarks {
	CrownSculpture(KingdomCanvas c) { super(c); }

	static void fit(KingdomCanvas c) {
		switch (c.index) {
			case 0 -> new EmberFalcon(c).build();
			case 1 -> new CopperGardens(c).build();
			case 2 -> new SunspireChoir(c).build();
			case 3 -> new CanopyWalk(c).build();
			case 4 -> new TideRibs(c).build();
			case 5 -> new MeridianSphere(c).build();
			case 6 -> new IrisfallCherry(c).build();
		}
	}

	// Stamp a convex solid as one vertical run per x,z column, clipped before projection.
	final void oval(Block material, int x,int y,int z,int width,int height,int depth) {
		if (!c.near(x-width,z-depth,x+width,z+depth)) return;
		double w=width+.45, d=depth+.45;
		int west=Math.max(c.minX-x,-width), east=Math.min(c.minX-x+15,width);
		int north=Math.max(c.minZ-z,-depth), south=Math.min(c.minZ-z+15,depth);
		for (int i=west;i<=east;i++) {
			double row=1-i*i/(w*w);
			for (int j=north;j<=south;j++) {
				double f=row-j*j/(d*d);
				if (f<0) continue;
				int h=(int)((height+.45)*Math.sqrt(f));
				c.box(x+i,y-h,z+j,x+i,y+h,z+j,material);
			}
		}
	}

	final void taper(Block material, int x,int y,int z,int r,int u,int v,int w,int tip) {
		int radius=Math.max(r,tip);
		if (!c.near(Math.min(x,u)-radius,Math.min(z,w)-radius,Math.max(x,u)+radius,Math.max(z,w)+radius)) return;
		int steps=Math.max(1,Math.max(Math.abs(y-v),Math.max(Math.abs(x-u),Math.abs(z-w))));
		for (int i=0;i<=steps;i++) {
			double t=(double)i/steps;
			int a=x+(int)Math.round((u-x)*t), b=y+(int)Math.round((v-y)*t), d=z+(int)Math.round((w-z)*t);
			int size=r+(int)Math.round((tip-r)*t);
			if (size==0) c.put(a,b,d,material);
			else oval(material,a,b,d,size,size,size);
		}
	}
}
