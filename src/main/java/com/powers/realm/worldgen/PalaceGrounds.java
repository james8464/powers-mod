package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The fort grows out of the escarpment, the gardens out of river silt. Paths cross at grade.
 * Banks are set out individually so that stairs, buttresses and tree roots meet solid ground. */
final class PalaceGrounds {
	private PalaceGrounds() {}

	static void lay(KingdomCanvas c) {
		if (!c.near(-85,-78,85,76)) return;
		switch (c.index) {
			case 0 -> {
				bank(c,-73,-54,12,22,10);
				bank(c,67,-63,18,15,8);
				bank(c,76,-27,9,23,4);
				bank(c,69,55,15,20,6);
				bank(c,-66,39,18,14,3);
				bank(c,-62,-12,19,28,4);
			}
			case 1 -> {
				bank(c,-73,31,12,12,4);
				bank(c,67,34,16,11,5);
				bank(c,-56,62,16,9,3);
				bank(c,44,58,14,10,3);
				bank(c,63,-37,19,18,4);
				bank(c,-52,-66,25,12,5);
			}
			case 2 -> {
				bank(c,-77,-54,8,24,8);
				bank(c,66,-63,19,15,12);
				bank(c,56,49,24,17,5);
				bank(c,-60,33,24,11,4);
				bank(c,-29,-68,27,10,5);
				bank(c,-36,61,14,10,2);
			}
			case 3 -> {
				bank(c,55,42,24,24,8);
				bank(c,62,-33,19,36,13);
				bank(c,-47,-53,35,24,16);
				bank(c,-61,24,21,26,8);
				bank(c,-38,48,19,23,4);
				bank(c,34,-59,26,15,6);
			}
			case 4 -> {
				bank(c,-72,-13,13,32,8);
				bank(c,63,-44,20,32,5);
				bank(c,68,6,16,18,4);
				bank(c,-72,43,10,22,4);
			}
			case 5 -> {
				bank(c,-73,17,11,25,11);
				bank(c,71,31,14,17,6);
				bank(c,-51,50,19,11,5);
				bank(c,42,63,11,12,3);
			}
			case 6 -> {
				bank(c,-59,-56,21,21,7);
				bank(c,68,-43,16,15,6);
				bank(c,63,46,20,26,5);
				bank(c,-68,35,17,24,8);
				bank(c,-36,55,13,12,2);
			}
		}
	}

	private static void bank(KingdomCanvas c,int x,int z,int rx,int rz,int height) {
		if (!c.near(x-rx,z-rz,x+rx,z+rz)) return;
		int endX=Math.min(Math.min(c.minX+15,x+rx),85);
		int endZ=Math.min(Math.min(c.minZ+15,z+rz),76);
		boolean cold=c.index==5;
		for (int u=Math.max(c.minX,x-rx);u<=endX;u++) {
			for (int v=Math.max(Math.max(c.minZ,z-rz),-78);v<=endZ;v++) {
				double a=(u-x)/(double)rx,b=(v-z)/(double)rz;
				double t=1-a*a-b*b;
				if (t<0 || interior(c.index,Math.abs(u),v)) continue;
				double ridge=RealmLandscape.noise(u+13*c.index,v,6);
				double wear=RealmLandscape.noise(u,v,3);
				int seed=RealmLandscape.hash(u,v);
				int h=(int)Math.round(height*t*(.8+ridge*.5+wear*.19));
				boolean stone=ridge<-.16 || cold || h>=6 && wear<.1;
				Block cap=stone ? rock(cold,h,ridge,wear) : ridge>.38 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
				if (h>0) c.box(u,0,v,u,h-1,v,stone ? Blocks.ANDESITE : Blocks.DIRT);
				c.put(u,h,v,cap);
				if (!stone && seed%3==0) {
					c.put(u,h+1,v,seed%13==1 ? flower(c.index) : seed%5==1 ? Blocks.FERN : Blocks.SHORT_GRASS);
				} else if (stone && h>1 && wear>.21 && seed%2==0) {
					c.put(u,h+1,v,cold ? Blocks.SNOW : Blocks.COBBLESTONE_SLAB);
				} else if (!cold && ridge>.25 && wear>.31 && seed%7!=0) {
					c.box(u,h+1,v,u,h+(seed%4==0 ? 2 : 1),v,seed%13==3 ?
							Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
				}
			}
		}
	}

	// Keep the underlying earth out of tower interiors, landings and their south doors.
	private static boolean interior(int city,int x,int z) {
		return switch (city) {
			case 0 -> x<48 || Math.abs(x-62)<=12 && (Math.abs(z-50)<=12 || Math.abs(z+55)<=12
					|| Math.abs(x-62)<=6 && (z>=50 || z>=-55 && z<=-34));
			case 1 -> x<=60 && z<25 || Math.abs(x-65)<=12 && z>=38 && z<=62 || Math.abs(x-65)<=6 && z>=62;
			case 2 -> x<=34 && z<=26 && z>=-60 || x>=45 && z>=-52 && z<=22
					|| Math.abs(x-61)<=12 && z<=-50 || Math.abs(x-35)<=12 && z>=12 && z<=38;
			case 3 -> x*x+(z+17)*(z+17)<32*32;
			case 4 -> x<55 || Math.abs(x-46)<=12 && z>=-1 && z<=25;
			case 5 -> z<=14 && x<=65 || Math.abs(x-56)<=11 && z<=36;
			default -> x<36 || z>=-34 && z<=12;
		};
	}

	private static Block rock(boolean cold,int h,double ridge,double wear) {
		if (cold && h>=4 && ridge>.07) return Blocks.SNOW_BLOCK;
		if (!cold && h<=2 && wear>.05) return Blocks.MOSSY_COBBLESTONE;
		return wear<-.31 ? Blocks.TUFF : wear>.19 ? Blocks.COBBLESTONE :
				ridge<-.37 ? Blocks.ANDESITE : Blocks.STONE;
	}

	private static Block flower(int index) {
		return switch (index) {
			case 0 -> Blocks.POPPY;
			case 1 -> Blocks.ORANGE_TULIP;
			case 2 -> Blocks.DANDELION;
			case 3 -> Blocks.LILY_OF_THE_VALLEY;
			case 4 -> Blocks.CORNFLOWER;
			default -> Blocks.ALLIUM;
		};
	}
}
