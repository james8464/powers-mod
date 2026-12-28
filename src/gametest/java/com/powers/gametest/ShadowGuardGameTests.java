package com.powers.gametest;

import com.powers.PowersEffects;
import com.powers.PowersWeapons;
import com.powers.companion.PrivateCompanionManager;
import com.powers.companion.ShadowCompanionEntity;
import com.powers.companion.ShadowGuard;
import com.powers.companion.combat.ShadowPowerCatalogue;
import com.powers.companion.combat.ShadowPowerExecutor;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.magic.runtime.CastSource;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.DimensionalAnchorAbility;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import com.powers.power.abilities.EnergyDrainAbility;
import com.powers.power.abilities.TelekinesisAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.power.artifact.ArtifactChainManager;
import com.powers.power.crystals.DreamwalkingAbility;
import com.powers.power.travel.TravelCohort;
import com.powers.protection.ConsentKind;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Exercises the same player attachments, live body and server spell paths used in multiplayer. */
@SuppressWarnings("removal")
public final class ShadowGuardGameTests {
	private static ServerPlayer player(GameTestHelper helper, int x) {
		helper.setBlock(new BlockPos(x, 0, 3), Blocks.STONE);
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(x, 1, 3))), 0, 0);
		return player;
	}

	private static ServerPlayer owner(GameTestHelper helper, int rank) {
		ServerPlayer owner = player(helper, 3);
		owner.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(owner).setDarknessLevel(owner, rank);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		return owner;
	}

	private static void summon(ServerPlayer owner) {
		PrivateCompanionManager.interact(owner, -1);
		PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
	}

	private static ShadowCompanionEntity defender(ServerPlayer owner) {
		summon(owner);
		return PrivateCompanionManager.body(owner.getUUID()).orElseThrow();
	}

	@GameTest(padding = 48)
	public void shadowGripRespectsBreakingShellsAndBossResistance(GameTestHelper helper) {
		var caster = survival(helper, 1);
		var target = survival(helper, 5);
		var level = helper.getLevel();
		var boss = helper.spawn(EntityTypes.RAVAGER, new BlockPos(4, 2, 4));
		boss.setNoAi(true);
		boss.addTag(ControlResistance.RESISTED_TAG);
		try {
			var shadow = arm(caster, true);
			var context = new ShadowPowerExecutor.ExecutionContext(caster, false, level.getServer().getTickCount(), true);
			var grip = ShadowPowerCatalogue.find("telekinesis");
			float health = target.getHealth();
			helper.assertTrue(ForcefieldAbility.grantWard(target, target, 1, false), "Ward did not start");
			var impact = ShadowPowerExecutor.execute(level, shadow, target, grip, context);
			helper.assertTrue(impact.success() && ForcefieldAbility.wardOwner(target, context.serverTick()) == null,
					"Breaking a ward should cost Shadow one cast");
			helper.assertTrue(target.getHealth() == health && target.getDeltaMovement().lengthSqr() == 0
					&& !target.hasEffect(MobEffects.SLOWNESS), "Last point of ward let damage or control through");
			shadow.setEnergy(1800);
			var hit = ShadowPowerExecutor.execute(level, shadow, boss, grip, context);
			var slow = boss.getEffect(MobEffects.SLOWNESS);
			helper.assertTrue(hit.success() && slow != null && slow.getDuration() == 30
					&& boss.getDeltaMovement().length() > .3 && boss.getDeltaMovement().length() < .5,
					"Shadow ignored the boss's reduced stun or impulse");
		} finally {
			boss.discard();
			ForcefieldAbility.clear(target.getUUID());
			PrivateCompanionManager.forget(caster);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void onlyFinalThreeRanksCanKeepShadow(GameTestHelper helper) {
		var owner = owner(helper, 7);
		var data = PlayerPowers.get(owner);
		try {
			summon(owner);
			PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
			helper.assertTrue(PrivateCompanionManager.body(owner.getUUID()).isEmpty(),
					"Below-rank player summoned with a key or chat command");
			TestingOverrides.setAll(owner.getUUID(), true);
			summon(owner);
			helper.assertTrue(PrivateCompanionManager.body(owner.getUUID()).isEmpty(),
					"Energy and cooldown toggles incorrectly granted rank access");
			TestingOverrides.clear(owner.getUUID());
			data.setDarknessLevel(owner, 8);
			var body = defender(owner);
			data.setDarknessLevel(owner, 7);
			PrivateCompanionManager.reconcileEligibility(owner);
			helper.assertTrue(PrivateCompanionManager.body(owner.getUUID()).isEmpty() && body.isRemoved(),
					"Demotion left a companion behind");
			owner.getInventory().clearContent();
			TestingOverrides.setUnrestricted(owner.getUUID(), true);
			defender(owner);
			owner.removeTag(SkillSystem.DARKNESS_TAG);
			PrivateCompanionManager.reconcileEligibility(owner);
			summon(owner);
			helper.assertTrue(PrivateCompanionManager.body(owner.getUUID()).isEmpty(),
					"Testing access bypassed the infection requirement");
		} finally {
			TestingOverrides.clear(owner.getUUID());
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void hiddenGuardBreaksAnchorsButHasAnOpening(GameTestHelper helper) {
		var owner = owner(helper, 8);
		var caster = player(helper, 6);
		var data = PlayerPowers.get(owner);
		data.setConsent(ConsentKind.TELEPORT, true);
		try {
			var body = defender(owner);
			int energy = body.energy();
			helper.assertFalse(DimensionalAnchorAbility.apply(caster, owner), "Hostile realm bind passed");
			helper.assertTrue(data.dimensionalAnchor() == null && body.energy() == energy - 600
					&& !body.revealed() && body.getTarget() == null,
					"Hidden intervention revealed Shadow, attacked, charged incorrectly or left a bind");
			for (var threat : ShadowGuard.Threat.values()) {
				helper.assertTrue(ShadowGuard.intercept(caster, owner, threat), "Burst bypassed hold " + threat);
				helper.assertFalse(ShadowGuard.intercept(owner, owner, threat), "Self cast blocked " + threat);
			}
			helper.assertTrue(body.energy() == energy - 600, "Simultaneous casts charged multiple times");
			data.setCooldown("shadow_guard", owner.level().getGameTime() + 80);
			helper.assertTrue(DimensionalAnchorAbility.apply(caster, owner) && data.dimensionalAnchor() != null,
					"Guard stayed invulnerable throughout recovery");
			data.clearCooldown("shadow_guard");
			body.setEnergy(599);
			helper.assertFalse(ShadowGuard.intercept(caster, owner, ShadowGuard.Threat.POSSESSION),
					"Empty guard stopped control without enough energy");
		} finally {
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void dreamAndRemoteViewLeaveNoCameraOrLease(GameTestHelper helper) {
		var owner = owner(helper, 9);
		var caster = player(helper, 6);
		var data = PlayerPowers.get(owner);
		data.setConsent(ConsentKind.DREAMWALK, true);
		TestingOverrides.setUnrestricted(caster.getUUID(), true);
		try {
			var body = defender(owner);
			int energy = body.energy();
			helper.assertFalse(VesselPossessionAbility.beginDreamwalk(caster, owner, 100, CastSource.CRYSTAL),
					"Blue crystal took the protected body");
			helper.assertTrue(body.energy() == energy - 600, "Dream never reached the defender");
			data.clearCooldown("shadow_guard");
			helper.assertFalse(DreamwalkingAbility.beginRemoteView(caster, owner, 100), "Remote view leaked");
			helper.assertTrue(body.energy() == energy - 1200, "Scry never reached the defender");
			helper.assertTrue(!caster.isSpectator() && caster.getCamera() == caster
					&& BodyProxyManager.bodyIdForOwner(caster.getUUID()) == null
					&& MindSessionManager.activeFor(caster.getUUID()).isEmpty()
					&& MindSessionManager.activeFor(owner.getUUID()).isEmpty(),
					"Interception left a projection, camera or occupied mind");
		} finally {
			TestingOverrides.clear(caster.getUUID());
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void unwillingCompanionStaysBehindWithShadow(GameTestHelper helper) {
		var owner = owner(helper, 10);
		var caster = player(helper, 4);
		var level = helper.getLevel();
		try {
			var body = defender(owner);
			int energy = body.energy();
			var position = owner.position();
			helper.setBlock(new BlockPos(6, 0, 3), Blocks.STONE);
			var target = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(6, 1, 3)));
			var cohort = new TravelCohort.Snapshot(level, position, caster, caster, List.of(
					new TravelCohort.Member(body, Vec3.ZERO), new TravelCohort.Member(owner, Vec3.ZERO)));
			helper.assertTrue(TravelCohort.move(cohort, level, target) == 0
					&& body.energy() == energy - 600 && position.equals(owner.position()),
					"Forced group travel took a protected player or their Shadow");
		} finally {
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void revealedDefenderNeedsToStayNearOwner(GameTestHelper helper) {
		var owner = owner(helper, 8);
		var caster = player(helper, 6);
		try {
			PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
			PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
			var body = PrivateCompanionManager.body(owner.getUUID()).orElseThrow();
			helper.assertTrue(body.revealed(), "Expected a public defender");
			body.setPos(owner.position().add(26, 0, 0));
			helper.assertFalse(ShadowGuard.intercept(caster, owner, ShadowGuard.Threat.CHAIN),
					"A distant public defender intervened");
			body.setPos(owner.position().add(0, 0, 2));
			helper.assertTrue(ShadowGuard.intercept(caster, owner, ShadowGuard.Threat.CHAIN),
					"A nearby public defender ignored a hostile chain");
		} finally {
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	private static ServerPlayer survival(GameTestHelper helper, int z) {
		var pilot = RiteTestPilot.survival(helper);
		pilot.setNoGravity(true);
		pilot.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, z))), 0, 0);
		var data = PlayerPowers.get(pilot);
		data.setSkillLevel(pilot, 10);
		data.setConsent(ConsentKind.TELEPORT, true);
		data.setConsent(ConsentKind.POSSESSION, true);
		data.setSlots(pilot, List.of("powers:vessel_possession", "powers:energy_drain",
				"powers:telekinesis"));
		data.forceRestoreEnergy();
		return pilot;
	}

	private static ShadowCompanionEntity arm(ServerPlayer owner, boolean revealed) {
		owner.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(owner).setDarknessLevel(owner, 8);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		if (revealed) PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
		var body = defender(owner);
		body.setPos(owner.position().add(2, 0, 0));
		body.setEnergy(1800);
		return body;
	}

	@GameTest(padding = 48)
	public void possessionChainsAndDrainShareOneDefense(GameTestHelper helper) {
		var caster = survival(helper, 1);
		var owner = survival(helper, 4);
		var casterData = PlayerPowers.get(caster);
		var data = PlayerPowers.get(owner);
		try {
			var shadow = arm(owner, false);
			var energy = data.energy();
			helper.assertFalse(new VesselPossessionAbility().activate(caster, casterData),
					"Stronger caster stole the protected body");
			helper.assertTrue(shadow.energy() == 1200 && caster.getCamera() == caster && !caster.isSpectator()
					&& !VesselPossessionAbility.isControlledPlayer(owner.getUUID())
					&& MindSessionManager.activeFor(owner.getUUID()).isEmpty()
					&& BodyProxyManager.bodyIdForOwner(caster.getUUID()) == null,
					"Possession failed before reaching guard, or left a host under control");
			helper.assertFalse(ArtifactChainManager.bind(caster, owner, ArtifactAlignment.LIGHT),
					"Artifact chain bypassed the same guard window");
			data.clearCooldown("shadow_guard");
			helper.assertTrue(!ArtifactChainManager.bind(caster, owner, ArtifactAlignment.DARKNESS)
					&& shadow.energy() == 600, "Artifact chain did not hit the guard");
			data.clearCooldown("shadow_guard");
			helper.assertTrue(!new EnergyDrainAbility().activate(caster, casterData)
					&& !EnergyDrainAbility.isChanneling(caster.getUUID())
					&& shadow.energy() == 0 && energy == data.energy(),
					"Drain bypassed the guard, opened a channel or stole energy");
			data.clearCooldown("shadow_guard");
			helper.assertTrue(new VesselPossessionAbility().activate(caster, casterData)
					&& VesselPossessionAbility.isControlledPlayer(owner.getUUID()),
					"An exhausted guard still blocked valid possession");
		} finally {
			VesselPossessionAbility.clear(caster);
			ArtifactChainManager.forget(caster.getUUID());
			EnergyDrainAbility.clear(caster.getUUID());
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void anotherPlayersShadowCannotBypassTheGuard(GameTestHelper helper) {
		var caster = survival(helper, 1);
		var owner = survival(helper, 4);
		try {
			var attacker = arm(caster, true);
			var defender = arm(owner, false);
			var context = new ShadowPowerExecutor.ExecutionContext(caster, false,
					helper.getLevel().getServer().getTickCount(), true);
			var data = PlayerPowers.get(owner);
			int before = data.energy();
			float health = owner.getHealth();
			var position = attacker.position();
			for (String power : List.of("vessel_possession", "astral_projection", "energy_drain",
					"telekinesis")) {
				data.clearCooldown("shadow_guard");
				defender.setEnergy(1800);
				var result = ShadowPowerExecutor.execute(helper.getLevel(), attacker, owner,
						ShadowPowerCatalogue.find(power), context);
				helper.assertTrue(!result.success() && defender.energy() == 1200
						&& position.equals(attacker.position()) && data.energy() == before
						&& owner.getHealth() == health && owner.getDeltaMovement().lengthSqr() == 0,
						"Companion guard mismatch for " + power + " (" + result.reason() + ")");
			}
		} finally {
			PrivateCompanionManager.forget(caster);
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void mentalGuardRepelsForcedMovement(GameTestHelper helper) {
		var caster = survival(helper, 1);
		var owner = survival(helper, 4);
		var data = PlayerPowers.get(caster);
		var server = helper.getLevel().getServer();
		try {
			var shadow = arm(owner, false);
			owner.setDeltaMovement(Vec3.ZERO);
			new TelekinesisAbility().activate(caster, data);
			helper.assertTrue(shadow.energy() == 1200 && owner.getDeltaMovement().lengthSqr() == 0,
					"Telekinesis bypassed the mental guard");
			new TelekinesisAbility().activate(caster, data);
			helper.assertTrue(shadow.energy() == 1200 && owner.getDeltaMovement().lengthSqr() == 0,
					"Repeated attempt charged twice during the same guard window");
		} finally {
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void trustedTravelAndCollateralRealmBindingAreDistinct(GameTestHelper helper) {
		var owner = survival(helper, 4);
		var ally = survival(helper, 3);
		var enemy = survival(helper, 1);
		var board = helper.getLevel().getServer().getScoreboard();
		var team = board.addPlayerTeam("sg" + owner.getUUID().toString().substring(0, 12));
		try {
			board.addPlayerToTeam(owner.getScoreboardName(), team);
			board.addPlayerToTeam(ally.getScoreboardName(), team);
			var shadow = arm(owner, false);
			var data = PlayerPowers.get(owner);
			data.setConsent(ConsentKind.COMPANION, true);
			helper.assertFalse(ShadowGuard.intercept(ally, owner, ShadowGuard.Threat.PASSAGE),
					"Consenting teammates could not travel together");
			helper.assertFalse(ShadowGuard.intercept(ally, owner, ShadowGuard.Threat.POSSESSION),
					"Consenting teammate could not take control");
			helper.assertTrue(shadow.energy() == 1800, "Friendly actions depleted the defender");
			helper.assertTrue(DimensionalAnchorAbility.apply(enemy, ally)
					&& PlayerPowers.get(ally).dimensionalAnchor() != null,
					"Guard cancelled another player's anchor");
			helper.assertTrue(data.dimensionalAnchor() == null && shadow.energy() == 1200,
					"The anchor spread to a protected teammate");
			data.clearCooldown("shadow_guard");
			data.setConsent(ConsentKind.COMPANION, false);
			helper.assertTrue(ShadowGuard.intercept(ally, owner, ShadowGuard.Threat.PASSAGE),
					"Scoreboard membership alone counted as consent");
			data.clearCooldown("shadow_guard");
			owner.getInventory().setItem(10, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD));
			helper.assertTrue(AmethystDampening.update(owner), "Carried shard did not dampen the owner");
			owner.addEffect(new MobEffectInstance(PowersEffects.AMETHYST_POISONING, 60));
			owner.getInventory().setItem(10, net.minecraft.world.item.ItemStack.EMPTY);
			helper.assertTrue(AmethystDampening.update(owner)
					&& owner.getEffect(PowersEffects.AMETHYST_POISONING).getDuration() == 60,
					"Removing a shard cleared independent amethyst poisoning");
			helper.assertTrue(!ShadowGuard.intercept(enemy, owner, ShadowGuard.Threat.GRIP)
					&& shadow.energy() == 600, "Amethyst did not suppress the guard cleanly");
		} finally {
			board.removePlayerTeam(team);
			PrivateCompanionManager.forget(owner);
		}
		helper.succeed();
	}
}
