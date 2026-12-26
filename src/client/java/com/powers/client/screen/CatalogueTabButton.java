package com.powers.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Text tabs leave the icon grid as the only prominent content. */
final class CatalogueTabButton extends Button {
	private final Font font;
	private final String label;

	CatalogueTabButton(Font font, int x, int y, int width, Component label, Runnable select) {
		super(x, y, width, 18, label, ignored -> select.run(), DEFAULT_NARRATION);
		this.font = font;
		this.label = font.plainSubstrByWidth(label.getString(), width);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics) {
		boolean hover = isHovered() || isFocused();
		int x = getX(), y = getY();
		if (hover && active) graphics.fill(x, y, x + getWidth(), y + getHeight(), 0x55000000);
		if (!active) graphics.fill(x, y + 16, x + getWidth(), y + 18, 0xFFFFFFFF);
		graphics.centeredText(font, label, x + getWidth() / 2, y + 5, hover || !active ? 0xFFFFFFFF : 0xFFDDDDDD);
	}
}
