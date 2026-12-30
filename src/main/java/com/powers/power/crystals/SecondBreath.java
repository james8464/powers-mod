package com.powers.power.crystals;

import com.powers.PowerStatusEffects;
import com.powers.PowersItems;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.progression.BossContributionManager;
import com.powers.protection.PowerProtection;
import com.powers.realm.KingdomAnswers;
import com.powers.realm.SnowReturn;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.AABB;

/** A single, aimed rescue. Blue buys a wounded ally time to get clear. */
public final class SecondBreath {
	private static final int RANGE=10, ENERGY=20, RECOVERY=240, ESCAPE=80;
	private static final int BLUE=0x75DFFF;

	private SecondBreath() {}

	/** A miss, a healthy friend or a declined rescue leaves Blue's normal controls intact. */
	public static boolean use(ServerPlayer caster,InteractionHand hand) {
		if (hand!=InteractionHand.MAIN_HAND || !caster.isShiftKeyDown() || !caster.getMainHandItem().is(PowersItems.BLUE_CRYSTAL)
				|| !present(caster) || MindSessionManager.blocksOrdinaryMagic(caster.getUUID())) return false;
		var data=PlayerPowers.get(caster);
		if (!TestingOverrides.unrestricted(caster.getUUID()) && !data.realmMemories().contains(SnowReturn.KEY)) return false;
		if (!(CrystalPowerRegistry.get(PowersItems.BLUE_CRYSTAL) instanceof ModeCrystalAbility blue)
				|| blue.selectedAbility(caster).isSelectionAction(caster)) return false;

		var level=caster.level();
		var eye=caster.getEyePosition();
		var ray=new AABB(eye,eye.add(caster.getLookAngle().scale(RANGE))).inflate(.01);
		if (!LoadedChunks.insideWorld(level,ray)
				|| !(PowerTargeting.findLivingTarget(caster,RANGE) instanceof ServerPlayer ally)
				|| !present(ally) || ally.isInvisible() || ally.isCreative() || ally.level()!=level
				|| !CrystalTargeting.withinRadius(caster.distanceToSqr(ally),RANGE)
				|| !KingdomAnswers.acceptsRescue(caster,ally) || !caster.hasLineOfSight(ally)) return false;
		float heal=aid(ally.getHealth(),ally.getMaxHealth());
		if (heal==0) return false;

		// A deliberate rescue that fails must not silently arm the other mode mid-fight.
		if (!TestingOverrides.cooldownsDisabled(caster.getUUID()) && (caster.getCooldowns().isOnCooldown(caster.getMainHandItem())
				|| !ActivationCooldowns.isReady(caster,blue))) return blocked(caster,"Blue is resting.");
		if (GlobalTimeStopManager.isStopped(level.getServer()) || !TemporalClocks.worldAdvances(level.getServer())
				|| !PowerProtection.mayRitual(caster,level,ally.blockPosition()) || !open(caster) || !open(ally))
			return blocked(caster,"The breath can’t reach them.");
		if (!data.consumeEnergy(ENERGY)) return blocked(caster,"You need "+ENERGY+" energy.");

		// The player attachment survives a crystal swap or relog. An item lock here
		// would also disable free mode selection and the return from a dream.
		ActivationCooldowns.start(caster,blue,RECOVERY);
		float before=ally.getHealth();
		ally.heal(heal);
		BossContributionManager.recordSupport(caster,ally,ally.getHealth()-before);
		if (ally.isOnFire()) ally.clearFire();
		if (ally.getAirSupply()<ally.getMaxAirSupply()) ally.setAirSupply(ally.getMaxAirSupply());
		escape(ally,MobEffects.SPEED);
		escape(ally,MobEffects.WATER_BREATHING);
		PowersPackets.syncTo(caster);

		var breath=ally.getEyePosition().add(0,-.23,0);
		if (!caster.isInvisible()) PowerFx.burst(level,eye.add(0,-.34,0),
				new TrailParticleOption(breath,BLUE,8),5,.1,0);
		PowerFx.sound(level,breath,SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,.78F,.84F);
		PowerMessages.overlay(caster,Component.literal("Second Breath · ").append(ally.getName()).withColor(BLUE));
		PowerMessages.overlay(ally,Component.literal("Second Breath · Run.").withColor(BLUE));
		return true;
	}

	private static boolean present(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isRemoved() && p.isAlive() && !p.isSleeping() && !p.isSpectator();
	}

	private static boolean open(ServerPlayer p) {
		return !MindSessionManager.blocksOrdinaryMagic(p.getUUID()) && !PowerProtection.isSafeZone(p.level(),p.position())
				&& PowerProtection.mayRitual(p,p.level(),p.blockPosition())
				&& !AmethystDampening.update(p) && MagicUseGate.ongoingAllowed(p);
	}

	static float aid(float health,float max) {
		if (!(health>0) || !Float.isFinite(max) || !(health<max*.5F)) return 0;
		return Math.min(4,max*.5F-health);
	}

	private static void escape(ServerPlayer ally,Holder<MobEffect> effect) {
		var current=ally.getEffect(effect);
		if (current==null || current.getAmplifier()==0 && current.getDuration()>=0 && current.getDuration()<ESCAPE)
			ally.addEffect(PowerStatusEffects.hidden(effect,ESCAPE,0,true,true));
	}

	private static boolean blocked(ServerPlayer caster,String reason) {
		PowerMessages.overlay(caster,Component.literal("Second Breath · "+reason+" Aim away to switch.").withColor(BLUE));
		return true;
	}
}
