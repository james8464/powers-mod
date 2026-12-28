package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Each front court reaches down (or up) to the ring via a flight of steps between
 * two banks. Heights are relative to the local street survey, never a loaded chunk. */
final class GuildSteps {
	private final KingdomLot p;
	private final int city,side,top,bottom;

	private GuildSteps(KingdomLot p,int side) {
		this.p=p;
		this.side=side;
		city=p.c.index;
		top=bed(0,23);
		bottom=bed(0,32);
	}

	static void plant(KingdomLot p,int side) {
		if (!p.near(-21,24,21,31)) return;
		var works=new GuildSteps(p,side);
		works.stair();
		for (int x=-21;x<=21;x++) {
			if (Math.abs(x)<4 || !p.near(x,24,x,29)) continue;
			for (int z=24;z<=29;z++) works.slope(x,z);
		}
		switch (p.c.index) {
			case 0 -> works.slag();
			case 1 -> works.dyeLine();
			case 2 -> works.delivery();
			case 3 -> works.sluice();
			case 4 -> works.wharf();
			case 5 -> works.sundial();
			case 6 -> works.lanternGarden();
		}
	}

	private int bed(int x,int z) {
		return StreetCut.front(city,side,123+x,123+z);
	}

	private void stair() {
		for (int z=24;z<=31;z++) {
			int here=bed(0,z);
			int prev=bed(0,z-1),next=bed(0,z+1);
			for (int x=-3;x<=3;x++) {
				boolean edge=Math.abs(x)==3;
				p.box(x,1,z,x,3,z,Blocks.AIR);
				p.box(x,-2,z,x,-1,z,p.c.base);
				if (edge) {
					p.put(x,0,z,city==4 ? Blocks.STRIPPED_SPRUCE_WOOD : p.c.base);
					if (z<=29) p.put(x,1,z,city==4 || city==3 ? Blocks.DARK_OAK_SLAB :
							city==1 || city==2 ? Blocks.CUT_SANDSTONE_SLAB : Blocks.POLISHED_TUFF_SLAB);
				} else if (here>prev || here>next) {
					p.stair(x,0,z,StreetCut.tread(city),here>prev ? Direction.SOUTH : Direction.NORTH);
				} else {
					Block centre=StreetCut.flagstone(city);
					boolean border=Math.abs(x)==2;
					if (city==1 && border) centre=Blocks.CUT_RED_SANDSTONE;
					if (city==2 && z==27) centre=x==0 ? Blocks.GLAZED_TERRACOTTA.yellow() : Blocks.CUT_SANDSTONE;
					if (city==5 && !border) centre=Blocks.SMOOTH_QUARTZ;
					if (city==6 && z%3==0 && border) centre=Blocks.CHERRY_PLANKS;
					p.put(x,0,z,centre);
				}
			}
		}
	}

	// The old quarry survey sets the shoulders. The tread and the existing
	// workshop rim stay fixed as each seam bulges forward or recedes.
	private int contour(int x,int z) {
		double t=(z-23)/7.;
		double quarry=Quarry.relief(city,x+123,z+123);
		double fold=1.8*noise(x+31*city,z,7)+quarry*2.2+.55*noise(x+91,z-13*city,3);
		double delta=4*t*(1-t)*fold*Math.min(1,(Math.abs(x)-3)/3.);
		return (int)Math.round(top+(bottom-top)*t+delta);
	}

	private void slope(int x,int z) {
		int here=contour(x,z);
		int y=Math.clamp(here-bed(x,z),-3,3);
		int grain=hash(x+city*47,z);
		double patch=noise(x-9*city,z,4)+.5*Quarry.relief(city,x+18,z);
		boolean stone=Math.abs(here-contour(x+1,z))>1 || Math.abs(here-contour(x,z+1))>1;
		boolean dry=city==1 || city==2;
		boolean dark=city==5 || city==0;
		Block core=dry ? Blocks.SANDSTONE : dark ? Blocks.TUFF : Blocks.MOSSY_COBBLESTONE;
		Block crust=dry ? Blocks.CUT_SANDSTONE : city==5 ? Blocks.DEEPSLATE_BRICKS : p.c.base;
		boolean wall=Math.abs(x)==4 || stone || patch<-.49;
		if (y<0) p.box(x,y+1,z,x,0,z,Blocks.AIR);
		p.box(x,Math.min(-1,y-2),z,x,y-1,z,core);
		if (wall) {
			p.put(x,y,z,Math.abs(x)==4 || patch<-.68 ? crust : core);
			if (Math.abs(x)==4 && z<29) p.put(x,y+1,z,dry ? Blocks.SANDSTONE_SLAB : Blocks.TUFF_SLAB);
			else if (grain%4==0 && !dry && !dark) p.put(x,y+1,z,Blocks.MOSS_CARPET);
			return;
		}
		p.put(x,y-1,z,dry ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT);
		p.put(x,y,z,dry ? Blocks.COARSE_DIRT : patch>.15 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
		if (patch>.26 && z<29) {
			Block shrub=city==6 ? Blocks.CHERRY_LEAVES : city==5 ? Blocks.SPRUCE_LEAVES :
					dry ? Blocks.OAK_LEAVES : patch>.52 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
			p.box(x,y+1,z,x,y+(patch>.73 && z<28 ? 2 : 1),z,shrub);
		} else if (grain%6<4) {
			p.put(x,y+1,z,grain%6==1 ? KingdomGardens.flower(city) : city==3 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
	}

	// All fixtures share the same absolute datum even when the ground falls
	// by several blocks over their span. Bury their feet below the cut.
	private void post(int x,int z,int high,Block block) {
		int dy=high-bed(x,z);
		p.box(x,Math.min(-2,dy),z,x,dy,z,block);
		p.box(x,dy+1,z,x,Math.max(4,dy+1),z,Blocks.AIR);
	}

	private void set(int x,int y,int z,Block block) {
		p.put(x,y-bed(x,z),z,block);
	}

	private void slag() {
		// Lamp jambs flank the iron drain. Short retaining spurs hold the waste
		// rock, with nodules of unprocessed ore showing at the top of the scree.
		for (int s:CrownLandmarks.SIDES) {
			int x=s*5;
			post(x,26,top+1,Blocks.POLISHED_BLACKSTONE_BRICKS);
			set(x,top+2,26,Blocks.CUT_COPPER.waxed().exposed());
			set(x,top+3,26,Blocks.SHROOMLIGHT);
			set(x,top+4,26,Blocks.POLISHED_BLACKSTONE_SLAB);
			for (int i=6;i<=10;i++) {
				int z=i<9 ? 26 : 25;
				int h=top-(i>7 ? 1 : 0);
				post(i*s,z,h,Blocks.TUFF_BRICKS);
				set(i*s,h+1,z,Blocks.POLISHED_TUFF_SLAB);
			}
		}
		for (int i=10;i<=19;i++) {
			int z=i<15 ? 26 : 25;
			post(i,z,top-(Math.abs(i-14)/2),i%3==0 ? Blocks.RAW_IRON_BLOCK : Blocks.SMOOTH_BASALT);
			if (i<17) post(i,z+1,top-2,Blocks.TUFF);
		}
	}

	private void dyeLine() {
		// Dips in the rope follow the weight of the drying pieces.
		for (int x=6;x<=16;x++) {
			int sag=Math.min(x-6,16-x)/2;
			if (x==6 || x==16) {
				post(x,26,top+4,Blocks.STRIPPED_ACACIA_WOOD);
				set(x,top+5,26,Blocks.LANTERN);
				continue;
			}
			p.across(x,top+4-bed(x,26),26,Blocks.DARK_OAK_FENCE);
			for (int y=1;y<=sag;y++) set(x,top+4-y,26,Blocks.IRON_CHAIN);
			Block cloth=x<10 ? Blocks.WOOL.yellow() : x<13 ? Blocks.WOOL.white() : p.cloth();
			if (x==10 || x==13) continue;
			for (int j=1;j<=2;j++) set(x,top+4-sag-j,26,cloth);
		}
		for (int x=-16;x<=-9;x++) {
			int y=top-1;
			post(x,26,y,Blocks.RED_SANDSTONE);
			set(x,y+1,26,x==-16 || x==-9 ? Blocks.CHISELED_RED_SANDSTONE : Blocks.POTTED_ORANGE_TULIP);
		}
	}

	private void delivery() {
		// The cart stops beside a low loading dock, before the exchange's scales.
		for (int x=-16;x<=-7;x++) for (int z=24;z<=27;z++) {
			post(x,z,top+1,z==27 ? Blocks.CUT_SANDSTONE : Blocks.SPRUCE_PLANKS);
			if (x<-12 && z<27) set(x,top+2, z,Blocks.HAY_BLOCK);
			if (x<-14 && z<26) set(x,top+3,z,Blocks.HAY_BLOCK);
		}
		for (int x:new int[]{-16,-12,-7}) {
			post(x,27,top+2,Blocks.STRIPPED_SPRUCE_WOOD);
			set(x,top+3,27,Blocks.LANTERN);
		}
		set(-10,top+2,24,Blocks.BARREL);
		set(-9,top+2,24,Blocks.BARREL);
		set(-10,top+3,24,Blocks.BARREL);
	}

	private void sluice() {
		// The covered millrace disappears into a grille before reaching the street.
		for (int x=-10;x<=-5;x++) {
			post(x,26,top,Blocks.MOSSY_STONE_BRICKS);
			set(x,top+1,26,Blocks.SPRUCE_SLAB);
			if (x==-10 || x==-5) {
				post(x,26,top+2,Blocks.DARK_OAK_WOOD);
				set(x,top+3,26,Blocks.LANTERN);
			} else {
				for (int y=top-3;y<top;y++) {
					p.across(x,y-bed(x,26),26,Blocks.IRON_BARS);
					set(x,y,25,Blocks.POLISHED_BLACKSTONE);
				}
				set(x,top-4,26,Blocks.MOSSY_COBBLESTONE);
			}
		}
	}

	private void wharf() {
		// Copper-banded dolphins mark the lower landing, mooring hawsers above.
		for (int s:CrownLandmarks.SIDES) for (int x=5;x<=18;x++) {
			boolean post=x==5 || x==12 || x==18;
			int y=bottom+1;
			if (post) {
				post(x*s,28,y,Blocks.DARK_OAK_WOOD);
				set(x*s,y+1,28,Blocks.CUT_COPPER.waxed().weathered());
				set(x*s,y+2,28,x==12 ? Blocks.LANTERN : Blocks.SPRUCE_SLAB);
			} else {
				p.across(x*s,y-bed(x*s,28),28,Blocks.SPRUCE_FENCE);
			}
		}
	}

	private void sundial() {
		// Two bronze survey marks flank the white transit line from the dome.
		for (int s:CrownLandmarks.SIDES) {
			int x=s*6;
			post(x,26,top+1,Blocks.POLISHED_DEEPSLATE);
			set(x,top+2,26,Blocks.CHISELED_TUFF);
			set(x,top+3,26,Blocks.SEA_LANTERN);
			set(x,top+4,26,Blocks.CUT_COPPER.waxed().exposed());
			set(x,top+5,26,Blocks.END_ROD);
			for (int i=7;i<=14;i++) {
				post(s*i,26,top-1,Blocks.DEEPSLATE_BRICKS);
				set(s*i,top,26,i%3==2 ? Blocks.CUT_COPPER.waxed().exposed() : Blocks.POLISHED_DEEPSLATE_SLAB);
			}
		}
	}

	private void lanternGarden() {
		// Stone garden lanterns descend from the moon gate on alternating banks.
		for (int x:new int[]{-16,-6,8,14}) {
			int z=x<0 ? 26 : 27;
			int y=contour(x,z);
			post(x,z,y,Blocks.MOSSY_COBBLESTONE);
			set(x,y+1,z,Blocks.POLISHED_TUFF);
			set(x,y+2,z,Blocks.OCHRE_FROGLIGHT);
			set(x,y+3,z,Blocks.DEEPSLATE_TILES);
			set(x,y+4,z,Blocks.DEEPSLATE_TILE_SLAB);
			for (int s:CrownLandmarks.SIDES) {
				p.stair(x+s,y+3-bed(x+s,z),z,Blocks.DEEPSLATE_TILE_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
			}
		}
	}
}
