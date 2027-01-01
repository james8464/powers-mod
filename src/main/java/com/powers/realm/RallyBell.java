package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.testing.TestingOverrides;
import com.powers.util.BoundedEntityCandidates;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;

import java.util.Comparator;

/** A short safe passage for the people who answer the call. */
final class RallyBell {
	static final String ID="powers:union_rally";
	static final int DURATION=240, REST=1200;
	private RallyBell() {}

	static void initialize() {
		UseItemCallback.EVENT.register((who,level,hand)->{
			if (hand!=InteractionHand.MAIN_HAND || !who.isShiftKeyDown() || who.isSpectator()
					|| !who.getMainHandItem().is(Items.PAPER) || !who.getOffhandItem().is(Items.BELL)) return InteractionResult.PASS;
			if (who instanceof ServerPlayer p) ring(p);
			return InteractionResult.SUCCESS;
		});
	}

	private static boolean ready(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.isSleeping() && !p.isSpectator() && !p.hasDisconnected()
				&& MagicUseGate.ongoingAllowed(p) && RealmTether.capture(p).matches(p)
				&& OrangeInquiry.allowed(p,p.blockPosition());
	}

	private static boolean shelter(ServerPlayer p) {
		var shield=p.getEffect(MobEffects.ABSORPTION);
		var speed=p.getEffect(MobEffects.SPEED);
		boolean gained=shield==null && p.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION,DURATION,0,true,true));
		if (speed==null) gained|=p.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED,DURATION,0,true,true));
		return gained;
	}

	private static void ring(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!TestingOverrides.unrestricted(p.getUUID()) && !data.realmMemories().contains(UnionWatch.OATH)) {
			UnionWatch.say(p,UnionWatch.ENTRY);
			return;
		}
		if (!ready(p) || !MagicUseGate.passes(p,false,ID)) return;
		long now=p.level().getGameTime(),left=data.cooldownReadyAt(ID)-now;
		boolean timed=!TestingOverrides.cooldownsDisabled(p.getUUID());
		if (timed && left>0) {
			UnionWatch.say(p,"The echo lasts another "+((left+19)/20)+" seconds.");
			return;
		}
		var group=BoundedEntityCandidates.ofClass(p.level(),ServerPlayer.class,p.getBoundingBox().inflate(12),32,
				ally->ally!=p && p.distanceToSqr(ally)<=144 && KingdomAnswers.acceptsRescue(p,ally) && p.hasLineOfSight(ally));
		group.sort(Comparator.comparingDouble((ServerPlayer ally)->p.distanceToSqr(ally)).thenComparingInt(ServerPlayer::getId));
		boolean self=shelter(p);
		int helped=0;
		for (var ally:group) {
			if (!ready(ally) || !OrangeInquiry.siteAllowed(p,ally.blockPosition()) || !shelter(ally)) continue;
			UnionWatch.say(ally,"The Rally Bell sounds. You have twelve seconds to move.");
			if (++helped==6) break;
		}
		if (!self && helped==0) {
			UnionWatch.say(p,"Everyone within reach already has cover.");
			return;
		}
		if (timed) data.setCooldown(ID,now+REST);
		PowersPackets.syncTo(p);
		BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.12F);
		UnionWatch.say(p,"Rally Bell · "+(self?"You":"")+(self && helped>0?" and ":"")+(helped==0?"":helped+" nearby")
				+" gained cover for twelve seconds.");
	}
}
