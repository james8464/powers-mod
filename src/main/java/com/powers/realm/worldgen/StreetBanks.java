package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Earthworks along empty street margins. At a cutting the masonry is on the upper
 * side. Across a low spot the toe of the wall carries the road over the depression. */
final class StreetBanks {
	private StreetBanks() {}

	private record Strata(Block base,Block course,Block coping,Block stone,Block leaves) {}

	private static final Strata[] BANKS={
			new Strata(Blocks.TUFF,Blocks.TUFF_BRICKS,Blocks.POLISHED_TUFF_SLAB,
					Blocks.ANDESITE,Blocks.OAK_LEAVES),
			new Strata(Blocks.TERRACOTTA,Blocks.RED_SANDSTONE,Blocks.CUT_RED_SANDSTONE_SLAB,
					Blocks.SANDSTONE,Blocks.ACACIA_LEAVES),
			new Strata(Blocks.SANDSTONE,Blocks.CUT_SANDSTONE,Blocks.SMOOTH_SANDSTONE_SLAB,
					Blocks.SANDSTONE,Blocks.OAK_LEAVES),
			new Strata(Blocks.TUFF,Blocks.MOSSY_STONE_BRICKS,Blocks.MOSSY_STONE_BRICK_SLAB,
					Blocks.MOSSY_COBBLESTONE,Blocks.AZALEA_LEAVES),
			new Strata(Blocks.STONE,Blocks.STONE_BRICKS,Blocks.POLISHED_ANDESITE_SLAB,
					Blocks.ANDESITE,Blocks.OAK_LEAVES),
			new Strata(Blocks.DEEPSLATE,Blocks.DEEPSLATE_BRICKS,Blocks.POLISHED_DEEPSLATE_SLAB,
					Blocks.TUFF,Blocks.SPRUCE_LEAVES),
			new Strata(Blocks.TUFF,Blocks.POLISHED_TUFF,Blocks.POLISHED_TUFF_SLAB,
					Blocks.MOSSY_COBBLESTONE,Blocks.CHERRY_LEAVES)
	};

	static boolean shape(KingdomCanvas c,int x,int z,int base,int seed,int clear) {
		int a=Math.abs(x),b=Math.abs(z);
		int ax=a<123 ? 91 : 155,az=b<123 ? 91 : 155;
		int du=Math.abs(a-ax),dv=Math.abs(b-az);
		int d=Math.min(du,dv);
		if (d<2 || d>7 || du==dv) return false;
		boolean across=dv<du;
		int city=c.index;
		int line=across ? Integer.signum(z)*az : Integer.signum(x)*ax;
		int foot=across ? InnerTerraces.height(city,x,line) : InnerTerraces.height(city,line,z);
		int end=line+Integer.signum((across ? z : x)-line)*7;
		int crest=across ? InnerTerraces.height(city,x,end) : InnerTerraces.height(city,end,z);
		if (Math.abs(crest-foot)<2) return false;

		// Follow the WorldEdit gullies instead of exposing the seven survey rows.
		// Only the outer half of the bank shifts. Never disturb a foundation.
		double joint=noise(x+city*37,z+26,4);
		double lobe=Quarry.relief(city,x+121,z-73)+.56*noise(x,z+31*city,8);
		double t=Math.clamp((d-2+1.7*lobe+.58*joint)/5,0,1);
		int contour=foot+(int)Math.round((crest-foot)*t*t*(3-2*t));
		int allowance=d==7 || clear==1 ? 0 : Math.min(2,clear-1);
		int y=Math.clamp(contour,base-allowance,base+allowance);
		if (y<base) c.box(x,y+1,z,x,base,z,Blocks.AIR);
		Strata stone=BANKS[city];
		double seam=noise(x-43,z+city*7,6)+.35*joint;
		// Split masonry into short dressed revetments. A buried foundation keeps
		// their coursing continuous around a turn and below the next lower shelf.
		boolean upper=crest>foot;
		double lip=(upper ? 4.4 : 3.3)-1.4*lobe;
		boolean wall=Math.abs(d-lip)<1.15 && seam<.17;
		boolean ledge=joint>.42 && Math.abs(y-foot)>=2;
		c.box(x,Math.min(y-3,base),z,x,y-2,z,stone.base);
		if (wall || ledge) {
			Block face=wall && seam<-.04 ? stone.course : stone.stone;
			c.put(x,y-1,z,face);
			c.put(x,y,z,face);
			if (wall && seam<-.18 && d>=3) c.put(x,y+1,z,stone.coping);
			else if (city!=1 && city!=2 && seed%3==0) c.put(x,y+1,z,Blocks.MOSS_CARPET);
			return true;
		}

		boolean dry=city==1 || city==2;
		boolean garden=city==3 || city==6;
		c.put(x,y-1,z,dry ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT);
		c.put(x,y,z,dry && joint<.22 ? Blocks.COARSE_DIRT :
				garden || seam>.32 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
		if (clear<=1) return true;
		double clump=seam+.3*noise(x+city*81,z,3);
		if (clump>(dry ? .47 : .31) && d>2) {
			c.box(x,y+1,z,x,y+(clump>.8 && clear>=3 ? 2 : 1),z,
					garden && clump>.65 ? Blocks.FLOWERING_AZALEA_LEAVES : stone.leaves);
		} else if (seed%5<3) {
			c.put(x,y+1,z,clump>.06 && seed%3==0 ? KingdomGardens.flower(city) :
					garden || city==5 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
		return true;
	}
}
