package com.powers.realm;

import com.powers.fx.CastPalette;
import com.powers.time.TemporalClocks;
import com.powers.time.TemporalSubsystem;

import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillQuestTracker;
import com.powers.power.state.GlobalTimeStopManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Tracks the explorable memories inside both mental realms. */
public final class RealmMindscapeManager {
	private RealmMindscapeManager() {
	}

	public static void tick(MinecraftServer server) {
		// A saved world can be out of phase with the server after a restart.
		// Keep pressure and court checks on the same clock as their 20-tick pulses.
		for (ServerLevel level : server.getAllLevels()) {
			if (level.players().isEmpty()) continue;
			RealmKind kind = RealmAffinity.kind(level);
			if (kind == null || !TemporalClocks.worldPulse(server, level, 5L, TemporalSubsystem.REALM_CYCLES)) continue;
			for (ServerPlayer player : level.players()) {
				if (!GlobalTimeStopManager.mayAct(player)) continue;
				RealmAffinity.reconcile(player, kind);
				RealmEventManager.tickPlayer(player, level, kind);
				enforceTether(player, level, kind);
				discoverMemories(player, level, kind);
				ambient(player, level, kind, level.getGameTime());
			}
			RealmHeraldManager.tick(level, kind);
		}
	}

	private static void enforceTether(ServerPlayer player, ServerLevel level, RealmKind kind) {
		double dx = player.getX() - RealmLayout.ENTRY_X;
		double dz = player.getZ() - RealmLayout.ENTRY_Z;
		double radius = RealmLayout.tetherRadius(kind);
		if (dx * dx + dz * dz <= radius * radius) return;
		Vec3 from = player.position().add(0, 1, 0);
		PowerFx.rune(level, from, 1.8, kind == RealmKind.LIGHT ? 0xFFFFFF : CastPalette.DARK, 20, 0);
		player.teleportTo(level, RealmLayout.ENTRY_X,
				RealmTerrain.arrivalY(level, (int) RealmLayout.ENTRY_X, (int) RealmLayout.ENTRY_Z),
				RealmLayout.ENTRY_Z,
				Set.of(), player.getYRot(), player.getXRot(), false);
		player.sendSystemMessage(Component.translatable("realm.powers.tether"));
	}

	private static void discoverMemories(ServerPlayer player, ServerLevel level, RealmKind kind) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		for (MemorySite site : RealmLayout.sites(kind)) {
			double dx = player.getX() - (site.x() + 0.5);
			double dz = player.getZ() - (site.z() + 0.5);
			if (dx * dx + dz * dz > 4.5 * 4.5 || !data.discoverRealmMemory(site.id())) continue;
			int color = kind == RealmKind.LIGHT ? 0xFFF4C2 : CastPalette.THORN;
			Vec3 center = new Vec3(site.x() + 0.5,
					RealmTerrain.arrivalY(level, site.x(), site.z()) + 1.0, site.z() + 0.5);
			PowerFx.rune(level, center, 3.2, color, 30, 0);
			PowerFx.spiral(level, center, 1.0, 7.0, color, 28, 0);
			PowerFx.burst(level, center, kind == RealmKind.LIGHT ? com.powers.PowersParticles.GLYPH : com.powers.PowersParticles.MOTE,
					24, 1.1, 0.08);
			PowerFx.sound(level, center, SoundEvents.END_PORTAL_SPAWN, 0.8f, kind == RealmKind.LIGHT ? 1.4f : 0.55f);
			var memories=data.realmMemories();
			Bellwake.discovery(player, site, memories);
			data.refundEnergy(site.rewardEnergy());
			if (kind == RealmKind.LIGHT) SkillQuestTracker.recordLightMemory(player);
			PowersPackets.syncTo(player);
			if (RealmLayout.sites(kind).stream().allMatch(s -> memories.contains(s.id()))) {
				player.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION, 1200, 2, true, true));
			}
		}
	}

	private static void ambient(ServerPlayer player, ServerLevel level, RealmKind kind, long tick) {
		if (tick % 10 != 0) return;
		Vec3 pos = player.position().add(0, 1, 0);
		if (kind == RealmKind.LIGHT) {
			PowerFx.burst(level, pos, com.powers.PowersParticles.GLYPH, 2, 5.5, 0.01);
			PowerFx.coloredBurst(level, pos, 0xFFF5D6, 1, 4.0);
		} else {
			PowerFx.burst(level, pos, com.powers.PowersParticles.MOTE, 2, 5.0, 0.01);
			PowerFx.burst(level, pos, com.powers.PowersParticles.ECLIPSE, 1, 4.0, 0.0);
		}
	}

	public static void clearAll() {
		RealmEventManager.clear();
	}
}
