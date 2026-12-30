package com.powers;

import com.powers.ai.PerceptionSnapshotService;
import com.powers.animation.CastingPoseService;
import com.powers.api.v1.PowersApiRuntime;
import com.powers.companion.DialogueProviderRuntime;
import com.powers.audit.OperatorAudit;
import com.powers.companion.PrivateCompanionManager;
import com.powers.config.PowersConfigLoader;
import com.powers.diagnostics.ServerRuntimeMetrics;
import com.powers.force.FactionInvasionManager;
import com.powers.force.ForceContainmentManager;
import com.powers.force.LivingForceManager;
import com.powers.fx.VisualScarService;
import com.powers.forge.CrucibleWeaponRuntime;
import com.powers.item.ArtifactInventoryRuntime;
import com.powers.knowledge.KnowledgeRemoteProviderRuntime;
import com.powers.magic.runtime.MagicRuntime;
import com.powers.magic.runtime.PhysicalMagicPresences;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.PersistentDimensionDiagnostics;
import com.powers.network.MagicFxPackets;
import com.powers.network.CompanionPackets;
import com.powers.network.NamedLivingTargetIndex;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerGuide;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.ConcordCastManager;
import com.powers.power.PowerAbilityRuntime;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.MindscapeMobReturnTracker;
import com.powers.protection.ConsentOverrideRuntime;
import com.powers.progression.BossContributionManager;
import com.powers.realm.RealmConfinementManager;
import com.powers.realm.RealmEventManager;
import com.powers.realm.RealmMindscapeManager;
import com.powers.spell.CelestialRuinManager;
import com.powers.spell.SpellCastingManager;
import com.powers.spell.SpellFieldManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Wires Fabric server callbacks to focused runtime owners in a stable order. */
final class PowersServerLifecycle {
	private PowersServerLifecycle() {
	}

	static void initialize() {
		com.powers.player.DarkRealmExposure.initialize();
		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, parameters) -> {
			// Fabric also forwards signed command arguments. Announcements, team
			// messages and whispers are neither orders nor public conversation.
			if (!parameters.chatType().is(net.minecraft.network.chat.ChatType.CHAT)) return true;
			String content = message.signedContent();
			if (!PrivateCompanionManager.handleChat(sender, content)) {
				com.powers.companion.ShadowChatRuntime.observe(sender, content);
				return true;
			}
			return false;
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				onJoin(handler.getPlayer()));
		ServerPlayerEvents.AFTER_RESPAWN.register(PowersServerLifecycle::afterRespawn);
		// DISCONNECT can fire inside Netty channelInactive while ChunkMap iterates
		// tracked entities. LEAVE runs at PlayerList.remove before the save, so the
		// physical body and Shadow are retired on the owning server thread.
		ServerPlayerEvents.LEAVE.register(player -> onDisconnect(player.level().getServer(), player));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> com.powers.power.rites.RiteCasting.reset());
		ServerLifecycleEvents.SERVER_STOPPING.register(BodyProxyManager::returnAll);
		ServerLifecycleEvents.SERVER_STOPPING.register(com.powers.util.ServerCallbackGate::clear);
		ServerLifecycleEvents.SERVER_STOPPING.register(GlobalTimeStopManager::onServerStopping);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> PowersApiRuntime.global().stopServer());
		ServerLifecycleEvents.SERVER_STARTED.register(com.powers.util.ServerCallbackGate::bind);
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			com.powers.companion.ShadowChatRuntime.startDialogue();
			PowersApiRuntime.global().startServer(server);
			com.powers.magic.ActionRegistryReloadListener.completeInitialRegistration();
		});
		ServerLifecycleEvents.SERVER_STARTED.register(PowersApiRuntime.global()::serverStarted);
		ServerLifecycleEvents.SERVER_STARTED.register(GlobalTimeStopManager::reconcileStartup);
		ServerLifecycleEvents.SERVER_STOPPED.register(PowersServerLifecycle::onServerStopped);
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, newlyGenerated) ->
				AmethystDampening.invalidateChunk(level, chunk.getPos()));
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) ->
				AmethystDampening.invalidateChunk(level, chunk.getPos()));
		ServerTickEvents.START_SERVER_TICK.register(
				com.powers.performance.ServerTickProfiler::startTick);
		ServerTickEvents.END_SERVER_TICK.register(PowersServerLifecycle::tick);
		ServerTickEvents.END_SERVER_TICK.register(
				com.powers.performance.ServerTickProfiler::endTick);
	}

	private static void onJoin(ServerPlayer player) {
		com.powers.testing.network.PacketFaultController.joined(player);
		PlayerPowerTicker.migrateLegacyRealmGamemode(player);
		com.powers.power.abilities.FlightAbility.restore(player);
		if (!PowersConfigLoader.get().persistCooldowns()) {
			PlayerPowers.get(player).clearCooldowns();
		}
		BodyProxyManager.recoverOnJoin(player);
		PlayerPowers.get(player).assignRandom(player, false);
		PlayerGuide.giveIfNeeded(player);
		SkillSystem.syncPathVisibility(player);
		SkillSystem.refresh(player);
		PowersPackets.syncTo(player);
		com.powers.network.ShadowSwordPackets.syncSelections(player);
	}

	private static void afterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
		com.powers.power.artifact.ConversionRiteAbility.forget(oldPlayer.getUUID());
		com.powers.testing.network.PacketFaultController.disconnected(
				newPlayer.level().getServer(), oldPlayer.getUUID());
		com.powers.testing.network.PacketFaultController.joined(newPlayer);
		PowersMod.cancelDelayedTasks(oldPlayer.getUUID());
		com.powers.power.crystals.MindscapeCrystalAbility.cancel(
				newPlayer.level().getServer(), oldPlayer.getUUID());
		PlayerPowerTicker.migrateLegacyRealmGamemode(newPlayer);
		com.powers.power.abilities.FlightAbility.restore(newPlayer);
		PrivateCompanionManager.forget(oldPlayer);
		com.powers.companion.ShadowCompanionStore.clearBody(newPlayer);
		MagicRuntime.global().clearOwner(oldPlayer.getUUID());
		PowerAbilityRuntime.afterRespawn(newPlayer.level().getServer(), oldPlayer, newPlayer);
		PlayerPowerTicker.forget(newPlayer.getUUID());
		SkillSystem.clear(newPlayer.getUUID());
		SpellCastingManager.clear(oldPlayer);
		ArtifactInventoryRuntime.forget(oldPlayer);
		CrucibleWeaponRuntime.forget(oldPlayer.getUUID());
		com.powers.realm.SnowReturn.clear(oldPlayer.getUUID());
		TravelChunkLoader.cancel(newPlayer.level().getServer(), oldPlayer.getUUID());
		PowersPackets.forget(oldPlayer);
		BodyProxyManager.discardOnDeath(newPlayer);
		if (!alive) {
			PowerAbilityRuntime.deactivateToggles(newPlayer);
			ArtifactInventoryRuntime.stopAllToggles(newPlayer);
			RealmConfinementManager.restoreAfterDeath(oldPlayer, newPlayer);
		}
		SkillSystem.syncPathVisibility(newPlayer);
		SkillSystem.refresh(newPlayer);
		PowersPackets.syncTo(newPlayer);
		com.powers.network.ShadowSwordPackets.syncSelections(newPlayer);
	}

	private static void onDisconnect(MinecraftServer server, ServerPlayer player) {
		com.powers.power.artifact.ConversionRiteAbility.forget(player.getUUID());
		com.powers.power.rites.RiteCasting.clear(player.getUUID());
		VisualScarService.disconnect(player);
		com.powers.testing.network.PacketFaultController.disconnected(server, player.getUUID());
		PowersMod.cancelDelayedTasks(player.getUUID());
		com.powers.power.crystals.MindscapeCrystalAbility.cancel(server, player.getUUID());
		if (!PowersConfigLoader.get().persistCooldowns()) {
			PlayerPowers.get(player).clearCooldowns();
		}
		MagicRuntime.global().clearOwner(player.getUUID());
		PlayerPowerTicker.forget(player.getUUID());
		SkillSystem.clear(player.getUUID());
		PowerAbilityRuntime.onDisconnect(server, player);
		CrystalPowerRegistry.clearSelections(player.getUUID());
		BodyProxyManager.returnToBody(player);
		SpellCastingManager.clear(player);
		com.powers.realm.worldgen.ResonantGate.forget(player.getUUID());
		ArtifactInventoryRuntime.forget(player);
		CrucibleWeaponRuntime.forget(player.getUUID());
		PrivateCompanionManager.forget(player);
		KnowledgeRemoteProviderRuntime.forget(player.getUUID());
		com.powers.player.PlayerEnergyHistory.forget(player);
		com.powers.realm.SnowReturn.clear(player.getUUID());
		TravelChunkLoader.cancel(server, player.getUUID());
		ConcordCastManager.forget(player.getUUID());
		RealmEventManager.forget(player.getUUID());
		PowersPackets.forget(player);
	}

	private static void onServerStopped(MinecraftServer server) {
		com.powers.power.artifact.ConversionRiteAbility.clear();
		VisualScarService.clear(server);
		com.powers.realm.KingdomDistress.clear(server);
		com.powers.realm.TempleFlight.clear(server);
		com.powers.realm.SunspireDecoy.clear(server);
		com.powers.realm.StillSeaTrial.clear(server);
		com.powers.realm.WhiteWitness.clear(server);
		com.powers.realm.WhiteRescue.clear(server);
		com.powers.realm.CinderCountermand.clear(server);
		com.powers.realm.LensLesson.clear(server);
		com.powers.realm.PineLesson.clear(server);
		com.powers.realm.StolenFace.clear(server);
		com.powers.realm.GlassProof.clear(server);
		com.powers.realm.Blackcap.clear(server);
		com.powers.realm.IndexOfNight.clear(server);
		com.powers.realm.CinderSignal.clear(server);
		com.powers.realm.BorrowedSeconds.clear(server);
		com.powers.realm.PigTrail.clear(server);
		com.powers.realm.BeaconRescue.clear(server);
		com.powers.realm.LightBenchRite.clear(server);
		com.powers.realm.FerrymanLamp.clear(server);
		com.powers.realm.FerrymanGuard.clear(server);
		com.powers.realm.CanopyPassage.clear(server);
		com.powers.realm.MeadowGuide.clear(server);
		com.powers.realm.SwordWatch.clear(server);
		com.powers.realm.LarkspurSiege.clear(server);
		com.powers.testing.network.PacketFaultController.clear(server);
		com.powers.magic.ActionRegistryReloadListener.serverStopped();
		com.powers.performance.ServerTickProfiler.cancel(server);
		com.powers.testing.RestartSoakScenario.clear(server);
		com.powers.testing.QuestTelemetryCampaignScenario.clear(server);
		MagicRuntime.global().clearAll();
		PlayerPowerTicker.clear();
		SkillSystem.clearAll();
		AmethystDampening.clearAll();
		LivingForceManager.clearAll();
		ForceContainmentManager.clear();
		FactionInvasionManager.clear();
		ConcordCastManager.clear();
		PowerAbilityRuntime.onServerStopped(server);
		SpellCastingManager.clearAll();
		com.powers.spell.BloodReadingHistoryService.clearAll();
		SpellFieldManager.clearAll();
		CelestialRuinManager.clearAll();
		RealmMindscapeManager.clearAll();
		com.powers.realm.worldgen.ResonantGate.clear();
		ArtifactInventoryRuntime.clear();
		CrucibleWeaponRuntime.clear();
		PrivateCompanionManager.clear();
		DialogueProviderRuntime.clear();
		KnowledgeRemoteProviderRuntime.clear();
		com.powers.fx.PowerFx.clearBudgets();
		PowersPackets.clearSyncCache();
		com.powers.network.VesselControlPackets.clearSequences();
		CompanionPackets.clearBudgets();
		MagicFxPackets.clear();
		com.powers.realm.SnowReturn.clearAll();
		TravelChunkLoader.clear(server);
		MindscapeMobReturnTracker.clear();
		NamedLivingTargetIndex.clearAll();
		PerceptionSnapshotService.clear();
		ServerRuntimeMetrics.clear();
		PhysicalMagicPresences.clear();
		ConsentOverrideRuntime.clear();
		OperatorAudit.clear();
		com.powers.knowledge.MagicAttemptJournal.global().clear();
		com.powers.player.PlayerEnergyHistory.clear();
		PersistentDimensionDiagnostics.clear();
		ControlResistance.clear();
		BossContributionManager.clear();
		CastingPoseService.clearAll();
		// Delayed owners may enqueue cleanup while their own shutdown hooks run.
		// Clear the scheduler last so none of that work can cross into the next server epoch.
		ServerMagicScheduler.clear();
	}

	private static void tick(MinecraftServer server) {
		int tick = server.getTickCount();
		com.powers.network.VesselControlPackets.flushPending(server);
		com.powers.testing.network.PacketFaultController.tick(server);
		com.powers.testing.QuestTelemetryCampaignScenario.tick(server);
		if (com.powers.time.TemporalClocks.worldAdvances(server,
				com.powers.time.TemporalSubsystem.MAGIC_PRESENCES)) {
			long worldTick = com.powers.time.TemporalClocks.world(server.overworld()).value();
			MagicRuntime.global().tick(worldTick);
			com.powers.power.rites.RiteCasting.tick(server);
			PhysicalMagicPresences.tick(com.powers.time.WorldTick.at(worldTick));
		}
		PlayerTickCoordinator.tick(server, tick);
		com.powers.power.artifact.ConversionRiteAbility.tick(server);
		ArtifactInventoryRuntime.tickServer(server);
		PowerAbilityRuntime.tick(server);
		CrystalPowerRegistry.tick(server);
		BodyProxyManager.tickAll();
		SpellCastingManager.tick(server);
		SpellFieldManager.tick(server);
		CelestialRuinManager.tick(server);
		RealmMindscapeManager.tick(server);
		com.powers.realm.BellwakeCampaign.tick(server);
		com.powers.realm.TempleFlight.tick(server);
		com.powers.realm.SunspireDecoy.tick(server);
		com.powers.realm.StillSeaTrial.tick(server);
		com.powers.realm.GlenFlock.tick(server);
		com.powers.realm.WhiteWitness.tick(server);
		com.powers.realm.WhiteRescue.tick(server);
		com.powers.realm.CinderCountermand.tick(server);
		com.powers.realm.LensLesson.tick(server);
		com.powers.realm.PineLesson.tick(server);
		com.powers.realm.StolenFace.tick(server);
		com.powers.realm.GlassProof.tick(server);
		com.powers.realm.Blackcap.tick(server);
		com.powers.realm.IndexOfNight.tick(server);
		com.powers.realm.CinderSignal.tick(server);
		com.powers.realm.BorrowedSeconds.tick(server);
		com.powers.realm.PigTrail.tick(server);
		com.powers.realm.BeaconRescue.tick(server);
		com.powers.realm.LightBenchRite.tick(server);
		com.powers.realm.FerrymanLamp.tick(server);
		com.powers.realm.CanopyPassage.tick(server);
		com.powers.realm.SnowReturn.tick(server);
		com.powers.realm.MeadowGuide.tick(server);
		com.powers.realm.SwordWatch.tick(server);
		com.powers.realm.LarkspurSiege.tick(server);
		com.powers.realm.worldgen.ResonantGate.tick(server);
		com.powers.realm.MiddleworldOutpostManager.tick(server);
		com.powers.realm.KingdomDefenderPosts.tick(server);
		LivingForceManager.tick(server);
		ForceContainmentManager.tick(server);
		FactionInvasionManager.tick(server);
		PowerAbilityRuntime.tickTeleportMarking(server);
		ServerMagicScheduler.tick(server);
		MagicFxPackets.flush(server);
		VisualScarService.tick(server);
		CastingPoseService.tick(server);
	}
}
