package com.powers.audio;

import com.powers.network.LayeredAudioPackets;
import com.powers.network.PowersPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Bounded server fan-out for one committed semantic magic sound. */
public final class LayeredAudioService {
	public static final int EVENT_SEQUENCE_BITS = 16;
	private static long lastEventId = -1;

	private LayeredAudioService() {
	}

	/** Emits to same-dimension payload-capable listeners inside the cue's authored far radius. */
	public static int emit(ServerLevel level, Vec3 origin, LayeredAudioCue cue,
			float gain, float pitch) {
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(origin, "origin");
		Objects.requireNonNull(cue, "cue");
		var payload = payload(level.getGameTime(), level.dimension().identifier(), origin, cue, gain, pitch);
		double radius = cue.profile().maximumRadius();
		double radiusSquared = radius * radius;
		var online = level.getServer().getPlayerList();
		int sent = 0;
		// The server thread owns this list. Read eye coordinates directly and resolve only nearby sessions.
		for (ServerPlayer player : level.players()) {
			if (player.level() != level
					|| origin.distanceToSqr(player.getX(), player.getEyeY(), player.getZ()) > radiusSquared
					|| online.getPlayer(player.getUUID()) != player
					|| !ServerPlayNetworking.canSend(player, LayeredAudioPackets.Payload.TYPE)) continue;
			PowersPlayNetworking.send(player, payload);
			sent++;
		}
		return sent;
	}

	/** A listener's private incident must not multiply as a party grows. */
	public static void privateCue(ServerPlayer player, Vec3 origin, LayeredAudioCue cue, float gain, float pitch) {
		if (!ServerPlayNetworking.canSend(player, LayeredAudioPackets.Payload.TYPE)
				|| Math.abs(origin.x) > LayeredAudioPackets.MAX_WORLD_COORDINATE
				|| Math.abs(origin.z) > LayeredAudioPackets.MAX_WORLD_COORDINATE) return;
		long now = player.level().getGameTime();
		PowersPlayNetworking.send(player, new LayeredAudioPackets.Payload(nextEventId(now), cue,
				player.level().dimension().identifier(), origin.x, origin.y, origin.z, gain, pitch, now));
	}

	/** Testable policy seam; each accepted observer receives exactly one immutable payload. */
	public static int deliver(RuntimeAccess runtime, Vec3 origin, LayeredAudioCue cue,
			float gain, float pitch) {
		Objects.requireNonNull(runtime, "runtime");
		Objects.requireNonNull(origin, "origin");
		Objects.requireNonNull(cue, "cue");
		var payload = payload(runtime.gameTime(), runtime.dimension(), origin, cue, gain, pitch);
		double radius = cue.profile().maximumRadius();
		double radiusSquared = radius * radius;
		int sent = 0;
		for (Observer observer : runtime.observers()) {
			if (!payload.dimension().equals(observer.dimension())
					|| observer.distanceSquared(origin) > radiusSquared
					|| !runtime.canSend(observer.player())) continue;
			runtime.send(observer.player(), payload);
			sent++;
		}
		return sent;
	}

	private static LayeredAudioPackets.Payload payload(long gameTime, Identifier dimension, Vec3 origin,
			LayeredAudioCue cue, float gain, float pitch) {
		long eventId = nextEventId(gameTime);
		Objects.requireNonNull(dimension, "dimension");
		float payloadGain = Float.isFinite(gain) ? Math.min(gain, 4.0F) : gain;
		return new LayeredAudioPackets.Payload(eventId, cue, dimension,
				origin.x, origin.y, origin.z, payloadGain, pitch, gameTime);
	}

	private static synchronized long nextEventId(long gameTime) {
		if (gameTime < 0 || gameTime > (Long.MAX_VALUE >>> EVENT_SEQUENCE_BITS)) {
			throw new IllegalArgumentException("Invalid layered audio game time");
		}
		// A stopped world clock can carry more than 65,536 cues. Borrow subsequent IDs
		// and keep the actual world time in emittedGameTime for the client's age check.
		long base = gameTime << EVENT_SEQUENCE_BITS;
		// Dimensions can have different clocks. Rewinding the sequence when another
		// dimension emits an earlier timestamp causes duplicate IDs on return.
		if (lastEventId == Long.MAX_VALUE) lastEventId = -1;
		lastEventId = Math.max(base, lastEventId + 1);
		return lastEventId;
	}

	public record Observer(UUID player, Identifier dimension, double eyeX, double eyeY, double eyeZ) {
		public Observer {
			Objects.requireNonNull(player, "player");
			Objects.requireNonNull(dimension, "dimension");
			if (!Double.isFinite(eyeX) || !Double.isFinite(eyeY) || !Double.isFinite(eyeZ)) {
				throw new IllegalArgumentException("Observer eye position must be finite");
			}
		}

		private double distanceSquared(Vec3 origin) {
			return origin.distanceToSqr(eyeX, eyeY, eyeZ);
		}
	}

	public interface RuntimeAccess {
		long gameTime();
		Identifier dimension();
		List<Observer> observers();
		boolean canSend(UUID observer);
		void send(UUID observer, LayeredAudioPackets.Payload payload);
	}
}
