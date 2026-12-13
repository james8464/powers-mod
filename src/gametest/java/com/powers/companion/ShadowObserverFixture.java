package com.powers.companion;

import com.powers.player.PlayerPowers;
import com.powers.power.abilities.AstralProjectionAbility;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.UUID;

/** Exercises private observer warnings using a second Survival connection on the test server. */
public final class ShadowObserverFixture {
	private ShadowObserverFixture() {}

	/** Exercise exactly one scheduled update even when earlier tests have allocated sessions. */
	public static void tickWindow(ServerPlayer owner, int firstTick) {
		for (int offset = 0; offset < CompanionSyncRules.UPDATE_INTERVAL_TICKS; offset++) {
			PrivateCompanionManager.tickPlayer(owner, firstTick + offset);
		}
	}

	public static void verify(GameTestHelper helper, ServerPlayer owner, ShadowCompanionEntity shadow) {
		var level = helper.getLevel();
		var server = level.getServer();
		var profile = new GameProfile(UUID.randomUUID(), "observer");
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var watcher = new ServerPlayer(server, level, profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		var players = server.getPlayerList();
		BlockPos wall = BlockPos.containing(owner.getEyePosition().add(0, 0, 1));
		var prior = level.getBlockState(wall);
		players.placeNewPlayer(connection, watcher, cookie);
		try {
			watcher.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			watcher.setGameMode(GameType.SURVIVAL);
			watcher.setPos(owner.position().add(0, 0, 2));
			watcher.setXRot(0);
			watcher.setYRot(0);
			watcher.setInvisible(true);
			var before = ShadowCalloutRuntime.diagnostics();
			ShadowCalloutRuntime.observe(owner, shadow, 16, true);
			watcher.setYRot(180);
			level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3);
			ShadowCalloutRuntime.observe(owner, shadow, 21, true);
			helper.assertTrue(ShadowCalloutRuntime.diagnostics().equals(before),
					"Looking away or an opaque wall should prevent watcher warnings");
			level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
			ShadowCalloutRuntime.observe(owner, shadow, 26, true);
			ShadowCalloutRuntime.observe(owner, shadow, 31, true);
			var unseen = ShadowCalloutRuntime.diagnostics();
			helper.assertTrue(unseen.privateCallouts() == before.privateCallouts() + 1
					&& unseen.globalCallouts() == before.globalCallouts() && watcher.isInvisible(),
					"Direct observation should warn privately once without breaking invisibility");
			watcher.setInvisible(false);
			watcher.setGameMode(GameType.SPECTATOR);
			ShadowCalloutRuntime.observe(owner, shadow, 131, true);
			helper.assertTrue(ShadowCalloutRuntime.diagnostics().equals(unseen),
					"An ordinary spectator must not trigger a projection warning");
			watcher.setGameMode(GameType.SURVIVAL);
			helper.assertTrue(new AstralProjectionAbility().activate(watcher, PlayerPowers.get(watcher)),
					"Observer did not enter Astral Projection");
			watcher.setPos(owner.position().add(0, 0, 2));
			watcher.setXRot(0);
			watcher.setYRot(180);
			ShadowCalloutRuntime.observe(owner, shadow, 136, true);
			var astral = ShadowCalloutRuntime.diagnostics();
			helper.assertTrue(astral.privateCallouts() == unseen.privateCallouts() + 1
					&& astral.globalCallouts() == unseen.globalCallouts(),
					"A projecting watcher should warn only the host");
		} finally {
			level.setBlock(wall, prior, 3);
			AstralProjectionAbility.clear(server, watcher.getUUID());
			players.remove(watcher);
			channel.finishAndReleaseAll();
		}
	}
}
