package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A piece of the old hill road. The tunnel still has its vault, but the far
 * abutment and the east side of the hill have torn away with the valley. */
final class FractureHill {
	private FractureHill() {}

	// West and east lips from the broken stair to the orchard at the back.
	private static final int[] WEST={-2,-3,-4,-4,-6,-7,-10,-11,-11,-13,-14,-14,-16,-17,-16,-15,-15,
			-14,-14,-12,-13,-13,-12,-10,-10,-11,-10,-9,-7,-7,-6,-3,-2,0};
	private static final int[] EAST={2,2,3,5,6,6,8,10,10,11,11,9,8,7,8,8,10,
			10,12,13,14,15,14,12,12,11,9,9,10,8,6,5,4,3};

	static void paint(KingdomCanvas c) {
		if (!c.near(-17,36,15,69)) return;
		for (int z=Math.max(c.minZ,36);z<=Math.min(c.minZ+15,69);z++) {
			int lo=WEST[z-36],hi=EAST[z-36];
			for (int x=Math.max(c.minX,lo);x<=Math.min(c.minX+15,hi);x++)
				rock(c,x,z,Math.min(Math.min(x-lo,hi-x),Math.min(z-36,69-z)));
		}
		oak(c,-7,59,1,10);
		oak(c,7,55,-1,8);
		oak(c,-8,48,-1,11);
		oak(c,5,43,1,7);
		oak(c,4,64,1,7);
		tunnel(c);
		road(c);
	}

	private static int top(int x,int z) {
		double shoulder=8.8-Math.max(Math.abs(z-48)*1.07,Math.abs(x+2)*.72);
		double slope=Math.clamp((z-39)*.26,0,1)*Math.clamp((56-z)*.28,0,1);
		double rise=Math.max(0,shoulder+noise(x,z,5)*1.65)*slope;
		if (z<42 || z>54) rise*=Math.clamp((Math.abs(x)-2)*.36,0,1);
		return 136+(int)Math.round(rise);
	}

	private static void rock(KingdomCanvas c,int x,int z,int edge) {
		int top=top(x,z);
		double seam=noise(x+3,z,4);
		int spur=Math.max(0,7-Math.abs(x+5)-Math.abs(z-53)/2);
		int depth=Math.clamp(3+edge+(int)Math.round(2.3*seam)+spur,2,19);
		int bottom=136-depth;
		for (int y=bottom;y<top;y++) {
			double layer=y+seam*2+x*.37;
			c.put(x,y,z,y>=top-2?Blocks.DIRT:y==top-3?Blocks.ROOTED_DIRT:
					layer<124?Blocks.DEEPSLATE:layer<129?Blocks.TUFF:layer<132?Blocks.ANDESITE:Blocks.STONE);
		}
		c.put(x,top,z,seam<-.54?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		int seed=hash(x,z);
		if (edge<=1 && seed%4==0) c.put(x,bottom-1,z,Blocks.HANGING_ROOTS);
		if (seed%3==0 && Math.abs(x)>2)
			c.put(x,top+1,z,seed%21==0?Blocks.POPPY:seed%15==0?Blocks.AZURE_BLUET:Blocks.SHORT_GRASS);
	}

	private static void oak(KingdomCanvas c,int x,int z,int s,int h) {
		int y=top(x,z),fork=y+h-4;
		leaves(c,x+2*s,y+h+1,z,4);
		leaves(c,x+4*s,y+h-2,z-2,3);
		leaves(c,x-2*s,y+h-1,z+1,3);
		leaves(c,x,y+h-2,z+3,2);
		c.box(x,y,z,x,fork+3,z,Blocks.OAK_LOG);
		c.box(x+s,fork+2,z,x+2*s,y+h,z,Blocks.OAK_WOOD);
		c.line(x,fork,z,x+4*s,fork+2,z-2,Blocks.OAK_WOOD);
		c.line(x,fork+1,z,x-2*s,fork+3,z+1,Blocks.OAK_WOOD);
		c.line(x,fork,z,x,fork+2,z+3,Blocks.OAK_WOOD);
		for (int i=-1;i<=1;i++) {
			int a=x+i,b=i==0?z+1:z;
			c.box(a,Math.min(y,top(a,b)),b,a,y+(i==s?2:1),b,Blocks.OAK_WOOD);
		}
	}

	private static void leaves(KingdomCanvas c,int x,int y,int z,int r) {
		for (int i=-r;i<=r;i++) for (int k=-r;k<=r;k++) {
			int a=x+i,b=z+k;
			if (a< -17 || a>15 || b<36 || b>69) continue;
			double side=r*r+noise(a,b,3)*3-i*i-k*k;
			for (int j=-2;j<=3;j++) {
				if (side<j*j*1.6) continue;
				c.put(a,y+j,b,j>=1 && side>5?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
			}
		}
	}

	private static void tunnel(KingdomCanvas c) {
		c.box(-2,137,41,2,140,55,Blocks.AIR);
		for (int z=42;z<=54;z++) {
			boolean rib=z==42 || z==48 || z==54;
			c.box(-1,141,z,1,141,z,rib?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS);
			for (int side:new int[]{-1,1}) {
				int x=3*side;
				c.box(x,136,z,x,140,z,rib?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS);
				c.put(2*side,140,z,Blocks.STONE_BRICKS);
				if (rib) {
					c.box(2*side,137,z,2*side,139,z,Blocks.STONE_BRICKS);
					c.put(2*side,137,z,Blocks.CHISELED_STONE_BRICKS);
					c.put(x,141,z,Blocks.MOSSY_STONE_BRICK_SLAB);
					c.put(2*side,141,z,Blocks.STONE_BRICK_SLAB);
				} else if (z==45 || z==51) {
					c.put(x,138,z,Blocks.OCHRE_FROGLIGHT);
					c.box(2*side,137,z,2*side,139,z,Blocks.IRON_BARS);
				}
			}
			if (rib) {
				c.put(0,141,z,Blocks.CHISELED_STONE_BRICKS);
				c.put(0,142,z,Blocks.STONE_BRICK_SLAB);
			}
		}
		// Pilasters bitten down to unequal heights around the southern entrance.
		for (int x:new int[]{-3,3}) {
			c.box(x,136,55,x,x<0?139:138,55,Blocks.MOSSY_STONE_BRICKS);
			c.stair(x,x<0?140:139,55,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			c.put(x,137,56,Blocks.STONE_BRICK_SLAB);
		}
	}

	private static void road(KingdomCanvas c) {
		for (int z=36;z<=64;z++) {
			c.box(-1,137,z,1,139,z,Blocks.AIR);
			for (int x=-1;x<=1;x++) {
				double wear=noise(x+6,z,3);
				c.put(x,136,z,z==60 && x==0?Blocks.LODESTONE:z==60 || x==0 && Math.abs(z-60)==1?
						Blocks.POLISHED_ANDESITE:wear<-.25?Blocks.ANDESITE:wear>.3?
						Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
			}
		}
		for (int x:new int[]{-2,2}) {
			c.box(x,134,36,x,136,39,Blocks.STONE_BRICKS);
			c.put(x,137,36,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,138,36,Blocks.LANTERN);
		}
		for (int[] stain:new int[][]{{2,57},{3,57},{3,58},{-4,60},{-3,60},{-3,61}}) {
			int x=stain[0],z=stain[1];
			c.put(x,137,z,Blocks.CARPET.red());
		}
	}
}
