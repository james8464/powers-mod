package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.powers.client.AbilityGlyphRenderer;
import com.powers.client.ClientInteractionPreferences;
import com.powers.item.artifact.ArtifactWheelRules;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Shared quick-wheel geometry, keyboard controls and pointer hit testing for crystals and weapons. */
abstract class CastingWheelScreen extends Screen {
	private int hovered = ArtifactWheelRules.NONE;
	private int focused = -1;
	private int lastMouseX;
	private int lastMouseY;
	protected int openTicks;

	protected CastingWheelScreen(Component title) {
		super(title);
	}

	protected abstract int slots();
	protected abstract int accent();
	protected abstract Component centerLabel();
	protected abstract Component hint();
	protected abstract Component name(int slot);
	protected abstract String glyph(int slot);
	protected void drawGlyph(GuiGraphicsExtractor graphics, int slot, int x, int y, int tint) {
		AbilityGlyphRenderer.draw(graphics, glyph(slot), x, y, tint);
	}
	protected abstract boolean selected(int slot);
	protected abstract void choose(int slot, boolean cast);
	protected abstract void center();
	protected int color(int slot) { return accent(); }
	protected boolean quickCast() { return false; }

	@Override public boolean isPauseScreen() { return false; }
	@Override public void tick() { openTicks++; }
	@Override public void extractBackground(GuiGraphicsExtractor graphics) {
		// Preserve orientation while making labels readable over combat, chat and bright realm skies.
		graphics.fill(0, 0, width, height, 0x7D070918);
	}

	private int targetAt(double x, double y) {
		return ArtifactWheelRules.wheelTarget(width, height, x, y, slots());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		int target = targetAt(event.x(), event.y());
		if (target == ArtifactWheelRules.CENTER) center();
		else if (target >= 0) choose(target, false);
		else return super.mouseClicked(event, doubleClick);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int slot = ArtifactWheelRules.numberSlot(event.key());
		if (slot >= 0 && slot < slots()) {
			choose(slot, false);
			return true;
		}
		if (event.key() == InputConstants.KEY_TAB && slots() > 0) {
			focused = (focused + 1) % slots();
			return true;
		}
		if (event.key() == InputConstants.KEY_RETURN) {
			if (focused >= 0) choose(focused, false);
			else center();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		var action = ArtifactWheelRules.releaseAction(quickCast() && ClientInteractionPreferences.releaseToCast(),
				event.key(), hovered);
		if (action == ArtifactWheelRules.ReleaseAction.NONE) return super.keyReleased(event);
		choose(hovered, action == ArtifactWheelRules.ReleaseAction.CAST);
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int cx = width / 2;
		int cy = height / 2;
		var layout = ArtifactWheelRules.layout(width, height);
		if (focused >= slots() || lastMouseX != graphics.mouseX() || lastMouseY != graphics.mouseY()) focused = -1;
		lastMouseX = graphics.mouseX();
		lastMouseY = graphics.mouseY();
		hovered = focused >= 0 ? focused : targetAt(lastMouseX, lastMouseY);
		int rx = layout.glyphRadius();
		int ry = layout.verticalGlyphRadius();
		for (int i = 0; i < 96; i++) {
			double angle = i * Math.PI / 48;
			int x = cx + (int) Math.round(Math.cos(angle) * rx);
			int y = cy + (int) Math.round(Math.sin(angle) * ry);
			graphics.fill(x, y, x + 1, y + 1, accent() & 0x00FFFFFF | 0x99000000);
		}
		for (int i = 0; i < slots(); i++) {
			double angle = i * Math.PI * 2 / slots();
			int x = cx + (int) Math.round(Math.sin(angle) * rx);
			int y = cy - (int) Math.round(Math.cos(angle) * ry);
			int tint = hovered == i ? 0xFFFFFFFF : color(i);
			graphics.fill(x - 13, y - 13, x + 13, y + 13,
					hovered == i || selected(i) ? tint : 0xB0404040);
			graphics.fill(x - 12, y - 12, x + 12, y + 12, hovered == i ? 0xFF383440 : 0xFF0D0D11);
			drawGlyph(graphics, i, x, y, tint);
			graphics.fill(x - 18, y - 16, x - 9, y - 5, 0xFF0D0D11);
			graphics.text(font, Integer.toString(i + 1), x - 16, y - 14, tint, true);
			drawStatus(graphics, i, x, y, layout, hovered == i);
		}
		graphics.fill(cx - 31, cy - 10, cx + 31, cy + 10,
				hovered == ArtifactWheelRules.CENTER ? accent() : 0xB0505050);
		graphics.fill(cx - 30, cy - 9, cx + 30, cy + 9, 0xFA0D0D11);
		graphics.centeredText(font, centerLabel(), cx, cy - 4, accent());
		int titleY = Math.max(5, cy - ry - 33);
		PowersMenuChrome.heading(graphics, font, title, cx, titleY, Math.min(width - 8, font.width(title) + 16));
		Component detail = hovered >= 0 ? name(hovered) : hint();
		PowersMenuChrome.heading(graphics, font, detail, cx, Math.min(height - 13, cy + ry + 36),
				Math.min(width - 8, font.width(detail) + 16));
	}

	protected void drawStatus(GuiGraphicsExtractor graphics, int slot, int x, int y,
			ArtifactWheelRules.Layout layout, boolean detail) {
		String full = name(slot).getString();
		String label = font.width(full) <= layout.nameWidth() ? full
				: ArtifactWheelRules.compactLabel(full, Math.max(4, layout.nameWidth() / 6));
		int halfWidth = (font.width(label) + 1) / 2 + 3;
		graphics.fill(x - halfWidth, y + 9, x + halfWidth, y + 20, 0xE0080808);
		graphics.centeredText(font, label, x, y + 10, detail ? 0xFFFFFFFF : 0xFFDDDDDD);
	}
}
