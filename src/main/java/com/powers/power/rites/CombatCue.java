package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.network.PowersPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** The server supplies exact endpoints. Dust, grip strands and the projected brand are reconstructed locally. */
public record CombatCue(Kind kind, int owner, boolean dark, Vec3 from, Vec3 to,
		float width, float height, int shape) implements CustomPacketPayload {
	public enum Kind { GAZE, GRIP, STORM, DUST, BRAND, REND, CRUSH, SKY, ARC, DIVE, IMPACT }

	public static final Type<CombatCue> TYPE = new Type<>(PowersMod.id("combat_rite_fx"));
	private static final StreamCodec<RegistryFriendlyByteBuf, CombatCue> CODEC = StreamCodec.of(
			(buf, cue) -> {
				buf.writeByte(cue.kind.ordinal()).writeInt(cue.owner).writeBoolean(cue.dark);
				write(buf, cue.from);
				write(buf, cue.to);
				buf.writeFloat(cue.width).writeFloat(cue.height).writeByte(cue.shape);
			},
			buf -> new CombatCue(kindAt(buf.readUnsignedByte()), buf.readInt(), buf.readBoolean(),
					read(buf), read(buf), buf.readFloat(), buf.readFloat(), buf.readUnsignedByte()));

	public CombatCue {
		if (kind == null || !(from.lengthSqr() < 2E15) || !(to.lengthSqr() < 2E15)
				|| !(width > 0 && width <= 5 && height > 0 && height <= 5)
				|| shape < 0 || shape > 7) throw new IllegalArgumentException("Invalid combat cue");
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
	}

	private static Kind kindAt(int i) {
		if (i >= Kind.values().length) throw new IllegalArgumentException("Invalid combat rite");
		return Kind.values()[i];
	}

	private static Vec3 read(RegistryFriendlyByteBuf buf) {
		return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}

	private static void write(RegistryFriendlyByteBuf buf, Vec3 pos) {
		buf.writeDouble(pos.x).writeDouble(pos.y).writeDouble(pos.z);
	}

	@Override
	public Type<CombatCue> type() {
		return TYPE;
	}

	void send(ServerPlayer caster) {
		boolean channel = kind == Kind.GAZE || kind == Kind.GRIP || kind == Kind.STORM
				|| kind == Kind.DIVE || kind == Kind.ARC;
		for (ServerPlayer viewer : ((ServerLevel) caster.level()).players()) {
			if (viewer != caster && (caster.isInvisible() && channel
					|| viewer.position().distanceToSqr(from) > 96 * 96)) continue;
			if (ServerPlayNetworking.canSend(viewer, TYPE)) PowersPlayNetworking.send(viewer, this);
		}
	}
}
