package com.powers.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.powers.PowersMod;
import com.powers.power.rites.Rite;
import com.powers.client.screen.CelestialLocatorScreen;
import com.powers.client.screen.PowerSelectionScreen;
import com.powers.client.screen.TeleportInputScreen;
import com.powers.client.screen.RankMazeScreen;
import com.powers.client.screen.ShadowSwordScreen;
import com.powers.client.screen.ArtifactCatalogueScreen;
import com.powers.client.screen.ArtifactMenuState;
import com.powers.client.screen.GrimoireIndexScreen;
import com.powers.client.screen.ReservoirTransferScreen;
import com.powers.client.screen.RainbowConvergenceScreen;
import com.powers.client.fx.ClientMagicFx;
import com.powers.client.fx.ClientShapeFx;
import com.powers.client.fx.ClientBeamFx;
import com.powers.client.fx.ClientCelestialRuinFx;
import com.powers.client.audio.ClientLayeredAudioMixer;
import com.powers.client.fx.ClientVisualScarManager;
import com.powers.client.fx.ClientVisualScarRenderer;
import com.powers.client.fx.ClientRankTenSilhouetteManager;
import com.powers.client.fx.ClientRankTenSilhouetteRenderer;
import com.powers.client.animation.ClientCastingPoseManager;
import com.powers.client.acceptance.AcceptanceClientAgent;
import com.powers.client.body.ClientBodySnapshots;
import com.powers.client.fx.particle.ArcaneParticle;
import com.powers.PowersParticles;
import com.powers.PowersEntities;
import com.powers.PowersMenus;
import com.powers.client.screen.ArcaneCrucibleScreen;
import com.powers.network.PowerStatePayload;
import com.powers.network.SuperSpeedComfortPackets;
import com.powers.network.PowersPackets;
import com.powers.network.MagicFxPackets;
import com.powers.network.RankTenSilhouettePackets;
import com.powers.network.CastingPosePackets;
import com.powers.network.CelestialRuinPackets;
import com.powers.network.LayeredAudioPackets;
import com.powers.network.ShadowSwordPackets;
import com.powers.network.BodyProxyPackets;
import com.powers.network.CompanionPackets;
import com.powers.network.VesselControlPackets;
import com.powers.network.GrimoirePackets;
import com.powers.network.RelicPackets;
import com.powers.network.CrystalSelectorPackets;
import com.powers.network.ActionSubmissionService;
import com.powers.power.Ability;
import com.powers.power.Power;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

/** client entry point: registers the v/x/c slot keys, wires up the huds and the teleport screen */
public class PowersClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(PowersMod.id("powers"));

	public static KeyMapping slotKey1;
	public static KeyMapping slotKey2;
	public static KeyMapping slotKey3;
	public static KeyMapping rankMazeKey;
	public static KeyMapping companionKey;
	public static KeyMapping astrolabeKey;
	public static KeyMapping riteKey;
	public static final java.util.EnumMap<Rite, KeyMapping> directRites = new java.util.EnumMap<>(Rite.class);
	public static KeyMapping releaseCastToggleKey;

	@Override
	@SuppressWarnings("deprecation")
	public void onInitializeClient() {
		ClientProtocolHandshake.initialize();
		ClientHudPreferences.initialize();
		ClientInteractionPreferences.initialize();
		ClientLayeredAudioMixer.initialize();
		Registry.register(BuiltInClientRegistries.MENU_SCREEN,
				BuiltInRegistries.MENU.getKey(PowersMenus.ARCANE_CRUCIBLE),
				(MenuScreens.ScreenConstructor<com.powers.forge.ArcaneCrucibleMenu, ArcaneCrucibleScreen>) ArcaneCrucibleScreen::new);
		CrucibleWeaponTooltip.register();
		RelicTooltip.register();
		slotKey1 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.slot1", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY));
		slotKey2 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.slot2", InputConstants.Type.KEYBOARD, InputConstants.KEY_X, CATEGORY));
		slotKey3 = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.slot3", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, CATEGORY));
		rankMazeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.rank_maze", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, CATEGORY));
		astrolabeKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.astrolabe", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, CATEGORY));
		for (Rite rite : Rite.DIAL) {
			directRites.put(rite, KeyMappingHelper.registerKeyMapping(new KeyMapping(
					"key.powers.rite." + rite.key, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY)));
		}
		riteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.rite", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, CATEGORY));
		companionKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.companion", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORY));
		releaseCastToggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.powers.release_cast_toggle", InputConstants.Type.KEYBOARD,
				InputConstants.UNKNOWN.getValue(), CATEGORY));
		ClientPlayNetworking.registerGlobalReceiver(PowerStatePayload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientPowerState.update(payload)));
		ClientPlayNetworking.registerGlobalReceiver(com.powers.power.rites.RitePulse.TYPE,
				(payload, context) -> context.client().execute(() ->
						com.powers.client.screen.AstrolabeScreen.receive(payload)));
		ClientPlayNetworking.registerGlobalReceiver(SuperSpeedComfortPackets.Payload.TYPE,
				(payload, context) -> context.client().execute(() ->
						ClientSuperSpeedComfort.handle(payload)));
		ClientPlayNetworking.registerGlobalReceiver(MagicFxPackets.ScarFxPayload.TYPE,
				(payload, context) -> {
					var captured = ClientVisualScarManager.captureHandlerStamp(context.client());
					context.client().execute(() -> ClientVisualScarManager.handle(payload, captured));
				});
		ClientPlayNetworking.registerGlobalReceiver(RankTenSilhouettePackets.Payload.TYPE,
				(payload, context) -> {
					var captured = ClientRankTenSilhouetteManager.captureHandlerStamp(context.client());
					context.client().execute(() ->
							ClientRankTenSilhouetteManager.handle(payload, captured));
				});
		ClientPlayNetworking.registerGlobalReceiver(CastingPosePackets.Payload.TYPE,
				(payload, context) -> {
					var captured = ClientCastingPoseManager.captureHandlerStamp(context.client());
					context.client().execute(() ->
							ClientCastingPoseManager.handle(payload, captured));
				});
		ClientPlayNetworking.registerGlobalReceiver(MagicFxPackets.MagicFxPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					ClientSemanticFxMetrics.recordIndividual(payload.eventId());
					ClientMagicFx.handle(payload);
				}));
		ClientPlayNetworking.registerGlobalReceiver(MagicFxPackets.BeamFxPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					ClientSemanticFxMetrics.recordIndividual(payload.eventId());
					ClientBeamFx.handle(payload);
				}));
		ClientPlayNetworking.registerGlobalReceiver(MagicFxPackets.ShapeFxPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					ClientSemanticFxMetrics.recordIndividual(payload.eventId());
					ClientShapeFx.handle(payload);
				}));
		ClientPlayNetworking.registerGlobalReceiver(MagicFxPackets.SemanticFxBatchPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					ClientSemanticFxMetrics.recordBatch(payload.entries());
					for (MagicFxPackets.BatchEntry entry : payload.entries()) {
						if (entry.magic() != null) ClientMagicFx.handle(entry.magic());
						else if (entry.beam() != null) ClientBeamFx.handle(entry.beam());
						else ClientShapeFx.handle(entry.shape());
					}
				}));
		ClientPlayNetworking.registerGlobalReceiver(BodyProxyPackets.BodySnapshotPayload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientBodySnapshots.handle(payload)));
		ClientPlayNetworking.registerGlobalReceiver(CompanionPackets.StatePayload.TYPE,
				(payload, context) -> context.client().execute(() -> PrivateCompanionClient.handle(payload)));
		ClientPlayNetworking.registerGlobalReceiver(CompanionPackets.StatusPayload.TYPE,
				(payload, context) -> context.client().execute(() ->
						PrivateCompanionClient.handleStatus(payload)));
		ClientPlayNetworking.registerGlobalReceiver(VesselControlPackets.StatePayload.TYPE,
				(payload, context) -> context.client().execute(() ->
						VesselControlClient.setActive(payload.active())));
		// the celestial grimoire summons its target picker when the server vouches for the cast
		ClientPlayNetworking.registerGlobalReceiver(PowersPackets.OpenLocatorScreenPayload.TYPE,
				(payload, context) -> context.client().execute(() ->
						Minecraft.getInstance().gui.setScreen(
								new CelestialLocatorScreen(payload.mode(), payload.nonce()))));
		ClientPlayNetworking.registerGlobalReceiver(GrimoirePackets.OpenIndexPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.accept(payload.revision())) return;
					Minecraft.getInstance().gui.setScreen(new GrimoireIndexScreen(payload.revision(),
							payload.grimoireKey(), payload.selected(), payload.entries()));
				}));
		ClientPlayNetworking.registerGlobalReceiver(ActionSubmissionService.RefreshPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.accept(payload.revision())) return;
					Minecraft minecraft = Minecraft.getInstance();
					if (ClientActionRefresh.shouldClose(payload.surface(), minecraft.gui.screen())) {
						minecraft.gui.setScreen(null);
					}
				}));
		ClientPlayNetworking.registerGlobalReceiver(ShadowSwordPackets.OpenMenuPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.acceptArtifact(payload.revision(), payload.selectedKey())) return;
					Minecraft minecraft = Minecraft.getInstance();
					ArtifactMenuState state = ArtifactMenuState.fromPacket(payload.revision(),
							payload.alignment(), payload.selectedKey(), payload.rank(),
							payload.sizeMorphOption(), payload.energy(), payload.favourites(),
							payload.recents(), payload.actions());
					if (!(minecraft.gui.screen() instanceof ArtifactCatalogueScreen catalogue)
							|| !catalogue.acceptRefresh(state)) {
						minecraft.gui.setScreen(new ShadowSwordScreen(payload.revision(), payload.alignment(),
								payload.selectedKey(), payload.rank(), payload.sizeMorphOption(), payload.energy(),
								payload.favourites(), payload.recents(), payload.actions()));
					}
				}));
		ClientPlayNetworking.registerGlobalReceiver(ShadowSwordPackets.OpenTeleportPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.acceptArtifact(payload.revision(), payload.actionKey())) return;
					Minecraft.getInstance().gui.setScreen(TeleportInputScreen.artifact(
							payload.revision(), payload.alignment(), payload.actionKey()));
				}));
		ClientPlayNetworking.registerGlobalReceiver(RelicPackets.OpenReservoirPayload.TYPE,
				(payload, context) -> context.client().execute(() -> Minecraft.getInstance().gui.setScreen(
						new ReservoirTransferScreen(payload))));
		ClientPlayNetworking.registerGlobalReceiver(CrystalSelectorPackets.OptionsPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.accept(payload.revision())) return;
					Minecraft.getInstance().gui.setScreen(new RainbowConvergenceScreen(payload));
				}));
		ClientPlayNetworking.registerGlobalReceiver(CrystalSelectorPackets.OpenPayload.TYPE,
				(payload, context) -> context.client().execute(() -> {
					if (!ClientActionRegistry.accept(payload.revision())) return;
					Minecraft.getInstance().gui.setScreen(new RainbowConvergenceScreen(
							payload.revision(), payload.modes(), payload.discovered(), payload.selected()));
				}));
		ClientPlayNetworking.registerGlobalReceiver(CelestialRuinPackets.Payload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientCelestialRuinFx.handle(payload)));
		ClientPlayNetworking.registerGlobalReceiver(LayeredAudioPackets.Payload.TYPE,
				(payload, context) -> context.client().execute(() -> ClientLayeredAudioMixer.handle(payload)));
		// Disconnect owns the client cache boundary; no server-authored power state may cross sessions.
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientCastingPoseManager.resetConnectionEpoch();
			ClientVisualScarManager.resetConnectionEpoch();
			ClientVisualScarRenderer.closeResources();
			ClientRankTenSilhouetteManager.resetConnectionEpoch();
			ClientRankTenSilhouetteRenderer.closeResources();
			ClientPowerState.reset();
			ClientSuperSpeedComfort.clear();
			com.powers.client.screen.AstrolabeScreen.reset();
			ClientActionRegistry.reset();
			ClientMagicFx.reset();
			com.powers.client.fx.InvocationRenderer.reset();
			com.powers.client.fx.ClientBeamRenderer.reset();
			ClientBodySnapshots.clear();
			PrivateCompanionClient.clear();
			VesselControlClient.setActive(false);
			ClientCelestialRuinFx.reset();
			ClientLayeredAudioMixer.resetConnectionEpoch();
		});
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			ClientCastingPoseManager.resetConnectionEpoch();
			ClientLayeredAudioMixer.resetConnectionEpoch();
			ClientVisualScarRenderer.recreateResources();
			ClientRankTenSilhouetteRenderer.recreateResources();
		});
		ClientVisualScarRenderer.initialize();
		com.powers.client.fx.CombatRenderer.initialize();
		com.powers.client.fx.OrbitRenderer.initialize();
		com.powers.client.fx.TimeLens.initialize();
		com.powers.client.fx.ClientImpactFront.initialize();
		com.powers.client.fx.ClientWardRenderer.initialize();
		com.powers.client.fx.HeavenfallInfall.initialize();
		com.powers.client.fx.InvocationRenderer.initialize();
		PrivateCompanionClient.initializeMantles();
		com.powers.client.fx.ClientSigilRenderer.initialize();
		com.powers.client.fx.RealmAtmosphere.initialize();
		com.powers.client.fx.ClientAstralRenderer.initialize();
		com.powers.client.fx.ClientBeamRenderer.initialize();
		ClientRankTenSilhouetteRenderer.initialize();
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
				new SimpleSynchronousResourceReloadListener() {
					@Override
					public net.minecraft.resources.Identifier getFabricId() {
						return PowersMod.id("visual_scar_renderer");
					}

					@Override
					public void onResourceManagerReload(ResourceManager manager) {
						ClientVisualScarRenderer.closeResources();
						ClientVisualScarRenderer.recreateResources();
						ClientRankTenSilhouetteRenderer.closeResources();
						ClientRankTenSilhouetteRenderer.recreateResources();
						ClientLayeredAudioMixer.reload();
					}
				});

		registerParticles();
		registerRenderer(PowersEntities.DARKNESS_CREATURE,
				context -> new PlayerLikeMobRenderer(context, "darkness_player"));
		registerRenderer(PowersEntities.POWER_TEST_ACTOR,
				context -> new PlayerLikeMobRenderer(context, "test_actor"));
		registerRenderer(PowersEntities.RADIANT_SENTINEL,
				context -> new PlayerLikeMobRenderer(context, "radiant_sentinel"));
		registerRenderer(PowersEntities.DARK_HERALD,
				context -> new PlayerLikeMobRenderer(context, "dark_herald", 0.8F));
		registerRenderer(PowersEntities.LIGHT_HERALD,
				context -> new PlayerLikeMobRenderer(context, "light_herald", 0.8F));
		registerRenderer(PowersEntities.FIRST_VESSEL,
				context -> new PlayerLikeMobRenderer(context, "first_vessel", 0.65F));
		registerRenderer(PowersEntities.ECHO_CLONE, EchoCloneRenderer::new);
		registerRenderer(PowersEntities.SHADOW_COMPANION, ShadowCompanionRenderer::new);

		// Join vanilla's survival-bar layer so extra heart/armour rows are known
		// before the adaptive energy vessel and icon rail are extracted.
		var energyHud = PowersMod.id("energy_hud");
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.AIR_BAR,
				energyHud,
				graphics -> EnergyHudRenderer.render(graphics));
		HudElementRegistry.attachElementAfter(
				energyHud,
				PowersMod.id("power_hud"),
				PowersClient::renderHud);
		// The flash covers the whole view, independent of survival HUD visibility.
		HudElementRegistry.addLast(PowersMod.id("celestial_ruin_flash"), ClientCelestialRuinFx::renderFlash);
		HudElementRegistry.attachElementAfter(
				PowersMod.id("power_hud"), PowersMod.id("shadow_status_hud"),
				graphics -> ShadowStatusHudRenderer.render(graphics));

		ClientTickEvents.END_CLIENT_TICK.register(PowersClient::tick);
	}

	/** Registers atlas-backed providers without loading client classes on a server. */
	private static void registerParticles() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(PowersParticles.MOTE, sprites -> new ArcaneParticle.Provider(sprites, 0.75f));
		registry.register(PowersParticles.SHARD, sprites -> new ArcaneParticle.Provider(sprites, 1.05f));
		registry.register(PowersParticles.GLYPH, sprites -> new ArcaneParticle.Provider(sprites, 1.15f));
		registry.register(PowersParticles.RIBBON, sprites -> new ArcaneParticle.Provider(sprites, 0.95f));
		registry.register(PowersParticles.SPARK, sprites -> new ArcaneParticle.Provider(sprites, 0.85f));
		registry.register(PowersParticles.ECLIPSE, sprites -> new ArcaneParticle.Provider(sprites, 1.25f));
		registry.register(PowersParticles.ROOT, sprites -> new ArcaneParticle.Provider(sprites, 1.0f));
		registry.register(PowersParticles.FRACTURE, sprites -> new ArcaneParticle.Provider(sprites, 1.1f));
	}

	private static void tick(Minecraft client) {
		AcceptanceClientAgent.tick(client);
		ClientVisualScarManager.tick(client);
		ClientRankTenSilhouetteManager.tick(client);
		ClientCastingPoseManager.tick(client);
		ClientLayeredAudioMixer.tick(client);
		ClientMagicFx.tick();
		com.powers.client.fx.InvocationRenderer.tick();
		com.powers.client.fx.ClientDarknessAura.tick(client);
		ClientCelestialRuinFx.tick();
		ClientPowerState.tickCooldowns();
		ClientSuperSpeedComfort.tick();
		PrivateCompanionClient.tick();
		VesselControlClient.tick(client);
		// the marking window for a player teleport counts down here and closes itself
		if (ClientPowerState.markingSlot >= 0) {
			if (--ClientPowerState.markingTicks <= 0) {
				ClientPowerState.markingSlot = -1;
			}
		}
		com.powers.client.screen.AstrolabeScreen.handleKeys(client);
		while (slotKey1.consumeClick()) {
			handleSlotKey(client, 0);
		}
		while (slotKey2.consumeClick()) {
			handleSlotKey(client, 1);
		}
		while (slotKey3.consumeClick()) {
			handleSlotKey(client, 2);
		}
		while (rankMazeKey.consumeClick()) {
			if (client.gui.screen() == null && client.player != null) {
				client.gui.setScreen(new RankMazeScreen());
			}
		}
		while (companionKey.consumeClick()) {
			if (client.gui.screen() == null && client.player != null) {
				PrivateCompanionClient.interact();
			}
		}
		while (releaseCastToggleKey.consumeClick()) {
			boolean enabled = ClientInteractionPreferences.toggleReleaseToCast();
			Component message = Component.translatable(enabled
					? "screen.powers.artifact.release_cast.on"
					: "screen.powers.artifact.release_cast.off");
			if (client.player != null) client.player.sendOverlayMessage(message);
			client.getNarrator().saySystemNow(message);
		}
	}

	private static void handleSlotKey(Minecraft client, int slot) {
		// pressing the same key again while marking confirms the teleport to the named player
		if (ClientPowerState.isMarking() && ClientPowerState.markingSlot == slot) {
			var player = client.player;
			if (player != null) {
				var pos = player.position();
				ClientPlayNetworking.send(new PowersPackets.TeleportMarkPayload(slot, pos.x, pos.y, pos.z));
				ClientPowerState.markingSlot = -1;
			}
			return;
		}
		// don't trigger powers while another screen is open
		if (client.gui.screen() != null) return;
		Power power = ClientPowerState.getPower(slot);
		if (power == null) {
			return;
		}
		Ability ability = power.ability();
		if (ability == null) {
			return;
		}
		// Crouch-key opens an explicit selector; an ordinary press still casts
		// the primed element or toggles the selected body scale.
		if (ability.selectionOptionCount() > 0 && client.player != null
				&& client.player.isCrouching()) {
			client.gui.setScreen(new PowerSelectionScreen(slot, ability,
					ClientPowerState.sizeMorphOption()));
			return;
		}

		// powers that need a destination open the input screen, everything else activates directly
		if (ability.requiresInput()) {
			client.gui.setScreen(new TeleportInputScreen(slot));
		} else {
			ClientPlayNetworking.send(new PowersPackets.ActivateAbilityPayload(slot));
		}
	}

	private static <T extends Entity> void registerRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
	}

	private static void renderHud(GuiGraphicsExtractor graphics) {
		if (Minecraft.getInstance().player == null) {
			return;
		}
		if (Minecraft.getInstance().gui.screen() instanceof com.powers.client.screen.AstrolabeScreen) return;
		PowerHudRenderer.render(graphics, graphics.deltaTracker());
		com.powers.client.screen.AstrolabeScreen.hud(graphics, Minecraft.getInstance());
	}
}
