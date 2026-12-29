package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The bridge meets the south steps. A shallow sunken court puts the offering within
 * reach from either the colonnade or the inlaid stone floor around the pot. */
final class TulipGazebo {
	private static final Block STONE = Blocks.STONE_BRICKS;
	private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
	private static final Block WHITE = Blocks.SMOOTH_QUARTZ;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block EDGE = Blocks.DARK_OAK_SLAB;
	private static final Block TILE = Blocks.DARK_OAK_STAIRS;
	private static final Block FRAME = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block COPPER = Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES = {-1, 1};

	private TulipGazebo() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-11,-11,11,11)) return;
		// Leave the marble white all the way down to the plinth.
		c.box(-5,1,-5,5,2,5,STONE);
		c.box(-4,2,-4,4,2,4,Blocks.POLISHED_ANDESITE);
		c.box(-2,2,-2,2,2,2,Blocks.AIR);
		c.box(-2,1,-2,2,1,2,Blocks.SMOOTH_STONE);
		for (int turn=0; turn<4; turn++) {
			KingdomLot p = new KingdomLot(c,0,0,turn);
			if (p.near(-5,3,5,11)) portico(p,turn);
			if (p.near(3,3,9,9)) garden(p,turn);
			if (p.near(-7,1,7,7)) hips(p);
			p.put(0,1,1,Blocks.CUT_COPPER.waxed().exposed());
			p.put(1,1,1,Blocks.CHISELED_STONE_BRICKS);
		}
		c.put(0,1,0,Blocks.OCHRE_FROGLIGHT);
		c.put(0,2,0,Blocks.DECORATED_POT);
		if (c.near(-2,-2,2,2)) lantern(c);
	}

	private static void portico(KingdomLot p,int turn) {
		// Two broad risers, a level gallery, then one step down into the court.
		p.box(-2,1,3,2,5,11,Blocks.AIR);
		p.box(-2,1,3,2,2,5,Blocks.POLISHED_ANDESITE);
		p.box(-3,1,6,3,1,6,STONE);
		for (int i=-2; i<=2; i++) {
			p.stair(i,1,7,STEP,Direction.NORTH);
			p.stair(i,2,6,STEP,Direction.NORTH);
			p.stair(i,2,3,STEP,Direction.SOUTH);
			p.put(i,0,8,Blocks.ANDESITE);
			if (Math.abs(i)<2) p.put(i,0,9,Blocks.GRAVEL);
			if (turn==0 || turn==3) p.box(i,0,9,i,0,11,Math.abs(i)==2 ? STONE : Blocks.GRAVEL);
		}
		for (int side : SIDES) {
			int x=side*3;
			p.put(x,1,7,Blocks.STONE_BRICK_SLAB);
			p.put(x,2,6,Blocks.STONE_BRICK_SLAB);
			p.put(x,3,5,Blocks.CHISELED_QUARTZ_BLOCK);
			p.box(x,4,5,x,7,5,Blocks.QUARTZ_PILLAR);
			p.put(x,8,5,WHITE);
			p.stair(x,3,4,Blocks.QUARTZ_STAIRS,Direction.SOUTH);
			p.corbel(x,7,4,Blocks.QUARTZ_STAIRS,Direction.SOUTH);
			p.corbel(x,7,6,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			p.corbel(side*2,7,5,Blocks.QUARTZ_STAIRS,side>0 ? Direction.EAST : Direction.WEST);
			p.corbel(side*4,7,5,Blocks.QUARTZ_STAIRS,side>0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-5,8,5,5,8,5,WHITE);
		p.box(-2,8,6,2,8,6,FRAME);
		p.box(-1,7,5,1,7,5,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(0,7,6,Blocks.IRON_CHAIN);
		p.hanging(0,6,6);
		// Recessed bench between adjacent columns. A small potted flower marks the armrest.
		p.put(4,3,4,Blocks.SPRUCE_PLANKS);
		p.put(4,4,4,turn==0 || turn==2 ? Blocks.POTTED_ORANGE_TULIP : Blocks.POTTED_FERN);
		p.stair(4,3,5,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.stair(5,3,4,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.put(5,3,5,WHITE);
		p.box(5,4,5,5,6,5,Blocks.DARK_OAK_FENCE);
		p.put(5,7,5,FRAME);
	}

	/** Two drifts in each corner leave a gap to walk between beds without jumping a border. */
	private static void garden(KingdomLot p,int turn) {
		flower(p,4,7,Blocks.ORANGE_TULIP);
		flower(p,5,7,Blocks.ORANGE_TULIP);
		flower(p,4,8,Blocks.ORANGE_TULIP);
		flower(p,3,8,turn==1 ? Blocks.OXEYE_DAISY : Blocks.WHITE_TULIP);
		flower(p,7,4,Blocks.ORANGE_TULIP);
		flower(p,7,5,Blocks.ORANGE_TULIP);
		flower(p,8,3,Blocks.ORANGE_TULIP);
		flower(p,8,4,turn==0 ? Blocks.WHITE_TULIP : Blocks.AZURE_BLUET);
		flower(p,6,6,Blocks.AZALEA);
		p.box(4,1,6,5,1,6,Blocks.AZALEA_LEAVES);
		p.box(6,1,4,6,1,5,Blocks.FLOWERING_AZALEA_LEAVES);
		if (turn==1 || turn==2) {
			flower(p,6,7,Blocks.ORANGE_TULIP);
			flower(p,7,6,Blocks.FERN);
		}
	}

	private static void flower(KingdomLot p,int x,int z,Block plant) {
		p.put(x,0,z,Blocks.GRASS_BLOCK);
		p.put(x,1,z,plant);
	}

	/** Four dark oak slopes meet on heavy diagonal hip rafters. A smaller roof caps the lantern. */
	private static void hips(KingdomLot p) {
		for (int r=7; r>=3; r--) {
			int y=16-r;
			p.box(1-r,y-1,r,r-1,y-1,r,r==7 ? EDGE : DARK);
			for (int x=1-r; x<r; x++) p.stair(x,y,r,TILE,Direction.NORTH);
			p.box(r,y-1,r,r,y,r,FRAME);
			p.put(r,y+1,r,EDGE);
			if (r<7) p.put(r,y-1,r+1,FRAME);
		}
		for (int s : SIDES) {
			p.put(s*3,9,6,FRAME);
			p.put(s*3,8,6,COPPER);
			p.corbel(s*3,8,7,TILE,Direction.NORTH);
			p.put(s*4,8,6,Blocks.DARK_OAK_TRAPDOOR);
		}
		p.box(-2,13,2,2,14,2,FRAME);
		p.box(-1,15,2,1,16,2,Blocks.STAINED_GLASS.orange());
		p.box(2,15,2,2,16,2,FRAME);
		p.box(-2,17,2,2,17,2,DARK);
		for (int x=-2; x<=2; x++) p.stair(x,17,3,TILE,Direction.NORTH);
		p.put(3,17,3,FRAME);
		for (int x=-1; x<=1; x++) p.stair(x,18,2,TILE,Direction.NORTH);
		p.put(2,18,2,DARK);
		p.stair(0,19,1,TILE,Direction.NORTH);
		p.put(1,19,1,DARK);
	}

	private static void lantern(KingdomCanvas c) {
		c.box(-1,17,-1,1,18,1,DARK);
		c.box(0,19,0,0,20,0,FRAME);
		c.put(0,21,0,Blocks.DARK_OAK_FENCE);
		c.put(0,22,0,Blocks.LANTERN);
		c.box(-1,14,-1,1,14,1,Blocks.STAINED_GLASS.orange());
		c.box(0,15,0,0,16,0,c.lamp);
		c.box(0,10,0,0,13,0,Blocks.IRON_CHAIN);
		c.put(0,9,0,COPPER);
		KingdomLot p=new KingdomLot(c,0,0,0);
		for (int i : SIDES) {
			p.across(i,9,0,Blocks.OAK_FENCE);
			p.at(0,0,1).across(i,9,0,Blocks.OAK_FENCE);
			p.hanging(i,8,0);
			p.hanging(0,8,i);
		}
	}
}
