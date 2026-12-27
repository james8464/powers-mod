package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.powers.client.AbilityGlyphRenderer;
import com.powers.client.ClientInteractionPreferences;
import com.powers.client.ClientPowerState;
import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.player.PlayerPowers;
import com.powers.power.Power;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Shared quick-wheel geometry, keyboard controls and pointer hit testing for crystals and weapons. */
abstract class CastingWheelScreen extends Screen {
	private static final Identifier SELECTION = Identifier.withDefaultNamespace("hud/hotbar_selection");
	private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
	private static final Identifier HIGHLIGHT = Identifier.withDefaultNamespace("widget/button_highlighted");
	private Segment[] segments = {};
	private int hovered = ArtifactWheelRules.NONE;
	private int focused = -1;
	private int lastMouseX = Integer.MIN_VALUE;
	private int lastMouseY = Integer.MIN_VALUE;
	private int headerY;
	private int headerWidth;
	private Component heading;
	private String instruction;
	private String centerText;
	private String alternateHint;
	private Power[] loadout;
	protected WheelSource source = WheelSource.PREVIEW;
	protected int openTicks;

	protected CastingWheelScreen(Component title) {
		super(title);
	}

	protected abstract int slots();
	protected abstract long revision();
	protected abstract int accent();
	protected abstract Component centerLabel();
	protected abstract Component hint();
	protected abstract Component name(int slot);
	protected abstract String glyph(int slot);
	protected String shortName(int slot, String full) {
		String id = glyph(slot);
		return id == null ? full : Component.translatableWithFallback("screen.powers.wheel.short." + id, full).getString();
	}
	protected void drawGlyph(GuiGraphicsExtractor graphics, int slot, int x, int y, int tint) {
		AbilityGlyphRenderer.draw(graphics, glyph(slot), x, y, tint);
	}
	protected abstract boolean selected(int slot);
	protected abstract void choose(int slot, boolean cast);
	protected abstract void center();
	protected void crouchCast(int slot) {}
	protected int color(int slot) { return accent(); }
	protected boolean quickCast() { return false; }
	protected String detail(int slot, String name) { return name; }
	protected int detailColor(int slot) { return 0xFFFFFFFF; }
	protected void drawStatus(GuiGraphicsExtractor graphics, int slot, int x, int y) {}

	@Override public boolean isPauseScreen() { return false; }
	@Override public void tick() {
		openTicks++;
		if (!available()) onClose();
	}

	protected final boolean available() {
		if (!source.available(minecraft, revision())) return false;
		if (loadout != null) {
			for (int i = 0; i < loadout.length; i++) {
				if (ClientPowerState.getPower(i) != loadout[i]) return false;
			}
		}
		return true;
	}
	@Override public void extractBackground(GuiGraphicsExtractor graphics) {
		graphics.fill(0, 0, width, height, 0x90080808);
	}

	@Override
	protected void init() {
		if (source != WheelSource.PREVIEW && loadout == null) {
			loadout = new Power[PlayerPowers.SLOT_COUNT];
			for (int i = 0; i < loadout.length; i++) loadout[i] = ClientPowerState.getPower(i);
		}
		var layout = ArtifactWheelRules.layout(width, height);
		hovered = ArtifactWheelRules.NONE;
		focused = -1;
		lastMouseX = Integer.MIN_VALUE;
		headerY = Math.max(2, height / 2 - layout.verticalGlyphRadius() - (quickCast() ? 64 : 56));
		instruction = shorten(hint().getString(), width - 28);
		centerText = shorten(centerLabel().getString(), 56);
		int labelWidth = layout.showSegmentNames() ? layout.nameWidth() : Math.min(58, layout.nameWidth());
		heading = title;
		headerWidth = Math.max(font.width(title), font.width(instruction));
		if (quickCast()) {
			alternateHint = shorten(Component.translatable("screen.powers.artifact.wheel.crouch").getString(), width - 28);
			headerWidth = Math.max(headerWidth, font.width(alternateHint));
		}
		segments = new Segment[slots()];
		for (int i = 0; i < segments.length; i++) {
			double angle = i * Math.PI * 2 / segments.length;
			int x = width / 2 + (int) Math.round(Math.sin(angle) * layout.glyphRadius());
			int y = height / 2 - (int) Math.round(Math.cos(angle) * layout.verticalGlyphRadius());
			String full = name(i).getString();
			String label = font.width(full) > labelWidth ? shorten(shortName(i, full), labelWidth) : full;
			if (selected(i) && !label.equals(full)) {
				Component current = Component.translatable("screen.powers.wheel.current", title, full);
				heading = font.width(current) <= width - 28 ? current : Component.literal(shorten(full, width - 28));
				headerWidth = Math.max(headerWidth, font.width(heading));
			}
			String detail = shorten(detail(i, full), width - 28);
			headerWidth = Math.max(headerWidth, font.width(detail));
			segments[i] = new Segment(x, y, Integer.toString(i + 1), label, (font.width(label) + 1) / 2 + 3, detail);
		}
		headerWidth += 20;
	}

	private String shorten(String value, int limit) {
		if (font.width(value) <= limit) return value;
		// Keep the distinguishing prefix, e.g. "Plains shelter" and "Desert shelter".
		return font.plainSubstrByWidth(value, limit - font.width("…")).stripTrailing() + "…";
	}

	private int targetAt(double x, double y) {
		if (x >= width / 2 - 31 && x < width / 2 + 31
				&& y >= height / 2 - 10 && y < height / 2 + 10) return ArtifactWheelRules.CENTER;
		// The outer portions of glyphs and their captions can extend beyond the radial sectors.
		for (int i = 0; i < segments.length; i++) {
			Segment segment = segments[i];
			double dx = x - segment.x();
			double dy = y - segment.y();
			if (Math.abs(dx) <= 12 && Math.abs(dy) <= 12
					|| Math.abs(dx) <= segment.halfWidth() && dy >= 12 && dy < 23) return i;
		}
		int target = ArtifactWheelRules.wheelTarget(width, height, x, y, segments.length);
		// Keep the gap around the visible Catalogue button inert.
		return quickCast() && target == ArtifactWheelRules.CENTER ? ArtifactWheelRules.NONE : target;
	}

	@Override
	public void mouseMoved(double x, double y) {
		int mx = (int) x;
		int my = (int) y;
		if (lastMouseX == mx && lastMouseY == my) return;
		boolean firstSample = lastMouseX == Integer.MIN_VALUE;
		lastMouseX = mx;
		lastMouseY = my;
		if (firstSample && focused >= 0) return;
		focused = -1;
		hovered = targetAt(mx, my);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int target = targetAt(event.x(), event.y());
		if (quickCast() && event.button() == 1 && target >= 0 && segments[target].iconAt(event.x(), event.y())) {
			crouchCast(target);
			return true;
		}
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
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
			int start = focused < 0 && event.hasShiftDown() ? 0 : focused;
			focused = Math.floorMod(start + (event.hasShiftDown() ? -1 : 1), slots());
			hovered = focused;
			return true;
		}
		if (PowersMenuChrome.enter(event)) {
			if (hovered >= 0) choose(hovered, false);
			else center();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		// Releasing the modifier after reverse keyboard navigation must never fire a spell.
		if (focused >= 0 && ArtifactWheelRules.isShift(event.key())) return true;
		// The cursor starts on Catalogue. Releasing the opening gesture is never a click.
		if (quickCast() && hovered == ArtifactWheelRules.CENTER && ArtifactWheelRules.isShift(event.key())) return true;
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
		// Also covers opening under a stationary pointer and returning from the catalogue.
		mouseMoved(graphics.mouseX(), graphics.mouseY());
		PowersMenuChrome.frame(graphics, cx - headerWidth / 2, headerY, headerWidth, quickCast() ? 44 : 34);
		if (quickCast()) graphics.centeredText(font, alternateHint, cx, headerY + 30, 0xFFCBCBCB);
		graphics.centeredText(font, hovered >= 0 ? title : heading, cx, headerY + 7, accent());
		graphics.centeredText(font, hovered >= 0 ? segments[hovered].detail() : instruction,
				cx, headerY + 19, hovered >= 0 ? detailColor(hovered) : 0xFFE0E0E0);
		for (int i = 0; i < segments.length; i++) {
			Segment segment = segments[i];
			int x = segment.x(), y = segment.y();
			boolean hover = hovered == i;
			int tint = hover ? 0xFFFFFFFF : color(i);
			PowersMenuChrome.slot(graphics, x - 8, y - 8);
			graphics.fill(x - 8, y - 8, x + 8, y + 8, hover ? 0xB0202020 : 0xEA101010);
			if (selected(i)) graphics.blitSprite(GuiPipeline.TEXTURED, SELECTION, x - 12, y - 12, 24, 23);
			if (hover) graphics.outline(x - 10, y - 10, 20, 20, 0xFFFFFFFF);
			drawGlyph(graphics, i, x, y, tint);
			graphics.text(font, segment.number(), x - 18, y - 10, tint, true);
			if (!segment.label().isBlank()) {
				graphics.fill(x - segment.halfWidth(), y + 12, x + segment.halfWidth(), y + 23, 0xEB080808);
				graphics.centeredText(font, segment.label(), x, y + 13, hover ? 0xFFFFFFFF : 0xFFE0E0E0);
			}
			drawStatus(graphics, i, x, y);
		}
		graphics.blitSprite(GuiPipeline.TEXTURED, hovered == ArtifactWheelRules.CENTER ? HIGHLIGHT : BUTTON,
				cx - 31, cy - 10, 62, 20);
		graphics.centeredText(font, centerText, cx, cy - 4, 0xFFFFFFFF);
	}

	private record Segment(int x, int y, String number, String label, int halfWidth, String detail) {
		boolean iconAt(double mx, double my) {
			return Math.abs(mx - x) <= 12 && Math.abs(my - y) <= 12;
		}
	}
}
