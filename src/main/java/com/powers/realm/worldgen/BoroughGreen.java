package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.CLAY;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COMPOSTER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.FERN;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LILY_PAD;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.PACKED_MUD;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The strips outside the plots belong to the town. Walks and drainage channels serve
 * the same doors on both sides, leaving room at the carriage crossings for carts to turn. */
final class BoroughGreen {
	private BoroughGreen() {}

	static void gardens(KingdomLot p,int sign,int first,int crossing,int seed) {
		if(!p.near(6*sign,first-4,149*sign,500)) return;
		int turn=sign==1 ? 1 : 3;
		int start=first+24;
		// Fieldstone pathways taper into the working yards instead of ending at the plot line.
		for(int centre : new int[]{start,473}) {
			if(centre==start && first>400) continue;
			for(int x:new int[]{35,85,94,144}) {
				if(!p.near((x-5)*sign,centre-25,(x+5)*sign,centre+25)) continue;
				int gap=x==85 || x==144 ? -2 : 2;
				for(int i=-24;i<=24;i++) {
					double curve=noise(i+seed,x,5);
					if(Math.abs(i+gap)<4) {
						for(int a=-5;a<=5;a++) {
							int distance=Math.abs(i+gap);
							if(distance<=1 || distance<2.8+curve)
								p.put((x+a)*sign,0,centre+i,distance==0 ? GRAVEL : COARSE_DIRT);
						}
					} else {
						int h=(int)Math.round(1.6+1.2*curve);
						int u=x*sign,z=centre+i;
						p.put(u,0,z,h>1 ? MOSS_BLOCK : GRASS_BLOCK);
						if(h>=1) p.put(u,1,z,h>1 ? AZALEA_LEAVES : COBBLESTONE);
						if(h>=2) p.put(u,2,z,curve>.45 ? FLOWERING_AZALEA_LEAVES : OAK_LEAVES);
						if(h>=3) p.put(u,3,z,OAK_LEAVES);
						if(curve>-.3) p.put((x+Integer.signum(gap))*sign,1,z,i%4==0 ? KingdomGardens.flower(p.c.index) : SHORT_GRASS);
					}
				}
				for(int side:new int[]{-1,1}) {
					int z=centre+side*(9+hash(seed+x,side+centre)%11);
					if((x+seed+side+centre)%5!=0) KingdomCourts.tree(p,x*sign,z,seed+x+side,3+seed%3);
				}
			}
		}
		if(first>400) return;
		// A broad strip reserved for trees, benches and a rainwater channel between the closes.
		for(int a=30;a<=145;a++) {
			int x=sign*a;
			if(!p.near(x,430,x,449) || Math.abs(a-89)<=4) continue;
			boolean walk=Math.abs(a-60)<4 || Math.abs(a-118)<4;
			double slope=Quarry.relief(p.c.index,x,seed*2);
			double bend=.48*noise(a,seed,6)+.86*slope;
			int brook=434+Math.clamp((int)Math.round(1.9*bend),-1,1);
			for(int z=431;z<=449;z++) {
				if(z>=438 && z<=442) continue;
				if(walk) {
					p.put(x,0,z,Math.abs(z-brook)<=2 ? SPRUCE_PLANKS : GRAVEL);
				} else if(z==brook || (Math.abs(z-brook)==1 && bend>-.47) ||
						(bend>.53 && z==brook-2)) {
					p.put(x,-1,z,z==brook ? GRAVEL : CLAY);
					p.put(x,0,z,a>31 && a<145 ? WATER : MOSSY_COBBLESTONE);
					if(a>31 && a<145 && z==brook && (a+seed)%13==0) p.put(x,1,z,LILY_PAD);
				} else if (Math.abs(z-brook)<=2) {
					p.put(x,0,z,bend>.45 ? MOSSY_COBBLESTONE : MOSS_BLOCK);
					if(bend<-.28 || a%5==0) p.put(x,1,z,a%3==0 ? FERN : SHORT_GRASS);
					if(bend>.25 && z<brook && a%3!=0) p.put(x,1,z,AZALEA_LEAVES);
				} else if(z>=445 && z<=448) {
					int t=hash(a,z+seed);
					p.put(x,0,z,bend<-.24 ? GRASS_BLOCK : MOSS_BLOCK);
					if(t%4==1) p.put(x,1,z,t%12==1 ? KingdomGardens.flower(p.c.index) : SHORT_GRASS);
				}
			}
		}
		for(int x : new int[]{44,76,104,135}) {
			int t=seed+x;
			KingdomCourts.tree(p,sign*(x+t%3),446,t,4+t%3);
			var seat=p.at(sign*(x-5),445,2);
			if((x+seed)%3!=0) bench(seat);
			else cart(seat);
		}
		// The open verge on the far side of the clock is the unloading court.
		if (sign==1) {
			cart(p.at(sign*23,crossing-5,turn));
		} else bench(p.at(sign*23,crossing+4,turn));
	}

	static Block paving(int x,int z,int city) {
		double wear=noise(x+city,z,4);
		if(city==1 || city==2) return wear>.31 ? SANDSTONE : wear<-.32 ? PACKED_MUD : CUT_SANDSTONE;
		return wear>.29 ? ANDESITE : wear<-.36 ? MOSSY_COBBLESTONE : wear>.03 ? COBBLESTONE : GRAVEL;
	}

	static void doorstep(KingdomLot p,int width,int seed) {
		for(int side : new int[]{-1,1}) {
			int u=(width-2)*side;
			if((side+seed)%3==1) {
				p.put(u,1,0,BARREL);
				p.put(u+side,1,0,COMPOSTER);
				p.put(u,2,0,seed%2==0 ? LANTERN : FLOWER_POT);
			} else {
				for(int j=-1;j<=1;j++) {
					p.put(u+j,1,0,MOSS_BLOCK);
					p.shutter(u+j,1,1,SPRUCE_TRAPDOOR);
					p.put(u+j,2,0,j==0 ? KingdomGardens.flower(p.c.index) : AZALEA_LEAVES);
				}
			}
		}
	}

	private static void bench(KingdomLot p) {
		for(int i=-2;i<=2;i++) {
			p.put(i,0,0,p.c.base);
			if(Math.abs(i)==2) {
				p.put(i,1,0,STRIPPED_OAK_LOG);
				p.put(i,2,0,i==2 ? LANTERN : POTTED_FERN);
			} else p.stair(i,1,0,SPRUCE_STAIRS,Direction.NORTH);
		}
	}

	private static void cart(KingdomLot p) {
		for (int x : new int[]{-2,2}) {
			p.shutter(x,1,0,DARK_OAK_TRAPDOOR);
			p.put(x,1,-1,STRIPPED_DARK_OAK_WOOD);
			p.put(x,1,1,STRIPPED_DARK_OAK_WOOD);
		}
		p.box(-1,1,-1,1,1,1,SPRUCE_PLANKS);
		p.box(-1,2,0,1,2,1,HAY_BLOCK);
		p.box(-1,3,0,0,3,0,HAY_BLOCK);
		p.put(1,2,-1,BARREL);
		p.put(-1,2,-1,COMPOSTER);
		p.box(-1,1,2,-1,1,3,SPRUCE_SLAB);
		p.box(1,1,2,1,1,3,SPRUCE_SLAB);
	}
}
