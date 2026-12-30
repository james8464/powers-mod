package com.powers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallGrassBlock;

/** Untinted tufts of the Ash Meadow. Only this grass loses its biome colour. */
public final class AshGrassBlock extends TallGrassBlock {
	AshGrassBlock(Properties properties) {
		super(properties);
	}

	public static Block tuft() {
		return Holder.GRASS;
	}

	private static final class Holder {
		static final Block GRASS = BuiltInRegistries.BLOCK.getValue(
				Identifier.fromNamespaceAndPath(PowersMod.MOD_ID, "ash_grass")) instanceof AshGrassBlock grass
				? grass : Blocks.SHORT_GRASS;
	}
}
