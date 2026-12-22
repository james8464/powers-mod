package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Shared pixel borders and recessed tracks in logical GUI coordinates. */
final class PowersMenuChrome {
	private PowersMenuChrome() {}

	static boolean enter(KeyEvent event) {
		return !event.repeat() && (event.key() == InputConstants.KEY_RETURN
				|| event.key() == InputConstants.KEY_NUMPADENTER);
	}

	private static final Identifier PANEL = Identifier.withDefaultNamespace("popup/background");
	private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");

	static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.blitSprite(GuiPipeline.TEXTURED, PANEL, x, y, w, h);
	}

	static void slot(GuiGraphicsExtractor g, int x, int y) {
		g.blitSprite(GuiPipeline.TEXTURED, SLOT, x - 1, y - 1, 18, 18);
	}

	static void title(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width) {
		g.centeredText(font, font.plainSubstrByWidth(text.getString(), width), x, y, 0xFFFFFFFF);
	}

	static void heading(GuiGraphicsExtractor g, Font font, Component title, int center, int y, int width) {
		g.fill(center - width / 2, y - 3, center + width / 2, y + 11, 0xB0000000);
		g.centeredText(font, font.plainSubstrByWidth(title.getString(), width - 8), center, y, 0xFFFFFFFF);
	}

	static void meter(GuiGraphicsExtractor g, int center, int y, int value, int capacity, int color) {
		int filled = capacity <= 0 ? 0 : (int) (200L * Math.clamp(value, 0, capacity) / capacity);
		g.fill(center - 101, y, center + 101, y + 6, 0xFF08080D);
		g.fill(center - 100, y + 1, center + 100, y + 5, 0xFF443F50);
		if (filled == 0) return;
		g.fill(center - 100, y + 1, center - 100 + filled, y + 5, color);
		g.fill(center - 100, y + 1, center - 100 + filled, y + 2, 0x66FFFFFF);
	}
}
