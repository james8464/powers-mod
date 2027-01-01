package com.powers.realm;

import com.powers.PowersMod;
import com.powers.companion.ShadowGuard;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;

/** A brief order to close magical escape routes. No ticking task and no effect carried through death. */
public final class UnionSeal {
	static final String ID="powers:union_seal";
	static final int DURATION=120, REST=600;
	private static final AttachmentType<Long> UNTIL=AttachmentRegistry.create(
			PowersMod.id("union_sealed_until"), builder -> builder.initializer(()->0L));

	private UnionSeal() {}

	static void initialize() {
		UseItemCallback.EVENT.register((who,level,hand)->{
			if (hand!=InteractionHand.MAIN_HAND || !who.isShiftKeyDown() || who.isSpectator()
					|| !who.getMainHandItem().is(Items.PAPER)
					|| !who.getOffhandItem().is(Blocks.IRON_CHAIN.asItem())) return InteractionResult.PASS;
			if (who instanceof ServerPlayer p) cast(p);
			return InteractionResult.SUCCESS;
		});
	}

	public static boolean blocks(ServerPlayer player,TravelKind kind) {
		return switch (kind) {
			case POWER, CRYSTAL, PROJECTION, COMPANION ->
					player.getAttachedOrElse(UNTIL,0L)>player.level().getGameTime();
			case PLAYER_RETURN, REALM_BODY, REALM_EXIT, FATAL_SOUL_RETURN, ADMIN_RECOVERY -> false;
		};
	}

	private static void cast(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!TestingOverrides.unrestricted(p.getUUID()) && !data.realmMemories().contains(UnionWatch.SEAL)) {
			UnionWatch.say(p,"The Union watch has yet to grant you its seal.");
			return;
		}
		if (!p.isAlive() || p.isRemoved() || p.isSleeping() || p.hasDisconnected()
				|| !MagicUseGate.passes(p,false,ID) || !OrangeInquiry.allowed(p,p.blockPosition())) return;
		long now=p.level().getGameTime(),left=data.cooldownReadyAt(ID)-now;
		boolean timed=!TestingOverrides.cooldownsDisabled(p.getUUID());
		if (timed && left>0) {
			UnionWatch.say(p,"The seal needs "+((left+19)/20)+" more seconds.");
			return;
		}
		if (!(PowerTargeting.findLivingTarget(p,12) instanceof ServerPlayer target)
				|| p.distanceToSqr(target)>144 || !p.hasLineOfSight(target) || target.isInvisibleTo(p)) {
			UnionWatch.say(p,"Aim at an opponent within twelve blocks.");
			return;
		}
		// Give the target six seconds of freedom before another guard can chain them again.
		if (!p.level().getGameRules().get(GameRules.PVP) || target.isRemoved() || target.hasDisconnected()
				|| !PowerProtection.hostileTarget(p,target) || !PowerProtection.mayHarm(p,target)
				|| !OrangeInquiry.siteAllowed(p,target.blockPosition()) || AmethystDampening.blocksPowerImpact(target)
				|| TestingOverrides.unrestricted(target.getUUID()) || MagicShieldManager.global().active(target.getUUID(),now)
				|| target.getAttachedOrElse(UNTIL,-(long)DURATION)+DURATION>now
				|| !PowerProtection.mayForceMove(p,target)) {
			UnionWatch.say(p,"The seal cannot bind that player.");
			return;
		}
		int duration=ControlResistance.adjustDuration(DURATION,ControlResistance.outcome(target));
		if (duration<=0 || ShadowGuard.intercept(p,target,ShadowGuard.Threat.CHAIN)) return;
		if (target.getOffhandItem().is(Items.CANDLE) && PlayerPowers.get(target).realmMemories().contains(Vanished.WICK))
			duration=(duration+1)/2;
		target.setAttached(UNTIL,now+duration);
		if (timed) data.setCooldown(ID,now+REST);
		PowersPackets.syncTo(p);
		BeaconRescue.sound(p,target.position(),SoundEvents.ANVIL_LAND,1.43F);
		BeaconRescue.sound(target,target.position(),SoundEvents.ANVIL_LAND,.85F);
		UnionWatch.say(target,"The watch sealed your teleportation for "+((duration+19)/20)+" seconds. You can still run.");
		UnionWatch.say(p,"Escape sealed for "+((duration+19)/20)+" seconds.");
	}
}
