package com.powers.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.damage.LayeredDamageLedger;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.util.BoundedEntityCandidates;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Grounds a natural strike before vanilla ignites a body or repeats damage on its later flashes. */
@Mixin(LightningBolt.class)
abstract class WardLightningMixin {
	@Shadow private boolean visualOnly;
	@Shadow private net.minecraft.core.BlockPos getStrikePosition() { throw new AssertionError(); }

	// Vanilla calls this only on the first flash. Visual strikes are never a power source.
	@Inject(method = "powerLightningRod", at = @At("TAIL"))
	private void powers$collectStormCharge(CallbackInfo ci) {
		var bolt = (LightningBolt) (Object) this;
		if (!visualOnly && bolt.level() instanceof ServerLevel level)
			com.powers.power.abilities.StormConduction.onRodStrike(level, getStrikePosition(), bolt);
	}

	@Unique private Set<UUID> powers$grounded;
	@Unique private boolean powers$groundedFire;

	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"))
	private boolean powers$groundOnce(Entity hit, ServerLevel level, LightningBolt bolt) {
		// A grounded flash must not relight arrows that just fell off the shell.
		if (powers$groundedFire && hit instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow
				&& hit.distanceToSqr(bolt) < 4) return false;
		if (!(hit instanceof LivingEntity target)) return true;
		if (powers$grounded != null && powers$grounded.contains(hit.getUUID())) return false;
		if (MagicShieldManager.global().isEmpty()) return true;
		var owner = ForcefieldAbility.wardOwner(target, level.getServer().getTickCount());
		if (owner == null) return true;
		if (GlobalTimeStopManager.isStopped(level.getServer())) return false;
		if (!ForcefieldAbility.absorbDamage(owner, target, target.damageSources().lightningBolt(), 5F)) return true;
		LayeredDamageLedger.global().recordIncoming(5F);
		if (powers$grounded == null) powers$grounded = new HashSet<>();
		powers$grounded.add(hit.getUUID());
		if (hit.getBoundingBox().inflate(1).contains(bolt.position())) powers$groundedFire = true;
		return false;
	}

	// Vanilla attempts ignition before it calls thunderHit. Only a direct strike grounds the fire.
	@Inject(method = "spawnFire", at = @At("HEAD"), cancellable = true)
	private void powers$groundDirectStrike(int attempts, CallbackInfo ci) {
		if (visualOnly) return;
		var bolt = (LightningBolt) (Object) this;
		if (!powers$groundedFire && !MagicShieldManager.global().isEmpty()
				&& bolt.level() instanceof ServerLevel level) {
			long tick = level.getServer().getTickCount();
			powers$groundedFire = !BoundedEntityCandidates.living(level,
					new AABB(bolt.blockPosition()).inflate(1), 48,
					target -> target.getBoundingBox().inflate(1).contains(bolt.position())
							&& ForcefieldAbility.wardOwner(target, tick) != null).isEmpty();
		}
		if (powers$groundedFire) ci.cancel();
	}
}
