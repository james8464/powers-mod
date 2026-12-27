package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A local building tradition, ordered from the footings to the roof ridge.
 * Pigment belongs to the canopy and the transom. The other courses keep their natural colours. */
record HouseStyle(Block foot, Block lower, Block upper, Block post, Block timber, Block stair, Block slab,
                  Block screen, Block transom, Block roof, Block tile, Block ridge) {
	private static final HouseStyle[] STYLES={
			new HouseStyle(Blocks.TUFF_BRICKS,Blocks.BRICKS,Blocks.CALCITE,
					Blocks.DARK_OAK_WOOD,Blocks.STRIPPED_OAK_WOOD,Blocks.DARK_OAK_STAIRS,Blocks.DARK_OAK_SLAB,
					Blocks.SPRUCE_TRAPDOOR,Blocks.STAINED_GLASS_PANE.orange(),
					Blocks.RED_NETHER_BRICKS,Blocks.RED_NETHER_BRICK_STAIRS,Blocks.RED_NETHER_BRICK_SLAB),
			new HouseStyle(Blocks.CUT_SANDSTONE,Blocks.SMOOTH_SANDSTONE,Blocks.SMOOTH_QUARTZ,
					Blocks.CUT_RED_SANDSTONE,Blocks.CUT_SANDSTONE,Blocks.SMOOTH_SANDSTONE_STAIRS,Blocks.SMOOTH_SANDSTONE_SLAB,
					Blocks.ACACIA_TRAPDOOR,Blocks.STAINED_GLASS_PANE.orange(),
					Blocks.CUT_COPPER.waxed().exposed(),Blocks.CUT_COPPER_STAIRS.waxed().exposed(),
					Blocks.CUT_COPPER_SLAB.waxed().exposed()),
			new HouseStyle(Blocks.MUD_BRICKS,Blocks.CUT_SANDSTONE,Blocks.SMOOTH_SANDSTONE,
					Blocks.STRIPPED_OAK_WOOD,Blocks.SMOOTH_SANDSTONE,Blocks.OAK_STAIRS,Blocks.OAK_SLAB,
					Blocks.OAK_TRAPDOOR,Blocks.STAINED_GLASS_PANE.yellow(),
					Blocks.BRICKS,Blocks.BRICK_STAIRS,Blocks.BRICK_SLAB),
			new HouseStyle(Blocks.MOSSY_STONE_BRICKS,Blocks.SPRUCE_PLANKS,Blocks.STRIPPED_OAK_WOOD,
					Blocks.SPRUCE_WOOD,Blocks.STRIPPED_SPRUCE_WOOD,Blocks.SPRUCE_STAIRS,Blocks.SPRUCE_SLAB,
					Blocks.SPRUCE_TRAPDOOR,Blocks.STAINED_GLASS_PANE.yellow(),
					Blocks.DARK_PRISMARINE,Blocks.DARK_PRISMARINE_STAIRS,Blocks.DARK_PRISMARINE_SLAB),
			new HouseStyle(Blocks.PRISMARINE_BRICKS,Blocks.QUARTZ_BRICKS,Blocks.SMOOTH_QUARTZ,
					Blocks.STRIPPED_SPRUCE_WOOD,Blocks.SPRUCE_PLANKS,Blocks.SPRUCE_STAIRS,Blocks.SPRUCE_SLAB,
					Blocks.SPRUCE_TRAPDOOR,Blocks.STAINED_GLASS_PANE.lightBlue(),
					Blocks.CUT_COPPER.waxed().oxidized(),Blocks.CUT_COPPER_STAIRS.waxed().oxidized(),
					Blocks.CUT_COPPER_SLAB.waxed().oxidized()),
			new HouseStyle(Blocks.DEEPSLATE_BRICKS,Blocks.TUFF_BRICKS,Blocks.STONE_BRICKS,
					Blocks.POLISHED_DEEPSLATE,Blocks.POLISHED_TUFF,Blocks.DEEPSLATE_BRICK_STAIRS,Blocks.DEEPSLATE_BRICK_SLAB,
					Blocks.DARK_OAK_TRAPDOOR,Blocks.STAINED_GLASS_PANE.blue(),
					Blocks.DEEPSLATE_TILES,Blocks.DEEPSLATE_TILE_STAIRS,Blocks.DEEPSLATE_TILE_SLAB),
			new HouseStyle(Blocks.DEEPSLATE_BRICKS,Blocks.STRIPPED_DARK_OAK_WOOD,Blocks.DYED_TERRACOTTA.white(),
					Blocks.DARK_OAK_WOOD,Blocks.CHERRY_PLANKS,Blocks.DARK_OAK_STAIRS,Blocks.DARK_OAK_SLAB,
					Blocks.CHERRY_TRAPDOOR,Blocks.STAINED_GLASS_PANE.pink(),
					Blocks.DEEPSLATE_TILES,Blocks.DEEPSLATE_TILE_STAIRS,Blocks.DEEPSLATE_TILE_SLAB)
	};

	static HouseStyle of(KingdomLot p) {
		return STYLES[p.c.index];
	}
}
