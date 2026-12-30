package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The four exposed colonies. The dry parts are mineral replacements of old
 * coral. Only the living gardens below the waterline use coral blocks. */
final class SeaCoral {
	private record Colour(Block base,Block vein,Block high,Block light) {}
	private static final Colour FAN=new Colour(Blocks.CONCRETE.purple(),Blocks.CONCRETE.magenta(),
			Blocks.PURPUR_BLOCK,Blocks.PEARLESCENT_FROGLIGHT);
	private static final Colour ROSE=new Colour(Blocks.DYED_TERRACOTTA.red(),Blocks.DYED_TERRACOTTA.pink(),
			Blocks.CONCRETE.pink(),Blocks.PEARLESCENT_FROGLIGHT);
	private static final Colour SKY=new Colour(Blocks.DYED_TERRACOTTA.blue(),Blocks.CONCRETE.blue(),
			Blocks.CONCRETE.lightBlue(),Blocks.SEA_LANTERN);
	private static final Colour SUN=new Colour(Blocks.DYED_TERRACOTTA.orange(),Blocks.CONCRETE.orange(),
			Blocks.CONCRETE.yellow(),Blocks.OCHRE_FROGLIGHT);
	private static final Block LIP=Blocks.CALCITE;

	private SeaCoral() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-91,69,-39,97)) fan(local(c,-64,82));
		if (c.near(44,65,92,95)) rose(local(c,68,80));
		if (c.near(-108,-76,-76,-30)) spires(local(c,-91,-53));
		if (c.near(60,-84,102,-52)) cups(local(c,80,-68));
	}

	private static KingdomCanvas local(KingdomCanvas c,int x,int z) {
		return new KingdomCanvas(c.index,c.minX-x,c.minZ-z,(u,y,v,s)->c.state(x+u,y,z+v,s));
	}

	// Each group is a centre and thickness, x y z r. Where the very last
	// branch narrows to a single block, bridge its bends face to face.
	private static void arm(KingdomCanvas c,Colour p,int... path) {
		for (int i=4;i<path.length;i+=4) {
			int x=path[i-4],y=path[i-3],z=path[i-2],r=path[i-1];
			int dx=path[i]-x,dy=path[i+1]-y,dz=path[i+2]-z,dr=path[i+3]-r;
			int n=Math.max(Math.abs(dy),Math.max(Math.abs(dx),Math.abs(dz)));
			int px=x,py=y,pz=z;
			for (int j=i==4?0:1;j<=n;j++) {
				float t=(float)j/n;
				int a=x+Math.round(dx*t),b=y+Math.round(dy*t),d=z+Math.round(dz*t),w=r+Math.round(dr*t);
				if (w==0) {
					boolean tip=i==path.length-4 && j==n;
					if (px!=a) c.put(a,py,pz,p.high);
					if (pz!=d) c.put(a,py,d,p.high);
					boolean lip=i==path.length-4 && n>=4 && j==n-1;
					c.put(a,b,d,tip?LIP:lip?p.light:p.high);
					if (tip && dy>=3) {
						c.put(a,b+1,d,Blocks.CALCITE_SLAB);
						if (Math.abs(dx)>=2) c.put(a-Integer.signum(dx),b,d,Blocks.CALCITE_SLAB);
					} else if (tip && Math.abs(dz)>Math.abs(dx))
						c.put(a,b,d+Integer.signum(dz),Blocks.CALCITE_SLAB);
				} else if (c.near(a-w,d-w,a+w,d+w)) {
					for (int u=-w;u<=w;u++) for (int v=-w;v<=w;v++) {
						int h=w*w-u*u-v*v;
						if (h<0) continue;
						int half=(int)Math.sqrt(h);
						Block face=w==1?p.high:w==2 || b>=6?p.vein:p.base;
						c.box(a+u,b-half,d+v,a+u,b+half,d+v,face);
						if (w>=2 && u+v>w-1) c.put(a+u,b+half,d+v,w==2?p.high:p.vein);
					}
				}
				px=a;py=b;pz=d;
			}
		}
	}

	// A westward fan, pierced by three irregular windows. The lower fronds
	// bend back around the stem rather than sharing a flat silhouette.
	private static void fan(KingdomCanvas c) {
		arm(c,FAN, -2,-6,0,4, -2,1,0,4, 1,6,0,3, 0,12,-1,2, -2,17,-1,2, -1,24,1,1, -2,27,1,0);
		arm(c,FAN, -2,1,1,3, -8,5,0,3, -12,12,-1,2, -10,18,0,2, -12,23,0,1, -11,25,1,0);
		arm(c,FAN, -7,5,0,2, -14,6,-3,2, -19,10,-5,1, -20,16,-6,1, -22,18,-5,0);
		arm(c,FAN, -17,9,-4,1, -22,10,-2,1, -24,13,-1,0);
		arm(c,FAN, -19,14,-6,1, -14,15,-4,1, -11,14,-1,1);
		arm(c,FAN, -15,15,-4,1, -16,19,-4,1, -15,21,-4,0);
		arm(c,FAN, -10,17,0,1, -6,15,0,1, -2,16,-1,1);
		arm(c,FAN, -6,15,0,1, -6,21,0,1, -7,23,2,0);
		arm(c,FAN, -6,20,0,1, -4,23,-1,0);
		arm(c,FAN, 0,6,0,3, 6,11,3,2, 8,16,5,2, 7,21,7,1, 9,24,8,0);
		arm(c,FAN, -2,17,-1,1, 2,18,0,1, 4,21,2,1, 3,26,2,0);
		arm(c,FAN, 4,21,2,1, 7,19,6,1);
		arm(c,FAN, 6,11,3,2, 12,12,6,2, 16,17,9,1, 16,20,8,0);
		arm(c,FAN, 13,14,7,1, 12,17,5,0);
		arm(c,FAN, 0,1,1,3, 9,4,4,2, 15,6,6,2, 19,11,9,1, 20,16,10,0);
		arm(c,FAN, 17,8,7,1, 21,7,6,1, 24,10,6,0);
		arm(c,FAN, 13,6,6,1, 11,9,8,1, 12,12,6,1);
		arm(c,FAN, -3,-1,-2,2, -7,2,-5,2, -8,6,-9,1, -7,10,-10,0);
		arm(c,FAN, -8,5,-8,1, -12,7,-9,1, -13,9,-8,0);
		arm(c,FAN, 0,3,3,2, -4,5,7,1, -7,9,10,1, -6,11,11,0);
		arm(c,FAN, -5,6,8,1, -3,8,11,0);
		arm(c,FAN, -5,-5,2,2, -9,-1,4,1, -13,2,5,1, -15,4,5,0);
		c.put(-11,10,1,FAN.light);
		c.put(0,6,3,FAN.light);
		c.put(16,5,7,FAN.light);
	}

	// A tilted rose arch with a clear swim through its middle. The inner
	// scallops hang down above the water, with small plates on the rear side.
	private static void rose(KingdomCanvas c) {
		arm(c,ROSE, -13,-6,3,4, -13,2,4,4, -10,8,5,3, -4,13,4,2,
				2,15,1,2, 8,12,-2,3, 12,6,-4,4, 11,-6,-4,4);
		arm(c,ROSE, -14,1,3,3, -18,5,2,2, -20,9,-1,1, -19,12,-2,0);
		arm(c,ROSE, -20,8,0,1, -22,8,2,1, -23,11,3,0);
		arm(c,ROSE, -11,7,5,2, -14,12,7,2, -14,17,9,1, -16,20,8,0);
		arm(c,ROSE, -14,14,8,1, -10,17,10,1, -11,19,12,0);
		arm(c,ROSE, -5,12,5,2, -6,17,4,2, -4,21,1,1, -4,24,1,0);
		arm(c,ROSE, -5,19,2,1, -8,20,1,1, -9,22,3,0);
		arm(c,ROSE, 1,15,1,1, 4,20,2,1, 3,23,3,0);
		arm(c,ROSE, 4,19,2,1, 7,20,4,0);
		arm(c,ROSE, 9,11,-3,2, 12,14,-7,2, 11,18,-9,1, 13,21,-10,0);
		arm(c,ROSE, 12,14,-7,2, 17,15,-6,1, 18,17,-4,0);
		arm(c,ROSE, 12,5,-4,3, 17,6,-3,2, 20,8,-4,1, 22,13,-5,0);
		arm(c,ROSE, 16,6,-3,1, 18,10,-2,0);
		arm(c,ROSE, 12,2,-4,2, 17,3,-8,1, 17,7,-11,0);
		arm(c,ROSE, 10,1,-3,2, 11,4,2,1, 9,6,5,0);
		arm(c,ROSE, 12,2,0,1, 15,5,3,0);
		arm(c,ROSE, -3,13,4,1, -3,11,6,1, -2,9,6,1);
		arm(c,ROSE, 4,14,0,1, 3,12,-1,1);
		c.put(-2,8,6,ROSE.light);
		c.put(3,11,-1,ROSE.light);
		plate(c,-15,4,6,4,ROSE);
		plate(c,-13,7,7,3,ROSE);
		plate(c,12,3,-7,4,ROSE);
		plate(c,13,6,-7,3,ROSE);
		plate(c,12,8,-6,2,ROSE);
	}

	private static void plate(KingdomCanvas c,int x,int y,int z,int r,Colour p) {
		for (int u=-r;u<=r;u++) for (int v=-r;v<=r;v++) {
			int d=u*u+v*v;
			if (d>r*r || u+v>r+1) continue;
			c.put(x+u,y,z+v,d>=r*r-r?Blocks.CALCITE_SLAB:d>4?p.high:p.vein);
		}
	}

	private static void spires(KingdomCanvas c) {
		// A twisted blue staghorn. Its longest tines rise one after the other
		// along the trench. The fork nearest the vault reaches over the water.
		arm(c,SKY, -3,-6,-4,4, -2,2,-3,4, -4,7,0,3, -4,14,1,2, -1,20,1,2, 1,26,0,1, 1,28,1,0);
		arm(c,SKY, -2,19,1,2, -5,23,4,1, -6,26,5,0);
		arm(c,SKY, -4,7,0,2, 1,10,3,2, 4,12,7,2, 4,19,10,1, 3,22,11,0);
		arm(c,SKY, 3,12,6,1, 4,17,3,1, 6,19,3,0);
		arm(c,SKY, 4,16,9,1, 6,18,11,0);
		arm(c,SKY, -2,2,-4,3, 3,6,-6,2, 6,9,-10,2, 6,16,-11,1, 9,20,-9,0);
		arm(c,SKY, 5,9,-9,2, 10,11,-9,1, 11,15,-8,0);
		arm(c,SKY, 6,14,-11,1, 5,17,-14,0);
		arm(c,SKY, -4,4,-1,3, -9,8,-5,2, -10,13,-9,2, -8,18,-11,1, -8,21,-13,0);
		arm(c,SKY, -10,12,-9,1, -13,14,-12,1, -14,17,-14,0);
		arm(c,SKY, -8,8,-4,1, -11,12,-2,1, -12,14,0,0);
		arm(c,SKY, -4,0,-4,3, -2,3,-10,2, -4,8,-16,2, -2,14,-19,1, -1,16,-21,0);
		arm(c,SKY, -4,8,-16,1, -7,9,-18,1, -9,12,-18,0);
		arm(c,SKY, -1,-4,10,3, 0,3,11,2, 2,7,14,2, 1,12,18,1, 0,17,19,0);
		arm(c,SKY, 1,9,16,1, 5,11,17,1, 6,14,20,0);
		arm(c,SKY, 0,3,11,2, -4,5,13,1, -7,9,12,0);
		arm(c,SKY, -1,1,11,2, 5,3,9,1, 8,6,7,0);
		c.put(0,12,18,SKY.light);
		c.put(-4,13,3,SKY.light);
		c.put(8,9,-10,SKY.light);
	}

	private static void cups(KingdomCanvas c) {
		// A thicket of cream-edged goblets. A steep exposed lip faces the
		// light, and the darker centre catches a glint from deep in each cup.
		arm(c,SUN, -3,-6,-1,4, -1,2,1,3, -4,8,1,3, -2,15,0,2, -2,19,-1,2);
		arm(c,SUN, -3,10,1,2, -9,11,2,2, -11,13,4,1, -11,16,4,1);
		arm(c,SUN, -2,6,1,2, 4,9,3,2, 9,10,5,2, 11,14,5,2);
		arm(c,SUN, 6,9,4,1, 8,12,1,1, 7,16,-1,0);
		arm(c,SUN, -1,2,1,2, 1,6,-4,2, 2,10,-8,2, 4,14,-10,1);
		arm(c,SUN, 2,9,-8,1, -1,11,-10,1, -2,14,-10,0);
		arm(c,SUN, -3,0,0,3, -9,4,-4,2, -12,6,-7,2);
		arm(c,SUN, -10,4,-5,1, -11,9,-2,0);
		arm(c,SUN, -3,0,0,2, -5,4,5,1, -7,5,9,1, -10,8,10,0);
		arm(c,SUN, -6,5,8,1, -4,7,11,0);
		arm(c,SUN, 10,-5,1,3, 12,2,-1,2, 14,6,-3,2, 17,11,-3,1);
		arm(c,SUN, 13,6,-3,1, 13,10,-6,0);
		cup(c,-2,18,-1,5,Direction.NORTH);
		cup(c,-11,15,4,3,Direction.EAST);
		cup(c,11,13,5,4,Direction.WEST);
		cup(c,4,14,-10,3,Direction.SOUTH);
		cup(c,-12,6,-7,4,Direction.NORTH);
		cup(c,17,10,-3,3,Direction.WEST);
	}

	private static void cup(KingdomCanvas c,int x,int y,int z,int r,Direction lip) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		for (int u=-r;u<=r;u++) for (int v=-r;v<=r;v++) {
			int d=(int)Math.round(Math.hypot(u,v));
			if (d>r) continue;
			int h=y+d;
			int bias=u*lip.getStepX()+v*lip.getStepZ();
			if (bias>1) {
				h++;
				c.put(x+u,h-2,z+v,SUN.vein);
			}
			c.put(x+u,h-1,z+v,d<=1?SUN.light:SUN.vein);
			c.put(x+u,h,z+v,d==r?LIP:d==0?SUN.light:SUN.high);
			if (d==r) {
				if (bias>=2) c.stair(x+u,h+1,z+v,Blocks.CALCITE_STAIRS,lip);
				else c.put(x+u,h+1,z+v,Blocks.CALCITE_SLAB);
			}
		}
	}
}
