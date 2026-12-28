package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.PowersSounds;
import com.powers.fx.CastPalette;
import com.powers.fx.HeatVision;
import com.powers.network.MagicFxPackets.BeamFxPayload;
import com.powers.power.abilities.EnergyBeamRules;
import com.powers.power.rites.CombatCue;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.powers.client.fx.ClientBeamRenderer.strip;

/** One renewable channel per caster. Aiming never leaves a fan of old beams behind. */
final class ClientHeatVision {
	private static final int LIMIT = 24;
	private static final int TTL = 3;
	private static final int FADE_TICKS = 2;
	private static final int REPLAY_CHECK_TICKS = 4;
	private static final Map<Integer, Cue> ACTIVE = new HashMap<>();

	private record Cue(ResourceKey<Level> dimension, long received, int age, int tint, Vec3 origin, Vec3 end, Burn burn) {}
	private record Frame(HeatVisionPath path, int tint, double brightness, boolean firing, double phase) {}

	private ClientHeatVision() {}

	// Each authoritative eye update renews one moving, positional loop. A lost
	// packet or an interrupted caster cannot leave it playing indefinitely.
	private static final class Burn extends AbstractTickableSoundInstance {
		private int quietTicks;
		private long lastPlaybackCheck = -REPLAY_CHECK_TICKS;

		Burn() {
			super(PowersSounds.SOLAR_BEAM, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
			looping = true;
			volume = .44F;
		}

		void renew(Minecraft client, Vec3 source) {
			x = source.x;
			y = source.y;
			z = source.z;
			quietTicks = 0;
			// The sound engine can drop a voice on reload. Count local ticks, not queued packets.
			long now = client.player.tickCount;
			if (!checkPlayback(now, lastPlaybackCheck)) return;
			lastPlaybackCheck = now;
			var sounds = client.getSoundManager();
			if (!sounds.isActive(this)) sounds.play(this);
		}

		void retire() {
			if (isStopped()) return;
			stop();
			Minecraft.getInstance().getSoundManager().stop(this);
		}

		@Override
		public void tick() {
			if (++quietTicks >= TTL + FADE_TICKS) stop();
			else if (quietTicks >= TTL) volume *= .5F;
			else volume = Math.min(.72F, volume + .17F);
		}
	}

	static boolean checkPlayback(long now, long last) {
		return now < last || now - last >= REPLAY_CHECK_TICKS;
	}

	// The picture expires at TTL. Keep its voice reachable until its two-tick fade ends.
	static boolean expired(long elapsed, boolean fading) {
		return elapsed < 0 || elapsed >= TTL + (fading ? FADE_TICKS : 0);
	}

	private static void retire(Cue cue) {
		if (cue.burn != null) cue.burn.retire();
	}

	static void reset() {
		ACTIVE.values().forEach(ClientHeatVision::retire);
		ACTIVE.clear();
	}

	static void tick(Minecraft client) {
		if (ACTIVE.isEmpty()) return;
		long now = client.level.getGameTime();
		ACTIVE.values().removeIf(cue -> {
			if (client.level.dimension().equals(cue.dimension)
					&& !expired(now - cue.received, cue.burn != null && !cue.burn.isStopped())) return false;
			retire(cue);
			return true;
		});
	}

	static void accept(Minecraft client, BeamFxPayload packet, Vec3 origin, Vec3 end) {
		int age = HeatVision.age(packet.eventId());
		update(client, HeatVision.caster(packet.eventId()), age, packet.color(), origin, end, age >= EnergyBeamRules.FOCUS_TICKS && HeatVision.burns(packet.color()));
	}

	static void emberEyes(Minecraft client, CombatCue cue) {
		// The sustained rite has no windup. Preserve its owner-only delivery while invisible.
		update(client, cue.owner(), EnergyBeamRules.FOCUS_TICKS, HeatVision.tint(cue.dark(), false), cue.from(), cue.to(), false);
	}

	private static void update(Minecraft client, int id, int age, int tint, Vec3 origin, Vec3 end, boolean burns) {
		if (origin.distanceToSqr(end) > 97 * 97) return;
		Cue previous = ACTIVE.get(id);
		if (previous != null && !previous.dimension.equals(client.level.dimension())) {
			retire(ACTIVE.remove(id));
			previous = null;
		}
		if (ACTIVE.size() >= LIMIT && previous == null) {
			if (client.player == null || client.player.getId() != id) return;
			retire(ACTIVE.remove(ACTIVE.keySet().iterator().next()));
		}
		// Ember Eyes can share the caster with Sunfire. Its visual packets must neither
		// refresh the burn nor orphan the loop the next Sunfire packet should reuse.
		Burn burn = previous == null ? null : previous.burn;
		if (burn != null && burn.isStopped()) burn = null;
		if (burns && client.player != null && client.player.distanceToSqr(origin) < 16 * 16) {
			if (burn == null) burn = new Burn();
			burn.renew(client, origin);
		}
		ACTIVE.put(id, new Cue(client.level.dimension(), client.level.getGameTime(), age, tint, origin, end, burn));
	}

	static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) return;
		double scale = FxAccessibility.effectScale(client);
		if (scale <= 0) return;
		boolean reduced = FxAccessibility.reducedMotion(client) || client.options.hideLightningFlash().get();
		var cameraState = context.levelState().cameraRenderState;
		Vec3 camera = cameraState.pos;
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		long now = client.level.getGameTime();
		var frames = new ArrayList<Frame>(ACTIVE.size());
		for (var entry : ACTIVE.entrySet()) {
			Cue cue = entry.getValue();
			if (!cue.dimension.equals(client.level.dimension())) continue;
			double elapsed = (now - cue.received) + partial;
			if (elapsed < 0 || elapsed >= TTL) continue;
			if (!(client.level.getEntity(entry.getKey()) instanceof Player player) || !player.isAlive()) continue;
			boolean first = client.getCameraEntity() == player && cameraState.isFirstPerson;
			Vec3 eye = first ? camera : player.getEyePosition(partial);
			if (eye.distanceToSqr(cue.origin) > 8 * 8 || eye.distanceToSqr(camera) > 160 * 160) continue;
			boolean firing = cue.age >= EnergyBeamRules.FOCUS_TICKS;
			if (first && !firing) continue;
			Vec3 contact = cue.end.subtract(camera);
			HeatVisionPath path;
			if (first) {
				var view = new CombatVision(new org.joml.Quaternionf(cameraState.orientation),
						1 / Math.max(.1f, Math.abs(cameraState.projectionMatrix.m00())),
						1 / Math.max(.1f, Math.abs(cameraState.projectionMatrix.m11())));
				path = HeatVisionPath.firstPerson(view, contact);
			} else {
				path = HeatVisionPath.thirdPerson(eye.subtract(camera), contact, player.getViewXRot(partial),
						player.getViewYRot(partial), player.getScale());
			}
			double focus = firing ? 1 : Math.min(1, .22 + .78 * (cue.age + elapsed) / EnergyBeamRules.FOCUS_TICKS);
			frames.add(new Frame(path, cue.tint, scale * focus * Math.min(1, TTL - elapsed), firing, (now % 14 + partial) / 14.0));
		}
		if (frames.isEmpty()) return;
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, vertices) -> {
					for (Frame frame : frames) {
						draw(vertices, frame, frame.path.left(), reduced);
						draw(vertices, frame, frame.path.right(), reduced);
					}
				});
	}

	private static void draw(VertexConsumer out, Frame frame, Vec3 eye, boolean reduced) {
		HeatVisionPath path = frame.path;
		boolean dark = CastPalette.isDark(frame.tint);
		int rim = dark ? 0x999999 : frame.tint;
		int core = dark ? CastPalette.INK : frame.tint == HeatVision.MENDING ? 0xECFFF7 : 0xFFF3CF;
		int glow = (int) (frame.brightness * 52) << 24 | rim;
		int edge = (int) (frame.brightness * (dark ? 160 : 218)) << 24 | rim;
		int hot = (int) (frame.brightness * 255) << 24 | core;
		if (!path.firstPerson()) {
			// A pair of glowing skin pixels, aligned to the head even when looking straight up.
			double pixel = path.scale() / 16;
			Vec3 offset = path.side().scale(pixel);
			if (!reduced) strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel, pixel, glow);
			offset = offset.scale(.85);
			strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel * .5, pixel * .5, edge);
			offset = offset.scale(.55);
			strip(out, eye.subtract(offset), eye.add(offset), path.up(), pixel * .3, pixel * .3, hot);
		}
		if (!frame.firing || !path.visibleRay()) return;
		Vec3 end = path.contact();
		Vec3 normal = end.cross(eye).normalize();
		if (normal.lengthSqr() < .5) normal = path.up();
		double a = path.startWidth();
		double b = path.endWidth();
		if (!reduced) {
			strip(out, eye, end, normal, a * 3.8, b * 2.8, (int) (frame.brightness * 24) << 24 | rim);
			strip(out, eye, end, normal, a * 2.1, b * 1.9, glow);
		}
		strip(out, eye, end, normal, a, b, edge);
		if (!reduced) {
			// A travelling crest, clipped to the server's contact. Keep the black channel legible on snow and stone.
			double progress = frame.phase * 1.28;
			double tail = path.along(eye, Math.max(0, progress - .28));
			double tip = path.along(eye, Math.min(1, progress));
			int crest = (int) (frame.brightness * 175) << 24 | (dark ? 0xEFEFEF : core);
			strip(out, eye.lerp(end, tail), eye.lerp(end, tip), normal,
					(a + (b - a) * tail) * .5, (a + (b - a) * tip) * 1.6, crest);
		}
		double width = dark ? .64 : .42;
		strip(out, eye, end, normal, a * width, b * width, hot);
	}
}
