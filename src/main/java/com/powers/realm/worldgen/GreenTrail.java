package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RiverWorks.ease;
import static com.powers.realm.worldgen.RiverWorks.surface;

/** The pack trail leaves the north road below its first step and follows the crater rim. */
final class GreenTrail {
	static final int X=83,Z=-56;
	private static final int[][] GROVE={
			{22,-51,13},{27,-48,17},{42,-52,12},{52,-47,16},
			{49,-68,19},{56,-64,13},{52,-77,14},{49,-84,18},{54,-88,12},
			{63,-96,17},{71,-98,14},{85,-95,20},{92,-96,13},{100,-99,16},
			{110,-86,17},{108,-73,14},{112,-67,19},{109,-59,15},{111,-47,13},
			{105,-35,18},{97,-29,14},{87,-30,12},{80,-27,16}
	};

	private GreenTrail() {}

	static boolean plot(int x,int z) {
		return x>=X-20 && x<=X+20 && z>=Z-32 && z<=Z+10;
	}

	static int lane(int x) {
		return (int)Math.round(-35-6*ease((x-9)/15.)+6*ease((x-24)/22.)-5*ease((x-56)/19.));
	}

	private static int level(int x) {
		return x<=66?86:x<=73?87:88;
	}

	static double grade(int x,int z,double y) {
		if (plot(x,z)) return 88;
		if (x>=41) y=RiverWorks.ledge(y,x-X,z-Z+11,20,21,88,21);
		int d=Math.max(Math.abs(z-lane(x)),x-X);
		if (d>9) return y;
		double cut=1-ease((d-2)/7.);
		return y+cut*(level(x)-y);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(X-20,Z-32,X+20,Z+10))
			GreenHollow.paint(new KingdomCanvas(3,c.minX-X,c.minZ-Z,
					(x,y,z,state)->c.state(X+x,y,Z+z,state)));
		for (int[] tree:GROVE) {
			int x=tree[0],z=tree[1];
			if (c.near(x-4,z-4,x+4,z+4)) birch(c,x,z,tree[2]);
		}
		if (!c.near(4,-46,86,-33)) return;
		for (int x=Math.max(4,c.minX);x<=Math.min(X+1,c.minX+15);x++) {
			int centre=lane(x),y=level(x);
			for (int z=centre-2;z<=centre+2;z++) {
				int n=hash(x,z);
				if (Math.abs(z-centre)==2 && n%7>2) continue;
				c.put(x,y+1,z,Blocks.AIR);
				c.put(x,y,z,n%9==0?Blocks.GRAVEL:n%5==2?Blocks.PACKED_MUD:Blocks.COARSE_DIRT);
				if (level(x+1)>y) c.stair(x,y+1,z,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.EAST);
			}
		}
		for (int x=X-1;x<=X+1;x++) for (int z=Z+11;z<=-40;z++) {
			c.put(x,88,z,Blocks.COARSE_DIRT);
			c.put(x,89,z,Blocks.AIR);
		}
		rail(c,21,28,-44);
		rail(c,45,54,-38);
		rail(c,74,80,-43);
	}

	private static void rail(KingdomCanvas c,int a,int b,int z) {
		if (!c.near(a,z,b,z)) return;
		var lot=new KingdomLot(c,0,0,0);
		int y=level(a);
		for (int x=a;x<=b;x++) {
			int ground=surface(x,z);
			if (ground>y) c.box(x,y+1,z,x,ground+1,z,Blocks.AIR);
			c.box(x,Math.min(ground,y),z,x,y,z,Blocks.MOSSY_COBBLESTONE);
			if (x==a || x==b || x==(a+b)/2) {
				c.put(x,y+1,z,Blocks.STRIPPED_SPRUCE_LOG);
				c.put(x,y+2,z,x==a?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
			} else lot.across(x,y+1,z,Blocks.SPRUCE_FENCE);
		}
	}

	private static void birch(KingdomCanvas c,int x,int z,int height) {
		int y=surface(x,z),top=y+height;
		int side=hash(x,z)%2==0?1:-1;
		for (int dx=-4;dx<=4;dx++) for (int dz=-4;dz<=4;dz++) {
			int n=hash(x+dx,z+dz);
			int r=dx*dx+dz*dz+n%4;
			if (r<=15) {
				int h=r<=4?3:r<=9?1:0;
				c.box(x+dx,top-1-n%3,z+dz,x+dx,top+h,z+dz,Blocks.BIRCH_LEAVES);
			}
			if ((dx-2*side)*(dx-2*side)+(dz+1)*(dz+1)<=4)
				c.box(x+dx,top-5,z+dz,x+dx,top-3,z+dz,Blocks.BIRCH_LEAVES);
			if (r>9 || n%5>1 || dx==0 && dz==0 || !c.near(x+dx,z+dz,x+dx,z+dz)) continue;
			int soil=surface(x+dx,z+dz);
			c.put(x+dx,soil,z+dz,Blocks.MOSS_BLOCK);
			c.put(x+dx,soil+1,z+dz,n%13==0?Blocks.LILY_OF_THE_VALLEY:Blocks.FERN);
		}
		c.box(x,y-1,z,x,top,z,Blocks.BIRCH_LOG);
		c.box(x,top-6,z,x+side,top-6,z,Blocks.BIRCH_WOOD);
		c.box(x+side,top-6,z-1,x+2*side,top-5,z-1,Blocks.BIRCH_WOOD);
	}
}
