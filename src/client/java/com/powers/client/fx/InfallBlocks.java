package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.powers.power.rites.OrbitCue;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;

/** A server removal owns one tumbling model. Never display it while the original still occupies the cell. */
final class InfallBlocks {
	private static final BlockDisplayContext DISPLAY = BlockDisplayContext.create();
	private static final ArrayDeque<Flight> ACTIVE = new ArrayDeque<>();
	private record Flight(OrbitCue cue, long born, BlockState state, int duration, Vec3 delta,
			double turn, double spin, double lift) {}

	private InfallBlocks() {}

	private static long nextFracture;
	static void clear() { ACTIVE.clear(); nextFracture = 0; }
	static void tick(long now) {
		if (!ACTIVE.isEmpty()) ACTIVE.removeIf(f -> now - f.born >= f.duration);
	}

	static void accept(OrbitCue cue, long now) {
		var state = Block.stateById(cue.stateId());
		if (state.isAir() || state.hasBlockEntity()) return;
		if (ACTIVE.size() == 320) ACTIVE.removeFirst();
		Vec3 point = Vec3.atCenterOf(cue.source());
		Vec3 radial = point.subtract(cue.point());
		boolean orbit = cue.age() == OrbitCue.DEBRIS;
		// The low bits of a packed position are only its Y coordinate. Mix all
		// three axes so a flat roof does not lift and tumble as a single sheet.
		long seed = cue.source().asLong() * 0x9E3779B97F4A7C15L;
		double turn = (2.2 + 2.17 * (seed >>> 48) / 65535.0) * (cue.dark() ? -1 : 1);
		double spin = (4 + 7 * ((seed >>> 32) & 255) / 255.0) * ((seed & (1L << 43)) == 0 ? -1 : 1);
		double lift = Math.min(radial.length() * .38, orbit ? 1.5 : 4.5);
		ACTIVE.addLast(new Flight(cue, now, state, orbit ? 30 : 24, radial, turn, spin, lift));
		if (now < nextFracture) return;
		var client = Minecraft.getInstance();
		if (client.player == null || client.level == null) return;
		Vec3 ear = client.player.getEyePosition();
		Vec3 delta = point.subtract(ear);
		if (delta.lengthSqr() > 128 * 128 || !client.level.hasChunk(cue.source().getX() >> 4, cue.source().getZ() >> 4)) return;
		nextFracture = now + 4;
		state.getSounds(client.level).breakSound().ifPresent(sound -> {
			var at = ear.add(delta.normalize().scale(Math.min(delta.length(), 6)));
			float gain = (float) (.74 / (1 + delta.length() / 48));
			client.getSoundManager().play(new SimpleSoundInstance(sound, SoundSource.BLOCKS, gain,
					.68f, SoundInstance.createUnseededRandom(), BlockPos.containing(at)));
		});
		if (!FxAccessibility.reducedMotion(client) && FxAccessibility.effectScale(client) > 0) {
			var chip = new BlockParticleOption(ParticleTypes.BLOCK, state);
			for (int i = 0; i < 4; i++)
				client.level.addParticle(chip, point.x, point.y + .4, point.z, .11 * Math.cos(i * 1.57),
						.15, .11 * Math.sin(i * 1.57));
		}
	}

	static void render(LevelSubmitContext context, Minecraft client, double time, Vec3 camera, double alpha) {
		if (ACTIVE.isEmpty()) return;
		var models = new IdentityHashMap<BlockState, BlockModelRenderState>();
		var resolver = new BlockModelResolver(client.getModelManager());
		PoseStack pose = new PoseStack();
		int budget = (int) (160 * alpha);
		for (var f : ACTIVE) {
			var cue = f.cue;
			var source = cue.source();
			double t = (time - f.born) / f.duration;
			if (t < 0 || t >= 1 || !client.level.hasChunk(source.getX() >> 4, source.getZ() >> 4)
					|| client.level.getBlockState(source) == f.state) continue;
			double pull = t * (.32 + .68 * t);
			double yaw = f.turn * pull;
			double cos = Math.cos(yaw) * (1 - pull), sin = Math.sin(yaw) * (1 - pull);
			double x = f.delta.x * cos - f.delta.z * sin;
			double z = f.delta.z * cos + f.delta.x * sin;
			double y = f.delta.y * (1 - pull);
			if (cue.age() == OrbitCue.DEBRIS) {
				double plane = -.21 * x - .16 * z;
				y += (plane - y) * Math.sin(Math.PI * t * .5);
			}
			y += Math.sin(Math.PI * t) * f.lift;
			double clearance = Math.sqrt(x * x + y * y + z * z) - OrbitRenderer.debrisRadius(cue, time);
			if (clearance <= 0) continue;
			Vec3 p = cue.point().add(x, y, z);
			double distance = p.distanceToSqr(camera);
			if (distance < 2 || distance > 232 * 232) continue;
			var model = models.computeIfAbsent(f.state, state -> {
				var result = new BlockModelRenderState();
				resolver.update(result, state, DISPLAY);
				return result;
			});
			if (model.isEmpty()) continue;
			float size = (float) Math.min(1, Math.min(clearance, 4 * (1 - t)));
			pose.pushPose();
			pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
			pose.rotate(Axis.YP, (float) -yaw);
			pose.rotate(Axis.XP, (float) (t * f.spin));
			pose.scale(size, size, size);
			pose.translate(-.5, -.5, -.5);
			var cell = BlockPos.containing(p);
			int block = client.level.getBrightness(LightLayer.BLOCK, cell);
			int sky = client.level.getBrightness(LightLayer.SKY, cell);
			int glow = cue.dark() ? 0 : (int) (15 * pull);
			model.submit(pose, context.submitNodeCollector(), LightCoordsUtil.pack(Math.max(block, glow), sky),
					OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
			if (--budget <= 0) break;
		}
	}
}
