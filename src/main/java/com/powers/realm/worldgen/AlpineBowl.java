package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A hidden saddle beyond Ember Wood. Distances u and n measure west and north
 * from Emberwatch. Each building has one surveyed bench; only its lip is graded. */
final class AlpineBowl {
	private AlpineBowl() {}

	private record Bench(int u,int n,int half,int depth,int y,int apron) {
		int distance(int west,int north) {
			int a=Math.abs(west-u),b=Math.abs(north-n);
			if (depth>0) return Math.max(a-half,b-depth);
			return (int)Math.ceil(Math.sqrt(a*a+b*b))-half;
		}
	}

	private static final Bench[] BENCHES={
			new Bench(418,349,32,0,63,3), new Bench(314,407,37,33,37,3),
			new Bench(239,390,27,35,42,3), new Bench(267,316,12,0,31,3),
			new Bench(353,273,40,19,32,8)
	};

	static boolean reserved(int x,int z) {
		int u=-x,n=-z;
		if (u<115 || u>532 || n<151 || n>528 || Math.max(u,n)<277) return false;
		if (u<185) return n>=305 && n<=362 && AlpineTracks.at(u,n)!=null;
		if (n<186) return u>=286 && u<=449;
		return u>=211 || n>320;
	}

	private static double ease(double d,double width) {
		double t=Math.clamp(d/width,0,1);
		return t*t*(3-2*t);
	}

	private static double crest(double x,double z) {
		double d=1-x*x-z*z;
		return d>0 ? d*d : 0;
	}

	private static int field(int u,int n) {
		return Math.max(Math.abs(u-362)-55,Math.abs(n-204)-49);
	}

	// Tilt each summit independently so the tall grey spines break at different
	// heights. Two folds of pale scree sit below the darker opencast seam.
	private static double relief(int u,int n,double fold,double grit) {
		double warp=11*fold+2.8*grit;
		double a=(u-326+warp-.16*(n-333))/151.;
		double b=(n-330+5*noise(n,u,22)-warp*.43)/142.;
		double d=Math.sqrt(a*a+b*b);
		double band=Math.max(0,1-Math.abs(d-1)*3.25);
		double rock=67+27*noise(u+30,n,49)+17*noise(u,n+62,13);
		double horns=82*crest((u-467+.28*(n-359)+warp)/47,(n-359)/47.)
				+43*crest((u-481+warp)/31,(n-410-.42*(u-481))/37.)
				+83*crest((u-355)/42.,(n-470-.46*(u-355)-warp)/34.)
				+65*crest((u-245+warp)/52,(n-466)/32.)
				+46*crest((u-194)/28.,(n-387+warp)/42.)
				+65*crest((u-456+warp)/39,(n-256)/51.);
		double fissure=Math.max(0,1-7*Math.abs(noise(u-31,n+u/3,9)));
		double slope=32+8*fold+4*noise(u,n,12)+2*grit+9*crest((u-296)/36.,(n-355)/30.);
		double point=slope+rock*band*(.32+.68*band)+horns+
				Math.min(1,band+horns/45)*(12*grit+4*noise(u,n,2)-9*fissure);
		// The wind rounds the last few blocks of exposed snow and stone.
		double crown=Math.max(0,point-148);
		return Math.min(224,point-6*crown/(crown+11));
	}

	private static double pool(int u,int n) {
		double offset=n-349;
		if (Math.abs(offset)>29 || u<344 || u>377) return 2;
		double channel=361+3*noise(u,n,10)-.14*offset;
		double width=5.8+2.4*noise(n,u,6)+1.5*crest(offset/17,0);
		return Math.hypot((u-channel)/width,offset/25);
	}

	private static int ground(int u,int n,int wild,AlpineTracks.Tread trail) {
		double fold=noise(u,n,29),grit=noise(u,n,5);
		int rim=Math.min(Math.min(532-u,528-n),Math.min(Math.max(u,n)-276,Math.min(u-185,n-150)));
		if (n<186) rim=Math.min(rim,Math.min(u-286,449-u));
		if (u<220 && n<=320) rim=Math.min(rim,u-210);
		if (u<211 && n>320) rim=Math.min(rim,n-320);
		double y=wild;
		if (rim>0) y+=ease(rim,32)*(relief(u,n,fold,grit)-wild);
		int edge=field(u,n);
		if (edge<=24) {
			double farm=32-(Math.max(0,249-n)+2)/5;
			y=farm+(y-farm)*ease(edge,23+3*fold);
		}
		// Let the two close terraces share a slope. Painting one after the
		// other would pull the market up to the house wall at their junction.
		double weight=1;
		for (Bench site : BENCHES) {
			int d=site.distance(u,n);
			if (d<=site.apron) {
				y=site.y;
				weight=1;
				break;
			}
			if (d>=42) continue;
			double influence=1/ease(d-site.apron,28+4*fold+2*grit)-1;
			y+=influence*site.y;
			weight+=influence;
		}
		y/=weight;
		// Two rough outcrops turn the mill's old straight retaining bank.
		// Match the end of each furrow on the west and the moat on the east.
		if (u<=307 && u>276 && n>175 && n<294) {
			double t=(u-276)/31.;
			double lip=4*t*(1-t), bend=5*noise(n,u,10)+2*grit;
			double edgeY=32-(Math.max(0,249-n)+2)/5;
			double shoulder=11*crest((u-290+.38*(n-260))/13,(n-260)/11.)
					+8*crest((u-287-.27*(n-218))/14,(n-218)/18.)
					-6*crest((u-292)/14.,(n-235)/9.);
			double slope=edgeY*ease(u-276+lip*bend,31)+lip*(shoulder+1.8*grit);
			y+=(Math.max(0,slope)-y)*ease(n-175,20)*ease(294-n,23);
		}
		// Break the observatory's long apron with splintered ledges, keeping
		// the masonry footing, bridge path and western sight line untouched.
		int flank=BENCHES[0].distance(u,n);
		if (flank>2 && flank<28 && Math.abs(n-349)>9) {
			double edgeRock=7*noise(u+n/4,n,8)+3*grit+1.8*noise(u,n,3);
			y+=edgeRock*ease(flank-2,7)*ease(28-flank,9)*ease(Math.abs(n-349)-9,6);
		}
		// Keep the setting sun in the observatory's western slit. The ravine
		// widens towards the horizon between two offset granite shoulders.
		if (u>=450 && Math.abs(n-349)<35) {
			double gap=Math.abs(n-349)-5-(u-450)*.06;
			double shelf=65+.30*(u-405)+5*fold+3*grit;
			y-=Math.max(0,y-shelf)*(1-ease(gap,16+5*fold));
		}
		// A meltwater tarn lies below the arches. Its banks meet the high saddle
		// on the west without bringing the hillside through the bridge deck.
		double water=pool(u,n);
		if (water<2) {
			double bed=18+4*water+grit;
			y=bed+(y-bed)*ease(water-.75,1.12);
		}
		if (trail!=null && !(u>=341 && Math.abs(n-349)<=16)) {
			if (trail.walk()) return trail.y();
			// The old quarry face resumes above a narrow wooded shoulder.
			// Anchor the trees to the same bench even across a chunk boundary.
			double shoulder=5*ease(u-129,12)*ease(228-u,15);
			double toe=trail.y()+Math.min(shoulder,trail.edge())*(.52+.31*grit);
			double blend=ease(trail.edge()-shoulder,11+grit-shoulder*.55);
			y=toe+(y-toe)*blend;
		}
		if (u>=341 && u<=385 && Math.abs(n-349)<=9) {
			int floor=AlpineTracks.at(u,349).y();
			double recess=ease(Math.min(u-340,386-u),9);
			double limit=floor-1-recess*17*ease(10-Math.abs(n-349),7);
			y=Math.min(y,limit);
		}
		if (u>=343 && u<=379 && n>=318 && n<=379 && water>=1.6) y=Math.max(25,y);
		return (int)Math.round(y);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (!reserved(x,z)) return false;
		int u=-x,n=-z;
		if (field(u,n)<=0) return false;
		var trail=AlpineTracks.at(u,n);
		for (Bench site : BENCHES) if (site.distance(u,n)<=0) {
			KingdomLandscape.hillside(c,0,x,z,site.y,seed,false);
			c.put(x,site.y,z,Blocks.GRASS_BLOCK);
			return true;
		}
		int y=ground(u,n,wild,trail);
		if (AlpineTracks.span(u,n)) {
			bank(c,x,z,y,seed);
			return true;
		}
		if (trail!=null && trail.walk()) {
			KingdomLandscape.hillside(c,0,x,z,y,seed,false);
			AlpineTracks.pave(c,u,n,trail,seed);
		} else bank(c,x,z,y,seed);
		return true;
	}

	private static void bank(KingdomCanvas c,int x,int z,int y,int seed) {
		double damp=noise(x,z,11), grain=noise(x,z,4);
		if (pool(-x,-z)<1.85 && y<24) {
			KingdomLandscape.hillside(c,0,x,z,y,seed,false);
			c.put(x,y,z,seed%4==0 ? Blocks.CLAY : Blocks.GRAVEL);
			c.box(x,y+1,z,x,24,z,Blocks.WATER);
			return;
		}
		int rock=66+(int)(damp*13+grain*8);
		c.put(x,-29,z,Blocks.BEDROCK);
		// Tilt the warm beds beneath the rim. The WorldEdit wash has just
		// 96 rows, so sample its full range across the lower limestone only.
		double fold=y>31 ? noise(x+z/3,z,27) : 0;
		int dip=(int)Math.round(9*fold+4*damp+1.5*grain);
		int top=y>rock ? y : y-3;
		int bottom=Math.min(y>rock ? top-1 : top,43-dip);
		c.box(x,-28,z,x,bottom,z,Blocks.STONE);
		if (top>bottom) {
			// Follow the actual cuts in relief(). Dark streaks run down the
			// cracks and collect as scree where the hard beds meet the grass.
			double joint=Math.abs(noise(-x-31,-z-x/3,9));
			boolean cleft=joint<.13 && damp<.47;
			int snow=159+(int)(11*damp+grain*5);
			int mantle=y>snow ? Math.min(y-snow,cleft ? 1 : 5+(int)(3*fold+grain)) : 0;
			int foot=rock+(int)(10+6*fold);
			Block debris=grain<-.34 ? Blocks.COBBLESTONE : grain>.23 ? Blocks.GRAVEL : Blocks.ANDESITE;
			Block face=cleft ? Blocks.TUFF : damp>.26 ? Blocks.ANDESITE : Blocks.STONE;
			for (int h=bottom+1;h<=top;h++) {
				int band=h+dip;
				Block stone;
				if (h>y-mantle) stone=Blocks.SNOW_BLOCK;
				else if (h>=y-2 && y<foot && (cleft || damp+grain<-.31)) stone=debris;
				else if (band<83) {
					stone=switch(StoneAtlas.tone(x,(band-43)*95/39,z)) {
						case 0 -> Blocks.PACKED_MUD;
						case 1 -> Blocks.DRIPSTONE_BLOCK;
						case 2 -> Blocks.SANDSTONE;
						case 3 -> cleft ? Blocks.DRIPSTONE_BLOCK : Blocks.SMOOTH_SANDSTONE;
						case 4 -> fold>.08 ? Blocks.DIORITE : Blocks.DRIPSTONE_BLOCK;
						case 5 -> Blocks.ANDESITE;
						case 6 -> Blocks.STONE;
						default -> face;
					};
				} else {
					// The exposed high ribs carry a broken pale vein between
					// two unequal shale beds. Wind strips snow from their sides.
					int stratum=band+(int)((h-82)*damp*.21);
					if (cleft && joint<.055 && stratum>92) stone=Blocks.DEEPSLATE;
					else if (stratum>=91 && stratum<99+grain*3) stone=Blocks.TUFF;
					else if (stratum>=112 && stratum<=114 && fold>.03 && !cleft) stone=Blocks.DIORITE;
					else if (stratum>=127 && stratum<141+fold*5) stone=damp<-.25 ? Blocks.TUFF : Blocks.ANDESITE;
					else if (stratum>153 && joint>.37) stone=Blocks.ANDESITE;
					else stone=face;
				}
				c.put(x,h,z,stone);
			}
			if (y>rock) return;
			if (y>rock-10 && (cleft || damp+grain<-.48)) {
				c.box(x,y-2,z,x,y-1,z,Blocks.ANDESITE);
				c.put(x,y,z,damp>.16 ? Blocks.MOSSY_COBBLESTONE : debris);
				return;
			}
		}
		if (x< -282 && x> -301 && z< -191 && z> -278 && damp+grain*.55>.12) {
			c.box(x,y-3,z,x,y-1,z,grain<0 ? Blocks.ANDESITE : Blocks.STONE);
			c.put(x,y,z,damp>.53 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK);
			if (damp<=.53 && seed%4==0) c.put(x,y+1,z,Blocks.FERN);
			return;
		}
		c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,damp<-.53 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
		if (seed%5==0) c.put(x,y+1,z,grain>.47 ? Blocks.FERN : Blocks.SHORT_GRASS);
		else if (grain>.36 && damp>.14 && seed%9==2)
			c.put(x,y+1,z,seed%13<4 ? Blocks.POPPY : seed%4==0 ? Blocks.CORNFLOWER : Blocks.OXEYE_DAISY);
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-532,-528,-115,-151)) return;
		AlpineTracks.bridge(c);
		if (c.near(-215,-358,-136,-325)) grove(c,FIR_LINE);
		if (c.near(-305,-274,-276,-190)) grove(c,MILL_EDGE);
		if (c.near(-497,-492,-213,-189)) forest(c);
	}

	private static final int[][] FIR_LINE={
		{143,347},{151,339},{155,350},{163,338},{172,351},{175,339},
		{179,351},{187,335},{195,346},{203,331},{209,344}
	};

	private static final int[][] MILL_EDGE={
		{296,201},{290,206},{296,213},{284,217},{299,222},
		{291,243},{298,247},{285,253},{299,258},{291,263},{285,269}
	};

	private static void grove(KingdomCanvas c,int[][] roots) {
		for (int[] root : roots) {
			int u=root[0], n=root[1];
			if (!c.near(-u-5,-n-5,-u+5,-n+5)) continue;
			var trail=AlpineTracks.at(u,n);
			int y=ground(u,n,0,trail);
			pine(c,-u,y,-n,hash(u,n),true);
		}
	}

	// Resolve roots even when they live in an adjacent chunk. The long gaps
	// between groves follow the high grass, not the edges of the building pads.
	private static void forest(KingdomCanvas c) {
		for (int a=Math.floorDiv(-c.minX-27,7);a*7<=-c.minX+6;a++)
			for (int b=Math.floorDiv(-c.minZ-27,7);b*7<=-c.minZ+6;b++) {
				int key=hash(a*19,b*13);
				int u=a*7+key%6,n=b*7+(key/11)%6;
				if (u<220 || u>490 || n<196 || n>485 || Math.max(u,n)<310) continue;
				if (!c.near(-u-5,-n-5,-u+5,-n+5) || field(u,n)<=6 || pool(u,n)<1.7) continue;
				var trail=AlpineTracks.at(u,n);
				if (trail!=null && trail.edge()<6) continue;
				if (u>=333 && u<=392 && Math.abs(n-349)<=9) continue;
				if (Math.hypot(u-325,n-333)<13 || u>=449 && Math.abs(n-349)<=7) continue;
				boolean covered=false;
				for (var site : BENCHES) if (site.distance(u,n)<7) covered=true;
				if (covered) continue;
				double grove=noise(u+43,n,33)+.45*noise(u,n,12);
				boolean sheltered=trail!=null && u<260 || n>=295 && n<=320 && u>=320 && u<345;
				if (!sheltered && grove<.15 && (grove<-.32 || key%5!=1)) continue;
				int y=ground(u,n,0,trail);
				if (y<25 || y>58 || y>66+13*noise(-u,-n,11)+8*noise(-u,-n,4)) continue;
				pine(c,-u,y,-n,key,sheltered);
			}
	}

	private static void pine(KingdomCanvas c,int x,int base,int z,int seed,boolean sheltered) {
		int high=base+17+seed%15+(sheltered ? 4 : 0);
		for (int y=high+1;y>=base+6;y--) {
			int depth=high+1-y;
			int r=depth<2 ? 0 : depth<6 ? 1 : depth<11 ? 2 : depth<20 ? 3 : 4;
			if (r>0 && (depth+seed%5)%4==0) r--;
			int breadth=r*r+r/2;
			for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
				if (i*i+j*j>breadth || i==0 && j==0 && depth>1) continue;
				int weather=hash(x+i,y+z+j);
				if (r>=2 && i*i+j*j>=breadth-1 && weather%4!=1) continue;
				if (r>=3 && i*j==0 && Math.abs(i+j)<r && depth%4==3)
					c.put(x+i,y,z+j,Blocks.SPRUCE_WOOD);
				else c.put(x+i,y,z+j,Blocks.SPRUCE_LEAVES);
			}
		}
		c.box(x,base-2,z,x,base,z,Blocks.ROOTED_DIRT);
		c.box(x,base+1,z,x,high-1,z,Blocks.SPRUCE_LOG);
		// Splay the downhill roots across the first step. On steep ground
		// the canopy should read as a tree growing out of the bank.
		if (sheltered) {
			int dz=seed%2==0 ? 1 : -1;
			c.box(x+1,base-3,z,x+1,base-1,z,Blocks.ROOTED_DIRT);
			c.put(x+1,base,z,Blocks.SPRUCE_WOOD);
			c.box(x,base-2,z+dz,x,base-1,z+dz,Blocks.ROOTED_DIRT);
			c.put(x,base,z+dz,Blocks.SPRUCE_WOOD);
		}
		if (seed%4==0) {
			c.put(x,base+1,z-1,Blocks.FLOWERING_AZALEA_LEAVES);
			c.put(x+1,base+1,z,Blocks.AZALEA_LEAVES);
		}
	}
}
