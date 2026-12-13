package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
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

	static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x66000000);
		g.fill(x, y + 2, x + w, y + h - 2, 0xFF090910);
		g.fill(x + 2, y, x + w - 2, y + h, 0xFF090910);
		g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF494356);
		g.fill(x + 2, y + 2, x + w - 3, y + h - 3, 0xFF9489A8);
		g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFF211E2B);
		g.fill(x + 4, y + 4, x + w - 4, y + 25, 0xFF353040);
		g.fill(x + 4, y + 25, x + w - 4, y + 26, 0xFF100F16);
	}

	static void heading(GuiGraphicsExtractor g, Font font, Component title, int center, int y, int width) {
		g.fill(center - width / 2, y - 3, center + width / 2, y + 11, 0xF0171321);
		g.centeredText(font, font.plainSubstrByWidth(title.getString(), width - 8), center, y, 0xFFFFF2D2);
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
