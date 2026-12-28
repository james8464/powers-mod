package com.powers.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.powers.power.abilities.FlightAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Optional Everlasting Abilities bridge. Flight grants share vanilla's single mayfly bit. */
@Pseudo
@Mixin(targets = "org.cyclops.everlastingabilities.ability.AbilityTypeSpecialFlight", remap = false)
abstract class EverlastingFlightMixin {
	@Inject(method = "onChangedLevel(Lnet/minecraft/world/entity/player/Player;II)V", at = @At("HEAD"), require = 0)
	private void powers$rememberHover(Player player, int from, int to, CallbackInfo ci,
			@Share("hover") LocalBooleanRef hover) {
		hover.set(player.getAbilities().flying);
	}

	@Inject(method = "onChangedLevel(Lnet/minecraft/world/entity/player/Player;II)V", at = @At("RETURN"), require = 0)
	private void powers$handoffFlight(Player player, int from, int to, CallbackInfo ci,
			@Share("hover") LocalBooleanRef hover) {
		if (player instanceof ServerPlayer pilot && (from > 0) != (to > 0)) {
			FlightAbility.externalGrantChanged(pilot, to > 0, hover.get());
		}
	}
}
