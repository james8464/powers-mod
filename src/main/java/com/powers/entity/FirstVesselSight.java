package com.powers.entity;

import com.powers.PowerStatusEffects;
import com.powers.PowersItems;
import com.powers.network.PowersPackets;
import com.powers.realm.ReturnShot;
import net.minecraft.world.effect.MobEffects;
import com.powers.boss.FirstVesselCombat;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.realm.StolenFace;
import com.powers.realm.WitnessLesson;
import com.powers.testing.TestingOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The witness may recognise their own stolen power. Only the instant of release counts. */
final class FirstVesselSight {
	private static final int RANGE = 24;

	private FirstVesselSight() {}

	static boolean bowReady(ServerLevel level,FirstVessel boss,ServerPlayer player) {
		return player.getMainHandItem().is(Items.BOW) && !player.getCooldowns().isOnCooldown(player.getMainHandItem())
				&& PlayerPowers.get(player).realmMemories().contains(ReturnShot.KEY) && exposed(level,boss,player);
	}

	// Deliberately leaves the enemy cast and the drawn arrow intact.
	static void returnShot(ServerLevel level,FirstVessel boss,ServerPlayer player,String power) {
		if (!player.isUsingItem() || player.getUseItem()!=player.getMainHandItem() || player.getTicksUsingItem()<12
				|| !bowReady(level,boss,player) || !FirstVesselCombat.canReachWithGift(level,player,power)
				|| PowerTargeting.findLivingTarget(player,RANGE)!=boss || !MagicUseGate.passes(player,false,"return_shot")) return;
		var data=PlayerPowers.get(player);
		int before=data.energy();
		data.regenerateEnergy(25);
		player.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE,60,1,true,true));
		PowersPackets.syncTo(player);
		PowerFx.sighting(player,boss.getEyePosition());
		int gain=data.energy()-before;
		player.sendSystemMessage(Component.literal("Return Shot · Brace for impact."+(gain>0?" +"+gain+" energy":"")).withColor(0xFFBB83),true);
	}

	static boolean warn(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		if (!player.getInventory().contains(stack -> ready(player, stack)) || !eligible(level, boss, player)) return false;
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.spyglass_cue").withColor(0xFFC46B), true);
		return true;
	}

	// Capture only a jump count on this cast. The player has to move after the
	// warning, and the ordinary anti-theft checks still run at release.
	static int prepareStep(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		if (!stepReady(boss,player) || !eligible(level,boss,player)) return -1;
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.step_cue").withColor(0xFFC46B), true);
		return player.getStats().getValue(Stats.CUSTOM,Stats.JUMP);
	}

	private static boolean stepReady(FirstVessel boss,ServerPlayer player) {
		return !player.getOffhandItem().is(PowersItems.DARK_CRYSTAL) && !player.getOffhandItem().is(PowersItems.LIGHT_CRYSTAL)
				&& player.getMainHandItem().isEmpty() && !player.isUsingItem() && !player.isPassenger()
				&& !player.getAbilities().flying && !player.isFallFlying() && player.distanceToSqr(boss)<=144
				&& WitnessLesson.learned(PlayerPowers.get(player).realmMemories()) && ready(player,Items.SPYGLASS.getDefaultInstance());
	}

	static boolean answer(ServerLevel level, FirstVessel boss, ServerPlayer player, String power, int takeoff) {
		var glass = player.getUseItem();
		var lens = player.getOffhandItem();
		boolean step = takeoff>=0 && !player.onGround() && player.getStats().getValue(Stats.CUSTOM,Stats.JUMP)>takeoff
				&& stepReady(boss,player);
		if (!step && (!player.isUsingItem() || !ready(player, glass) || player.getItemInHand(player.getUsedItemHand()) != glass))
			return false;
		if (lens.is(PowersItems.DARK_CRYSTAL) || lens.is(PowersItems.LIGHT_CRYSTAL)
				|| !eligible(level, boss, player) || !FirstVesselCombat.canReachWithGift(level, player, power)
				|| PowerTargeting.findLivingTarget(player, step?12:RANGE) != boss
				|| !MagicUseGate.passes(player, false, "stolen_face")) return false;
		if (!step) player.stopUsingItem();
		if (!TestingOverrides.cooldownsDisabled(player.getUUID()))
			player.getCooldowns().addCooldown(step ? Items.SPYGLASS.getDefaultInstance() : glass, 200);
		PowerFx.sighting(player, boss.getEyePosition());
		player.sendSystemMessage(Component.translatable(step ? "boss.powers.first_vessel.step_answer" : "boss.powers.first_vessel.spyglass_answer",
				Component.translatable("power.powers." + power)).withColor(0xFFC46B), true);
		return true;
	}

	private static boolean ready(ServerPlayer player, ItemStack stack) {
		return stack.is(Items.SPYGLASS) && (TestingOverrides.cooldownsDisabled(player.getUUID())
				|| !player.getCooldowns().isOnCooldown(stack));
	}

	private static boolean eligible(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		return PlayerPowers.get(player).realmMemories().contains(StolenFace.COMPLETE) && exposed(level,boss,player);
	}

	private static boolean exposed(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		return boss.level() == level && boss.isAlive() && player.level() == level && boss.getTarget() == player
				&& !player.isSpectator() && !player.isCreative() && player.distanceToSqr(boss) <= RANGE * RANGE
				&& !MindSessionManager.blocksOrdinaryMagic(player.getUUID()) && MagicUseGate.ongoingAllowed(player)
				&& !AmethystDampening.blocksPowerImpact(player) && !AmethystDampening.blocksPowerImpact(boss)
				&& !AmethystDampening.isDampenedAt(level, boss.blockPosition())
				&& player.hasLineOfSight(boss) && !PowerProtection.isSafeZone(level, player.position())
				&& PowerProtection.mayContinueLocate(player, boss, null)
				&& PowerProtection.mayRitual(player, level, player.blockPosition())
				&& PowerProtection.mayRitual(player, level, boss.blockPosition());
	}
}
