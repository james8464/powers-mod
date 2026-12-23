package com.powers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.powers.item.CrystalItem;
import com.powers.item.GrimoireItem;
import com.powers.item.ImportedArtifactItem;
import com.powers.item.MythicArtifactItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;

/** Keep the fire warning below the reticle while aiming a magical implement. */
@Mixin(ScreenEffectRenderer.class)
abstract class CastingFireOverlayMixin {
	@WrapOperation(method = "submit", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
	private void powers$lowerFire(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite,
			Operation<Void> original) {
		var client = Minecraft.getInstance();
		var player = client.player;
		if (player == null || client.getCameraEntity() != player
				|| !(powers$focus(player.getMainHandItem()) || powers$focus(player.getOffhandItem()))) {
			original.call(pose, collector, sprite);
			return;
		}
		pose.pushPose();
		try {
			pose.translate(0F, -.28F, 0F);
			original.call(pose, collector, sprite);
		} finally {
			pose.popPose();
		}
	}

	@Unique
	private static boolean powers$focus(ItemStack stack) {
		var item = stack.getItem();
		return item instanceof CrystalItem || item instanceof GrimoireItem
				|| item instanceof MythicArtifactItem || item instanceof ImportedArtifactItem;
	}
}
