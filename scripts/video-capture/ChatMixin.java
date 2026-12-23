package com.powers.capture.mixin;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Filter the QA command transcript from the picture only. Preserve normal chat delivery and logs. */
@Mixin(ChatComponent.class)
abstract class ChatMixin {
	@Inject(method = "addMessageToDisplayQueue", at = @At("HEAD"), cancellable = true)
	private void powersCapture$filter(GuiMessage message, CallbackInfo ci) {
		if (!Boolean.getBoolean("powers.video.hideChat")) return;
		if (Boolean.getBoolean("powers.video.dialogue")) {
			String text = message.content().getString();
			if (text.startsWith("Shadow of ") || text.startsWith("Shadow dialogue ")
					|| text.contains("> shadow,")) return;
		}
		ci.cancel();
	}
}
