package com.powers.mixin;

import com.powers.power.abilities.WardProjectileCollision;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Handles ward contact before arrow movement and keeps falling shafts harmless. */
@Mixin(AbstractArrow.class)
public abstract class WardArrowMixin {
	@Shadow private double baseDamage;
	@Shadow protected abstract boolean isInGround();
	@Unique private boolean powers$spent;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void powers$checkWard(CallbackInfo ci) {
		AbstractArrow arrow = (AbstractArrow) (Object) this;
		if (powers$spent || isInGround() || arrow.isNoPhysics()) return;
		var result = WardProjectileCollision.arrow(arrow, baseDamage);
		if (result == WardProjectileCollision.Result.PASS) return;
		powers$spent = result == WardProjectileCollision.Result.STOP;
		ci.cancel();
	}

	@Inject(method = "onHitBlock", at = @At("TAIL"))
	private void powers$lockupShot(net.minecraft.world.phys.BlockHitResult hit, CallbackInfo ci) {
		if (powers$spent) return;
		var arrow=(AbstractArrow)(Object)this;
		com.powers.realm.Lockup.struck(arrow,hit);
		com.powers.realm.ReturnShot.struck(arrow,hit);
	}

	/** Spent shafts retain normal block collision and pickup while falling. */
	@Inject(method = "canHitEntity", at = @At("HEAD"), cancellable = true)
	private void powers$spentArrow(Entity target, CallbackInfoReturnable<Boolean> cir) {
		if (powers$spent) cir.setReturnValue(false);
	}
}
