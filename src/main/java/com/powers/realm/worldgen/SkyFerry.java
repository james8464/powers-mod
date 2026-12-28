package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BONE_BLOCK;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF_SLAB;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The port of the Last Ferry. A humpback carries the old pilot's house above the well.
 * The stations are transverse sections, from the flukes to the rostrum, in court coordinates. */
final class SkyFerry {
	private static final int[][] SPINE = {
		// east, elevation, centre, beam, depth
		{-84,110,-23,2,2},{-78,109,-21,6,4},{-70,105,-18,5,6},{-58,93,-13,6,9},
		{-47,84,-10,9,12},{-36,78,-10,12,15},{-20,75,-11,16,19},{-3,74,-14,20,22},
		{13,75,-16,23,23},{28,77,-16,24,22},{43,78,-14,23,20},{54,79,-12,20,17},
		{66,81,-10,14,12},{74,82,-9,9,7},{78,83,-9,3,3}
	};
	private static final Block INK=DYED_TERRACOTTA.blue(), MID=DYED_TERRACOTTA.cyan();
	private static final Block BRASS=CUT_COPPER.waxed().exposed(), VERDIGRIS=CUT_COPPER.waxed().oxidized();

	private SkyFerry() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-116,-92,83,65)) return;
		for (int x=Math.max(-84,c.minX);x<=Math.min(78,c.minX+15);x++) {
			int i=1;
			while (SPINE[i][0]<x) i++;
			var a=SPINE[i-1];
			var b=SPINE[i];
			double t=(x-a[0])/(double)(b[0]-a[0]);
			double centre=a[2]+(b[2]-a[2])*t, height=a[1]+(b[1]-a[1])*t;
			double beam=a[3]+(b[3]-a[3])*t, depth=a[4]+(b[4]-a[4])*t;
			for (int z=c.minZ;z<c.minZ+16;z++) {
				double u=(z-centre)/beam;
				if (Math.abs(u)>1) continue;
				double h=depth*Math.sqrt(1-u*u);
				int top=(int)Math.round(height+h), bottom=(int)Math.round(height-h);
				int girth=Math.min(Math.abs(x+14),Math.abs(x-28));
				// Harness, exposed cheeks and longitudinal throat grooves.
				int lip=(int)Math.round(height-7+Math.max(0,x-48)*.27);
				int side=(int)Math.round(Math.abs(z-centre));
				for (int y=bottom;y<=top;y++) {
					Block skin;
					double latitude=(y-height)/depth;
					if (girth<2) skin=girth==0 ? STRIPPED_DARK_OAK_WOOD : BRASS;
					else if (x>34 && y<lip) {
						int ridge=(int)Math.round(14*Math.abs(u));
						skin=ridge%3==1 ? POLISHED_DIORITE : BONE_BLOCK;
					} else if (x>34 && y==lip) skin=DEEPSLATE_TILES;
					else if (latitude<-.57) skin=x>5 && (int)Math.round(14*Math.abs(u))%3==1 ? POLISHED_DIORITE : CALCITE;
					else if (latitude<-.43) skin=PRISMARINE;
					else if (latitude<-.31) skin=VERDIGRIS;
					else {
						double wash=RealmLandscape.noise(x+y/2,z-y,8);
						skin=latitude+wash*.23>.66 ? INK : latitude+wash*.25>.22 ? DYED_TERRACOTTA.gray()
								: wash>.16 ? MID : DARK_PRISMARINE;
						if (latitude>-.24 && latitude<.14 && (x<-15 || x>55)
								&& (x*3+y*7+side)%23==0) skin=SEA_LANTERN;
					}
					c.put(x,y,z,skin);
				}
				if (x>=38 && x<=48 && side>=20) {
					int r=(x-43)*(x-43)+(bottom-69)*(bottom-69);
					if (r<20) c.put(x,bottom,z,PRISMARINE_BRICKS);
				}
			}
		}
		for (int s : CrownLandmarks.SIDES) {
			eye(c,s);
			fins(c,s);
			for (int x : new int[]{-14,28}) {
				int z=x<0 ? -12+s*18 : -16+s*24;
				int y=x<0 ? 73 : 76;
				buckle(c,x,y,z);
				c.box(x,y-18,z,x,y-3,z,IRON_CHAIN);
				lantern(c,x,y-20,z);
			}
		}
		harbour(c);
	}

	private static void eye(KingdomCanvas c,int s) {
		for (int i=-6;i<=6;i++) for (int j=-5;j<=5;j++) {
			int d=3*i*i+5*j*j;
			if (d>111) continue;
			int z=-14+s*(23-Math.floorDiv(i+3,5));
			Block b=d<34 ? CONCRETE.black() : d<61 ? HONEYCOMB_BLOCK : d<88 ? POLISHED_BLACKSTONE : DARK_PRISMARINE;
			c.box(43+i,76+j,z-3*s,43+i,76+j,z+(d<87?s:0),i==1 && j==1 ? SEA_LANTERN : b);
		}
	}

	private static void fins(KingdomCanvas c,int s) {
		// The two flukes twist in opposite directions. The pectoral pair sweep aft.
		for (int n=0;n<=38;n++) {
			double t=n/38.0;
			int z=-20+s*n, x=-77-(int)Math.round(30*t*t);
			int y=109+(int)Math.round(11*Math.sin(t*2.7)+s*t*8);
			int w=3+(int)Math.round((1-t)*(5+29*t));
			if (t>.9) w=39-n;
			foil(c,x,y,z,w,3,s);
		}
		for (int n=0;n<=57;n++) {
			double t=n/57.0;
			int z=-15+s*(17+n), x=18-(int)Math.round(t*(22+37*t));
			int y=68+(int)Math.round(-20*Math.sin(t*2.55)+s*t*9);
			int w=Math.max(1,(int)Math.round((1-t)*(12+23*t)));
			foil(c,x,y,z,w,4,s);
			if (n>51 && n<56) c.put(x+w,y+1,z,SEA_LANTERN);
		}
	}

	private static void foil(KingdomCanvas c,int x,int y,int z,int w,int h,int side) {
		if (!c.near(x-w,z,x+w,z)) return;
		for (int k=-w;k<=w;k++) {
			int thickness=Math.max(1,(int)Math.round(h*(1-Math.abs(k)/(double)w)));
			int v=y+side*k/5;
			c.box(x+k,v-thickness,z,x+k,v,z,k>w-3?CALCITE:PRISMARINE_BRICKS);
			c.box(x+k,v+1,z,x+k,v+thickness,z,k>w-3?VERDIGRIS:k<-w+2?MID:DARK_PRISMARINE);
		}
	}

	private static void buckle(KingdomCanvas c,int x,int y,int z) {
		for (int i=-4;i<=4;i++) for (int j=-4;j<=4;j++) {
			int r=i*i+j*j;
			if (r<20) c.box(x+i,y+j,z-1,x+i,y+j,z+1,r<4 ? OCHRE_FROGLIGHT : r<12 ? DARK_OAK_PLANKS : BRASS);
		}
	}

	static void lantern(KingdomCanvas c,int x,int y,int z) {
		c.box(x-1,y-2,z-1,x+1,y+2,z+1,BRASS);
		c.box(x-1,y-1,z-1,x+1,y+1,z+1,OCHRE_FROGLIGHT);
		for (int a : CrownLandmarks.SIDES) for (int b : CrownLandmarks.SIDES)
			c.box(x+a,y-1,z+b,x+a,y+1,z+b,DARK_OAK_FENCE);
		c.put(x,y-3,z,VERDIGRIS);
	}

	private static void harbour(KingdomCanvas c) {
		if (!c.near(-42,-40,48,9)) return;
		// The deck follows the curve of the animal. Its galleries project beyond the two girths.
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=Math.abs(z+15), end=Math.abs(x-7);
			int width=Math.min(16,42-end);
			if (d>width || end>38) continue;
			int brace=Math.min(Math.abs(x+14),Math.abs(x-28));
			int y=brace<=1 || x%8==0 ? 90 : 98;
			c.box(x,y,z,x,99,z,STRIPPED_DARK_OAK_WOOD);
			c.put(x,100,z, d==width || end==38 ? BRASS : SPRUCE_PLANKS);
			if (d==width || end==38) {
				c.put(x,101,z,DARK_OAK_FENCE);
				if (x%8==0) {
					c.put(x,101,z,STRIPPED_DARK_OAK_WOOD);
					c.put(x,102,z,LANTERN);
				}
			}
		}
		// A tapering, striped harbour light with a balcony, a glazed lantern and an onion cupola.
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int u=Math.abs(x-18),v=Math.abs(z+18);
			int r=(int)Math.round(Math.hypot(u,v));
			if (r>11) continue;
			for (int h=1;h<=53;h++) {
				int w=h<4?10:h<7?9:h<35?9-(h-4)/8:h<38?h-28:h<46?6:
						new int[]{9,8,6,6,5,4,2,1}[h-46];
				if (r>w) continue;
				boolean band=h<7 || h>=35 && h<=37;
				Block b;
				if (h>45) b=h==46 || h==52?BRASS:r<w-1?DARK_PRISMARINE:VERDIGRIS;
				else if (band) b=h==6 || h==37?BRASS:DEEPSLATE_BRICKS;
				else if (h>37) b=r<=3 ? OCHRE_FROGLIGHT : r<w ? AIR
						: Math.min(u,v)==0 || u==v ? DARK_OAK_WOOD : STAINED_GLASS.yellow();
				else if (r<=w-2) b=AIR;
				else if (Math.min(u,v)<=1 && h%10<5) b=h%10==0?BRASS:r==w?STAINED_GLASS.orange():SHROOMLIGHT;
				else b=(h/7)%2==0?BRICKS:CALCITE;
				if (b!=AIR) c.put(x,100+h,z,b);
			}
			if(r==9)c.put(x,138,z,DARK_OAK_FENCE);
		}
		c.box(18,154,-18,18,160,-18,DARK_OAK_FENCE);
		for(int x=19;x<33;x++) {
			int h=x<25 ? 160 : x<29 ? 159 : 160;
			c.box(x,h-2,-18,x,h,-18,x<27?WOOL.red():WOOL.white());
		}
		cabin(c,-10,-14,10,7);
		cabin(c,33,-9,5,4);
		for (int n=-26;n<=34;n++) {
			int z=-3-(int)Math.round(.002*(n-6)*(n-6));
			int h=110+(n-4)*(n-4)/97;
			c.put(n,h,z,DARK_OAK_FENCE);
			if (n%5==0) c.put(n,h-1,z,LANTERN);
		}
		for (int x : new int[]{-26,34}) c.box(x,101,-3-(int)Math.round(.002*(x-6)*(x-6)),x,120,
				-3-(int)Math.round(.002*(x-6)*(x-6)),SPRUCE_LOG);
	}

	private static void cabin(KingdomCanvas c,int cx,int cz,int width,int depth) {
		for(int x=-width-1;x<=width+1;x++) for(int z=-depth-2;z<=depth+2;z++) {
			int a=Math.abs(x), b=Math.abs(z), X=cx+x,Z=cz+z;
			int eave=width+103, top=eave+depth+1-b;
			if (a<=width && b<=depth && (a==width || b==depth)) {
				c.box(X,101,Z,X,top-1,Z,a==width && b==depth || x%5==0 ? DARK_OAK_LOG : CALCITE);
				c.put(X,102,Z,SPRUCE_PLANKS);
				if (b==depth && a%5>=2 && a%5<=3) {
					c.box(X,103,Z,X,eave-2,Z,STAINED_GLASS.orange());
					c.box(X,103,Z-Integer.signum(z),X,eave-2,Z-Integer.signum(z),SHROOMLIGHT);
				}
				if (z==depth && a<=1) c.box(X,101,Z,X,104,Z,AIR);
				if (a==width) c.put(X,eave-1,Z,STRIPPED_DARK_OAK_WOOD);
			}
			c.box(X,top-1,Z,X,top,Z,a>width || b>depth ? DEEPSLATE_TILES : b==0 ? BRASS : DARK_PRISMARINE);
		}
		c.box(cx-3,101,cz-2,cx-2,108+width+depth,cz-1,BRICKS);
		c.box(cx-3,108+width+depth,cz-2,cx-2,108+width+depth,cz-1,POLISHED_TUFF_SLAB);
		c.box(cx-1,101,cz-depth+1,cx+2,103,cz-depth+1,BOOKSHELF);
		c.put(cx+width-2,101,cz,CARTOGRAPHY_TABLE);
	}
}
