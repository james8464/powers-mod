package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.powers.spell.CelestialRuinRules;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.SplittableRandom;

/** Copies of the local surface rise in small clumps that split under tidal stress. */
public final class HeavenfallInfall {
	private static final int LANES = 52;
	private static final int LIMIT = 104;
	private static final BlockDisplayContext DISPLAY = BlockDisplayContext.create();
	private static final Flight[] FLIGHTS = new Flight[LANES];
	private static BlockPos anchor;
	private static long start;

	private record Flight(int cycle, BlockState state, Vec3 source, int pieces, double size,
			double twist, double tumble, double drift) {}

	private HeavenfallInfall() {}

	public static void initialize() {
		LevelRenderEvents.COLLECT_SUBMITS.register(HeavenfallInfall::render);
	}

	/** The chosen column owns the entire budget, irrespective of simultaneous casts. */
	private static void render(LevelSubmitContext context) {
		var client = Minecraft.getInstance();
		if (!ClientCelestialRuinFx.hasSky() || client.level == null || FxAccessibility.reducedMotion(client)) {
			reset();
			return;
		}
		Vec3 camera = context.levelState().cameraRenderState.pos;
		double time = client.level.getGameTime() + (double) client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		var sky = ClientCelestialRuinFx.sky(client.level.dimension(), camera, time);
		if (sky == null || sky.stage() != RitualSky.Stage.WARNING || sky.origin().lengthSqr() > 224 * 224) {
			reset();
			return;
		}
		Vec3 center = sky.origin().add(camera);
		var site = BlockPos.containing(center.add(1e-6, 1e-6, 1e-6));
		long born = Math.round(time - sky.age());
		if (!site.equals(anchor) || born != start) {
			reset();
			anchor = site;
			start = born;
		}
		double age = sky.age();
		double charge = RitualSky.smooth(age / CelestialRuinRules.COUNTDOWN_TICKS);
		double pressure = RitualSky.smooth((age - CelestialRuinRules.COUNTDOWN_TICKS + 170) / 170);
		double quality = FxAccessibility.effectScale(client) * (sky.origin().lengthSqr() > 150 * 150 ? 0.5 : 1);
		int lanes = (int) Math.ceil((13 + 23 * charge + 16 * pressure) * quality);
		int remaining = (int) (LIMIT * quality);
		var models = new IdentityHashMap<BlockState, BlockModelRenderState>();
		var resolver = new BlockModelResolver(client.getModelManager());
		PoseStack pose = new PoseStack();
		for (int i = 0; i < lanes && remaining > 0; i++) {
			int period = 86 + (i * 37 % 47);
			double clock = age + (i * 71 % period);
			int cycle = (int) (clock / period);
			double elapsed = clock - cycle * period;
			if (elapsed > age || elapsed >= period - 5) continue;
			Flight flight = FLIGHTS[i];
			if (flight == null || flight.cycle != cycle) {
				flight = sample(client.level, center, i, cycle, charge);
				FLIGHTS[i] = flight;
			}
			if (flight.state == null) continue;
			var model = models.computeIfAbsent(flight.state, state -> {
				var result = new BlockModelRenderState();
				resolver.update(result, state, DISPLAY);
				return result;
			});
			if (model.isEmpty()) continue;
			int pieces = Math.min(remaining, flight.pieces);
			draw(context, pose, model, flight, center, camera, elapsed / (period - 5), pieces, sky, pressure);
			remaining -= pieces;
		}
	}

	private static void reset() {
		if (anchor != null) Arrays.fill(FLIGHTS, null);
		anchor = null;
	}

	private static Flight sample(ClientLevel level, Vec3 center, int lane, int cycle, double charge) {
		var random = new SplittableRandom(anchor.asLong() ^ (lane * 31847L + cycle * 96857L));
		double angle = random.nextDouble(Math.TAU);
		double radius = random.nextDouble(10, 32 + 30 * charge);
		int x = (int) Math.floor(center.x + Math.cos(angle) * radius);
		int z = (int) Math.floor(center.z + Math.sin(angle) * radius);
		if (level.hasChunk(x >> 4, z >> 4)) {
			int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
			if (Math.abs(top - center.y) <= 54) {
				for (int y = top; y > top - 4 && y >= level.getMinY(); y--) {
					var pos = new BlockPos(x, y, z);
					var state = level.getBlockState(pos);
					if (state.hasBlockEntity() || !state.getFluidState().isEmpty()
							|| !state.isCollisionShapeFullBlock(level, pos)) continue;
					return new Flight(cycle, state, Vec3.atCenterOf(pos), random.nextInt(1, 4),
							random.nextDouble(0.58, 1.32), random.nextDouble(2.4, 6.8),
							random.nextDouble(-6, 6), random.nextDouble(-4, 4));
				}
			}
		}
		// Remember a miss until the next launch, including when the column is unloaded.
		return new Flight(cycle, null, Vec3.ZERO, 0, 0, 0, 0, 0);
	}

	private static void draw(LevelSubmitContext context, PoseStack pose, BlockModelRenderState model,
			Flight flight, Vec3 center, Vec3 camera, double t, int pieces, RitualSky sky, double pressure) {
		double pull = t * t;
		double spread = Math.sin(Math.PI * t);
		double yaw = flight.twist * pull * (sky.dark() ? -1 : 1);
		Vec3 radial = flight.source.subtract(center).multiply(1 - pull, 0, 1 - pull).yRot((float) yaw);
		double rise = (center.y + 87 + pressure * 32 - flight.source.y) * (0.18 * t + 0.82 * pull);
		double scale = sky.opacity() * RitualSky.smooth(t * 9) * RitualSky.smooth((1 - t) * 6);
		int light = LightCoordsUtil.pack((int) (7 + 8 * t), sky.dark() ? 6 : 15);
		for (int i = 0; i < pieces; i++) {
			double split = i == 0 ? 0 : (i == 1 ? 1 : -1) * (1 + 2.7 * spread);
			double x = center.x + radial.x + split * Math.cos(yaw) - camera.x;
			double y = flight.source.y + rise - i * 3.5 * spread - camera.y;
			double z = center.z + radial.z + flight.drift * spread + split * Math.sin(yaw) - camera.z;
			float size = (float) (scale * (i == 0 ? flight.size : 0.56 / i));
			if (size < 0.04 || x * x + y * y + z * z < 5) continue;
			pose.pushPose();
			pose.translate(x, y, z);
			pose.rotate(Axis.YP, (float) (yaw + split * t));
			pose.rotate(Axis.XP, (float) (flight.tumble * t * (i + 1)));
			pose.scale(size, size, size);
			pose.translate(-0.5, -0.5, -0.5);
			model.submit(pose, context.submitNodeCollector(), light, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}
