package com.powers.entity;

import com.powers.PowersItems;
import com.powers.boss.FirstVesselCombat;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.realm.StolenFace;
import com.powers.testing.TestingOverrides;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The witness may recognise their own stolen power. Only the instant of release counts. */
final class FirstVesselSight {
	private static final int RANGE = 24;

	private FirstVesselSight() {}

	static boolean warn(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		if (!player.getInventory().contains(stack -> ready(player, stack)) || !eligible(level, boss, player)) return false;
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.spyglass_cue").withColor(0xFFC46B), true);
		return true;
	}

	static boolean answer(ServerLevel level, FirstVessel boss, ServerPlayer player, String power) {
		var glass = player.getUseItem();
		var lens = player.getOffhandItem();
		if (!player.isUsingItem() || !ready(player, glass) || player.getItemInHand(player.getUsedItemHand()) != glass
				|| lens.is(PowersItems.DARK_CRYSTAL) || lens.is(PowersItems.LIGHT_CRYSTAL)
				|| !eligible(level, boss, player) || !FirstVesselCombat.canReachWithGift(level, player, power)
				|| PowerTargeting.findLivingTarget(player, RANGE) != boss
				|| !MagicUseGate.passes(player, false, "stolen_face")) return false;
		player.stopUsingItem();
		if (!TestingOverrides.cooldownsDisabled(player.getUUID())) player.getCooldowns().addCooldown(glass, 200);
		PowerFx.sighting(player, boss.getEyePosition());
		player.sendSystemMessage(Component.translatable("boss.powers.first_vessel.spyglass_answer",
				Component.translatable("power.powers." + power)).withColor(0xFFC46B), true);
		return true;
	}

	private static boolean ready(ServerPlayer player, ItemStack stack) {
		return stack.is(Items.SPYGLASS) && (TestingOverrides.cooldownsDisabled(player.getUUID())
				|| !player.getCooldowns().isOnCooldown(stack));
	}

	private static boolean eligible(ServerLevel level, FirstVessel boss, ServerPlayer player) {
		return boss.level() == level && boss.isAlive() && player.level() == level && boss.getTarget() == player
				&& !player.isSpectator() && !player.isCreative() && player.distanceToSqr(boss) <= RANGE * RANGE
				&& PlayerPowers.get(player).realmMemories().contains(StolenFace.COMPLETE)
				&& !MindSessionManager.blocksOrdinaryMagic(player.getUUID()) && MagicUseGate.ongoingAllowed(player)
				&& !AmethystDampening.blocksPowerImpact(player) && !AmethystDampening.blocksPowerImpact(boss)
				&& !AmethystDampening.isDampenedAt(level, boss.blockPosition())
				&& player.hasLineOfSight(boss) && !PowerProtection.isSafeZone(level, player.position())
				&& PowerProtection.mayContinueLocate(player, boss, null)
				&& PowerProtection.mayRitual(player, level, player.blockPosition())
				&& PowerProtection.mayRitual(player, level, boss.blockPosition());
	}
}
