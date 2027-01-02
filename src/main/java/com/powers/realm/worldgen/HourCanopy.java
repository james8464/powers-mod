package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.DawnShore.groveHeight;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Dark wood at the time arch. The paired caps beyond the opening can be
 * seen from the approach track before the rest of the grove comes into view. */
final class HourCanopy {
	private static final Block BARK=Blocks.DARK_OAK_WOOD, LEAF=Blocks.DARK_OAK_LEAVES;
	private static final Block STEM=Blocks.MUSHROOM_STEM, RED=Blocks.RED_MUSHROOM_BLOCK;
	// Each old oak has two main arms, measured from the fork as x, drop, z.
	// Let the crowns reach across the path, but keep the skyline behind the caps open.
	private static final int[][] OLD={
			{-12,-26,18, -6,4,1, 4,5,-4},
			{  9,-28,16, -5,3,-3, 6,2,2},
			{ 24,-17,22, -2,6,-5, 3,3,5},
			{ 28,  0,15, -4,4,-3, 2,2,6},
			{ 19, 20,19,  5,5,-1,-5,3,5},
			{  7, 29,14, -5,2,-1, 5,4,4},
			{-16, 24,21, -6,5,-2, 4,7,3},
			{-27,  9,17, -4,5, 4, 3,3,-5},
			{-25,-14,15, -2,3,-6, 4,4,-1}
	};
	private static final int[][] CAPS={
			{-3,-24,8,4},{3,-22,4,2},{-8,-21,3,1},
			{-18,-13,11,3},{-21,-7,5,2},
			{18,-16,9,4},{14,-17,4,1},{22,-9,6,2},
			{23,7,8,3},{21,11,3,1},{-21,16,6,2},
			{-11,19,5,2},{12,20,10,3},{9,19,4,1}
	};
	private HourCanopy() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-80,-80,80,80)) return;
		floor(c);
		// Candidate centres only in the chunk and its crown margin. No neighbour reads.
		for (int i=Math.floorDiv(c.minX-7,10);i*10<=c.minX+22;i++)
			for (int j=Math.floorDiv(c.minZ-7,10);j*10<=c.minZ+22;j++) {
				int seed=hash(i*17+39,j-14),x=i*10+2+seed%6,z=j*10+2+seed/23%6;
				int r=x*x+z*z,edge=64+seed/41%10;
				if (r<36*36 || r>edge*edge || trail(x,z)<5) continue;
				if (seed%11==0) cap(c,x,z,6+seed/71%5,3);
				else {
					int sign=(seed&1)==0?1:-1;
					oak(c,x,z,11+seed/61%9,3*sign,3,-2,-3,2,3*sign,3);
				}
			}
		for (int[] a:OLD) oak(c,a[0],a[1],a[2],a[3],a[4],a[5],a[6],a[7],a[8],4);
		if (c.near(-22,0,-19,9)) windfall(c);
		for (int[] a:CAPS) cap(c,a[0],a[1],a[2],a[3]);
	}

	private static double trail(int x,int z) {
		if (z<19 || z>67) return 100;
		return Math.abs(x+5*Math.sin((z-19)*.18)+.21*(z-19));
	}

	// The moss holds the split trunk against the west bank. Leave the break
	// pale so a player walking round the ring can see which way the tree fell.
	private static void windfall(KingdomCanvas c) {
		c.box(-21,0,0,-20,2,1,BARK);
		c.put(-21,3,0,Blocks.DARK_OAK_LOG);
		c.put(-20,3,1,Blocks.BROWN_MUSHROOM);
		c.put(-20,2,0,Blocks.DARK_OAK_LOG);
		var log=Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int z=3;z<=9;z++) {
			c.state(-20,1,z,log);
			if (z>4 && z<8) c.put(-20,2,z,Blocks.MOSS_CARPET);
			c.put(-20,0,z,Blocks.PODZOL);
		}
		c.put(-19,1,4,Blocks.RED_MUSHROOM);
		c.put(-19,0,4,Blocks.PODZOL);
		c.box(-22,1,7,-21,1,7,BARK);
		c.put(-21,2,7,LEAF);
	}

	private static void floor(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r=x*x+z*z;
			if (r<19*19 || r>80*80) continue;
			int seed=hash(x,z),y=groveHeight(x,z);
			double moss=noise(x-31,z,6),wear=trail(x,z)+.6*moss;
			if (wear<1.6) {
				c.put(x,y,z,wear<.88?Blocks.DIRT_PATH:seed%3==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
				c.put(x,y+1,z,Blocks.AIR);
			} else if (r<(69+seed%12)*(69+seed%12)) {
				if (moss<-.26) {
					c.put(x,y,z,Blocks.PODZOL);
					if (seed%15==0) c.put(x,y+1,z,seed%2==0?Blocks.RED_MUSHROOM:Blocks.BROWN_MUSHROOM);
				} else {
					if (moss>.33) c.put(x,y,z,Blocks.MOSS_BLOCK);
					if (seed%4==1) c.put(x,y+1,z,moss>.18?Blocks.FERN:Blocks.SHORT_GRASS);
					else if (moss>.46 && wear>3 && seed%3!=0) c.put(x,y+1,z,LEAF);
				}
			}
		}
	}

	private static void oak(KingdomCanvas c,int x,int z,int h,int dx,int drop,int dz,int ex,int low,int ez,int width) {
		if (!c.near(x-10,z-10,x+10,z+10)) return;
		int y=groveHeight(x,z),top=y+h;
		bough(c,x,top-drop,z,dx,dz,width);
		bough(c,x,top-low,z,ex,ez,width);
		spray(c,x,top,z,width+1);
		for (int i=0;i<2;i++) for (int j=0;j<2;j++) {
			int u=x+i,v=z+j,soil=groveHeight(u,v);
			c.put(u,soil,v,Blocks.ROOTED_DIRT);
			c.box(u,soil+1,v,u,top-1-i-j,v,Blocks.DARK_OAK_LOG);
			int a=i*2-1,b=j*2-1;
			for (int k=1;k<=3;k++) {
				int px=u+(i==j?k:0)*a,pz=v+(i!=j?k:0)*b;
				if (trail(px,pz)<2) break;
				int ground=groveHeight(px,pz);
				c.box(px,ground,pz,px,ground+3-k,pz,k==3?Blocks.ROOTED_DIRT:BARK);
			}
		}
	}

	private static void bough(KingdomCanvas c,int x,int y,int z,int dx,int dz,int width) {
		spray(c,x+dx,y,z+dz,width);
		int n=Math.max(Math.abs(dx),Math.abs(dz));
		for (int i=1;i<=n;i++) {
			int u=x+dx*i/n,v=z+dz*i/n,h=y-3+3*i/n;
			c.box(x+dx*(i-1)/n,h-1,z+dz*(i-1)/n,u,h,v,BARK);
		}
	}

	private static void spray(KingdomCanvas c,int x,int y,int z,int r) {
		for (int u=Math.max(c.minX,x-r);u<=Math.min(c.minX+15,x+r);u++)
			for (int v=Math.max(c.minZ,z-r);v<=Math.min(c.minZ+15,z+r);v++) {
				int seed=hash(u+y,v),d=(u-x)*(u-x)+(v-z)*(v-z);
				if (d>r*r+seed%4) continue;
				int base=y-1-(seed%9==0?2:0),tip=y+(d<r*r/2?2:1);
				c.box(u,base,v,u,tip,v,LEAF);
			}
	}

	private static void cap(KingdomCanvas c,int x,int z,int height,int r) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		int y=groveHeight(x,z),top=y+height;
		c.put(x,y,z,Blocks.PODZOL);
		c.box(x,y+1,z,x,top-1,z,STEM);
		if (r==4) c.box(x+1,groveHeight(x+1,z)+1,z,x+1,top-1,z,STEM);
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int d=i*i+j*j;
			if (d>r*r+r-1) continue;
			boolean rim=d>=r*r;
			int h=top-(rim?Math.max(1,r-1):2*d<r*r?0:1);
			int crown=rim && r>1?top-1:h;
			c.box(x+i,h,z+j,x+i,crown,z+j,RED);
			if (!rim && r>1) c.put(x+i,h-1,z+j,(i==0 || j==0) && d>1?Blocks.SMOOTH_SANDSTONE:STEM);
		}
	}
}
