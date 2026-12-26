package com.powers.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import java.util.UUID;

/** GameTest's creative mock cannot exercise lethal damage or real flight grants. */
public final class RiteTestPilot {
	private RiteTestPilot() {}

	public static ServerPlayer survival(GameTestHelper helper) {
		var level = helper.getLevel();
		var profile = new GameProfile(UUID.randomUUID(), "pilot-" + UUID.randomUUID().toString().substring(0, 8));
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var player = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		var players = level.getServer().getPlayerList();
		players.placeNewPlayer(connection, player, cookie);
		helper.runBeforeTestEnd(() -> {
			players.remove(player);
			channel.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		helper.assertTrue(player.gameMode() == GameType.SURVIVAL, "Pilot must be in Survival");
		return player;
	}
}
