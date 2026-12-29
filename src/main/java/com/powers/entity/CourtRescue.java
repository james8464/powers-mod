package com.powers.entity;

import com.powers.PowersItems;
import com.powers.PowersParticles;
import com.powers.fx.PowerFx;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KingdomAnswers;
import com.powers.realm.RealmHeraldCourtRules;
import com.powers.realm.RealmKind;
import com.powers.testing.TestingOverrides;
import com.powers.util.BoundedEntityCandidates;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.Comparator;

/** A Yellow bearer can catch a Dark Court beam after the target's own counter fails. */
final class CourtRescue {
	private static final int COST = 40;
	private static final int RANGE = 5;
	private static final int MAX_CANDIDATES = 16;

	private CourtRescue() {}

	static boolean intercept(ServerLevel level, RealmHerald herald, ServerPlayer marked) {
		if (herald.realmKind() != RealmKind.DARK || marked.isSpectator() || marked.isCreative()
				|| CombatCombinations.wardIntegrity(level, marked) > 0
				|| !PowerProtection.mayPowerDamage(herald, marked)) return false;
		var responders = BoundedEntityCandidates.ofClass(level, ServerPlayer.class,
				marked.getBoundingBox().inflate(RANGE), MAX_CANDIDATES,
				p -> p.isAlive() && !p.isSpectator() && !p.isCreative()
						&& p.getOffhandItem().is(PowersItems.YELLOW_CRYSTAL)
						&& p.distanceToSqr(marked) <= RANGE * RANGE
						&& KingdomAnswers.acceptsRescue(p, marked) && herald.canAttack(p));
		responders.sort(Comparator.comparingDouble((ServerPlayer p) -> p.distanceToSqr(marked))
				.thenComparing(ServerPlayer::getUUID));
		for (var player : responders) {
			var stone = player.getOffhandItem();
			boolean skipCooldown = TestingOverrides.cooldownsDisabled(player.getUUID());
			if (!skipCooldown && player.getCooldowns().isOnCooldown(stone)) continue;
			if (!player.hasLineOfSight(marked) || !player.hasLineOfSight(herald)
					|| PowerProtection.isSafeZone(level, player.position())
					|| !PowerProtection.mayRitual(player, level, player.blockPosition())
					|| !PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.RITUAL, level,
							marked.blockPosition(), player.getUUID(), marked.getUUID()))
					|| !MagicUseGate.passes(player, false, "herald_rescue")) continue;
			if (!PlayerPowers.get(player).consumeEnergy(COST)) continue;
			if (!skipCooldown) player.getCooldowns().addCooldown(stone, RealmHeraldCourtRules.CRYSTAL_PARRY_TICKS);
			PowersPackets.syncTo(player);
			signal(level, herald, player, marked);
			return true;
		}
		return false;
	}

	private static void signal(ServerLevel level, RealmHerald herald, ServerPlayer player, ServerPlayer marked) {
		int gold = ColourKingdom.YELLOW.colour();
		var incoming = herald.getEyePosition().subtract(marked.getEyePosition()).normalize();
		var shield = marked.getEyePosition().add(incoming.scale(.8));
		PowerFx.beam(level, herald.getEyePosition(), shield, PowersParticles.ECLIPSE, 16);
		PowerFx.beam(level, player.getEyePosition().add(0, -.4, 0), shield, PowerFx.dust(gold, .76F), 10);
		PowerFx.coloredBurst(level, shield, gold, 6, .2);
		PowerFx.sound(level, shield, SoundEvents.AMETHYST_BLOCK_CHIME, .75F, 1.04F);
		marked.sendSystemMessage(Component.empty().append(player.getName()).append(" caught the beam for you.")
				.withColor(gold), true);
		player.sendSystemMessage(Component.literal("You shielded ").append(marked.getName()).append(".")
				.withColor(gold), true);
	}
}
