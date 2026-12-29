package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A fork across from the Far Lantern, measured west (u) and north (d) from Nightglass. */
final class IndigoGlade {
	private static final int[] RISES={12,13,29,33,47,50,68,91,94};

	private IndigoGlade() {}

	static boolean reserved(int x,int z) {
		return x<=-6 && x>=-191 && z<=-277 && z>=-373;
	}

	private static int ramp(int n,int length,int rise) {
		return (Math.clamp(n,0,length)*rise+length/2)/length;
	}

	// Level ground on the tighter bends. The last run opens straight onto the east face.
	static int trail(int u) {
		return 299+ramp(u-15,13,7)+ramp(u-35,10,7)-ramp(u-53,13,11)+ramp(u-75,15,7);
	}

	private static int grade(int u) {
		int h=7;
		for (int stair:RISES) if (u>stair) h++;
		return h;
	}

	private static int verge(int u,int d) {
		int a=trail(u),b=trail(u-1);
		return Math.max(Math.max(0,u-101),Math.max(Math.min(a,b)-d,d-Math.max(a,b)));
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static double spring(int u,int d) {
		if (Math.abs(u-55)>19 || Math.abs(d-326)>13) return 20;
		return Math.hypot((u-55)*.78+(d-326)*.35,d-326)+noise(u,d,4)*.76;
	}

	private static int height(int u,int d,int path,double pool) {
		int across=Math.abs(u-118)-17,north=Math.abs(d-309)-17;
		if (across<=0 && north<=0) return 16;
		if (path<=1) return grade(u);
		double distance=Math.hypot(Math.max(0,across),Math.max(0,north));
		double fold=noise(u,d,18)*5.4+noise(u+17,d,7)*2.6+noise(u,d+3,4)*.95;
		double rise=6+10*ease((u-9)/100.)+8*ease((d-314)/33.);
		double ground=rise+fold+Quarry.relief(5,-u,-d)*2.5;
		// Keep the old moat bank low. A fold of turf shelters the shallow woodland spring.
		ground*=ease((d-276)/16.);
		ground=16+(ground-16)*ease(distance/11.);
		ground=13+(ground-13)*ease((pool-7)/5.);
		return (int)Math.round(grade(u)+(ground-grade(u))*ease((path-1)/7.));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=-x,d=-z;
		if (u<6 || u>=185 || d<=276 || d>=368) return false;
		int path=verge(u,d);
		double pool=spring(u,d);
		double edge=Math.min(Math.min((u-5)/14.,(185-u)/22.),Math.min((d-276)/9.,(368-d)/18.));
		double influence=Math.max(ease(edge),1-ease((path-2)/10.));
		int y=height(u,d,path,pool);
		if (influence<1) y=(int)Math.round(wild+(y-wild)*influence);
		if (u==6 && d==298) y=6;
		KingdomLandscape.hillside(c,5,x,z,y,seed,false);
		if (Math.abs(u-118)<=17 && Math.abs(d-309)<=17) {
			c.put(x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			return true;
		}
		if (path<=1) {
			if (grade(u+1)>y) {
				c.put(x,y,z,Blocks.COBBLESTONE);
				c.stair(x,y+1,z,seed%5==0?Blocks.COBBLESTONE_STAIRS:Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.WEST);
			} else {
				double wear=noise(u,d,5)+noise(u+7,d,3)*.42;
				c.put(x,y,z,u>87 && wear<-.15 ? Blocks.MOSSY_COBBLESTONE : wear>.46 ? Blocks.GRAVEL
						: path==0 && seed%7>0 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
			}
			return true;
		}
		if (pool<4.9) {
			int bottom=pool<3.1?y-2:y-1;
			c.put(x,bottom,z,pool<2?Blocks.CLAY:Blocks.GRAVEL);
			c.box(x,bottom+1,z,x,y,z,Blocks.WATER);
			if (seed%19==1) c.put(x,y+1,z,Blocks.LILY_PAD);
			return true;
		}
		if (influence<.65 && y>26) return true;
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,Blocks.GRASS_BLOCK);
		double patch=noise(u-3,d,6)+noise(u,d,3)*.56;
		if (pool<5.65 && patch<.1) c.put(x,y,z,Blocks.GRAVEL);
		else if (path==2 && patch<-.34) c.put(x,y,z,Blocks.COARSE_DIRT);
		else if (seed%7<4) undergrowth(c,x,y,z,seed,patch);
		return true;
	}

	private static void undergrowth(KingdomCanvas c,int x,int y,int z,int seed,double patch) {
		if (patch>.72 && seed%4!=0) c.put(x,y+1,z,Blocks.POPPY);
		else if (seed%29==0 && patch>.25) c.put(x,y+1,z,Blocks.OXEYE_DAISY);
		else if ((seed%11==1 && patch<-.63) || seed%23==2) {
			var state=(patch<-.63?Blocks.PEONY:Blocks.TALL_GRASS).defaultBlockState();
			c.state(x,y+1,z,state);
			c.state(x,y+2,z,state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		} else if (seed%29==1 && patch<-.15) c.put(x,y+1,z,Blocks.AZALEA);
		else c.put(x,y+1,z,patch<-.38 ? Blocks.FERN : Blocks.SHORT_GRASS);
	}

	// Oaks spread across the path in pairs, with tall birches at the edges of the light.
	// Negative heights mark the narrower birches. Keep the inner clearing and its sky clear.
	private static final int[][] GROVES={
			{21,290,-9},{24,294,14},{31,298,-8},{35,293,-10},{41,290,11},{45,294,8},
			{21,306,9},{25,312,-9},{20,317,-10},{28,321,12},{32,317,9},{36,313,-8},
			{36,301,13},{44,306,-10},{48,299,-7},{52,301,11},{57,303,-11},{53,291,9},
			{40,321,12},{44,325,-8},{39,332,-9},{48,332,10},{44,340,-9},{38,343,10},
			{21,329,-10},{26,334,9},{30,345,10},{25,348,-8},{20,340,-9},
			{59,317,10},{65,322,-8},{69,326,9},{64,332,-9},{57,335,11},{53,342,-7},
			{67,313,-10},{71,309,12},{78,315,11},{75,322,10},{82,324,-10},{87,319,-8},
			{62,298,10},{68,295,-8},{74,291,9},{82,295,12},{88,298,-10},{95,294,10},
			{61,286,-7},{70,288,10},{83,286,-9},{89,289,-9},{98,287,9},
			{90,302,10},{83,311,-9},{94,316,12},{96,324,-9},{91,333,-10},{84,335,9},
			{72,338,9},{62,345,-10},{70,348,12},{78,343,-8},{82,348,10},
			{104,285,-9},{110,285,10},{121,286,-10},{128,285,10},{132,288,-9},
			{139,286,-10},{145,292,12},{141,296,9},{146,301,-8},{142,310,11},
			{149,307,9},{153,297,10},{159,289,-9},{158,306,-9},{160,311,10},
			{139,315,-10},{141,321,12},{148,319,-8},{152,325,10},{159,321,-10},
			{153,333,-8},{158,339,12},{146,336,11},{140,331,-9},{136,337,10},
			{131,332,12},{124,331,-10},{120,335,-8},{114,333,10},{107,337,12},
			{102,332,-9},{96,339,11},{89,346,9},{101,346,-8},{115,345,-9},
			{122,343,11},{130,348,-9},{141,346,8},{152,345,-11},{160,349,10}
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-166,-355,-14,-279)) return;
		// All crowns before the timber so a neighbour's bough cannot sever a trunk.
		for (int pass=0;pass<=1;pass++) for (int[] t:GROVES) {
			int u=t[0],d=t[1],x=-u,z=-d;
			if (!c.near(x-6,z-6,x+6,z+6)) continue;
			int y=height(u,d,verge(u,d),spring(u,d)),top=y+Math.abs(t[2]);
			if (t[2]<0) {
				if (pass==0) crown(c,x,top,z,2,Blocks.BIRCH_LEAVES);
				else trunk(c,x,y,z,top,Blocks.BIRCH_LOG);
			} else {
				int side=hash(u,d)%2==0 ? 1:-1;
				int forward=hash(d,u)%2==0 ? 1:-1;
				if (pass==0) {
					crown(c,x,top,z,3,Blocks.OAK_LEAVES);
					crown(c,x+side,top-2,z+2*forward,2,Blocks.OAK_LEAVES);
					crown(c,x+side*3,top-1,z,2,Blocks.OAK_LEAVES);
				} else {
					trunk(c,x,y,z,top,Blocks.OAK_LOG);
					c.box(x,top-4,z,x,top-4,z+2*forward,Blocks.OAK_WOOD);
					c.box(x,top-3,z+2*forward,x,top-2,z+2*forward,Blocks.OAK_LOG);
					c.box(x,top-3,z,x+side*3,top-3,z,Blocks.OAK_WOOD);
					c.box(x+side*3,top-2,z,x+side*3,top-1,z,Blocks.OAK_LOG);
				}
			}
		}
	}

	private static void trunk(KingdomCanvas c,int x,int y,int z,int top,Block wood) {
		c.put(x,y,z,Blocks.ROOTED_DIRT);
		c.box(x,y+1,z,x,top,z,wood);
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int radius,Block leaf) {
		for (int i=-radius;i<=radius;i++) for (int j=-radius;j<=radius;j++) {
			int seed=hash(x+i,z+j);
			int depth=radius*radius-i*i-j*j;
			if (depth< -1 || depth<=0 && seed%5==0) continue;
			int cap=depth>=4?2:depth>=1?1:0;
			int drop=depth>=2 ? 1+seed%2 : 0;
			c.box(x+i,y-drop,z+j,x+i,y+cap,z+j,leaf);
		}
	}
}
