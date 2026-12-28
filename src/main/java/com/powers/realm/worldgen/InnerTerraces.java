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
	private static final int[][][] SHELVES={
			{{12,5,3,-3},{-7,3,-4,2},{10,-2,5,4},{6,-5,0,-4}},
			{{7,-3,4,-2},{11,3,-1,5},{-8,-5,4,2},{10,5,2,-4}},
			{{10,0,5,-2},{5,-4,4,-3},{11,3,5,1},{-6,5,-4,3}},
			{{11,5,-1,4},{-8,-5,1,-4},{12,2,5,-2},{9,4,-4,3}},
			{{-9,-5,2,-4},{-11,-3,-5,1},{6,5,-3,-2},{-7,4,-4,5}},
			{{-10,3,-5,-2},{10,5,-1,4},{-8,-4,5,-1},{12,-2,4,-5}},
			{{10,5,-3,4},{-9,-4,3,-5},{8,-4,5,2},{12,4,-1,5}}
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

	private static int road(int a) {
		return Math.min(Math.abs(a-91),Math.abs(a-155));
	}

	// Fit stairs on the shoulders of the ring roads. The central row remains
	// full paving for the residents. Each riser belongs to the higher cell.
	static void walks(KingdomCanvas c) {
		Block stair=switch (c.index) {
			case 1,2 -> Blocks.SMOOTH_SANDSTONE_STAIRS;
			case 3,4 -> Blocks.SPRUCE_STAIRS;
			case 5 -> Blocks.TUFF_BRICK_STAIRS;
			default -> Blocks.STONE_BRICK_STAIRS;
		};
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.abs(x),b=Math.abs(z),r=Math.max(a,b);
			if (Math.min(a,b)<=86 || r>=213) continue;
			int lane=Math.min(road(a),road(b));
			if (lane<1 || lane>2) continue;
			int here=height(c.index,x,z);
			if (height(c.index,x-1,z)<here) c.stair(x,0,z,stair,Direction.EAST);
			else if (height(c.index,x+1,z)<here) c.stair(x,0,z,stair,Direction.WEST);
			else if (height(c.index,x,z-1)<here) c.stair(x,0,z,stair,Direction.SOUTH);
			else if (height(c.index,x,z+1)<here) c.stair(x,0,z,stair,Direction.NORTH);
		}
	}

	// Sculpt only unclaimed cells, outside the two through streets. A low strip
	// beside the paving lets the planted earth meet the steps cleanly.
	static void verge(KingdomCanvas c,int x,int z,int h,int seed,Block turf) {
		int a=Math.abs(x),b=Math.abs(z),city=c.index;
		int margin=Math.min(road(a),road(b));
		if (margin<=3 || Math.min(a,b)<=25) return;
		double bank=noise(x+city*53,z,12)+.47*noise(x,z-city*19,5);
		double detail=noise(x+41,z-23,4);
		int crest=Math.min(5,Math.min(margin-3,Math.max(0,(int)Math.round(4.2*bank+detail))));
		boolean rock=crest>=3 && detail<.18 || bank>.5 && detail<-.35;
		if (crest>0) {
			Block outcrop=switch (city) {
				case 1,2 -> Blocks.SANDSTONE;
				case 3,6 -> Blocks.MOSSY_COBBLESTONE;
				case 4 -> Blocks.PRISMARINE;
				case 5 -> Blocks.TUFF;
				default -> Blocks.ANDESITE;
			};
			if (crest>1) c.box(x,h+1,z,x,h+crest-1,z,rock ? outcrop : Blocks.DIRT);
			turf=rock ? outcrop : city==3 || h<0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
			h+=crest;
			c.put(x,h,z,turf);
		}
		if (rock) {
			if (seed%5<=1) c.put(x,h+1,z,Blocks.MOSS_CARPET);
			return;
		}
		if (turf!=Blocks.GRASS_BLOCK && turf!=Blocks.MOSS_BLOCK && turf!=Blocks.DIRT && turf!=Blocks.ROOTED_DIRT) return;
		if (bank+detail*.4>.52 && seed%5!=2) {
			Block leaves=city==5 ? Blocks.SPRUCE_LEAVES : city==6 ? Blocks.CHERRY_LEAVES :
					seed%7==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
			c.box(x,h+1,z,x,h+(bank>.8 && seed%3!=1 ? 2 : 1),z,leaves);
		} else if (bank>-.45 && seed%9<3+detail*2) {
			c.put(x,h+1,z,seed%8==0 ? KingdomGardens.flower(city) : detail<.15 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
	}
}
