package com.powers.client.acceptance;

import com.powers.PowersMod;
import com.powers.client.screen.CelestialLocatorScreen;
import com.powers.client.VesselControlClient;
import com.powers.network.PowersPackets;
import com.powers.client.screen.RainbowConvergenceScreen;
import com.powers.client.screen.GrimoireIndexScreen;
import com.powers.network.ShadowSwordPackets;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Connects and captures one explicitly configured development acceptance client. */
public final class AcceptanceClientAgent {
	private static final int CONNECT_DELAY_TICKS = 40;
	private static final int CAPTURE_DELAY_TICKS = 120;
	private static final AcceptanceClientConfig CONFIG = AcceptanceClientConfig.resolve(
			FabricLoader.getInstance().isDevelopmentEnvironment(), System::getProperty);
	private static int disconnectedTicks;
	private static int connectedTicks;
	private static boolean connecting;
	private static boolean captured;
	private static boolean scriptLoaded;
	private static int nextStep;
	private static int inspectLookAt;
	private static LivingEntity arenaEntrant;
	private static List<AcceptanceClientScript.Step> script = List.of();

	private AcceptanceClientAgent() {
	}

	public static void tick(Minecraft client) {
		if (!CONFIG.enabled()) return;
		if (client.player == null || client.getConnection() == null) {
			connectedTicks = 0;
			if (!connecting && ++disconnectedTicks >= CONNECT_DELAY_TICKS) connect(client);
			return;
		}
		// Slow parallel launches can finish title initialization after the connection.
		if (client.gui.screen() instanceof TitleScreen) client.gui.setScreen(null);
		disconnectedTicks = 0;
		connecting = false;
		if (connectedTicks == 0 && waitingForArena(client)) return;
		if (++connectedTicks == 20) {
			PowersMod.LOGGER.info("QA client role={} connected as {} to {}", CONFIG.role(),
					client.player.getName().getString(), CONFIG.server());
		}
		if (inspectLookAt != 0 && connectedTicks >= inspectLookAt) {
			inspectLookAt = 0;
			var view = client.gameRenderer.mainCamera();
			if (client.getCameraEntity() != null && client.getCameraEntity() != client.player) {
				PowersMod.LOGGER.info("QA remote camera yaw={} pitch={} owner yaw={} pitch={}",
						view.yRot(), view.xRot(), client.player.getYRot(), client.player.getXRot());
			}
		}
		loadScript();
		while (nextStep < script.size() && script.get(nextStep).tick() <= connectedTicks) {
			runStep(client, script.get(nextStep++));
		}
		if (!captured && connectedTicks >= CAPTURE_DELAY_TICKS) {
			captured = true;
			Screenshot.grab(client, false);
			PowersMod.LOGGER.info("QA client role={} captured its connected-world evidence",
					CONFIG.role());
		}
	}

	/** Only the four-client replay gates its clock on the last loaded arena view. */
	private static boolean waitingForArena(Minecraft client) {
		String start = System.getProperty("powers.qa.arenaStart");
		if (start == null) return false;
		var player = client.player;
		if (client.gui.screen() != null || player.distanceToSqr(1000.5, 100, 1000.5) > 16 * 16
				|| player.getHealth() < Integer.getInteger("powers.qa.arenaHealth", 20)) return true;
		if (arenaEntrant == null) {
			arenaEntrant = player;
			PowersMod.LOGGER.info("QA client role={} ready in arena with {} HP", CONFIG.role(), player.getHealth());
		}
		return !Files.isRegularFile(Path.of(start));
	}

	private static void loadScript() {
		if (scriptLoaded) return;
		scriptLoaded = true;
		if (CONFIG.script().isEmpty()) return;
		try {
			script = AcceptanceClientScript.parse(Files.readAllLines(Path.of(CONFIG.script())));
			PowersMod.LOGGER.info("QA client role={} loaded {} scripted steps", CONFIG.role(),
					script.size());
		} catch (IOException | IllegalArgumentException exception) {
			PowersMod.LOGGER.error("QA client role={} rejected acceptance script {}",
					CONFIG.role(), CONFIG.script(), exception);
		}
	}

	private static void runStep(Minecraft client, AcceptanceClientScript.Step step) {
		var connection = client.getConnection();
		if (connection == null) return;
		switch (step.operation()) {
			case COMMAND -> connection.sendCommand(step.argument());
			case CHAT -> connection.sendChat(step.argument());
			case ACTIVATE -> ClientPlayNetworking.send(new PowersPackets.ActivateAbilityPayload(
					Integer.parseInt(step.argument())));
			case SELECT -> {
				String[] values = step.argument().split(" ");
				ClientPlayNetworking.send(new PowersPackets.SelectAbilityOptionPayload(
						Integer.parseInt(values[0]), Integer.parseInt(values[1])));
			}
			case USE -> {
				if (!VesselControlClient.requestRelease()
						&& client.gameMode != null && client.player != null) {
					client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
				}
			}
			case TOSS -> {
				if (client.gameMode!=null && client.player!=null && !client.player.isSpectator() && client.gui.screen()==null)
					client.gameMode.dropItem(client.player,false);
			}
			case ATTACK -> attackNamed(client, step.argument());
			case GRIMOIRE -> {
				String[] values = step.argument().split(" ");
				if (!(client.gui.screen() instanceof GrimoireIndexScreen index)
						|| !index.selectAcceptanceEntry(values[0], Integer.parseInt(values[1]))) {
					throw new IllegalStateException("Missing grimoire entry: " + step.argument());
				}
			}
			case CRYSTAL -> {
				if (!(client.gui.screen() instanceof RainbowConvergenceScreen rainbow)
						|| !rainbow.selectAcceptanceMode(Integer.parseInt(step.argument()))) {
					throw new IllegalStateException("Missing crystal mode: " + step.argument());
				}
			}
			case BIND -> {
				String[] values = step.argument().split(" ");
				ClientPlayNetworking.send(new ShadowSwordPackets.BindFavouritePayload(
						com.powers.client.ClientActionRegistry.revision(), values[0], 0, values[1]));
			}
			case ARTIFACT -> {
				String[] values = step.argument().split(" ");
				if (!(client.gui.screen() instanceof com.powers.client.screen.ShadowSwordScreen wheel)
						|| !wheel.hasAcceptanceBinding(values[0], values[1])) {
					throw new IllegalStateException("Missing wheel binding: " + step.argument());
				}
				wheel.onClose();
				ClientPlayNetworking.send(new ShadowSwordPackets.CommitPayload(
						com.powers.client.ClientActionRegistry.revision(),
						values[0], values[1], Integer.parseInt(values[2])));
			}
			case ARTIFACT_TELEPORT -> {
				String[] values = step.argument().split(" ");
				Identifier dimension = Identifier.parse(values[4]);
				ClientPlayNetworking.send(new ShadowSwordPackets.TeleportPayload(
						com.powers.client.ClientActionRegistry.revision(), values[0],
						com.powers.client.ClientActionRegistry.artifactActionKey(
								com.powers.item.artifact.ArtifactAlignment.fromSerialized(values[0])),
						Double.parseDouble(values[1]), Double.parseDouble(values[2]),
						Double.parseDouble(values[3]),
						ResourceKey.create(Registries.DIMENSION, dimension),
						values[5].equals("self") ? "" : values[5]));
			}
			case TELEPORT -> {
				String[] values = step.argument().split(" ");
				Identifier dimension = Identifier.parse(values[4]);
				ClientPlayNetworking.send(new PowersPackets.TeleportRequestPayload(
						Integer.parseInt(values[0]), Double.parseDouble(values[1]),
						Double.parseDouble(values[2]), Double.parseDouble(values[3]),
						ResourceKey.create(Registries.DIMENSION, dimension), "", false));
			}
			case RESPAWN -> connection.send(new ServerboundClientCommandPacket(
					ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
			case CLOSE -> {
				if (client.gui.screen() != null) client.gui.screen().onClose();
			}
			case LOCATOR -> {
				if (!(client.gui.screen() instanceof CelestialLocatorScreen locator)
						|| !locator.submitAcceptanceTarget(step.argument())) {
					PowersMod.LOGGER.error("QA client role={} could not submit locator input [{}]",
							CONFIG.role(), step.argument());
				}
			}
			case KEY -> setAcceptanceKey(client, step.argument());
			case LOOK -> setLook(client, step.argument());
			case SCREENSHOT -> {
				Integer arenaFloor = Integer.getInteger("powers.qa.arenaFloor");
				if (arenaFloor != null && client.player.getY() < arenaFloor) {
					throw new AssertionError("Below arena at " + step.argument() + " y=" + client.player.getY());
				}
				if ((arenaFloor != null || Boolean.getBoolean("powers.qa.worldOnly"))
						&& client.gui.screen() != null) {
					throw new AssertionError("Obstructed world capture " + step.argument()
							+ " by " + client.gui.screen().getClass().getName());
				}
				verifyScreenshotState(client, step.argument());
				// Acceptance captures are evidence, not a transcript of earlier system
				// notifications. Clear queued/visible UI noise immediately before pixels
				// are sampled; Screenshot may report its own filename after the capture.
				client.gui.hud.getChat().clearMessages(false);
				client.gui.toastManager().clear();
				Screenshot.grab(client, false);
			}
			case CLEAN -> {
				client.gui.hud.getChat().clearMessages(false);
				client.gui.toastManager().clear();
			}
			case SETTING -> applyReducedMotionSetting(client);
			case AUDIO_EMIT -> LayeredAudioAcceptance.emit(client, step.argument());
			case AUDIO_COMFORT -> LayeredAudioAcceptance.comfort(step.argument());
			case AUDIO_ASSERT -> LayeredAudioAcceptance.assertLast(step.argument());
			case AUDIO_RELOAD -> client.reloadResourcePacks();
		}
		PowersMod.LOGGER.info("QA client role={} executed {} [{}] at connected tick {}",
				CONFIG.role(), step.operation(), step.argument(), connectedTicks);
	}

	private static void verifyScreenshotState(Minecraft client, String label) {
		if (arenaEntrant != null && label.endsWith("-beam-collision")) {
			// Only the duelists must survive the exchange. Ally can legitimately respawn.
			if (Integer.getInteger("powers.qa.arenaHealth", 20) > 20
					&& (client.player != arenaEntrant || !arenaEntrant.isAlive())) {
				throw new AssertionError("Arena entrant died before " + label);
			}
			arenaEntrant = null;
		}
		if (label.equals("locator_entity_two_clients")) {
			if (!(client.gui.screen() instanceof CelestialLocatorScreen locator)
					|| !locator.acceptanceVisiblePlayers().contains("VfxObserver")) {
				throw new AssertionError("Two-client locator proof lacks VfxObserver");
			}
			PowersMod.LOGGER.info("QA VFX proof locator visiblePlayers={}",
					locator.acceptanceVisiblePlayers());
		}
		if (label.equals("darkness_advancement_root")) {
			if (!(client.gui.screen() instanceof net.minecraft.client.gui.screens.advancements.AdvancementsScreen)
					|| client.player == null
					|| client.player.connection.getAdvancements().get(PowersMod.id("darkness_root")) == null
					|| client.player.connection.getAdvancements().get(PowersMod.id("skill_root")) != null) {
				throw new AssertionError("Darkness advancement proof is not the sole loaded POWERS root");
			}
			PowersMod.LOGGER.info("QA VFX proof selectedRoot=powers:darkness_root opposingRootLoaded=false");
		}
	}

	private static void applyReducedMotionSetting(Minecraft client) {
		client.options.particles().set(net.minecraft.server.level.ParticleStatus.MINIMAL);
		client.options.screenEffectScale().set(0.0);
		client.options.save();
		var particles = client.options.particles().get();
		double scale = client.options.screenEffectScale().get();
		if (particles != net.minecraft.server.level.ParticleStatus.MINIMAL || scale != 0.0) {
			throw new IllegalStateException("Reduced-motion options did not resolve exactly");
		}
		PowersMod.LOGGER.info(
				"QA client role={} resolved reduced-motion settings particles={} screenEffectScale={}",
				CONFIG.role(), particles, scale);
	}

	private static void setLook(Minecraft client, String argument) {
		if (client.player == null) return;
		String[] values = argument.split(" ");
		float yaw = Float.parseFloat(values[0]);
		float pitch = Float.parseFloat(values[1]);
		inspectLookAt = connectedTicks + 5;
		client.player.setYRot(yaw);
		client.player.setXRot(pitch);
		client.player.setYHeadRot(yaw);
		client.player.setYBodyRot(yaw);
		client.player.yRotO = yaw;
		client.player.xRotO = pitch;
	}

	private static void setAcceptanceKey(Minecraft client, String argument) {
		String[] values = argument.split(" ");
		if (values[0].equals("confirm_rite")) {
			if (values[1].equals("off")) return;
			if (!(client.gui.screen() instanceof com.powers.client.screen.AstrolabeScreen screen)
					|| !screen.keyPressed(new net.minecraft.client.input.KeyEvent(
							com.mojang.blaze3d.platform.InputConstants.KEY_RETURN, 0, 0, false))) {
				throw new AssertionError("Astrolabe did not accept a selection");
			}
			return;
		}
		var key = switch (values[0]) {
			case "forward" -> client.options.keyUp;
			case "back" -> client.options.keyDown;
			case "left" -> client.options.keyLeft;
			case "right" -> client.options.keyRight;
			case "jump" -> client.options.keyJump;
			case "sneak" -> client.options.keyShift;
			case "sprint" -> client.options.keySprint;
			case "attack" -> client.options.keyAttack;
			case "use" -> client.options.keyUse;
			case "slot1" -> com.powers.client.PowersClient.slotKey1;
			case "slot2" -> com.powers.client.PowersClient.slotKey2;
			case "slot3" -> com.powers.client.PowersClient.slotKey3;
			case "hotbar1", "hotbar2", "hotbar3", "hotbar4", "hotbar5", "hotbar6",
					"hotbar7", "hotbar8", "hotbar9" -> client.options.keyHotbarSlots[values[0].charAt(6) - '1'];
			case "advancements" -> client.options.keyAdvancements;
			case "astrolabe" -> com.powers.client.PowersClient.astrolabeKey;
			case "rite" -> com.powers.client.PowersClient.riteKey;
			case "rank_maze" -> com.powers.client.PowersClient.rankMazeKey;
			default -> throw new IllegalArgumentException("Unsupported acceptance key");
		};
		AcceptanceKeyInput.apply(key, values[0], values[1].equals("on"));
	}

	private static void attackNamed(Minecraft client, String name) {
		if (client.level == null || client.player == null || client.gameMode == null) return;
		LivingEntity target = null;
		for (var entity : client.level.entitiesForRendering()) {
			if (entity instanceof LivingEntity living
					&& living.getName().getString().equalsIgnoreCase(name)) {
				target = living;
				break;
			}
		}
		if (target != null) {
			client.gameMode.attack(client.player, target);
			client.player.swing(InteractionHand.MAIN_HAND, client.player.getMainHandItem().getAttackAnimation(), false);
		}
	}

	private static void connect(Minecraft client) {
		connecting = true;
		ServerData data = new ServerData("POWERS QA", CONFIG.server(), ServerData.Type.OTHER);
		ConnectScreen.startConnecting(client.gui.screen() == null ? new TitleScreen(false)
				: client.gui.screen(), client, ServerAddress.parseString(CONFIG.server()), data,
				false, null);
	}
}
