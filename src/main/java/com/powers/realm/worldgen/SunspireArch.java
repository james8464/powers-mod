package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A limestone arch behind the choir. The bell towers sit inside its two ribs.
 * The high saddle behind the rose leaves the north road open to daylight. */
final class SunspireArch {
	private SunspireArch() {}

	private static double spur(double x,double z) {
		return Math.max(0,1-x*x-z*z);
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-102,-121,102,-25)) return;
		for (int x=Math.max(-102,c.minX);x<=Math.min(102,c.minX+15);x++) {
			int a=Math.abs(x);
			double crest=-68+4.5*noise(x,34,22)+1.5*noise(x,77,6)
					-8*spur((x-38)/25.,0)+7*spur((x+56)/19.,0);
			double taper=Math.sqrt(spur(Math.max(0,a-72)/26.,0));
			// West horn, broken saddle and twin eastern points. Vary the profile
			// along the ridge independently of the thickness of its hanging edge.
			double skyline=162-.0036*a*a+46*Math.pow(Math.max(0,1-Math.abs(x+10)/34.),1.34)
					+25*spur((x-47)/14.,0)+15*spur((x-28)/13.,0)
					+18*spur((x+64)/17.,0)+10*spur((x+42)/9.,0);
			double spring=132-.009*a*a+Math.max(0,a-88)*.38;
			for (int z=Math.max(-121,c.minZ);z<=Math.min(-25,c.minZ+15);z++) {
				boolean front=z>crest;
				double rib=noise(x,front?77:38,8),seam=noise(x,front?5:99,3);
				double depth=front ? 22+12*spur((x+52)/28.,0)+16*spur((x-62)/35.,0)
						: 38+6*spur((x-20)/30.,0);
				// Leave the western choir's highest gold finial silhouetted against sky.
				double width=Math.min(front ? (x< -70 ? -32 : -25)-crest : crest+121,
						(depth+7.5*rib+2*seam)*taper);
				if (width<1 || Math.abs(z-crest)>width) continue;
				double t=Math.abs(z-crest)/width;
				double fold=noise(x,z,13),split=noise(x+44,z-37,4);
				int soffit=Math.max(roof(a,z),(int)Math.round(spring-7*t+6*fold+4*split
						+5*(front?rib:-rib)-10*spur((x-52)/18.,(z+57)/14.)));
				int summit=Math.max(soffit+6,(int)Math.round(skyline-(skyline-spring-3)*t*t
						+7*fold+4*split+4*seam+4*rib+9*spur((x+10)/7.,(z+65)/8.)-Math.max(0,a-96)*2.1));
				// At the road the rock flares out into two massive haunches. North of
				// the tower roofs the bedding can come down much further than over the choir.
				double distance=Math.hypot((a-80)*1.32,(z+65)*.82);
				int skirt=(int)Math.round(9+Math.max(0,distance-6)*1.61+6*fold+4*split+8*t*t);
				// Fold the outer edge and the rear lip up towards the ridge. A flat
				// minimum here used to leave thin, downward pointing slabs in profile.
				double bevel=Math.max(0,a-85);
				int returnBed=(int)Math.round(17+.15*bevel*bevel+4*fold+4*split
						+Math.max(0,-z-78)*1.72);
				int low=Math.max(roof(a,z),Math.min(summit-10,Math.max(returnBed,Math.min(soffit,skirt))));
				if (root(x,z)) low=1;
				int slip=(int)Math.round(fold*13+split*5+.16*x);
				for (int y=low;y<=summit;y++) {
					if (low==1 && y<23 && !foot(x,y,z,23)) continue;
					c.put(x,y,z,bed(x,y,z,low,summit,slip));
				}
			}
		}
	}

	static boolean root(int x,int z) {
		int a=Math.abs(x);
		return a>=77 && a<=84 && z>=-74 && z<=-54;
	}

	// Floors here are headroom above the adjacent built plots, including their roof furniture.
	private static int roof(int a,int z) {
		if (a>=99) return 56;
		if (a>=85 && a<99 && z<=-48) return Math.max(z<=-83 ? 35 : z<=-78 ? 30 : 19,56-(99-a)*5);
		if (z<=-83) return 35;
		if (z<=-78) return 30;
		if (a>=85) return 19;
		if (a>=77 && z<=-49) return 23;
		if (a>=52 && z<=-46) return 76;
		if (z<=-67 && a<44) return 46;
		if (a>=50) return Math.max(91,121+3*(z+33));
		return 121;
	}

	// Lean the rock away from the rear stairs and leave the library's eaves clear.
	private static boolean foot(int x,int y,int z,int soffit) {
		int sign=Integer.signum(x);
		double s=z+64+sign+Math.sin(y*.08)*1.1;
		double drift=.39*Math.sin(y*.104+sign)-.48*noise(z,y,8);
		double waist=Math.min(1,Math.min(y/28.,(soffit-y)/31.));
		double across=(Math.abs(x)-80.5+drift)/(4.65-.98*waist),along=s/(12.7-3.5*waist);
		return across*across+along*along<1+.27*noise(z,y*sign,9)+.12*noise(x+z,y,4);
	}

	private static Block bed(int x,int y,int z,int soffit,int summit,int slip) {
		double wash=noise(x+(y>>2),z-(y>>3),8)+.38*noise(z-(y>>2),x,4);
		if (y==summit && y<172 && wash>.42) return wash>.72 ? Blocks.GRASS_BLOCK : Blocks.MOSS_BLOCK;
		int tone=StoneAtlas.tone(x,(y>>1)+slip-14,z);
		if (y>=soffit && y-soffit<3+3*wash || tone<2 && y<67) {
			if (wash<-.55) return Blocks.COBBLED_DEEPSLATE;
			return wash>.28 ? Blocks.ANDESITE : Blocks.TUFF;
		}
		if (wash<-.58) return y<140 ? Blocks.TUFF : Blocks.COBBLESTONE;
		if (wash>.6 && tone>4) return wash>.9 ? Blocks.CALCITE : Blocks.DIORITE;
		return wash+.09*tone>.53 ? Blocks.ANDESITE : Blocks.STONE;
	}
}
