package com.powers.mixin;

import com.powers.client.ShadowInfectionLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Multiply the vanilla skin at draw time. Never change the texture shared with the actual player. */
@Mixin(LivingEntityRenderer.class)
abstract class ShadowTintMixin {
	@Inject(method = "getModelTint", at = @At("HEAD"), cancellable = true)
	private void powers$shadowTint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> callback) {
		if (state instanceof AvatarRenderState avatar && ShadowInfectionLayer.infected(avatar)) {
			callback.setReturnValue(0xFF505256);
		}
	}
}
