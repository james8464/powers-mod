package com.powers.power.abilities;

import com.powers.PowersEffects;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import com.powers.PowersParticles;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

/** A voluntary reversal of the tether. The recipient must keep signalling with
 * redstone. A refusal can never fall through to the harmful branch. */
final class EnergyGift {
	static final int REACH = 12;
	static final int DURATION = 10;

	private EnergyGift() {}

	static boolean permitted(ServerPlayer donor, ServerPlayer receiver) {
		if (donor == receiver || donor.level() != receiver.level() || donor.isSpectator() || receiver.isSpectator()
				|| !donor.isShiftKeyDown() || !receiver.isShiftKeyDown() || !receiver.isHolding(Items.REDSTONE)
				|| receiver.hasEffect(PowersEffects.EXHAUSTION) || donor.distanceToSqr(receiver) > REACH * REACH
				|| !MagicUseGate.ongoingAllowed(donor) || !MagicUseGate.ongoingAllowed(receiver)
				|| MindSessionManager.blocksOrdinaryMagic(donor.getUUID())
				|| MindSessionManager.blocksOrdinaryMagic(receiver.getUUID())) return false;
		var level = donor.level();
		if (PowerProtection.isSafeZone(level, donor.position()) || PowerProtection.isSafeZone(level, receiver.position())
				|| !PowerProtection.mayRitual(donor, level, donor.blockPosition())
				|| !PowerProtection.mayRitual(donor, level, receiver.blockPosition())
				|| SpellFieldManager.isSanctuaryProtected(level, receiver)) return false;
		var from = donor.getEyePosition();
		var to = receiver.getEyePosition();
		boolean unloaded = BlockGetter.traverseBlocks(from, to, level,
				(world, pos) -> LoadedChunks.contains(world, pos) ? null : Boolean.TRUE, ignored -> Boolean.FALSE);
		return !unloaded && SpellFieldManager.firstHarmfulRayIntercept(level, donor.getUUID(), from, to).isEmpty()
				&& level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, donor))
						.getType() == HitResult.Type.MISS;
	}

	static void pulse(ServerPlayer donor, ServerPlayer receiver, int remaining) {
		double progress = Math.clamp(1.0 - (double) remaining / DURATION, 0, 1);
		var point = donor.getEyePosition().lerp(receiver.getEyePosition(), progress).add(0, -.3, 0);
		PowerFx.burst(donor.level(), point, PowersParticles.MOTE, 2, .065, .012);
	}

	static int available(ServerPlayer donor, ServerPlayer receiver, int cap) {
		var source = PlayerPowers.get(donor);
		var target = PlayerPowers.get(receiver);
		return EnergyDrainRules.giftAmount(source.energy(), target.energy(), target.energyCapacity(), cap);
	}

	/** The ordinary cast fee is already paid. Debit exactly the amount received,
	 * including in testing mode where ordinary spell costs can be waived. */
	static void finish(ServerPlayer donor, ServerPlayer receiver, int cap) {
		int amount = available(donor, receiver, cap);
		if (amount == 0) return;
		var source = PlayerPowers.get(donor);
		var target = PlayerPowers.get(receiver);
		source.transferEnergyBalance(source.energy() - amount);
		target.transferEnergyBalance(target.energy() + amount);
		PowersPackets.syncTo(donor);
		PowersPackets.syncTo(receiver);
		PowerFx.sound(donor.level(), receiver.position(), SoundEvents.EXPERIENCE_ORB_PICKUP, .55F, .88F);
		PowerMessages.overlay(donor, Component.literal("Gave " + amount + " energy to ").append(receiver.getName()));
		PowerMessages.overlay(receiver, Component.literal("Received " + amount + " energy from ").append(donor.getName()));
	}
}
