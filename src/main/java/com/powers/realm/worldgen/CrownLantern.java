package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The copper-bound cap of the drowned city. Read the eight long diamonds
 * from the city streets and the second, inverted set from the gallery. */
final class CrownLantern {
	private static final Block DEEP=Blocks.DARK_PRISMARINE;
	private static final Block SCALE=Blocks.PRISMARINE_BRICKS;
	private static final Block GREEN=Blocks.PRISMARINE;
	private static final Block JADE=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block LILY=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ;
	private static final Block RIM=Blocks.POLISHED_DIORITE;
	private static final Block CUT=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block LIGHT=Blocks.SEA_LANTERN;
	private static final Block TEAL=Blocks.STAINED_GLASS.cyan();
	private static final Block LEAF=Blocks.STAINED_GLASS.lime();
	private static final Block GLASS=Blocks.STAINED_GLASS.lightBlue();
	private static final Block IRON=Blocks.COPPER_GRATE.waxed().oxidized();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().oxidized();
	private static final Block EYE=Blocks.EMERALD_BLOCK;
	private static final double HALF_BAY=Math.PI/8;

	// A broad flattened crown, tightening to a nearly vertical course at
	// the spring line. The inside rises much faster above the viewing walk.
	private static final int[] ROOF={
			165,165,165,165,165,165,164,164,164,164,
			163,163,163,163,162,162,162,161,161,161,
			160,160,160,159,159,159,158,158,158,157,
			157,157,156,156,155,155,154,154,153,153,
			152,151,150,149,148,147,146,145,144,143,
			142,141,140,139,137,135,134,133,132
	};
	private static final int[] SOFFIT={
			158,158,158,158,158,158,157,157,157,157,
			156,156,156,155,155,155,154,154,153,153,
			152,152,151,151,150,149,148,147,146,145,
			144,143,142,141,140,138,136,134,132,130
	};

	private CrownLantern() {}

	static void paint(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int rr=x*x+z*z;
			if (rr>3600) continue;
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
			int r=(int)Math.round(Math.sqrt(rr));
			// Distances along the surface from the middle of a bay and
			// from the adjacent rib, shared by the two sides of the roof.
			double angle=Math.atan2(b,a);
			double mid=Math.min(angle,Math.PI/4-angle);
			double u=r*mid,v=r*(HALF_BAY-mid);
			if (r<ROOF.length) {
				int y=ROOF[r],low=r<SOFFIT.length?SOFFIT[r]:130;
				c.box(x,low,z,x,y,z,DEEP);
				if (r<SOFFIT.length) inner(c,x,z,r,low,u,v);
				cap(c,x,z,r,y,u,v);
			}
			if (r>=39) eave(c,x,z,r,u,v);
			if (r<11) tip(c,x,z,a,b,r);
			if (r<=21) lamp(c,x,z,a,b);
		}
		colonnade(c);
	}

	private static void cap(KingdomCanvas c,int x,int z,int r,int y,double u,double v) {
		// Scales in staggered courses. The high point of each course sits
		// between the tips of the row above it.
		double span=r*HALF_BAY;
		double pitch=span/3;
		double wave=pitch<1?0:Math.abs(Math.IEEEremainder(u+(r/5%2)*pitch/2,pitch));
		int edge=(int)Math.round(wave*.7);
		Block top=(r+edge)%5==0?SCALE:DEEP;
		if (r==12 || r==28 || r==52 || r==55) top=JADE;
		if (r==13 || r==27 || r==51 || r==56) top=GREEN;
		if (r<11) top=DEEP;
		// Over each arch, a high white diamond peels three blocks out
		// of the tiles. A smaller one sits on the rib above the joint.
		double stone=Math.min(Math.abs(r-38)+1.16*u,Math.abs(r-21)+1.2*v+4);
		boolean large=r>=28;
		if (stone<12.3 && r>=13) {
			double heart=stone-(large?0:4);
			if (stone>9.1) {
				c.put(x,y,z,RIM);
				c.put(x,y+1,z,stone>11.2?RIM:IVORY);
				if (stone<=11.2) c.put(x,y+2,z,Math.abs(stone-10.1)<.52?CUT:IVORY);
				return;
			}
			if (heart<(large?3.5:2.0)) {
				c.put(x,y,z,LIGHT);
				c.put(x,y+1,z,heart<1?LIGHT:TEAL);
				c.put(x,y+2,z,heart<1?GLASS:JADE);
				if (heart<1) c.put(x,y+3,z,GLASS);
				return;
			}
			if (stone>=7.6 || !large && stone>=7.1) top=DEEP;
			else if (heart<(large?5:3)) top=LILY;
			else top=GREEN;
		}
		if (r>=9 && v<2.7) {
			c.put(x,y,z,DEEP);
			if (v<1.95) c.put(x,y+1,z,RIM);
			if (v<1.15) {
				c.put(x,y+2,z,IVORY);
				if (v<.58) c.put(x,y+3,z,r==28 || r==52?LILY:CUT);
			}
		} else if (u<.9 && r>=9 && (r<27 || r>49)) {
			c.put(x,y,z,JADE);
			c.put(x,y+1,z,r%6==0?LIGHT:LILY);
		} else c.put(x,y,z,top);
	}

	private static void inner(KingdomCanvas c,int x,int z,int r,int y,double u,double v) {
		// The underside frames the pendant and is deliberately quieter.
		if (r<6) {
			c.put(x,y,z,r<3?LILY:LIGHT);
			c.put(x,y-1,z,r<3?JADE:TEAL);
			return;
		}
		double petal=Math.abs(r-24)+1.4*u;
		if (v<=1.5 || r==10 || r==34) {
			c.put(x,y,z,RIM);
			c.put(x,y-1,z,v<.7?CUT:IVORY);
			if (v<=.7) c.put(x,y-2,z,r==10 || r==34?LIGHT:LILY);
		} else if (petal<2) {
			c.put(x,y,z,LIGHT);
			c.put(x,y-1,z,GLASS);
		} else if (Math.abs(petal-6)<1.1) {
			c.put(x,y,z,IVORY);
			c.put(x,y-1,z,RIM);
		} else if (petal<6 || r>=31 && r<34) c.put(x,y,z,GREEN);
		else if (u<1 || r==16 || r==32) c.put(x,y,z,JADE);
		else if (r>35) c.put(x,y,z,SCALE);
	}

	private static void eave(KingdomCanvas c,int x,int z,int r,double u,double v) {
		// A shadow line over the gallery, then the lip rolls outward and
		// back on itself. Enlarged copper clasps are centred over the piers.
		// Between the viewing bays, short outer struts continue the line
		// of the small lozenges over the arch, carrying the outer eave.
		if (r>=49 && r<=50 && Math.abs(u-9)<3) {
			if (Math.abs(u-9)<1.6) {
				c.box(x,125,z,x,127,z,r==49?Blocks.PURPUR_PILLAR:IVORY);
				c.put(x,125,z,JADE);
			}
			c.put(x,128,z,RIM);
		}
		if (r<=54) {
			c.put(x,129,z,r==39 || r==54?IVORY:r==43 || r==48?JADE:DEEP);
			if ((r==39 || r==54) && v<1.5) c.put(x,128,z,LIGHT);
		}
		if (r>=53 && r<=57) c.put(x,130,z,r==57?RIM:DEEP);
		if (r>=55 && r<=58) c.put(x,131,z,v<1?LILY:IVORY);
		if (r>=57) c.put(x,132,z,r==60?Blocks.DARK_PRISMARINE_SLAB:DEEP);
		if (r>=57 && r<=59) c.put(x,133,z,r==59?JADE:DEEP);
		if (r>=56 && r<=58) c.put(x,134,z,r==58?RIM:DEEP);
		if (r==58 || r==59) {
			if (v<3) {
				c.put(x,134,z,v<1?LIGHT:IVORY);
				c.put(x,135,z,v<1?LILY:Blocks.SMOOTH_QUARTZ_SLAB);
			} else if (u<1) c.put(x,134,z,IVORY);
		}
		if (r>=48 && r<=52 && (u<1 || v<1)) {
			c.put(x,129,z,r==50?LIGHT:LILY);
			if (r==50) c.put(x,128,z,TEAL);
		}
	}

	private static void colonnade(KingdomCanvas c) {
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			for (int u:new int[]{-17,17}) {
				var top=p.at(u,40,0);
				if (!top.near(-3,-3,3,3)) continue;
				top.box(-1,125,-1,1,127,1,Blocks.PURPUR_PILLAR);
				top.box(-2,128,-2,2,128,2,RIM);
				top.box(-3,129,-3,3,129,3,IVORY);
				for (int d=0;d<4;d++) {
					var face=top.at(0,0,d);
					face.put(0,125,1,CUT);
					face.put(0,126,1,LIGHT);
					face.put(0,127,1,LILY);
				}
			}
			for (int i=0;i<2;i++) {
				var shortPost=p.at(i==0?0:31,i==0?44:31,0);
				shortPost.box(0,125,0,0,128,0,Blocks.CALCITE_PILLAR);
				shortPost.put(0,125,0,JADE);
				shortPost.box(-1,128,-1,1,128,1,IVORY);
				shortPost.put(0,127,0,LIGHT);
			}
		}
	}

	private static void tip(KingdomCanvas c,int x,int z,int a,int b,int r) {
		// A sea-glass bud rises out of eight pale sepals.
		boolean vein=b==0 || a==b;
		if (r>=7) {
			if (!vein) return;
			int y=ROOF[r];
			c.box(x,y,z,x,y+1,z,IVORY);
			return;
		}
		c.put(x,165,z,r==6?RIM:DEEP);
		if (r>=5) {
			if (vein) {
				c.put(x,166,z,CUT);
				c.put(x,167,z,Blocks.SMOOTH_QUARTZ_SLAB);
			}
			return;
		}
		c.put(x,166,z,JADE);
		c.put(x,167,z,r==4?LILY:DEEP);
		if (r>3) return;
		int h=175-r*2;
		c.box(x,168,z,x,h,z,r>=2?TEAL:LIGHT);
		c.put(x,h,z,r==0?LIGHT:GLASS);
		if (r==3 && vein) c.put(x,168,z,IVORY);
	}

	// Height of each successive facet of the central drop, starting at
	// the lower point. The outer drops hang on a separate octagonal frame.
	private static final int[] DROP={0,1,1,2,2,3,4,4,5,5,6,6,7,7,8,8,8,8,7,7,7,6,6,5,5,4,4,3,3,2,2,2};
	private static void lamp(KingdomCanvas c,int x,int z,int a,int b) {
		int q=Math.max(a,(int)Math.round((a+b)*.70710678));
		boolean corner=b==0 || a==b;
		if (q<=8) for (int i=0;i<DROP.length;i++) {
			int r=DROP[i];
			if (q>r) continue;
			Block block=q<r-1?DEEP:q<r?LIGHT:corner?JADE:b*2<a?LEAF:TEAL;
			if (i==14 || i==17) block=q==r?LILY:DEEP;
			if (i==15 || i==16) block=q==r?(corner?EYE:LIGHT):JADE;
			if (i==0) block=LIGHT;
			c.put(x,90+i,z,block);
		}
		if (q<=2) {
			c.box(x,122,z,x,157,z,q<2?DEEP:IRON);
			for (int y:new int[]{125,137,149,155}) {
				c.put(x,y,z,corner?LIGHT:JADE);
				c.put(x,y+1,z,LILY);
			}
		}
		if (q>=13 && q<=15) {
			c.put(x,120,z,q==14?LIGHT:DEEP);
			c.put(x,121,z,q==14?LILY:JADE);
			if (q==14) c.put(x,119,z,TEAL);
		}
		// Eight shoulders from the main shaft to the outer chain ring.
		if ((b<=1 || a-b<=1) && q>=2 && q<14) {
			int y=125-q/3;
			c.put(x,y,z,JADE);
			c.put(x,y-1,z,corner?DEEP:IRON);
		}
		int d=Math.min(Math.abs(a-14)+b,Math.abs(a-10)+Math.abs(b-10));
		if (d>2) return;
		if (d==0) {
			c.box(x,122,z,x,154,z,Blocks.IRON_CHAIN);
			c.put(x,151,z,SEAL);
			c.box(x,113,z,x,119,z,Blocks.IRON_CHAIN);
		}
		int shift=b<5?0:4;
		for (int h=0;h<=10;h++) {
			int k=Math.min(h,10-h)/2;
			if (d>k) continue;
			c.put(x,102+shift+h,z,d<k?LIGHT:h==5?LILY:d==0?JADE:LEAF);
		}
	}
}
