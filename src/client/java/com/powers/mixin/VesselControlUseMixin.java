package com.powers.mixin;

import com.powers.client.VesselControlClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Route attack, use, and hotbar bindings before vanilla spectator actions. */
@Mixin(Minecraft.class)
public abstract class VesselControlUseMixin {
	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void powers$captureVesselButtons(CallbackInfo callback) {
		VesselControlClient.captureBindings((Minecraft) (Object) this);
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void powers$returnFromRemoteControl(CallbackInfo callback) {
		if (VesselControlClient.interceptUse()) callback.cancel();
	}
}
