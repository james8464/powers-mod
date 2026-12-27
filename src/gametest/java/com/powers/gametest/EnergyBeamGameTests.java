package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.fx.VisualScarService;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.EnergyBeamAbility;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Live proof that Energy Beam visuals outpace discrete damage and leave only transient scorch. */
public final class EnergyBeamGameTests {
	@GameTest(maxTicks = 40)
	public void darknessArtifactBeamHitsLightHerald(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.DARKNESS, PowersEntities.LIGHT_HERALD);
	}

	@GameTest(maxTicks = 40)
	public void darknessArtifactBeamHitsDarkHerald(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.DARKNESS, PowersEntities.DARK_HERALD);
	}

	@GameTest(maxTicks = 40)
	public void darknessArtifactBeamHitsFirstVessel(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.DARKNESS, PowersEntities.FIRST_VESSEL);
	}

	@GameTest(maxTicks = 40)
	public void lightArtifactBeamHitsLightHerald(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.LIGHT, PowersEntities.LIGHT_HERALD);
	}

	@GameTest(maxTicks = 40)
	public void lightArtifactBeamHitsDarkHerald(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.LIGHT, PowersEntities.DARK_HERALD);
	}

	@GameTest(maxTicks = 40)
	public void lightArtifactBeamHitsFirstVessel(GameTestHelper helper) {
		artifactBeam(helper, com.powers.item.artifact.ArtifactAlignment.LIGHT, PowersEntities.FIRST_VESSEL);
	}

	@SuppressWarnings("removal")
	private static void artifactBeam(GameTestHelper helper, com.powers.item.artifact.ArtifactAlignment alignment,
			net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type) {
		var caster = helper.makeMockServerPlayerInLevel();
		caster.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		caster.setNoGravity(true);
		var origin = helper.absolutePos(new BlockPos(3, 4, 3));
		caster.snapTo(origin.getX() + 0.5, 100, origin.getZ() + 0.5, 0, 0);
		var data = PlayerPowers.get(caster);
		data.setSkillLevel(caster, 1);
		data.setDarknessLevel(caster, 1);
		boolean darkness = alignment == com.powers.item.artifact.ArtifactAlignment.DARKNESS;
		if (darkness) caster.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		caster.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
				com.powers.PowersWeapons.weapon(darkness ? "lycanbane" : "heavenly_partisan").getDefaultInstance());
		data.forceRestoreEnergy();
		int energy = data.energy();
		var boss = helper.spawn(type, new BlockPos(3, 4, 7));
		boss.setNoAi(true);
		boss.setNoGravity(true);
		boss.setPos(caster.getX(), 100, caster.getZ() + 4);
		double initial = vitality(boss);
		helper.assertTrue(com.powers.item.ArtifactWeaponManager.select(caster, alignment, "innate/energy_beam", -1),
				"Artifact refused Energy Beam selection");
		helper.assertTrue(com.powers.item.ArtifactWeaponManager.activateSelected(caster, alignment)
				== AbilityActivationService.Result.ACTIVATED && data.energy() < energy,
				"Artifact Energy Beam activation did not succeed and spend energy");
		helper.runAfterDelay(24, () -> {
			try {
				var diagnostics = EnergyBeamAbility.diagnosticsForTest(caster.getUUID());
				helper.assertTrue(diagnostics.damageBeats() == 2 && vitality(boss) < initial,
						"Energy Beam did not damage the boss on its two authoritative beats: " + diagnostics);
				helper.succeed();
			} finally {
				EnergyBeamAbility.clear(caster.getUUID());
			}
		});
	}

	@GameTest(maxTicks = 40)
	@SuppressWarnings("removal")
	public void shadowSwordTracksAnAirborneWitherThenSwingsToAnotherTarget(GameTestHelper helper) {
		var caster = helper.makeMockServerPlayerInLevel();
		caster.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		caster.setNoGravity(true);
		var origin = helper.absolutePos(new BlockPos(3, 4, 3));
		caster.snapTo(origin.getX() + .5, 100, origin.getZ() + .5, 0, 0);
		var data = PlayerPowers.get(caster);
		data.setSkillLevel(caster, 1);
		data.setDarknessLevel(caster, 1);
		data.forceRestoreEnergy();
		caster.addTag(com.powers.player.SkillSystem.DARKNESS_TAG);
		caster.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
				com.powers.PowersWeapons.weapon("lycanbane").getDefaultInstance());
		var wither = helper.spawn(EntityTypes.WITHER, new BlockPos(3, 4, 5));
		wither.setNoAi(true);
		wither.setNoGravity(true);
		wither.setPos(caster.getX(), 106, caster.getZ() + 4);
		var other = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(1, 4, 3));
		other.setNoAi(true);
		other.setNoGravity(true);
		other.setPos(caster.getX() - 4, 104, caster.getZ());
		float initial = wither.getHealth();
		float second = other.getHealth();
		aimUp(caster, wither, 0);
		var alignment = ArtifactAlignment.DARKNESS;
		helper.assertTrue(ArtifactWeaponManager.select(caster, alignment, "innate/energy_beam", -1)
				&& ArtifactWeaponManager.activateSelected(caster, alignment) == AbilityActivationService.Result.ACTIVATED,
				"Shadow Sword failed to channel heat vision");
		helper.runAfterDelay(12, () -> {
			helper.assertTrue(wither.getHealth() < initial && other.getHealth() == second,
					"First pulse did not hit only the flying Wither");
			aimUp(caster, other, 90);
		});
		helper.runAfterDelay(23, () -> {
			try {
				helper.assertTrue(other.getHealth() < second && other.isOnFire(),
						"Second pulse failed to follow the new airborne aim");
				helper.succeed();
			} finally {
				EnergyBeamAbility.clear(caster.getUUID());
				wither.discard();
				other.discard();
			}
		});
	}

	private static void aimUp(net.minecraft.server.level.ServerPlayer caster,
			net.minecraft.world.entity.LivingEntity target, float yaw) {
		Vec3 delta = target.getBoundingBox().getCenter().subtract(caster.getEyePosition());
		caster.setYRot(yaw);
		caster.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
	}

	@GameTest(maxTicks = 45)
	@SuppressWarnings("removal")
	public void wardTakesTheFirstBeamThenCoverStopsTheNextPulse(GameTestHelper helper) {
		var caster = helper.makeMockServerPlayerInLevel();
		caster.setNoGravity(true);
		caster.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 3, 2))), 0, 0);
		var data = PlayerPowers.get(caster);
		data.setSlots(caster, List.of("powers:energy_beam", "powers:size_shift", "powers:double_health"));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 3, 5));
		target.setNoAi(true);
		target.setNoGravity(true);
		float health = target.getHealth();
		var shields = com.powers.power.state.MagicShieldManager.global();
		shields.raise(target.getUUID(), 40, Long.MAX_VALUE);
		helper.assertTrue(new EnergyBeamAbility().activate(caster, data), "Could not start ward test");
		helper.runAfterDelay(13, () -> {
			var ward = shields.snapshot(target.getUUID(), helper.getLevel().getServer().getTickCount()).orElseThrow();
			helper.assertTrue(ward.integrity() < 40 && target.getHealth() == health && !target.isOnFire(),
					"First contact must spend only ward integrity");
			shields.remove(target.getUUID());
			helper.setBlock(new BlockPos(2, 4, 4), Blocks.BEDROCK);
		});
		helper.runAfterDelay(23, () -> {
			try {
				helper.assertTrue(EnergyBeamAbility.diagnosticsForTest(caster.getUUID()).damageBeats() == 2
								&& target.getHealth() == health && !target.isOnFire(),
						"Second pulse crossed newly placed cover");
				helper.succeed();
			} finally {
				EnergyBeamAbility.clear(caster.getUUID());
				shields.remove(target.getUUID());
			}
		});
	}

	private static double vitality(net.minecraft.world.entity.Mob boss) {
		return boss instanceof com.powers.entity.FirstVessel vessel ? vessel.effectiveHealth() : boss.getHealth();
	}

	@GameTest(maxTicks = 50)
	@SuppressWarnings("removal")
	public void mendingBeamNeverTurnsHostileWhenTheWardFalls(GameTestHelper helper) {
		var caster = helper.makeMockServerPlayerInLevel();
		var level = helper.getLevel();
		var pos = helper.absolutePos(new BlockPos(2, 4, 2));
		caster.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos), 0, 0);
		caster.setNoGravity(true);
		caster.setShiftKeyDown(true);
		PlayerPowers.get(caster).setSlots(caster, List.of("powers:energy_beam", "powers:size_shift", "powers:double_health"));
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 4, 5));
		target.setNoAi(true);
		target.setNoGravity(true);
		float initial = target.getHealth();
		var shields = com.powers.power.state.MagicShieldManager.global();
		shields.raise(target.getUUID(), 40, Long.MAX_VALUE);
		shields.absorb(target.getUUID(), 24, level.getServer().getTickCount());
		var ability = new EnergyBeamAbility();
		helper.assertTrue(ability.activate(caster, PlayerPowers.get(caster)), "Cannot start transfer");
		caster.setShiftKeyDown(false);
		helper.runAfterDelay(15, () -> {
			var ward = shields.snapshot(target.getUUID(), level.getServer().getTickCount()).orElseThrow();
			helper.assertTrue(ward.integrity() > 16 && ward.maximum() == 40, "Failed to mend");
			shields.remove(target.getUUID());
		});
		helper.runAfterDelay(37, () -> {
			EnergyBeamAbility.clear(caster.getUUID());
			helper.assertTrue(target.getHealth() == initial && !target.isOnFire(), "Mending beam inflicted damage");
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 40)
	@SuppressWarnings("removal")
	public void liveAimRefreshesEveryTickWhileDamageAndScorchStayDiscrete(GameTestHelper helper) {
		var caster = helper.makeMockServerPlayerInLevel();
		BlockPos origin = helper.absolutePos(new BlockPos(2, 4, 2));
		caster.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
		caster.setNoGravity(true);
		caster.setYRot(0.0F);
		caster.setXRot(0.0F);
		PlayerPowers.get(caster).setSlots(caster, List.of(
				"powers:energy_beam", "powers:size_shift", "powers:double_health"));
		TestingOverrides.setEnergyDisabled(caster.getUUID(), true);
		EnergyBeamAbility.clear(caster.getUUID());
		// Keep the full line of sight inside the template. The far wall at its
		// boundary can otherwise intercept both discrete pulses before the actor.
		BlockPos targetPos = new BlockPos(2, 4, 5);
		var target = helper.spawn(PowersEntities.POWER_TEST_ACTOR, targetPos);
		target.setNoAi(true);
		target.setNoGravity(true);
		helper.setBlock(targetPos.below(), Blocks.OBSIDIAN);
		float initialHealth = target.getHealth();
		EnergyBeamAbility ability = new EnergyBeamAbility();
		helper.assertTrue(AbilityActivationService.activate(caster, ability,
				ability.id().toString()) == AbilityActivationService.Result.ACTIVATED,
				"Energy Beam did not enter its production activation pipeline");

		helper.runAfterDelay(24, () -> {
			try {
				EnergyBeamAbility.ChannelDiagnostics diagnostics =
						EnergyBeamAbility.diagnosticsForTest(caster.getUUID());
				helper.assertTrue(diagnostics.damageBeats() == 2,
						"Energy Beam did not retain its exact ten-tick damage cadence: " + diagnostics);
				helper.assertTrue(diagnostics.visualFrames() >= diagnostics.damageBeats() * 8,
						"Live-aim presentation did not refresh between damage beats: " + diagnostics);
				helper.assertTrue(diagnostics.scorchRequests() == diagnostics.damageBeats(),
						"Accepted body hits did not request one temporary scorch each: " + diagnostics);
				helper.assertTrue(target.getHealth() < initialHealth,
						"The discrete authoritative beats dealt no damage");
				helper.assertTrue(helper.getBlockState(targetPos.below()).is(Blocks.OBSIDIAN),
						"The temporary body-hit scorch mutated its supporting block");
				helper.assertTrue(VisualScarService.diagnosticsForTest(
						helper.getLevel().getServer(), caster.getUUID()).activeCount() > 0,
						"The accepted body hit produced no transient scorch decal");
				helper.succeed();
			} finally {
				EnergyBeamAbility.clear(caster.getUUID());
				TestingOverrides.clear(caster.getUUID());
			}
		});
	}

	@GameTest(maxTicks = 100, padding = 48)
	public void heldBeamBurnsPastTwoSecondsAndStopsOnRecast(GameTestHelper h) {
		var player = RiteTestPilot.survival(h);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2, 3, 2))), 0, -40);
		player.setNoGravity(true);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:energy_beam", "powers:flight", "powers:forcefield"));
		data.forceRestoreEnergy();
		var beam = new EnergyBeamAbility();
		h.runBeforeTestEnd(() -> EnergyBeamAbility.clear(player.getUUID()));
		h.assertTrue(AbilityActivationService.activate(player, beam, beam.id().toString())
				== AbilityActivationService.Result.ACTIVATED, "Could not start beam");
		int afterCast = data.energy();
		h.runAfterDelay(72, () -> {
			h.assertTrue(EnergyBeamAbility.diagnosticsForTest(player.getUUID()).damageBeats() >= 6,
					"Beam went out after four pulses");
			h.assertTrue(data.energy() < afterCast - 30, "Beam did not consume ongoing energy");
			int before = data.energy();
			h.assertTrue(AbilityActivationService.activate(player, beam, beam.id().toString())
					== AbilityActivationService.Result.ACTIVATED, "Could not end beam");
			h.assertFalse(beam.isSelectionAction(player), "Beam survived release");
			h.assertTrue(before == data.energy(), "Release consumed energy");
			h.succeed();
		});
	}

	@GameTest(maxTicks = 40, padding = 48)
	public void emptyEnergyStopsTheBeamBeforeTheNextUnpaidHit(GameTestHelper h) {
		var player = RiteTestPilot.survival(h);
		player.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2, 3, 2))), 0, -40);
		player.setNoGravity(true);
		var data = PlayerPowers.get(player);
		data.setSlots(player, List.of("powers:energy_beam", "powers:flight", "powers:forcefield"));
		var beam = new EnergyBeamAbility();
		h.runBeforeTestEnd(() -> EnergyBeamAbility.clear(player.getUUID()));
		h.assertTrue(beam.activate(player, data), "Could not start beam");
		data.drainEnergy(data.energy());
		h.runAfterDelay(26, () -> {
			h.assertFalse(beam.isSelectionAction(player), "Unpaid beam continued");
			h.succeed();
		});
	}
}
