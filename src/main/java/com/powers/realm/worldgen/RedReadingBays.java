package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The Signal School reading hall. Face the range or meadow from inside each bay.
 * The red ribbon between floors follows the gallery beam behind the lancets. */
final class RedReadingBays {
	private static final Block ASHLAR=Blocks.STONE_BRICKS, STEP=Blocks.STONE_BRICK_STAIRS;
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block RED=Blocks.STAINED_GLASS.red(), AMBER=Blocks.STAINED_GLASS.yellow();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final int[] EAST={22,20,19,17}, WEST={19,18,17};
	private RedReadingBays() {}

	static void pier(KingdomLot p,boolean end) {
		if (!p.near(-1,1,1,3)) return;
		p.box(-1,1,1,1,2,2,Blocks.TUFF_BRICKS);
		p.box(0,2,2,0,11,2,ASHLAR);
		for (int s:CrownLandmarks.SIDES) {
			p.stair(s,3,2,STEP,s<0?Direction.EAST:Direction.WEST);
			p.corbel(s,11,2,STEP,s<0?Direction.WEST:Direction.EAST);
		}
		if (end) {
			p.box(0,1,3,0,2,3,Blocks.POLISHED_TUFF);
			p.box(0,3,3,0,6,3,Blocks.STONE_BRICK_WALL);
			p.stair(0,7,3,STEP,Direction.NORTH);
			p.put(0,8,2,Blocks.CHISELED_STONE_BRICKS);
		} else {
			p.put(0,3,2,Blocks.CRACKED_STONE_BRICKS);
			p.put(0,9,2,BRASS);
			p.put(0,9,3,BEAM);
			p.hanging(0,8,3);
		}
	}

	static void window(KingdomLot p,int bay,int side) {
		if (!p.near(-2,0,2,2)) return;
		// The low wall faces the damp meadow. Thin returns expose the old rubble
		// footing, sheltered by a clipped hedge on the practice ground side.
		for (int s:CrownLandmarks.SIDES) {
			p.box(2*s,1,0,2*s,13,0,Blocks.POLISHED_ANDESITE);
			p.put(2*s,1,0,side<0?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
			p.put(2*s,2,0,s==1?Blocks.COBBLESTONE:ASHLAR);
			p.put(2*s,3,0,Blocks.ANDESITE);
			p.box(2*s,4,0,2*s,6,0,Blocks.DIORITE);
			p.box(2*s,10,0,2*s,13,0,Blocks.POLISHED_DIORITE);
			p.box(2*s,2,1,2*s,4,1,BEAM);
			p.box(2*s,10,1,2*s,12,1,BEAM);
			for (int y:new int[]{5,13}) {
				p.put(2*s,y,1,OAK);
				p.corbel(s,y,1,Blocks.OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
				p.put(s,y+1,1,OAK);
			}
		}
		for (int x=-2;x<=2;x++) {
			p.put(x,1,1,Blocks.POLISHED_TUFF);
			p.put(x,7,1,ASHLAR);
			p.put(x,8,1,Blocks.CONCRETE.red());
			p.put(x,9,1,ASHLAR);
			p.topSlab(x,7,2,Blocks.STONE_BRICK_SLAB);
			p.put(x,9,2,Blocks.STONE_BRICK_SLAB);
		}
		p.put(0,6,1,Blocks.OAK_PLANKS);
		for (int y=2;y<=5;y++) {
			for (int x=-1;x<=1;x++) {
				Block lower=x==0?(y==5?AMBER:RED):Blocks.STAINED_GLASS.white();
				p.put(x,y,0,lower);
				p.put(x,y+8,0,y==5?AMBER:bay==1 && x!=0?RED:lower);
			}
		}
		if (side>0) {
			p.box(-2,1,2,bay==1?-1:2,1,2,Blocks.AZALEA_LEAVES);
			p.put(bay==2?2:-2,2,2,Blocks.AZALEA_LEAVES);
			if (bay==1) p.put(2,1,2,Blocks.FLOWERING_AZALEA_LEAVES);
		} else {
			p.put(2,1,2,Blocks.MOSSY_STONE_BRICK_SLAB);
			p.put(-2,1,2,Blocks.FERN);
		}
	}

	// Each transverse ridge ends where it meets the pitch of the library roof.
	static void gable(KingdomLot p,boolean east) {
		int[] pitch=east?EAST:WEST;
		if (!p.near(1-pitch.length,-8,pitch.length-1,1)) return;
		for (int x=1-pitch.length;x<pitch.length;x++) {
			int a=Math.abs(x), h=pitch[a];
			for (int z=1;z>=14-h;z--) {
				if (z<=0 && 14-z<h) p.box(x,14-z,z,x,h-1,z,a==pitch.length-1?BEAM:Blocks.DYED_TERRACOTTA.red());
				if (a==0) p.put(x,h,z,z==1?BEAM:Blocks.RED_NETHER_BRICKS);
				else p.stair(x,h,z,z==1?Blocks.SPRUCE_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS,
						x<0?Direction.EAST:Direction.WEST);
				if (z==1) {
					p.put(x,h-1,z,BEAM);
					if (a+1<pitch.length && h-pitch[a+1]>1) p.put(x,h-2,z,BEAM);
				}
			}
			p.put(x,14,0,BEAM);
			if (a==pitch.length-1) p.box(x,12,0,x,14,0,BEAM);
			if (a<=1) {
				p.box(x,15,0,x,16,0,a==0?AMBER:OAK);
				p.put(x,15,-1,Blocks.OCHRE_FROGLIGHT);
			}
		}
		p.put(0,17,0,east?RED:BRASS);
		p.put(0,17,-1,Blocks.OCHRE_FROGLIGHT);
		if (east) {
			p.put(0,18,0,OAK);
			p.put(0,19,0,BRASS);
			p.put(0,23,0,Blocks.DARK_OAK_FENCE);
			p.put(0,24,0,BRASS);
		}
	}
}
