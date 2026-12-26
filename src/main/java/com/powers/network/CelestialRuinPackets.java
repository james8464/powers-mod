package com.powers.network;

import com.powers.PowersMod;
import com.powers.diagnostics.ServerRuntimeMetrics;
import com.powers.fx.FxLodPolicy;
import com.powers.fx.FxLodScope;
import com.powers.fx.FxLodTier;
import com.powers.fx.FxShapeFamily;
import com.powers.spell.CelestialRuinRules;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Compact persistent-column and detonation cues; clients generate the large geometry locally. */
public final class CelestialRuinPackets {
	public enum Phase { BEGIN, SUSTAIN, DETONATE, END }

	public record Payload(Phase phase, double x, double y, double z, int age, FxLodTier lod, boolean dark)
			implements CustomPacketPayload {
		public static final Type<Payload> TYPE = new Type<>(PowersMod.id("celestial_ruin_fx"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC =
				StreamCodec.of(Payload::encode, Payload::decode);

		public Payload(Phase phase, double x, double y, double z, int age, FxLodTier lod) {
			this(phase, x, y, z, age, lod, false);
		}

		public Payload {
			java.util.Objects.requireNonNull(phase, "phase");
			java.util.Objects.requireNonNull(lod, "lod");
			if (lod == FxLodTier.HIDDEN) {
				throw new IllegalArgumentException("Hidden Celestial Ruin cues must not be sent");
			}
			if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
				throw new IllegalArgumentException("Celestial Ruin position must be finite");
			}
			age = Math.max(0, age);
		}

		private static void encode(RegistryFriendlyByteBuf buffer, Payload payload) {
			buffer.writeByte(payload.phase.ordinal());
			buffer.writeDouble(payload.x);
			buffer.writeDouble(payload.y);
			buffer.writeDouble(payload.z);
			// A complemented age encodes darkness even at tick zero. Existing
			// light cues retain their exact layout and old readers clamp negatives to zero.
			buffer.writeVarInt(payload.dark ? ~payload.age : payload.age);
			buffer.writeByte(payload.lod.networkId());
		}

		private static Payload decode(RegistryFriendlyByteBuf buffer) {
			int phase = Math.clamp(buffer.readUnsignedByte(), 0, Phase.values().length - 1);
			double x = buffer.readDouble();
			double y = buffer.readDouble();
			double z = buffer.readDouble();
			int age = buffer.readVarInt();
			return new Payload(Phase.values()[phase], x, y, z, age < 0 ? ~age : age,
					FxLodTier.fromNetworkId(buffer.readUnsignedByte()), age < 0);
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	private CelestialRuinPackets() {
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(Payload.TYPE, Payload.STREAM_CODEC);
	}

	public static void broadcast(ServerLevel level, Vec3 center, Phase phase, int age, boolean dark, int rank) {
		double range = CelestialRuinRules.damageRadius(rank);
		// A catastrophe can reach every connected player. Share immutable cues by tier.
		Payload[] cues = new Payload[FxLodTier.values().length];
		for (ServerPlayer player : level.players()) {
			double distanceSquared = player.position().distanceToSqr(center);
			if (distanceSquared > range * range || !ServerPlayNetworking.canSend(player, Payload.TYPE)) continue;
			// Inside this cast's expanded radius, retain the far tier beyond the default 6,000 blocks.
			double distance = Math.min(Math.sqrt(distanceSquared), FxLodScope.CATASTROPHIC.maximumRange());
			var lod = FxLodPolicy.decide(distance, 640,
					FxLodScope.CATASTROPHIC, FxShapeFamily.COLUMN);
			if (!lod.visible()) continue;
			int index = lod.tier().ordinal();
			if (cues[index] == null) {
				cues[index] = new Payload(phase, center.x, center.y, center.z, age, lod.tier(), dark);
			}
			PowersPlayNetworking.send(player, cues[index]);
			ServerRuntimeMetrics.recordPacket(level.getServer(), level.getServer().getTickCount());
		}
	}
}
