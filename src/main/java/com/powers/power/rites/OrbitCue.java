package com.powers.power.rites;

import com.powers.PowersMod;
import com.powers.network.PowersPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Growth snapshots and one-shot events for confirmed terrain removals. */
public record OrbitCue(int owner, Vec3 point, boolean dark, int age, BlockPos source, int stateId)
		implements CustomPacketPayload {
	public static final int IMPLODE = -2, HIT = -3, DEBRIS = -4, HEAVENFALL = -5;
	public static final Type<OrbitCue> TYPE = new Type<>(PowersMod.id("orbit_arts_fx"));
	static final StreamCodec<RegistryFriendlyByteBuf, OrbitCue> CODEC = StreamCodec.of(
			(b, c) -> {
				b.writeVarInt(c.owner).writeBoolean(c.dark).writeShort(c.age);
				b.writeDouble(c.point.x).writeDouble(c.point.y).writeDouble(c.point.z);
				if (c.source != null) {
					b.writeBlockPos(c.source);
					b.writeVarInt(c.stateId);
				}
			}, b -> {
				int owner = b.readVarInt();
				boolean dark = b.readBoolean();
				int age = b.readShort();
				Vec3 p = new Vec3(b.readDouble(), b.readDouble(), b.readDouble());
				return new OrbitCue(owner, p, dark, age, age <= DEBRIS ? b.readBlockPos() : null,
						age <= DEBRIS ? b.readVarInt() : 0);
			});

	public OrbitCue {
		if (age < HEAVENFALL || age > OrbitMotion.MAX_AGE || !(point.lengthSqr() < 2E15)
				|| (age <= DEBRIS) != (source != null) || stateId < 0)
			throw new IllegalArgumentException("Invalid orbit");
	}

	public static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
	}

	public static void send(ServerPlayer owner, Rite rite, Vec3 point, boolean dark, int age) {
		broadcast(owner, new OrbitCue(owner.getId(), point, dark, age, null, 0));
	}

	static void debris(ServerPlayer owner, Vec3 center, boolean dark, BlockPos pos, BlockState state) {
		broadcast(owner, new OrbitCue(owner.getId(), center, dark, DEBRIS, pos.immutable(), Block.getId(state)));
	}

	public static void debrisTo(ServerPlayer owner, Vec3 center, boolean dark, BlockPos pos, BlockState state) {
		broadcast(owner, new OrbitCue(owner.getId(), center, dark, HEAVENFALL, pos.immutable(), Block.getId(state)));
	}

	private static void broadcast(ServerPlayer owner, OrbitCue cue) {
		for (var viewer : owner.level().players()) {
			boolean nearby = cue.age == HEAVENFALL ? viewer.position().distanceToSqr(Vec3.atCenterOf(cue.source)) <= 224 * 224
					: viewer.position().distanceToSqr(cue.point) <= 144 * 144;
			if (nearby && ServerPlayNetworking.canSend(viewer, TYPE)) PowersPlayNetworking.send(viewer, cue);
		}
	}

	@Override public Type<OrbitCue> type() { return TYPE; }
}
