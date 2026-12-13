package com.powers.thermal;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/** Preserve water and lava identity for magic, including fluids supplied by other mods. */
public final class MagicFluidTags {
	public static final TagKey<Fluid> WATER = TagKey.create(Registries.FLUID, Identifier.withDefaultNamespace("water"));
	public static final TagKey<Fluid> LAVA = TagKey.create(Registries.FLUID, Identifier.withDefaultNamespace("lava"));

	private MagicFluidTags() {
	}
}
