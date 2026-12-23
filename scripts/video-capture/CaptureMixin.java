package com.powers.capture.mixin;

import com.powers.capture.ReplayRecorder;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copy the composited game target just before the window swap. */
@Mixin(GameRenderer.class)
abstract class CaptureMixin {
	@Inject(method = "render()V", at = @At("TAIL"))
	private void powersCapture$record(CallbackInfo ci) {
		ReplayRecorder.record(((GameRenderer) (Object) this).mainRenderTarget());
	}
}
