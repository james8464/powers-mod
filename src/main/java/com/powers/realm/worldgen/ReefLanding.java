package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The living jetty. Its four descending limbs cross from the high pink
 * shelf to the black stone causeway. Local z=0 is the lip of the cavern. */
public final class ReefLanding {
	/** Solid block beneath the incoming player. The city is due north. */
	public static final BlockPos SPAWN=new BlockPos(3160,87,164);
	private static final int Z=156;
	private static final Block HEART=Blocks.DYED_TERRACOTTA.red();
	private static final Block ROSE=Blocks.DYED_TERRACOTTA.pink();
	private static final Block PETAL=Blocks.CONCRETE.pink();
	private static final Block LIP=Blocks.CALCITE;
	private static final Block PEARL=Blocks.PEARLESCENT_FROGLIGHT;
	private static final Block SHELL=Blocks.POLISHED_CALCITE;
	private static final Block PINK_STEP=Blocks.CONCRETE_STAIRS.pink();
	private static final Block PINK_HALF=Blocks.CONCRETE_SLAB.pink();

	private ReefLanding() {}

	public static void paint(KingdomCanvas site) {
		if (!site.near(-17,136,34,182)) return;
		var c=new KingdomCanvas(site.index,site.minX,site.minZ-Z,(x,y,z,s)->site.state(x,y,z+Z,s));
		bed(c);
		if (c.near(-17,-19,18,24)) {
			trunk(c);
			west(c);
		}
		if (c.near(-1,-19,34,26)) east(c);
		if (c.near(-17,-5,7,14)) {
			terrace(c);
			descent(c);
			shore(c);
		}
	}

	private static void bed(KingdomCanvas c) {
		// Two black spurs, split by the deep channel on the north side.
		rock(c,7,4,8,7,1);
		rock(c,12,8,7,6,-2);
		rock(c,19,1,6,6,2);
		rock(c,24,2,5,4,-3);
		rock(c,15,-7,5,6,-4);
		rock(c,13,16,6,6,-2);
		rock(c,-5,9,7,5,-1);
		rock(c,-10,10,5,5,2);
		rock(c,-11,1,5,5,0);
		rock(c,-9,-6,4,6,-2);
		rock(c,-14,-7,3,3,-5);
		// The edge of the fang is visible from under the landing. A pale
		// seam runs from the pickle beds back toward the cavern.
		for (int[] a:new int[][]{{-8,-10,-5},{-6,-8,-5},{-10,-12,-6},{13,-11,-6},{19,-6,-5},
				{24,5,-5},{16,20,-5},{10,19,-5},{3,10,-6},{-6,13,-5}}) {
			int x=a[0],z=a[1],y=a[2];
			c.box(x,-10,z,x,y-1,z,Blocks.OBSIDIAN);
			c.put(x,y,z,Blocks.BRAIN_CORAL_BLOCK);
			c.state(x,y+1,z,Blocks.BRAIN_CORAL_FAN.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true));
			c.box(x+1,-10,z,x+1,y-1,z,Blocks.DARK_PRISMARINE);
			c.state(x+1,y,z,Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES,3)
					.setValue(BlockStateProperties.WATERLOGGED,true));
		}
	}

	private static void rock(KingdomCanvas c,int x,int z,int w,int d,int high) {
		if (!c.near(x-w,z-d,x+w,z+d)) return;
		for (int u=-w;u<=w;u++) for (int v=-d;v<=d;v++) {
			double r=Math.hypot((double)u/w,(double)v/d);
			if (r>1) continue;
			int y=Math.max(-9,high-(int)Math.round((high+9)*r*r));
			c.box(x+u,-10,z+v,x+u,y,z+v,Blocks.OBSIDIAN);
			if (y<0) c.put(x+u,y,z+v,y==-4?LIP:y<-6?Blocks.PRISMARINE:Blocks.SMOOTH_BASALT);
		}
	}

	// Sweep stepped, tapering sections through the bends. A single-block
	// tip always overlaps the section below, including a turn in two axes.
	private static void limb(KingdomCanvas c,int... path) {
		for (int i=4;i<path.length;i+=4) {
			int x=path[i-4],y=path[i-3],z=path[i-2],r=path[i-1];
			int dx=path[i]-x,dy=path[i+1]-y,dz=path[i+2]-z,dr=path[i+3]-r;
			int n=Math.max(Math.abs(dy),Math.max(Math.abs(dx),Math.abs(dz)));
			int prevY=y,prevZ=z;
			for (int j=i==4?0:1;j<=n;j++) {
				float t=(float)j/n;
				int a=x+Math.round(dx*t),b=y+Math.round(dy*t),d=z+Math.round(dz*t),w=r+Math.round(dr*t);
				if (w==0) {
					c.put(a,prevY,prevZ,PETAL);
					c.put(a,prevY,d,PETAL);
					boolean last=i+4==path.length && j==n;
					if (last && dy>=4) c.put(a,prevY,d,PEARL);
					c.put(a,b,d,last?LIP:PETAL);
					if (last && dy>=3) c.put(a,b+1,d,Blocks.CALCITE_SLAB);
				} else if (c.near(a-w,d-w,a+w,d+w)) {
					for (int u=-w;u<=w;u++) for (int v=-w;v<=w;v++) {
						int h=w*w-u*u-v*v;
						if (h<0) continue;
						int half=(int)Math.sqrt(h);
						Block skin=w<=2 || w==3 && b>=13?PETAL:w>=4 && b<5?HEART:ROSE;
						c.box(a+u,b-half,d+v,a+u,b+half,d+v,skin);
						if (w>=2 && u-v>=w-1) c.put(a+u,b+half,d+v,w>=4?ROSE:PETAL);
					}
				}
				prevY=b;
				prevZ=d;
			}
		}
	}

	private static void trunk(KingdomCanvas c) {
		// Three buttresses close around a high arch open to the west.
		limb(c, 7,-4,4,5, 6,3,3,5, 5,10,4,4, 1,17,2,4, 0,20,0,3);
		limb(c, 8,-3,4,4, 10,4,7,3, 9,10,10,3, 4,15,9,2, 1,17,4,2);
		limb(c, 4,3,3,3, 0,5,7,2, -4,6,9,2, -7,4,10,2, -8,-3,9,3);
		limb(c, 5,7,5,2, 4,11,8,2, 0,15,9,2, -2,19,6,2);
		limb(c, -2,18,2,2, -2,20,4,2, -2,17,9,2, -6,14,11,2, -12,10,10,2);
		limb(c, -10,0,9,3, -10,6,8,3, -12,10,10,2);
		limb(c, -11,0,2,3, -12,4,4,2, -12,8,7,2);
		// A low curled fork seen by swimmers, well off the dive line.
		limb(c, 7,3,1,2, 9,6,-4,2, 8,9,-6,1, 6,11,-6,0);
		limb(c, 9,6,-4,1, 12,8,-6,1, 13,12,-7,0);
		limb(c, 7,1,6,2, 6,6,10,1, 7,8,14,1, 5,11,15,0);
		limb(c, 7,7,12,1, 10,10,14,0);
		clams(c,5,7,0,3);
		clams(c,4,10,0,2);
		clams(c,8,3,7,3);
		clams(c,-7,4,6,2);
	}

	private static void west(KingdomCanvas c) {
		// Thin windward prongs frame the city. No branch spans the central
		// drop, even at the level of the submerged stone fingers.
		limb(c, -10,-5,-3,4, -9,2,-4,3, -9,10,-6,3, -7,15,-5,2,
				-7,22,-4,2, -6,26,-1,1, -7,29,-1,0);
		limb(c, -8,12,-5,2, -5,15,-3,2, -3,20,0,2);
		limb(c, -8,13,-5,2, -11,16,-9,2, -13,22,-11,1, -12,26,-13,0);
		limb(c, -12,20,-10,1, -15,21,-8,1, -16,25,-8,0);
		limb(c, -12,19,-10,1, -10,20,-13,1, -10,23,-15,0);
		limb(c, -9,6,-5,2, -7,10,-11,1, -8,15,-14,1, -6,18,-17,0);
		limb(c, -8,13,-13,1, -11,15,-16,0);
		limb(c, -7,21,-4,2, -10,24,-5,1, -11,28,-6,1, -13,30,-6,0);
		limb(c, -11,27,-6,1, -10,31,-8,0);
		clams(c,-10,7,-7,3);
		clams(c,-11,10,-6,2);
		// The split above the first turn forms a recess behind the stair.
		limb(c, -7,0,10,3, -7,8,11,3, -7,14,14,3, -4,19,15,2, -5,25,15,1, -4,27,16,0);
		limb(c, -6,14,14,2, -11,18,15,2, -13,21,17,1, -15,24,17,0);
		limb(c, -11,18,15,1, -10,22,14,0);
		limb(c, -4,19,15,1, -2,22,18,1, -3,24,20,0);
		limb(c, -7,8,11,2, -9,10,16,1, -10,12,20,1, -9,15,21,0);
		limb(c, -7,8,12,2, -4,10,17,1, -3,15,17,0);
		// A young offshoot shades the bottom landing without blocking it.
		limb(c, -10,2,2,2, -8,5,2,2, -8,10,3,1, -6,14,4,0);
		limb(c, -8,9,3,1, -6,10,1,0);
	}

	private static void east(KingdomCanvas c) {
		// The long fork rises far above the player's right shoulder.
		limb(c, 7,4,2,4, 12,10,2,4, 15,16,-1,3, 14,22,-5,3,
				17,27,-7,2, 17,33,-6,1, 19,36,-7,0);
		limb(c, 14,21,-5,2, 10,24,-5,2, 8,28,-7,1, 9,31,-9,0);
		limb(c, 10,24,-5,1, 9,27,-2,1, 7,31,0,0);
		limb(c, 17,30,-6,1, 14,32,-9,1, 13,36,-9,0);
		limb(c, 15,21,-6,2, 20,22,-10,2, 22,26,-13,1, 21,30,-16,0);
		limb(c, 21,24,-12,1, 25,25,-12,1, 26,29,-11,0);
		limb(c, 15,16,0,3, 20,18,2,2, 24,21,6,2, 23,27,8,1, 25,30,10,0);
		limb(c, 23,20,5,2, 28,23,5,2, 30,28,4,0);
		limb(c, 28,23,5,1, 32,24,8,0);
		limb(c, 20,-4,0,4, 21,2,2,4, 20,9,2,3, 16,14,0,2);
		limb(c, 20,6,2,3, 25,10,0,2, 29,13,-3,2, 30,18,-6,1, 28,20,-7,0);
		limb(c, 29,13,-3,1, 32,14,0,1, 33,19,0,0);
		limb(c, 20,3,0,2, 20,7,-6,2, 18,9,-11,1, 18,13,-14,0);
		limb(c, 20,7,-6,1, 23,10,-10,0);
		// The rear limb curls back towards the high terrace.
		limb(c, 14,-5,15,4, 15,4,14,3, 12,9,12,3, 9,17,11,3, 4,21,10,2, 3,27,9,1, 1,32,10,0);
		limb(c, 9,15,11,2, 14,18,16,2, 14,23,17,1, 16,27,18,0);
		limb(c, 14,18,16,1, 10,20,18,1, 9,24,20,0);
		limb(c, 4,22,10,1, 6,24,13,1, 5,27,14,0);
		limb(c, 14,4,14,3, 18,7,19,2, 20,10,23,1, 18,13,25,0);
		limb(c, 19,9,21,1, 23,12,21,0);
		limb(c, 9,9,2,3, 7,16,2,2, 4,21,1,2, 4,25,3,1, 5,28,2,0);
		clams(c,21,7,4,4);
		clams(c,23,10,3,3);
		clams(c,14,8,14,4);
		clams(c,11,13,8,3);
	}

	private static void clams(KingdomCanvas c,int x,int y,int z,int r) {
		for (int u=-r;u<=r;u++) for (int v=-r;v<=r;v++) {
			int d=u*u+v*v;
			if (d>r*r || u+v>r+1) continue;
			c.put(x+u,y,z+v,d>=r*r-r?Blocks.CALCITE_SLAB:d>5?PETAL:ROSE);
		}
		c.put(x,y-1,z,PEARL);
	}

	private static void terrace(KingdomCanvas c) {
		// The fan opens north. Three shell seams meet at the landing pearl.
		int[] left={-2,-4,-5,-5,-6,-6,-6,-5,-4};
		int[] right={2,4,5,6,6,5,5,4,3};
		for (int z=-4;z<=4;z++) {
			int l=left[z+4],r=right[z+4];
			for (int x=l;x<=r;x++) {
				boolean edge=x==l || x==r || z==-4 || z==4 && (x< -3 || x> -1);
				int d=Math.max(Math.abs(x),Math.abs(z));
				c.box(x,19+d/2,z,x,21,z,ROSE);
				c.put(x,22,z,PETAL);
				boolean vein=z<=0 && Math.abs(x)==-z || z>=0 && x==-z/2;
				c.put(x,23,z,edge?LIP:vein?SHELL:PETAL);
				if (Math.abs(x)<=3) c.box(x,24,z,x,29,z,Blocks.AIR);
				if (edge && Math.abs(x)>=4) {
					c.put(x,24,z,z==-3?Blocks.CALCITE_SLAB:PETAL);
					if (z==1 || z==-1) c.put(x,25,z,z==1?LIP:PINK_HALF);
				}
			}
		}
		c.put(0,23,0,PEARL);
		c.put(0,23,-4,SHELL);
		c.put(-2,23,4,LIP);
		c.put(-4,24,4,PEARL);
		c.put(1,24,4,LIP);
	}

	private static void descent(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		// Follow the white edge down the south limb, around the back of
		// the rose, north to the fork and finally west to the black coast.
		run(p.at(-2,5,0),23,4);
		turn(p.at(-2,10,0),19);
		run(p.at(-4,10,1),19,7);
		turn(p.at(-12,10,1),12);
		run(p.at(-12,8,2),12,7);
		turn(p.at(-12,0,3),5);
		run(p.at(-14,0,1),5,3);
	}

	private static void run(KingdomLot p,int top,int length) {
		for (int v=0;v<length;v++) {
			int y=top-v;
			p.box(-1,y-2,v,1,y-1,v,ROSE);
			p.box(-1,y+1,v,1,y+4,v,Blocks.AIR);
			for (int i=-1;i<=1;i++) p.stair(i,y,v,i==0?Blocks.POLISHED_CALCITE_STAIRS:PINK_STEP,Direction.NORTH);
			for (int s:new int[]{-2,2}) {
				p.box(s,y-1,v,s,y,v,ROSE);
				p.put(s,y+1,v,v==1 && s<0?PEARL:PETAL);
				if (v==0 || v==length-1) p.put(s,y+2,v,Blocks.CALCITE_SLAB);
			}
		}
	}

	private static void turn(KingdomLot p,int y) {
		p.box(-1,y-2,-1,1,y-1,1,ROSE);
		p.box(-1,y,-1,1,y,1,PETAL);
		p.box(-1,y+1,-1,1,y+4,1,Blocks.AIR);
		p.put(0,y,-1,SHELL);
		p.put(0,y,0,PEARL);
		p.put(-1,y,0,LIP);
		for (int n=-1;n<=2;n++) {
			p.box(2,y-1,n,2,y+1,n,PETAL);
			p.box(n,y-1,2,n,y+1,2,PETAL);
		}
		p.put(2,y+2,2,LIP);
		p.put(2,y+2,1,PINK_HALF);
		p.put(1,y+2,2,PINK_HALF);
	}

	private static void shore(KingdomCanvas c) {
		// The adjoining causeway starts one block farther west at x=-18.
		for (int z=-2;z<=2;z++) {
			c.put(-17,1,z,Blocks.TUFF_BRICKS);
			c.put(-17,2,z,Math.abs(z)==2?Blocks.OBSIDIAN:z==-1?LIP:Blocks.POLISHED_TUFF);
			c.box(-17,3,z,-17,6,z,Blocks.AIR);
		}
		c.box(-16,-9,-1,-16,0,1,Blocks.OBSIDIAN);
		// Two steps at the waterline lead back up after a dive. Never hollow
		// the water column beside them, even when it crosses a chunk cut.
		for (int x=-17;x<=-16;x++) {
			c.box(x,-9,-4,x,0,-3,Blocks.OBSIDIAN);
			c.put(x,1,-3,Blocks.SMOOTH_BASALT);
			c.stair(x,1,-4,Blocks.TUFF_STAIRS,Direction.SOUTH);
			c.stair(x,2,-3,Blocks.POLISHED_TUFF_STAIRS,Direction.SOUTH);
			c.box(x,2,-4,x,5,-4,Blocks.AIR);
			c.box(x,3,-3,x,6,-3,Blocks.AIR);
		}
		c.put(-16,1,-2,Blocks.TUFF_BRICKS);
		c.put(-16,2,-2,Blocks.SEA_LANTERN);
		c.box(-16,3,-2,-16,6,-2,Blocks.AIR);
	}
}
