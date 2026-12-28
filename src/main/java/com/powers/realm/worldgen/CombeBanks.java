package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Exposed banks, meadow pockets and the track that takes over from each paved pass. */
final class CombeBanks {
	private CombeBanks() {}

	static void sculpt(KingdomCanvas c,int[] floor,short[] used) {
		int[] plots=null;
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			int u=Math.min(Math.abs(x),Math.abs(z)),r=Math.max(Math.abs(x),Math.abs(z));
			if(r<380 || r>500 || u>146 || u<7 || (used[x-c.minX]&(1<<(z-c.minZ)))!=0) continue;
			if(c.index==4 && x>0 && z>300 && z<411) continue;
			if(plots==null) plots=PlotClearance.survey(c,true,used);
			int clearance=PlotClearance.distance(plots,x-c.minX,z-c.minZ);
			int h=floor[(x&15)*16+(z&15)];
			int margin=Math.min(clearance-1,Math.min(u-6,Math.min(r-379,501-r)));
			if(r>=430 && r<=438 && u>27) margin=0;
			double crest=Quarry.relief(c.index,x,z);
			double rock=noise(z+37,x,5);
			int offset=Math.clamp((int)Math.round(crest*7+rock),-Math.min(3,margin),margin);
			int seed=hash(x+c.index*37,z);
			if(offset<0) c.box(x,h+offset+1,z,x,h,z,Blocks.AIR);
			int top=h+offset;
			boolean boulder=offset>=2 && rock>.07;
			Block stone=switch(c.index) {
				case 1,2 -> Blocks.SANDSTONE;
				case 3,6 -> Blocks.MOSSY_COBBLESTONE;
				case 5 -> Blocks.TUFF;
				default -> Blocks.ANDESITE;
			};
			if(offset>1) c.box(x,h+1,z,x,top-1,z,boulder ? stone : Blocks.DIRT);
			Block cap=boulder ? stone : crest<-.26 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
			c.put(x,top,z,cap);
			if(boulder || clearance<2) continue;
			if(crest>.23 && rock<-.05) {
				c.put(x,top+1,z,seed%6==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
				if(crest>.6 && clearance>=4 && seed%4!=0) c.put(x,top+2,z,Blocks.OAK_LEAVES);
			} else if(seed%5<2) c.put(x,top+1,z,seed%17==0 ? KingdomGardens.flower(c.index)
					: crest<-.35 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
	}

	static void trail(KingdomCanvas c,int x,int y,int z,int r,int seed) {
		int u=Math.abs(x)>Math.abs(z) ? z : x;
		if(r<=500 || r>=534 || Math.abs(u)>20) return;
		double t=(r-500)/34.;
		double bend=t*(Quarry.relief(c.index,x,z)*13+noise(x,z,18)*9);
		double edge=Math.abs(u-bend)+.5*noise(x,z,3);
		if(edge>5.6*(1-t) || seed%9<t*t*7) return;
		c.put(x,y,z,edge<1.6 && seed%5!=0 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
		c.put(x,y+1,z,Blocks.AIR);
	}
}
