package com.powers.realm.worldgen;

import java.util.ArrayList;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.PineRing.WATER;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

final class PineCopse {
	private record Pine(PineCrown crown,int x,int z,int rise,int east,int south) {}
	private static final Pine[] TREES=groves();

	private static Pine[] groves() {
		var pines=new ArrayList<Pine>();
		// Triples give the root and the direction its heavier limbs face.
		// Two leaders on the spit break the view of the western backwater.
		plant(pines,PineCrown.GRAND,
				-22,36,2, -25,91,0, 33,87,1, 76,43,3, 44,-4,2, 14,-38,3,
				-45,-30,2, -67,9,1, -58,48,1, -61,74,0, -75,-39,2, 44,-68,1,
				-10,-45,1, 79,65,2);
		plant(pines,PineCrown.FORK,
				-30,46,3, -53,64,0, -40,82,2, -32,105,1, 19,91,3, 39,99,2,
				57,73,2, 88,35,1, 72,11,0, 52,7,3, 36,-27,2, 47,-49,1,
				2,-40,3, -33,-33,0, -66,-21,3, -65,37,1, -78,54,2, -90,-51,3,
				17,-64,2, -16,-58,0);
		plant(pines,PineCrown.SPIRE,
				-56,-17,2, -67,-32,1, -82,-19,0, -31,-46,1, -51,-40,3, -72,23,2,
				-73,39,0, -86,7,1, -78,64,2, -62,86,0, -45,94,1, -19,100,2,
				11,115,1, 46,86,3, 62,62,1, 88,25,0, 85,53,3, 68,-19,2,
				53,-26,1, 35,-8,2, 60,-61,0, 35,-76,2, 17,-84,3, 26,-45,1,
				-69,-63,1, 40,-88,1, -43,-53,2, 22,-32,1, 69,78,1, -96,-31,2,
				-81,29,3, 28,95,0, 58,-41,1, 51,89,2, -44,68,2);
		plant(pines,PineCrown.SKIRT,
				-62,0,1, -57,34,3, -73,49,1, -74,-10,0, -80,17,1, -59,-38,2,
				-24,-37,3, -10,-34,2, -30,83,1, 54,80,1, 68,49,0, 59,13,2,
				59,1,3, 29,-23,1, 48,-17,3, 38,-54,0, 34,-36,1, -72,61,1,
				18,-55,2, -39,96,0, -15,111,1, -43,-21,0, 40,78,2, -55,78,0,
				25,88,0);
		plant(pines,PineCrown.LEAN,
				-51,-7,2, -23,49,1, -58,1,2, -49,57,2, -46,72,3, -24,100,2,
				24,103,3, 48,73,3, 60,57,1, 68,24,1, 34,2,2, 53,-8,3,
				17,-46,0, 52,-64,1, -54,-26,1, -71,31,2, -83,42,1, -81,-33,2,
				-41,-42,2, 47,-79,1, 86,61,3, -64,67,3, -45,86,2, -65,21,2);
		plant(pines,PineCrown.FIR,
				-28,32,2, -22,29,3, -17,43,1, -33,43,0, -55,5,0, -62,18,0,
				-68,4,2, -64,30,2, -76,15,3, -54,-1,3, -53,46,1, -68,57,3,
				-54,58,2, -40,76,1, -27,80,0, -16,87,0, -19,95,1, -58,85,2,
				17,88,0, 19,98,0, 33,81,3, 40,93,2, 37,83,1, 61,69,3,
				52,71,0, 67,60,2, 72,53,1, 72,31,2, 74,16,1, 62,9,0,
				44,3,3, 36,-16,1, 43,-29,2, 51,-45,3, 18,-30,0, 9,-33,1,
				21,-41,1, -32,-24,3, -39,-25,1, -45,-37,2, -66,-10,2, -73,-25,0,
				-76,-18,2, -85,-26,2, -59,-25,1, -63,-44,1, 6,-54,0, 24,-70,1,
				42,-59,2, -60,42,1, -68,73,3, 79,28,2, 66,18,2, 61,24,3,
				62,-9,2, 34,-64,3);
		plant(pines,PineCrown.SNAG,
				-18,53,3, -31,38,2, -50,42,3, -51,10,1, -46,-15,2, -20,88,3,
				28,84,0, 57,64,2, 70,42,2, 58,17,3, 34,-13,0, 7,-39,1,
				-80,45,1, -43,79,1, -56,-31,0, 46,-58,2);
		return pines.toArray(Pine[]::new);
	}

	private static void plant(ArrayList<Pine> pines,PineCrown crown,int... roots) {
		for (int i=0;i<roots.length;i+=3) {
			int x=roots[i],z=roots[i+1],r=roots[i+2];
			int y=PineRing.ground(x,z);
			if (y<WATER || y>WATER+63 || PineRing.reserved(x,z)) continue;
			pines.add(new Pine(crown,x,z,y-WATER,r==0?1:r==2?-1:0,r==1?1:r==3?-1:0));
		}
	}

	private final KingdomCanvas c;
	// Two 64-block sections per column, starting at the lake surface.
	// Merge crowns before writing, so pine needles never erase a neighbour's trunk.
	private final long[] needles=new long[512],bark=new long[512];

	private PineCopse(KingdomCanvas c) {
		this.c=c;
	}

	static void paint(KingdomCanvas c) {
		var copse=new PineCopse(c);
		for (var t:TREES) {
			int r=t.crown.radius;
			if (c.near(t.x-r,t.z-r,t.x+r,t.z+r)) copse.trace(t);
		}
		for (int x=c.minX;x<=c.minX+15;x++) for (int z=c.minZ;z<=c.minZ+15;z++) {
			if (x*x+z*z>138*138 || PineRing.reserved(x,z)) continue;
			copse.column(x,z);
		}
		PineShore.paint(c);
	}

	private void trace(Pine p) {
		for (var spray:p.crown.sprays) {
			int a=p.x+spray.x()*p.east-spray.z()*p.south-c.minX;
			int b=p.z+spray.x()*p.south+spray.z()*p.east-c.minZ;
			if (((a|b)>>>4)!=0) continue;
			int k=a*16+b;
			int shift=p.rise;
			long w=spray.wood(),n=spray.leaf();
			bark[k]|=w<<shift;
			needles[k]|=n<<shift;
			// Extend buttress roots down to the lower side of a sloping bank.
			if ((w&2L)!=0) bark[k]|=-1L>>>(63-shift);
			if (shift>0) {
				bark[k+256]|=w>>>(64-shift);
				needles[k+256]|=n>>>(64-shift);
			}
		}
	}

	private void column(int x,int z) {
		int k=(x-c.minX)*16+z-c.minZ;
		long shadow=needles[k]|needles[k+256];
		int seed=hash(x+151,z-317);
		if ((shadow|bark[k]|bark[k+256])==0 && (seed%3!=0 || x*x+z*z>108*108)) return;
		int h=PineRing.ground(x,z);
		if (h<WATER && (bark[k]&1L)!=0) c.box(x,h+1,z,x,WATER,z,Blocks.SPRUCE_WOOD);
		if (h>=WATER+2 && h<=108 && x*x+z*z<121*121) litter(x,h,z,seed,Long.bitCount(shadow));
		for (int section=0;section<2;section++,k+=256) {
			int bottom=WATER+64*section,skip=Math.max(0,h+1-bottom);
			if (skip>=64) continue;
			long mask=(needles[k]|bark[k])&(-1L<<skip);
			while (mask!=0) {
				int y=Long.numberOfTrailingZeros(mask);
				boolean trunk=(bark[k]&(1L<<y))!=0;
				c.put(x,bottom+y,z,trunk?Blocks.SPRUCE_WOOD:Blocks.SPRUCE_LEAVES);
				mask&=mask-1;
			}
		}
	}

	private void litter(int x,int y,int z,int seed,int shade) {
		if (shade==0 && seed%7>2) return;
		// Stop below the broken stone beds. Dark needles collect under
		// overlapping crowns, ferns along the lighter margins.
		if (y>97 && y>108+(noise(x-31,z,7)+.34*noise(x+9,z,3))*13) return;
		double soil=noise(x-17,z+14,6)+.38*noise(x+6,z-21,3);
		boolean dark=shade>5 || shade>1 && soil<.28;
		if (dark || soil<-.54) {
			c.put(x,y,z,soil>.64?Blocks.COARSE_DIRT:Blocks.PODZOL);
			if (seed%43==4) c.put(x,y+1,z,Blocks.BROWN_MUSHROOM);
			else if (seed%9==1) c.put(x,y+1,z,Blocks.FERN);
			else if (seed%8==0) c.put(x,y+1,z,Blocks.LEAF_LITTER);
		} else if (soil>.46) {
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			if (seed%4==0) c.put(x,y+1,z,Blocks.MOSS_CARPET);
			else if (seed%3==1) c.put(x,y+1,z,Blocks.FERN);
		} else if (seed%5==1) c.put(x,y+1,z,Blocks.SHORT_GRASS);
	}
}
