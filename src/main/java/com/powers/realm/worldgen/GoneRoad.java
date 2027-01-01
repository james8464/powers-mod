package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.RiverWorks.ease;
import static com.powers.realm.worldgen.RiverWorks.surface;

/** A paved street outlasts the buildings on either side of it. */
final class GoneRoad {
	static final int X=151,Z=-18,PAST=-143,NORTH=-32;
	static final BlockPos TRADE=new BlockPos(0,90,-10);
	static final BlockPos REPORT=new BlockPos(0,99,-7);
	static final BlockPos CANDLE=new BlockPos(-5,99,6);

	private GoneRoad() {}

	static boolean plot(int x,int z) {
		return Math.abs(x-X)<=17 && Math.abs(z-Z+8)<=16
				|| Math.abs(x-PAST)<=25 && z>=NORTH-24 && z<=NORTH+44;
	}

	static int lane(int x) {
		return (int)Math.round(-40+9*ease((x-84)/11.)+28*ease((x-95)/31.)-4*ease((x-132)/13.)+16*ease((x-154)/21.));
	}

	private static int height(int x) {
		return 88+(int)Math.round(9*ease((x-93)/39.));
	}

	static double grade(int x,int z,double y) {
		if (x>=111) {
			y=RiverWorks.ledge(y,x-X,z-Z+8,17,16,97,21);
			double field=ease((x-111)/20.)*ease((191-x)/19.)*ease((37-Math.abs(z))/20.);
			y+=(97+noise(x,z,9)*1.7-y)*field;
		}
		if (plot(x,z)) return 97;
		int d=Math.abs(z-lane(x));
		double w=ease((x-82)/5.)*ease((189-x)/14.)*ease((12-d)/8.);
		return y+(height(x)-y)*w;
	}

	static void before(KingdomCanvas c) {
		var local=new KingdomCanvas(3,c.minX-PAST,c.minZ-NORTH,(x,y,z,b)->c.state(x+PAST,y,z+NORTH,b));
		LastHouse.paint(local);
		TwinShops.paint(new KingdomCanvas(3,c.minX-PAST,c.minZ-NORTH-22,(x,y,z,b)->c.state(x+PAST,y,z+NORTH+22,b)));
		for (int x=-25;x<=25;x++) for (int z=9;z<=13;z++) {
			int n=hash(x+X,z+Z);
			local.put(x,97,z,n%5==0?Blocks.COBBLESTONE:Blocks.STONE_BRICKS);
		}
		local.put(0,97,11,Blocks.LODESTONE);
		// Pumpkin beds survive on the sunny end of the street.
		for (int a:new int[]{-1,1}) {
			for (int x=17;x<=23;x++) for (int z=15;z<=19;z++) {
				int n=hash(x*a,z);
				local.put(a*x,97,z,z==17?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK);
				if (z==17) continue;
				if (x==17 || x==23 || z==19) local.put(a*x,98,z,Blocks.OAK_LEAVES);
				else if (n%3==0) local.put(a*x,98,z,Blocks.PUMPKIN);
				else local.put(a*x,98,z,n%4==1?Blocks.ALLIUM:Blocks.SHORT_GRASS);
			}
		}
		for (int x:new int[]{-21,-13,10,19}) {
			UnionRoad.tree(local,x,5,97,10+hash(x,5)%4,x==-21);
			for (int z=6;z<9;z++) local.put(x-2,98,z,z==7?Blocks.POPPY:Blocks.OAK_LEAVES);
			local.put(x,98,8,Blocks.STONE_BRICK_WALL);
			local.put(x,99,8,Blocks.LANTERN);
		}
	}

	static void paint(KingdomCanvas c) {
		if(c.near(X-17,Z-24,X+17,Z+8))
			LastHouse.paint(new KingdomCanvas(3,c.minX-X,c.minZ-Z,(x,y,z,b)->c.state(x+X,y,z+Z,b)));
		for(int x=Math.max(c.minX,84);x<=Math.min(178,c.minX+15);x++) {
			int centre=lane(x);
			for(int z=Math.max(c.minZ,centre-4);z<=Math.min(centre+4,c.minZ+15);z++) {
				if (plot(x,z)) continue;
				int n=hash(x,z),d=Math.abs(z-centre);
				if (d>2 && !(Math.abs(x-X)<=1 && z<=centre) && (d>3 || n%3!=0)) continue;
				int y=surface(x,z);
				c.box(x,y+1,z,x,y+3,z,Blocks.AIR);
				if (height(x)>height(x-1)) c.stair(x,y,z,Blocks.COBBLESTONE_STAIRS,Direction.EAST);
				else c.put(x,y,z,noise(x,z,5)+n%5*.08>.46?Blocks.MOSSY_COBBLESTONE:
						n%6==0?Blocks.CRACKED_STONE_BRICKS:n%3==0?Blocks.COBBLESTONE:Blocks.STONE_BRICKS);
			}
		}
		for(int x:new int[]{124,142,156,170}) {
			int z=lane(x)+6,y=surface(x,z);
			c.put(x,y+1,z,Blocks.MOSSY_STONE_BRICKS);
			if(x==156) {
				c.box(x,y+2,z,x,y+4,z,Blocks.DARK_OAK_FENCE);
				c.put(x,y+5,z,Blocks.LANTERN);
			} else c.put(x,y+2,z,Blocks.MOSS_CARPET);
		}
		c.put(X,97,Z+11,Blocks.LODESTONE);
		UnionRoad.tree(c,127,-21,surface(127,-21),16,false);
		UnionRoad.tree(c,136,9,surface(136,9),12,true);
		UnionRoad.tree(c,165,-9,surface(165,-9),14,false);
	}
}
