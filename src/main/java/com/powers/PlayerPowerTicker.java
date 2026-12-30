package com.powers;

import com.powers.audio.RealmSoundscape;
import com.powers.fx.CastPalette;
import com.powers.companion.PrivateCompanionManager;
import com.powers.fx.GodlyPunishment;
import com.powers.item.ArtifactInventoryRuntime;
import com.powers.item.ImportedArtifactRuntime;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.player.PlayerTickCadence;
import com.powers.player.SkillSystem;
import com.powers.power.Ability;
import com.powers.power.AmethystDampening;
import com.powers.power.Power;
import com.powers.power.PowerEnergy;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.progression.PowerScalingService;
import com.powers.realm.LegacyRealmGamemodeRules;
import com.powers.testing.TestingOverrides;
import com.powers.util.PowerMessages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Owns the single bounded per-player gameplay pass and its session-only state. */
final class PlayerPowerTicker {
	private static final Set<UUID> WAS_SLEEPING = new HashSet<>();

	private PlayerPowerTicker() {
	}

	static void tick(ServerPlayer player, int tick, PlayerTickCadence cadence) {
		// The server-end callback still runs while Minecraft's global tick is frozen.
		if (!GlobalTimeStopManager.mayAct(player)) {
			ArtifactInventoryRuntime.reconcileOwnership(player);
			PrivateCompanionManager.reconcileEligibility(player);
			return;
		}
		// Publish after all regeneration and upkeep so the HUD shows the spendable balance.
		boolean sync = cadence.passiveRefresh();
		if (cadence.fiveTick()) AmethystDampening.update(player);
		com.powers.player.DarkRealmExposure.tick(player);
		com.powers.realm.TempleRite.step(player);
		sync |= ArtifactInventoryRuntime.tickPlayer(player, tick);
		sync |= ImportedArtifactRuntime.tickPlayer(player, tick);
		PrivateCompanionManager.tickPlayer(player, tick);
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		tickToggles(player, tick, data);
		boolean sleeping = player.isSleeping();
		if (sleeping) WAS_SLEEPING.add(player.getUUID());
		if (cadence.passiveRefresh()) {
			SkillSystem.syncPathVisibility(player);
			SkillSystem.refresh(player);
		}
		// Stagger aura refreshes across players to avoid a once-per-second packet spike.
		if (Math.floorMod(tick, 20) == Math.floorMod(player.getId(), 20)
				&& SkillSystem.hasDarknessTag(player)) {
			com.powers.fx.PowerFx.darknessAura(player.level(), player);
		}
		if (!sleeping && WAS_SLEEPING.remove(player.getUUID())) {
			data.restoreEnergy();
			sync = true;
		} else if (cadence.second()) {
			int regen = 1;
			if (SkillSystem.hasDarknessTag(player)) {
				boolean inDarkRealm = SkillSystem.isDarkRealm(player.level().dimension());
				long timeOfDay = Math.floorMod(player.level().getDefaultClockTime(), 24_000L);
				boolean night = timeOfDay >= 13_000L || timeOfDay < 2_300L;
				regen = PowerEnergy.darknessRegen(inDarkRealm || night);
			}
			sync |= data.regenerateEnergy(PowerScalingService.regeneration(player, regen));
		}
		if (cadence.fiveTick()) {
			RealmSoundscape.tick(player);
			com.powers.power.crystals.CrystalSight.tick(player);
			com.powers.realm.StarSight.tick(player);
			sync |= drainExhaustionEnergy(player, data);
		}
		if (cadence.second()) sync |= drainToggleEnergy(player, data);
		if (sync) PowersPackets.syncTo(player);
	}

	static void forget(UUID playerId) {
		WAS_SLEEPING.remove(playerId);
		RealmSoundscape.forget(playerId);
	}

	static void clear() {
		WAS_SLEEPING.clear();
		RealmSoundscape.clear();
	}

	static void migrateLegacyRealmGamemode(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		var decision = LegacyRealmGamemodeRules.decide(
				data.legacyPreviousGameModeName(), player.gameMode());
		if (decision.clearSnapshot()) data.clearLegacyPreviousGameMode();
		if (decision.restore() != null) player.setGameMode(decision.restore());
	}

	private static void tickToggles(ServerPlayer player, int serverTick, PlayerPowers.PlayerPowersData data) {
		if (data.getActiveToggles().isEmpty()) return;
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			Power power = data.getPower(slot);
			if (power == null) continue;
			Ability ability = power.ability();
			if (ability != null && ability.isToggle() && data.isToggleActive(power.id().toString())
					&& serverTick % Math.max(1, ability.activeTickInterval()) == 0) {
				CastPalette.run(SkillSystem.hasDarknessTag(player), () -> ability.tickActive(player, data));
			}
		}
	}

	private static boolean drainToggleEnergy(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		if (data.getActiveToggles().isEmpty() || TestingOverrides.energyDisabled(player.getUUID())) return false;
		boolean changed = false;
		boolean drainedOut = false;
		for (int slot = 0; slot < PlayerPowers.SLOT_COUNT; slot++) {
			Power power = data.getPower(slot);
			if (power == null || power.ability() == null || !power.ability().isToggle()
					|| !data.isToggleActive(power.id().toString())) continue;
			int cost = PowerEnergy.ongoingCost(player, power.ability());
			if (cost <= 0) continue;
			changed = true;
			if (!data.consumeEnergy(cost)) {
				power.ability().activateToggleOff(player, data);
				data.setToggleActive(player, power.id().toString(), false);
				drainedOut = true;
			}
		}
		if (drainedOut) energyBacklash(player);
		return changed;
	}

	private static boolean drainExhaustionEnergy(ServerPlayer player, PlayerPowers.PlayerPowersData data) {
		MobEffectInstance exhaustion = player.getEffect(PowersEffects.EXHAUSTION);
		if (exhaustion == null) return false;
		int drain = Math.max(1, data.energyCapacity() / 20) * (1 + exhaustion.getAmplifier());
		int before = data.energy();
		data.drainEnergy(drain);
		return data.energy() != before;
	}

	private static void energyBacklash(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		if (player.isAlive()) {
			player.hurtServer(level, player.damageSources().magic(), player.getMaxHealth() * 0.7F);
		}
		GodlyPunishment.strike(level, player, 0xFFD700, true);
		PowerMessages.sendImportant(player, "energy.powers.backlash", 6);
	}
}
