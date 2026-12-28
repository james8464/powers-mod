package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_MANGROVE_WOOD;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The west wind has bent the oldest cherry over the reading hall.
 * The bookbinders hang paper lights at four forks over the public walk. */
final class IrisfallCherry extends CrownSculpture {
	private static final Block HEART = CHERRY_WOOD, BARK = DARK_OAK_WOOD;
	// The trunk first leans east to clear the porch, then turns across the ridge.
	// Each joint records east, elevation, south and stem radius.
	private static final int[][] LIMBS = {
			{62,7,36,7, 64,24,32,6, 58,44,26,6, 44,56,22,5, 39,75,15,4,
				26,86,9,4, 23,99,1,3, 10,108,-3,2, -2,116,-7,1},
			{61,8,35,5, 55,3,42,3, 44,1,46,1},
			{63,8,36,4, 70,3,39,3, 79,1,35,1},
			{63,10,34,5, 59,4,27,4, 48,1,23,1},
			{65,16,31,4, 69,5,23,3, 72,1,19,1},
			{61,36,29,4, 60,49,39,3, 46,55,48,2, 38,62,54,1},
			{60,48,39,2, 65,55,47,2, 65,65,54,1},
			{47,54,23,4, 60,67,17,4, 64,83,9,3, 59,97,2,1},
			{64,82,10,2, 71,86,19,1, 73,91,25,0},
			{61,72,14,2, 69,79,-1,2, 66,84,-13,1},
			{41,69,18,3, 28,76,31,3, 14,76,37,2, 5,84,43,1},
			{28,76,31,2, 33,89,42,1, 27,95,50,1},
			{15,76,37,1, 2,75,32,1, -9,79,33,0},
			{26,86,9,3, 4,89,3,3, -3,97,9,2, -22,101,10,2, -35,111,18,1},
			{-21,101,10,1, -38,99,5,1, -50,103,9,0},
			{-2,97,9,2, -2,101,24,1, -17,108,30,1},
			{22,99,1,2, 12,109,-20,2, -7,113,-27,1},
			{11,108,-2,2, 9,119,8,1, 17,125,13,0},
			{39,76,15,3, 44,91,10,2, 37,101,16,2, 38,112,18,1}
	};
	// The staggered crowns leave a window of open sky behind each fork.
	private static final int[][] FLOWERS = {
			{38,62,54,16,6,12}, {64,65,54,14,6,13}, {53,58,44,9,5,9},
			{59,97,2,17,8,13}, {71,91,25,12,5,13}, {66,84,-13,15,7,13},
			{5,84,43,14,6,11}, {-9,79,33,11,5,8}, {27,95,50,17,8,12},
			{-35,111,18,19,8,14}, {-50,103,9,16,6,11}, {-17,108,30,13,6,13},
			{-7,113,-27,20,8,13}, {-2,116,-7,21,10,18}, {17,125,13,16,8,12},
			{38,112,18,17,10,14}, {26,102,5,13,6,14}, {2,103,16,12,6,10}
	};

	IrisfallCherry(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-68,-42,85,70)) return;
		for (int[] joint : LIMBS) {
			for (int i=4;i<joint.length;i+=4) {
				int a=joint[i-4], b=joint[i-3], d=joint[i-2], r=joint[i-1];
				int x=joint[i], y=joint[i+1], z=joint[i+2], t=joint[i+3];
				taper(b<=46 ? BARK : HEART,a,b,d,r,x,y,z,t);
				if (r>=3) taper(b<=46 ? HEART : STRIPPED_CHERRY_WOOD,a,b,d+r-1,1,x,y,z+t-1,1);
			}
		}
		for (int[] p : FLOWERS) spray(p[0],p[1],p[2],p[3],p[4],p[5]);
		oval(CHERRY_LEAVES,-20,115,7,3,2,4);
		light(42,59,51,30);
		light(66,64,54,18);
		light(26,93,50,47);
		light(-11,80,33,61);
	}

	private void spray(int a,int b,int d,int w,int h,int depth) {
		if (!c.near(a-w,d-depth,a+w,d+depth)) return;
		for (int x=Math.max(a-w,c.minX);x<=Math.min(a+w,c.minX+15);x++) {
			for (int z=Math.max(d-depth,c.minZ);z<=Math.min(d+depth,c.minZ+15);z++) {
				double u=(x-a)/(double)w, v=(z-d)/(double)depth;
				double wash=noise(x+b,z,5);
				double profile=1-u*u-v*v+.35*wash+.17*noise(x,z+b,3);
				if (profile<.03) continue;
				int y=b+(int)Math.round(wash*2-u*1.6);
				double buds=noise(x-d,z+b,4);
				int top=Math.min(136,y+Math.max(1,(int)(Math.sqrt(profile)*h+buds*2.8)));
				int low=y-(int)(profile*h*.44);
				if (profile>.43) {
					c.box(x,low,z,x,y,z,DYED_TERRACOTTA.magenta());
					c.box(x,y+1,z,x,top-1,z,WOOL.pink());
				}
				c.box(x,top-1,z,x,top,z,buds>.47 && profile>.48 ? WOOL.pink() : CHERRY_LEAVES);
				if (profile>.43) {
					c.put(x,low,z,CHERRY_LEAVES);
					continue;
				}
				int seed=hash(x+b,z+d);
				double strand=noise(x+4,z+1,3);
				// Broken sprays and small islands of young foliage reveal the twisting limbs underneath.
				int drop=strand>.24 ? 4+seed%4+(int)(strand*11) : 1+seed%3;
				c.box(x,low-drop,z,x,top,z,CHERRY_LEAVES);
				if (buds<-.36 && profile>.18) c.box(x,low-1,z,x,y,z,net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES);
				if (drop>9 && seed%3==0) c.put(x,low-drop-1,z,STAINED_GLASS.pink());
				if (drop>8 && seed%11==0) c.put(x,low-drop,z,OCHRE_FROGLIGHT);
			}
		}
	}

	private void light(int x,int top,int z,int y) {
		if (!c.near(x-3,z-3,x+3,z+3)) return;
		c.box(x,y+4,z,x,top,z,IRON_CHAIN);
		for (int s : SIDES) {
			course(x,y+4*s,z,0,2,DARK_OAK_PLANKS);
			course(x,y+3*s,z,0,3,CHERRY_PLANKS);
			c.box(x+2*s,y-2,z,x+2*s,y+2,z,STRIPPED_MANGROVE_WOOD);
			c.box(x,y-2,z+2*s,x,y+2,z+2*s,STRIPPED_MANGROVE_WOOD);
		}
		for (int i=-2;i<=2;i++) course(x,y+i,z,0,1,OCHRE_FROGLIGHT);
		c.box(x,y-8,z,x,y-5,z,WOOL.magenta());
		c.put(x,y-6,z,GOLD_BLOCK);
	}
}
