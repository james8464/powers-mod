package com.powers.mixin;

import com.powers.power.abilities.WardProjectileCollision;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Intercepts accelerated fireballs before their vanilla impact can ignite the target. */
@Mixin(AbstractHurtingProjectile.class)
public abstract class WardFireballMixin {
	/** Sweep after acceleration, before vanilla moves or detonates the fireball. */
	@Inject(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;Lnet/minecraft/world/level/ClipContext$Block;)Lnet/minecraft/world/phys/HitResult;"),
			cancellable = true)
	private void powers$checkWard(CallbackInfo ci) {
		if ((Object) this instanceof Fireball fireball && WardProjectileCollision.fireball(fireball)) ci.cancel();
	}
}
