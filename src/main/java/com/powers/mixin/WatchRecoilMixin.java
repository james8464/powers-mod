package com.powers.mixin;

import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.abilities.VesselCombat;
import com.powers.realm.MiddleworldOutpostManager;
import com.powers.realm.ScarletScreen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The truce rejects hits before ALLOW_DAMAGE. React to the attempt exactly once,
 * never to an invulnerability query, and leave the truce in charge of damage. */
@Mixin(ServerPlayer.class)
abstract class WatchRecoilMixin {
	@Inject(method="hurtServer",at=@At("HEAD"))
	private void powers$watchRecoil(ServerLevel level, DamageSource hit, float amount, CallbackInfoReturnable<Boolean> result) {
		if (amount<=0 || !hit.is(DamageTypes.MOB_ATTACK) || !MiddleworldOutpostManager.protects(level)) return;
		ServerPlayer player=(ServerPlayer)(Object)this;
		if (player.level()==level && !player.isCreative() && VesselCombat.allowsDamage(player,hit)
				&& !GlobalTimeStopManager.isStopped(level.getServer())) ScarletScreen.repel(player,hit);
	}
}
