package com.powers.mixin;

import com.powers.client.VesselControlClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Apply local look input before vanilla derives first or third person view from the remote body. */
@Mixin(Camera.class)
public abstract class VesselCameraMixin {
	@Inject(method = "alignWithEntity", at = @At("HEAD"))
	private void powers$predictVesselLook(float partialTick, CallbackInfo ci) {
		VesselControlClient.predictLook(Minecraft.getInstance());
	}
}
