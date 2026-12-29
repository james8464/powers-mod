package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.animation.CastingHand;
import com.powers.animation.CastingPose;
import com.powers.animation.CastingPoseEvent;
import com.powers.animation.CastingStyle;
import com.powers.network.CastingPosePackets;
import com.powers.network.PowersPlayNetworking;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A shared silhouette with a private gaze. No server mob, boss bar, damage or loot. */
final class BluffEcho {
	private static final Vec3 START = new Vec3(987.5, 128, -3458.5);
	private static final double SCALE = 5;
	private final ServerLevel level;
	private final int id;
	private final UUID uuid = UUID.randomUUID();
	private final ClientboundUpdateAttributesPacket size;
	private final Map<ServerPlayer, View> audience = new IdentityHashMap<>();
	private int frame;

	private static final class View {
		int frame;
		int age = -1;
	}

	BluffEcho(ServerLevel level) {
		this.level = level;
		id = level.getNextEntityId();
		var scale = new AttributeInstance(Attributes.SCALE, ignored -> {});
		scale.setBaseValue(SCALE);
		size = new ClientboundUpdateAttributesPacket(id, List.of(scale));
	}

	void update(List<ServerPlayer> viewers, int age) {
		frame++;
		double t = Math.clamp((age - 39) / 60.0, 0, 1);
		var feet = START.add(0, 0, -8 * t * t * (3 - 2 * t));
		for (var player : viewers) {
			if (player.level() != level || !player.isAlive() || player.isRemoved() || player.hasDisconnected()
					|| player.position().distanceToSqr(feet) > 96 * 96) continue;
			var view = audience.computeIfAbsent(player, ignored -> new View());
			view.frame = frame;
			if (view.age == age) continue;
			boolean entering = view.age < 0;
			view.age = age;
			if (entering || (age >= 40 && age <= 99 ? age % 3 == 0 : age % 10 == 0))
				face(player, feet, entering);
			if (age < 40) {
				if (entering) sound(player, feet, SoundEvents.WARDEN_EMERGE, .78F);
				if (age % 6 == 0) gather(player, feet, age, true);
			} else if (age == 99) sound(player, feet, SoundEvents.WARDEN_STEP, .56F);
			else if (age >= 120 && age < 480) {
				int beat = age % 120;
				if (entering || beat == 0) warn(player, view, age, beat);
				if (beat == 0) sound(player, feet, SoundEvents.WARDEN_HEARTBEAT, age < 240 ? .78F : 1.08F);
				if (beat == 88) sound(player, feet, SoundEvents.WARDEN_SONIC_CHARGE, .92F);
				if (beat % (beat < 80 ? 8 : 4) == 0) gather(player, feet, beat, false);
			}
		}
		audience.entrySet().removeIf(entry -> {
			if (entry.getValue().frame == frame) return false;
			dismiss(entry.getKey());
			return true;
		});
	}

	private void face(ServerPlayer player, Vec3 feet, boolean entering) {
		var delta = player.getEyePosition().subtract(feet.add(0, 1.62 * SCALE, 0));
		float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
		float pitch = (float) Math.clamp(-Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())), -35, 40);
		if (entering) {
			player.connection.send(new ClientboundAddEntityPacket(id, uuid, feet.x, feet.y, feet.z,
					pitch, yaw, PowersEntities.FIRST_VESSEL, 0, Vec3.ZERO, yaw));
			player.connection.send(size);
		} else player.connection.send(new ClientboundEntityPositionSyncPacket(id, PositionPath.of(feet),
				yaw, pitch, yaw, true));
	}

	// Late arrivals see the same point in the channel. A delayed packet cannot cross a departure or rejoin.
	private void warn(ServerPlayer player, View view, int age, int beat) {
		long now = level.getGameTime();
		int elapsed = (int) Math.min(beat, now);
		var pose = new CastingPoseEvent(id, uuid, age + 1L, age < 240 ? CastingPose.CHANNEL : CastingPose.PROJECT,
				CastingStyle.FIRST_VESSEL, CastingHand.BOTH, now - elapsed, 120 - beat + elapsed);
		PowersPlayNetworking.sendGuarded(player, new CastingPosePackets.Payload(pose),
				current -> current == player && current.level() == level && audience.get(current) == view
						&& view.age < age - beat + 120, () -> {}, failure -> {});
	}

	// Black embers climb out of the rock, then gather between the raised hands as each warning closes.
	private static void gather(ServerPlayer player, Vec3 feet, int beat, boolean rising) {
		var forward = player.position().subtract(feet).multiply(1, 0, 1).normalize();
		var across = new Vec3(forward.z, 0, -forward.x);
		var focus = feet.add(forward.scale(rising ? 1 : 3.3)).add(0, rising ? 6.4 : 5.8, 0);
		double spread = rising ? 3.8 : 5 - 2.4 * beat / 120.0;
		for (int side : new int[]{-1, 1}) {
			var from = feet.add(across.scale(side * spread)).add(0, rising ? .2 : 6 + side * Math.sin(beat * .15), 0);
			var trail = new TrailParticleOption(focus, !rising && beat >= 100 ? 0xF8C575 : 0x141219,
					rising ? 16 : Math.min(12, 120 - beat));
			player.connection.send(new ClientboundLevelParticlesPacket(trail, true, false,
					from.x, from.y, from.z, .24F, .26F, .24F, 0, 3));
		}
	}

	private static void sound(ServerPlayer player, Vec3 feet, SoundEvent cue, float pitch) {
		// Preserve the bluff's bearing at both emplacements without extreme volume.
		var source = player.getEyePosition().lerp(feet.add(0, 5, 0), .09);
		player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(cue),
				SoundSource.HOSTILE, source.x, source.y, source.z, .86F, pitch, player.getRandom().nextLong()));
	}

	private void dismiss(ServerPlayer player) {
		if (!player.hasDisconnected()) player.connection.send(new ClientboundRemoveEntitiesPacket(id));
	}

	void clear() {
		audience.keySet().forEach(this::dismiss);
		audience.clear();
	}
}
