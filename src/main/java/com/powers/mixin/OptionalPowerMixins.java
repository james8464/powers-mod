package com.powers.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import java.util.List;

/** Flight hooks for packs that include Everlasting Abilities. */
public final class OptionalPowerMixins implements IMixinConfigPlugin {
	@Override
	public List<String> getMixins() {
		return FabricLoader.getInstance().isModLoaded("everlastingabilities")
				? List.of("EverlastingFlightMixin") : List.of();
	}
}
