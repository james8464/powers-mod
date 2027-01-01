package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** Seven flights cut along the orchard spur. The path bends only on level paving. */
final class LensStair {
	private static final Block TRIM=Blocks.POLISHED_ANDESITE;
	private static final Block WOOD=Blocks.OAK_WOOD;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};
	// Bank, root station, fork height, lean across the slope, crown stagger.
	private static final int[][] ORCHARD={
			{-8,22,10,-2,1},{9,27,7,2,-1},{-7,36,8,-1,-2},
			{8,43,10,1,2},{-9,51,7,2,2},{8,59,9,-2,-1},
			{-8,63,12,-2,-2},{9,70,7,-1,-2},{-7,77,9,-2,1},
			{7,85,11,2,-1},{-9,92,8,1,-2},{8,95,7,1,-1}
	};

	private LensStair() {}

	static int height(int z) {
		return 132-Math.clamp(z-28,0,6)-Math.clamp(z-38,0,8)-Math.clamp(z-49,0,7)
				-Math.clamp(z-61,0,9)-Math.clamp(z-74,0,6)-Math.clamp(z-83,0,8)-Math.clamp(z-95,0,5);
	}

	static int axis(int z) {
		return Math.clamp(z-34,0,3)-Math.clamp(z-46,0,2)-Math.clamp(z-56,0,4)
				+Math.clamp(z-70,0,2)+Math.clamp(z-80,0,2)-Math.clamp(z-92,0,1);
	}

	static boolean clearing(int x,int z) {
		return z>=14 && z<=101 && Math.abs(x-axis(z))<=15;
	}

	static double contour(int x,int z,double wild) {
		if(z<14 || z>101 || Math.abs(x)>=22) return wild;
		int centre=axis(z),d=Math.abs(x-centre),h=height(z);
		if(d<=9) return h;
		double slope=ease((d-9.)/(13-Math.abs(centre)));
		return h+(wild-h)*slope;
	}

	static void paint(KingdomLot p) {
		if(!p.near(-22,14,22,101)) return;
		for(int z=14;z<=101;z++) {
			int centre=axis(z),y=height(z);
			boolean riser=y>height(z+1);
			int width=z<=25?6:z<28?5:3;
			for(int u=-9;u<=9;u++) {
				int x=centre+u, d=Math.abs(u);
				if(!p.near(x,z,x,z)) continue;
				int n=hash(x-91,z+12);
				p.put(x,y+1,z,Blocks.AIR);
				if(d>width+1) {
					verge(p,x,y,z,n,d-width);
					continue;
				}
				p.box(x,y-2,z,x,y-1,z,Blocks.TUFF_BRICKS);
				if(d>width) {
					p.put(x,y,z,TRIM);
					p.put(x,y+1,z,riser?Blocks.STONE_BRICK_SLAB:Blocks.POLISHED_ANDESITE_SLAB);
				} else if(riser) {
					Block b=d==width?Blocks.POLISHED_ANDESITE_STAIRS:
							n%6==0?Blocks.COBBLESTONE_STAIRS:n%5==0?Blocks.ANDESITE_STAIRS:Blocks.STONE_BRICK_STAIRS;
					p.stair(x,y,z,b,Direction.NORTH);
				} else {
					Block b=d==width?TRIM:n%5==0?Blocks.ANDESITE:n%6==0?Blocks.COBBLESTONE:Blocks.STONE_BRICKS;
					if(z<27 && d+Math.abs(z-20)==4) b=d==0 || d==4?BRASS:Blocks.RED_NETHER_BRICKS;
					if(z==20 && d==0) b=Blocks.CHISELED_STONE_BRICKS;
					p.put(x,y,z,b);
				}
			}
		}
		for(int[] tree:ORCHARD) oak(p,tree);
		// Keep the uphill lip of every arch passable even under the lower boughs.
		for(int z=14;z<=101;z++) {
			int x=axis(z),y=height(z);
			p.box(x-3,y+1,z,x+3,y+3,z,Blocks.AIR);
		}
		for(int side:SIDES) {
			for(int z:new int[]{17,26,47,72,93}) {
				int u=side*(z==17?7:z==26?6:4), y=height(z);
				var post=p.at(axis(z)+u,z,0);
				post.box(0,y,0,0,y+1,0,Blocks.CHISELED_STONE_BRICKS);
				post.put(0,y+2,0,BRASS);
				post.put(0,y+3,0,Blocks.LANTERN);
			}
		}
	}

	private static void verge(KingdomLot p,int x,int y,int z,int n,int distance) {
		double patch=noise(x-31,z+45,6);
		p.put(x,y,z,patch<-.28?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if(patch>.21 && distance>2) {
			p.put(x,y+1,z,n%5==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
			if(patch>.48) p.put(x,y+2,z,Blocks.AZALEA_LEAVES);
		} else if(n%9==0) {
			var rose=Blocks.ROSE_BUSH.defaultBlockState();
			p.state(x,y+1,z,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
			p.state(x,y+2,z,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		} else if(n%4!=0) p.put(x,y+1,z,n%7==0?Blocks.POPPY:n%5==0?Blocks.FERN:Blocks.SHORT_GRASS);
	}

	private static void oak(KingdomLot p,int[] tree) {
		int z=tree[1],x=axis(z)+tree[0],y=height(z),fork=tree[2],lean=tree[3],stagger=tree[4];
		if(!p.near(x-9,z-6,x+9,z+6)) return;
		var root=p.at(x,z,0);
		int sign=Integer.signum(lean);
		crown(root,lean,y+fork+3,stagger,4);
		crown(root,-3*sign,y+fork,-stagger,3);
		crown(root,lean+2*sign,y+fork-1,-stagger,3);
		root.box(0,y+1,0,0,y+4,0,Blocks.OAK_LOG);
		root.box(sign,y,0,sign,y+2,0,WOOD);
		root.box(0,y-1,1,0,y+1,1,WOOD);
		root.box(0,y+4,0,lean,y+4,0,WOOD);
		root.box(lean,y+4,0,lean,y+fork+2,0,WOOD);
		root.box(lean,y+fork+2,0,lean,y+fork+2,stagger,WOOD);
		root.box(lean,y+fork-3,0,lean+2*sign,y+fork-3,0,WOOD);
		root.box(lean+2*sign,y+fork-3,0,lean+2*sign,y+fork-2,-stagger,WOOD);
		root.box(0,y+4,0,-sign,y+fork-2,0,WOOD);
		root.box(-sign,y+fork-2,0,-3*sign,y+fork-2,0,WOOD);
		root.box(-3*sign,y+fork-2,0,-3*sign,y+fork-1,-stagger,WOOD);
	}

	private static void crown(KingdomLot root,int u,int y,int v,int radius) {
		for(int a=-radius;a<=radius;a++) for(int b=-radius;b<=radius;b++) {
			int x=u+a,z=v+b,n=hash(x+y,z-y),d=a*a+b*b;
			if(d>radius*radius-n%4) continue;
			int bottom=y-2+d/8, top=y+2-d/7+n%2;
			root.box(x,bottom,z,x,top,z,n%4==0?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
			if(n%9==0) root.put(x,top+1,z,Blocks.CARPET.red());
		}
	}
}
