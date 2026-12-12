package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.FlightPoseSync;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.FlightAbility;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Live server proof for PWR-006 survival propulsion and bounded stale-input braking. */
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
		var player = helper.makeMockServerPlayerInLevel();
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
		helper.assertTrue(ArtifactWeaponManager.activateSelected(player, alignment) == AbilityActivationService.Result.ACTIVATED
				&& data.isToggleActive(toggle) && data.flightSnapshot() == 0, "Artifact Flight did not start");
		helper.assertTrue(ArtifactWeaponManager.activateSelected(player, alignment) == AbilityActivationService.Result.ACTIVATED
				&& !data.isToggleActive(toggle) && data.flightSnapshot() == -1
				&& player.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING),
				"Artifact Flight did not clear its state and grant a safe descent");
		helper.assertTrue(player.getAbilities().mayfly == mayFly && player.getAbilities().flying == flying,
				"Artifact Flight changed vanilla flight flags");
		helper.assertTrue(bosses.stream().map(boss -> boss.getHealth()).toList().equals(health),
				"Artifact Flight changed boss health");
		helper.succeed();
	}

	@GameTest(maxTicks = 20)
	@SuppressWarnings("removal")
	public void pwr006MomentumFlightRemainsServerOwnedAndBoundsClientIntent(
			GameTestHelper helper) {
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
			verifyPropulsion(helper, player);
		} finally {
			players.remove(player);
			channel.finishAndReleaseAll();
		}
		helper.succeed();
	}

	private static void verifyPropulsion(GameTestHelper helper, net.minecraft.server.level.ServerPlayer player) {
		GameType beforeMode = player.gameMode();
		var data = PlayerPowers.get(player);
		var flight = new FlightAbility();
		helper.assertTrue(flight.activateToggleOn(player, data), "Flight did not activate");
		player.setYRot(-90);
		player.setOnGround(false);
		Vec3 before = new Vec3(3.5, 0.6, 0.0);
		player.setDeltaMovement(before);

		flight.tickActive(player, data);
		Vec3 after = player.getDeltaMovement();
		// With no movement packet, braking is 0.38 horizontally and 0.30 vertically.
		helper.assertTrue(after.distanceTo(new Vec3(3.12, 0.30, 0.0)) < 0.0001,
				"Unexpected neutral-input braking velocity: " + after);
		helper.assertTrue(Double.isFinite(after.x) && Double.isFinite(after.y)
				&& Double.isFinite(after.z), "Flight produced invalid server velocity");
		helper.assertTrue(player.gameMode() == beforeMode,
				"Flight propulsion changed the player's game mode");
		helper.assertTrue(FlightPoseSync.band(player) > 0, "Airborne propulsion did not publish its pose");
		flight.activateToggleOff(player, data);
		helper.assertTrue(FlightPoseSync.band(player) == 0, "Flight pose survived deactivation");
		helper.assertTrue(data.flightSnapshot() == -1, "Flight cleanup left session state behind");
	}
}
