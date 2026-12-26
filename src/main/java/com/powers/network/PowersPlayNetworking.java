package com.powers.network;

import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.testing.network.PacketFaultController;
import com.powers.testing.network.PacketFaultFamilies;
import com.powers.testing.network.PacketFaultFamily;
import com.powers.testing.network.PacketFaultStreams;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** Project-owned play transport seam; ordinary disabled traffic takes the direct Fabric path. */
public final class PowersPlayNetworking {
	public enum GuardedSendFailure {
		UNSUPPORTED_CAPABILITY, SESSION_PREDICATE_FALSE, FAULT_OR_QUEUE_FAILURE
	}
	@FunctionalInterface
	public interface Handler<T extends CustomPacketPayload> {
		void receive(T payload, ServerPlayer player);
	}

	private PowersPlayNetworking() {
	}

	public static <T extends CustomPacketPayload> void registerReceiver(
			CustomPacketPayload.Type<T> type, Handler<T> handler) {
		if (!PacketFaultFamilies.isProjectOwned(type)) {
			ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
					ServerPlayCallback.execute(context, player -> handler.receive(payload, player)));
			return;
		}
		PacketFaultFamily family = PacketFaultFamilies.classify(type);
		// Keep chat, consent, emergency return and companion requests available to the host.
		// A local keypress must not change a borrowed weapon or toggle off a borrowed ward.
		boolean controlInput = switch (family) {
			case ABILITY_ACTIVATION, ABILITY_SELECTION, TELEPORT_REQUEST,
					ARTIFACT_SELECTION, ARTIFACT_CYCLE, ARTIFACT_BINDING, ARTIFACT_CAST,
					GRIMOIRE_SELECTION, CRYSTAL_SELECTION, RELIC_TRANSFER, LOCATOR_REQUEST -> true;
			default -> false;
		};
		ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
				ServerPlayCallback.execute(context, player -> {
					if (controlInput && VesselPossessionAbility.isControlledPlayer(player.getUUID())) return;
					if (!PacketFaultController.enabled(context.server())) {
						handler.receive(payload, player);
						return;
					}
					PacketFaultController.receive(player, family, PacketFaultStreams.key(payload), payload,
							(current, value) -> {
								if (!controlInput || !VesselPossessionAbility.isControlledPlayer(current.getUUID())) {
									handler.receive(value, current);
								}
							},
							() -> failClosed(context.server(), player.getUUID(), family, payload));
				}));
	}

	public static boolean send(ServerPlayer player, CustomPacketPayload payload) {
		return send(player, payload, () -> { });
	}

	public static boolean send(ServerPlayer player, CustomPacketPayload payload, Runnable failure) {
		if (!PacketFaultFamilies.isProjectOwned(payload.type())
				|| !PacketFaultController.enabled(player.level().getServer())) {
			ServerPlayNetworking.send(player, payload);
			return true;
		}
		return PacketFaultController.send(player, PacketFaultFamilies.classify(payload),
				PacketFaultStreams.key(payload), payload,
				(current, value) -> {
					ServerPlayNetworking.send(current, value);
					return true;
				}, failure);
	}

	/** Rechecks session identity and capability at the final direct or fault-delayed send edge. */
	public static boolean sendGuarded(ServerPlayer player, CustomPacketPayload payload,
			Predicate<ServerPlayer> sessionPredicate, Runnable successCallback,
			Consumer<GuardedSendFailure> failureCallback) {
		java.util.Objects.requireNonNull(player, "player");
		java.util.Objects.requireNonNull(payload, "payload");
		java.util.Objects.requireNonNull(sessionPredicate, "sessionPredicate");
		java.util.Objects.requireNonNull(successCallback, "successCallback");
		java.util.Objects.requireNonNull(failureCallback, "failureCallback");
		if (!sessionPredicate.test(player)) {
			failureCallback.accept(GuardedSendFailure.SESSION_PREDICATE_FALSE);
			return false;
		}
		if (!ServerPlayNetworking.canSend(player, payload.type())) {
			failureCallback.accept(GuardedSendFailure.UNSUPPORTED_CAPABILITY);
			return false;
		}
		if (!PacketFaultFamilies.isProjectOwned(payload.type())
				|| !PacketFaultController.enabled(player.level().getServer())) {
			if (sessionPredicate.test(player) && ServerPlayNetworking.canSend(player, payload.type())) {
				ServerPlayNetworking.send(player, payload);
				successCallback.run();
				return true;
			}
			failureCallback.accept(ServerPlayNetworking.canSend(player, payload.type())
					? GuardedSendFailure.SESSION_PREDICATE_FALSE
					: GuardedSendFailure.UNSUPPORTED_CAPABILITY);
			return false;
		}
		return PacketFaultController.send(player, PacketFaultFamilies.classify(payload),
				PacketFaultStreams.key(payload), payload,
				(current, value) -> {
					if (sessionPredicate.test(current) && ServerPlayNetworking.canSend(current, value.type())) {
						ServerPlayNetworking.send(current, value);
						successCallback.run();
						return true;
					}
					failureCallback.accept(ServerPlayNetworking.canSend(current, value.type())
							? GuardedSendFailure.SESSION_PREDICATE_FALSE
							: GuardedSendFailure.UNSUPPORTED_CAPABILITY);
					return false;
				}, () -> failureCallback.accept(GuardedSendFailure.FAULT_OR_QUEUE_FAILURE));
	}

	/** Unfaulted invalidation used only after an injected request was intentionally lost. */
	static boolean sendCritical(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
		return true;
	}

	private static void failClosed(net.minecraft.server.MinecraftServer server,
			java.util.UUID owner, PacketFaultFamily family, CustomPacketPayload payload) {
		ServerPlayer player = server.getPlayerList().getPlayer(owner);
		if (player == null) return;
		switch (family) {
			case ARTIFACT_SELECTION, ARTIFACT_BINDING ->
					ActionSubmissionService.refreshCritical(player, "artifact");
			case GRIMOIRE_SELECTION -> ActionSubmissionService.refreshCritical(player, "grimoire");
			case CRYSTAL_SELECTION -> ActionSubmissionService.refreshCritical(player, "crystal");
			case VESSEL_RELEASE -> {
				if (payload instanceof VesselControlPackets.ReleasePayload release) {
					VesselControlPackets.release(player, release);
				}
			}
			default -> { }
		}
	}
}
