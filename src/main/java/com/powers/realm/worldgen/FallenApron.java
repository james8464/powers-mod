package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The remains of four different spans. The paired margins trace the split
 * between the old courses, from a sound footing out to the last joist. */
final class FallenApron {
	private FallenApron() {}

	private static final Block SPAR=Blocks.DARK_OAK_WOOD;
	private static final Block CUT=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block SHOE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block ASH=Blocks.COBBLED_DEEPSLATE;

	private record Span(int x,int z,int turn,int[] near,int[] far) {}
	private static final Span[] SPANS={
			new Span(-3,-71,0,
					new int[]{-13,-13,-13,-11,-11,-10,-9,-8,-6,-7,-7,-6,-5,-5,-4,-4,-3,-2,-2,-2,-1,-1,0,0},
					new int[]{ 12, 12, 11, 10, 10,  8, 9, 8, 8, 6, 5, 5, 5, 4, 4, 3, 3, 3, 2, 1, 1, 1,1,0}),
			new Span(-72,-4,3,
					new int[]{-12,-12,-10,-10,-9,-9,-9,-8,-7,-7,-7,-6,-5,-4,-4,-3,-3,-3,-3,-2,-2,-2},
					new int[]{ 13, 13, 13, 12,12,10, 9, 7, 8, 7, 5, 5, 4, 4, 2, 1, 1, 0,-1,-1,-1,-2}),
			new Span(43,59,2,
					new int[]{-10,-10,-10,-9,-8,-7,-7,-5,-4,-3,-3,-2,0,1,1,2,3,4, 4, 6, 7, 8, 8, 9,10,10},
					new int[]{  4,  4,  5, 5, 7, 8, 8, 8, 8, 9,10,10,9,9,9,8,8,9,10,11,11,12,12,11,11,10}),
			new Span(42,-57,0,
					new int[]{-1,-2,-2,-3,-4,-4,-4,-3,-3,-4,-5,-5,-6,-6,-6,-6,-6,-5,-5,-5,-5},
					new int[]{10,10, 9, 8, 6, 5, 5, 5, 4, 3, 3, 3, 2, 1, 0, 0,-2,-2,-3,-4,-5})
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-75,-75,75,75)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int square=x*x+z*z;
			if (square<70*70 || square>75*75 || x==70 && Math.abs(z)<=1) continue;
			double r=Math.sqrt(square);
			double worn=noise(x+14,z-9,5);
			if (r>74.5+worn || r<70.5-worn) continue;
			Block tile=r<71.5 && worn<.1?Blocks.POLISHED_TUFF:r>74 && worn>0?
					Blocks.MOSSY_COBBLESTONE:paver(x,z);
			c.put(x,0,z,tile);
		}
		if (c.near(29,-69,32,-65)) path(new KingdomLot(c,31,-70,0));
		if (c.near(-32,-69,-29,-65)) path(new KingdomLot(c,-30,-70,0));
		if (c.near(-69,28,-65,31)) path(new KingdomLot(c,-70,30,3));
		for (var span:SPANS) {
			var p=new KingdomLot(c,span.x,span.z,span.turn);
			if (p.near(-13,0,13,span.near.length-1)) tongue(p,span);
		}
		// The rails stop where the deck tore diagonally across the handway.
		if (c.near(-10,-67,5,-60)) {
			var rail=new KingdomLot(c,-10,-67,1);
			rail.box(0,0,0,0,2,0,SPAR);
			rail.put(0,3,0,Blocks.SPRUCE_SLAB);
			for (int i=1;i<=4;i++) rail.across(i,1,0,Blocks.SPRUCE_FENCE);
			rail.box(5,0,0,5,1,0,CUT);
			rail.put(5,2,0,SHOE);
			c.box(5,-1,-66,5,1,-66,CUT);
			c.box(4,-1,-65,4,0,-64,SPAR);
			c.put(4,1,-65,Blocks.SPRUCE_SLAB);
		}
	}

	private static void path(KingdomLot p) {
		for (int i=1;i<=5;i++) {
			p.put(-1,0,i,i>2?Blocks.MOSSY_COBBLESTONE:Blocks.COARSE_DIRT);
			p.put(0,0,i,i==3?Blocks.COBBLESTONE:Blocks.ANDESITE);
			p.put(1,0,i,i==2?Blocks.STONE_BRICKS:Blocks.COBBLESTONE);
		}
	}

	static Block paver(int x,int z) {
		double seam=noise(x+7,z,3), water=noise(x-9,z+4,6);
		if (water+seam*.30<-.27) return seam<.08?Blocks.MOSSY_COBBLESTONE:Blocks.MOSSY_STONE_BRICKS;
		if (seam<-.41) return Blocks.COBBLESTONE;
		return seam>.53?Blocks.CRACKED_STONE_BRICKS:water>.16?Blocks.STONE_BRICKS:Blocks.ANDESITE;
	}

	private static void tongue(KingdomLot p,Span span) {
		int tip=span.near.length-1;
		for (int d=0;d<=tip;d++) {
			int a=span.near[d],b=span.far[d],mid=(a+b)/2;
			if (!p.near(a,d,b,d)) continue;
			int h=d<tip-6?0:-1;
			for (int i=a;i<=b;i++) {
				int x=span.x+(span.turn==3?d:span.turn==2?-i:i);
				int z=span.z+(span.turn==3?-i:span.turn==2?-d:d);
				if (x*x+z*z>73*73) continue;
				boolean brace=i==mid || i==mid+1;
				boolean edge=i==a || i==b;
				boolean exposed=d>=tip-3 || edge && d>=tip/2;
				Block top=exposed?brace?CUT:SPAR:paver(x,z);
				p.put(i,h,d,top);
				p.put(i,h-1,d,brace?SPAR:edge?ASH:Blocks.TUFF);
				if (brace && d<tip-3) {
					// The underbraces recede towards the tip. The last ragged
					// sleepers retain only the dark tenons beneath them.
					int depth=2+(tip-d)/3;
					p.box(i,-depth,d,i,h-1,d,ASH);
					p.put(i,-depth,d,SPAR);
				}
				if (d==6 || d==tip/2 || d==tip-5) {
					p.put(i,-2,d,edge?SHOE:CUT);
					if (edge && d==tip/2 && i==a) p.box(i,-5,d,i,-3,d,Blocks.IRON_CHAIN);
				}
			}
		}
	}
}
