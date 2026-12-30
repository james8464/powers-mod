package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Hearth, desks and sleeping galleries. The loft stairs leave the high end open
 * to the reader at the desk, with a small daylight window at the turn. */
final class HearthRooms {
	private static final int[] SIDES={-1,1};
	private static final Block WALNUT=Blocks.STRIPPED_DARK_OAK_WOOD;
	private HearthRooms() {}

	static void manor(KingdomLot p) {
		hearth(p.at(0,-7,0));
		stairs(p,-7,2,2);
		rug(p,0,1,3,2);
		for (int s : SIDES) {
			p.box(3*s,2,7,3*s,2,8,Blocks.SPRUCE_PLANKS);
			p.put(3*s,3,8,Blocks.POTTED_FERN);
			p.box(3*s,5,6,3*s,6,6,WALNUT);
			p.hanging(3*s,4,6);
			p.box(s*5,2,-5,s*5,6,-5,WALNUT);
		}
		p.box(-10,6,1,9,6,1,WALNUT);
		p.box(-8,6,1,-5,6,1,Blocks.AIR);
		p.box(-4,6,-2,5,6,-2,WALNUT);
		p.put(0,5,-2,Blocks.IRON_CHAIN);
		p.hanging(0,4,-2);
		// A coal stove and wash tub occupy the scullery. The long table
		// stands across the passage, in the family dining bay.
		p.box(-19,2,-4,-13,2,-3,Blocks.POLISHED_ANDESITE);
		p.workstation(-18,3,-3,Blocks.SMOKER);
		p.workstation(-17,3,-3,Blocks.FURNACE);
		p.put(-13,3,-3,Blocks.WATER_CAULDRON);
		p.put(-15,3,-3,Blocks.LANTERN);
		p.box(-19,2,3,-19,3,5,Blocks.BARREL);
		p.put(-18,2,4,Blocks.CRAFTING_TABLE);
		table(p.at(-15,3,0),1);
		table(p.at(12,4,0),3);
		p.box(10,6,2,16,6,2,WALNUT);
		p.hanging(13,5,2);
		p.put(16,2,7,Blocks.BARREL);
		p.put(16,3,7,Blocks.POTTED_POPPY);
		p.box(4,2,-7,9,2,-7,Blocks.SPRUCE_PLANKS);
		p.put(7,3,-7,Blocks.LANTERN);
		// A shared map room opens onto the two sleeping wings.
		p.box(3,8,0,3,12,5,Blocks.BOOKSHELF);
		p.box(-3,8,0,-3,12,5,Blocks.BOOKSHELF);
		p.put(0,8,7,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-1,8,7,Blocks.LECTERN);
		p.put(1,8,7,Blocks.DARK_OAK_PLANKS);
		p.put(1,9,7,Blocks.LANTERN);
		p.box(-2,8,1,2,8,5,Blocks.CARPET.red());
		p.box(-10,12,2,6,12,2,WALNUT);
		p.hanging(0,11,2);
		p.box(0,8,-6,1,10,-6,Blocks.BOOKSHELF);
		bed(p,-17,-4);
		bed(p,-14,-4);
		bed(p,13,-3);
		bed(p,14,-3);
		p.put(14,9,-3,Blocks.AIR);
		p.box(12,8,1,15,8,5,Blocks.CARPET.red());
		p.box(10,8,7,14,8,7,Blocks.OAK_PLANKS);
		p.put(10,9,7,Blocks.POTTED_OXEYE_DAISY);
		p.stair(12,8,6,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.box(-18,8,5,-14,8,5,Blocks.SPRUCE_PLANKS);
		p.put(-17,9,5,Blocks.LANTERN);
		p.workstation(-14,8,5,Blocks.LOOM);
	}

	static void dyers(KingdomLot p) {
		hearth(p.at(0,-6,0));
		stairs(p,5,3,1);
		rug(p,0,0,2,2);
		p.put(-5,2,4,Blocks.BARREL);
		p.put(-5,3,4,Blocks.POTTED_POPPY);
		p.box(-4,2,4,-1,2,4,Blocks.OAK_PLANKS);
		p.put(-1,3,4,Blocks.FLOWER_POT);
		p.stair(-2,2,3,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.box(-5,6,1,3,6,1,WALNUT);
		p.hanging(0,5,1);
		// Lengths of wool hang above the trough. One end remains on the loom.
		p.put(-11,2,-2,Blocks.WATER_CAULDRON);
		p.put(-10,2,-2,Blocks.CAULDRON);
		p.workstation(-9,2,-2,Blocks.LOOM);
		p.box(-12,5,-3,-9,5,-3,WALNUT);
		p.box(-11,3,-3,-11,4,-3,Blocks.WOOL.red());
		p.box(-10,3,-3,-10,4,-3,Blocks.WOOL.orange());
		p.put(-12,2,2,Blocks.BARREL);
		p.put(-12,3,2,Blocks.LANTERN);
		p.put(-10,2,2,Blocks.WOOL.white());
		bed(p,2,-5);
		bed(p,-3,-5);
		p.box(-5,8,1,2,8,3,Blocks.CARPET.red());
		p.box(-6,8,4,-3,8,4,Blocks.SPRUCE_PLANKS);
		p.put(-4,9,4,Blocks.POTTED_CORNFLOWER);
		p.put(-3,9,4,Blocks.LANTERN);
		p.box(0,8,-5,0,11,-5,Blocks.BOOKSHELF);
	}

	static void bakers(KingdomLot p) {
		hearth(p.at(2,-7,0));
		// The oven-wing eave stops where the upstairs landing begins.
		p.box(-4,8,-5,-4,9,4,Blocks.AIR);
		stairs(p,-4,3,1);
		table(p.at(3,2,0),1);
		p.box(-2,6,1,5,6,1,WALNUT);
		p.hanging(2,5,1);
		p.box(-1,2,-2,2,2,0,Blocks.CARPET.red());
		p.box(-12,2,-3,-8,2,-2,Blocks.STONE_BRICKS);
		p.workstation(-10,3,-2,Blocks.SMOKER);
		p.workstation(-9,3,-2,Blocks.FURNACE);
		p.box(-11,4,-3,-9,5,-2,Blocks.BRICKS);
		p.put(-10,4,-1,Blocks.BRICK_SLAB);
		p.put(-8,3,-2,Blocks.LANTERN);
		p.box(-12,2,3,-7,2,3,Blocks.STRIPPED_OAK_WOOD);
		p.put(-11,3,3,Blocks.CAKE);
		p.put(-8,3,3,Blocks.FLOWER_POT);
		p.put(-7,2,2,Blocks.HAY_BLOCK);
		p.put(-12,2,1,Blocks.BARREL);
		p.put(-12,3,1,Blocks.WATER_CAULDRON);
		bed(p,0,-5);
		p.box(-1,8,-2,2,8,3,Blocks.CARPET.red());
		p.box(3,8,-4,5,8,-4,Blocks.OAK_PLANKS);
		p.put(4,9,-4,Blocks.LANTERN);
		p.workstation(5,8,-4,Blocks.LECTERN);
		p.box(5,8,3,5,11,4,Blocks.BOOKSHELF);
		p.stair(3,8,-3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
	}

	private static void stairs(KingdomLot p,int x,int first,int width) {
		for (int u=x;u<x+width;u++) {
			p.box(u,7,first-5,u,7,first-2,Blocks.AIR);
			for (int i=0;i<6;i++) {
				p.stair(u,2+i,first-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				p.box(u,3+i,first-i,u,4+i,first-i,Blocks.AIR);
				if (i>0) p.corbel(u,1+i,first-i,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			}
		}
		for (int side : new int[]{x-1,x+width}) {
			p.box(side,2,first,side,3,first,WALNUT);
			p.put(side,4,first,Blocks.LANTERN);
			for (int i=2;i<=5;i++) p.at(side,first-i,1).across(0,8,0,Blocks.SPRUCE_FENCE);
		}
		p.at(x,first-4,2).workstation(0,2,0,Blocks.LECTERN);
		if (width==2) p.put(x+1,2,first-4,Blocks.BOOKSHELF);
		p.put(x-1,2,first-4,Blocks.BOOKSHELF);
		p.put(x-1,3,first-4,Blocks.LANTERN);
		p.stair(x,2,first-7,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
	}

	private static void hearth(KingdomLot p) {
		p.box(-2,2,-1,2,5,0,Blocks.STONE_BRICKS);
		p.box(-1,2,0,1,4,0,Blocks.POLISHED_ANDESITE);
		p.put(0,2,0,Blocks.CAMPFIRE);
		p.box(0,3,0,0,4,0,Blocks.AIR);
		p.box(-2,1,1,2,1,2,Blocks.POLISHED_ANDESITE);
		p.across(0,2,1,Blocks.IRON_BARS);
		for (int s : SIDES) {
			p.put(2*s,2,1,Blocks.COBBLESTONE);
			p.box(s,2,1,s,4,1,Blocks.STONE_BRICKS);
			p.corbel(s*2,4,1,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.box(3*s,2,0,3*s,5,0,Blocks.BOOKSHELF);
			p.stair(3*s,2,3,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-2,5,1,2,5,1,Blocks.DARK_OAK_SLAB);
		p.put(-2,3,1,Blocks.POTTED_FERN);
		p.put(2,3,1,Blocks.LANTERN);
		p.put(0,4,1,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void rug(KingdomLot p,int x,int z,int w,int d) {
		p.box(x-w,2,z-d,x+w,2,z+d,Blocks.CARPET.red());
		p.put(x,2,z,Blocks.CARPET.white());
		for (int side : SIDES) {
			p.put(x+side*w,2,z-d,Blocks.CARPET.orange());
			p.put(x+side*w,2,z+d,Blocks.CARPET.orange());
		}
	}

	private static void table(KingdomLot p,int width) {
		p.box(-width,2,0,width,2,0,Blocks.OAK_PLANKS);
		for (int x=-width;x<=width;x+=2) for (int s : SIDES)
			p.stair(x,2,s,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.SOUTH : Direction.NORTH);
		p.put(-width,3,0,Blocks.LANTERN);
		p.put(width,3,0,Blocks.FLOWER_POT);
	}

	private static void bed(KingdomLot p,int x,int z) {
		var bed=Blocks.BED.red().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		p.c.state(x,8,z,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.c.state(x,8,z+1,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(x+1,8,z,Blocks.SPRUCE_PLANKS);
		p.put(x+1,9,z,Blocks.LANTERN);
	}
}
