package com.powers.network;

import com.powers.PowersMod;
import com.powers.fx.CastPalette;
import com.powers.magic.MagicActionDefinition;
import com.powers.magic.fx.FxMotif;
import com.powers.magic.fx.MagicCastPresentation;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Eight private bytes describe the caster's hand effect, including for invisible players. */
public record InvocationCue(int rgb, int seed, int pattern) implements CustomPacketPayload {
	public static final Type<InvocationCue> TYPE = new Type<>(PowersMod.id("invocation_cue"));
	private static final StreamCodec<RegistryFriendlyByteBuf, InvocationCue> CODEC = StreamCodec.of(
			(buffer, cue) -> buffer.writeInt(cue.rgb | cue.pattern << 24).writeInt(cue.seed),
			buffer -> unpack(buffer.readInt(), buffer.readInt()));

	public InvocationCue {
		if ((rgb & 0xFF000000) != 0 || pattern < 0 || pattern > 5) throw new IllegalArgumentException("Invocation");
	}

	static InvocationCue unpack(int packed, int seed) {
		return new InvocationCue(packed & 0xFFFFFF, seed, packed >>> 24);
	}

	static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
	}

	/** A failed cast never requests the local release animation. Older clients may omit this channel. */
	public static void send(ServerPlayer player, MagicActionDefinition action, boolean corrupted) {
		if (MagicCastPresentation.vanillaLightning(action.id().value()) || !ServerPlayNetworking.canSend(player, TYPE)) return;
		var signature = action.signature();
		int pattern = switch (action.id().value()) {
			case "fireball" -> 0;
			case "chrono_stop", "time_freeze" -> 1;
			case "flight", "breezy_bash", "speed_burst", "super_speed", "time_shift" -> 2;
			case "ice_manipulation", "starfall", "size_morph", "size_shift" -> 3;
			case "plant_healing_acceleration", "life_bloom", "double_health" -> 4;
			case "dreamwalking", "vessel_possession", "astral_projection", "soul_link", "energy_drain" -> 5;
			default -> switch (FxMotif.fromCue(signature.motif())) {
				case ROOT -> 4;
				case TETHER, ECLIPSE -> 5;
				case FRACTURE, SHARD -> 3;
				case FORK, SPIRAL -> 2;
				default -> 0;
			};
		};
		ServerPlayNetworking.send(player, new InvocationCue(
				corrupted ? CastPalette.DARK : signature.primaryColor(), signature.glyphSeed(), pattern));
	}

	@Override
	public Type<InvocationCue> type() {
		return TYPE;
	}
}
