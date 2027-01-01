package com.powers.mixin;

import com.powers.companion.ShadowItemRetrieval;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import org.spongepowered.asm.mixin.Shadow;
import com.powers.item.ProtectedMagicDropRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * makes dropped crystals indestructible: they never despawn, never burn
 * (the item property handles fire), take no damage and survive /kill
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements ShadowItemRetrieval.Pickup {
	@Shadow private UUID target;
	@Shadow private EntityReference<Entity> thrower;

	@Override
	public boolean powers$mayRetrieve(UUID requester) {
		// A specific recipient takes precedence over the thrower. An unloaded thrower
		// still owns an untargeted drop, so compare references without loading them.
		return target!=null ? target.equals(requester) : thrower==null || thrower.getUUID().equals(requester);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void powers$keepCrystalAlive(CallbackInfo ci) {
		ItemEntity self = (ItemEntity) (Object) this;
		com.powers.item.MiniportalRechargeManager.tick(self);
		if (!ProtectedMagicDropRules.isProtected(self.getItem())) {
			return;
		}
		// crystals never despawn on their own
		self.setUnlimitedLifetime();
		// a crystal that falls out of the world is held at the bottom instead of being deleted
		if (self.getY() < self.level().getMinY() - 64) {
			self.setPos(self.getX(), self.level().getMinY() + 2, self.getZ());
		}
	}

	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	// Damage immunity preserves released crystal ownership across every vanilla damage source.
	private void powers$protectCrystalFromDamage(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> cir) {
		if (ProtectedMagicDropRules.isProtected(((ItemEntity) (Object) this).getItem())) {
			cir.setReturnValue(false);
		}
	}
}
