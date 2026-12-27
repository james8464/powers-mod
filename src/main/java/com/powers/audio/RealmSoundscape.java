package com.powers.audio;

import com.powers.player.SkillSystem;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Quiet, listener-specific incidents. Each scene stays anchored where the player first heard it. */
public final class RealmSoundscape {
	private static final Map<UUID, Voice> VOICES = new HashMap<>();

	private RealmSoundscape() {}

	enum Cue { STEP, CREAK, PULSE, WHISPER, RATTLE, BREATH, FONT, CHIME, CRYSTAL, HUM, VAULT, BELLS, CHORUS, AIR }

	record Beat(int delay, Cue cue, double side, double forward, double height, float gain, float pitch) {}

	enum Scene {
		FOOTFALLS(new Beat(0, Cue.STEP, 4, -7, 0, .66f, .72f),
				new Beat(15, Cue.STEP, 2, -5, 0, .56f, .66f),
				new Beat(25, Cue.STEP, 1, -3, 0, .46f, .62f),
				new Beat(55, Cue.WHISPER, -1, -1, 1.5, .23f, .81f)),
		GATE(new Beat(0, Cue.CREAK, -6, -2, 1, .43f, .55f),
				new Beat(20, Cue.RATTLE, -4, -3, .5, .32f, .59f),
				new Beat(45, Cue.PULSE, 0, 0, .3, .26f, .78f)),
		VEIL(new Beat(0, Cue.BREATH, 3, 5, -2, .34f, .61f),
				new Beat(25, Cue.WHISPER, -3, -4, 1.7, .34f, .62f),
				new Beat(55, Cue.RATTLE, 2, -1, 0, .21f, .78f)),
		FONT(new Beat(0, Cue.FONT, -3, 2, 0, .46f, .82f),
				new Beat(20, Cue.CHIME, 2, 4, 2, .26f, 1.3f),
				new Beat(40, Cue.CRYSTAL, 5, 2, 4, .19f, 1.15f)),
		LANTERNS(new Beat(0, Cue.HUM, 3, 4, 3, .23f, 1.05f),
				new Beat(25, Cue.CHIME, -2, 3, 1.8, .33f, .91f)),
		ORCHARD(new Beat(0, Cue.AIR, 5, 3, 2, .25f, 1.23f),
				new Beat(15, Cue.CRYSTAL, -3, 2, 1, .19f, 1.5f)),
		COURT(new Beat(0, Cue.BELLS, 7, 5, 4, .62f, .69f),
				new Beat(25, Cue.CHORUS, -5, 4, 6, .37f, .8f),
				new Beat(55, Cue.BELLS, -7, -4, 3, .19f, .69f)),
		ARCHES(new Beat(0, Cue.VAULT, -4, 3, 6, .38f, .62f),
				new Beat(30, Cue.HUM, 4, 0, 3, .23f, .93f)),
		DAWN(new Beat(0, Cue.CHORUS, -2, 5, 5, .31f, 1.07f),
				new Beat(35, Cue.CHIME, 4, 2, 3, .27f, .69f)),
		INFECTION(new Beat(0, Cue.PULSE, 0, -1, 1, .14f, .7f),
				new Beat(20, Cue.WHISPER, 2, -1, 1.6, .15f, .77f));

		final List<Beat> beats;

		Scene(Beat... beats) {
			this.beats = List.of(beats);
		}
	}

	static Scene choose(RealmAtlas realm, int variant, boolean enclosed) {
		if (realm == null) return Scene.INFECTION;
		return switch (realm) {
			case DARK -> variant == 0 ? Scene.FOOTFALLS : (variant == 1) == enclosed ? Scene.GATE : Scene.VEIL;
			case BETWEEN -> variant == 0 ? Scene.FONT : (variant == 1) == enclosed ? Scene.LANTERNS : Scene.ORCHARD;
			case LIGHT -> variant == 0 ? Scene.COURT : (variant == 1) == enclosed ? Scene.ARCHES : Scene.DAWN;
		};
	}

	private static final class Voice {
		final RealmAtlas realm;
		final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
		long next;
		long started;
		Scene scene;
		Vec3 origin;
		Vec3 forward;
		int side;
		int beat;

		Voice(ServerPlayer player, RealmAtlas realm, long now) {
			this.realm = realm;
			dimension = player.level().dimension();
			next = now + (realm == null ? 700 : 20) + player.getRandom().nextInt(20);
		}
	}

	public static void forget(UUID owner) {
		VOICES.remove(owner);
	}

	public static void clear() {
		VOICES.clear();
	}

	/** Called on the existing five-tick player pass. No world scan between incidents. */
	public static void tick(ServerPlayer player) {
		ServerLevel level = player.level();
		RealmAtlas realm = RealmAtlas.of(level);
		if (!player.isAlive() || player.isSleeping() || player.isSpectator()
				|| realm == null && !SkillSystem.hasDarknessTag(player)) {
			forget(player.getUUID());
			return;
		}
		long now = level.getGameTime();
		Voice voice = VOICES.get(player.getUUID());
		if (voice == null || !voice.dimension.equals(level.dimension())) {
			VOICES.put(player.getUUID(), new Voice(player, realm, now));
			return;
		}
		if (now < voice.next) return;
		if (voice.scene == null || voice.beat >= voice.scene.beats.size()) {
			boolean enclosed = !level.canSeeSky(player.blockPosition());
			int variant = player.getRandom().nextInt(3);
			Scene scene = choose(realm, variant, enclosed);
			if (scene == voice.scene) scene = choose(realm, (variant + 1) % 3, enclosed);
			voice.scene = scene;
			voice.origin = player.position();
			voice.forward = Vec3.directionFromRotation(0, player.getYRot());
			voice.side = player.getRandom().nextBoolean() ? 1 : -1;
			voice.beat = 0;
			voice.started = now;
		}
		Beat beat = voice.scene.beats.get(voice.beat++);
		Vec3 point = origin(voice.origin, voice.forward, voice.side, beat);
		boolean sawSteps = voice.scene == Scene.FOOTFALLS && voice.beat > 1
				&& player.getLookAngle().dot(voice.forward) < -.5;
		if (sawSteps || player.distanceToSqr(voice.origin) > 16 * 16) {
			voice.beat = voice.scene.beats.size();
		} else if (player.distanceToSqr(point) < 15 * 15) {
			play(player, point, beat);
		}
		voice.next = voice.beat < voice.scene.beats.size()
				? voice.started + voice.scene.beats.get(voice.beat).delay
				: now + (realm == null ? 1_000 : realm == RealmAtlas.DARK ? 80 : 140) + player.getRandom().nextInt(realm == null ? 1_200 : realm == RealmAtlas.DARK ? 135 : 205);
	}

	static Vec3 origin(Vec3 start, Vec3 facing, int side, Beat beat) {
		double offset = side * beat.side;
		return start.add(facing.scale(beat.forward)).add(-facing.z * offset, beat.height, facing.x * offset);
	}

	private static void play(ServerPlayer player, Vec3 point, Beat beat) {
		LayeredAudioCue cue = switch (beat.cue) {
			case WHISPER -> LayeredAudioCue.DARK_WHISPER;
			case CRYSTAL -> LayeredAudioCue.CRYSTAL_RESONATE;
			case CHORUS -> LayeredAudioCue.LIGHT_CHORUS;
			case HUM -> LayeredAudioCue.RUNE_HUM;
			default -> null;
		};
		if (cue != null) {
			LayeredAudioService.privateCue(player, point, cue, beat.gain, beat.pitch);
			return;
		}
		if (beat.cue == Cue.STEP || beat.cue == Cue.CREAK || beat.cue == Cue.FONT) {
			if (material(player, point, beat) || beat.cue == Cue.STEP) return;
		}
		SoundEvent sound = switch (beat.cue) {
			case CREAK -> SoundEvents.CREAKING_TWITCH;
			case PULSE -> SoundEvents.WARDEN_HEARTBEAT;
			case RATTLE -> SoundEvents.SCULK_CLICKING;
			case BREATH -> SoundEvents.WARDEN_LISTENING;
			case FONT -> SoundEvents.CONDUIT_AMBIENT_SHORT;
			case CHIME -> SoundEvents.AMETHYST_BLOCK_CHIME;
			case AIR -> SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
			case VAULT -> SoundEvents.BEACON_AMBIENT;
			case BELLS -> SoundEvents.BELL_RESONATE;
			default -> null;
		};
		if (sound != null) send(player, point, beat, sound);
	}

	/** Sample only already loaded blocks. Footfalls use the floor's actual sound and stop at voids. */
	private static boolean material(ServerPlayer player, Vec3 point, Beat beat) {
		ServerLevel level = player.level();
		BlockPos base = BlockPos.containing(point);
		int span = beat.cue == Cue.STEP ? 0 : 2;
		for (int dx = -span; dx <= span; dx++) for (int dz = -span; dz <= span; dz++) {
			int x = base.getX() + dx, z = base.getZ() + dz;
			var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
			if (chunk == null) continue;
			for (int dy = 1; dy >= -3; dy--) {
				BlockPos pos = base.offset(dx, dy, dz);
				BlockState state = chunk.getBlockState(pos);
				if (state.isAir()) continue;
				SoundEvent sound = switch (beat.cue) {
					case STEP -> state.getSounds(level).stepSound().map(net.minecraft.core.Holder::value).orElse(null);
					case FONT -> state.is(Blocks.WATER) ? SoundEvents.WATER_AMBIENT : null;
					case CREAK -> state.is(BlockTags.WOODEN_DOORS) ? SoundEvents.WOODEN_DOOR_OPEN
							: state.is(Blocks.IRON_DOOR) ? SoundEvents.IRON_DOOR_OPEN
							: state.is(Blocks.CHEST) ? SoundEvents.CHEST_OPEN : null;
					default -> null;
				};
				if (sound == null) continue;
				send(player, Vec3.atCenterOf(pos), beat, sound);
				return true;
			}
		}
		return false;
	}

	/** Mark an exposure milestone with a heartbeat heard only by the affected player. */
	public static void exposurePulse(ServerPlayer player, float progress) {
		Beat pulse = new Beat(0, Cue.PULSE, 0, 0, 0, .33f + .22f * progress, .72f + .32f * progress);
		send(player, player.getEyePosition(), pulse, SoundEvents.WARDEN_HEARTBEAT);
	}

	private static void send(ServerPlayer player, Vec3 point, Beat beat, SoundEvent sound) {
		player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.AMBIENT, point.x, point.y, point.z, beat.gain, beat.pitch, player.getRandom().nextLong()));
	}
}
