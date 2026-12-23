package com.powers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.PowersMod;
import com.powers.client.animation.CastingAvatarRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

/** Ink follows the skin UVs, including sleeve, jacket and hat, through every casting pose. */
public final class ShadowInfectionLayer<S extends AvatarRenderState, M extends PlayerModel>
		extends RenderLayer<S, M> {
	private static final Identifier INK = PowersMod.id("textures/entity/shadow_infection.png");
	private static final RenderStateDataKey<Boolean> PRIVATE = RenderStateDataKey.create();

	ShadowInfectionLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	static void initialize() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, layers, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) layers.register(new ShadowInfectionLayer<>(avatar));
		});
	}

	public static void extract(Avatar entity, AvatarRenderState state) {
		boolean apparition = entity instanceof ShadowRemotePlayer;
		state.setData(PRIVATE, apparition);
		if (!apparition) return;
		state.showHat = state.showJacket = true;
		state.showLeftSleeve = state.showRightSleeve = true;
		state.showLeftPants = state.showRightPants = true;
		state.showCape = false;
	}

	public static boolean infected(AvatarRenderState state) {
		return state instanceof CastingAvatarRenderState || state.getDataOrDefault(PRIVATE, false);
	}

	@Override
	public void submit(PoseStack stack, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
		if (!infected(state) || state.isInvisible || state.isInvisibleToPlayer || state.isSpectator) return;
		renderColoredCutoutModel(getParentModel(), INK, stack, collector, light, state, -1, 1);
	}
}
