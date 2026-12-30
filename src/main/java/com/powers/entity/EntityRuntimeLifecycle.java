package com.powers.entity;

import com.powers.magic.runtime.PhysicalMagicPresences;
import com.powers.network.NamedLivingTargetIndex;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.power.artifact.ArtifactGuardianSummons;
import com.powers.power.state.PowerEntityState;
import com.powers.realm.ArchivistLifecycle;
import com.powers.realm.RealmAffinity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Central lifecycle boundary for indexed and transient state owned by loaded entities. */
public final class EntityRuntimeLifecycle {
	private static final Map<UUID, Set<EchoClone>> ECHOES = new HashMap<>();

	private EntityRuntimeLifecycle() {
	}

	// Detach the set before discard triggers synchronous unload notifications.
	private static void retire(ServerPlayer owner) {
		Set<EchoClone> echoes = ECHOES.remove(owner.getUUID());
		if (echoes != null) echoes.forEach(EchoClone::discard);
	}

	public static void initialize() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer owner) retire(owner);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> retire(handler.getPlayer()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ECHOES.clear());
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			com.powers.realm.GlenOfferings.loaded(entity,level);
			if (entity instanceof Projectile shot && shot.getOwner() instanceof LivingEntity host) {
				ServerPlayer owner = VesselPossessionAbility.controllerOf(host);
				if (owner != null) PowerEntityState.markControlledShot(shot,
						new PowerEntityState.ControlledShot(owner.getUUID(), host.getUUID()));
			}
			ArchivistLifecycle.loaded(entity, level);
			if (entity instanceof LivingEntity living) {
				var kind = RealmAffinity.kind(level);
				if (kind != null || entity instanceof ServerPlayer) RealmAffinity.reconcile(living, kind);
			}
			NamedLivingTargetIndex.track(entity);
			if (entity instanceof EchoClone echo && echo.ownerId() != null) {
				ECHOES.computeIfAbsent(echo.ownerId(), ignored -> new HashSet<>()).add(echo);
			}
			if (entity instanceof AbstractPlayerLikeMob guardian) {
				ArtifactGuardianSummons.trackLoaded(guardian);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			ArchivistLifecycle.unloaded(entity, level);
			NamedLivingTargetIndex.untrack(entity);
			if (entity instanceof EchoClone echo) {
				var echoes = ECHOES.get(echo.ownerId());
				if (echoes != null && echoes.remove(echo) && echoes.isEmpty()) ECHOES.remove(echo.ownerId());
			}
			PhysicalMagicPresences.unload(entity);
			if (entity instanceof PlayerLikeTarget) {
				TestActorPowerState.clear(entity.getUUID());
			}
			// Sanctuary can protect any living body. Unloaded mobs must not leak permanent wards.
			if (entity instanceof net.minecraft.world.entity.LivingEntity
					&& !(entity instanceof net.minecraft.server.level.ServerPlayer)) {
				ForcefieldAbility.clear(entity.getUUID());
			}
			if (entity instanceof AbstractPlayerLikeMob guardian) {
				ArtifactGuardianSummons.untrackLoaded(guardian);
			}
		});
	}
}
