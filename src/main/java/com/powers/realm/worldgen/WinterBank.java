package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The winter road east of the Sun Battery. x runs east, d north, in Sunspire coordinates. */
final class WinterBank {
	private WinterBank() {}

	private static final int ICE=22;
	private static final int[] STEPS={319,323,332,336};

	static boolean reserved(int x,int z) {
		return x>=56 && x<=304 && z<=-270 && z>=-419;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int ramp(int n,int run,int rise) {
		return (Math.clamp(n,0,run)*rise+run/2)/run;
	}

	// Flat at both turns of each stair. The last straight looks straight into the bank.
	static int trail(int x) {
		return 291+ramp(x-72,19,6)+ramp(x-94,14,5)-ramp(x-113,15,5)
				+ramp(x-128,21,7)-ramp(x-153,16,5)+ramp(x-184,16,4)+ramp(x-200,19,12);
	}

	private static int grade(int x,int d) {
		if (x<=70) return 22;
		if (x<=92) return 23;
		if (x<110) return 24;
		if (x<128) return 23;
		int y=ICE;
		if (x>215) for (int step:STEPS) if (d>step) y++;
		return y;
	}

	private static double roadside(int x,int d) {
		int west=Math.max(0,x-224);
		int across=Math.min(Math.abs(d-trail(x)),Math.abs(d-trail(x-1)));
		double east=Math.hypot(west,across);
		// Cut a second way down to the ice. Neither path crosses the deep water.
		double spur=Math.hypot(x-181,Math.max(0,Math.max(299-d,d-325)));
		double north=Math.hypot(x-224,Math.max(0,Math.max(315-d,d-340)));
		return Math.min(east,Math.min(spur,north));
	}

	// A projecting point separates the two inlets. The rim is rougher than the bed.
	private static double shore(int x,int d) {
		if (x<141 || x>219 || d<297 || d>354) return 30;
		double pool=Math.hypot(.76*(x-179),d-325)-16;
		double mouth=Math.hypot(.86*(x-198),d-329)-10;
		double reedBed=Math.hypot(x-160,1.21*(d-318))-9;
		double point=6-Math.hypot(x-190,.7*(d-343));
		return Math.max(point,Math.min(pool,Math.min(mouth,reedBed)))
				+2.8*noise(x,d,8)+noise(x-11,d,3);
	}

	// The north-west edge fades out before the old borough. At the battery only the
	// fork is graded, leaving the copper collectors and the ground beneath them intact.
	private static double weight(int x,int d,double path) {
		double end=373+39*ease((x-148)/44.);
		double hill=ease((x-86)/38.)*ease((296-x)/26.)*ease((end-d)/21.)*ease((d-276)/15.);
		double fork=1-ease((path-2)/13.);
		if (x<104) fork*=ease((302-d+Math.max(0,x-86))/5.)*ease((x-61)/16.);
		if (path<=2) fork=1;
		return Math.max(hill,fork);
	}

	private static boolean site(int x,int d) {
		return Math.abs(x-224)<=12 && Math.abs(d-353)<=12;
	}

	// Snow fills the hollows. Staggered stone shoulders rise behind the hut and
	// break into a second, higher ridge rather than following the shore contour.
	private static int ground(int x,int d,double lake,double path) {
		if (site(x,d)) return 26;
		if (path<=2) return grade(x,d);
		double fold=noise(x,d,12), swell=noise(x+14,d,26), lip=noise(x,d,5);
		double h=ICE+ease(lake/11.)*(2.85+1.45*fold+1.9*swell+.76*lip);
		double scarp=7+4*fold-Math.abs(127-x);
		double rim=Math.max(d-354+9*fold,Math.max(x-253+7*swell,scarp));
		double spine=rim+2*lip;
		h+=4*ease((spine+9)/12.)+6*ease((spine-1)/8.)+7*ease((spine-11)/17.);
		h+=6.7*(1-ease(Math.hypot((x-144)*.8,d-342)/16.));
		double bunker=Math.max(Math.abs(x-224)-13,Math.abs(d-353)-13);
		double drift=26+4*ease((d-338)/6.);
		h+=(drift-h)*(1-ease(bunker/10.));
		h+=(26-h)*(1-ease((Math.hypot(x-230,d-338)-3)/6.));
		h+=(grade(x,d)-h)*(1-ease((path-2)/8.));
		return (int)Math.round(h);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int d=-z;
		if (x<62 || x>=296 || d<=276 || d>=412) return false;
		double path=roadside(x,d);
		double cut=weight(x,d,path);
		if (cut<=0) return false;
		double lake=shore(x,d);
		if (lake<=0) {
			pond(c,x,d,lake,seed);
			return true;
		}
		int y=(int)Math.round(wild+(ground(x,d,lake,path)-wild)*cut);
		KingdomLandscape.hillside(c,2,x,z,y,seed,false);
		if (site(x,d)) {
			c.put(x,y,z,Blocks.SNOW_BLOCK);
			return true;
		}
		if (cut<.28) return true;
		double patch=noise(x,d,4);
		if (path<=1.5+.38*patch) {
			footpath(c,x,d,y,seed,patch);
			return true;
		}
		// Long horizontal courses with a seam of darker rock and short pale breaks.
		double wind=noise(x+39,d,9);
		if (y>27 && path>3) {
			int band=(int)Math.round(wind*2+noise(x,d,18)*2);
			for (int i=y-9;i<y;i++) {
				int course=i+band;
				Block rock=course<25?Blocks.TUFF:course<29?Blocks.STONE:
						course==29 || course==35?Blocks.DIORITE:course<34?Blocks.ANDESITE:Blocks.STONE;
				c.put(x,i,z,rock);
			}
		}
		double drift=patch+.78*wind+.9*ease((x-91)/45.)+Math.min(.54,(y-24)*.07);
		if (lake<1.7 && patch<.23) {
			c.put(x,y,z,wind<-.2?Blocks.GRAVEL:Blocks.ANDESITE);
		} else if (y>27 && patch<-.43 && wind<0) {
			c.put(x,y,z,y>33?Blocks.STONE:Blocks.ANDESITE);
		} else if (x>89 && drift>.24) {
			c.put(x,y,z,Blocks.SNOW_BLOCK);
			if (lake>1 && path>2 && drift>.42) snow(c,x,y+1,z,(int)Math.clamp(1+drift*1.7,1,5));
		} else {
			c.put(x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,wind<-.42?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (seed%4==0 && path>2) c.put(x,y+1,z,seed%12==0 ?
					(wind<.05?Blocks.CORNFLOWER:Blocks.POPPY):Blocks.SHORT_GRASS);
		}
		return true;
	}

	private static void pond(KingdomCanvas c,int x,int d,double lake,int seed) {
		int depth=1+(int)Math.min(2,-lake*.27);
		int bed=ICE-depth-1;
		KingdomLandscape.hillside(c,2,x,-d,bed,seed,false);
		double seam=noise(x,d,6);
		c.put(x,bed,-d,seam<-.32?Blocks.CLAY:seam>.38?Blocks.TUFF:Blocks.GRAVEL);
		c.box(x,bed+1,-d,x,ICE-1,-d,Blocks.WATER);
		double drift=Math.hypot(x-181,d-325)+2*seam;
		boolean firm=Math.max(Math.abs(x-181),Math.abs(d-325))<=2 || drift<5 || seam>.59;
		c.put(x,ICE,-d,firm?Blocks.PACKED_ICE:Blocks.ICE);
	}

	private static void footpath(KingdomCanvas c,int x,int d,int y,int seed,double wear) {
		Direction rise=null;
		if (x==70 || x==92) rise=Direction.EAST;
		if (x==110 || x==128) rise=Direction.WEST;
		if (x>=222) for (int step:STEPS) if (d==step) rise=Direction.NORTH;
		if (rise!=null) {
			c.put(x,y,-d,Blocks.ANDESITE);
			c.stair(x,y+1,-d,seed%4==0?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_STAIRS,rise);
		} else {
			c.put(x,y,-d,wear<-.48?Blocks.ANDESITE:wear>.43?Blocks.GRAVEL:
					seed%6==0?Blocks.COBBLESTONE:Blocks.COARSE_DIRT);
		}
	}

	private static void snow(KingdomCanvas c,int x,int y,int z,int n) {
		c.state(x,y,z,Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS,n));
	}

	// Groves on the outer shoulder. Keep the western saddle and the view from the ice
	// towards the two red caps open. All trunks are inside the fully graded contour.
	private record Tree(int x,int d,int height,Block log) {}
	private static Tree oak(int x,int d,int h) { return new Tree(x,d,h,Blocks.DARK_OAK_LOG); }
	private static Tree birch(int x,int d,int h) { return new Tree(x,d,h,Blocks.BIRCH_LOG); }
	private static Tree fir(int x,int d,int h) { return new Tree(x,d,h,Blocks.SPRUCE_LOG); }
	private static final Tree[] WOOD={
			oak(125,312,10),oak(131,316,8),birch(138,313,8),oak(126,323,9),
			birch(133,326,9),fir(142,324,13),oak(125,336,8),oak(128,343,10),
			birch(134,339,7),oak(132,351,9),birch(141,352,8),oak(151,350,8),
			birch(155,345,7),oak(157,355,11),oak(164,357,8),fir(165,345,11),
			birch(170,352,8),oak(173,361,9),oak(182,364,11),birch(179,354,8),
			fir(187,350,14),fir(192,353,9),oak(190,369,9),oak(198,364,10),
			birch(202,356,10),oak(205,372,8),fir(213,374,12),oak(222,379,10),
			birch(228,376,7),oak(236,373,10),oak(244,375,9),oak(251,369,11),
			birch(244,361,9),fir(247,352,14),oak(261,361,8),birch(262,354,9),
			oak(268,348,10),oak(260,340,10),birch(254,334,8),fir(241,331,13),
			fir(239,324,9),oak(265,325,11),oak(256,317,9),oak(263,312,10),
			birch(248,321,10),birch(244,314,9),oak(253,307,8),oak(265,298,9),
			oak(251,296,11),birch(244,301,8),oak(236,293,8),oak(228,298,10),
			birch(222,303,9),oak(214,294,9),oak(206,292,9),birch(201,296,7),
			oak(187,291,8),birch(180,292,9),oak(162,292,8),fir(149,294,10),
			birch(141,292,7),oak(134,292,8),oak(125,291,10)
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(119,-386,274,-285)) return;
		for (Tree tree:WOOD) {
			int x=tree.x,d=tree.d;
			if (!c.near(x-6,-d-6,x+6,-d+6)) continue;
			int y=ground(x,d,shore(x,d),roadside(x,d));
			if (tree.log==Blocks.SPRUCE_LOG) spruce(c,x,y,-d,tree.height);
			else grove(c,x,y,-d,tree);
		}
		mushroom(c,145,343,6);
		mushroom(c,230,338,5);
	}

	private static void mushroom(KingdomCanvas c,int x,int d,int h) {
		if (!c.near(x-2,-d-2,x+2,-d+2)) return;
		int z=-d,y=ground(x,d,shore(x,d),roadside(x,d)),top=y+h;
		c.put(x,y,z,Blocks.PODZOL);
		c.box(x,y+1,z,x,top-1,z,Blocks.MUSHROOM_STEM);
		for (int a=-2;a<=2;a++) for (int b=-2;b<=2;b++) {
			int edge=Math.max(Math.abs(a),Math.abs(b));
			if (Math.abs(a)+Math.abs(b)>3) continue;
			if (edge==2) c.box(x+a,top-2,z+b,x+a,top-1,z+b,Blocks.RED_MUSHROOM_BLOCK);
			else {
				c.put(x+a,top,z+b,Blocks.RED_MUSHROOM_BLOCK);
				if (a+b<1) snow(c,x+a,top+1,z+b,1);
			}
		}
	}

	private static void spruce(KingdomCanvas c,int x,int y,int z,int height) {
		int top=y+height;
		c.box(x,y,z,x,top-2,z,Blocks.SPRUCE_LOG);
		for (int a=-4;a<=4;a++) for (int b=-4;b<=4;b++) {
			int seed=hash(x+a,z+b);
			double radius=Math.hypot(a,b)+(seed%5-2)*.16;
			if (a*b==0) radius-=.43;
			int last=0;
			for (int h=3;h<=height;h++) {
				double width=.52+(height-h)*.31;
				if ((height-h)%3==1) width+=.66;
				if ((height-h)%3==2) width-=.57;
				if (radius>width || a==0 && b==0 && h<height-1) continue;
				c.put(x+a,y+h,z+b,Blocks.SPRUCE_LEAVES);
				last=h;
			}
			if (last>0 && seed%4!=0) snow(c,x+a,y+last+1,z+b,1+seed%2);
		}
	}

	private static void grove(KingdomCanvas c,int x,int y,int z,Tree tree) {
		boolean pale=tree.log==Blocks.BIRCH_LOG;
		int top=y+tree.height,lean=hash(x,z)%2==0?-1:1;
		if (pale) {
			tuft(c,x+lean,top-2,z-1,2,Blocks.BIRCH_LEAVES);
			tuft(c,x,top,z,2,Blocks.BIRCH_LEAVES);
			c.line(x,top-4,z,x+lean,top-2,z-1,Blocks.BIRCH_LOG);
		} else {
			tuft(c,x+3*lean,top-2,z+1,3,Blocks.DARK_OAK_LEAVES);
			tuft(c,x-2*lean,top-1,z-2,3,Blocks.DARK_OAK_LEAVES);
			tuft(c,x,top,z,4,Blocks.DARK_OAK_LEAVES);
			c.box(x+lean,y-3,z,x+lean,top-2,z,Blocks.DARK_OAK_LOG);
			c.line(x,top-4,z,x+3*lean,top-2,z+1,Blocks.DARK_OAK_WOOD);
			c.line(x,top-4,z,x-2*lean,top-1,z-2,Blocks.DARK_OAK_WOOD);
		}
		c.box(x,y,z,x,top,z,tree.log);
	}

	private static void tuft(KingdomCanvas c,int x,int y,int z,int width,Block leaf) {
		for (int a=-width;a<=width;a++) for (int b=-width;b<=width;b++) {
			int seed=hash(x+a+y,z+b);
			int r=a*a+b*b;
			if (r>width*width+seed%5-2) continue;
			int h=r<=width*width/2?2:1;
			c.box(x+a,y-h,z+b,x+a,y+h-1,z+b,leaf);
			if (seed%5<=1) snow(c,x+a,y+h,z+b,1);
		}
	}
}
