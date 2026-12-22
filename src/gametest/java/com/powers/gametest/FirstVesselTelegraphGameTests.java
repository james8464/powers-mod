package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.boss.FirstVesselCombat;
import com.powers.boss.FirstVesselPhase;
import com.powers.boss.FirstVesselPowerCatalogue;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowRequestRange;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.companion.combat.ShadowPowerCatalogue;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import com.powers.animation.CastingPoseService;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

/** Live target, counterplay and damage checks for bosses and Shadow. */
public final class FirstVesselTelegraphGameTests {
	@GameTest
	public void bothHeraldsLockBeamBeforeDamage(GameTestHelper helper) throws Exception {
		var tick = com.powers.entity.RealmHerald.class.getDeclaredMethod("tickBeam",
				net.minecraft.server.level.ServerLevel.class, com.powers.realm.RealmHeraldCourtRules.Profile.class);
		tick.setAccessible(true);
		var profile = com.powers.realm.RealmHeraldCourtRules.profile(
				com.powers.realm.RealmHeraldCourtRules.Phase.VERDICT, 1);
		for (var type : java.util.List.of(PowersEntities.DARK_HERALD, PowersEntities.LIGHT_HERALD)) {
			var herald = helper.spawn(type, new BlockPos(1, 2, 2));
			var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
			if (type == PowersEntities.LIGHT_HERALD) target.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			else target.removeTag(com.powers.player.SkillSystem.DARKNESS_TAG);
			herald.beginCourtEncounter();
			target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(250);
			target.setHealth(250);
			herald.setTarget(target);
			float initial = target.getHealth();
			herald.tickCount = 80;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Beam fired before its warning");
			target.setPos(target.position().add(0, 0, 3));
			herald.tickCount = 100;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Herald tracked a sidestep after lock");
			herald.tickCount = 160;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Second warning dealt damage");
			boolean light = type == PowersEntities.LIGHT_HERALD;
			helper.assertTrue(com.powers.boss.BossReactionManager.onConcordImpact(
					helper.getLevel(), herald, light), "Opposed Concord did not stagger the Herald");
			herald.tickCount = 180;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() == initial, "Stagger failed to cancel a charging Herald beam");
			target.addEffect(com.powers.PowerStatusEffects.hidden(
					light ? MobEffects.GLOWING : MobEffects.DARKNESS, 60, 0, false, true));
			herald.tickCount = 240;
			tick.invoke(herald, helper.getLevel(), profile);
			herald.tickCount = 260;
			tick.invoke(herald, helper.getLevel(), profile);
			helper.assertTrue(target.getHealth() < initial, "Standing in the beam failed to deal damage");
			double outward = target.getDeltaMovement().dot(target.position().subtract(herald.position()));
			helper.assertTrue(light ? outward > 0 : outward < 0, "Court beam moved marked target the wrong way");
			CastingPoseService.clear(herald);
			herald.discard();
			target.discard();
		}
		helper.succeed();
	}

	@GameTest
	public void vesselFireballRespectsCoverAtRelease(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(1, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
		var fireball = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("fireball")).findFirst().orElseThrow();
		float initial = target.getHealth();
		for (int y = 2; y <= 5; y++) helper.setBlock(new BlockPos(3, y, 2), Blocks.STONE);
		helper.assertTrue(!FirstVesselCombat.cast(helper.getLevel(), vessel, target, fireball,
				FirstVesselPhase.AWAKENING) && target.getHealth() == initial,
				"Taking cover did not cancel the warned shot");
		var exposed = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(1, 2, 5));
		var freeze = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("time_freeze")).findFirst().orElseThrow();
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, exposed, freeze,
				FirstVesselPhase.LAST_COVENANT) && exposed.hasEffect(MobEffects.SLOWNESS)
				&& !target.hasEffect(MobEffects.SLOWNESS) && !target.hasEffect(MobEffects.MINING_FATIGUE),
				"Freeze must affect the exposed target and spare the bystander behind cover");
		for (int y = 2; y <= 5; y++) helper.setBlock(new BlockPos(3, y, 2), Blocks.AIR);
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, target, fireball,
				FirstVesselPhase.AWAKENING) && target.getHealth() < initial,
				"Exposed target did not take fireball damage");
		var durable = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(5, 2, 2));
		durable.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(500);
		durable.setHealth(500);
		durable.setNoGravity(true);
		durable.setNoAi(true);
		vessel.setNoGravity(true);
		vessel.setNoAi(true);
		var ice = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("ice_manipulation")).findFirst().orElseThrow();
		var beam = FirstVesselPowerCatalogue.actions().stream()
				.filter(action -> action.powerId().equals("energy_beam")).findFirst().orElseThrow();
		helper.assertTrue(FirstVesselCombat.cast(helper.getLevel(), vessel, durable, ice,
				FirstVesselPhase.UNBOUND) && durable.getTicksFrozen() > 0, "Ice failed to chill target");
		durable.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		helper.runAfterDelay(20, () -> {
			float beforeBeam = durable.getHealth();
			helper.assertTrue(durable.getTicksFrozen() > 0
					&& FirstVesselCombat.cast(helper.getLevel(), vessel, durable, beam, FirstVesselPhase.UNBOUND)
					&& durable.getHealth() < beforeBeam && durable.getTicksFrozen() == 0
					&& durable.getDeltaMovement().horizontalDistanceSqr() > 1,
					"Beam did not shatter frost and throw the target");
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}

	@GameTest
	@SuppressWarnings("removal")
	public void shadowDropsDistantCombatTarget(GameTestHelper helper) {
		var owner = helper.makeMockServerPlayerInLevel();
		var observer = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(6, 2, 2));
		owner.setKnownMovement(new net.minecraft.world.phys.Vec3(0.25, 0, 0));
		owner.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
		helper.assertTrue(com.powers.boss.FirstVesselEncounterSnapshot.capture(
				observer, helper.getLevel(), owner, 1, "none").targetMoving(),
				"Client strafe was lost when the server had no knockback velocity");
		observer.discard();
		owner.setKnownMovement(net.minecraft.world.phys.Vec3.ZERO);
		var shadow = helper.spawn(PowersEntities.SHADOW_COMPANION, new BlockPos(1, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		shadow.configure(owner, com.powers.companion.ShadowCompanionData.defaults());
		owner.setPos(shadow.position());
		var board = helper.getLevel().getServer().getScoreboard();
		var team = board.addPlayerTeam("sh" + shadow.getUUID().toString().substring(0, 12));
		try {
			board.addPlayerToTeam(owner.getScoreboardName(), team);
			board.addPlayerToTeam(target.getScoreboardName(), team);
			int energy = shadow.energy();
			var rejected = ShadowPowerExecutor.execute(helper.getLevel(), shadow, target,
					ShadowPowerCatalogue.find("lightning_strike"), new ShadowPowerExecutor.ExecutionContext(
							owner, false, helper.getLevel().getServer().getTickCount()));
			helper.assertTrue(!ShadowCombatController.canPursue(owner, shadow, target)
					&& !rejected.success() && rejected.reason().equals("friendly_target")
					&& shadow.energy() == energy, "Shadow cast on its owner's scoreboard ally");
		} finally {
			board.removePlayerTeam(team);
		}
		helper.assertTrue(ShadowCombatController.canPursue(owner, shadow, target),
				"Former teammate remained ineligible");
		var wards = com.powers.power.state.MagicShieldManager.global();
		long now = helper.getLevel().getServer().getTickCount();
		wards.raise(target.getUUID(), 500.0F, now + 60);
		try {
			int energy = shadow.energy();
			float health = target.getHealth();
			var lightning = ShadowPowerCatalogue.find("lightning_strike");
			var strike = ShadowPowerExecutor.execute(helper.getLevel(), shadow, target, lightning,
					new ShadowPowerExecutor.ExecutionContext(owner, false, now));
			helper.assertTrue(strike.success() && shadow.energy() == energy - lightning.cost()
					&& target.getHealth() == health && wards.snapshot(target.getUUID(), now).orElseThrow().integrity() < 500,
					"Grounded Shadow lightning must spend energy and ward integrity, not health");
		} finally {
			wards.remove(target.getUUID());
			CastingPoseService.clear(shadow);
		}
		shadow.orderAttack(target);
		helper.assertTrue(shadow.getTarget() == target && shadow.followingAttackOrder(),
				"Shadow fixture failed to engage");
		target.setPos(owner.position().add(0, 36, 0));
		try {
			ShadowCombatController.tick(helper.getLevel(), shadow, owner, 10, 0L,
					ShadowRequestRange.AUTO, "");
			helper.assertTrue(shadow.getTarget() != target && !shadow.followingAttackOrder()
					&& !ShadowCombatController.canPursue(owner, shadow, target),
					"Shadow pursued an enemy outside owner range");
		} finally {
			ShadowCombatController.clearBody(shadow.getUUID());
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void liveMeleeGoalHonorsWarningAndReleases(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoGravity(true);
		vessel.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		var sawMelee = new java.util.concurrent.atomic.AtomicBoolean();
		long startGameTime = helper.getLevel().getGameTime();
		var trace = new java.util.ArrayList<String>();
		for (int tick = 1; tick < 60; tick++) {
			helper.runAtTickTime(tick, () -> {
				var damage = target.getLastDamageSource();
				var pose = CastingPoseService.current(vessel.getUUID(), helper.getLevel().getGameTime());
				if (vessel.tickCount % 5 == 0) {
					trace.add(vessel.tickCount + ":" + target.getHealth() + ":" + pose
							+ ":" + vessel.isWithinMeleeAttackRange(target));
				}
				if (damage != null && damage.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK)) {
					sawMelee.set(true);
				}
			});
		}
		for (int tick = 1; tick < 20; tick++) {
			helper.runAtTickTime(tick, () -> helper.assertTrue(target.getHealth() == health,
					"AI melee bypassed its counter window"));
		}
		helper.runAtTickTime(60, () -> {
			helper.assertTrue(target.getHealth() < health, "AI melee was starved by catalogue planning");
			helper.assertTrue(sawMelee.get(),
					"Catalogue damage cannot stand in for the live melee goal; source="
							+ target.getLastDamageSource() + " health=" + target.getHealth()
							+ " vessel=" + vessel.position() + " target=" + target.position()
							+ " age=" + vessel.tickCount + " selected=" + vessel.getTarget()
							+ " range=" + vessel.isWithinMeleeAttackRange(target)
							+ " sight=" + vessel.hasLineOfSight(target)
							+ " startGameTime=" + startGameTime + " trace=" + trace);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 80)
	public void changedMeleeTargetNeedsItsOwnWarning(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var first = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		var second = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 2, 3));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		first.setNoAi(true);
		first.setNoGravity(true);
		second.setNoAi(true);
		second.setNoGravity(true);
		vessel.setTarget(first);
		vessel.doHurtTarget(helper.getLevel(), first);
		float health = second.getHealth();
		helper.runAtTickTime(30, () -> {
			vessel.setTarget(second);
			helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), second),
					"A different target inherited the old melee warning");
			helper.assertTrue(second.getHealth() == health, "New target was hit without warning");
		});
		helper.runAtTickTime(60, () -> {
			helper.assertTrue(vessel.doHurtTarget(helper.getLevel(), second),
					"New target's completed melee warning never released");
			helper.assertTrue(second.getHealth() < health, "Second target took no warned damage");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 60)
	public void spellWindupCannotBeBypassedByMelee(GameTestHelper helper) throws Exception {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		var begin = com.powers.entity.FirstVessel.class.getDeclaredMethod("beginTechniqueTelegraph",
				net.minecraft.server.level.ServerLevel.class, String.class);
		begin.setAccessible(true);
		begin.invoke(vessel, helper.getLevel(), "world_suture");
		for (int tick = 0; tick < 40; tick++) {
			helper.runAtTickTime(tick, () -> {
				helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), target),
						"Melee bypassed an active technique warning");
				helper.assertTrue(target.getHealth() == health, "Melee damage overlapped spell windup");
			});
		}
		helper.runAtTickTime(40, () -> {
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 80)
	public void meleeCannotDamageBeforeItsWarningWindow(GameTestHelper helper) {
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 2, 2));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(3, 2, 2));
		vessel.setNoAi(true);
		vessel.setNoGravity(true);
		target.setNoAi(true);
		target.setNoGravity(true);
		vessel.setTarget(target);
		float health = target.getHealth();
		helper.assertTrue(!vessel.doHurtTarget(helper.getLevel(), target),
				"First Vessel melee bypassed its warning on the first attack");
		helper.assertTrue(target.getHealth() == health, "Melee damaged the target before warning");
		for (int tick = 1; tick < 20; tick++) {
			helper.runAtTickTime(tick, () -> {
				vessel.doHurtTarget(helper.getLevel(), target);
				helper.assertTrue(target.getHealth() == health, "Melee damaged during its counter window");
			});
		}
		helper.runAtTickTime(40, () -> {
			helper.assertTrue(vessel.doHurtTarget(helper.getLevel(), target),
					"Warned melee never released against its original nearby target");
			helper.assertTrue(target.getHealth() < health, "Warned melee did not damage its target");
			CastingPoseService.clear(vessel);
			helper.succeed();
		});
	}
}
