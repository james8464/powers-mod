package com.powers.power.abilities;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.magic.runtime.CastSource;
import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.player.SkillSystem;
import com.powers.power.AsyncAbilityTransaction;
import com.powers.power.travel.TravelKind;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Stable identity-only continuations for Time Shift's two delayed travel routes. */
final class TeleportDelayedState {
	static final Map<UUID, PendingMarking> PENDING_MARKING = new HashMap<>();
	static final Map<UUID, PendingTeleport> PENDING_TELEPORTS = new HashMap<>();
	static final Map<UUID, MarkingState> MARKING = new HashMap<>();

	record MarkingState(ResourceKey<Level> originalDimension,
			Vec3 originalPos, GameType originalMode, ResourceKey<Level> markingDimension,
			Vec3 markingCenter, CastSource castSource, long deadline, int slot) { }

	record PendingMarking(MarkingState state,
			ResourceKey<Level> destination, Vec3 position) { }

	record PendingTeleport(UUID casterId, UUID travellerId,
			ResourceKey<Level> origin, ResourceKey<Level> destination, Vec3 target,
			CastSource castSource, int stormTicks, int teleportDelay,
			AsyncAbilityTransaction transaction, boolean quiet, boolean bodyStarted, UUID tether) {
		static boolean mayCrossQuietly(UUID owner, LivingEntity subject, ResourceKey<Level> dimension, Vec3 point) {
			return DelayedTravelRules.quiet(owner.equals(subject.getUUID()), subject.level().dimension().equals(dimension),
					subject.getOffhandItem().is(PowersItems.RED_CRYSTAL), subject.distanceToSqr(point),
					subject instanceof ServerPlayer player && com.powers.realm.EmberRescue.extended(player));
		}

		void openCrossing(ServerLevel from, LivingEntity subject, ServerLevel to) {
			Vec3 start = subject.position();
			if (quiet) {
				// Retain a local tell for defenders without sending a storm or a portal sound.
				PowerFx.ring(to, target, .7, 0xC43C35, 10, 0);
				return;
			}
			PowerFx.stormGates(from, start, to, target);
			PowersMod.startStorm(from, start, subject instanceof ServerPlayer player ? player : null,
					stormTicks, teleportDelay, themeFor(destination));
			PowersMod.startStorm(to, target, null, stormTicks, 0);
		}

		TravelKind kind() {
			return route(casterId, travellerId, origin, destination, castSource);
		}

		boolean intact(LivingEntity traveller) {
			if (quiet && !mayCrossQuietly(casterId, traveller, destination, target)) return false;
			return tether == null || traveller instanceof ServerPlayer player
					&& BodyProxyManager.hasSession(player, BodyProxyKind.REALM)
					&& tether.equals(BodyProxyManager.bodyIdForOwner(travellerId));
		}

		boolean returning() {
			return kind() == TravelKind.REALM_EXIT && tether != null;
		}

		PendingTeleport withBodyStarted(boolean started) {
			return new PendingTeleport(casterId, travellerId, origin, destination, target,
					castSource, stormTicks, teleportDelay, transaction, quiet, started, tether);
		}
	}

	// Preserve the destination realm signature so departure telegraphs the impending arrival.
	private static PowersMod.StormTheme themeFor(ResourceKey<Level> dimension) {
		if (SkillSystem.isDarkRealm(dimension)) return PowersMod.StormTheme.DARK;
		if (dimension.identifier().equals(PowersMod.id("light_realm"))) return PowersMod.StormTheme.LIGHT;
		return PowersMod.StormTheme.NONE;
	}

	/** A routed self-cast may go home without competing with the player's existing realm body. */
	static TravelKind route(UUID caster, UUID subject, ResourceKey<Level> origin, ResourceKey<Level> destination,
			CastSource source) {
		if (caster.equals(subject) && source == CastSource.ARTIFACT && destination.equals(Level.OVERWORLD)
				&& RealmAtlas.fromId(origin.identifier().toString()) != null) return TravelKind.REALM_EXIT;
		return TravelKind.POWER;
	}

	private TeleportDelayedState() {
	}

	static LivingEntity findLiving(MinecraftServer server, UUID entityId) {
		ServerPlayer player = server.getPlayerList().getPlayer(entityId);
		if (player != null) return player;
		for (ServerLevel level : server.getAllLevels()) {
			if (level.getEntity(entityId) instanceof LivingEntity living) return living;
		}
		return null;
	}
}
