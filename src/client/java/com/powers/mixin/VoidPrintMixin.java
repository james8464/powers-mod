package com.powers.mixin;

import com.powers.client.fx.CombatRenderer;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replace only the delayed vanilla death cloud for a confirmed Void imprint. */
@Mixin(LivingEntity.class)
abstract class VoidPrintMixin {
	@Inject(method = "handleEntityEvent", at = @At("HEAD"), cancellable = true)
	private void powers$leaveShadow(byte event, CallbackInfo ci) {
		if (event == EntityEvent.POOF && CombatRenderer.erased((LivingEntity) (Object) this)) ci.cancel();
	}
}
