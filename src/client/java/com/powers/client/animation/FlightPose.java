package com.powers.client.animation;

import com.powers.client.fx.FxAccessibility;
import com.powers.player.FlightPoseSync;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

/** Projects the tracked cruise band onto the rendered avatar only. */
public final class FlightPose {
	public static final RenderStateDataKey<Float> EXTENSION = RenderStateDataKey.create();

	private FlightPose() {}

	public static void extract(Avatar entity, AvatarRenderState state) {
		state.setData(EXTENSION, 0.0F);
		if (!(entity instanceof Player player) || player.getPose() != Pose.STANDING
				|| player.isPassenger() || player.isInvisible() || player.isSpectator()
				|| player.isInWater() || player.onGround() || state.isFallFlying) return;
		int band = FlightPoseSync.band(player);
		if (band <= 0) return;
		float t = Math.min(1.0F, band / 8.0F);
		float extension = t * t * (3 - 2 * t);
		if (FxAccessibility.reducedMotion(Minecraft.getInstance())) extension *= 0.45F;
		state.setData(EXTENSION, extension);
		state.isFallFlying = true;
		state.fallFlyingTimeInTicks = 10 * (float) Math.sqrt(extension);
		state.shouldApplyFlyingYRot = false;
		state.walkAnimationSpeed *= 1 - extension;
		state.xRot = Math.clamp(state.xRot, -25.0F, 25.0F);
	}
}
