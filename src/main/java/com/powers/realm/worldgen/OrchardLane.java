package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The white lane is worn at both turns. A little spout serves passers-by
 * beneath the red poplars. A rack of drying cloth screens the south garden. */
final class OrchardLane {
	private OrchardLane() {}

	static void paint(KingdomCanvas c) {
		for (int x=Math.max(-27,c.minX);x<=Math.min(27,c.minX+15);x++)
			for (int z=Math.max(-35,c.minZ);z<=Math.min(35,c.minZ+15);z++) {
				int seed=hash(x,z),side=Math.abs(x);
				boolean road=z>=-11 && side<=2 || x<0 && Math.abs(z+5)<=2;
				boolean walk=x>=-6 && x<=0 && Math.abs(z-13)<=1
						|| x>=0 && x<=6 && Math.abs(z-16)<=1;
				if (road || walk) {
					boolean curb=road && (side==2 && (x>0 || Math.abs(z+5)>2)
							|| x< -2 && Math.abs(z+5)==2);
					c.put(x,0,z,curb ? Blocks.POLISHED_ANDESITE : seed%8==1 ?
							Blocks.SMOOTH_STONE : Blocks.POLISHED_DIORITE);
				} else if (free(x,z) && seed%3==0)
					c.put(x,1,z,seed%13==0 ? Blocks.POPPY : seed%11==1 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS);
			}
		orchard(c,-23,-13,8,1);
		orchard(c,21,-2,10,-1);
		orchard(c,-6,3,7,1);
		orchard(c,5,27,7,-1);
		orchard(c,-22,30,8,1);
		orchard(c,22,31,7,-1);
		for (int x : new int[]{-10,11}) {
			c.box(x,1,-9,x,1,-8,Blocks.AZALEA_LEAVES);
			c.put(x,2,-9,Blocks.FLOWERING_AZALEA_LEAVES);
			c.put(x,1,-7,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,2,-7,Blocks.LANTERN);
		}
		basin(new KingdomLot(c,6,5,1));
		for (int z : new int[]{8,22}) {
			lamp(c,-4,z);
			lamp(c,4,z-1);
		}
		for (int x=-17;x<=-9;x++) {
			if (x== -17 || x== -9) c.box(x,1,31,x,4,31,Blocks.STRIPPED_SPRUCE_LOG);
			else {
				new KingdomLot(c,0,0,0).across(x,4,31,Blocks.DARK_OAK_FENCE);
				if (x%3!=0) c.box(x,2,31,x,3,31,x< -12 ? Blocks.WOOL.red() : Blocks.WOOL.orange());
			}
		}
	}

	private static boolean free(int x,int z) {
		if (Math.abs(x)<4 || Math.abs(z+5)<=3) return false;
		if (z< -8) return Math.abs(x)>21 || z< -32;
		return z<2 || z>=30 || Math.abs(x)>23;
	}

	private static void orchard(KingdomCanvas c,int x,int z,int height,int lean) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		for (int i=-1;i<=1;i++) {
			int u=x+(i==0 ? 0 : lean*2), v=z+i*2, y=height-Math.abs(i)*2;
			for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {
				int r=dx*dx+dz*dz;
				if (r>5) continue;
				int seed=hash(u+dx,v+dz);
				c.box(u+dx,y-1,v+dz,u+dx,y+(r<=2 ? 1 : 0),v+dz,
						seed%4==1 ? Blocks.ORANGE_POPLAR_LEAVES : Blocks.RED_POPLAR_LEAVES);
				if (seed%8==2) c.put(u+dx,y-2,v+dz,Blocks.RED_POPLAR_LEAVES);
			}
			c.line(x,height-4,z,u,y,v,Blocks.DARK_OAK_WOOD);
		}
		c.put(x,0,z,Blocks.ROOTED_DIRT);
		c.box(x,1,z,x,height-1,z,Blocks.DARK_OAK_LOG);
		c.put(x,1,z+1,Blocks.AZALEA_LEAVES);
		c.put(x+lean,1,z+1,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void lamp(KingdomCanvas c,int x,int z) {
		c.put(x,1,z,Blocks.COBBLESTONE);
		c.box(x,2,z,x,4,z,Blocks.DARK_OAK_FENCE);
		c.put(x,5,z,Blocks.OCHRE_FROGLIGHT);
		c.put(x,6,z,Blocks.DARK_OAK_SLAB);
		for (int i=0;i<4;i++) new KingdomLot(c,x,z,i).shutter(0,5,1,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void basin(KingdomLot p) {
		p.box(-2,1,-1,2,1,1,Blocks.STONE_BRICKS);
		p.box(-1,1,0,1,1,0,Blocks.WATER);
		p.box(-1,2,-1,1,3,-1,Blocks.POLISHED_ANDESITE);
		p.put(0,3,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,4,-1,Blocks.LANTERN);
		for (int i : new int[]{-2,2}) p.put(i,2,0,Blocks.POTTED_POPPY);
	}
}
