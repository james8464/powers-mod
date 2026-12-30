package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.StillwaterHollow.WATER;
import static com.powers.realm.worldgen.StillwaterHollow.ground;

/** Old coppice, the sunny bank and the lightning oak. Local X/Z, absolute Y. */
final class StillwaterWood {
	static final int OAK_X=-113;
	private final KingdomCanvas c;
	// A column spans the waterline through Y135. Merging all the trees here
	// keeps crossing branches intact even where two crowns interleave.
	private final long[] bark=new long[256],leaves=new long[256];

	private StillwaterWood(KingdomCanvas c) {
		this.c=c;
	}

	static void paint(KingdomCanvas c,int[] heights) {
		int dx=Math.clamp(0,c.minX,c.minX+15),dz=Math.clamp(0,c.minZ,c.minZ+15);
		int farX=Math.max(-c.minX,c.minX+15),farZ=Math.max(-c.minZ,c.minZ+15);
		if (dx*dx+dz*dz>255*255 || farX*farX+farZ*farZ<85*85) return;
		var wood=new StillwaterWood(c);
		wood.banks();
		// Ordinary crowns reach nine blocks beyond their roots.
		for (int a=Math.floorDiv(c.minX-9,8);a<=Math.floorDiv(c.minX+24,8);a++)
			for (int b=Math.floorDiv(c.minZ-9,8);b<=Math.floorDiv(c.minZ+24,8);b++)
				wood.coppice(a,b);
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++)
			wood.column(x,z,heights[19+18*(z-c.minZ)+x-c.minX]);
	}

	private void banks() {
		tree(OAK_X,75,0,0,StillwaterOak.STORY);
		// Two unequal fingers of wood reach into the sunny clearing.
		if (c.near(-9,109,19,135)) {
			tree(4,ground(4,118),118,3,StillwaterOak.WIND);
			tree(1,ground(1,124),124,0,StillwaterOak.SPLIT);
			tree(10,ground(10,126),126,1,StillwaterOak.STOOL);
		}
		if (c.near(88,68,128,100)) {
			tree(97,ground(97,91),91,2,StillwaterOak.WIND);
			tree(103,ground(103,84),84,1,StillwaterOak.SHELF);
			tree(108,ground(108,80),80,1,StillwaterOak.SAPLING);
			tree(112,ground(112,77),77,3,StillwaterOak.CROOK);
			tree(119,ground(119,83),83,0,StillwaterOak.SPLIT);
		}
	}

	private void coppice(int a,int b) {
		int seed=hash(a+439,b-126);
		int x=a*8+1+seed%6,z=b*8+1+(seed/11)%6;
		int r=x*x+z*z;
		if (r<90*90 || r>243*243 || (x-OAK_X)*(x-OAK_X)+z*z<35*35) return;
		if (x>=-7 && x<=16 && z>=110 && z<=130 || x>=91 && x<=123 && z>=72 && z<=96) return;
		if (x>-8 && x<137 && z>59 && z<193
				&& Math.hypot(x-63,(z-125)*1.25)<65+7*noise(x,z,17)) return;
		if (!c.near(x-9,z-9,x+9,z+9)) return;
		int h=ground(x,z);
		if (h<WATER || h>125) return;
		// At the shore the woods break into sheltered coves. Higher up,
		// close the canopy until bare rock and wind cut the treeline.
		double shelter=noise(x-69,z+7,24)+.37*noise(x,z+123,9);
		double density=h<80 ? .28+.084*(h-WATER)+.64*shelter
				: 1.04+.27*shelter-.029*Math.max(0,h-105);
		if ((seed>>>10)%100>=density*100 || h>81 && steep(x,h,z)) return;
		int kind=(seed>>>18)%12;
		var oak=h>118 ? (kind<4 ? StillwaterOak.SAPLING : StillwaterOak.STOOL)
				: kind<4 ? StillwaterOak.SHELF : kind<7 ? StillwaterOak.SPLIT
				: kind<9 ? StillwaterOak.CROOK : kind==9 ? StillwaterOak.WIND
				: kind==10 ? StillwaterOak.STOOL : StillwaterOak.SAPLING;
		int turn=(seed>>>7)&3;
		if (oak==StillwaterOak.WIND || h<=73)
			turn=Math.abs(x)>Math.abs(z) ? (x<0 ? 0:2) : (z<0 ? 1:3);
		tree(x,h,z,turn,oak);
	}

	private static boolean steep(int x,int h,int z) {
		return h-ground(x-2,z)>4 || h-ground(x+2,z)>4 || h-ground(x,z-2)>4 || h-ground(x,z+2)>4;
	}

	private void tree(int x,int h,int z,int turn,StillwaterOak oak) {
		int r=oak.radius;
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		int east=turn==0?1:turn==2?-1:0, south=turn==1?1:turn==3?-1:0;
		int shift=h-WATER;
		for (var col:oak.columns) {
			int i=x+col.x()*east-col.z()*south-c.minX;
			int j=z+col.x()*south+col.z()*east-c.minZ;
			if (((i|j)>>>4)!=0) continue;
			int k=i*16+j;
			bark[k]|=col.timber()<<shift;
			leaves[k]|=col.leaves()<<shift;
			// A buttress runs down into the soil on the downhill side.
			if ((col.timber()&2)!=0) bark[k]|=(2L<<shift)-1;
		}
	}

	private void column(int x,int z,int h) {
		if (x*x+z*z>255*255 || StillwaterHollow.reserved(x,z)) return;
		int k=(x-c.minX)*16+z-c.minZ;
		long wood=bark[k],leaf=leaves[k]&~wood;
		int seed=hash(x+2047,z-119);
		if ((wood|leaf)==0 && (h<WATER || h>102)) return;
		if (h>=WATER+63) return;
		if ((wood&1)!=0 && h<WATER-1) c.box(x,h+1,z,x,WATER-1,z,Blocks.OAK_WOOD);
		long visible=(wood|leaf)&(-1L<<Math.max(0,h+1-WATER));
		if (StillwaterHollow.grass(x,z,h) && (visible&(1L<<(h+1-WATER)))==0)
			groundCover(x,h,z,seed,Long.bitCount(leaf&visible));
		while (visible!=0) {
			int offset=Long.numberOfTrailingZeros(visible);
			int y=offset+WATER;
			Block material=(wood&(1L<<offset))==0 ? Blocks.OAK_LEAVES
					: scar(x,y,z) ? Blocks.STRIPPED_OAK_WOOD : Blocks.OAK_WOOD;
			c.put(x,y,z,material);
			visible&=visible-1;
		}
	}

	private static boolean scar(int x,int y,int z) {
		return x==OAK_X-1 && z==-1 && y>=77 && y<=80
				|| x==OAK_X && z==-1 && y>=80 && y<=82
				|| x==OAK_X && z==0 && y==83;
	}

	private void groundCover(int x,int h,int z,int seed,int shade) {
		int d=x-OAK_X,roll=seed%100;
		boolean point=d*d+z*z<26*26;
		if (point) {
			if (z>=0 && z<=1) return;
			if (yellow(d,z)) {
				c.put(x,h+1,z,Blocks.DANDELION);
				return;
			}
		}
		if (roll>=65) return;
		double patch=noise(x-28,z+57,7)+.5*noise(x,z-191,15);
		Block plant;
		if (shade>=3) {
			if (roll>=25+12*patch) return;
			plant=roll<9 ? Blocks.LEAF_LITTER : patch<-.12 ? Blocks.MOSS_CARPET
					: h<82 && roll%5==0 ? Blocks.BUSH : Blocks.FERN;
		} else {
			if (roll>=Math.min(65,31+24*patch-(h-WATER)*.45)) return;
			boolean meadow=x>=12 && x<=119 && z>=82 && z<=167;
			if (point) plant=roll<5 ? Blocks.FERN : Blocks.SHORT_GRASS;
			else if (meadow && patch>.31 && roll<7+5*patch) plant=Blocks.POPPY;
			else if (roll<4 && patch<-.21) plant=Blocks.AZURE_BLUET;
			else if (meadow && roll<5 && patch>.06 && patch<.28) plant=Blocks.WHITE_TULIP;
			else if (!meadow && roll<6 && patch>.52) plant=Blocks.CORNFLOWER;
			else plant=Blocks.SHORT_GRASS;
		}
		c.put(x,h+1,z,plant);
	}

	// Flowers follow the open side of the old trunk, on both sides of the seat.
	private static boolean yellow(int d,int z) {
		return switch (z) {
			case -5 -> d==10;
			case -4 -> d==9 || d==12;
			case -3 -> d==11;
			case -2 -> d==8;
			case 3 -> d==4;
			case 4 -> d==5 || d==6;
			case 5 -> d==5;
			case 6 -> d==6;
			case 7 -> d==3 || d==9;
			case 8 -> d==2 || d==4 || d==8;
			default -> false;
		};
	}
}
