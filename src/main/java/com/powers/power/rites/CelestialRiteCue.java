package com.powers.power.rites;

import com.powers.PowersMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** A phase change or occasional motion correction. All orbital geometry stays client-side. */
public record CelestialRiteCue(int entity, Phase phase, boolean moon, boolean dark,
		int age, Vec3 center, Vec3 direction) implements CustomPacketPayload {
	public enum Phase { DRAW, FLIGHT, IMPACT, FADE }

	public static final Type<CelestialRiteCue> TYPE = new Type<>(PowersMod.id("celestial_rite_fx"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CelestialRiteCue> STREAM_CODEC =
			StreamCodec.of(CelestialRiteCue::encode, CelestialRiteCue::decode);

	public CelestialRiteCue {
		if (phase == null || age < 0 || age > 300 || !Double.isFinite(center.lengthSqr())
				|| !(direction.lengthSqr() <= 1.01)) throw new IllegalArgumentException("Invalid orbit");
	}

	private static void encode(RegistryFriendlyByteBuf buf, CelestialRiteCue cue) {
		buf.writeVarInt(cue.entity);
		buf.writeByte(cue.phase.ordinal() | (cue.moon ? 4 : 0) | (cue.dark ? 8 : 0));
		buf.writeVarInt(cue.age);
		buf.writeDouble(cue.center.x);
		buf.writeDouble(cue.center.y);
		buf.writeDouble(cue.center.z);
		if (cue.phase == Phase.FLIGHT) {
			buf.writeFloat((float) cue.direction.x);
			buf.writeFloat((float) cue.direction.y);
			buf.writeFloat((float) cue.direction.z);
		}
	}

	private static CelestialRiteCue decode(RegistryFriendlyByteBuf buf) {
		int id = buf.readVarInt();
		int flags = buf.readUnsignedByte();
		Phase phase = Phase.values()[flags & 3];
		int age = buf.readVarInt();
		Vec3 point = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
		Vec3 direction = phase == Phase.FLIGHT
				? new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat()) : Vec3.ZERO;
		return new CelestialRiteCue(id, phase, (flags & 4) != 0, (flags & 8) != 0, age, point, direction);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
