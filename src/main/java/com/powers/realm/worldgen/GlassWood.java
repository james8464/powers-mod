package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old porters' walk from Coppercross. Survey u west, d north, as on Orange Avenue. */
final class GlassWood {
	private GlassWood() {}

	// Enter each row from the south, then turn west up to this point. Each pair of
	// consecutive risers has a straight run-in and a level landing before the next turn.
	private static final int[] TURN={
			346,346,346,346,346,347,348,349,350,350,350,350,351,
			352,356,358,359,360,360,360,360,360,361,363,367,
			369,371,372,374,375,376,376,376,376,376,376,376
	};
	private static final int[] NORTH={328,334,335,343,345,356,357};
	private static final int[] WEST={353,354,365,366};

	static int trail(int d) {
		return TURN[d-325];
	}

	static boolean reserved(int x,int z) {
		return x<=-320 && x>=-420 && z<=-325 && z>=-417;
	}

	private static int grade(int u,int d) {
		int y=15;
		for (int step:NORTH) if (d>step) y++;
		for (int step:WEST) if (u>step) y++;
		return y;
	}

	private static double roadside(int u,int d) {
		int best=17*17;
		for (int row=Math.max(326,d-16);row<=Math.min(361,d+16);row++) {
			int across=Math.max(0,Math.max(trail(row-1)-u,u-trail(row)));
			best=Math.min(best,across*across+(row-d)*(row-d));
		}
		return Math.sqrt(best);
	}

	private static double edge(int u,int d) {
		return Math.hypot(Math.max(0,Math.abs(u-376)-12),Math.max(0,Math.abs(d-373)-12));
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	// Match the graded bank just behind the houses until it rejoins natural stone at d352.
	private static int bank(int u,int d,int wild) {
		if (d>=352 || u>=403) return wild;
		int y=u<346?14:15;
		double t=Math.max(ease((d-326)/26.),ease((u-381)/22.));
		double wind=noise(-u,-d,6),roll=noise(-u-9,-d,13);
		double high=wild+(wind*7+roll*4)*4*(1-t);
		y+=(int)Math.round((high-y)*t);
		if (u>348) y+=(int)Math.round((wind*1.4+roll)*(1-t));
		return y;
	}

	private static int ground(int u,int d,int wild,double lip,double path,double wave) {
		if (lip==0) return 26;
		if (path<=2) return grade(u,d);
		double fold=noise(31-u,-d,5);
		double slope=Math.clamp((376-u)*.22,-3.2,3.2);
		double saddle=26+ease(lip/8)*(wave*3.9+fold*1.8+slope);
		double hill=bank(u,d,wild);
		hill+=(saddle-hill)*(1-ease((lip-9-wave*1.75)/18));
		if (path<17 && d<361) {
			double road=grade(u,d);
			double rise=11*Math.clamp((u-346+d-325)/66.,0.,1.);
			double verge=road+ease((path-2)/6)*(15+rise-road+1.8+wave*3.9+fold*1.9);
			double weight=(1-ease((path-6-wave)/10))*(1-ease((d-357)/4.));
			if (path>3) weight*=Math.min(1,(d-325)/4.);
			hill+=(verge-hill)*weight;
		}
		return (int)Math.round(hill);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=-x,d=-z;
		if (u<330 || u>416 || d<326 || d>413) return false;
		double lip=edge(u,d),path=d<361?roadside(u,d):17;
		if (lip>=29 && path>=17) return false;
		double wave=noise(x,z,9);
		if (lip>=27+wave*1.75 && path>=16+wave) return false;
		int y=ground(u,d,wild,lip,path,wave);
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (lip==0) {
			c.put(x,y-1,z,Blocks.DIRT);
			c.put(x,y,z,Blocks.GRASS_BLOCK);
			return true;
		}

		double patch=noise(x,z,4)+wave*.55;
		if (path<=1.24+patch*.45) {
			for (int step:NORTH) if (d==step) return stair(c,x,y,z,Direction.NORTH,seed);
			for (int step:WEST) if (u==step) return stair(c,x,y,z,Direction.WEST,seed);
			Block wear=patch>.56?Blocks.ANDESITE:patch<-.62?Blocks.GRAVEL:
					path==0 && seed%5!=0?Blocks.DIRT_PATH:Blocks.COARSE_DIRT;
			c.put(x,y,z,wear);
			return true;
		}
		Block scar=scar(u,d);
		if (scar!=null) {
			c.put(x,y,z,scar);
			return true;
		}
		// Ochre strata show through the soil on the outer slopes. The lower hollow stays damp.
		if (lip>15+patch*6 && path>7+patch*3 && (d>=346+wave*6 || u>352 && y>20)) return true;
		c.put(x,y-1,z,Blocks.DIRT);
		if (path<2.1 && seed%5<3) {
			c.put(x,y,z,seed%3==0?Blocks.MOSSY_COBBLESTONE:Blocks.COARSE_DIRT);
			return true;
		}
		c.put(x,y,z,patch<-.5?Blocks.MOSS_BLOCK:patch>.9?Blocks.PODZOL:Blocks.GRASS_BLOCK);
		if (path>=2 && seed%10<3) {
			Block plant=patch<-.45?Blocks.FERN:seed%21==1?Blocks.AZURE_BLUET:
					seed%23==0?Blocks.POPPY:Blocks.SHORT_GRASS;
			c.put(x,y+1,z,plant);
		}
		return true;
	}

	private static boolean stair(KingdomCanvas c,int x,int y,int z,Direction face,int seed) {
		c.put(x,y,z,Blocks.STONE_BRICKS);
		c.stair(x,y+1,z,seed%3==0?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,face);
		return true;
	}

	// One old burn on the last bend. The dark centre is inert stone.
	private static final String[] SCAR={
			"    ..   ",
			" ..+oo.  ",
			"  +###o. ",
			".oo####+.",
			" .+o#o.  ",
			"   + .   "
	};
	private static Block scar(int u,int d) {
		if (u<367 || u>375 || d<353 || d>358) return null;
		return switch (SCAR[d-353].charAt(u-367)) {
			case '#' -> Blocks.CONCRETE.black();
			case 'o' -> Blocks.BLACKSTONE;
			case '+' -> Blocks.COBBLESTONE;
			case '.' -> Blocks.ANDESITE;
			default -> null;
		};
	}

	// The marked stones and trees stand in the fully graded part of the walk.
	private static int floor(int u,int d) {
		return ground(u,d,0,edge(u,d),d<361?roadside(u,d):17,noise(-u,-d,9));
	}

	private record Oak(int u,int d,int height,int forkU,int forkD) {}
	private static final Oak[] OAKS={
			new Oak(341,331,10,5,2),new Oak(352,329,8,-2,4),
			new Oak(355,344,12,2,-5),new Oak(364,341,9,-4,-1),
			new Oak(371,346,11,-2,4),new Oak(370,356,10,4,-1),
			new Oak(382,354,13,-5,1),new Oak(359,367,11,-2,-4),
			new Oak(358,380,9,-4,2),new Oak(365,391,12,4,1),
			new Oak(378,391,8,-3,2),new Oak(392,390,11,3,-3),
			new Oak(394,376,13,-1,5),new Oak(393,365,10,2,-4)
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-403,-400,-332,-320)) return;
		for (Oak oak:OAKS)
			if (c.near(-oak.u-9,-oak.d-9,-oak.u+9,-oak.d+9)) tree(c,oak);
		waystone(c,349,327,Direction.NORTH);
		waystone(c,357,345,Direction.WEST);
		waystone(c,379,358,Direction.NORTH);
		TwineHollow.paint(c);
	}

	private static void waystone(KingdomCanvas c,int u,int d,Direction face) {
		if (!c.near(-u-1,-d,-u+1,-d+1)) return;
		int y=floor(u,d),x=-u,z=-d;
		c.put(x,y,z,Blocks.MOSSY_COBBLESTONE);
		c.put(x,y+1,z,Blocks.TUFF_BRICKS);
		c.put(x,y+2,z,Blocks.CHISELED_RED_SANDSTONE);
		c.stair(x,y+3,z,Blocks.POLISHED_TUFF_STAIRS,face);
		int side=u==357?-1:1;
		c.box(x-side,y-1,z,x-side,y,z,Blocks.MOSSY_STONE_BRICKS);
		c.put(x-side,y+1,z,Blocks.LANTERN);
		c.put(x-side,y+2,z,Blocks.AIR);
		c.box(x,y-1,z+1,x,y,z+1,Blocks.MOSSY_COBBLESTONE);
		c.put(x,y+1,z+1,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	private static void tree(KingdomCanvas c,Oak oak) {
		int u=oak.u,d=oak.d,y=floor(u,d),h=y+oak.height;
		int a=oak.forkU,b=oak.forkD;
		crown(c,u,h+1,d,oak.height>9?4:3);
		bough(c,u,h,d,a,b,3);
		bough(c,u,h-1,d,-b/2,a/2,2);
		bough(c,u,h+1,d,b/2,-a/2,2);
		// Fork the oldest trunks and let a root turn downhill into the turf.
		c.box(-u,y-2,-d,-u,y,-d,Blocks.ROOTED_DIRT);
		c.box(-u,y+1,-d,-u,h+1,-d,Blocks.OAK_LOG);
		int du=Integer.signum(a),dd=Integer.signum(b);
		c.box(-u-du,y-2,-d,-u-du,y+(oak.height>10?5:2),-d,Blocks.OAK_WOOD);
		c.box(-u,y-2,-d-dd,-u,y+1,-d-dd,Blocks.OAK_WOOD);
		c.put(-u-du,y+1,-d-dd,Blocks.OAK_WOOD);
		c.box(-u-du,y-2,-d-dd,-u-du,y,-d-dd,Blocks.ROOTED_DIRT);
	}

	private static void bough(KingdomCanvas c,int u,int h,int d,int a,int b,int width) {
		crown(c,u+a,h,d+b,width);
		c.line(-u,h-4,-d,-u-a,h,-d-b,Blocks.OAK_WOOD);
		c.line(-u,h-3,-d,-u-a,h+1,-d-b,Blocks.OAK_WOOD);
	}

	private static void crown(KingdomCanvas c,int u,int h,int d,int radius) {
		if (!c.near(-u-radius,-d-radius,-u+radius,-d+radius)) return;
		for (int a=-radius;a<=radius;a++) for (int b=-radius;b<=radius;b++) {
			int x=u+a,z=d+b;
			if (edge(x,z)==0) continue;
			int seed=hash(x+h,z);
			double w=radius+.35+.52*noise(x,z,3)+(seed%5-2)*.14;
			double t=1-(a*a+b*b)/(w*w);
			if (t<=0) continue;
			int rise=(int)Math.round(Math.sqrt(t)*(radius-1));
			int drop=rise+(seed%7==0?1:0);
			c.box(-x,h-drop,-z,-x,h+rise,-z,seed%9==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
		}
	}
}
