package com.powers.mixin;

import com.powers.client.ClientActionRegistry;
import com.powers.item.MythicArtifactItem;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla auto-repeats use while held. These two rites require one press for each bolt. */
@Mixin(Minecraft.class)
public abstract class ConversionClickMixin {
	@Unique private boolean powers$boltHeld;

	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void powers$armBolt(CallbackInfo callback) {
		if (!((Minecraft)(Object) this).options.keyUse.isDown()) powers$boltHeld = false;
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void powers$singleBolt(CallbackInfo callback) {
		var client = (Minecraft)(Object) this;
		var player = client.player;
		if (player == null || player.isSpectator() || player.isShiftKeyDown()) return;
		var item = player.getMainHandItem().getItem();
		if (!(item instanceof MythicArtifactItem)) item = player.getOffhandItem().getItem();
		if (!(item instanceof MythicArtifactItem blade)) return;
		String key = ClientActionRegistry.artifactActionKey(blade.alignment());
		if (!key.equals("unique/darkness_infusion") && !key.equals("dominion/purification")) return;
		if (powers$boltHeld) callback.cancel();
		powers$boltHeld = client.options.keyUse.isDown();
	}
}
