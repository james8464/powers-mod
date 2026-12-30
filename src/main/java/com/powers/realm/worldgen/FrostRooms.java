package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CAKE;
import static net.minecraft.world.level.block.Blocks.CAMPFIRE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CAULDRON;
import static net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.POTTED_BLUE_ORCHID;
import static net.minecraft.world.level.block.Blocks.POTTED_LILY_OF_THE_VALLEY;
import static net.minecraft.world.level.block.Blocks.POTTED_OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_SPRUCE_SAPLING;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.SMOKER;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** A set table, with two seats still warm. One wing faces the fire and the other the ice. */
final class FrostRooms {
	private static final Block POST=STRIPPED_SPRUCE_WOOD, DARK=STRIPPED_DARK_OAK_WOOD, MARBLE=SMOOTH_QUARTZ;
	private static final Block RUG=WOOL.lightGray(), LIGHT=OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private FrostRooms() {}

	static void paint(KingdomCanvas c,KingdomLot p) {
		if (c.near(-7,-17,7,-7)) porch(c,p);
		if (c.near(-8,-7,8,8)) parlour(c,p);
		if (c.near(7,-11,16,3)) stairwell(c,p);
		if (c.near(-19,-14,-7,2)) fireside(c,p);
	}

	private static void porch(KingdomCanvas c,KingdomLot p) {
		for (int z=-16;z<-7;z++) {
			c.box(-1,0,z,1,0,z,z%4==0?WOOL.gray():RUG);
			if (z%4==0) {
				c.box(-4,5,z,4,5,z,DARK);
				p.hanging(0,4,z);
			}
		}
		for (int s:SIDES) {
			c.box(s*4,1,-10,s*4,4,-8,BOOKSHELF);
			c.box(s*3,1,-10,s*3,1,-8,SPRUCE_SLAB);
			c.put(s*3,1,-11,BARREL);
			c.put(s*3,2,-11,s>0?LANTERN:POTTED_SPRUCE_SAPLING);
			c.put(s*2,1,-16,POST);
			c.put(s*2,2,-16,LANTERN);
			for (int z=-15;z<=-12;z++) c.stair(s*4,1,z,SPRUCE_STAIRS,s<0?WEST:EAST);
			for (int z=-16;z<=-8;z+=4) {
				c.box(s*4,1,z,s*4,5,z,POST);
				p.corbel(s*3,4,z,DARK_OAK_STAIRS,s<0?WEST:EAST);
			}
			c.put(s*2,1,-8,CHISELED_BOOKSHELF);
			c.box(s*2,2,-8,s*2,4,-8,DARK);
		}
	}

	private static void parlour(KingdomCanvas c,KingdomLot p) {
		c.box(-6,8,-6,6,8,7,MARBLE);
		for (int i=0;i<3;i++) {
			int edge=6-i;
			for (int s:SIDES) {
				c.box(s*edge,6+i,-edge,s*edge,7+i,edge,DARK_OAK_PLANKS);
				c.box(-edge,6+i,s*edge,edge,7+i,s*edge,i==0?DARK:MARBLE);
			}
		}
		c.box(-4,8,-4,4,8,4,MARBLE);
		c.box(-2,8,-2,2,8,2,PALE_OAK_PLANKS);
		c.box(-5,0,-3,5,0,3,RUG);
		c.box(-4,0,-4,4,0,4,RUG);
		c.box(-2,0,-5,2,0,5,RUG);
		c.box(-1,0,-7,1,0,6,RUG);
		for (int s:SIDES) {
			c.box(3*s,1,-3,3*s,1,3,MARBLE);
			for (int z=-2;z<=2;z++) c.stair(3*s,1,z,SMOOTH_QUARTZ_STAIRS,s>0?EAST:WEST);
			for (int z:new int[]{-4,4}) {
				c.box(s*5,1,z,s*5,5,z,POST);
				c.box(s*4,1,z,s*4,5,z,END_ROD);
				c.put(s*4,3,z,LIGHT);
				c.put(s*4,5,z,DARK_OAK_SLAB);
				c.box(s*5,5,z,s*5,6,z,DARK);
				p.corbel(s*5,5,z-1,SPRUCE_STAIRS,SOUTH);
				p.corbel(s*5,5,z+1,SPRUCE_STAIRS,NORTH);
			}
			c.box(s*6,1,-3,s*6,1,1,DARK_OAK_SLAB);
			c.box(s*6,4,-3,s*6,4,1,DARK_OAK_PLANKS);
			c.box(s*6,1,3,s*6,5,4,BOOKSHELF);
			c.box(s*6,1,6,s*6,5,7,BOOKSHELF);
			c.put(s*6,1,5,POST);
			c.put(s*6,2,5,POTTED_LILY_OF_THE_VALLEY);
		}
		var slab=SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=-1;x<=1;x++) for (int z=-2;z<=2;z++) {
			if (x==0 && Math.abs(z)<=1) c.put(x,1,z,MARBLE);
			else c.state(x,1,z,slab);
		}
		c.put(0,2,0,POTTED_WHITE_TULIP);
		c.box(0,6,0,0,7,0,END_ROD);
		c.put(0,5,0,LIGHT);
		c.state(0,4,0,PALE_OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
		for (int s:SIDES) {
			c.put(s,5,0,PALE_OAK_SLAB);
			c.put(0,5,s,PALE_OAK_SLAB);
		}
	}

	private static void stairwell(KingdomCanvas c,KingdomLot p) {
		c.box(8,5,-9,15,5,1,SPRUCE_PLANKS);
		// The outside half of the stair well stays open until the low passage.
		for (int x=9;x<=11;x++) {
			c.stair(x,0,-7,SPRUCE_STAIRS,NORTH);
			c.box(x,0,-6,x,0,1,AIR);
		}
		for (int x:new int[]{8,12}) {
			for (int z=-6;z<=1;z++) {
				if (z==1 || z==-6) {
					c.put(x,1,z,POST);
					c.put(x,2,z,LANTERN);
				} else p.at(x,0,1).across(z,1,0,SPRUCE_FENCE);
			}
			for (int z:new int[]{-9,-3,1}) c.box(x,4,z,16,4,z,DARK);
		}
		c.box(13,1,-9,13,4,-9,BOOKSHELF);
		c.box(14,1,-9,15,1,-9,PALE_OAK_PLANKS);
		c.put(14,2,-9,FLOWER_POT);
		c.put(15,2,-9,POTTED_BLUE_ORCHID);
		c.box(15,1,-5,15,1,-3,SPRUCE_SLAB);
		c.put(14,1,0,LOOM);
		c.put(15,1,0,WOOL.white());
		c.put(15,1,1,BARREL);
		c.put(15,2,1,LANTERN);
		c.put(13,1,1,CAULDRON);
		c.box(12,0,-8,14,0,-7,RUG);
		c.box(13,0,-6,13,0,-1,RUG);
	}

	private static void fireside(KingdomCanvas c,KingdomLot p) {
		c.box(-17,5,-12,-8,5,0,SPRUCE_PLANKS);
		for (int z:new int[]{-10,-6,-2}) {
			c.box(-17,4,z,-8,4,z,DARK);
			c.box(-17,1,z,-17,5,z,POST);
			p.corbel(-16,3,z,SPRUCE_STAIRS,WEST);
		}
		c.box(-17,1,-12,-14,3,-12,BOOKSHELF);
		c.box(-17,1,-11,-14,1,-11,SPRUCE_SLAB);
		c.put(-14,1,-11,CARTOGRAPHY_TABLE);
		c.put(-14,2,-11,LANTERN);
		c.box(-12,1,-13,-10,12,-12,POLISHED_TUFF);
		c.box(-12,13,-13,-10,13,-12,TUFF_BRICKS);
		for (int x=-12;x<=-10;x+=2) {
			c.put(x,14,-13,CAMPFIRE);
			c.box(x,15,-13,x,15,-12,DEEPSLATE_TILE_SLAB);
			c.box(x,1,-11,x,4,-10,TUFF_BRICKS);
		}
		c.box(-12,4,-11,-10,6,-11,POLISHED_TUFF);
		c.box(-11,3,-11,-11,4,-11,DEEPSLATE_BRICKS);
		c.put(-11,1,-11,CAMPFIRE);
		p.across(-11,1,-10,IRON_BARS);
		c.box(-12,3,-10,-10,3,-10,DARK_OAK_SLAB);
		c.box(-12,0,-10,-10,0,-9,POLISHED_ANDESITE);
		c.box(-15,0,-8,-10,0,-3,WOOL.gray());
		c.box(-14,0,-7,-10,0,-4,WOOL.lightBlue());
		for (int x=-14;x<=-12;x++) {
			c.stair(x,1,-7,SPRUCE_STAIRS,NORTH);
			c.stair(x,1,-4,SPRUCE_STAIRS,SOUTH);
		}
		var board=DARK_OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=-14;x<=-12;x++) for (int z=-6;z<=-5;z++) c.state(x,1,z,board);
		c.put(-14,2,-6,FLOWER_POT);
		c.put(-12,2,-5,CARPET.white());
		c.put(-10,1,-4,BARREL);
		c.put(-10,2,-4,POTTED_OXEYE_DAISY);
		c.box(-17,1,0,-9,1,0,SPRUCE_PLANKS);
		c.put(-17,1,0,SMOKER);
		c.put(-16,2,0,FLOWER_POT);
		c.put(-14,2,0,CAKE);
		c.put(-10,2,0,LANTERN);
		c.put(-9,1,0,CRAFTING_TABLE);
		p.hanging(-13,3,-6);
	}
}
