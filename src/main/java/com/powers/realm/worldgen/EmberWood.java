package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Heights relative to the lodge. Survey the root on either side of a chunk seam
 * from the same hill profile, so overhanging boughs need no neighbouring chunks. */
final class EmberWood {
	private EmberWood() {}

	private static int pool(int x,int z) {
		return (x-13)*(x-13)+2*(z-19)*(z-19);
	}

	private static int climb(int x) {
		return Math.clamp(-x/4,0,5);
	}

	static int bank(int x,int z) {
		int yard=Math.max(Math.abs(x)-14,Math.abs(z)-13);
		int path=Math.max(Math.abs(z-28)-2,-x-2);
		if(z>0) path=Math.min(path,Math.abs(x)-2);
		if(yard<=0 || path<=0) return 0;
		if(pool(x,z)<=40) return 2;
		double crest=4.6+noise(x+5,z,13)*3+noise(x,z,5)+Math.max(0,-z-12)*.22;
		if(x<0 && z>=15 && z<=24) {
			double flank=Math.max(0,Math.abs(z-19.5)-1.5)/4;
			crest=climb(x)+flank*(crest-climb(x));
		}
		return (int)Math.round(Math.min(crest,Math.min(yard,path)*.87));
	}

	static void verge(KingdomCanvas c,int u,int y,int v,int seed,double weather) {
		int x=u+70,z=v+322;
		if(Math.abs(x)<=14 && Math.abs(z)<=13) return;
		if(x<=-2 && x>=-21 && (z==19 || z==20)) {
			c.put(u,y,v,seed%3==0 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
			if(climb(x-1)>climb(x)) {
				c.put(u,y,v,Blocks.COBBLESTONE);
				c.stair(u,y+1,v,z==19 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS,Direction.WEST);
			}
			return;
		}
		int lip=pool(x,z);
		if(lip<=40) {
			double shore=lip+noise(u,v,2)*4;
			if(shore<17) {
				int depth=lip<6 ? 2 : 1;
				c.put(u,y-1-depth,v,seed%3==1 ? Blocks.CLAY : Blocks.GRAVEL);
				c.box(u,y-depth,v,u,y-1,v,Blocks.WATER);
				c.put(u,y,v,x==11 && z==20 ? Blocks.LILY_PAD : Blocks.AIR);
				return;
			}
			if(shore<22 && weather<0) {
				c.put(u,y,v,Blocks.GRAVEL);
				return;
			}
		}
		if(seed%7>=2+weather*2) return;
		if(seed%11==0 && Math.abs(x)>4 && Math.abs(z-28)>3) {
			var tuft=Blocks.TALL_GRASS.defaultBlockState();
			c.state(u,y+1,v,tuft);
			c.state(u,y+2,v,tuft.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
		} else c.put(u,y+1,v,seed%47==0 ? Blocks.OXEYE_DAISY : weather<-.28 ? Blocks.FERN : Blocks.SHORT_GRASS);
	}

	static void paint(KingdomCanvas c) {
		// The west stair threads a gap between two stands, facing the old oak on the bank.
		birch(c,-17,12,8); birch(c,-18,7,11); oak(c,-24,10,8,1);
		oak(c,-25,19,7,-1); birch(c,-21,24,9); oak(c,-13,26,7,-1);
		birch(c,-8,31,7); birch(c,-5,33,10);
		// Leave a view of the spring between the birches from the bend.
		birch(c,8,23,7); birch(c,17,12,9); oak(c,21,18,8,1);
		birch(c,23,23,7); birch(c,26,21,10); oak(c,18,33,8,-1);
		// The back ridge breaks above the gables in two uneven groups.
		oak(c,-19,-5,9,-1); birch(c,-24,-9,9); birch(c,-17,-14,10);
		oak(c,-10,-20,8,-1); oak(c,-3,-24,10,1); birch(c,1,-20,8);
		birch(c,12,-21,11); oak(c,18,-18,11,1); birch(c,24,-14,7);
		oak(c,22,-5,9,-1); birch(c,17,1,9); birch(c,24,4,10);
	}

	private static int ground(int x,int z) {
		return VaultRoad.rise(0,70-x)-10+bank(x,z);
	}

	private static void birch(KingdomCanvas c,int x,int z,int h) {
		if(!c.near(x-2,z-2,x+2,z+2)) return;
		int y=ground(x,z);
		crown(c,x,y+h,z,2,Blocks.BIRCH_LEAVES);
		c.box(x,y+1,z,x,y+h,z,Blocks.BIRCH_LOG);
	}

	private static void oak(KingdomCanvas c,int x,int z,int h,int side) {
		if(!c.near(x-5,z-4,x+5,z+4)) return;
		int y=ground(x,z), top=y+h;
		crown(c,x,top,z,3,Blocks.OAK_LEAVES);
		crown(c,x+side*3,top-1,z+1,2,Blocks.OAK_LEAVES);
		crown(c,x-side*2,top-2,z-2,2,Blocks.OAK_LEAVES);
		c.box(x,y+1,z,x,top,z,Blocks.OAK_LOG);
		c.box(x,top-3,z,x+side*3,top-3,z,Blocks.OAK_WOOD);
		c.box(x+side*3,top-3,z+1,x+side*3,top-1,z+1,Blocks.OAK_LOG);
		c.box(x,top-4,z,x,top-4,z-2,Blocks.OAK_WOOD);
		c.box(x,top-4,z-2,x-side*2,top-4,z-2,Blocks.OAK_WOOD);
		c.put(x-side*2,top-3,z-2,Blocks.OAK_LOG);
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r,Block leaves) {
		for(int i=-r;i<=r;i++) for(int j=-r;j<=r;j++) {
			int d=i*i+j*j, curl=hash(x+i,z+j);
			if(d>r*r+1 || d>r*r-1 && curl%5==0) continue;
			int top=d<=1 ? 2 : d<=r*r-2 ? 1 : 0;
			c.box(x+i,y-1-curl%2,z+j,x+i,y+top,z+j,leaves);
		}
	}
}
