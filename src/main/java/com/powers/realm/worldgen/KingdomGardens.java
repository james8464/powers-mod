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
			double relief=Quarry.relief(c.index,x,z);
			double edge=shore(x,z,c.index,relief);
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
				int depth=edge< -1.9 && relief<.04?3:edge<-.85?2:1;
				c.put(x,-depth,z,depth==1?Blocks.CLAY:depth==2?Blocks.GRAVEL:Blocks.ANDESITE);
				c.box(x,1-depth,z,x,0,z,Blocks.WATER);
				if (depth==1 && seed%9==0) c.put(x,1,z,Blocks.LILY_PAD);
				continue;
			}
			int h=grade(c.index,x,z,path,bank,edge,relief);
			bank(c,x,z,h,relief,bank-.46*relief,seed);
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
	private static int grade(int city,int x,int z,int path,double bank,double edge,double relief) {
		int a=Math.abs(x);
		if (a<12 || a>84 || z<0 && z>=-78 || z>0 && z<(a>=45?67:77)) return 0;
		boolean wet=city==4 || city==3 || city==6;
		int road=Math.min(85-a,85-Math.abs(z));
		if (path!=0 && z>=67) road=Math.min(road,Math.abs(x-path)-4);
		if (road<=0) return 0;
		double bend=noise(x+19*city,z,14);
		double along=2.3+1.1*bank+1.35*bend+2.8*relief;
		if (a>=45 && z>0) {
			double arc=(a-65)/17.0;
			double lip=72+3*arc*arc+2.5*bend+3.3*relief;
			double spine=Math.max(0,1-Math.abs(z-lip)/10);
			along=1.8+spine*(6.1+2.8*bend+4.7*relief)+bank;
			road=Math.min(road,Math.min(a-44,z-66));
			if (city==0 || city==1) road=Math.min(road,Math.max(0,Math.abs(a-64)-5));
		}
		if (wet) along=Math.min(along,Math.max(0,edge)*(1.45+.6*relief));
		return Math.clamp((int)Math.round(along),0,road);
	}

	// The bed of each stream follows the same relief that cuts the exposed rock here.
	// Keep the water surface level and use the depth to graduate silt, gravel and stone.
	private static double shore(int x,int z,int city,double relief) {
		boolean front=z>=67 && Math.abs(x)>=45;
		double width=front?3.6:1.6;
		double center=front?75:z<0?-82:81;
		double bend=noise(x,city*9,14);
		return Math.abs(z-center-(.72*bend+.61*relief)*width)-width*(1-.31*relief);
	}

	private static void bank(KingdomCanvas c,int x,int z,int h,double relief,double moisture,int seed) {
		boolean winter=c.index==5, warm=c.index==1 || c.index==2;
		boolean stone=h>=3 && (relief>.33 || moisture<-.41);
		if(h>0) {
			Block toe=winter?Blocks.DEEPSLATE:warm?Blocks.SANDSTONE:Blocks.TUFF;
			c.box(x,0,z,x,h-1,z,h<3?Blocks.DIRT:toe);
			if (h>=3)c.put(x,h-1,z,stone?(warm?Blocks.SMOOTH_SANDSTONE:Blocks.ANDESITE):Blocks.DIRT);
		}
		if (winter && h>=2) {
			c.put(x,h,z,relief>.28?Blocks.STONE:Blocks.SNOW_BLOCK);
			if(seed%4!=0)c.put(x,h+1,z,Blocks.SNOW);
			return;
		}
		if (stone) {
			c.put(x,h,z,warm?Blocks.CUT_SANDSTONE:moisture>.27?Blocks.MOSSY_COBBLESTONE:Blocks.ANDESITE);
			if (seed%3==1)c.put(x,h+1,z,warm?Blocks.SANDSTONE_SLAB:Blocks.ANDESITE_SLAB);
			return;
		}
		c.put(x,h,z,moisture>.3?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if(moisture>.32 && relief<.24 && seed%4!=0) {
			c.put(x,h+1,z,seed%7==0?Blocks.FLOWERING_AZALEA_LEAVES:
					c.index==6?Blocks.CHERRY_LEAVES:Blocks.AZALEA_LEAVES);
		} else if(moisture<-.17 && seed%3!=0) {
			c.put(x,h+1,z,seed%4!=0?flower(c.index):Blocks.SHORT_GRASS);
		} else if(seed%4==1)c.put(x,h+1,z,relief<-.07?Blocks.FERN:Blocks.SHORT_GRASS);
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
				if (!span || pier || h<=1) {
					c.box(x,0,v,x,h,v,c.base);
					if (edge && h>=3) {
						c.put(x,h-1,v,c.trim);
						if(a==21 || a==33)c.box(x,0,v,x,h-1,v,c.wall);
						else if(Quarry.relief(c.index,x,v)<-.18)
							c.put(x,1,v,Blocks.MOSSY_STONE_BRICKS);
					}
				} else {
					// A pair of short arches and a longer central span. The outer ribs
					// spring from the piers, leaving the stream visible under the walk.
					int run=Math.min(Math.min(Math.abs(a-21),Math.abs(a-33)),d-rise-1);
					int foot=edge?Math.clamp(h-4+run,1,h-1):h-1;
					if(foot>1)c.box(x,1,v,x,foot-1,v,Blocks.AIR);
					c.box(x,foot,v,x,h-1,v,edge?c.base:c.timber);
					if(edge && run==1)c.put(x,foot,v,c.trim);
				}
				c.box(x,h+1,v,x,Math.max(8,h+4),v,Blocks.AIR);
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
		double relief=Quarry.relief(c.index,x,z);
		double bank=noise(x,z,8)+noise(x+7,z,4)*.3;
		int root=grade(c.index,x,z,0,bank,shore(x,z,c.index,relief),relief);
		h+=root;
		var trunk = c.index==6 ? Blocks.CHERRY_LOG : Blocks.OAK_LOG;
		c.box(x,0,z,x,root,z,Blocks.DIRT);
		c.box(x,root+1,z,x,h,z,trunk);
		int seed = hash(x,z);
		for (int i=0;i<5;i++) {
			double angle=seed%17+i*2.4+relief;

			int u = i==4 ? 0 : (int)Math.round(Math.cos(angle)*4);
			int v = i==4 ? 0 : (int)Math.round(Math.sin(angle)*4);
			int y = i==4 ? h+2 : h-4+i+Math.floorMod(seed+i*7,3);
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
