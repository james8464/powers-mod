package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.network.PowersPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** One point and an age per second, including late observers. No per-comet entities. */
public record OrbitCue(int owner, boolean choir, Vec3 point, boolean dark, int age) implements CustomPacketPayload {
	public static final Type<OrbitCue> TYPE = new Type<>(PowersMod.id("orbit_arts_fx"));
	static final StreamCodec<RegistryFriendlyByteBuf, OrbitCue> CODEC = StreamCodec.of(
			(b, c) -> {
				b.writeVarInt(c.owner).writeBoolean(c.choir).writeDouble(c.point.x).writeDouble(c.point.y)
						.writeDouble(c.point.z).writeBoolean(c.dark).writeShort(c.age);
			}, b -> new OrbitCue(b.readVarInt(), b.readBoolean(),
					new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readBoolean(), b.readShort()));

	public OrbitCue {
		if (age < -7 || age > 160 || !(point.lengthSqr() < 2E15)) throw new IllegalArgumentException("Invalid orbit");
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
	}

	public static void send(ServerPlayer owner, Rite rite, Vec3 point, boolean dark, int age) {
		var cue = new OrbitCue(owner.getId(), rite == Rite.CHOIR, point, dark, age);
		for (var viewer : owner.level().players()) {
			if (viewer.position().distanceToSqr(point) <= 144 * 144 && ServerPlayNetworking.canSend(viewer, TYPE))
				PowersPlayNetworking.send(viewer, cue);
		}
	}

	@Override public Type<OrbitCue> type() { return TYPE; }
}
