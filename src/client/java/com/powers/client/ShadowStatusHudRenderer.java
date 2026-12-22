package com.powers.client;

import com.powers.companion.ShadowHudRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Contextual owner-only Shadow status rendered only while active or rebuilding. */
final class ShadowStatusHudRenderer {
	private ShadowStatusHudRenderer() {
	}

	static void render(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		var status = PrivateCompanionClient.ownerStatus();
		boolean owner = client.player != null && status != null
				&& status.ownerId().equals(client.player.getUUID());
		if (status == null || !ShadowHudRules.visible(owner,
				status.active(), status.recallTicks() > 0)) return;
		var label = status.active()
				? Component.translatable("hud.powers.shadow.status",
						Component.translatable("hud.powers.shadow.stance." + status.stance()),
						status.energy(), status.maximumEnergy())
				: Component.translatable("hud.powers.shadow.recall",
						(int) Math.ceil(status.recallTicks() / 20.0));
		if (client.getCameraEntity() instanceof com.powers.companion.ShadowCompanionEntity) {
			label = Component.translatable("hud.powers.shadow.sight", client.options.keyShift.getTranslatedKeyMessage());
		}
		int panel = ShadowHudRules.panelWidth(graphics.guiWidth(), client.font.width(label));
		int x = graphics.guiWidth() - panel - 9;
		int y = 9;
		int track = panel - 10;
		graphics.fill(x, y, x + panel, y + 29, 0xB0100C16);
		graphics.outline(x, y, panel, 29, 0xFF8B5AA0);
		graphics.text(client.font, client.font.plainSubstrByWidth(label.getString(), track),
				x + 5, y + (status.active() ? 5 : 10), 0xFFE2C7EA, false);
		if (status.active()) {
			int width = Math.clamp(Math.round((float) track * status.energy()
					/ Math.max(1, status.maximumEnergy())), 0, track);
			graphics.fill(x + 5, y + 18, x + 5 + track, y + 22, 0xFF241A2A);
			graphics.fill(x + 5, y + 18, x + 5 + width, y + 22,
					status.suppressed() ? 0xFFB35D72 : 0xFF8D58AE);
		}
	}
}
