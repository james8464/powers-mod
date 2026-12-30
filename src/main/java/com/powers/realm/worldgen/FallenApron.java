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
			c.put(x,0,z,scar(x,z,r,tile));
		}
		if (c.near(29,-69,32,-65)) path(new KingdomLot(c,31,-70,0));
		if (c.near(-32,-69,-29,-65)) path(new KingdomLot(c,-30,-70,0));
		if (c.near(-69,28,-65,31)) path(new KingdomLot(c,-70,30,3));
		if (c.near(-67,-65,50,-1)) fractures(c);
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

	// Two courses of the pale promenade survive between the oldest burns.
	// The cracks run towards the hole, across the original concentric joints.
	private static Block scar(int x,int z,double r,Block tile) {
		double twist=noise(x+3,z-5,5),grain=noise(x,z,2);
		double west=Math.abs(x+.27*z-6+1.4*twist);
		double east=Math.abs(z-.36*x-12+1.8*grain);
		double crack=Math.min(west,east);
		if (crack<.72) return ASH;
		if (crack<1.5) return Blocks.CRACKED_STONE_BRICKS;
		if (crack>5 && noise(x+63,z,13)>.04 && Math.abs(r-72.4)<1.05+grain*.44)
			return twist<-.32?Blocks.DIORITE:grain<-.45?Blocks.CALCITE:Blocks.POLISHED_DIORITE;
		return tile;
	}

	// A tenoned sleeper still runs below the Red span. The other two remnants
	// broke through their braces, leaving one strap carrying the weight.
	private static void fractures(KingdomCanvas c) {
		if (c.near(-9,-65,3,-47)) {
			c.box(-3,-4,-65,-3,-3,-48,SPAR);
			c.box(-3,-5,-61,-3,-1,-60,CUT);
			c.box(-9,-5,-60,3,-5,-60,SPAR);
			c.box(-7,-4,-60,-7,-1,-60,CUT);
			c.box(1,-4,-60,1,-1,-60,CUT);
			c.box(-3,-11,-63,-3,-2,-63,SPAR);
			for (int i=0;i<7;i++) c.box(-3,-11+i,-62+i,-3,-10+i,-62+i,CUT);
			c.put(-3,-10,-63,SHOE);
			c.put(-3,-5,-57,SHOE);
			c.put(-3,-3,-47,CUT);
			c.box(3,-12,-60,3,-6,-60,Blocks.IRON_CHAIN);
			c.put(3,-13,-60,SHOE);
			c.put(-9,-6,-60,Blocks.CRACKED_STONE_BRICKS);
		}
		if (c.near(-67,-9,-51,-1)) {
			c.box(-66,-4,-4,-53,-4,-4,SPAR);
			c.box(-61,-4,-4,-61,-1,-4,CUT);
			c.box(-65,-12,-4,-65,-1,-4,SPAR);
			for (int i=0;i<8;i++) c.box(-64+i,-12+i,-4,-64+i,-11+i,-4,CUT);
			c.box(-57,-4,-9,-57,-4,-1,SPAR);
			c.put(-57,-4,-1,SHOE);
			c.box(-57,-9,-9,-57,-5,-9,Blocks.IRON_CHAIN);
			c.box(-54,-5,-4,-51,-5,-4,CUT);
			c.put(-52,-6,-4,Blocks.DARK_OAK_SLAB);
		}
		if (c.near(37,-55,50,-37)) {
			c.box(42,-5,-55,42,-5,-43,SPAR);
			c.box(42,-5,-51,42,-1,-51,CUT);
			c.box(39,-5,-48,46,-5,-48,CUT);
			c.box(42,-6,-44,42,-3,-44,SHOE);
			c.box(40,-4,-44,40,-4,-39,SPAR);
			c.box(40,-4,-44,42,-4,-44,CUT);
			c.box(38,-3,-40,40,-3,-40,SPAR);
			c.box(38,-3,-40,38,-3,-37,CUT);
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
