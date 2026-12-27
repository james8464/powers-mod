package com.powers.mixin;

import com.powers.power.abilities.TelekinesisAbility;
import com.powers.power.rites.TemporalRites;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skip only held bodies. No persistent NoAI/NoGravity flag can leak into chunk saves. */
@Mixin(ServerLevel.class)
abstract class StillstrideMixin {
	@Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
	private void powers$temporalSuspension(Entity entity, CallbackInfo callback) {
		if (TemporalRites.suspended(entity)
				|| entity instanceof Projectile shot && TelekinesisAbility.suspended(shot)) callback.cancel();
	}
}
