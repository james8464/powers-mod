package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old sand cutting along the track to the library. Northings are measured from the Hub. */
final class LibraryHeath {
	private LibraryHeath() {}

	// The chalk shelves taper out before the first dunes. Allow the cut to bend
	// with the hills on the east, away from the level ground around the ferries.
	static int margin(int x,int n) {
		int curve=(n-142)*(n-142);
		return Math.min(Math.min(n-85,187-n),Math.min(x+65-curve/168,59-x-curve/123));
	}

	private static int verge(int x,int n) {
		int width=5+Math.clamp(n-139,0,13);
		return Math.abs(x-GreatLibraryBank.path(n))-width;
	}

	private static double fade(double v) {
		double f=Math.clamp(v,0,1);
		return f*f*(3-2*f);
	}

	private static double dome(double a,double b) {
		return Math.max(0,1-a*a-b*b);
	}

	// A pair of curving dunes to the west, giving way to a broken red bluff
	// on the sunny corner and two lower grazing hills above the bookbinders.
	static double slope(int x,int z,double ground) {
		int n=-z;
		int edge=margin(x,n);
		if (edge<=0) return ground;
		int side=verge(x,n);
		if (side<=0) return ground;
		double warp=noise(x+51,z,9)*1.8+noise(x,z+8,4)*.58;
		double dune=dome((x+38-(n-111)*.35+warp)/11,(n-111)/21.);
		double spur=dome((x+47+(n-121)*.28)/12,(n-121+warp)/15.);
		double brow=dome((x-5-(n-117)*.48+warp)/12,(n-117)/16.);
		double bluff=dome((x+34+warp)/17,(n-156+(x+34)*.32)/16.);
		double field=dome((x-32+warp)/19,(n-167-(x-32)*.2)/15.);
		double shoulder=4.6*dune+3.8*spur+6.5*fade(2.1*brow)
				+6.4*fade(1.48*bluff)+4.7*field+.84*warp;
		return ground+shoulder*fade(Math.min(side,edge)/9.);
	}

	static int surface(int x,int z) {
		return (int)Math.round(KingdomLandscape.ridgeHeight(ColourKingdom.HUB_X,ColourKingdom.HUB_Z,true,x,z));
	}

	// Called directly from the Hub hillside pass, while the height is already known.
	static boolean cap(KingdomCanvas c,int x,int y,int z) {
		int n=-z;
		if (y>25 || margin(x,n)<5 || verge(x,n)<1) return false;
		double fold=noise(x,z+17,6);
		double wind=dome((x+40-(n-113)*.35+fold*2)/14,(n-113+fold*2)/23.);
		double spill=dome((x+12+fold*2)/8,(n-102+(x+12)*.26)/12.);
		double dune=Math.max(wind,spill);
		int grain=hash(x+3,z);
		if (dune>.14) sand(c,x,y,z,dune,grain);
		else pasture(c,x,y,z,fold,grain);
		return true;
	}

	static void paint(KingdomCanvas c) {
		if (c.near(-38,-172,28,-102)) ledges(c);
		cacti(c);
		LibraryAcacias.paint(c);
	}

	private static void sand(KingdomCanvas c,int x,int y,int z,double dune,int grain) {
		boolean red=dune<.24 || y>=10 && dune>.60;
		c.put(x,y-3,z,Blocks.TERRACOTTA);
		c.put(x,y-2,z,Blocks.RED_SANDSTONE);
		c.put(x,y-1,z,red?Blocks.RED_SANDSTONE:Blocks.SANDSTONE);
		c.put(x,y,z,red?Blocks.RED_SAND:Blocks.SAND);
		if (grain%53==0) c.put(x,y+1,z,Blocks.DEAD_BUSH);
		else if (dune<.6 && grain%11==0) c.put(x,y+1,z,Blocks.SHORT_DRY_GRASS);
	}

	private static void pasture(KingdomCanvas c,int x,int y,int z,double fold,int grain) {
		int n=-z;
		boolean dry=n<135+fold*7 && x<19;
		double wash=noise(x+3,z,12);
		// The ochre stratum dips under both grassy hills. Its upper rim is
		// exposed where wind has stripped the sod from the west-facing lip.
		int seam=(int)Math.round(2*wash+fold);
		boolean lip=x>=-8 && x<18 && n>100 && n<134 && y-seam>=9 && y-seam<14
				|| x< -20 && x> -53 && n>139 && n<173 && y-seam>=10 && y-seam<=12;
		for (int i=-4;i<=-2;i++) {
			int bed=Math.floorMod(y+i-seam,7);
			c.put(x,y+i,z,bed<2?Blocks.GRANITE:bed<5?Blocks.TERRACOTTA:Blocks.RED_SANDSTONE);
		}
		c.put(x,y-1,z,dry || lip ? Blocks.TERRACOTTA:Blocks.DIRT);
		Block top=lip ? wash>.12?Blocks.GRANITE:Blocks.RED_SANDSTONE
				: dry && fold<-.1 ? Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK;
		c.put(x,y,z,top);
		Block tuft=Blocks.AIR;
		if (!lip && dry) {
			if (grain%6==0) tuft=Blocks.SHORT_DRY_GRASS;
			else if (grain%71==0 && fold<-.1) tuft=Blocks.DEAD_BUSH;
		} else if (!lip) {
			if (wash>.14 && grain%21==0) tuft=fold>.14 ? Blocks.OXEYE_DAISY:Blocks.DANDELION;
			else if (grain%7==0 || wash>.4 && grain%3==0) tuft=Blocks.SHORT_GRASS;
			else if (fold>.53 && grain%12==0) tuft=Blocks.BUSH;
		}
		if (tuft!=Blocks.AIR) c.put(x,y+1,z,tuft);
	}

	private static void ledges(KingdomCanvas c) {
		// The west dune has slipped over the upper end of this long sloping slab.
		if (c.near(-35,-113,-29,-106)) shelf(c,-35,-113,5,
				"0005000","0786210","0998500","9764200","8653210","4321000","2210000","1000000");
		if (c.near(-11,-117,-6,-110)) shelf(c,-11,-117,4,
				"001200","012460","234679","002589","001460","000120","001340","000110");
		// The bend opens out onto the two grass banks, boulders deep in the turf.
		if (c.near(-25,-151,-18,-145)) shelf(c,-25,-151,7,
				"02100000","06631000","79865200","08976431","00053420","00033100","00001000");
		if (c.near(20,-161,28,-155)) shelf(c,20,-161,5,
				"000000210","000035651","002456760","013564210","122310000","001000000","000010000");
		if (c.near(-34,-172,-27,-168)) shelf(c,-34,-172,7,
				"00000100","00234521","03466510","04785300","00052000");
	}

	// Half-block contours run back into the existing slope. The worn edges
	// reveal the granite layer under the rust-coloured cap.
	private static void shelf(KingdomCanvas c,int west,int north,int base,String... profile) {
		for (int i=0;i<profile.length;i++) for (int j=0;j<profile[i].length();j++) {
			int t=profile[i].charAt(j)-'0',x=west+j,z=north+i;
			if (t==0 || !c.near(x,z,x,z)) continue;
			int ground=surface(x,z),top=base+t/2;
			if (ground>top) continue;
			boolean high=t>=5;
			c.box(x,ground-1,z,x,top,z,Blocks.GRANITE);
			if (high) c.put(x,top,z,Blocks.RED_SANDSTONE);
			if (t%2!=0) c.put(x,top+1,z,high?Blocks.RED_SANDSTONE_SLAB:Blocks.GRANITE_SLAB);
			else if (ground==top) c.put(x,top+1,z,Blocks.AIR);
		}
	}

	private static void cacti(KingdomCanvas c) {
		// Planted on the flat crests, with one clear block on all four sides.
		cactus(c,-39,-102,2,false);
		cactus(c,-45,-114,3,true);
		cactus(c,-34,-123,2,false);
		cactus(c,-31,-126,1,false);
		cactus(c,-14,-101,2,true);
		cactus(c,-8,-100,1,false);
	}

	private static void cactus(KingdomCanvas c,int x,int z,int height,boolean flower) {
		if (!c.near(x-1,z-1,x+1,z+1)) return;
		int y=surface(x,z);
		for (int s:CrownLandmarks.SIDES) {
			c.put(x+s,y+1,z,Blocks.AIR);
			c.put(x,y+1,z+s,Blocks.AIR);
		}
		c.box(x,y+1,z,x,y+height,z,Blocks.CACTUS);
		if (flower) c.put(x,y+height+1,z,Blocks.CACTUS_FLOWER);
	}
}
