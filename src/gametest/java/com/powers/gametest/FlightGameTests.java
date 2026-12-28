package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.FlightAbility;
import com.powers.power.rites.CombatRites;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Verify flight permission through the vanilla abilities packet and both artifact routes. */
public final class FlightGameTests {
	@GameTest
	public void darknessArtifactFlightSupportsCasterNearBosses(GameTestHelper helper) {
		verifyArtifactFlight(helper, ArtifactAlignment.DARKNESS, "lycanbane");
	}

	@GameTest
	public void lightArtifactFlightSupportsCasterNearBosses(GameTestHelper helper) {
		verifyArtifactFlight(helper, ArtifactAlignment.LIGHT, "heavenly_partisan");
	}

	@SuppressWarnings("removal")
	private static void verifyArtifactFlight(GameTestHelper helper, ArtifactAlignment alignment, String weapon) {
		survivalPilot(helper, player -> verifyArtifactFlight(helper, player, alignment, weapon));
		helper.succeed();
	}

	private static void verifyArtifactFlight(GameTestHelper helper,
			net.minecraft.server.level.ServerPlayer player, ArtifactAlignment alignment, String weapon) {
		var origin = helper.absolutePos(new net.minecraft.core.BlockPos(4, 3, 4));
		player.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
		var data = PlayerPowers.get(player);
		data.setSkillLevel(player, 1);
		data.setDarknessLevel(player, 1);
		if (alignment == ArtifactAlignment.DARKNESS) player.addTag(SkillSystem.DARKNESS_TAG);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, PowersWeapons.weapon(weapon).getDefaultInstance());
		data.forceRestoreEnergy();
		var bosses = java.util.List.of(
				helper.spawn(PowersEntities.DARK_HERALD, new net.minecraft.core.BlockPos(3, 3, 4)),
				helper.spawn(PowersEntities.LIGHT_HERALD, new net.minecraft.core.BlockPos(4, 3, 3)),
				helper.spawn(PowersEntities.FIRST_VESSEL, new net.minecraft.core.BlockPos(4, 3, 6)));
		var health = bosses.stream().map(boss -> boss.getHealth()).toList();
		boolean mayFly = player.getAbilities().mayfly;
		boolean flying = player.getAbilities().flying;
		String action = "innate/flight";
		String toggle = "artifact/" + alignment.serializedName() + "/" + action;
		helper.assertTrue(ArtifactWeaponManager.select(player, alignment, action, -1), "Artifact refused Flight selection");
		var result = ArtifactWeaponManager.activateSelected(player, alignment);
		helper.assertTrue(result == AbilityActivationService.Result.ACTIVATED && data.isToggleActive(toggle),
				"Artifact Flight activation failed " + result + " " + data.getActiveToggles());
		helper.assertTrue(data.flightSnapshot() == 1 && player.getAbilities().mayfly && !player.getAbilities().flying,
				"Artifact Flight did not grant vanilla flight, state " + data.flightSnapshot());
		helper.assertTrue(ArtifactWeaponManager.activateSelected(player, alignment) == AbilityActivationService.Result.ACTIVATED
				&& !data.isToggleActive(toggle) && data.flightSnapshot() == -1
				&& !player.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING),
				"Artifact Flight left a session or a modified descent");
		helper.assertTrue(player.getAbilities().mayfly == mayFly && player.getAbilities().flying == flying,
				"Artifact Flight changed vanilla flight flags");
		helper.assertTrue(bosses.stream().map(boss -> boss.getHealth()).toList().equals(health),
				"Artifact Flight changed boss health");
	}

	@GameTest(maxTicks = 20)
	@SuppressWarnings("removal")
	public void survivalFlightAcceptsVanillaInputAndRestoresPriorPermissions(
			GameTestHelper helper) {
		survivalPilot(helper, player -> verifyPermissions(helper, player));
		helper.succeed();
	}

	@GameTest(maxTicks = 30)
	public void stormheartAndFlightShareOneSurvivalGrant(GameTestHelper helper) {
		survivalPilot(helper, player -> {
			var data = PlayerPowers.get(player);
			data.setSlots(player, java.util.List.of("powers:flight", "powers:fireball", "powers:forcefield"));
			data.forceRestoreEnergy();
			var flight = new FlightAbility();
			var flags = player.getAbilities();
			String key = flight.id().toString();
			var success = AbilityActivationService.Result.ACTIVATED;
			try {
				helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success, "Flight failed");
				helper.assertTrue(CombatRites.cast(player, "stormheart", false), "Stormheart failed");
				helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success
						&& flags.mayfly && flags.flying, "Flight shutdown broke Stormheart hover");
				CombatRites.clear(player.getUUID());
				helper.assertTrue(!flags.mayfly && !flags.flying, "Stormheart left a flight grant behind");

				helper.assertTrue(CombatRites.cast(player, "stormheart", true), "Dark Stormheart failed");
				helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success, "Flight restart failed");
				CombatRites.clear(player.getUUID());
				helper.assertTrue(flags.mayfly && flags.flying, "Stormheart shutdown broke Flight hover");
				helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success
						&& !flags.mayfly && !flags.flying, "Flight left a Stormheart grant behind");
			} finally {
				CombatRites.clear(player.getUUID());
			}
		});
		helper.succeed();
	}

	@GameTest(padding = 26, maxTicks = 80)
	public void teleportCannotCarryDashDamage(GameTestHelper helper) {
		MovementInteractionChecks.teleport(helper);
	}

	@GameTest(padding = 48)
	public void overdriveAndDashRespectTeams(GameTestHelper helper) {
		MovementInteractionChecks.protectedContact(helper);
	}

	@GameTest(padding = 18, maxTicks = 40)
	public void overdriveBendsOnlyExposedIncomingShots(GameTestHelper helper) {
		MovementInteractionChecks.deflection(helper);
	}

	private static void survivalPilot(GameTestHelper helper, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> verify) {
		var level = helper.getLevel();
		var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "flight-pilot");
		var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
		var player = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
		var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
		var channel = new io.netty.channel.embedded.EmbeddedChannel(connection);
		var players = level.getServer().getPlayerList();
		players.placeNewPlayer(connection, player, cookie);
		try {
			player.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
			player.setGameMode(GameType.SURVIVAL);
			helper.assertTrue(player.gameMode() == GameType.SURVIVAL, "Pilot must be in Survival");
			verify.accept(player);
		} finally {
			players.remove(player);
			channel.finishAndReleaseAll();
		}
	}

	private static void requestFlight(net.minecraft.server.level.ServerPlayer player, boolean flying) {
		var input = new net.minecraft.world.entity.player.Abilities();
		input.flying = flying;
		player.connection.handlePlayerAbilities(new net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket(input));
	}

	private static void verifyPermissions(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player) {
		var data = PlayerPowers.get(player);
		var flight = new FlightAbility();
		var flags = player.getAbilities();
		float speed = flags.getFlyingSpeed();
		data.setSlots(player, java.util.List.of("powers:flight", "powers:fireball", "powers:forcefield"));
		data.forceRestoreEnergy();
		var success = AbilityActivationService.Result.ACTIVATED;
		String key = flight.id().toString();
		helper.assertTrue(!flags.mayfly && !flags.flying, "Survival fixture already had flight");
		helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success
				&& flags.mayfly && !flags.flying && data.flightSnapshot() == 1, "Missing Survival permission");
		requestFlight(player, true);
		helper.assertTrue(flags.flying && !flags.invulnerable && !flags.instabuild,
				"Vanilla double jump was ignored or creative powers leaked");
		player.setOnGround(false);
		Vec3 velocity = new Vec3(0.2, 0.6, -0.1);
		player.setDeltaMovement(velocity);
		flight.tickActive(player, data);
		helper.assertTrue(player.getDeltaMovement().equals(velocity) && speed == flags.getFlyingSpeed()
				&& player.gameMode() == GameType.SURVIVAL, "Flight rewrote vanilla movement or mode");
		requestFlight(player, false);
		helper.assertTrue(!flags.flying && flags.mayfly, "Landing revoked the whole power");
		requestFlight(player, true);
		helper.assertTrue(AbilityActivationService.activate(player, flight, key) == success
				&& !flags.mayfly && !flags.flying && data.flightSnapshot() == -1, "Disable left permission active");
		requestFlight(player, true);
		helper.assertTrue(!flags.flying, "A stale input restored flight");

		flags.mayfly = true;
		flags.flying = true;
		flight.activateToggleOn(player, data);
		flight.activateToggleOff(player, data);
		helper.assertTrue(flags.mayfly && flags.flying, "Flight revoked another grant");
		flags.mayfly = false;
		flags.flying = false;
		flight.activateToggleOn(player, data);
		player.setGameMode(GameType.CREATIVE);
		requestFlight(player, true);
		flight.activateToggleOff(player, data);
		helper.assertTrue(flags.mayfly && flags.flying && data.flightSnapshot() == -1,
				"Disabling a Survival grant in Creative removed Creative flight");
		flight.activateToggleOn(player, data);
		flight.activateToggleOff(player, data);
		helper.assertTrue(flags.mayfly && flags.flying && flags.getFlyingSpeed() == speed,
				"Creative toggle changed flight or speed");
		player.setGameMode(GameType.SURVIVAL);
		flight.activateToggleOn(player, data);
		requestFlight(player, true);
		FlightAbility.restore(player);
		helper.assertTrue(!flags.flying && !flags.mayfly && data.flightSnapshot() == -1,
				"Session recovery failed to withdraw a saved Survival grant");
	}
}
