package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.client.audio.ClientLayeredAudioMixer;
import com.powers.fx.ImpactFront;
import com.powers.magic.fx.MagicFxKind;
import com.powers.network.MagicFxPackets.MagicFxPayload;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** One depth-tested batch of intersecting wave fronts, shared by nearby major events. */
public final class ClientImpactFront {
	private static final int SIDES = 40;
	private static final double[] X = new double[SIDES + 1];
	private static final double[] Z = new double[SIDES + 1];
	private static final List<Wave> ACTIVE = new ArrayList<>(3);

	private ClientImpactFront() {}

	/** Precomputes the unit circle and registers the world render pass at startup. */
	public static void initialize() {
		for (int i = 0; i <= SIDES; i++) {
			X[i] = Math.cos(i * Math.PI * 2 / SIDES);
			Z[i] = Math.sin(i * Math.PI * 2 / SIDES);
		}
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientImpactFront::render);
	}

	static void accept(MagicFxPayload cue, Minecraft client) {
		if (cue.kind() != MagicFxKind.INTERACTION || client.player == null || client.level == null) return;
		ImpactFront shape = ImpactFront.forMotif(cue.motif());
		if (shape == null || ACTIVE.size() >= 3) return;
		Vec3 point = new Vec3(cue.x(), cue.y(), cue.z());
		if (client.player.distanceToSqr(point) > 96 * 96) return;
		for (Wave wave : ACTIVE) {
			if (wave.shape == shape && wave.center.distanceToSqr(point) < 16) return;
		}
		ACTIVE.add(new Wave(shape, point, cue.primaryColor(), cue.secondaryColor(),
				client.level.dimension(), client.level.getGameTime()));
	}

	static void tick(Minecraft client) {
		if (client.level == null || client.player == null) {
			reset();
			return;
		}
		for (int i = ACTIVE.size() - 1; i >= 0; i--) {
			Wave wave = ACTIVE.get(i);
			long age = client.level.getGameTime() - wave.start;
			if (age < 0 || age >= wave.shape.ticks || !client.level.dimension().equals(wave.dimension)) {
				ACTIVE.remove(i);
			} else if (!wave.echo && age >= (wave.shape.inward ? wave.shape.ticks - 5 : 6)) {
				wave.echo = true;
				ClientLayeredAudioMixer.playLocalCelestial(wave.center, 0.48F,
						wave.shape.inward ? 1.18F : 0.66F);
			}
		}
	}

	static void reset() {
		ACTIVE.clear();
	}

	private static void render(LevelSubmitContext context) {
		if (ACTIVE.isEmpty()) return;
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || FxAccessibility.reducedMotion(client)) return;
		var camera = context.levelState().cameraRenderState.pos;
		var dimension = client.level.dimension();
		double scale = FxAccessibility.effectScale(client);
		double time = (double) client.level.getGameTime() + client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		var waves = List.copyOf(ACTIVE);
		context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(),
				(ignored, consumer) -> {
			for (Wave wave : waves) {
				if (!dimension.equals(wave.dimension)) continue;
				double age = time - wave.start;
				int alpha = (int) (175 * scale * wave.shape.opacity(age));
				if (alpha <= 0) continue;
				Vec3 center = wave.center.subtract(camera).add(0, 0.65, 0);
				double distanceSquared = center.lengthSqr();
				if (distanceSquared > 96 * 96) continue;
				int stride = ImpactBand.stride(distanceSquared);
				for (int plane = 0; plane < 3; plane++) {
					ImpactBand band = ImpactBand.at(wave.shape, plane, age);
					double radius = band.radius();
					if (radius < 0.1) continue;
					int color = plane == 0 ? wave.primary : wave.secondary;
					int argb = alpha << 24 | color & 0xffffff;
					double outer = radius + Math.min(0.36, 0.065 + radius * 0.013);
					for (int i = 0; i < SIDES; i += stride) {
						for (int corner = 0; corner < 4; corner++) {
							int j = i + (corner >= 2 ? stride : 0);
							double r = corner == 1 || corner == 2 ? outer : radius;
							double x = X[j] * r, z = Z[j] * r;
							double y = band.lift() + x * band.tilt();
							consumer.addVertex((float) (center.x + x * band.widthScale()),
									(float) (center.y + y), (float) (center.z + z)).setColor(argb);
						}
					}
				}
			}
		});
	}

	private static final class Wave {
		final ImpactFront shape;
		final Vec3 center;
		final int primary, secondary;
		final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
		final long start;
		boolean echo;

		Wave(ImpactFront shape, Vec3 center, int primary, int secondary,
				net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, long start) {
			this.shape = shape;
			this.center = center;
			this.primary = primary;
			this.secondary = secondary;
			this.dimension = dimension;
			this.start = start;
		}
	}
}
