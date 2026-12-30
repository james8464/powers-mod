package com.powers.entity;

import com.powers.audio.LayeredAudioCue;
import com.powers.audio.LayeredAudioService;
import com.powers.animation.CastingHand;
import com.powers.animation.CastingPose;
import com.powers.animation.CastingPoseService;
import com.powers.animation.CastingStyle;
import com.powers.boss.FirstVesselPowerAction;
import com.powers.boss.FirstVesselTelegraphRules;
import com.powers.realm.KingdomAnswers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/** One announced attack. The target and release tick are locked when the warning starts. */
final class FirstVesselWindup {
	final FirstVesselPowerAction action;
	final UUID target;
	final String technique;
	final int releaseTick;
	final boolean stolen;
	private int seals;
	int takeoff=-1;

	private FirstVesselWindup(FirstVesselPowerAction action, UUID target, String technique, int releaseTick, int seals,
			boolean stolen) {
		this.action = action;
		this.target = target;
		this.technique = technique;
		this.releaseTick = releaseTick;
		this.stolen = stolen;
		this.seals = seals;
	}

	static FirstVesselWindup aim(FirstVessel boss, ServerLevel level, ServerBossEvent bar,
			FirstVesselPowerAction action, boolean stolen) {
		int ticks = FirstVesselTelegraphRules.warningTicks(action);
		var target = boss.getTarget();
		var colour=KingdomAnswers.kingdom(action.powerId());
		var gift=Component.translatable("power.powers."+action.powerId());
		bar.setName(colour == null ? Component.translatable("boss.powers.first_vessel.casting",gift)
				: Component.translatable("boss.powers.first_vessel.echo",colour.colourName(),gift).withColor(colour.colour()));
		if (action.requiresSight()) FirstVesselDialogue.announce(boss, level, "boss.powers.first_vessel.windup");
		int takeoff = -1;
		if (stolen && target instanceof ServerPlayer player) {
			takeoff = FirstVesselSight.prepareStep(level, boss, player);
			if (FirstVesselSight.bowReady(level,boss,player)) {
				player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Return Shot · Draw and hold on the Vessel.").withColor(0xFFBB83),true);
				ticks=Math.max(36,ticks);
			} else if (takeoff>=0 || FirstVesselSight.warn(level, boss, player)) ticks = Math.max(30, ticks);
		}
		CastingPoseService.start(boss, CastingPose.CHANNEL, CastingStyle.FIRST_VESSEL, CastingHand.BOTH, ticks);
		var cast = new FirstVesselWindup(action, target == null ? null : target.getUUID(), null, boss.tickCount + ticks, 0, stolen);
		cast.takeoff = takeoff;
		return cast;
	}

	static FirstVesselWindup technique(FirstVessel boss, ServerLevel level, ServerBossEvent bar, String id) {
		int seals = "world_suture".equals(id) ? 2 : 3;
		var cast = new FirstVesselWindup(null, null, id, boss.tickCount + 40, seals, false);
		cast.showSeals(bar);
		LayeredAudioService.emit(level, boss.position(), LayeredAudioCue.SOUL_TETHER, .9F, seals == 2 ? .92F : .64F);
		FirstVesselDialogue.announce(boss, level, "boss.powers.first_vessel." + id);
		CastingPoseService.start(boss, CastingPose.CHANNEL, CastingStyle.FIRST_VESSEL, CastingHand.BOTH, 40);
		return cast;
	}

	void showSeals(ServerBossEvent bar) {
		bar.setName(Component.translatable("boss.powers.first_vessel.seals",
				Component.translatable("boss.powers.first_vessel.title." + technique), seals));
	}

	boolean interrupt(FirstVessel boss, ServerLevel level, ServerBossEvent bar) {
		if (seals <= 0 || boss.tickCount >= releaseTick) return false;
		if (--seals > 0) {
			showSeals(bar);
			LayeredAudioService.emit(level, boss.position(), LayeredAudioCue.WARD_IMPACT, .82F,
					seals == 1 ? 1.42F : 1.05F);
			return false;
		}
		CastingPoseService.clear(boss);
		LayeredAudioService.emit(level, boss.position(), LayeredAudioCue.INTERACTION_CLASH, 1.05F, .78F);
		FirstVesselDialogue.announce(boss, level, "boss.powers.first_vessel.unbound_storm");
		return true;
	}

	FirstVessel.Telegraph read() {
		return technique == null ? new FirstVessel.Telegraph(action.powerId(), 0, action.requiresSight())
				: new FirstVessel.Telegraph(technique, seals, false);
	}
}
