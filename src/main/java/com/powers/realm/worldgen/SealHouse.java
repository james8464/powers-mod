package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CHISELED_BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OAK_BUTTON;
import static net.minecraft.world.level.block.Blocks.OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_ORANGE_TULIP;
import static net.minecraft.world.level.block.Blocks.POTTED_OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POTTED_POPPY;
import static net.minecraft.world.level.block.Blocks.POTTED_WHITE_TULIP;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WATER_CAULDRON;

/** The six neighbours left gifts downstairs. Upstairs, the painter's evidence is still on the wall. */
final class SealHouse {
	private SealHouse() {}

	static void doorstep(KingdomLot h) {
		// A delivery barrel and flowers, under the left eave. The middle four tiles stay clear.
		h.workstation(-4,1,12,BARREL);
		h.put(-4,2,12,POTTED_WHITE_TULIP);
		h.put(-3,1,12,POTTED_ORANGE_TULIP);
		h.put(-4,1,13,POTTED_OXEYE_DAISY);
		h.put(-5,1,13,POTTED_POPPY);
		h.put(-3,1,14,POTTED_FERN);
		h.stair(2,1,12,SPRUCE_STAIRS,Direction.NORTH);
		h.stair(3,1,12,SPRUCE_STAIRS,Direction.NORTH);
		h.put(4,1,13,POTTED_ORANGE_TULIP);
		h.put(3,1,14,POTTED_WHITE_TULIP);
	}

	static void study(KingdomLot h) {
		// Two writing leaves. The central aisle reaches the lectern from either side.
		h.workstation(-2,13,0,BARREL);
		h.topSlab(-1,13,0,DARK_OAK_SLAB);
		h.topSlab(1,13,0,DARK_OAK_SLAB);
		h.workstation(2,13,0,CHISELED_BOOKSHELF);
		h.put(-2,14,0,LANTERN);
		h.put(-1,14,0,CARPET.white());
		h.put(1,14,0,CARPET.black());
		h.put(2,14,0,FLOWER_POT);
		h.stair(-1,13,-2,SPRUCE_STAIRS,Direction.NORTH);
		h.put(-2,13,-2,CARPET.brown());
		h.put(1,13,-2,CARPET.brown());

		// A strip of canvas caught on two tacks. The exposed backing is paler than the walls.
		h.box(-2,13,-9,1,16,-9,DARK_OAK_PLANKS);
		h.box(-1,14,-10,0,15,-10,STRIPPED_BIRCH_WOOD);
		h.box(-1,14,-9,0,15,-9,AIR);
		for (int x:new int[]{-2,1}) {
			h.workstation(x,15,-8,OAK_BUTTON);
			h.corbel(x,13,-8,SPRUCE_STAIRS,Direction.NORTH);
		}
		h.put(-1,14,-9,CARPET.white());
		h.put(0,13,-8,CARPET.white());
		h.put(-1,13,-7,CARPET.black());

		// Window seat, shallow wash basin and two sleeping mats in the sun.
		h.stair(-3,13,10,OAK_STAIRS,Direction.SOUTH);
		h.stair(-2,13,10,OAK_STAIRS,Direction.SOUTH);
		h.put(-1,13,10,BOOKSHELF);
		h.put(-1,14,10,POTTED_ORANGE_TULIP);
		h.state(0,13,10,WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,2));
		h.put(1,13,10,FLOWER_POT);
		h.box(-3,13,8,-2,13,8,CARPET.yellow());
		h.box(1,13,9,2,13,9,CARPET.orange());
		h.put(-4,13,9,STRIPPED_SPRUCE_WOOD);
		h.put(-4,14,9,LANTERN);
	}
}
