package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.testing.TestingOverrides;
import com.powers.player.SkillSystem;
import com.powers.player.PlayerPowerAffinity;
import com.powers.entity.PowerTestActor;
import com.powers.player.PlayerPowers;
import com.powers.magic.runtime.MagicRuntime;
import com.powers.power.AbilityActivationService;
import com.powers.power.ActivationCooldowns;
import com.powers.power.Power;
import com.powers.power.PowerAbilityRuntime;
import com.powers.power.PowerEnergy;
import com.powers.power.PowerRegistry;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityTypes;

import java.util.List;

/** Live-world probes for innates that previously had registry/rule evidence only. */
public final class LiveActionAcceptanceGameTests {
	private static final List<String> SAFE_ACTIONS = List.of(
			"size_shift", "starfall", "thunderclap", "speed_burst", "telekinesis",
			"super_speed", "breezy_bash", "invisibility",
			"ice_manipulation", "double_health");

	@GameTest(maxTicks = 40, padding = 20)
	public void healingMendsLightAndRecognisesOwnedCompanions(GameTestHelper h) {
		var player = RiteTestPilot.survival(h);
		var other = RiteTestPilot.survival(h);
		var origin = net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 4, 3)));
		player.snapTo(origin, 0, 0);
		other.snapTo(origin.add(1, 0, 0), 0, 0);
		var own = h.spawn(EntityTypes.WOLF, new BlockPos(3, 4, 4));
		var foreign = h.spawn(EntityTypes.WOLF, new BlockPos(3, 4, 2));
		own.tame(player);
		foreign.tame(other);
		own.setHealth(3);
		foreign.setHealth(3);
		player.setShiftKeyDown(true);
		var wards = com.powers.power.state.MagicShieldManager.global();
		var tick = h.getLevel().getServer().getTickCount();
		for (var p : List.of(player, other)) {
			wards.raise(p.getUUID(), p.getUUID(), 60, tick + 300, true, p == other);
			wards.absorb(p.getUUID(), 30, tick);
			h.runBeforeTestEnd(() -> wards.remove(p.getUUID()));
		}
		var spell = new com.powers.power.abilities.PlantHealingAbility();
		h.assertTrue(spell.activate(player, PlayerPowers.get(player)), "A wounded pet and a cracked ward were missed");
		h.assertTrue(own.getHealth() > 3 && foreign.getHealth() == 3, "Wrong pet healed");
		var light = wards.snapshot(player.getUUID(), tick).orElseThrow();
		h.assertTrue(light.integrity() > 30 && light.integrity() <= 60 && light.expiresAt() == tick + 300,
				"Light did not mend within its original limits");
		h.assertTrue(wards.snapshot(other.getUUID(), tick).orElseThrow().integrity() == 30, "Mended opposing ward");
		wards.remove(player.getUUID());
		own.setHealth(own.getMaxHealth());
		h.assertFalse(spell.activate(player, PlayerPowers.get(player)), "An empty pulse spent power");
		h.succeed();
	}

	@GameTest(maxTicks = 40, padding = 16)
	public void crystalSightHonoursConsentAndAmethyst(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		var peer = RiteTestPilot.survival(h);
		p.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, 1))), 0, 0);
		peer.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, 7))), 180, 0);
		com.powers.power.crystals.CrystalSightChecks.checkConsent(h, p, peer);
		h.succeed();
	}

	@GameTest(maxTicks = 40, padding = 16)
	public void crystalSightHonoursCoverAndProjectileOwnership(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		p.snapTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 3, 1))), 0, 0);
		var subject = h.spawn(EntityTypes.HUSK, new BlockPos(3, 3, 7));
		com.powers.power.crystals.CrystalSightChecks.verify(h, p, subject);
		h.succeed();
	}

	@GameTest(maxTicks = 120)
	@SuppressWarnings("removal")
	public void testingCommandGrantsTemporaryAccessOnlyToExecutor(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		var other = helper.makeMockServerPlayerInLevel();
		var data = PlayerPowers.get(player);
		var source = helper.getLevel().getServer().createCommandSourceStack().withEntity(player);
		var before = data.rankProgress(false);
		try {
			FixtureCommands.execute("powers testing on", source);
			helper.assertTrue(TestingOverrides.unrestricted(player.getUUID()), "Testing command did not unlock access");
			helper.assertFalse(TestingOverrides.unrestricted(other.getUUID()), "Leaked to another player");
			helper.assertTrue(SkillSystem.effectiveLevel(player) == 10 && SkillSystem.canEnterDarkRealm(player), "Rank or realm blocked");
			for (var alignment : ArtifactAlignment.values()) {
				helper.assertTrue(ArtifactWeaponManager.rank(player, alignment) == 10
						&& ArtifactWeaponManager.authorized(player, alignment), "Artifact blocked " + alignment);
			}
			for (var power : PowerRegistry.getAll()) {
				helper.assertTrue(PlayerPowerAffinity.permits(player, power), "Forbidden " + power.id());
				ActivationCooldowns.start(player, power.ability(), 600);
				helper.assertTrue(ActivationCooldowns.isReady(player, power.ability()), "Cooldown " + power.id());
			}
			helper.assertTrue(data.setRankFocus(false, "might_1"), "Rank focus locked");
			int energy = data.energy();
			helper.assertTrue(data.consumeEnergy(energy + 100) && data.energy() == energy, "Energy not free");
			data.setSlots(player, List.of("powers:void_beam", "powers:starfall", "powers:flight"));
			FixtureCommands.execute("powers testing off", source);
			helper.assertFalse(TestingOverrides.unrestricted(player.getUUID()), "Still unlocked");
			helper.assertTrue(SkillSystem.effectiveLevel(player) == 0 && data.darknessLevel() == 0, "Rank persisted");
			helper.assertTrue(before.equals(data.rankProgress(false)), "Testing changed saved rank path");
			helper.assertFalse(SkillSystem.canEnterDarkRealm(player), "Realm gate did not return");
			helper.assertFalse(data.getSlotIds().contains("powers:void_beam"), "Illegal slot persisted");
			FixtureCommands.execute("powers testing on", source);
			FixtureCommands.execute("powers testing reset", source);
			helper.assertTrue(TestingOverrides.state(player.getUUID()).equals(TestingOverrides.State.DEFAULT), "Reset failed");
		} catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
			throw new AssertionError(error);
		} finally {
			TestingOverrides.clear(player.getUUID());
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	@SuppressWarnings("removal")
	public void uncoveredInnatesEnterTheirRealAbilityPipelines(GameTestHelper helper) {
		ServerPlayer caster = helper.makeMockServerPlayerInLevel();
		BlockPos origin = helper.absolutePos(new BlockPos(2, 2, 2));
		caster.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
		caster.setYRot(0.0F);
		caster.setXRot(0.0F);
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(caster);
		data.setSkillLevel(caster, 10);

		for (String id : SAFE_ACTIONS) {
			caster.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
			caster.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
			caster.setYRot(0.0F);
			caster.setXRot(0.0F);
			Power power = PowerRegistry.get(id);
			helper.assertTrue(power != null, "Missing innate " + id);
			data.setSlots(caster, List.of("powers:" + id, "powers:flight", "powers:forcefield"));
			data.forceRestoreEnergy();
			if ("size_shift".equals(id)) {
				helper.assertTrue(power.ability().selectOption(caster, data, 0),
						"Size Shift test form was not selectable at rank 10");
			}
			LivingEntity target = "breezy_bash".equals(id)
					? helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 4, 5))
					: helper.spawn(PowersEntities.POWER_TEST_ACTOR, new BlockPos(2, 2, 7));
			target.setCustomName(net.minecraft.network.chat.Component.literal("Target_" + id));
			if ("breezy_bash".equals(id)) {
				target.setNoGravity(true);
			}
			int energyBefore = data.energy();
			int expectedCost = PowerEnergy.cost(caster, power.ability());
			int presencesBefore = MagicRuntime.global().activePresenceCount();
			try {
				AbilityActivationService.Result result = AbilityActivationService.activate(
						caster, power.ability(), power.id().toString());
				helper.assertTrue(result == AbilityActivationService.Result.ACTIVATED,
						"Authoritative activation pipeline rejected " + id);
				helper.assertTrue(data.energy() == energyBefore - expectedCost,
						"Authoritative energy payment differed for " + id);
				helper.assertTrue(MagicRuntime.global().activePresenceCount() > presencesBefore,
						"Successful cast did not commit magic presence for " + id);
				assertImmediateEffect(helper, id, caster, target, data);
				helper.assertTrue(data.realmMemories().contains("bellwake_star_" + id),
						"Committed power did not leave its Bellwake memory " + id);
				if (power.ability().isToggle()) {
					helper.assertTrue(data.isToggleActive(power.id().toString()),
							"Toggle ownership was not committed for " + id);
					helper.assertTrue(AbilityActivationService.activate(caster, power.ability(),
							power.id().toString()) == AbilityActivationService.Result.ACTIVATED,
							"Toggle cleanup was rejected for " + id);
					helper.assertFalse(data.isToggleActive(power.id().toString()),
							"Toggle ownership survived cleanup for " + id);
				} else if (power.ability().cooldownTicksFor(caster, data) > 0) {
					helper.assertTrue(ActivationCooldowns.remainingTicks(caster, power.ability()) > 0,
							"Successful cast did not start cooldown for " + id);
				}
			} finally {
				PowerAbilityRuntime.rollbackFailedActivation(caster, id);
				MagicRuntime.global().clearOwner(caster.getUUID());
				if (target.isAlive()) target.discard();
			}
		}
		helper.succeed();
	}

	private static void assertImmediateEffect(GameTestHelper helper, String id,
			ServerPlayer caster, LivingEntity target, PlayerPowers.PlayerPowersData data) {
		switch (id) {
			case "size_shift" -> helper.assertTrue(caster.getAttributeValue(
					net.minecraft.world.entity.ai.attributes.Attributes.SCALE) != 1.0,
					"Size Shift did not change the caster model scale");
			case "speed_burst" -> helper.assertTrue(caster.getDeltaMovement().lengthSqr() > 0.0,
					"Speed Burst did not launch the caster");
			case "telekinesis", "breezy_bash" -> helper.assertTrue(
					target.getDeltaMovement().lengthSqr() > 0.0,
					id + " did not move its live target");
			case "invisibility" -> helper.assertTrue(caster.hasEffect(
					net.minecraft.world.effect.MobEffects.INVISIBILITY),
					"Invisibility did not install its owned hidden effect");
			case "double_health" -> helper.assertTrue(caster.getMaxHealth() > 20.0F,
					"Double Health did not raise maximum health");
			default -> helper.assertTrue(data.energy() >= 0,
					"Ability left an invalid energy state: " + id);
		}
	}

	@GameTest(maxTicks = 120)
	@SuppressWarnings("removal")
	public void bellwakeAnswerIsPersonalAndPermanent(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		var other = helper.makeMockServerPlayerInLevel();
		var data = PlayerPowers.get(player);
		for (var realm : com.powers.realm.RealmKind.values()) {
			for (var site : com.powers.realm.RealmLayout.sites(realm)) data.discoverRealmMemory(site.id());
		}
		var middle = helper.getLevel().getServer().getLevel(net.minecraft.resources.ResourceKey.create(
				net.minecraft.core.registries.Registries.DIMENSION, com.powers.PowersMod.id("middleworld")));
		helper.assertTrue(middle != null, "Missing Middleworld");
		player.teleportTo(middle, 8.5, 170, 8.5, java.util.Set.of(), 0, 0, false);
		player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.Items.BELL.getDefaultInstance());
		data.setSlots(player, List.of("powers:double_health", "powers:flight", "powers:forcefield"));
		data.forceRestoreEnergy();
		for (String id : List.of("double_health", "flight")) {
			if (id.equals("flight")) player.addTag("darkness");
			var ability = PowerRegistry.get(id).ability();
			helper.assertTrue(AbilityActivationService.activate(player, ability, "powers:" + id)
					== AbilityActivationService.Result.ACTIVATED, "Could not activate " + id);
			helper.assertTrue(com.powers.realm.Bellwake.answer(data.realmMemories()).equals("double_health"),
					"The first answer was lost or overwritten");
		}
		com.powers.realm.Bellwake.homecoming(player);
		com.powers.realm.Bellwake.homecoming(player);
		com.powers.realm.Bellwake.homecoming(other);
		player.removeTag("darkness");
		helper.assertTrue(!data.realmMemories().contains("bellwake_echo_double_health"), "Clean cast copied");
		helper.assertTrue(data.realmMemories().contains("bellwake_echo_flight"), "Infection echo missing after cleansing");
		helper.assertTrue(data.realmMemories().stream().filter("bellwake_ferry"::equals).count() == 1,
				"Duplicate or missing finale");
		helper.assertTrue(PlayerPowers.get(other).realmMemories().isEmpty(), "Another player inherited the ending");
		helper.assertTrue(player.getOffhandItem().is(net.minecraft.world.item.Items.BELL), "Bell was consumed");
		helper.succeed();
	}

	@GameTest(maxTicks = 120)
	public void bellwakeRetiresOnlyLegacyProjections(GameTestHelper helper) {
		var level = helper.getLevel();
		for (String suffix : List.of("light_realm_", "dark_realm_", "middleworld_", "light_realm_quay", "dark_realm_quay", "other")) {
			var actor = net.minecraft.world.entity.EntityTypes.VILLAGER.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
			helper.assertTrue(actor != null, "Could not create migration fixture");
			actor.addTag("powers_middleworld_archivist_bellwake_" + suffix);
			var origin = helper.absolutePos(new BlockPos(2, 2, 2));
			actor.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
			level.addFreshEntity(actor);
			helper.assertTrue(actor.isRemoved() != suffix.equals("other"), "Unexpected migration for " + suffix);
			if (!actor.isRemoved()) actor.discard();
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	@SuppressWarnings("removal")
	public void bellwakeRuinsKeepTwoSeparatePasts(GameTestHelper helper) {
		var first = helper.makeMockServerPlayerInLevel();
		var second = helper.makeMockServerPlayerInLevel();
		var middle = helper.getLevel().getServer().getLevel(net.minecraft.resources.ResourceKey.create(
				net.minecraft.core.registries.Registries.DIMENSION, com.powers.PowersMod.id("middleworld")));
		helper.assertTrue(middle != null, "Missing Middleworld");
		for (var player : List.of(first, second)) {
			player.teleportTo(middle, 280.5, 65, -263.5, java.util.Set.of(), 0, 0, false);
			var data = PlayerPowers.get(player);
			var mara = com.powers.realm.BellwakeStory.FERRY;
			int choice = player == first ? 1 : 2;
			helper.assertTrue(com.powers.realm.BellwakeCampaign.choose(player,mara,choice)==0, "Skipped testimony");
			for (var kind : com.powers.realm.RealmKind.values()) {
				for (var site : com.powers.realm.RealmLayout.sites(kind)) data.discoverRealmMemory(site.id());
			}
			data.discoverRealmMemory("bellwake_light_realm_"+choice);
			data.discoverRealmMemory("bellwake_dark_realm_"+choice);
			data.discoverRealmMemory("bellwake_answer_flight");
			com.powers.realm.BellwakeCampaign.read(player);
			for (int i=0; i<3; i++) data.discoverRealmMemory("bellwake_middleworld_site"+i);
			player.teleportTo(middle, 280.5, 165, -263.5, java.util.Set.of(), 0, 0, false);
			helper.assertTrue(com.powers.realm.BellwakeCampaign.choose(player, mara, choice) == 0, "Choice accepted from the sky");
			player.teleportTo(middle, 280.5, 65, -263.5, java.util.Set.of(), 0, 0, false);
			helper.assertTrue(com.powers.realm.BellwakeCampaign.choose(player,mara,choice)==1, "Choice rejected");
			helper.assertTrue(com.powers.realm.BellwakeCampaign.choose(player,mara,3-choice)==0, "Choice replayed");
			com.powers.realm.BellwakeCampaign.covenant(player);
			helper.assertTrue(player.hasEffect(choice==1 ? net.minecraft.world.effect.MobEffects.SLOW_FALLING
					: net.minecraft.world.effect.MobEffects.RESISTANCE), "Wrong intervention from clock");
			helper.assertTrue(player.hasEffect(choice==1 ? net.minecraft.world.effect.MobEffects.NIGHT_VISION
					: net.minecraft.world.effect.MobEffects.SPEED), "Wrong intervention from ledger");
			com.powers.realm.Bellwake.homecoming(player);
			com.powers.realm.BellwakeCampaign.read(player);
			helper.assertTrue(data.realmMemories().contains("bellwake_reunion"), "Missing final scene");
		}
		helper.assertFalse(com.powers.realm.BellwakeStory.outcome(PlayerPowers.get(first).realmMemories()).equals(
				com.powers.realm.BellwakeStory.outcome(PlayerPowers.get(second).realmMemories())), "Shared personal ending");
		helper.succeed();
	}

	@GameTest(maxTicks = 150)
	public void brushingTheFerryFindsOnePrivateBook(GameTestHelper helper) {
		var player = RiteTestPilot.survival(helper);
		var middle = helper.getLevel().getServer().getLevel(net.minecraft.resources.ResourceKey.create(
				net.minecraft.core.registries.Registries.DIMENSION, com.powers.PowersMod.id("middleworld")));
		helper.assertTrue(middle != null, "Missing Middleworld");
		var brush = net.minecraft.world.item.Items.BRUSH;
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, brush.getDefaultInstance());
		int n = 0;
		for (var pos : List.of(new BlockPos(212, 64, -264), new BlockPos(348, 64, -264),
				new BlockPos(280, 64, -332), new BlockPos(280, 64, -332))) {
			helper.runAfterDelay(1 + 32 * n++, () -> {
				player.stopUsingItem();
				player.teleportTo(middle, pos.getX() + .5, 65, pos.getZ() + .5, java.util.Set.of(), 0, 90, false);
				helper.assertTrue(com.powers.realm.worldgen.BellwakeRoad.isPlate(
						com.powers.realm.worldgen.RealmAtlas.BETWEEN, middle.getBlockState(pos)), "Missing plate");
				player.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
				player.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
				// Embedded clients do not send movement packets to advance active item use.
				for (int tick = 0; tick < 18; tick++) player.doTick();
				helper.assertTrue(player.getTicksUsingItem() >= 16, "Brush use never advanced");
			});
		}
		helper.runAfterDelay(130, () -> {
			var log = PlayerPowers.get(player).realmMemories();
			helper.assertTrue(log.stream().filter(id -> id.startsWith("bellwake_middleworld_rubbing")).count() == 3,
					"Missing brush traces " + log);
			helper.assertTrue(player.getInventory().countItem(net.minecraft.world.item.Items.WRITTEN_BOOK) == 1,
					"Rebrushing must not duplicate the book");
			helper.succeed();
		});
	}
}
