package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.CinderBank.burn;
import static com.powers.realm.worldgen.CinderBank.surface;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The fully petrified trees stand upwind of the split trunks on the ford. */
final class CinderWood {
	private static final Block CHAR=Blocks.BLACKSTONE, INK=Blocks.COAL_BLOCK;
	private static final Block WOOD=Blocks.BIRCH_WOOD, BARK=Blocks.BIRCH_LOG;
	private static final Block NEEDLE=Blocks.BLACKSTONE_WALL;
	private static final int[][] DEAD={
			{13,98,0,0},{36,86,1,1},{59,77,2,2},{68,58,1,3},{65,37,2,3},
			{83,28,0,1},{66,3,1,1},{78,-7,2,2},{68,-23,0,3},{78,-47,1,0},
			{55,-63,2,1},{69,-81,1,2},{95,1,2,0},{100,52,1,3},{22,112,2,0}
	};
	private static final int[][] LIVING={
			{-13,103,12,0},{-34,92,10,1},{-67,79,13,1},{-19,72,9,2},
			{28,72,12,1},{44,113,13,3},{-10,122,11,3},{-62,47,10,0},
			{-72,18,13,3},{-81,-25,10,1},{36,-68,12,1},{91,92,9,2}
	};

	private CinderWood() {}

	static void paint(KingdomCanvas c) {
		stand(c);
		for (int[] tree:LIVING) {
			int x=tree[0],z=tree[1];
			if (c.near(x-7,z-7,x+7,z+7)) crown(new KingdomLot(c,x,z,tree[3]),surface(x,z),tree[2]);
		}
		for (int[] tree:DEAD) {
			int x=tree[0],z=tree[1];
			if (!c.near(x-8,z-8,x+8,z+8)) continue;
			int y=surface(x,z);
			var p=new KingdomLot(c,x,z,tree[3]);
			snags(p,y,tree[2]);
			for (int i=0;i<4;i++) {
				int dx=i==0?1:i==2?-1:0, dz=i==1?1:i==3?-1:0;
				int a=x+dx,b=z+dz,t=surface(a,b);
				c.box(a,Math.min(y,t),b,a,Math.max(t,y+3-i%3),b,i%2==0?Blocks.BASALT:CHAR);
				a+=dx; b+=dz;
				int h=surface(a,b);
				c.box(a,Math.min(t,h),b,a,Math.max(h,t+1-i%2),b,i==1?INK:Blocks.COBBLED_DEEPSLATE);
				c.put(a,Math.max(h,t+1-i%2)+1,b,Blocks.BLACKSTONE_SLAB);
			}
		}
		if (c.near(-18,79,14,91)) wrack(c);
	}

	// Leave the exposed sand, the road cut and the sightline from each hero
	// tree to the opposing bank open. Small stands close up on the high slopes.
	private static void stand(KingdomCanvas c) {
		for (int i=Math.floorDiv(c.minX-9,7);i<=Math.floorDiv(c.minX+19,7);i++)
			for (int j=Math.floorDiv(c.minZ-9,7);j<=Math.floorDiv(c.minZ+19,7);j++) {
				int seed=hash(i+94,j-3);
				int x=i*7+1+seed%3,z=j*7+1+(seed>>>8)%3;
				if (!c.near(x-4,z-4,x+4,z+4) || x*x+z*z>158*158 || clear(x,z)) continue;
				double stand=noise(x-7,z+31,25);
				if (stand<-.46 || stand<-.05 && seed%3!=1) continue;
				int y=surface(x,z);
				if (y<=CinderBank.WATER+1 || Math.abs(surface(x+1,z)-surface(x-1,z))>3
						|| Math.abs(surface(x,z+1)-surface(x,z-1))>3) continue;
				double ash=burn(x,z);
				int h=5+(seed>>>12)%6;
				if (ash>3) {
					c.box(x,y,z,x,y+h-3,z,Blocks.BASALT);
					c.put(x,y+h-2,z,CHAR);
					c.put(x,y+h-1,z,NEEDLE);
					int hand=seed%2==0?-1:1;
					c.box(x+hand,y+h-4,z,x+hand,y+h-3,z,CHAR);
					c.put(x+2*hand,y+h-3,z,NEEDLE);
					continue;
				}
				var p=new KingdomLot(c,x,z,(seed>>>6)&3);
				bough(p,0,y+h,0,seed%2==0?3:2);
				if (h>6) bough(p,-2,y+h-2,1,2);
				p.box(0,y+1,0,0,y+h,0,BARK);
				if (h>6) p.box(-2,y+h-3,0,0,y+h-3,0,WOOD);
				if (ash>-4) {
					p.box(0,y,0,0,y+2,0,Blocks.BASALT);
					p.put(0,y+3,0,Blocks.STRIPPED_DARK_OAK_LOG);
				}
			}
	}

	private static boolean clear(int x,int z) {
		if (Math.abs(x)<=60 && z>=-52 && z<=66) return true;
		if (z>60 && z<132 && Math.abs(x)<=19) return true;
		if (z>=70 && z<=104 && x>=-44 && x<=45) return true;
		for (int[] t:DEAD) if (Math.abs(x-t[0])<6 && Math.abs(z-t[1])<6) return true;
		for (int[] t:LIVING) if (Math.abs(x-t[0])<5 && Math.abs(z-t[1])<5) return true;
		return false;
	}

	private static void crown(KingdomLot p,int y,int h) {
		bough(p,1,y+h,0,3);
		bough(p,-3,y+h-3,1,3);
		bough(p,3,y+h-5,2,2);
		bough(p,-1,y+h-2,-3,2);
		p.box(0,y+1,0,0,y+h-4,0,BARK);
		p.box(1,y+h-4,0,1,y+h,0,BARK);
		p.box(-3,y+h-5,0,-1,y+h-5,0,WOOD);
		p.box(-3,y+h-5,1,-3,y+h-3,1,BARK);
		p.box(0,y+h-6,1,3,y+h-6,1,WOOD);
		p.put(3,y+h-5,1,BARK);
		p.box(1,y+h-3,-3,1,y+h-3,-1,WOOD);
		p.put(0,y+h-3,-3,WOOD);
	}

	private static void bough(KingdomLot p,int x,int y,int z,int r) {
		if (!p.near(x-r,z-r,x+r,z+r)) return;
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int d=a*a+b*b;
			if (d>r*r+1) continue;
			int foot=d<r*r-2?-1:0;
			int tip=d<=2?2:d<r*r?1:0;
			p.box(x+a,y+foot,z+b,x+a,y+tip,z+b,Blocks.BIRCH_LEAVES);
		}
		p.put(x-1,y-2,z,Blocks.BIRCH_LEAVES);
		p.put(x,y-1,z+r,Blocks.BIRCH_LEAVES);
	}

	private static void snags(KingdomLot p,int y,int form) {
		p.box(0,y,0,0,y+8,0,Blocks.BASALT);
		p.box(-1,y+2,0,-1,y+6,0,INK);
		switch (form) {
			case 0 -> {
				// A hollow fork over the ford, one taper almost horizontal.
				branch(p,y,0,8,0, -1,3,0, -1,2,-1, -3,1,0, -1,3,-1);
				branch(p,y,-2,13,-1, 0,3,0, 1,2,0, 0,1,-2);
				branch(p,y,-5,14,-1, -2,0,1, -1,1,0);
				branch(p,y,0,6,0, 2,1,0, 0,2,0, 2,1,1, 0,3,0, 1,2,1);
				branch(p,y,4,10,1, 2,0,-1, 0,2,0, 2,1,0);
				branch(p,y,0,5,0, 0,0,3, -2,1,1, 0,2,0, -1,1,0);
				branch(p,y,0,5,3, 1,2,0, 0,1,2);
			}
			case 1 -> {
				// Scorched crown blown north, carrying a broken second leader.
				branch(p,y,0,8,0, 1,4,0, 0,1,-3, 1,4,-1, 0,2,-2);
				branch(p,y,1,13,-3, -2,2,0, -1,3,0, 0,2,1);
				branch(p,y,-1,15,-3, -3,1,0, -2,3,-1);
				branch(p,y,0,7,0, -2,0,0, -1,2,0, -3,0,1, 0,2,0);
				branch(p,y,-3,9,0, 0,2,-2, -1,1,0);
				branch(p,y,0,8,0, 1,1,2, 2,3,1, 1,0,3, 0,3,1);
				branch(p,y,3,12,3, 2,0,0, 0,1,0, 2,0,-1);
			}
			default -> {
				branch(p,y,0,8,0, -1,3,1, 1,1,0);
				branch(p,y,0,6,0, 2,1,0, 2,0,-2, 1,1,0, 0,2,0);
				branch(p,y,0,4,0, -3,0,0, 0,1,0, -2,1,0);
				p.put(-1,y+11,1,Blocks.STRIPPED_DARK_OAK_WOOD);
			}
		}
	}

	// Follow offsets one axis at a time. A broken limb always has a full
	// face attached even where a single rise and run straddle a chunk edge.
	private static void branch(KingdomLot p,int h,int x,int y,int z,int... offsets) {
		for (int i=0;i<offsets.length;i+=3) {
			int u=x+offsets[i], v=y+offsets[i+1], w=z+offsets[i+2];
			while (x!=u || y!=v || z!=w) {
				if (x!=u) p.put(x+=Integer.signum(u-x),h+y,z,CHAR);
				if (y!=v) {
					y+=Integer.signum(v-y);
					p.put(x,h+y,z,y%4==1?INK:Blocks.BASALT);
				}
				if (z!=w) p.put(x,h+y,z+=Integer.signum(w-z),CHAR);
			}
		}
		p.put(x,h+y+1,z,NEEDLE);
	}

	// A washed-out birch at the last puddle. The root plate survives, but
	// the broken end lying on the black shore is already stone.
	private static void wrack(KingdomCanvas c) {
		for (int x=-17;x<=-13;x++) c.state(x,-3,86,BARK.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		c.box(-13,-3,87,-12,-3,87,WOOD);
		c.box(-12,-2,87,-10,-2,87,Blocks.STRIPPED_DARK_OAK_WOOD);
		c.put(-9,-2,87,CHAR);
		c.put(-8,-2,87,Blocks.BLACKSTONE_SLAB);
		c.box(-17,-3,87,-17,-2,87,Blocks.MANGROVE_ROOTS);
		c.put(-18,-3,86,Blocks.ROOTED_DIRT);
		c.put(-18,-2,86,Blocks.MANGROVE_ROOTS);
		c.put(-18,-3,85,Blocks.MANGROVE_ROOTS);
		c.put(-15,-2,86,Blocks.MOSS_CARPET);
		c.put(-13,-2,87,Blocks.MOSS_CARPET);
		for (int[] rock:new int[][]{{9,83,3},{10,83,2},{10,84,4},{11,84,1},
				{12,86,2},{10,85,1},{8,82,1},{6,79,1},{11,88,1},{14,91,1}}) {
			int x=rock[0],z=rock[1],n=rock[2];
			c.box(x,-3,z,x,n-4,z,n>=3?Blocks.BASALT:CHAR);
			c.put(x,n-3,z,n==4?Blocks.SMOOTH_BASALT:Blocks.BLACKSTONE_SLAB);
		}
		c.put(9,0,84,Blocks.COBBLED_DEEPSLATE_SLAB);
		c.box(9,-3,84,9,-1,84,Blocks.COBBLED_DEEPSLATE);
	}
}
