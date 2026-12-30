package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The same copper inlay appears at the foot of the monument and in the broken hall. */
final class CinderMason {
	private static final Block SHALE=Blocks.COBBLED_DEEPSLATE, CHAR=Blocks.POLISHED_BASALT;
	private static final Block INK=Blocks.BLACKSTONE, DARK=Blocks.DEEPSLATE_TILES;
	private static final Block GREY=Blocks.TUFF, FOLD=Blocks.POLISHED_TUFF, HEM=Blocks.ANDESITE;
	private static final Block EDGE=Blocks.POLISHED_ANDESITE, PALE=Blocks.DIORITE;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed(), GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block SOCKET=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block ASHLAR=Blocks.TUFF_BRICKS, CUT=Blocks.CHISELED_TUFF_BRICKS;
	private static final Block STEPS=Blocks.TUFF_BRICK_STAIRS, TRIM=Blocks.POLISHED_ANDESITE_STAIRS;

	private CinderMason() {}

	static void paint(KingdomLot p) {
		porch(p);
		measuringCourt(p);
		mantle(p);
		hood(p);
		plumb(p);
		brazier(p);
	}

	private static void porch(KingdomLot p) {
		LastEmbers.track(p,13,-5,-3);
		LastEmbers.track(p,12,-5,-2);
		LastEmbers.track(p,11,-4,-1);
		LastEmbers.track(p,10,-4,0);
		LastEmbers.track(p,9,-3,1);
		LastEmbers.track(p,8,-2,1);
		p.box(-2,0,6,2,0,7,HEM);
		p.box(-8,0,-5,8,0,5,ASHLAR);
		p.box(-7,0,-4,7,0,4,EDGE);
		p.box(-1,0,-5,1,0,5,HEM);
		p.box(-8,0,-1,8,0,1,HEM);
		p.put(0,0,0,SOCKET);
		for (int s:new int[]{-1,1}) {
			p.put(s,0,0,BRASS);
			p.put(0,0,s,BRASS);
			for (int t:new int[]{-1,1}) {
				p.box(3*s,1,2*t,7*s,5,4*t,ASHLAR);
				p.box(3*s,1,5*t,6*s,2,5*t,CHAR);
				p.box(4*s,3,5*t,5*s,4,5*t,EDGE);
				p.put(4*s,3,5*t,CUT);
				p.put(5*s,4,5*t,SOCKET);
				p.box(3*s,1,2*t,3*s,4,2*t,CHAR);
				p.put(3*s,1,2*t,CUT);
				p.corbel(2*s,4,4*t,STEPS,s<0?WEST:EAST);
				p.box(2*s,5,2*t,2*s,5,5*t,HEM);
				p.box(3*s,5,5*t,6*s,5,5*t,DARK);
				p.box(7*s,1,2*t,8*s,2,3*t,INK);
				p.stair(8*s,3,2*t,TRIM,s<0?EAST:WEST);
				p.stair(8*s,3,3*t,TRIM,s<0?EAST:WEST);
			}
			p.box(7*s,5,-1,7*s,5,1,HEM);
			p.box(-1,5,5*s,1,5,5*s,EDGE);
			p.put(0,5,5*s,SOCKET);
			p.hanging(0,4,5*s);
		}
		// Cross the memorial from any side. The copper line points straight down to the inset.
		p.box(-7,6,-5,7,6,5,DARK);
		p.box(-8,6,-4,8,6,4,FOLD);
		p.box(-7,7,-4,7,7,4,EDGE);
		p.box(-6,7,-5,6,7,5,HEM);
		p.put(0,6,0,Blocks.OCHRE_FROGLIGHT);
		for (int x:new int[]{-6,-1,1,6}) p.put(x,6,5,BRASS);
		p.box(-6,1,5,-5,1,5,Blocks.CRACKED_DEEPSLATE_TILES);
		p.put(-6,2,5,Blocks.AIR);
		p.put(-6,1,6,Blocks.CRACKED_DEEPSLATE_TILES);
		p.put(-7,1,6,Blocks.COBBLED_DEEPSLATE_SLAB);
		p.put(-6,1,7,Blocks.TUFF_SLAB);
		p.put(-8,1,8,Blocks.MOSS_CARPET);
		p.box(5,0,6,7,0,7,Blocks.COARSE_DIRT);
		p.put(5,1,7,Blocks.DEAD_BUSH);
		p.put(6,1,6,Blocks.TUFF_SLAB);
		p.put(7,1,8,Blocks.MOSS_CARPET);
	}

	// The hem drags to the east. A high knee pushes one fold forward, and the
	// shorter creases all die away at a narrow waist below the diagonal sash.
	private static void mantle(KingdomLot p) {
		tier(p,8,9,-7,8,-6,5,INK);
		tier(p,10,11,-7,8,-6,5,SHALE);
		tier(p,12,13,-7,7,-6,5,CHAR);
		tier(p,14,16,-6,7,-5,4,GREY);
		tier(p,17,20,-6,6,-5,4,GREY);
		tier(p,21,23,-5,5,-5,3,FOLD);
		tier(p,24,25,-5,5,-4,3,DARK);
		tier(p,26,29,-6,5,-5,3,GREY);
		tier(p,30,33,-7,6,-5,3,FOLD);
		tier(p,34,35,-6,6,-4,3,GREY);
		p.box(-5,8,4,-3,10,6,CHAR);
		p.box(-4,11,4,-3,17,5,FOLD);
		p.box(-4,17,4,-2,19,5,EDGE);
		p.box(-3,20,3,-2,21,4,HEM);
		p.box(-2,8,4,-1,16,5,INK);
		p.box(-2,17,4,-1,22,4,SHALE);
		p.box(0,8,5,1,13,6,CHAR);
		p.box(1,13,4,2,19,5,FOLD);
		p.box(2,18,3,3,23,4,EDGE);
		p.box(4,9,4,5,14,5,SHALE);
		p.box(4,14,3,5,17,4,FOLD);
		p.box(5,10,-6,6,13,-4,DARK);
		p.box(2,11,-6,3,19,-5,SHALE);
		p.box(-4,12,-5,-3,22,-4,CHAR);
		p.box(1,20,-5,2,27,-5,DARK);
		// Rift running up the leeward side of the robe. Its separated
		// outer fold catches a narrow line of light from the brazier.
		p.box(-7,10,-1,-6,15,1,SHALE);
		p.box(-7,11,2,-7,13,3,Blocks.AIR);
		p.box(-6,14,1,-6,18,2,CHAR);
		p.box(-6,19,1,-5,22,2,FOLD);
		p.box(-5,21,2,-5,24,2,HEM);
		p.box(6,10,2,7,12,3,DARK);
		p.box(6,13,2,6,16,3,SHALE);
		p.box(5,16,2,5,19,3,CHAR);
		p.box(4,19,2,4,22,3,GREY);
		p.stair(-4,20,5,TRIM,NORTH);
		p.stair(-3,20,5,TRIM,NORTH);
		p.stair(2,20,5,STEPS,NORTH);
		p.stair(1,20,5,STEPS,NORTH);
		p.box(-4,24,3,4,24,3,GREEN);
		p.put(1,24,4,BRASS);
		p.put(1,25,4,SOCKET);
		for (int x=-5;x<=5;x++) {
			int y=30-x/2, z=Math.abs(x)<4?4:3;
			p.box(x,y,z,x,y+1,z,HEM);
			p.put(x,y-1,z,CHAR);
			p.put(x,33-Math.abs(x)/2,-5,EDGE);
		}
		p.box(-4,32,4,-2,34,4,GREEN);
		p.put(-3,33,5,SOCKET);
		p.put(-3,32,5,BRASS);
		p.box(2,27,4,4,28,4,SHALE);
		p.box(4,26,3,5,27,3,CHAR);
		p.box(-5,26,3,-4,28,3,CHAR);
		p.box(-4,28,3,-3,30,3,SHALE);
		p.put(-4,31,3,GREEN);
		p.stair(4,31,3,TRIM,WEST);
		p.stair(3,32,4,TRIM,WEST);
	}

	private static void tier(KingdomLot p,int lo,int hi,int left,int right,int back,int front,Block block) {
		p.box(left+2,lo,back,right-2,hi,front,block);
		p.box(left+1,lo,back+1,right-1,hi,front-1,block);
		p.box(left,lo,back+2,right,hi,front-2,block);
	}

	private static void hood(KingdomLot p) {
		// Undercut the cowl. The recess has no features, only a broken strip of copper at the lip.
		tier(p,35,36,-6,5,-4,4,CHAR);
		tier(p,37,39,-6,5,-4,4,GREY);
		tier(p,40,42,-5,4,-4,5,FOLD);
		tier(p,43,44,-5,3,-3,5,HEM);
		tier(p,45,45,-4,2,-2,4,EDGE);
		tier(p,46,46,-3,2,-2,2,GREY);
		p.box(-2,47,-2,0,47,0,CHAR);
		p.put(-2,48,-2,Blocks.POLISHED_TUFF_SLAB);
		p.box(-4,37,2,2,41,5,Blocks.AIR);
		p.box(-3,42,2,1,42,5,Blocks.AIR);
		p.box(-4,37,1,2,41,1,INK);
		p.box(-3,42,1,1,42,1,DARK);
		p.box(-2,43,3,0,43,4,DARK);
		p.box(-3,43,5,1,43,5,PALE);
		p.box(-4,42,5,-3,42,5,EDGE);
		p.box(1,42,5,2,42,5,EDGE);
		p.box(-5,37,3,-5,41,4,HEM);
		p.corbel(-4,41,4,TRIM,WEST);
		p.corbel(2,41,4,TRIM,EAST);
		p.stair(-4,38,4,STEPS,WEST);
		p.stair(2,37,4,STEPS,EAST);
		p.stair(-3,44,5,TRIM,EAST);
		p.corbel(0,42,5,TRIM,NORTH);
		p.box(3,37,3,3,41,4,HEM);
		p.box(-4,35,4,-3,37,4,GREEN);
		p.box(1,35,4,3,36,4,BRASS);
		p.box(-2,35,4,0,35,4,DARK);
		p.box(1,44,4,2,44,4,CHAR);
		p.box(1,45,2,1,45,4,CHAR);
		p.put(1,46,2,Blocks.AIR);
		p.put(1,44,5,Blocks.AIR);
		p.put(2,43,5,SHALE);
		p.box(3,38,-3,4,41,-2,DARK);
	}

	private static void plumb(KingdomLot p) {
		p.box(5,28,-3,7,33,2,SHALE);
		p.box(6,30,-2,8,32,1,FOLD);
		p.box(6,25,-2,8,29,1,GREY);
		p.box(7,24,1,9,27,3,FOLD);
		p.box(7,25,3,9,28,3,GREEN);
		p.box(7,27,4,9,29,5,EDGE);
		p.box(7,28,6,9,28,6,HEM);
		p.put(7,29,5,PALE);
		p.put(9,29,5,Blocks.POLISHED_ANDESITE_SLAB);
		p.box(8,17,6,8,27,6,Blocks.IRON_CHAIN);
		p.put(8,16,6,SOCKET);
		p.box(7,14,5,9,15,7,BRASS);
		p.box(6,14,6,10,14,6,GREEN);
		p.box(8,14,4,8,14,8,GREEN);
		p.box(7,13,6,9,13,6,BRASS);
		p.box(8,13,5,8,13,7,BRASS);
		p.put(8,12,6,SOCKET);
		p.c.state(8,11,6,Blocks.CUT_COPPER_SLAB.waxed().exposed().defaultBlockState()
				.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
	}

	private static void brazier(KingdomLot p) {
		p.box(-8,30,-3,-6,34,1,GREY);
		p.box(-9,29,-2,-7,32,1,SHALE);
		p.box(-11,30,0,-9,33,2,FOLD);
		p.box(-11,33,1,-8,35,3,HEM);
		p.box(-11,35,1,-8,35,3,GREEN);
		p.box(-11,36,1,-9,37,3,EDGE);
		p.box(-12,37,2,-11,38,3,HEM);
		p.box(-12,38,0,-8,38,4,DARK);
		p.box(-12,39,0,-8,39,4,BRASS);
		p.box(-11,39,1,-9,39,3,Blocks.SHROOMLIGHT);
		// A carved flame, leaning away from the crater. No fire or flowing blocks.
		p.box(-11,40,1,-9,43,3,Blocks.STAINED_GLASS.orange());
		p.box(-11,40,2,-10,44,2,Blocks.SHROOMLIGHT);
		p.box(-10,40,3,-10,42,3,Blocks.OCHRE_FROGLIGHT);
		p.box(-12,40,1,-12,42,2,Blocks.STAINED_GLASS.red());
		p.box(-10,43,1,-9,46,2,Blocks.STAINED_GLASS.yellow());
		p.box(-9,44,1,-9,46,1,Blocks.SHROOMLIGHT);
		p.box(-9,46,0,-9,47,1,Blocks.STAINED_GLASS.orange());
		p.put(-9,48,0,Blocks.STAINED_GLASS.red());
		p.put(-11,45,2,Blocks.STAINED_GLASS.orange());
		p.box(-8,40,2,-8,42,2,Blocks.STAINED_GLASS.red());
		p.put(-8,43,2,Blocks.STAINED_GLASS.orange());
	}

	// The bob still hangs over its old datum. A low seat looks across
	// the transit marks towards the crushed end of the plinth.
	private static void measuringCourt(KingdomLot p) {
		p.box(3,0,6,6,0,8,Blocks.COARSE_DIRT);
		p.box(6,0,4,10,0,7,ASHLAR);
		p.box(7,0,5,9,0,7,EDGE);
		p.put(8,0,6,SOCKET);
		p.put(8,0,5,GREEN);
		p.put(8,0,7,GREEN);
		p.put(7,0,6,GREEN);
		p.put(9,0,6,GREEN);
		p.box(7,0,8,10,0,8,Blocks.MOSSY_COBBLESTONE);
		p.put(7,1,8,Blocks.MOSS_CARPET);
		p.box(10,1,4,10,1,5,CUT);
		p.stair(10,1,6,STEPS,EAST);
		p.stair(10,1,7,STEPS,EAST);
		p.put(10,1,8,CUT);
		p.put(10,2,8,Blocks.LANTERN);
		p.box(11,0,3,12,0,6,Blocks.PODZOL);
		p.box(11,1,4,11,1,6,Blocks.MOSS_BLOCK);
		p.put(12,1,4,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(11,2,4,Blocks.FERN);
		p.put(11,2,6,Blocks.AZALEA);
		p.put(11,1,7,Blocks.MOSS_CARPET);
		p.put(12,1,6,Blocks.SHORT_GRASS);
		p.box(5,0,9,8,0,10,Blocks.ROOTED_DIRT);
		p.put(8,1,9,Blocks.FERN);
		p.put(7,1,9,Blocks.SHORT_GRASS);
		p.put(6,1,10,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(5,1,9,Blocks.SHORT_GRASS);
		p.put(4,0,8,Blocks.ROOTED_DIRT);
		p.put(4,1,8,Blocks.POPPY);
		p.put(2,0,9,Blocks.ANDESITE);
		p.put(1,0,10,Blocks.ROOTED_DIRT);
		p.put(-2,0,10,Blocks.CRACKED_STONE_BRICKS);
		p.put(-5,0,11,Blocks.MOSSY_COBBLESTONE);
		p.put(-2,0,12,Blocks.POLISHED_TUFF);
		p.put(-5,0,12,Blocks.ANDESITE);

		p.box(-11,0,2,-9,0,6,Blocks.PODZOL);
		p.box(-10,0,5,-7,0,8,Blocks.ROOTED_DIRT);
		p.box(-8,0,8,-6,0,10,Blocks.PODZOL);
		p.box(-10,1,4,-9,1,7,Blocks.MOSS_BLOCK);
		p.box(-9,1,6,-8,1,7,SHALE);
		p.put(-8,2,6,Blocks.CRACKED_DEEPSLATE_TILES);
		p.put(-9,2,6,Blocks.COBBLED_DEEPSLATE_SLAB);
		p.put(-10,2,7,Blocks.FERN);
		p.put(-10,2,5,Blocks.AZALEA);
		p.put(-11,1,6,Blocks.TUFF_SLAB);
		p.put(-9,1,8,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-8,1,9,Blocks.FERN);
		p.put(-7,1,10,Blocks.SHORT_GRASS);
		p.put(-6,1,9,Blocks.MOSS_CARPET);
		p.put(-7,1,8,Blocks.POPPY);
		p.put(-6,0,8,Blocks.ROOTED_DIRT);
		p.put(-6,1,8,Blocks.POPPY);
		p.put(-5,0,9,Blocks.COARSE_DIRT);
		p.put(-5,1,9,Blocks.DEAD_BUSH);
		p.box(-7,0,-8,-4,0,-6,Blocks.PODZOL);
		p.put(-6,1,-7,Blocks.FERN);
		p.put(-5,1,-6,Blocks.AZALEA);
		p.put(-4,1,-6,Blocks.SHORT_GRASS);
		p.box(-2,0,-7,2,0,-6,HEM);
		p.box(-1,0,-9,1,0,-8,Blocks.COARSE_DIRT);
		p.put(1,0,-10,Blocks.COARSE_DIRT);
	}
}
