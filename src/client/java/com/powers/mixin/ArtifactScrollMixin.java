package com.powers.mixin;

import com.powers.item.MythicArtifactItem;
import com.powers.item.artifact.ArtifactScrollRules;
import com.powers.network.ShadowSwordPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import com.powers.client.screen.AstrolabeScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces hotbar scrolling only for an intentional crouch-held artifact gesture. */
@Mixin(MouseHandler.class)
public abstract class ArtifactScrollMixin {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void powers$grip(long window, MouseButtonInfo button, int action, CallbackInfo callback) {
		var mc = Minecraft.getInstance();
		if (window != mc.getWindow().handle() || action != 1 || !(button.isLeftMouse() || button.isRightMouse())) return;
		if (AstrolabeScreen.gripInput(mc, button.isLeftMouse() ? "crush" : "rend", false)) callback.cancel();
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void powers$cycleHeldArtifact(long window, double horizontal, double vertical,
			CallbackInfo callback) {
		Minecraft client = Minecraft.getInstance();
		if (window != client.getWindow().handle() || client.player == null) return;
		if (client.gui.screen() == null && client.gui.overlay() == null
				&& com.powers.client.VesselControlClient.scroll(vertical)) {
			callback.cancel();
			return;
		}
		if (vertical != 0 && AstrolabeScreen.gripInput(client, vertical > 0 ? "far" : "near", true)) {
			callback.cancel();
			return;
		}
		MythicArtifactItem artifact = heldArtifact(client.player.getMainHandItem());
		if (artifact == null) artifact = heldArtifact(client.player.getOffhandItem());
		boolean screenOpen = client.gui.screen() != null || client.gui.overlay() != null;
		if (!ArtifactScrollRules.shouldIntercept(screenOpen, client.player.isCrouching(),
				artifact != null, vertical)) return;
		int direction = ArtifactScrollRules.direction(vertical);
		if (direction == 0 || !ClientPlayNetworking.canSend(ShadowSwordPackets.CyclePayload.TYPE)) return;
		ClientPlayNetworking.send(new ShadowSwordPackets.CyclePayload(
				com.powers.client.ClientActionRegistry.revision(), artifact.alignment().serializedName(),
				com.powers.client.ClientActionRegistry.artifactActionKey(artifact.alignment()), direction));
		callback.cancel();
	}

	private static MythicArtifactItem heldArtifact(ItemStack stack) {
		return stack.getItem() instanceof MythicArtifactItem artifact ? artifact : null;
	}
}
