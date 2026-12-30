package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SeaVault.BONE;
import static com.powers.realm.worldgen.SeaVault.COPPER;
import static com.powers.realm.worldgen.SeaVault.DARK;
import static com.powers.realm.worldgen.SeaVault.LIGHT;
import static com.powers.realm.worldgen.SeaVault.SEA;
import static com.powers.realm.worldgen.SeaVault.SEAL;
import static com.powers.realm.worldgen.SeaVault.SIDES;
import static com.powers.realm.worldgen.SeaVault.TIDE;
import static com.powers.realm.worldgen.SeaVault.WHITE;

/** The twin stairs carry the dotted threshold line around an open channel.
 * There is room to swim behind the main curtain and climb out at the sill. */
final class SeaCascade {
	private SeaCascade() {}

	private static final Block INK=Blocks.POLISHED_BLACKSTONE;
	private static final Block PEARL=Blocks.SMOOTH_QUARTZ;
	private static final Block RIND=Blocks.POLISHED_TUFF;
	private static final Block ICE=Blocks.PACKED_ICE;
	private static final Block BLUE=Blocks.BLUE_ICE;
	private static final Block STONE=Blocks.TUFF_BRICKS;
	private static final int[] SPRING={
			// The underside of each bay is drawn separately. As the stairs
			// descend, the high point slips back towards the upper pier.
			6,9,14,18,20,21,21,20,18,14,9,6,      // 65..76
			10,15,18,20,21,20,19,18,17,15,12,8,5, // 77..89
			7,10,13,14,14,13,12,11,9,6,4,         // 90..100
			5,7,8,8,8,7,6,5,4,3,2                 // 101..111
	};

	static void paint(KingdomCanvas c) {
		if (!c.near(-15,60,15,128)) return;
		if (c.near(-13,109,13,128)) quay(c);
		for (int s:SIDES) {
			if (c.near(Math.min(4*s,15*s),61,Math.max(4*s,15*s),114)) {
				stairway(c,s);
				piers(c,s);
				ice(c,s);
			}
		}
		if (c.near(-12,60,12,73)) sill(c);
	}

	private static int height(int z) {
		if (z<=79) return 26;
		if (z<=85) return 105-z;
		if (z<=92) return 19;
		if (z<=97) return 111-z;
		if (z<=103) return 13;
		if (z<=108) return 116-z;
		if (z<=119) return 7;
		return Math.max(1,126-z);
	}

	private static boolean rising(int z) {
		return z>=79 && z<=85 || z>=92 && z<=97 || z>=103 && z<=108 || z>=119 && z<=124 || z==127;
	}

	private static void paving(KingdomCanvas c,int x,int z,int lane) {
		int y=height(z);
		boolean dot=lane==0 && (z&1)==0;
		if (rising(z)) {
			Block b=dot ? Blocks.SMOOTH_QUARTZ_STAIRS : lane<=1 ? Blocks.POLISHED_BLACKSTONE_STAIRS : Blocks.POLISHED_TUFF_STAIRS;
			c.stair(x,y,z,b,Direction.NORTH);
		} else c.put(x,y,z,dot ? PEARL : lane<=1 ? INK : RIND);
	}

	private static void quay(KingdomCanvas c) {
		// A flush stone landing at the waterline gives swimmers sure
		// footing before the first rise. Boats can draw alongside it.
		c.box(-2,0,128,2,0,128,DARK);
		c.put(0,0,128,PEARL);
		for (int z=115;z<=127;z++) {
			int w=z>117 ? 3 : 3+(118-z);
			int y=height(z);
			for (int x=-w;x<=w;x++) {
				int u=Math.abs(x);
				c.put(x,y-1,z,u==w ? SEA : DARK);
				if (u<=2) paving(c,x,z,u);
				else c.put(x,y,z,u==w ? DARK : RIND);
				if (y>1) c.put(x,y-2,z,u==w ? WHITE : STONE);
			}
		}
		for (int s:SIDES) {
			int x=3*s;
			for (int z=119;z<=124;z++)
				c.stair(x,height(z)+1,z,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
			c.box(x,-9,125,x,1,126,STONE);
			c.put(x,1,125,SEAL);
			c.put(x,2,125,LIGHT);
			c.put(x,3,125,Blocks.DARK_PRISMARINE_SLAB);
			c.put(x,2,126,Blocks.POLISHED_CALCITE_SLAB);
			c.box(x,-9,119,x,5,120,STONE);
			c.box(x-1,0,119,x+1,1,120,DARK);
			c.put(x,2,120,SEA);
			c.put(x,3,120,BONE);
			c.put(x,4,120,SEA);
			c.put(x,5,120,WHITE);
			c.put(x,6,120,DARK);
			c.put(x,5,119,COPPER);
			c.put(x,8,118,Blocks.PRISMARINE_BRICK_SLAB);
		}

		// A short crosswalk. The black stripe on the landing forks into
		// two white arrows, like the tail of the ray beneath the vault.
		for (int z=109;z<=114;z++) {
			for (int x=-12;x<=12;x++) {
				int u=Math.abs(x);
				c.put(x,5,z,u==12 ? WHITE : STONE);
				c.put(x,6,z,DARK);
				boolean band=z>=110 && z<=112 && u<=10 || u>=8 && u<=10 && z<=111 || u<=1 && z>=112;
				boolean dot=z==111 && u%2==0 && u<9 || u==0 && z==114 || u==9 && z==110;
				c.put(x,7,z,dot ? PEARL : band ? INK : z==109 || z==114 ? DARK : RIND);
				if (z==109 && u<=5) c.put(x,8,z,u==5 ? SEAL : Blocks.DARK_PRISMARINE_SLAB);
			}
		}
		for (int x=-4;x<=4;x++) {
			int u=Math.abs(x),y=u<2 ? 4 : u==2 ? 3 : u==3 ? 2 : 1;
			c.box(x,y,109,x,4,110,DARK);
			c.put(x,y,109,u==0 ? LIGHT : WHITE);
		}
		for (int s:SIDES) {
			c.box(5*s,-9,109,6*s,5,110,STONE);
			c.box(5*s,-1,109,6*s,1,110,SEA);
			c.put(5*s,2,109,BONE);
			c.put(5*s,3,109,COPPER);
			c.put(5*s,4,109,WHITE);
			c.put(5*s,9,109,LIGHT);
			c.put(5*s,10,109,Blocks.DARK_PRISMARINE_SLAB);
			c.box(7*s,8,114,11*s,8,114,Blocks.PRISMARINE_BRICK_SLAB);
			c.put(9*s,7,113,SEAL);
		}
	}

	private static void stairway(KingdomCanvas c,int s) {
		var p=new KingdomLot(c,0,0,0);
		for (int z=Math.max(65,c.minZ);z<=Math.min(111,c.minZ+15);z++) {
			int y=height(z),i=z-65,low=SPRING[i];
			int before=i==0 ? low : SPRING[i-1], after=i==SPRING.length-1 ? low : SPRING[i+1];
			int end=Math.min(y-2,Math.max(low,Math.max(before,after)));
			for (int u=6;u<=12;u++) {
				int x=u*s,lane=Math.abs(u-9);
				if (x<c.minX || x>c.minX+15) continue;
				if (lane==3) {
					if (z>108) continue;
					c.box(x,y-2,z,x,y,z,DARK);
					c.put(x,y-1,z,SEA);
					if (z<67) continue;
					if (rising(z)) c.stair(x,y+1,z,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
					else c.put(x,y+1,z,Blocks.PRISMARINE_BRICK_SLAB);
				} else {
					if (z<=108) paving(c,x,z,lane);
					c.box(x,low,z,x,y-1,z,lane==2 ? DARK : STONE);
					if (lane==2) {
						c.box(x,low,z,x,end,z,WHITE);
						c.put(x,y-2,z,COPPER);
						if (low<end)
							p.corbel(x,low-1,z,Blocks.POLISHED_CALCITE_STAIRS,before<after ? Direction.NORTH : Direction.SOUTH);
					}
				}
			}
			if (z==70 || z==81 || z==93 || z==105) {
				c.box(7*s,low,z,11*s,low,z,SEA);
				c.put(9*s,low,z,LIGHT);
				c.put(9*s,low-1,z,TIDE);
			}
		}
	}

	private static void piers(KingdomCanvas c,int s) {
		for (int z:new int[]{65,76,89,100,111}) {
			int h=height(z),x=9*s;
			if (!c.near(x-5,z-3,x+5,z+3)) continue;
			c.box(x-2,-9,z-2,x+2,-7,z+2,Blocks.COBBLED_DEEPSLATE);
			c.box(x-2,-6,z-1,x+2,-5,z+1,DARK);
			c.box(x-1,-6,z-2,x+1,-5,z+2,Blocks.PRISMARINE);
			c.box(x-1,-4,z-1,x+1,h-3,z+1,STONE);
			c.box(x-1,-1,z-1,x+1,1,z+1,Blocks.MOSSY_STONE_BRICKS);
			c.box(x-1,2,z-1,x+1,2,z+1,COPPER);
			for (int face:SIDES) {
				int a=x+face*2;
				c.box(a,-4,z,a,h-3,z,DARK);
				c.box(a,-3,z-1,a,-1,z+1,SEA);
				c.put(a,-2,z,LIGHT);
				c.put(a,1,z,RIND);
				c.put(a,2,z,SEAL);
				c.box(a,3,z,a,h-4,z,BONE);
				c.put(a,h-3,z,SEA);
				c.box(x+face*3,h-5,z,x+face*3,h-3,z,DARK);
				c.put(x+face*3,h-4,z,SEAL);
				if (h>10) {
					c.put(a,6,z,DARK);
					c.put(a,7,z,LIGHT);
					c.put(a,8,z,SEA);
				}
			}
			if (z==65) continue;
			// The aisle looks out through the space between these lamps.
			for (int u:new int[]{6,12}) {
				if (u==6 && z==111) continue;
				int a=s*u;
				c.put(a,h,z,DARK);
				c.put(a,h+1,z,SEAL);
				c.put(a,h+2,z,LIGHT);
				c.put(a,h+3,z,Blocks.DARK_PRISMARINE_SLAB);
			}
			c.put(7*s,h,z,COPPER);
			c.put(11*s,h,z,COPPER);
		}
	}

	// Stranded ice grows out of the breakwaters. The first two high
	// splinters bend away from the crown. Their chipped edges are different
	// on opposite banks. Leave a gap between them for the view out to sea.
	private static void ice(KingdomCanvas c,int s) {
		int x=13*s;
		c.box(x,23,65,x,25,67,DARK);
		c.box(x,25,65,x,29,65,BLUE);
		c.box(12*s,26,64,12*s,30,65,SEA);
		c.put(12*s,30,65,LIGHT);
		c.put(12*s,31,65,Blocks.POLISHED_CALCITE_SLAB);
		c.put(x,30,65,ICE);
		c.box(12*s,26,66,x,28,66,ICE);
		c.put(x,29,66,BLUE);
		c.put(12*s,27,67,SEAL);

		int tip=s<0 ? 37 : 35;
		c.box(x,23,74,x,26,78,DARK);
		c.box(x,27,74,x,29,77,ICE);
		c.box(x,27,78,x,28,79,BLUE);
		c.box(x,29,75,x,tip-4,76,BLUE);
		c.box(x,tip-4,76,x,tip-2,77,ICE);
		c.box(x,tip-2,77,x,tip,77,BLUE);
		c.put(x,tip+1,77,Blocks.POLISHED_CALCITE_SLAB);
		c.box(14*s,27,76,14*s,tip-3,76,ICE);
		c.box(14*s,tip-3,77,14*s,tip-1,77,ICE);
		c.box(14*s,25,75,14*s,27,77,BLUE);
		c.box(15*s,26,76,15*s,tip-6,76,BLUE);
		c.put(15*s,tip-5,76,LIGHT);
		c.put(15*s,tip-4,76,ICE);
		c.box(x,30,73,x,32,74,ICE);
		c.box(x,29,73,x,31,73,BLUE);
		c.box(x,27,73,x,29,73,ICE);
		c.put(x,31,72,ICE);
		if (s<0) {
			c.put(x,32,72,BLUE);
			c.put(x,33,72,ICE);
		}
		c.box(12*s,27,75,12*s,30,75,BONE);
		c.put(12*s,31,75,WHITE);
		c.put(x,31,77,LIGHT);
		c.put(x,30,78,COPPER);
		c.put(x,29,78,ICE);
		c.put(x,28,79,ICE);

		// A detached, leaning sabre of blue ice sits out in the tide.
		int z=s>0 ? 82 : 84;
		c.box(13*s,-9,z-1,15*s,0,z+1,Blocks.PRISMARINE);
		c.box(13*s,-2,z-1,14*s,5,z+1,BLUE);
		c.box(15*s,1,z,15*s,4,z,ICE);
		c.box(14*s,6,z-1,14*s,11,z,ICE);
		c.box(15*s,6,z,15*s,8,z,BLUE);
		c.box(14*s,10,z-2,14*s,13,z-1,BLUE);
		c.put(14*s,14,z-2,ICE);
		c.box(13*s,6,z+1,13*s,7,z+1,ICE);
		c.put(13*s,4,z+1,LIGHT);
		c.box(15*s,4,z+1,15*s,7,z+1,ICE);
		c.put(14*s,2,z+2,BLUE);
		c.put(14*s,1,z+2,ICE);
		c.box(13*s,0,z-2,13*s,1,z-2,ICE);
		c.box(13*s,-4,z-2,13*s,-1,z-2,BLUE);

		// Two shorter crystals are held by bronze bands at the landings.
		c.box(x,17,88,x,20,90,DARK);
		c.box(x,19,87,x,21,88,ICE);
		c.box(x,21,88,x,25,89,BLUE);
		c.box(x,25,89,x,27,89,ICE);
		c.box(14*s,20,89,14*s,24,89,ICE);
		c.box(14*s,20,90,14*s,22,90,BLUE);
		c.put(14*s,21,89,SEAL);
		c.put(x,22,90,ICE);
		c.box(x,21,90,x,21,91,COPPER);
		c.put(x,20,91,BLUE);
		c.box(x,11,99,x,14,101,DARK);
		c.box(x,14,100,x,16,101,BLUE);
		c.box(14*s,14,100,14*s,15,100,ICE);
		c.put(x,17,101,ICE);
		c.put(x,18,101,Blocks.POLISHED_CALCITE_SLAB);
		c.put(x,14,102,SEAL);
		c.put(x,13,102,COPPER);
		c.put(x,12,102,SEA);
	}

	private static void sill(KingdomCanvas c) {
		// The circle at the gate leaves only a single square at its south
		// pole. Cheeks of stone on that row widen the walk to five blocks.
		for (int z=60;z<=66;z++) {
			int w=z==63 ? 11 : Math.min(12,4+2*(z-60));
			for (int x=-w;x<=w;x++) {
				if (z==60 && x==0) continue;
				int u=Math.abs(x);
				c.put(x,24,z,u==w ? WHITE : DARK);
				c.put(x,25,z,u==w ? SEA : STONE);
				boolean across=z>=63 && z<=65 && u<=10;
				boolean dot=u==0 && z%2==0 || z==64 && u%2==0 && u<9 || u==9 && z==66;
				c.put(x,26,z,dot ? PEARL : u<=1 || across || u>=8 && u<=10 ? INK : u==w ? DARK : RIND);
				if (u==w && z<=63) c.put(x,27,z,Blocks.PRISMARINE_BRICK_SLAB);
			}
		}
		var p=new KingdomLot(c,0,0,0);
		for (int s:SIDES) {
			c.put(3*s,27,60,DARK);
			c.put(3*s,28,60,SEAL);
			c.put(3*s,29,60,LIGHT);
			c.put(3*s,30,60,Blocks.DARK_PRISMARINE_SLAB);
			c.put(5*s,27,61,Blocks.DARK_PRISMARINE_SLAB);
			c.put(7*s,27,62,Blocks.DARK_PRISMARINE_SLAB);
			cheek(c,s);
			spill(p,5*s,24,70);
		}
		// A pale, scalloped lip. The swimmer can step out to the north.
		for (int x=-2;x<=2;x++) {
			c.put(x,26,68,x==0 ? LIGHT : SEA);
			c.put(x,27,68,x==0 ? SEAL : Blocks.PRISMARINE_BRICK_SLAB);
			spill(p,x,26,67);
		}
		c.put(0,28,68,Blocks.POLISHED_CALCITE_SLAB);
	}

	private static void cheek(KingdomCanvas c,int s) {
		int x=4*s;
		c.box(x,-9,65,x,-5,67,Blocks.COBBLED_DEEPSLATE);
		c.box(x,-4,65,x,1,66,DARK);
		c.box(x,2,65,x,22,66,SEA);
		c.box(x,3,66,x,20,66,BLUE);
		c.box(x,18,65,x,25,65,BONE);
		c.box(x,21,66,x,25,68,ICE);
		c.box(x,22,68,x,24,70,BLUE);
		c.put(x,23,67,LIGHT);
		c.put(x,24,67,DARK);
		c.box(3*s,26,67,6*s,26,68,DARK);
		c.box(3*s,19,67,3*s,25,67,ICE);
		c.box(3*s,17,67,3*s,19,67,BLUE);
		c.put(3*s,16,67,LIGHT);
		c.put(3*s,15,67,TIDE);
		c.put(3*s,25,68,SEA);
		c.put(3*s,27,68,SEAL);

		// The side stream emerges two courses lower from a separate
		// stone mouth. Neither stream lands on a stair or a solid block.
		c.box(5*s,23,68,5*s,25,69,SEA);
		c.box(4*s,24,69,4*s,25,71,DARK);
		c.box(6*s,24,69,6*s,25,71,DARK);
		c.box(5*s,24,71,5*s,25,71,WHITE);
		c.put(5*s,25,70,DARK);
		c.put(5*s,26,70,COPPER);
		c.put(5*s,26,71,SEAL);
		c.put(5*s,27,71,Blocks.DARK_PRISMARINE_SLAB);
		c.put(4*s,26,69,SEA);
		c.put(4*s,25,70,LIGHT);
		c.put(4*s,26,70,ICE);
		c.put(4*s,27,70,BLUE);
		c.put(4*s,25,71,ICE);
		c.put(4*s,24,71,BLUE);
		c.put(4*s,23,71,TIDE);
		c.put(6*s,23,71,COPPER);
		c.put(6*s,22,71,SEA);
	}

	// A single surrounded source per strand. All cells below it already
	// match vanilla falling water, down to the existing lake at y=0.
	private static void spill(KingdomLot p,int x,int y,int z) {
		p.put(x,y,z,Blocks.WATER);
		for (int i=1;i<y;i++) p.fallingWater(x,i,z);
	}
}
