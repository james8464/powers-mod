package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Brooks, orchard banks and the line of shade between the residential streets and the palace. */
final class KingdomGardens {
	private KingdomGardens() {}

	static void plant(KingdomCanvas c) {
		if (!c.near(-85,-85,85,85)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.abs(x), b=Math.abs(z);
			if (a>85 || b>85 || a<8 || b<8) continue;
			boolean front = z>=67 && a>=45;
			if (!front && z>=-78 && !(z>76 && a>=10)) continue;
			int seed = hash(x+c.index*11,z);
			double bank = noise(x,z,8)+noise(x+7,z,4)*.3;
			boolean brook = c.index==4 || c.index==3 || c.index==6;
			double center = front ? 75 : z<0 ? -82 : 81;
			double width = front ? 4 : 1.6;
			double edge = Math.abs(z-center-noise(x,c.index*9,14)*width*.8) - width;
			// The waterline is below street level, with a gravel shelf along the shallow side.
			if (brook && edge<0 && a>15 && a<79 && (front ? a>49 : a<42 || z<0)) {
				c.put(x,-2,z,Blocks.GRAVEL);
				c.put(x,-1,z,edge<-.9 ? Blocks.WATER : Blocks.CLAY);
				c.put(x,0,z,Blocks.WATER);
				if (seed%18==0) c.put(x,1,z,Blocks.LILY_PAD);
				continue;
			}
			int h=front && bank>.15 && z>=69 && z<=83 && a>48 && a<83 ? (bank>.63 ? 2 : 1) : 0;
			c.box(x,0,z,x,h,z,bank<-.42 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if (seed%4==1) c.put(x,h+1,z,seed%20==1 ? flower(c.index) : Blocks.SHORT_GRASS);
			else if (seed%13==1 && bank<-.1) c.put(x,h+1,z,seed%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.AZALEA_LEAVES);
		}
		for (int s : CrownLandmarks.SIDES) {
			tree(c, s*57, 70, 10+s*2);
			tree(c, s*73, 82, 12+s);
			tree(c, s*33, 79, 9-s);
			tree(c, s*70, -79, 13+s*3);
			tree(c, s*41, -85, 11+s*2);
			tree(c, s*18, -79, 8+s);
		}
	}

	private static Block flower(int index) {
		return switch (index) {
			case 0 -> Blocks.POPPY;
			case 1 -> Blocks.ORANGE_TULIP;
			case 2 -> Blocks.DANDELION;
			case 3 -> Blocks.OXEYE_DAISY;
			case 4 -> Blocks.CORNFLOWER;
			case 5 -> Blocks.ALLIUM;
			default -> Blocks.PINK_TULIP;
		};
	}

	private static void tree(KingdomCanvas c,int x,int z,int h) {
		if (!c.near(x-8,z-8,x+8,z+8)) return;
		var trunk = c.index==6 ? Blocks.CHERRY_LOG : Blocks.OAK_LOG;
		c.put(x,0,z,Blocks.DIRT);
		c.box(x,1,z,x,h,z,trunk);
		int seed = hash(x,z);
		for (int i=0;i<5;i++) {
			double angle=seed%17 + i*2.4;
			int u = i==4 ? 0 : (int)Math.round(Math.cos(angle)*4);
			int v = i==4 ? 0 : (int)Math.round(Math.sin(angle)*4);
			int y = i==4 ? h+1 : h-4+i;
			c.line(x,y-2,z,x+u,y,z+v,trunk);
			c.line(x,y-1,z,x+u,y+1,z+v,trunk);
			crown(c,x+u,y+1,z+v,i);
		}
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int limb) {
		Block leaves = switch (c.index) {
			case 3 -> Blocks.JUNGLE_LEAVES;
			case 5 -> Blocks.FLOWERING_AZALEA_LEAVES;
			case 6 -> Blocks.CHERRY_LEAVES;
			default -> limb==3 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES;
		};
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			if (!c.near(x+i,z+j,x+i,z+j)) continue;
			int h = hash(x+i,z+j);
			int d = i*i + j*j + h%4;
			if (d>13) continue;
			int bottom = d<5 ? 1 : h%3-2;
			c.box(x+i,y+bottom,z+j,x+i,y+(d<9 ? 2 : 1),z+j,leaves);
			if (h%23==0 && c.index==0) c.put(x+i,y+bottom-1,z+j,Blocks.RED_MUSHROOM_BLOCK);
		}
	}
}
