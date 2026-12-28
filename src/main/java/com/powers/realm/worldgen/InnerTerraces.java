package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Street elevations relative to the palace floor. Distances are city-local, before
 * any quarter rotation. Each profile lists central, east/west, north/south and corner heights. */
public final class InnerTerraces {
	private InnerTerraces() {}

	// South-east, south-west, north-east and north-west. Allow flood basins and
	// raised citadel districts in one town without mirroring the contours.
	// The fourteen-block saddle has two flights of at most six risers and
	// a level centre. Keep neighbouring floors within twelve blocks.
	private static final int[][][] SHELVES={
			{{12,5,3,-3},{-7,3,-4,2},{10,-2,5,4},{6,-5,0,-4}},
			{{7,-3,4,-2},{11,3,-1,5},{-8,-5,4,2},{10,5,2,-4}},
			{{10,0,5,-2},{5,-4,4,-3},{11,3,5,1},{-6,5,-4,3}},
			{{11,5,-1,4},{-8,-5,1,-4},{12,2,5,-2},{9,4,-3,3}},
			{{-9,-5,2,-4},{-11,-3,-5,1},{6,5,-3,-2},{-7,4,-4,5}},
			{{-10,2,-5,-2},{10,5,-1,4},{-8,-4,4,-1},{12,0,4,-5}},
			{{10,5,-2,4},{-9,-4,3,-5},{8,-4,5,2},{12,4,0,5}}
	};

	public static int height(int colour,int x,int z) {
		int a=Math.abs(x), b=Math.abs(z), d=Math.min(a,b), r=Math.max(a,b);
		if (d<=24 || r<=86 || r>=217) return 0;
		int[] h=SHELVES[colour][(x<0 ? 1 : 0)+(z<0 ? 2 : 0)];
		// Each jittered district extends 23 blocks from its anchor. Blend only
		// across the fourteen free cells between the two rows of foundations.
		int u=Math.clamp(a-148,0,14), v=Math.clamp(b-148,0,14);
		int south=h[0]*(14-u)+h[1]*u;
		int north=h[2]*(14-u)+h[3]*u;
		int grade=Math.floorDiv(south*(14-v)+north*v+98,196);
		int first=Integer.signum(h[0]);
		int climb=Math.max(0,d-86);
		int edge=217-r;
		return Math.clamp(Math.clamp(grade,first-climb,first+climb),-edge,edge);
	}

	// The stone path turns with the relief. Keep the through route at least
	// three blocks wide, opening into landings at junctions and occupied houses.
	static void lane(KingdomLot q,int radius,int side,int sign) {
		if (!q.near(sign*14,radius-5,sign*214,radius+5)) return;
		int city=q.c.index;
		int dx=side==0 ? 1 : side==2 ? -1 : 0;
		int dz=side==1 ? 1 : side==3 ? -1 : 0;
		Block stair=StreetCut.tread(city);
		for (int d=14;d<=214;d++) {
			int u=sign*d;
			if (!q.near(u,radius-5,u,radius+5)) continue;
			int x=u*dx-radius*dz,z=u*dz+radius*dx;
			int junction=Math.min(Math.abs(d-91),Math.abs(d-155));
			int door=Math.min(Math.abs(d-28),Math.abs(d-43));
			door=Math.min(door,Math.min(Math.abs(d-67),Math.abs(d-112)));
			door=Math.min(door,Math.min(Math.abs(d-133),Math.min(Math.abs(d-173),Math.abs(d-199))));
			double ridge=Quarry.relief(city,x,z);
			double drift=3.6*ridge+1.35*noise(x+city*37,z+93,9);
			double ease=Math.min(1,Math.min(door/6.0,Math.max(0,junction-3)/6.0));
			double bend=Math.clamp(drift,-1.6,1.6)*ease;
			int spur=Math.min(Math.abs(d-48),Math.min(Math.abs(d-123),Math.abs(d-187)));
			bend*=Math.clamp((spur-5)/6.,0,1);
			double width=1.68+.86*(1-ease)+.29*noise(x-3,z+51,5);
			if (d<25) {
				bend*=Math.max(0,d-19)/6.0;
				width=1.55;
			}
			for (int i=-5;i<=5;i++) {
				int v=radius+i;
				if (v<=86 || !q.near(u,v,u,v)) continue;
				int wx=x-i*dz,wz=z+i*dx;
				double course=noise(wx+79,wz-57,4);
				double edge=Math.abs(i-bend)-Math.max(1.52,width+.25*course);
				if (edge>0 && Math.abs(i)>1) continue;
				int h=StreetCut.level(city,wx,wz);
				boolean landing=door<=1 && Math.abs(i)<=1;
				if (!landing && h>StreetCut.level(city,wx-dx,wz-dz)) q.stair(u,0,v,stair,Direction.EAST);
				else if (!landing && h>StreetCut.level(city,wx+dx,wz+dz)) q.stair(u,0,v,stair,Direction.WEST);
				else q.put(u,0,v,paving(city,course,edge,ridge));
			}
		}
	}

	private static Block paving(int city,double course,double edge,double ridge) {
		boolean worn=edge>-.48 && course<.2;
		if (worn) return city==4 ? Blocks.DARK_OAK_PLANKS : city==1 || city==2
				? Blocks.PACKED_MUD : city==3 ? Blocks.ROOTED_DIRT : Blocks.GRAVEL;
		return switch (city) {
			case 0 -> course<-.3 ? Blocks.STONE_BRICKS : Blocks.ANDESITE;
			case 1 -> course<-.25 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE;
			case 2 -> course>.3 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE;
			case 3 -> ridge<-.25 ? Blocks.SPRUCE_PLANKS : course<-.22 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
			case 4 -> course<-.47 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS;
			case 5 -> course>.38 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF;
			default -> course<-.24 ? Blocks.ANDESITE : Blocks.STONE;
		};
	}

	// Clearance is measured across chunk edges. Leave the first cell as a level
	// apron, then feather the imported ridges into the floors of the lanes.
	static void verge(KingdomCanvas c,int x,int z,int h,int seed,Block turf,int clearance) {
		int a=Math.abs(x),b=Math.abs(z),city=c.index;
		int d=Math.min(a,b),r=Math.max(a,b);
		if (StreetBanks.shape(c,x,z,h,seed,clearance)) return;
		int reach=Math.min(clearance-1,Math.min(d-24,Math.min(r-86,217-r)));
		if (reach<=0) return;

		// Sample a small cross over the WorldEdit survey. This keeps narrow gullies,
		// but softens one-block jumps from rotating the survey across the town.
		double centre=Quarry.relief(city,x,z);
		double west=Quarry.relief(city,x-1,z),east=Quarry.relief(city,x+1,z);
		double north=Quarry.relief(city,x,z-1),south=Quarry.relief(city,x,z+1);
		double ridge=(4*centre+west+east+north+south)/8;
		double fold=noise(x+city*47,z-39,11);
		double seam=noise(x+29,z+city*31,5);
		double form=ridge+.23*fold+.08*seam+.09;
		double lift=form<0 ? .88 : 1.62;
		int delta=(int)Math.round(reach*Math.clamp(form*lift,-.83,1.32));
		int y=h+delta;

		// A hollow must remove the old grass layer as well as the soil. The rock
		// underneath follows the neighbouring cliff faces.
		if (delta<0) c.box(x,y+1,z,x,h,z,Blocks.AIR);
		double grain=fold*.58+seam*.42;
		double shear=Math.abs(east-west)+Math.abs(south-north);
		boolean ledge=reach>=2 && (delta>=3 && grain<.14 || shear>.34 && grain<-.16 ||
				Math.abs(delta)>=2 && grain<-.46);
		Block crust=rock(city,false),stone=rock(city,true);
		int foot=Math.min(h+1,y-2);
		if (foot<y-2) c.box(x,foot,z,x,y-3,z,stone);
		if (ledge) {
			c.put(x,y-2,z,stone);
			c.put(x,y-1,z,grain<-.21 ? stone : crust);
			c.put(x,y,z,crust);
			if (seam>.14 && city!=1 && city!=2) c.put(x,y+1,z,Blocks.MOSS_CARPET);
			return;
		}

		boolean dry=city==1 || city==2;
		boolean hollow=delta<0 || ridge<-.25;
		boolean moss=!dry && (city==3 || city==6 || hollow && city!=4 || grain>.38);
		Block top=moss ? Blocks.MOSS_BLOCK : dry && grain<-.18 ? Blocks.COARSE_DIRT :
				city==4 && hollow ? Blocks.CLAY : delta==0 ? turf : Blocks.GRASS_BLOCK;
		c.put(x,y-2,z,delta>2 ? crust : Blocks.DIRT);
		c.put(x,y-1,z,top==Blocks.SAND || top==Blocks.CLAY ? Blocks.SANDSTONE : Blocks.DIRT);
		c.put(x,y,z,top);
		if (top!=Blocks.MOSS_BLOCK && top!=Blocks.GRASS_BLOCK && top!=Blocks.DIRT
				&& top!=Blocks.ROOTED_DIRT && top!=Blocks.COARSE_DIRT) return;

		// Leaves form long low thickets rather than isolated cubes on every slope.
		double thicket=noise(x+city*17,z-71,6)+.42*seam-.28*ridge;
		if (reach>1 && thicket>(dry ? .72 : .46)) {
			Block leaves=city==5 ? Blocks.SPRUCE_LEAVES : city==6 ? Blocks.CHERRY_LEAVES :
					(city==3 || city==6) && seam>.35 ? Blocks.FLOWERING_AZALEA_LEAVES :
					dry ? Blocks.OAK_LEAVES : Blocks.AZALEA_LEAVES;
			int height=thicket>.96 && reach>=4 ? 3 : thicket>.72 ? 2 : 1;
			c.box(x,y+1,z,x,y+height,z,leaves);
		} else if (thicket>.06 && thicket<.46 && seed%7<4) {
			Block bloom=grain>.24 && thicket>.26 ? KingdomGardens.flower(city) :
					hollow || city==5 ? Blocks.FERN : Blocks.SHORT_GRASS;
			c.put(x,y+1,z,bloom);
		} else if (moss && seam<-.36) c.put(x,y+1,z,Blocks.MOSS_CARPET);
	}

	private static Block rock(int city,boolean deep) {
		return switch (city) {
			case 0 -> deep ? Blocks.TUFF : Blocks.ANDESITE;
			case 1 -> deep ? Blocks.TERRACOTTA : Blocks.RED_SANDSTONE;
			case 2 -> deep ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE;
			case 3,6 -> deep ? Blocks.TUFF : Blocks.MOSSY_COBBLESTONE;
			case 4 -> deep ? Blocks.STONE : Blocks.ANDESITE;
			default -> deep ? Blocks.DEEPSLATE : Blocks.TUFF;
		};
	}
}
