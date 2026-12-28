package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CRACKED_DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_CALCITE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;

/** Material ramps sampled from the WorldEdit wall study. No doors, fixtures or oriented blocks
 * are remapped, and the path, weathering and decorative courses retain their original datum. */
final class StoneFinish {
	private static final Block[] ASH={POLISHED_BLACKSTONE, POLISHED_BLACKSTONE_BRICKS, POLISHED_BLACKSTONE_BRICKS,
			CRACKED_DEEPSLATE_BRICKS, DEEPSLATE_BRICKS, DEEPSLATE_BRICKS, DEEPSLATE_TILES, POLISHED_DEEPSLATE};
	private static final Block[] SALT={TUFF_BRICKS, TUFF_BRICKS, STONE_BRICKS, STONE_BRICKS, ANDESITE,
			POLISHED_ANDESITE, STONE, STONE_BRICKS};
	private static final Block[] IVORY={SMOOTH_SANDSTONE, CUT_SANDSTONE, SMOOTH_SANDSTONE, POLISHED_CALCITE_BRICKS,
			CALCITE, QUARTZ_BRICKS, SMOOTH_QUARTZ, SMOOTH_QUARTZ};
	private static final Block[] PEARL={DARK_PRISMARINE, DARK_PRISMARINE, PRISMARINE, PRISMARINE_BRICKS,
			PRISMARINE_BRICKS, CUT_COPPER.waxed().oxidized(), CUT_COPPER.waxed().oxidized(), PRISMARINE_BRICKS};

	private StoneFinish() {}

	static RealmLandscape.Painter dress(RealmAtlas realm,RealmLandscape.Painter output) {
		return (x,y,z,state) -> output.set(x,y,z,shade(realm,x,y-64,z,state));
	}

	static BlockState shade(RealmAtlas realm,int x,int height,int z,BlockState state) {
		if(height<=0) return state;
		Block b=state.getBlock();
		Block[] ramp;
		if (b==POLISHED_BLACKSTONE_BRICKS || b==DEEPSLATE_BRICKS) ramp=ASH;
		else if (b==STONE_BRICKS) ramp=SALT;
		else if (b==QUARTZ_BRICKS || b==POLISHED_CALCITE_BRICKS) ramp=IVORY;
		else if (b==PRISMARINE_BRICKS) ramp=PEARL;
		else return state;
		int band=StoneAtlas.tone(x,height*(realm==RealmAtlas.BETWEEN?2:1),z);
		return ramp[band].defaultBlockState();
	}
}
