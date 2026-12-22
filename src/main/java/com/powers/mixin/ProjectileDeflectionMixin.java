package com.powers.mixin;

import com.powers.power.abilities.FireballAbility;
import com.powers.power.state.PowerEntityState;
import com.powers.magic.runtime.PhysicalMagicPresences;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Enforces the finite launch and reflection budget of owned Cinderhearts. */
@Mixin(Projectile.class)
public abstract class ProjectileDeflectionMixin implements com.powers.power.state.WardReflection {
	@org.spongepowered.asm.mixin.Unique private long powers$returnCollision;

	@Override
	public void powers$markWardReturn(Entity defender) {
		Projectile arrow = (Projectile) (Object) this;
		powers$returnCollision = ((long) arrow.tickCount << 32) | Integer.toUnsignedLong(defender.getId());
	}

	/** Only projectiles can currently own moving magic presences; avoid touching every entity tick. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void powers$movePhysicalMagicPresence(CallbackInfo callback) {
		PhysicalMagicPresences.move((Projectile) (Object) this);
	}

	@Inject(method = "deflect", at = @At("HEAD"), cancellable = true)
	private void powers$authorizeCinderheartDeflection(ProjectileDeflection deflection,
			Entity deflectingEntity, EntityReference<Entity> newOwner, boolean byAttack, net.minecraft.world.phys.Vec3 direction,
			CallbackInfoReturnable<Boolean> cir) {
		Projectile projectile = (Projectile) (Object) this;
		if (powers$returnCollision != 0 && !byAttack && deflection == ProjectileDeflection.REVERSE
				&& deflectingEntity != null && powers$returnCollision == (((long) projectile.tickCount << 32)
						| Integer.toUnsignedLong(deflectingEntity.getId()))) {
			powers$returnCollision = 0;
			cir.setReturnValue(true);
			return;
		}
		if (!(projectile instanceof LargeFireball fireball)
				|| com.powers.compat.ThirdPartyCombatCompatibility.projectile(
						PowerEntityState.isPowerProjectile(fireball))
				!= com.powers.compat.CombatCompatibilityDisposition.POWERS_OWNED) return;
		if (!FireballAbility.allowDeflection(fireball, deflectingEntity, byAttack)) {
			cir.setReturnValue(false);
		}
	}
}
