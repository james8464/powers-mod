package com.powers.network;

import com.powers.PowersMod;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.abilities.AstralProjectionAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Session-bound control intent and a minimal private HUD for the controller. */
public final class VesselControlPackets {
	private static final VesselControlSequence INPUT_SEQUENCES = new VesselControlSequence();
	private static final Map<UUID, StatePayload> LAST_SENT = new HashMap<>();
	public static final UUID NO_SESSION = new UUID(0L, 0L);
	public static final int RAYCAST_ATTACK = -2;

	private VesselControlPackets() {
	}

	public record Slot(String power, int cooldownSeconds) {
		private static final Slot EMPTY = new Slot("", 0);

		private static Slot read(ServerPlayer host, PlayerPowers.PlayerPowersData data, int index) {
			var power = data.getPower(index);
			if (power == null) return EMPTY;
			var ability = power.ability();
			int ticks = ability == null || ability.isToggle() ? 0 : ActivationCooldowns.remainingTicks(host, ability);
			return new Slot(power.id().toString(), Math.ceilDiv(Math.max(0, ticks), 20));
		}

		private void encode(RegistryFriendlyByteBuf buffer) {
			buffer.writeUtf(power, 128);
			buffer.writeVarInt(cooldownSeconds);
		}

		private static Slot decode(RegistryFriendlyByteBuf buffer) {
			return new Slot(buffer.readUtf(128), buffer.readVarInt());
		}
	}

	/** Negative hotbar index denotes a mob. No inventory contents or item data cross this channel. */
	public record StatePayload(UUID sessionId, int hostId, int hotbarSlot, int energy,
			Slot first, Slot second, Slot third) implements CustomPacketPayload {
		public static final StatePayload OFF = new StatePayload(NO_SESSION, -1, -1, 0, Slot.EMPTY, Slot.EMPTY, Slot.EMPTY);
		public static final Type<StatePayload> TYPE = new Type<>(PowersMod.id("vessel_control_state"));
		public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> STREAM_CODEC =
				StreamCodec.of((buffer, state) -> {
					buffer.writeUUID(state.sessionId);
					buffer.writeVarInt(state.hostId);
					buffer.writeByte(state.hotbarSlot);
					buffer.writeVarInt(state.energy);
					state.first.encode(buffer);
					state.second.encode(buffer);
					state.third.encode(buffer);
				}, buffer -> new StatePayload(buffer.readUUID(), buffer.readVarInt(), buffer.readByte(),
						buffer.readVarInt(), Slot.decode(buffer), Slot.decode(buffer), Slot.decode(buffer)));

		private static StatePayload snapshot(UUID session, LivingEntity host) {
			if (!(host instanceof ServerPlayer player)) {
				return new StatePayload(session, host.getId(), -1, 0, Slot.EMPTY, Slot.EMPTY, Slot.EMPTY);
			}
			var data = PlayerPowers.get(player);
			return new StatePayload(session, host.getId(), player.getInventory().getSelectedSlot(), data.energy(),
					Slot.read(player, data, 0), Slot.read(player, data, 1), Slot.read(player, data, 2));
		}

		public boolean active() {
			return !NO_SESSION.equals(sessionId);
		}

		public boolean playerHost() {
			return active() && hotbarSlot >= 0;
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** The zero id can only recall an astral projection. */
	public record ReleasePayload(UUID sessionId) implements CustomPacketPayload {
		public static final Type<ReleasePayload> TYPE =
				new Type<>(PowersMod.id("vessel_control_release"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ReleasePayload> STREAM_CODEC =
				StreamCodec.of((buffer, payload) -> buffer.writeUUID(payload.sessionId),
						buffer -> new ReleasePayload(buffer.readUUID()));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record InputPayload(long sequence, float forward, float strafe, boolean jump, boolean crouch,
			float yaw, float pitch, int hotbarSlot, int attackEntityId, boolean useHeld, int powerSlot, UUID sessionId)
			implements CustomPacketPayload {
		public static final Type<InputPayload> TYPE = new Type<>(PowersMod.id("vessel_control_input"));
		public static final StreamCodec<RegistryFriendlyByteBuf, InputPayload> STREAM_CODEC =
				StreamCodec.of(InputPayload::encode, InputPayload::decode);

		public InputPayload(long sequence, float forward, float strafe, boolean jump, boolean crouch,
				float yaw, float pitch, int hotbarSlot, int attackEntityId, UUID sessionId) {
			this(sequence, forward, strafe, jump, crouch, yaw, pitch, hotbarSlot, attackEntityId, false, -1, sessionId);
		}

		boolean valid() {
			return sessionId != null && !NO_SESSION.equals(sessionId) && sequence >= 0L
					&& Float.isFinite(yaw) && Float.isFinite(pitch)
					&& Float.isFinite(forward) && Float.isFinite(strafe)
					&& hotbarSlot >= 0 && hotbarSlot <= 8 && powerSlot >= -1 && powerSlot < PlayerPowers.SLOT_COUNT
					&& attackEntityId >= RAYCAST_ATTACK;
		}

		private static void encode(RegistryFriendlyByteBuf buffer, InputPayload input) {
			buffer.writeUUID(input.sessionId);
			buffer.writeVarLong(input.sequence);
			buffer.writeFloat(input.forward);
			buffer.writeFloat(input.strafe);
			buffer.writeBoolean(input.jump);
			buffer.writeBoolean(input.crouch);
			buffer.writeFloat(input.yaw);
			buffer.writeFloat(input.pitch);
			buffer.writeByte(input.hotbarSlot);
			buffer.writeVarInt(input.attackEntityId + 2);
			buffer.writeBoolean(input.useHeld);
			buffer.writeByte(input.powerSlot);
		}

		private static InputPayload decode(RegistryFriendlyByteBuf buffer) {
			UUID session = buffer.readUUID();
			return new InputPayload(buffer.readVarLong(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean(),
					buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readByte(),
					buffer.readVarInt() - 2, buffer.readBoolean(), buffer.readByte(), session);
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(StatePayload.TYPE, StatePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(InputPayload.TYPE, InputPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ReleasePayload.TYPE, ReleasePayload.STREAM_CODEC);
		PowersPlayNetworking.registerReceiver(InputPayload.TYPE, (payload, owner) -> {
			if (payload.valid() && owns(owner, payload.sessionId())
					&& PacketRateLimiter.allow(owner, PacketRateLimiter.Lane.VESSEL_CONTROL)
					&& INPUT_SEQUENCES.offer(owner.getUUID(), payload)) {
				applyPending(owner);
			}
		});
		PowersPlayNetworking.registerReceiver(ReleasePayload.TYPE, (payload, player) -> {
			if (PacketRateLimiter.allow(player, PacketRateLimiter.Lane.VESSEL_RELEASE)) {
				release(player, payload);
			}
		});
	}

	/** At most one deferred frame per controller. Re-resolve both player and session before any action. */
	public static void flushPending(MinecraftServer server) {
		for (UUID id : INPUT_SEQUENCES.pendingOwners()) {
			ServerPlayer owner = server.getPlayerList().getPlayer(id);
			if (owner == null) INPUT_SEQUENCES.clear(id);
			else applyPending(owner);
		}
	}

	private static void applyPending(ServerPlayer owner) {
		var input = INPUT_SEQUENCES.poll(owner.getUUID(), owner.level().getServer().getTickCount());
		if (input != null && owns(owner, input.sessionId())) VesselPossessionAbility.applyControl(owner, input);
	}

	private static boolean owns(ServerPlayer player, UUID sessionId) {
		var session = MindSessionManager.activeFor(player.getUUID()).orElse(null);
		return session != null && session.id().equals(sessionId) && session.ownerId().equals(player.getUUID())
				&& (session.kind() == MindSessionManager.Kind.POSSESSION || session.kind() == MindSessionManager.Kind.DREAMWALK);
	}

	static boolean release(ServerPlayer player, ReleasePayload payload) {
		if (NO_SESSION.equals(payload.sessionId())) {
			return player.isAlive() && player.isSpectator() && AstralProjectionAbility.isActive(player.getUUID())
					&& AstralProjectionAbility.recall(player);
		}
		return owns(player, payload.sessionId()) && VesselPossessionAbility.releaseControlledSession(player);
	}

	/** Local server entry point used by command and return tests. */
	public static boolean releaseControlledSession(ServerPlayer owner) {
		if (owner == null) return false;
		if (AstralProjectionAbility.isActive(owner.getUUID())) return release(owner, new ReleasePayload(NO_SESSION));
		return VesselPossessionAbility.releaseControlledSession(owner);
	}

	public static void sendState(ServerPlayer owner, UUID sessionId, LivingEntity host) {
		INPUT_SEQUENCES.clear(owner.getUUID());
		if (!ServerPlayNetworking.canSend(owner, StatePayload.TYPE)) return;
		StatePayload state = StatePayload.snapshot(sessionId, host);
		LAST_SENT.put(owner.getUUID(), state);
		PowersPlayNetworking.send(owner, state);
	}

	/** The host's real inventory stays on the host. Only changed display fields are forwarded. */
	public static void syncLoadout(ServerPlayer owner, ServerPlayer host) {
		StatePayload previous = LAST_SENT.get(owner.getUUID());
		if (previous == null || previous.hostId() != host.getId() || !owns(owner, previous.sessionId())) return;
		StatePayload current = StatePayload.snapshot(previous.sessionId(), host);
		if (previous.equals(current)) return;
		LAST_SENT.put(owner.getUUID(), current);
		PowersPlayNetworking.send(owner, current);
	}

	public static void clearState(ServerPlayer owner) {
		INPUT_SEQUENCES.clear(owner.getUUID());
		LAST_SENT.remove(owner.getUUID());
		if (ServerPlayNetworking.canSend(owner, StatePayload.TYPE)) PowersPlayNetworking.send(owner, StatePayload.OFF);
	}

	public static void clearSequences() {
		INPUT_SEQUENCES.clearAll();
		LAST_SENT.clear();
	}
}
