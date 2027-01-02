package com.powers;

import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerDamage;
import com.powers.power.abilities.EnergyDrainAbility;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.InvisibilityToggleAbility;
import com.powers.power.damage.LayeredDamageLedger;
import com.powers.power.abilities.BrittleArmorManager;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.travel.MindscapeMobReturnTracker;
import com.powers.power.artifact.ArtifactDeathWardManager;
import com.powers.power.artifact.ArtifactCovenantManager;
import com.powers.player.DarknessQuestTracker;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillQuestTracker;
import com.powers.progression.BossContributionManager;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellCastingManager;
import com.powers.spell.BloodReadingHistoryService;
import com.powers.entity.PlayerLikeTarget;
import com.powers.entity.TestActorPowerState;
import com.powers.companion.PrivateCompanionManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;

/** Registers damage policy, body-proxy mirroring, and cast interruption hooks. */
final class PowerCombatEvents {
	private PowerCombatEvents() {
	}

	static void register() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (com.powers.entity.KingdomDefender.blocksDamage(entity, source.getEntity())) return false;
			if (!com.powers.power.abilities.VesselCombat.allowsDamage(entity, source)) return false;
			float wardAmount = entity instanceof com.powers.entity.FirstVessel vessel
					? vessel.incomingWardDamage(amount) : amount;
			LayeredDamageLedger.global().recordIncoming(wardAmount);
			if (GlobalTimeStopManager.isStopped(((ServerLevel) entity.level()).getServer())) {
				if (!(source.getEntity() instanceof ServerPlayer actor)
						|| !GlobalTimeStopManager.mayAct(actor)) return false;
			}
			if (BodyProxyManager.isProxy(entity)) {
				return BodyProxyManager.allowsDamage(entity, source, amount);
			}
			if (PowerDamage.isPowerDamage(source)) {
				if (!PowerProtection.mayPowerDamage(source.getEntity(), entity)) return false;
				// Suppression prevents a forbidden impact from consuming shield integrity.
				if (AmethystDampening.blocksPowerImpact(entity)) return false;
			}
			if (entity instanceof ServerPlayer patient && com.powers.realm.BorrowedSeconds.holds(patient,source)) return false;
			if (ForcefieldAbility.absorbDamage(entity, source, wardAmount)) return false;
			if (wardAmount>0 && entity instanceof ServerPlayer operator && com.powers.realm.HeartArmour.absorb(operator,source)) return false;
			// Mindscape avatars keep their ordinary health while their proxy body is
			// independently vulnerable; blanket realm immunity would neutralize realm mobs.
			return true;
		});

		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			BodyProxyManager.afterDamage(entity, source, damageTaken);
			if (damageTaken <= 0) return;
			if (!blocked) {
				com.powers.realm.KingdomDistress.attacked(entity, source.getEntity());
				if (entity instanceof net.minecraft.world.entity.monster.Enemy && !(entity instanceof com.powers.entity.FirstVessel))
					com.powers.realm.HeartArmour.discharge(entity,source);
			}
			BrittleArmorManager.breakWithFire(entity, source.is(DamageTypeTags.IS_FIRE));
			BloodReadingHistoryService.recordDamage(entity, damageTaken);
			BossContributionManager.recordDamage(entity, source, damageTaken);
			ArtifactCovenantManager.shareDamage(entity, source, damageTaken);
			SpellCastingManager.markDamaged(entity);
			EnergyDrainAbility.markDamaged(entity);
			if (source.getEntity() instanceof ServerPlayer attacker) {
				InvisibilityToggleAbility.breakOnAttack(attacker);
			}
		});
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (!BodyProxyManager.allowsDeath(entity)) return false;
			if (entity instanceof ServerPlayer player
					&& !BodyProxyManager.allowsAvatarDeath(player, source)) return false;
			if (entity instanceof ServerPlayer player
					&& com.powers.power.rites.TemporalRites.preventDeath(player, source)) return false;
			return !(entity instanceof ServerPlayer player)
					|| !ArtifactDeathWardManager.preventDeath(player, source);
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			com.powers.realm.KingdomDistress.attacked(entity, source.getEntity());
			BrittleArmorManager.clear(entity);
			BloodReadingHistoryService.clear(entity);
			PrivateCompanionManager.afterDeath(entity);
			MindscapeMobReturnTracker.forget(entity);
			MindSessionManager.participantUnavailable(BodyProxyManager.mindIdentity(entity));
			if (entity instanceof ServerPlayer player) {
				com.powers.power.rites.RiteCasting.clear(player.getUUID());
				PlayerPowers.get(player).recordDeath(player);
			}
			if (entity instanceof PlayerLikeTarget) {
				TestActorPowerState.clear(entity.getUUID());
				ForcefieldAbility.clear(entity.getUUID());
			}
			DarknessQuestTracker.recordKill(entity, source);
			SkillQuestTracker.recordKill(entity, source);
		});
	}
}
