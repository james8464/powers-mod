package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The fort grows out of the escarpment, the gardens out of river silt. Paths cross at grade.
 * Banks are set out individually so that stairs, buttresses and tree roots meet solid ground. */
final class PalaceGrounds {
	private PalaceGrounds() {}

	private record Bank(int x,int z,int rx,int rz,int rise) {}

	// Curved spurs flow from the high points into the garden wall. Adjacent footprints
	// are blended before a single column is laid, so short banks never shear taller ones.
	private static final Bank[][] SPURS = {
			{new Bank(-73,-54,12,22,10), new Bank(67,-63,18,15,8), new Bank(76,-27,9,23,4),
			 new Bank(69,55,15,20,6), new Bank(-66,39,18,14,3), new Bank(-62,-12,19,28,4),
			 new Bank(-51,-9,16,34,8), new Bank(68,3,17,21,7), new Bank(-74,62,11,14,7)},
			{new Bank(-73,31,12,12,4), new Bank(67,34,16,11,5), new Bank(-56,62,16,9,3),
			 new Bank(44,58,14,10,3), new Bank(63,-37,19,18,4), new Bank(-52,-66,25,12,5),
			 new Bank(-73,-7,11,31,9), new Bank(75,-23,10,28,8), new Bank(44,43,13,18,5)},
			{new Bank(-77,-54,8,24,8), new Bank(66,-63,19,15,12), new Bank(56,49,24,17,5),
			 new Bank(-60,33,24,11,4), new Bank(-29,-68,27,10,5), new Bank(-36,61,14,10,2),
			 new Bank(67,31,17,16,9), new Bank(73,58,12,16,7), new Bank(-78,43,8,20,7)},
			{new Bank(55,42,24,24,8), new Bank(62,-33,19,36,13), new Bank(-47,-53,35,24,16),
			 new Bank(-61,24,21,26,8), new Bank(-38,48,19,23,4), new Bank(34,-59,26,15,6),
			 new Bank(-75,13,10,42,11), new Bank(48,56,19,19,8), new Bank(-40,59,14,16,6)},
			{new Bank(-72,-13,13,32,8), new Bank(63,-44,20,32,5), new Bank(68,6,16,18,4),
			 new Bank(-72,43,10,22,4), new Bank(-66,25,16,30,11), new Bank(72,-15,12,31,8),
			 new Bank(71,47,14,25,9)},
			{new Bank(-73,17,11,25,11), new Bank(71,31,14,17,6), new Bank(-51,50,19,11,5),
			 new Bank(42,63,11,12,3), new Bank(-69,-34,16,42,11), new Bank(76,-23,9,38,8),
			 new Bank(-61,64,17,12,6)},
			{new Bank(-59,-56,21,21,7), new Bank(68,-43,16,15,6), new Bank(63,46,20,26,5),
			 new Bank(-68,35,17,24,8), new Bank(-36,55,13,12,2), new Bank(-60,10,21,32,8),
			 new Bank(75,39,10,34,9), new Bank(54,-53,19,24,8)}
	};

	static void lay(KingdomCanvas c) {
		if (!c.near(-85,-78,85,76)) return;
		Bank[] spurs=SPURS[c.index];
		boolean nearby=false;
		for(Bank b:spurs) {
			if (c.near(b.x-b.rx-5,b.z-b.rz-5,b.x+b.rx+5,b.z+b.rz+5)) {
				nearby=true;
				break;
			}
		}
		if (!nearby) return;
		int right=Math.min(c.minX+15,85), south=Math.min(c.minZ+15,76);
		for (int u=Math.max(c.minX,-85);u<=right;u++) for (int v=Math.max(c.minZ,-78);v<=south;v++) {
			if (interior(c.index,Math.abs(u),v) || opening(c.index,u,v)) continue;
			double warp=RealmLandscape.noise(u+c.index*23,v,13);
			double cut=RealmLandscape.noise(u,v+c.index*29,9);
			double x=u+4.1*warp,z=v+3.6*cut;
			double height=0;
			for (Bank b:spurs) {
				double a=(x-b.x)/b.rx,d=(z-b.z)/b.rz;
				double envelope=1-a*a-d*d;
				if (envelope<=0) continue;
				double q=b.rise*envelope*(.5+.5*envelope);
				// A shoulder forms where two separately modelled slopes meet.
				double mix=Math.max(0,1-Math.abs(height-q)/3);
				height=Math.max(height,q)+Math.min(height,q)*.13*mix*mix;
			}
			if (height<.25) continue;
			double ridge=RealmLandscape.noise(u+13*c.index,v,6);
			double wear=RealmLandscape.noise(u,v,3);
			// Fold a shelf into the upper flank, then taper into the city paths at the perimeter.
			double ledge=Math.max(0,Math.min(1,(height+3*warp-4)*.48));
			height=height*(1.04+.23*ridge+.11*wear)+ledge*(1.6+cut);
			int lip=Math.min(Math.min(85-Math.abs(u),78+v),76-v);
			int h=Math.min((int)Math.round(height),lip*2);
			if (h>0) strata(c,u,h,v,ridge,wear,warp);
		}
	}

	private static boolean opening(int city,int x,int z) {
		if (z>66 && Math.abs(x)<=47) return true;
		return switch (city) {
			case 0 -> x>=34 && x<=48 && z>=32 && z<=57;
			case 1 -> z>=22 && x>=-51 && x<=-20 || Math.abs(x)>=59 && Math.abs(x)<=70 && z>=58;
			case 2 -> x>=-68 && x<=-54 && z>=27 || Math.abs(x)>=19 && Math.abs(x)<=30 && z>=37;
			case 3 -> x>=-62 && x<=-52 && z>=50 || Math.abs(x)<=12;
			case 4 -> x<0 && z>=30 && x>=-53 && x<=-25;
			case 5 -> x>=45 && x<=61 && z>=49;
			default -> x>=39 && x<=65 && z>=44 || x>=-68 && x<=-54 && z>=31;
		};
	}

	private static void strata(KingdomCanvas c,int x,int h,int z,double ridge,double wear,double warp) {
		boolean cold=c.index==5;
		boolean limestone=c.index==1 || c.index==2;
		int seed=RealmLandscape.hash(x,z);
		boolean scarp=h>4 && warp-.6*ridge>.14 || ridge<-.32 || cold;
		int bed=Math.max(0,Math.min(h-1,(int)(h*.48+2*warp)));
		Block lower=limestone ? Blocks.TUFF_BRICKS : cold?Blocks.DEEPSLATE:Blocks.TUFF;
		Block middle=limestone ? Blocks.SANDSTONE : cold?Blocks.ANDESITE:Blocks.STONE;
		c.box(x,0,z,x,bed,z,lower);
		if (bed<h-1)c.box(x,bed+1,z,x,h-1,z,middle);
		if (h>=6) {
			int vein=Math.max(1,Math.min(h-2,4+(int)Math.round(2*ridge+warp)));
			c.put(x,vein,z,limestone?Blocks.SMOOTH_SANDSTONE:cold?Blocks.TUFF:Blocks.ANDESITE);
		}
		if (scarp) {
			c.put(x,h,z,limestone?(wear<-.2?Blocks.SANDSTONE:Blocks.SMOOTH_SANDSTONE):rock(cold,h,ridge,wear));
			if (wear>.21 && seed%2==0) c.put(x,h+1,z,cold?Blocks.SNOW:limestone?Blocks.SANDSTONE_SLAB:Blocks.COBBLESTONE_SLAB);
		} else {
			c.put(x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,wear>.15 || c.index==3?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (ridge>.25 && wear>.31 && seed%7!=0) {
				c.box(x,h+1,z,x,h+(seed%4==0?2:1),z,seed%13==3 ? Blocks.FLOWERING_AZALEA_LEAVES :
						c.index==6?Blocks.CHERRY_LEAVES:Blocks.OAK_LEAVES);
			} else if (seed%3==0) {
				c.put(x,h+1,z,seed%13==1?flower(c.index):seed%5==1?Blocks.FERN:Blocks.SHORT_GRASS);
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
