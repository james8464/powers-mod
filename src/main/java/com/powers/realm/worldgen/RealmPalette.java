package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Shared stone, enamel, light and botany for a district and its avenues. */
record RealmPalette(Block paving, Block marble, Block trim, Block seam, Block pillar, Block carving,
		Block lamp, Block lens, Block metal, Block cap, Block finial, Block cliff, Block turf, Block undergrowth,
		Block trunk, Block crown, Block flower, Block blade, Block pool) {
	private static final RealmPalette DAWN = new RealmPalette(
			Blocks.QUARTZ_BRICKS, Blocks.SMOOTH_QUARTZ, Blocks.DARK_PRISMARINE, Blocks.CUT_SANDSTONE,
			Blocks.QUARTZ_PILLAR, Blocks.CHISELED_QUARTZ_BLOCK, Blocks.SEA_LANTERN,
			Blocks.STAINED_GLASS.lightBlue(), Blocks.HONEYCOMB_BLOCK, Blocks.SMOOTH_QUARTZ_SLAB,
			Blocks.SANDSTONE_WALL, Blocks.CALCITE, Blocks.MOSS_BLOCK, Blocks.GRASS_BLOCK, Blocks.CHERRY_WOOD,
			Blocks.CHERRY_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.YELLOW_POPLAR_LEAVES,
			Blocks.STAINED_GLASS.cyan());

	private static final RealmPalette ASH = new RealmPalette(
			Blocks.DEEPSLATE_TILES, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.TUFF_BRICKS,
			Blocks.POLISHED_BASALT, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.PEARLESCENT_FROGLIGHT,
			Blocks.STAINED_GLASS.gray(), Blocks.POLISHED_ANDESITE, Blocks.POLISHED_BLACKSTONE_SLAB,
			Blocks.POLISHED_BLACKSTONE_WALL, Blocks.BASALT, Blocks.BLACKSTONE, Blocks.SMOOTH_BASALT,
			Blocks.DARK_OAK_WOOD, Blocks.STAINED_GLASS.black(), Blocks.STAINED_GLASS.lightGray(),
			Blocks.CHISELED_DEEPSLATE, Blocks.TINTED_GLASS);

	private static final RealmPalette TIDE = new RealmPalette(
			Blocks.POLISHED_CALCITE_BRICKS, Blocks.CALCITE, Blocks.DARK_PRISMARINE, Blocks.PRISMARINE,
			Blocks.CALCITE_PILLAR, Blocks.CHISELED_QUARTZ_BLOCK, Blocks.SEA_LANTERN,
			Blocks.STAINED_GLASS.cyan(), Blocks.PRISMARINE_BRICKS, Blocks.POLISHED_CALCITE_SLAB,
			Blocks.PRISMARINE_WALL, Blocks.TUFF, Blocks.PALE_MOSS_BLOCK, Blocks.PRISMARINE,
			Blocks.PALE_OAK_WOOD, Blocks.PALE_OAK_LEAVES, Blocks.STAINED_GLASS.lightBlue(),
			Blocks.WARPED_WART_BLOCK, Blocks.STAINED_GLASS.blue());

	static RealmPalette of(RealmAtlas realm) {
		return switch (realm) {
			case LIGHT -> DAWN;
			case DARK -> ASH;
			case BETWEEN -> TIDE;
		};
	}
}
