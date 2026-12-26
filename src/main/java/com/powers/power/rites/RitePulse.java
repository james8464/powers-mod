package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.network.PowersPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Owner-only activity bits. A missed end signal expires on the client. */
public record RitePulse(int mask, boolean dark) implements CustomPacketPayload {
	private static final Map<UUID, Integer> WATCHING = new HashMap<>();
	public static final Type<RitePulse> TYPE = new Type<>(PowersMod.id("rite_pulse"));
	private static final StreamCodec<RegistryFriendlyByteBuf, RitePulse> CODEC = StreamCodec.of(
			(buf, cue) -> buf.writeVarInt(cue.mask).writeBoolean(cue.dark),
			buf -> new RitePulse(buf.readVarInt(), buf.readBoolean()));

	public RitePulse {
		if (mask < 0 || mask >= (1 << Rite.DIAL.size())) throw new IllegalArgumentException("Invalid rite state");
	}

	@Override public Type<RitePulse> type() { return TYPE; }

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
	}

	private static int state(ServerPlayer player) {
		int bits = 0;
		if (CelestialRite.active(player)) bits |= bit(CelestialRite.holdingMoon(player) ? Rite.MOON : Rite.SUN);
		for (Rite rite : Rite.DIAL) {
			if (!rite.celestial() && (CombatRites.active(player, rite.key) || TemporalRites.active(player, rite.key)))
				bits |= bit(rite);
		}
		return bits;
	}

	public static int bit(Rite rite) { return 1 << rite.ordinal(); }

	static void sync(ServerPlayer player) {
		if (!ServerPlayNetworking.canSend(player, TYPE)) return;
		int bits = state(player);
		if (bits != 0) WATCHING.put(player.getUUID(), bits);
		else WATCHING.remove(player.getUUID());
		send(player, bits);
	}

	private static void send(ServerPlayer player, int bits) {
		PowersPlayNetworking.send(player, new RitePulse(bits, RiteCasting.darkAlignment(player)));
	}

	static void tick(MinecraftServer server) {
		if (WATCHING.isEmpty() || server.getTickCount() % 4 != 0) return;
		var it = WATCHING.entrySet().iterator();
		while (it.hasNext()) {
			var entry = it.next();
			var player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null) { it.remove(); continue; }
			int bits = state(player);
			if (entry.getValue() != bits || server.getTickCount() % 20 == 0) send(player, bits);
			if (bits == 0) it.remove();
			else entry.setValue(bits);
		}
	}

	static void clear(UUID id) { WATCHING.remove(id); }
	static void reset() { WATCHING.clear(); }
}
