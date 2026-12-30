package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The stranded keel. Two broken ribs of quartz frame the eastern mouth.
 * A crooked shelf leads around a tidal pool to the old diver's mark. */
public final class SeaCavern {
	public static final BlockPos BUTTON=new BlockPos(3092,68,173);
	private static final Block BLACK=Blocks.OBSIDIAN;
	private static final Block SLATE=Blocks.DEEPSLATE;
	private static final Block ASH=Blocks.SMOOTH_BASALT;
	private static final Block CHALK=Blocks.SMOOTH_QUARTZ;
	private static final Block FOAM=Blocks.CALCITE;
	private static final Block GLOW=Blocks.SEA_LANTERN;
	private static final Block ROCK=Blocks.TUFF;
	private static final Block SILL=Blocks.POLISHED_TUFF;

	// Cross sections, west to east. The first pair are the banks of the
	// island. The second pair delimit the hollow. The last two numbers
	// describe the ridge and the soffit above the pool respectively.
	private static final int[][] RIBS={
			{-36,  4, 7, 15, 6, 1, 0},
			{-33, -3,14, 15, 6,10, 0},
			{-31, -4,22, 15, 7,13, 0},
			{-27, -8,21, 12, 7,20, 0},
			{-24, -8,24,  9,12,23,10},
			{-21,-11,26,  4,16,24,13},
			{-18,-14,24,  1,19,24,16},
			{-14,-12,22, -2,18,21,14},
			{-11,-13,25, -2,19,24,16},
			{ -7,-12,27, -3,19,27,18},
			{ -3,-15,23, -7,17,26,17},
			{  1,-14,23, -5,16,22,14},
			{  5,-12,20, -4,13,21,14},
			{  8,-14,17, -4,11,23,16},
			{ 12,-12,18, -3,10,20,14},
			{ 15,-10,16, -3, 9,18,13},
			{ 17, -8,14, -3, 9,14,11}
	};

	private SeaCavern() {}

	public static void paint(KingdomCanvas canvas) {
		if (!canvas.near(-84,139,-18,183)) return;
		var c=new KingdomCanvas(canvas.index,canvas.minX+48,canvas.minZ-154,
				(x,y,z,state)->canvas.state(x-48,y,z+154,state));
		for (int x=c.minX;x<c.minX+16;x++) {
			if (x< -36 || x>17) continue;
			int i=1;
			while (x>RIBS[i][0]) i++;
			int[] a=RIBS[i-1],b=RIBS[i];
			double w=(double)(x-a[0])/(b[0]-a[0]);
			int n=blend(a,b,w,1),s=blend(a,b,w,2),l=blend(a,b,w,3),r=blend(a,b,w,4);
			int crest=blend(a,b,w,5),arch=blend(a,b,w,6);
			for (int z=Math.max(c.minZ,n);z<=Math.min(c.minZ+15,s);z++)
				rock(c,x,z,n,s,l,r,crest,arch);
		}
		if (c.near(-31,-14,28,29)) headland(c);
		if (c.near(10,-10,24,17)) jaws(c);
		if (c.near(-24,-7,17,20)) cave(c);
		if (c.near(-22,-3,30,15)) shelf(c);
		if (c.near(-24,4,-16,17)) mark(c);
	}

	private static int blend(int[] a,int[] b,double w,int i) {
		return a[i]+(int)Math.round((b[i]-a[i])*w);
	}

	private static void rock(KingdomCanvas c,int x,int z,int n,int s,int l,int r,int crest,int arch) {
		int shore=Math.min(z-n,s-z);
		int edge=Math.min(z-l,r-z);
		double ridge=RealmLandscape.noise(x+234,z-461,5);
		int warp=(int)Math.round(1.6*ridge);
		int crown=crest-Math.abs(2*z-n-s)/4+warp;
		int top=Math.min(crown,2+3*shore+warp);
		int ceiling= -9;
		if (edge>=0) {
			int spring=Math.max(3,arch-9);
			ceiling=Math.min(arch,spring+edge*2)+warp;
			if (x>=-21) ceiling=Math.max(8,ceiling);
			top=Math.max(ceiling+3,top);
		}
		// A low secondary inlet opens to the south. Water is supplied by the
		// city. Leave source blocks in place and never carve air under water.
		if (x>=-10 && x<=-4 && z>=14) {
			int mouth=Math.min(x+10,-4-x);
			ceiling=Math.max(ceiling,3+mouth);
			if (top<ceiling) return;
		}
		int vein=2+(2*z-x+50)/7+warp;
		for (int y=ceiling;y<=top;y++) {
			int depth=top-y,band=y-vein;
			Block b;
			if (y<=-3) b=y< -5 ? SLATE : BLACK;
			else if (y<=1) b=y==0 ? ASH : Blocks.COBBLED_DEEPSLATE;
			else if (band==0 && x<11) b=ridge>.15 ? FOAM : ROCK;
			else if (band==-1 || band==1) b=band>0 ? SILL : ASH;
			else if (depth<=1 && ridge>.05) b=depth==0 ? ROCK : ASH;
			else if (depth<4) b=ridge<-.22 ? BLACK : SLATE;
			else if (y<=ceiling+1 || band>3 && warp>0) b=BLACK;
			else b=band>0 ? ASH : BLACK;
			c.put(x,y,z,b);
		}
	}

	// Several pitched shoulders instead of a single continuous bank.
	// The columns are skewed towards the sea by moving the break in
	// each contour. Isolated stacks meet the seabed independently.
	private static void outcrop(KingdomCanvas c,int x,int z,int east,int south,int h,int pitch) {
		if (!c.near(x-east,z-south,x+east,z+south)) return;
		for (int i=Math.max(x-east,c.minX);i<=Math.min(x+east,c.minX+15);i++) {
			for (int j=Math.max(z-south,c.minZ);j<=Math.min(z+south,c.minZ+15);j++) {
				int dx=i-x,dz=j-z;
				double a=Math.abs(dx)/(double)east,b=Math.abs(dz)/(double)south;
				double edge=Math.max(Math.max(a,b),.72*(a+b));
				if (edge>1) continue;
				int crown=h-(int)Math.round(edge*(h+1)+dx*pitch*.33);
				c.box(i,-9,j,i,crown,j,BLACK);
				if (crown>=1) c.put(i,crown-1,j,ASH);
				c.put(i,crown,j,crown<0 ? SLATE : edge>.68 ? ROCK : edge>.32 ? ASH : BLACK);
			}
		}
	}

	private static void headland(KingdomCanvas c) {
		outcrop(c,-25,-8,6,6,12,1);
		outcrop(c,-19,-11,5,3,8,-1);
		outcrop(c,-18,24,6,5,11,1);
		outcrop(c,3,21,5,6,10,-1);
		outcrop(c,10,-10,6,4,15,1);
		outcrop(c,16,-8,5,4,13,-1);
		outcrop(c,17,14,6,5,8,1);
		outcrop(c,20,10,3,3,6,-1);
		outcrop(c,25,-5,3,3,4,1);
		outcrop(c,24,16,2,3,5,-1);
		c.box(24,4,-5,25,4,-5,FOAM);
		c.put(25,5,-5,Blocks.POLISHED_CALCITE_SLAB);
		c.box(24,4,16,24,6,16,BLACK);
		c.put(24,7,16,Blocks.TUFF_SLAB);
		// Broad folds of pale stone just above the flood line and the
		// detached end of the same seam to the south.
		c.box(-17,3,26,-15,3,26,FOAM);
		c.box(-18,4,25,-16,4,25,CHALK);
		c.box(-19,5,24,-17,5,24,FOAM);
		c.box(17,3,-8,19,3,-8,FOAM);
		c.box(16,4,-8,18,4,-8,CHALK);
		c.box(15,5,-9,17,5,-9,FOAM);
	}

	// The porch is one long tusk and one broken one. A slit between
	// layers of obsidian reveals the lighter calcite on the inner edge.
	private static void jaws(KingdomCanvas c) {
		for (int z=-5;z<=11;z++) {
			int y=switch(z) {
				case -5,11 -> 2;
				case -4,10 -> 6;
				case -3,9 -> 9;
				case -2,8 -> 11;
				case -1,7 -> 12;
				case 0,6 -> 13;
				case 1,5 -> 14;
				default -> 15;
			};
			int x=z<=1 ? 19 : z<7 ? 18 : 17;
			c.box(15,y,z,x,y+3,z,BLACK);
			c.box(15,y,z,x-1,y,z,FOAM);
			c.box(x,y+1,z,x,y+2,z,z==2 || z==7 ? GLOW : CHALK);
			c.put(x,y+3,z,SILL);
			c.put(x-1,y+4,z,ASH);
		}
		c.box(17,-9,-5,19,5,-4,BLACK);
		c.box(17,-9,10,18,6,11,BLACK);
		c.box(19,2,-4,19,6,-4,CHALK);
		c.box(18,2,10,18,7,10,FOAM);
		c.box(18,8,9,18,10,9,CHALK);
		c.put(19,7,-4,Blocks.POLISHED_CALCITE_SLAB);
		c.box(20,-9,-3,20,4,-3,BLACK);
		c.put(20,5,-3,GLOW);
		c.put(20,6,-3,Blocks.TUFF_SLAB);
		c.box(14,1,9,16,4,9,ROCK);
		c.box(15,5,9,16,6,9,SLATE);
		c.put(16,7,9,Blocks.TUFF_SLAB);
	}

	private static void tooth(KingdomCanvas c,int x,int z,int point,int root) {
		c.box(x,point+2,z,x,root,z,BLACK);
		c.box(x-1,point+4,z,x+1,root,z,ASH);
		c.box(x,point+4,z-1,x,root,z+1,SLATE);
		c.put(x,point+2,z,FOAM);
		c.put(x,point+1,z,CHALK);
		c.put(x,point,z,Blocks.POLISHED_CALCITE_WALL);
	}

	private static void cave(KingdomCanvas c) {
		tooth(c,10,0,8,17);
		tooth(c,8,9,7,16);
		tooth(c,5,10,6,14);
		tooth(c,-7,5,9,20);
		tooth(c,-10,3,8,18);
		tooth(c,-13,13,8,16);
		tooth(c,-17,16,6,15);
		// A needle reaches the water in the dark pool on the right.
		c.box(-5,-9,-2,-2,0,0,BLACK);
		c.box(-4,1,-1,-3,4,0,ASH);
		c.box(-3,5,-1,-3,8,-1,BLACK);
		c.put(-3,9,-1,Blocks.TUFF_WALL);
		c.box(-4,3,0,-4,4,0,CHALK);
		c.put(-4,2,0,GLOW);
		c.box(-5,1,-1,-5,2,-1,FOAM);
		c.box(-7,0,-1,-6,0,0,SILL);
		c.box(-7,-9,-1,-6,-1,0,SLATE);
		c.put(-7,1,0,Blocks.TUFF_SLAB);
		c.put(-6,1,0,Blocks.DEAD_BRAIN_CORAL_BLOCK);
		c.box(-1,-9,14,1,-1,16,SLATE);
		c.box(-1,0,14,0,1,15,BLACK);
		c.put(0,2,14,FOAM);
		c.put(-1,1,15,GLOW);
		c.put(1,0,15,Blocks.TUBE_CORAL_BLOCK);
		c.put(-1,0,16,Blocks.TUBE_CORAL_FAN);
	}

	private static int bend(int x) {
		if (x>=11) return 2;
		if (x>=8) return 3;
		if (x>=5) return 4;
		if (x>=1) return 5;
		if (x>=-2) return 6;
		if (x>=-5) return 7;
		if (x>=-7) return 8;
		if (x>=-10) return 9;
		return x>=-14 ? 10 : 11;
	}

	private static void shelf(KingdomCanvas c) {
		// The east part crosses open water on dressed piers. Beyond the
		// third rib the path follows a natural seam, wider on the north lip.
		for (int x=Math.max(c.minX,-22);x<=Math.min(c.minX+17,30);x++) {
			int z=bend(x),n=x>=18 ? 2 : x< -14 ? 4 : x>9 || x< -7 ? 3 : 4;
			int s=x>=16 ? 2 : x>=-4 ? 3 : x< -14 ? 4 : 2;
			for (int i=-n;i<=s;i++) {
				int v=z+i;
				boolean edge=i==-n || i==s;
				if (x>=16) {
					if (x==28 || x==22 || x==16) {
						c.box(x,-9,v,x,0,v,Math.abs(i)<2 ? SLATE : BLACK);
						if (edge) c.put(x,0,v,FOAM);
					}
					c.put(x,1,v,Blocks.TUFF_BRICKS);
					c.put(x,2,v,edge ? BLACK : Math.abs(i)==1 ? SILL : Blocks.STONE_BRICKS);
				} else {
					int foot=edge && x> -15 ? -1 : -9;
					c.box(x,foot,v,x,0,v,Math.abs(i)>1 ? BLACK : SLATE);
					c.put(x,1,v,ASH);
					c.put(x,2,v,edge ? BLACK : Math.abs(i)>1 ? ASH : ROCK);
				}
			}
			// Worn, offset quartz chips and the occasional low lamp pick
			// out the way without a row of torches on a dark shoreline.
			if (x==26 || x==19 || x==11 || x==2 || x==-9 || x==-17) {
				c.put(x,2,z-1,GLOW);
				c.put(x-1,2,z-1,FOAM);
				c.put(x-2,2,z,CHALK);
			} else if (x==24 || x==15 || x==7 || x==-4 || x==-13) {
				c.put(x,2,z+1,FOAM);
				c.put(x-1,2,z+1,CHALK);
			}
		}
		// Climb straight out of the south channel. Two low wet steps meet
		// the shelf, even when the next bend is shifted to the west.
		wetSteps(c,-10,-8,13,Direction.NORTH);
		wetSteps(c,1,2,0,Direction.SOUTH);
		wetSteps(c,24,25,6,Direction.NORTH);
		c.box(-7,-9,11,-7,1,12,SLATE);
		c.put(-7,2,12,GLOW);
		c.put(-7,2,11,FOAM);
		c.box(-11,-9,12,-11,2,12,BLACK);
		c.put(-11,3,12,Blocks.TUFF_SLAB);
		c.box(12,3,0,14,3,0,SILL);
		c.put(12,4,0,Blocks.TUFF_SLAB);
		c.box(13,4,0,14,4,0,BLACK);
		c.put(14,5,0,FOAM);
		c.box(4,3,1,6,3,1,ROCK);
		c.put(5,4,1,Blocks.TUFF_SLAB);
		c.put(5,3,2,Blocks.DEAD_HORN_CORAL_BLOCK);
	}

	private static void wetSteps(KingdomCanvas c,int a,int b,int z,Direction up) {
		int lip=z+up.getStepZ();
		c.box(a,-9,z,b,0,lip,BLACK);
		for (int x=a;x<=b;x++) {
			c.put(x,1,lip,ROCK);
			c.stair(x,1,z,Blocks.TUFF_STAIRS,up);
			c.stair(x,2,lip,Blocks.POLISHED_TUFF_STAIRS,up);
		}
	}

	private static void mark(KingdomCanvas c) {
		// The stud is set into a raking quartz seam. The seam emerges from
		// the plinth at the right and tapers away under the overhang.
		c.box(-24,-9,7,-21,8,15,BLACK);
		c.box(-23,3,6,-22,10,16,ASH);
		c.box(-24,6,8,-22,11,14,BLACK);
		c.box(-20,3,7,-18,3,8,SILL);
		c.box(-20,4,7,-20,5,8,ASH);
		c.put(-19,4,8,Blocks.POLISHED_TUFF_SLAB);
		c.put(-19,4,7,ROCK);
		c.put(-20,6,7,BLACK);
		c.box(-20,3,14,-20,6,15,BLACK);
		c.box(-19,3,15,-18,3,15,ROCK);
		c.put(-19,4,15,Blocks.TUFF_SLAB);
		c.put(-20,7,15,Blocks.TUFF_SLAB);
		c.put(-20,3,9,GLOW);
		c.put(-20,4,9,Blocks.POLISHED_CALCITE_SLAB);
		c.box(-21,3,9,-21,3,11,FOAM);
		c.put(-21,4,10,CHALK);
		c.put(-21,4,11,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(-21,4,12,FOAM);
		c.put(-21,5,11,FOAM);
		c.box(-21,5,12,-21,5,13,CHALK);
		c.put(-21,6,12,CHALK);
		c.put(-21,6,13,GLOW);
		c.put(-21,7,13,FOAM);
		c.put(-21,7,14,CHALK);
		c.put(-21,8,14,FOAM);
		c.put(-21,8,15,ASH);
		var button=Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST);
		c.state(-20,4,11,button);
	}
}
