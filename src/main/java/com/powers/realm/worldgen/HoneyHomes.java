package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** The beekeeper and the sailmaker share a gate off the high road. */
final class HoneyHomes {
	private static final Block FOOT=Blocks.TUFF_BRICKS;
	private static final Block ROCK=Blocks.STONE_BRICKS;
	private static final Block PALE=Blocks.POLISHED_ANDESITE;
	private static final Block BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block TIE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block PLANK=Blocks.SPRUCE_PLANKS;
	private static final Block BOARD=Blocks.SPRUCE_SLAB;
	private static final Block BRACE=Blocks.SPRUCE_STAIRS;
	private static final Block OAK=Blocks.OAK_PLANKS;
	private static final Block RUST=Blocks.SMOOTH_RED_SANDSTONE;
	private static final Block SUN=Blocks.CHISELED_RED_SANDSTONE;
	private static final Block TILE=Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
	private static final Block CLAY=Blocks.CUT_RED_SANDSTONE;
	private static final Block LIME=Blocks.SMOOTH_SANDSTONE;
	private static final Block CHALK=Blocks.SMOOTH_QUARTZ;
	private static final Block WHITE=Blocks.SMOOTH_QUARTZ_STAIRS;
	private static final Block AMBER=Blocks.STAINED_GLASS.orange();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block METAL=Blocks.CUT_COPPER_STAIRS.waxed().unaffected();
	private static final Block SLATE=Blocks.DEEPSLATE_BRICKS;
	private static final Block RIDGE=Blocks.DEEPSLATE_BRICK_SLAB;
	private static final Block ROOF=Blocks.DEEPSLATE_BRICK_STAIRS;

	private HoneyHomes() {}

	static void cottage(KingdomLot p) {
		p.box(-8,0,-6,8,0,6,FOOT);
		p.box(-7,0,-5,7,0,5,OAK);
		p.box(-8,1,-6,8,5,6,ROCK);
		p.box(-7,1,-5,7,5,5,Blocks.AIR);
		p.box(-8,6,-6,8,6,6,TIE);
		p.box(-7,6,-5,7,6,5,PLANK);
		for (int s:SIDES) {
			p.box(-8,1,6*s,8,1,6*s,FOOT);
			p.box(-8,5,6*s,8,5,6*s,PALE);
			p.box(8*s,1,-6,8*s,1,6,FOOT);
			p.box(8*s,5,-6,8*s,5,6,PALE);
			for (int t:SIDES) {
				p.box(8*s,1,6*t,8*s,6,6*t,PALE);
				p.box(8*s,1,7*t,8*s,2,7*t,FOOT);
				p.box(9*s,1,6*t,9*s,2,6*t,FOOT);
				p.put(8*s,3,7*t,Blocks.CHISELED_TUFF);
				p.put(9*s,3,6*t,Blocks.CHISELED_TUFF);
				p.put(8*s,5,6*t,SEAL);
			}
		}
		bay(p.at(-4,6,0),3);
		bay(p.at(3,-6,2),2);
		bay(p.at(-3,-6,2),2);
		bay(p.at(8,1,3),2);
		bay(p.at(-8,2,1),2);
		p.box(2,1,6,4,4,6,Blocks.AIR);
		p.box(2,0,6,4,0,9,PALE);
		p.box(1,5,7,5,5,7,CLAY);
		p.put(3,5,7,SUN);
		p.hanging(3,4,7);
		for (int s:SIDES) {
			int x=3+2*s;
			p.box(x,1,7,x,4,7,BEAM);
			p.put(x,1,7,FOOT);
			p.corbel(x-s,4,6,BRACE,s<0?Direction.WEST:Direction.EAST);
			p.put(x,4,7,SEAL);
			p.box(x,1,8,x,1,8,Blocks.POLISHED_ANDESITE_SLAB);
		}
		lowRoof(p);
		kitchen(p);
	}

	private static void bay(KingdomLot p,int w) {
		p.box(-w,1,0,w,5,0,RUST);
		p.box(1-w,2,0,w-1,4,0,Blocks.STAINED_GLASS.lightBlue());
		p.box(0,2,0,0,4,0,CLAY);
		p.box(-w,1,1,w,1,1,CLAY);
		for (int x=1-w;x<w;x++) {
			p.stair(x,5,1,TILE,Direction.NORTH);
			if (x%2==0) p.put(x,2,1,Blocks.ACACIA_SLAB);
		}
		for (int s:SIDES) {
			p.box(s*w,2,1,s*w,5,1,CLAY);
			p.put(s*w,4,1,SUN);
			p.corbel(s*(w-1),4,1,TILE,s<0?Direction.WEST:Direction.EAST);
			if (w==3) p.put(s,2,1,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_FERN);
		}
	}

	private static void lowRoof(KingdomLot p) {
		for (int level=0;level<=5;level++) {
			int w=10-level,d=8-level,y=7+level;
			for (int s:SIDES) {
				Direction face=s<0?Direction.SOUTH:Direction.NORTH;
				p.box(-w+1,y-1,s*d,w-1,y-1,s*d,level==0?BEAM:SLATE);
				for (int x=1-w;x<w;x++) p.stair(x,y,s*d,ROOF,face);
				p.box(w*s,y-1,-d,w*s,y-1,d,level==0?BEAM:SLATE);
				for (int z=-d;z<=d;z++) p.stair(w*s,y,z,ROOF,s<0?Direction.EAST:Direction.WEST);
				p.put(s*w,y,d,SEAL);
				p.put(s*w,y,-d,SEAL);
			}
		}
		p.box(-4,12,-2,4,12,2,SLATE);
		p.box(-4,13,-1,4,13,1,RIDGE);
		p.box(-3,13,0,3,13,0,BRASS);
		p.box(-5,6,5,-3,8,7,CLAY);
		p.box(-5,8,5,-3,10,6,TIE);
		p.put(-4,9,6,AMBER);
		p.put(-4,9,7,AMBER);
		p.put(-4,10,7,SEAL);
		for (int s:SIDES) {
			p.box(-4+s,9,7,-4+s,10,7,BEAM);
			for (int z=5;z<=8;z++)
				p.stair(-4+2*s,10,z,METAL,s<0?Direction.EAST:Direction.WEST);
		}
		p.box(-5,11,5,-3,11,8,BRASS);
		p.box(-4,12,5,-4,12,8,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
		p.box(-7,6,-4,-6,14,-3,Blocks.BRICKS);
		p.box(-7,14,-4,-6,14,-3,ROCK);
		p.box(-7,15,-4,-6,15,-3,Blocks.BRICK_SLAB);
		p.put(-7,15,-3,Blocks.BRICKS);
		p.put(-7,16,-3,Blocks.FLOWER_POT);
	}

	private static void kitchen(KingdomLot p) {
		// Chimney over the wax pot, with a second pot set aside to cool.
		p.box(-7,1,-4,-6,5,-3,Blocks.BRICKS);
		p.workstation(-6,1,-3,Blocks.FURNACE);
		p.put(-7,1,-2,Blocks.WATER_CAULDRON);
		p.put(-7,2,-2,Blocks.IRON_TRAPDOOR);
		p.box(-6,1,4,-2,1,4,TIE);
		p.put(-6,2,4,Blocks.LANTERN);
		p.put(-4,2,4,Blocks.FLOWER_POT);
		p.put(-2,2,4,Blocks.HONEYCOMB_BLOCK);
		p.box(-7,1,0,-7,1,3,PLANK);
		p.put(-7,2,2,Blocks.POTTED_DANDELION);
		p.box(-1,1,0,1,1,1,OAK);
		p.put(0,2,1,Blocks.CARPET.orange());
		p.put(-1,2,0,Blocks.POTTED_AZURE_BLUET);
		p.stair(0,1,-1,BRACE,Direction.NORTH);
		p.stair(0,1,2,BRACE,Direction.SOUTH);
		p.box(4,1,-4,7,2,-4,Blocks.BOOKSHELF);
		p.box(4,3,-4,7,3,-4,BOARD);
		p.box(5,1,-2,6,1,0,Blocks.CARPET.yellow());
		p.box(7,1,3,7,6,3,BEAM);
		for (int y=1;y<=6;y++) p.workstation(7,y,4,Blocks.LADDER);
		p.put(4,5,0,Blocks.IRON_CHAIN);
		p.hanging(4,4,0);
		p.box(-5,7,-2,-5,7,0,OAK);
		p.put(-5,8,-2,Blocks.LANTERN);
		var bed=Blocks.BED.orange().defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST);
		p.c.state(-4,7,-2,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(-3,7,-2,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.box(-4,7,-1,-1,7,0,Blocks.CARPET.brown());
		p.box(2,7,-3,4,7,-3,PLANK);
		p.put(3,8,-3,Blocks.POTTED_FERN);
		p.put(4,8,-3,Blocks.LANTERN);
		p.workstation(2,7,0,Blocks.SPRUCE_SHELF);
		p.box(1,7,1,3,7,1,Blocks.HONEYCOMB_BLOCK);
	}

	static void loft(KingdomLot p) {
		p.box(-8,0,-8,8,0,8,FOOT);
		p.box(-7,0,-7,7,0,7,PLANK);
		p.box(-7,7,-7,7,7,7,TIE);
		p.box(-6,7,-6,6,7,6,OAK);
		for (int turn=0;turn<=3;turn++) {
			var face=p.at(0,0,turn);
			fachwerk(face,turn==0);
			if ((turn&1)==0) gable(face,turn==0);
		}
		for (int s:SIDES) {
			p.box(-7,6,s*4,7,6,s*4,BEAM);
			p.box(-7,13,s*5,7,13,s*5,BEAM);
			for (int end:SIDES) {
				p.box(s*8,1,end*8,s*8,13,end*8,BEAM);
				p.box(s*7,1,end*7,s*7,6,end*7,TIE);
				p.box(s*4,14,end*5,s*4,17,end*5,TIE);
				p.box(s*4,17,end*5,0,17,end*5,TIE);
				p.corbel(s*3,16,end*5,BRACE,s<0?Direction.WEST:Direction.EAST);
			}
		}
		p.box(-1,1,8,1,4,8,Blocks.AIR);
		p.box(-1,0,7,1,0,11,PALE);
		p.box(-1,5,9,1,5,9,BEAM);
		p.put(0,5,9,SEAL);
		for (int x=-3;x<=3;x++) {
			p.stair(x,6,10,METAL,Direction.NORTH);
			p.stair(x,5,11,TILE,Direction.NORTH);
			p.put(x,5,10,TIE);
		}
		for (int s:SIDES) {
			p.box(2*s,1,10,2*s,4,10,TIE);
			p.put(2*s,1,10,FOOT);
			p.put(2*s,4,10,SEAL);
			p.corbel(s,4,10,BRACE,s<0?Direction.WEST:Direction.EAST);
			p.hanging(3*s,4,10);
		}
		ridge(p);
		workshop(p);
	}

	private static void fachwerk(KingdomLot p,boolean entrance) {
		p.box(-7,1,8,7,6,8,LIME);
		p.box(-7,1,8,7,1,8,FOOT);
		p.box(-7,7,8,7,7,8,BEAM);
		p.box(-7,8,8,7,12,8,Blocks.BIRCH_PLANKS);
		p.box(-7,13,8,7,13,8,BEAM);
		p.box(-7,6,9,7,6,9,TIE);
		p.box(-7,7,9,7,7,9,BOARD);
		for (int x:new int[]{-7,-3,3,7}) {
			p.box(x,1,8,x,12,8,BEAM);
			p.box(x,1,9,x,2,9,PALE);
			p.box(x,8,9,x,12,9,TIE);
			p.corbel(x,5,9,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,6,9,SEAL);
			p.put(x,12,9,BEAM);
		}
		for (int s:SIDES) {
			p.box(s*4,2,8,s*6,4,8,AMBER);
			p.box(s*4,9,8,s*6,11,8,Blocks.STAINED_GLASS.yellow());
			p.box(s*5,2,8,s*5,4,8,TIE);
			p.box(s*5,9,8,s*5,11,8,CLAY);
			for (int i=4;i<=6;i++) {
				p.stair(i*s,1,9,BRACE,Direction.NORTH);
				p.stair(i*s,8,9,TILE,Direction.NORTH);
				p.corbel(i*s,12,9,BRACE,Direction.NORTH);
			}
			for (int y=2;y<=4;y++) p.shutter(s*3,y,9,Blocks.SPRUCE_TRAPDOOR);
			p.box(s*2,8,8,s*2,12,8,BEAM);
			p.box(s,9,8,s,11,8,entrance?AMBER:LIME);
			if (!entrance) p.box(s,2,8,s,4,8,Blocks.STAINED_GLASS.lightGray());
		}
		p.box(0,8,8,0,12,8,TIE);
	}

	private static final int[] HEIGHT={25,24,22,20,18,17,15,14,13,13,14,15};

	private static void gable(KingdomLot p,boolean front) {
		for (int x=-7;x<=7;x++) {
			int h=HEIGHT[Math.abs(x)];
			p.box(x,14,8,x,h,8,LIME);
			if (x%3==0) p.box(x,14,8,x,h,8,BEAM);
			if (x!=0) {
				int y=20-Math.abs(x);
				p.box(x,y,9,x,y+1,9,TIE);
			}
		}
		p.box(-6,13,9,6,13,9,BEAM);
		p.box(-2,16,8,2,19,8,BEAM);
		p.box(-1,16,8,1,18,8,AMBER);
		p.box(0,16,8,0,18,8,LIGHT);
		p.box(-1,15,9,1,15,9,BOARD);
		for (int s:SIDES) {
			for (int y=16;y<=18;y++) p.shutter(2*s,y,9,Blocks.ACACIA_TRAPDOOR);
			p.stair(2*s,19,9,TILE,s<0?Direction.EAST:Direction.WEST);
		}
		p.box(-1,19,9,1,19,9,CLAY);
		p.put(0,20,9,SUN);
		if (front) {
			p.put(0,13,9,SEAL);
			p.put(0,12,9,Blocks.IRON_CHAIN);
			p.hanging(0,11,9);
		}
	}

	// The tile pitch steepens above the attic window. The eave sweeps
	// back up at each end, curling past the white oak bargeboards.
	private static void ridge(KingdomLot p) {
		for (int s:SIDES) {
			Direction inward=s<0?Direction.EAST:Direction.WEST;
			for (int i=1;i<=11;i++) {
				int x=i*s,h=HEIGHT[i],below=i==11?h-1:Math.min(h-1,HEIGHT[i+1]);
				Direction face=i>=10?inward.getOpposite():inward;
				p.box(x,below,-10,x,h-1,10,i>=9?TIE:RUST);
				for (int z=-10;z<=10;z++) {
					int seam=Math.abs(z);
					boolean metal=seam==9 || seam==4 && i<7 || i==10;
					p.stair(x,h,z,metal?METAL:TILE,face);
					if (i==11) p.put(x,h-1,z,BEAM);
				}
				for (int end:SIDES) {
					p.box(x,below,11*end,x,h-1,11*end,CHALK);
					p.stair(x,h,11*end,WHITE,face);
					p.put(x,below,10*end,BEAM);
				}
			}
			for (int z:new int[]{-8,-4,0,4,8}) {
				p.box(8*s,12,z,10*s,12,z,BEAM);
				p.corbel(9*s,11,z,Blocks.DARK_OAK_STAIRS,inward);
				p.put(10*s,13,z,SEAL);
				p.put(11*s,13,z,TIE);
			}
		}
		p.box(0,23,-10,0,24,10,BEAM);
		p.box(0,25,-10,0,25,10,BRASS);
		for (int s:SIDES) {
			p.box(0,24,s*11,0,26,s*11,CHALK);
			p.put(0,25,s*12,SEAL);
			for (int u:SIDES) {
				p.box(u,25,s*11,u,27,s*11,CHALK);
				p.put(2*u,27,s*11,CHALK);
				p.stair(2*u,28,s*11,WHITE,u<0?Direction.WEST:Direction.EAST);
			}
		}
	}

	private static void workshop(KingdomLot p) {
		p.box(-4,7,-6,2,7,-5,Blocks.AIR);
		for (int y=1;y<=7;y++) {
			int x=y-5;
			for (int z=-6;z<=-5;z++) p.stair(x,y,z,BRACE,Direction.EAST);
			if (y>1) p.box(x,1,-6,x,y-1,-5,PLANK);
		}
		p.box(-4,7,-4,1,7,-4,BEAM);
		for (int x=-4;x<=1;x++) p.across(x,8,-4,Blocks.SPRUCE_FENCE);
		p.box(-4,7,-7,2,7,-7,BEAM);
		p.box(-4,8,-7,1,8,-7,TIE);
		p.box(-7,1,-2,-7,1,4,TIE);
		p.box(-7,2,1,-7,3,4,Blocks.WOOL.orange());
		p.box(-7,2,2,-7,3,2,Blocks.WOOL.white());
		p.box(-7,4,1,-7,4,4,BOARD);
		p.put(-7,2,0,Blocks.LANTERN);
		p.at(-7,-2,3).workstation(0,1,0,Blocks.LOOM);
		p.box(6,1,-5,6,1,4,TIE);
		p.put(6,1,-4,Blocks.WATER_CAULDRON);
		p.put(6,1,-2,Blocks.CAULDRON);
		p.put(6,2,-5,Blocks.LANTERN);
		p.put(6,2,2,Blocks.POTTED_RED_TULIP);
		p.put(6,2,4,Blocks.CARPET.red());
		p.box(-3,1,-1,2,1,1,PLANK);
		p.box(-2,2,-1,0,2,1,Blocks.CARPET.white());
		p.box(-2,2,1,-1,2,1,Blocks.CARPET.orange());
		p.put(2,2,-1,Blocks.LANTERN);
		p.stair(1,1,2,BRACE,Direction.SOUTH);
		p.stair(-2,1,-2,BRACE,Direction.NORTH);
		p.box(-3,8,1,4,8,3,Blocks.CARPET.orange());
		p.box(-2,8,2,3,8,2,Blocks.CARPET.white());
		p.box(-6,8,-1,-5,8,4,OAK);
		p.box(-6,9,0,-6,10,2,Blocks.BOOKSHELF);
		p.put(-5,9,-1,Blocks.LANTERN);
		p.workstation(-5,8,4,Blocks.LECTERN);
		p.box(6,8,-2,6,8,3,TIE);
		p.put(6,9,3,Blocks.POTTED_FERN);
		p.put(6,9,-2,Blocks.LANTERN);
		p.put(4,8,5,Blocks.CARTOGRAPHY_TABLE);
		for (int s:SIDES) {
			p.box(0,10,5*s,0,12,5*s,Blocks.IRON_CHAIN);
			p.hanging(0,9,5*s);
			p.put(0,5,4*s,Blocks.IRON_CHAIN);
			p.hanging(0,4,4*s);
		}
	}
}
