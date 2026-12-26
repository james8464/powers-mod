package com.powers.client;

import com.powers.network.SuperSpeedComfortPackets;
import com.powers.player.FlightPoseSync;
import com.powers.client.animation.FlightPose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Real-client proof for the injected owner-local reduced-motion FOV boundary. */
public final class SuperSpeedComfortClientGameTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		context.restoreDefaultGameOptions();
		try (var singleplayer = context.worldBuilder().create()) {
			context.waitFor(client -> client.player != null && client.level != null);
			context.runOnClient(client -> {
				client.options.fov().set(70);
				client.options.fovEffectScale().set(1.0);
				client.options.screenEffectScale().set(1.0);
				client.player.setSprinting(true);
				ClientSuperSpeedComfort.handle(new SuperSpeedComfortPackets.Payload(true, 200));
			});
			context.waitFor(client -> client.gameRenderer.mainCamera().getFov() > 70.5F);
			context.runOnClient(client -> {
				client.options.screenEffectScale().set(0.0);
				ClientSuperSpeedComfort.handle(new SuperSpeedComfortPackets.Payload(true, 200));
			});
			context.waitFor(client -> Math.abs(client.gameRenderer.mainCamera().getFov() - 70.0F) < 0.25F);
			context.runOnClient(client -> {
				ClientSuperSpeedComfort.clear();
				client.player.setSprinting(false);
				client.options.screenEffectScale().set(1.0);
			});
			singleplayer.getServer().runOnServer(server ->
					FlightPoseSync.update(server.getPlayerList().getPlayers().getFirst(), 8));
			context.waitFor(client -> FlightPoseSync.band(client.player) == 8);
			context.runOnClient(client -> {
				var player = client.player;
				boolean grounded = player.onGround();
				try {
					player.setOnGround(false);
					var renderer = client.getEntityRenderDispatcher().getRenderer(player);
					var state = (AvatarRenderState) renderer.createRenderState(player, 1.0F);
					var apparition = new ShadowRemotePlayer(client.level, player.getUUID());
					// A renderer-only specimen never enters ClientLevel. Supply its ID just as PrivateCompanionClient does.
					apparition.setId(-1_930_062_000);
					var privateRenderer = client.getEntityRenderDispatcher().getRenderer(apparition);
					var shadow = (AvatarRenderState) privateRenderer.createRenderState(apparition, 1.0F);
					if (!ShadowInfectionLayer.infected(shadow) || ShadowInfectionLayer.infected(state)
							|| !shadow.skin.body().equals(state.skin.body()) || shadow.skin.model() != state.skin.model()
							|| !shadow.showHat || !shadow.showJacket || shadow.showCape) {
						throw new AssertionError("Only the private copy should wear the infection over the owner's skin");
					}
					if (!state.isFallFlying || state.getDataOrDefault(FlightPose.EXTENSION, 0.0F) < 0.99F
							|| player.isFallFlying()) throw new AssertionError("Cruise pose must be cosmetic");
					client.options.screenEffectScale().set(0.0);
					var reduced = (AvatarRenderState) renderer.createRenderState(player, 1.0F);
					if (reduced.fallFlyingScale() > 0.46F) throw new AssertionError("Unbounded cruise lean");
				} finally {
					player.setOnGround(grounded);
					client.options.screenEffectScale().set(1.0);
				}
			});
			singleplayer.getServer().runOnServer(server ->
					FlightPoseSync.update(server.getPlayerList().getPlayers().getFirst(), 0));
			context.waitFor(client -> FlightPoseSync.band(client.player) == 0);
		}
	}
}
