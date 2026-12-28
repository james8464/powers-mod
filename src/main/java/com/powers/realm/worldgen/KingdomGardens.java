package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Brooks, orchard banks and the line of shade between the residential streets and the palace. */
final class KingdomGardens {
	private KingdomGardens() {}

	static void plant(KingdomCanvas c) {
		if (!c.near(-85,-85,85,85)) return;
		// The western chapel and seed library, and the two eastern wings, open here.
		// Garden planting runs after the palace, so carry the paths over the brooks.
		int path=switch(c.index) {
			case 2 -> -61;
			case 3 -> -57;
			case 5 -> 53;
			case 6 -> 51;
			default -> 0;
		};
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
			if (path!=0 && z>=67 && Math.abs(x-path)<=4) {
				int d=Math.abs(x-path);
				if (brook && edge<0) {
					c.put(x,-2,z,Blocks.GRAVEL);
					c.put(x,-1,z,Blocks.WATER);
				}
				c.put(x,0,z,d>=3 ? c.base : c.index==2 ? Blocks.SMOOTH_QUARTZ : c.timber);
				if (d==3 && z>=72 && z<=81) {
					boolean lamp=z==72 || z==81;
					c.put(x,1,z,lamp?c.trim:Blocks.DARK_OAK_FENCE);
					if (lamp) c.put(x,2,z,Blocks.LANTERN);
				}
				continue;
			}
			if (brook && edge<0 && a>15 && a<79 && (front ? a>49 : a<42 || z<0)) {
				c.put(x,-2,z,Blocks.GRAVEL);
				c.put(x,-1,z,edge<-.9 ? Blocks.WATER : Blocks.CLAY);
				c.put(x,0,z,Blocks.WATER);
				if (seed%18==0) c.put(x,1,z,Blocks.LILY_PAD);
				continue;
			}
			int h=grade(c.index,x,z,path,bank,edge);
			if (h>0) {
				c.box(x,0,z,x,h-1,z,h<3 ? Blocks.DIRT : c.index==5?Blocks.DEEPSLATE:Blocks.TUFF);
				if (h>=3) c.put(x,h-1,z,c.index==2?Blocks.SANDSTONE:Blocks.ANDESITE);
			}
			c.put(x,h,z,c.index==5 && h>3?Blocks.SNOW_BLOCK:bank<-.42?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (seed%4==1) c.put(x,h+1,z,seed%20==1 ? flower(c.index) : Blocks.SHORT_GRASS);
			else if (seed%13==1 && bank<-.1) c.put(x,h+1,z,seed%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.AZALEA_LEAVES);
		}
		for (int s : CrownLandmarks.SIDES) {
			if (Integer.signum(path)!=s) tree(c,s*57,70,10+s*2);
			else tree(c,s*78,70,10+s*2);
			tree(c, s*73, 82, 12+s);
			tree(c,s*30,77,10-s);
			tree(c, s*70, -79, 13+s*3);
			tree(c, s*41, -85, 11+s*2);
			tree(c, s*18, -79, 8+s);
			overlook(c,s);
		}
	}

	static Block flower(int index) {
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

	// Long folds follow the water rather than the chunk edge. Shoulders taper off at
	// the roads, at the pedestrian bridges and at the base of the palace wing steps.
	private static int grade(int city,int x,int z,int path,double bank,double edge) {
		int a=Math.abs(x);
		if (a<12 || a>84 || z<0 && z>=-78 || z>0 && z<(a>=45?67:77)) return 0;
		boolean wet=city==4 || city==3 || city==6;
		int road=Math.min(85-a,85-Math.abs(z));
		if (path!=0 && z>=67) road=Math.min(road,Math.abs(x-path)-4);
		if (road<=0) return 0;
		double bend=noise(x+19*city,z,14);
		double along=1.8+1.1*bank+1.35*bend;
		if (a>=45 && z>0) {
			double arc=(a-65)/17.0;
			double lip=71+3*arc*arc+2.5*bend;
			double spine=Math.max(0,1-Math.abs(z-lip)/10);
			along=2.1+spine*(4.7+2.8*bend)+1.4*bank;
			road=Math.min(road,Math.min(a-44,z-66));
			if (city==0 || city==1) road=Math.min(road,Math.max(0,Math.abs(a-64)-5));
		}
		if (wet) along=Math.min(along,Math.max(0,edge)*1.25);
		return Math.clamp((int)Math.round(along),0,road);
	}

	private static void overlook(KingdomCanvas c,int side) {
		if (!c.near(side<0?-44:11,76,side<0?-11:44,85)) return;
		// A shallow bow in plan, with a broad stair at both ends. Clear the deck after
		// growing the trees. The water side remains open under the span between piers.
		int rise=3+Math.floorMod(c.index*2+side,4);
		boolean span=c.index==3 || c.index==4 || c.index==6;
		Block tread=c.index==1 || c.index==2 ? Blocks.SANDSTONE_STAIRS :
				c.index==5 ? Blocks.POLISHED_TUFF_STAIRS : span?Blocks.SPRUCE_STAIRS:Blocks.STONE_BRICK_STAIRS;
		Block floor=c.index==1 || c.index==2 ? Blocks.SMOOTH_SANDSTONE :
				c.index==5 ? Blocks.POLISHED_TUFF : span?Blocks.SPRUCE_PLANKS:Blocks.STONE_BRICKS;
		for(int a=11;a<=44;a++) {
			int x=a*side, d=Math.min(a-11,44-a);
			int z=79+Math.min(3,d/4), h=Math.min(d,rise);
			Direction up=(a<28)==(side>0)?Direction.EAST:Direction.WEST;
			for(int j=-3;j<=3;j++) {
				int v=z+j;
				boolean edge=Math.abs(j)==3;
				boolean pier=a==21 || a==33 || d<=rise+1;
				if (!span || pier || h<=1) c.box(x,0,v,x,h,v,c.base);
				else {
					c.box(x,1,v,x,h-1,v,Blocks.AIR);
					c.put(x,h-1,v,c.timber);
					if(Math.abs(a-21)==1 || Math.abs(a-33)==1)c.put(x,h-2,v,c.base);
				}
				c.box(x,h+1,v,x,h+4,v,Blocks.AIR);
				if(edge) {
					c.put(x,h,v,c.trim);
					if (h>1) {
						boolean lamp=a==21 || a==33;
						c.put(x,h+1,v,lamp?c.base:Blocks.DARK_OAK_FENCE);
						if(lamp)c.put(x,h+2,v,Blocks.LANTERN);
					}
				} else if(d>0 && d<=rise) c.stair(x,h,v,tread,up);
				else c.put(x,h,v,j==-2 || j==2?c.trim:floor);
			}
		}
	}
	private static void tree(KingdomCanvas c,int x,int z,int h) {
		if (!c.near(x-8,z-8,x+8,z+8)) return;
		if (z>0 && Math.abs(x)>=45) h+=3;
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
