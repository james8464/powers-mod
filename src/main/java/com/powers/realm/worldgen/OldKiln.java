package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A potter's close. The old firing chamber and the little house share a washing yard. */
final class OldKiln {
	private static final Block RED=Blocks.DYED_TERRACOTTA.red(), PALE=Blocks.DYED_TERRACOTTA.white();
	private static final Block MOSS=Blocks.MOSSY_STONE_BRICKS, RUBBLE=Blocks.MOSSY_COBBLESTONE;
	private static final Block CUT=Blocks.STONE_BRICKS, SPLIT=Blocks.CRACKED_STONE_BRICKS;
	private static final Block LEAF=Blocks.AZALEA_LEAVES, OAK=Blocks.OAK_LEAVES;
	private static final Block POST=Blocks.DARK_OAK_WOOD, TIMBER=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block ASH=Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;

	private OldKiln() {}

	static void build(KingdomLot p) {
		if (!p.near(-13,-11,13,11)) return;
		yard(p);
		if (p.near(-13,-11,-3,6)) {
			kiln(p.at(-8,-6,0));
			shop(p);
		}
		if (p.near(3,-8,13,6)) house(p);
	}

	private static void yard(KingdomLot p) {
		// Two wheel ruts diverge at the cracked sill. The short spur runs up to the clay bath.
		p.box(-2,1,-8,2,1,11,Blocks.AIR);
		p.line(-1,0,11,-1,0,7,Blocks.COARSE_DIRT);
		p.line(1,0,10,1,0,8,Blocks.PACKED_MUD);
		p.line(0,0,8,0,0,4,Blocks.GRAVEL);
		p.line(0,0,5,-3,0,2,Blocks.COARSE_DIRT);
		p.line(1,0,6,3,0,3,Blocks.COARSE_DIRT);
		p.box(-2,0,1,-1,0,2,Blocks.PACKED_MUD);
		p.line(1,0,3,0,0,-2,Blocks.COARSE_DIRT);
		p.put(-1,0,-2,Blocks.CLAY);
		p.put(0,0,5,SPLIT);
		p.put(1,1,7,Blocks.SHORT_GRASS);
		p.put(-2,1,5,Blocks.POPPY);
		p.put(1,1,11,Blocks.FERN);
		// A narrow sluice leads to the dipping bowls. No exposed fluid at the broken end.
		p.box(-2,0,-7,1,0,-4,Blocks.CLAY);
		p.box(-2,1,-7,1,1,-7,RUBBLE);
		p.box(-2,1,-6,-2,1,-5,MOSS);
		p.box(-1,1,-6,0,1,-6,Blocks.WATER_CAULDRON);
		p.put(1,1,-6,Blocks.CAULDRON);
		p.put(1,1,-5,Blocks.STONE_BRICK_SLAB);
		p.put(-1,1,-4,Blocks.CLAY);
		p.put(0,0,-3,Blocks.PACKED_MUD);
		p.stair(-2,1,-4,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		p.box(-2,2,-7,-2,3,-7,RED);
		p.put(-1,2,-7,RED);
		p.put(-2,4,-7,LEAF);
		p.put(-2,1,-8,Blocks.MOSS_BLOCK);
		p.put(-2,2,-8,Blocks.FERN);
		p.vine(-2,3,-6);
		p.vine(-2,2,-6);
		p.box(0,1,-8,2,1,-8,OAK);
		p.put(1,2,-8,OAK);
		// A surviving gate pier and the remains of the opposite sill.
		p.box(-6,1,8,-2,1,8,RUBBLE);
		p.put(-5,2,8,LEAF);
		p.put(-3,2,8,RED);
		p.box(-2,2,8,-2,3,8,MOSS);
		p.put(-2,4,8,Blocks.CHISELED_STONE_BRICKS);
		p.put(-2,5,8,Blocks.FLOWERING_AZALEA_LEAVES);
		for (int y=1;y<=4;y++) p.vine(-2,y,9);
		p.put(-4,1,9,Blocks.MOSS_CARPET);
		p.put(-3,1,10,Blocks.AZALEA);
		p.put(2,1,8,SPLIT);
		p.put(3,1,8,Blocks.COBBLESTONE_SLAB);
		p.put(4,1,9,RUBBLE);
		p.put(5,1,9,OAK);
		p.put(6,1,8,Blocks.POPPY);
	}

	// An octagonal, open-topped kiln. Its east shoulder has slumped into the firebox.
	private static void kiln(KingdomLot p) {
		p.box(-4,1,-4,4,1,4,Blocks.AIR);
		p.box(-3,0,-3,3,0,3,Blocks.BRICKS);
		p.box(-2,0,-2,2,0,2,ASH);
		p.box(-1,0,3,1,0,4,Blocks.BLACKSTONE);
		p.box(-1,1,-3,1,5,-3,Blocks.BRICKS);
		p.box(-1,1,-2,1,3,-2,ASH);
		p.put(0,1,-2,Blocks.OCHRE_FROGLIGHT);
		p.put(0,1,-1,Blocks.COPPER_GRATE.waxed().weathered());
		p.put(0,2,-2,Blocks.BLACKSTONE);
		p.box(-1,5,-3,0,6,-3,RED);
		p.put(-1,7,-3,Blocks.BRICK_SLAB);
		p.stair(1,6,-3,Blocks.BRICK_STAIRS,Direction.WEST);
		for (int side:new int[]{-1,1}) {
			int x=side*3;
			p.box(x,1,-1,x,2,1,Blocks.BRICKS);
			p.box(x,1,-1,x,1,1,side<0?MOSS:SPLIT);
			p.box(side*2,1,-2,side*2,3,-2,RED);
			p.box(side*2,1,-1,side*2,2,-1,ASH);
			p.box(side*2,1,-3,side*2,2,-3,Blocks.BRICKS);
			p.box(side*2,1,2,side*2,2,2,Blocks.BRICKS);
			p.box(side,1,3,side,2,3,Blocks.RED_NETHER_BRICKS);
			p.stair(side,1,4,Blocks.BRICK_STAIRS,Direction.NORTH);
			p.box(side,1,2,side,3,2,ASH);
			p.put(side,3,3,Blocks.BRICKS);
			p.put(side,4,3,Blocks.BRICK_SLAB);
		}
		p.corbel(0,3,3,Blocks.BRICK_STAIRS,Direction.NORTH);
		p.put(0,4,3,RED);
		p.box(-3,3,-1,-3,4,1,RED);
		p.put(-3,5,-1,LEAF);
		p.put(-3,5,0,LEAF);
		p.put(-3,4,2,LEAF);
		p.put(-3,3,2,MOSS);
		p.put(-3,2,2,RUBBLE);
		p.put(-3,1,2,RUBBLE);
		p.box(-2,3,1,-2,3,2,Blocks.BRICKS);
		p.box(-2,1,1,-2,2,1,ASH);
		p.put(-2,1,0,Blocks.BLACKSTONE);
		p.stair(-2,2,0,Blocks.BLACKSTONE_STAIRS,Direction.WEST);
		p.vine(-3,3,3);
		p.vine(-3,2,3);
		p.put(2,1,1,Blocks.BRICK_SLAB);
		p.put(2,1,0,Blocks.BRICKS);
		p.put(1,1,0,Blocks.BLACKSTONE_SLAB);
		p.put(3,3,-1,Blocks.BRICK_SLAB);
		p.box(-2,1,-4,0,1,-4,RUBBLE);
		p.box(-1,2,-4,0,2,-4,LEAF);
		p.put(-1,3,-4,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void shop(KingdomLot p) {
		p.box(-12,1,-1,-3,1,5,Blocks.AIR);
		p.box(-12,0,-1,-3,0,5,Blocks.PACKED_MUD);
		p.box(-10,0,0,-8,0,2,Blocks.CLAY);
		p.line(-7,0,0,-5,0,2,Blocks.TERRACOTTA);
		p.box(-4,0,1,-3,0,2,SPLIT);
		p.box(-12,1,-7,-12,1,4,MOSS);
		p.box(-12,2,-2,-12,3,2,RED);
		p.box(-12,2,3,-12,4,3,POST);
		p.box(-12,2,-3,-12,4,-3,RUBBLE);
		p.put(-12,4,-2,RED);
		p.put(-12,5,-3,LEAF);
		p.box(-13,1,-4,-13,1,-1,OAK);
		p.box(-13,2,-3,-13,3,-2,LEAF);
		p.box(-12,1,5,-7,1,5,SPLIT);
		p.put(-8,1,5,Blocks.STONE_BRICK_SLAB);
		p.box(-12,2,5,-11,2,5,RED);
		p.box(-12,1,6,-10,1,6,OAK);
		p.put(-11,2,6,LEAF);
		p.put(-10,1,4,Blocks.STONE_BRICK_SLAB);
		// Clay at the wheel, fired wares at the far end of a splintered rack.
		p.box(-11,1,-1,-11,1,3,TIMBER);
		p.put(-11,1,1,Blocks.CRAFTING_TABLE);
		p.put(-11,2,3,Blocks.POTTED_DEAD_BUSH);
		p.put(-11,2,2,Blocks.FLOWER_POT);
		p.put(-11,2,0,Blocks.CLAY);
		p.workstation(-9,1,1,Blocks.GRINDSTONE);
		p.stair(-9,1,2,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.box(-6,1,-1,-3,1,-1,TIMBER);
		p.put(-6,2,-1,Blocks.FLOWER_POT);
		p.put(-5,2,-1,Blocks.FLOWER_POT);
		p.workstation(-4,1,-1,Blocks.STONECUTTER);
		p.put(-3,2,-1,Blocks.POTTED_FERN);
		p.box(-3,1,3,-3,1,5,RUBBLE);
		p.put(-3,2,4,RED);
		p.put(-3,2,5,LEAF);
		p.put(-4,1,5,OAK);
	}

	private static void house(KingdomLot p) {
		p.box(3,1,-7,11,1,5,Blocks.AIR);
		p.box(3,0,-7,11,0,5,Blocks.SPRUCE_PLANKS);
		p.box(3,0,0,6,0,3,Blocks.PACKED_MUD);
		p.box(3,0,1,4,0,2,CUT);
		// Low footings give way to a single standing window in the kitchen.
		p.box(3,1,-7,11,1,-7,RUBBLE);
		p.box(3,1,-6,3,1,0,MOSS);
		p.box(3,1,3,3,1,5,SPLIT);
		p.box(4,1,5,9,1,5,CUT);
		p.box(11,1,-7,11,1,3,MOSS);
		p.box(3,2,-7,7,3,-7,RED);
		p.box(3,4,-7,5,4,-7,RED);
		p.box(3,2,-6,3,3,-5,RED);
		p.box(3,2,-4,3,4,-4,POST);
		p.box(4,2,-7,4,5,-7,POST);
		p.box(3,1,-8,5,1,-8,LEAF);
		p.put(3,2,-8,OAK);
		p.put(3,5,-7,OAK);
		p.box(3,4,-6,3,4,-5,LEAF);
		p.box(3,2,5,4,3,5,RED);
		p.box(5,2,5,7,2,5,PALE);
		p.box(8,2,5,8,4,5,POST);
		p.box(4,4,5,7,4,5,TIMBER);
		p.put(6,2,5,Blocks.CHISELED_STONE_BRICKS);
		p.put(5,3,5,Blocks.FLOWER_POT);
		p.put(7,3,5,Blocks.POTTED_POPPY);
		p.vine(3,3,6);
		p.vine(3,2,6);
		p.vine(3,1,6);
		p.put(4,5,5,LEAF);
		p.put(5,5,5,LEAF);
		p.put(8,5,5,OAK);
		p.put(9,1,5,Blocks.STONE_BRICK_SLAB);
		// The divider survives beside a torn woven runner and a low writing table.
		p.box(7,1,-2,11,1,-2,SPLIT);
		p.box(9,2,-2,11,2,-2,RED);
		p.box(10,3,-2,11,3,-2,RED);
		p.box(11,2,-2,11,4,0,POST);
		p.box(11,2,-1,11,3,1,RED);
		p.box(11,2,2,11,2,3,RED);
		p.box(12,1,-3,12,1,1,OAK);
		p.box(12,2,-2,12,3,-1,LEAF);
		p.put(13,1,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(8,1,-6,10,1,-6,TIMBER);
		p.put(9,2,-6,Blocks.FLOWER_POT);
		p.stair(8,1,-5,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.box(5,1,-5,6,1,-3,Blocks.CARPET.red());
		p.put(6,1,-4,Blocks.CARPET.white());
		p.put(5,1,-3,Blocks.AIR);
		p.box(4,1,-6,4,1,-4,Blocks.BOOKSHELF);
		p.put(4,2,-6,Blocks.POTTED_RED_MUSHROOM);
		// The cold hearth is open to the sky where the chimney fell outwards.
		p.box(10,1,1,10,1,3,ASH);
		p.put(10,2,1,Blocks.BRICKS);
		p.put(10,2,3,Blocks.BRICKS);
		p.put(10,2,2,Blocks.CAULDRON);
		p.box(10,3,1,10,3,3,Blocks.BRICKS);
		p.put(10,4,2,Blocks.BRICK_SLAB);
		p.put(11,1,4,Blocks.BRICKS);
		p.put(12,1,4,Blocks.BRICK_SLAB);
		p.put(12,1,5,Blocks.RED_NETHER_BRICK_SLAB);
		p.put(8,1,2,Blocks.SPRUCE_PLANKS);
		p.put(8,2,2,Blocks.FLOWER_POT);
		p.stair(8,1,3,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(4,1,4,Blocks.MOSS_BLOCK);
		p.put(4,2,4,Blocks.FERN);
	}
}
