package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A stepped pass off the Warden's lane. Distances u and d run west and north as on Orange Avenue. */
final class OrangeCouncil {
	private OrangeCouncil() {}

	static boolean reserved(int x,int z) {
		return x<=-285 && x>=-421 && z<=-184 && z>=-277;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int rise(int d) {
		return 15+Math.clamp((275-d)/2,0,10);
	}

	private static int lane(int u,int d) {
		int drive=Math.max(Math.abs(u-346),253-d);
		int top=Math.max(Math.abs(d-253),Math.max(322-u,u-376));
		int fork=Math.max(d-253,Math.min(Math.max(Math.abs(u-322),244-d),Math.max(Math.abs(u-376),224-d)));
		return Math.min(Math.min(drive,top),fork);
	}

	// Feather into the same hillside as the avenue along the backs of the houses.
	private static int slope(int u,int d,int wild) {
		if (d<=265 || u>=403) return wild;
		int y=u<346?14:15;
		double t=Math.max(ease((277-d)/12.),ease((u-381)/22.));
		double gust=noise(-u,-d,6),roll=noise(-u-9,-d,13);
		y+=(int)Math.round((wild+(gust*7+roll*4)*4*(1-t)-y)*t);
		if (u>348) y+=(int)Math.round((gust*1.4+roll)*(1-t));
		return y;
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=-x,d=-z;
		if (u<284 || u>423 || d<182 || d>276) return false;
		int path=lane(u,d);
		int wall=Math.max(Math.abs(u-322)-19,Math.abs(d-232)-17);
		double grove=Math.hypot(u-376,d-224);
		int shop=Math.max(Math.abs(u-333)-6,Math.abs(d-260)-4);
		double lip=Math.min(Math.min(wall,grove-24),Math.min(shop,path-3));
		if (lip>=18) return false;
		double roll=noise(x+11,z,9), tuft=noise(x,z+4,4);
		double t=ease(lip/18.);
		int grade=rise(d)+(int)Math.round((25-rise(d))*(1-ease(shop/7.))*ease((Math.abs(u-346)-3)/4.));
		int y=grade+(int)Math.round((slope(u,d,wild)-grade)*t
				+(roll*3+tuft)*4*t*(1-t));
		if (OrchardCut.terrain(c,x,z,y,seed) || CopperGarden.terrain(c,x,z,y,seed)) return true;
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (path<=2) {
			boolean step=d>=256 && rise(d-1)>y;
			Block stone=path==2?Blocks.SMOOTH_STONE:tuft>.3?Blocks.STONE_BRICKS:
					seed%7==0?Blocks.ANDESITE:Blocks.COBBLESTONE;
			if (!step && d<=253 && seed%8==1) c.state(x,y,z,Blocks.STONE_BRICK_SLAB.defaultBlockState()
					.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
			else c.put(x,y,z,stone);
			if (step) c.stair(x,y+1,z,path==2?Blocks.SMOOTH_SANDSTONE_STAIRS:Blocks.SANDSTONE_STAIRS,Direction.SOUTH);
			return true;
		}
		if (lip>6+roll*3 && (tuft<-.1 || lip>12+tuft*4)) return true;
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,roll<-.4 && tuft>0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (wall<=0 || shop<=0 || grove<=24 || path==3) return true;
		if (seed%4==1) c.put(x,y+1,z,tuft>.35?Blocks.ORANGE_TULIP:
				roll<-.26?Blocks.OXEYE_DAISY:seed%5==0?Blocks.POPPY:Blocks.SHORT_GRASS);
		return true;
	}

	private static KingdomCanvas centre(KingdomCanvas c,int u,int d) {
		return new KingdomCanvas(c.index,c.minX+u,c.minZ+d,(x,y,z,state)->c.state(x-u,25+y,z-d,state));
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-400,-276,-301,-200)) return;
		OrchardCut.paint(c);
		if (c.near(-390,-261,-301,-241)) CouncilGrove.avenue(centre(c,322,253));
		if (c.near(-341,-249,-303,-215)) CouncilHall.paint(centre(c,322,232));
		if (c.near(-400,-248,-352,-200)) CouncilGrove.paint(centre(c,376,224));
		if (c.near(-341,-265,-325,-256)) CouncilGrove.stall(centre(c,333,260));
		if (!c.near(-380,-276,-317,-249)) return;
		for (int s:new int[]{-1,1}) {
			for (int d=256;d<=276;d++) {
				int x=-346+3*s, y=rise(d);
				if ((d-256)%10==0) {
					c.box(x,y+1,-d,x,y+2,-d,Blocks.CUT_SANDSTONE);
					c.put(x,y+3,-d,Blocks.LANTERN);
				} else if (rise(d-1)>y) c.stair(x,y+1,-d,Blocks.RED_SANDSTONE_STAIRS,Direction.SOUTH);
				else c.put(x,y+1,-d,Blocks.OAK_LEAVES);
			}
			for (int u:new int[]{322,334,359,376}) {
				int x=-u,z=-253+s*3;
				if (u==322 || s>0 && u==376 || s<0 && u==334) continue;
				c.put(x,26,z,Blocks.CHISELED_SANDSTONE);
				c.put(x,27,z,Blocks.LANTERN);
				c.put(x-1,26,z,Blocks.FLOWERING_AZALEA_LEAVES);
				c.put(x+1,26,z,Blocks.AZALEA_LEAVES);
			}
		}
	}
}
