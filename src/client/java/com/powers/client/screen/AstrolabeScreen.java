package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.powers.client.ClientPowerState;
import com.powers.client.PowersClient;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RitePulse;
import com.powers.client.fx.FxAccessibility;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** An unpaused star chart. Looking at a glyph never fires a destructive cast. */
public final class AstrolabeScreen extends Screen {
	private static final int GOLD = 0xffe9c88a;
	private static final int INK = 0xff0c111d;
	private static Rite bound, held;
	private static KeyMapping heldKey;
	private static int heldTicks, pickTicks, lastWheel;
	private static int active;
	private static int ttl;
	private static boolean dark;
	private static int showBound;
	private int focus = bound == null ? 0 : bound.ordinal();
	private int age;
	private int cx, cy, radius;
	private int lastX = Integer.MIN_VALUE, lastY;
	private boolean mouse;

	public AstrolabeScreen() {
		super(Component.literal("The Astrolabe"));
	}

	public static void receive(RitePulse cue) {
		active = cue.mask();
		dark = cue.dark();
		ttl = 45;
	}

	public static void reset() {
		active = ttl = showBound = 0;
		bound = held = null;
		heldTicks = pickTicks = lastWheel = 0;
		dark = false;
	}

	public static int activeRites() { return active; }
	public static boolean darkLens() { return active == 0 ? ClientPowerState.darkness() : dark; }

	/** Active casts survive switching the dial. Mark only those available for a second tap. */
	public static void hud(GuiGraphicsExtractor g, Minecraft mc) {
		if (mc.gui.screen() != null || mc.player.isSpectator()) return;
		if (active == 0 && showBound <= 0) return;
		int y = mc.getWindow().getGuiScaledHeight() / 2;
		int x = 17;
		for (var rite : Rite.DIAL) {
			boolean live = (active & RitePulse.bit(rite)) != 0;
			if (!live && !(showBound > 0 && rite == bound)) continue;
			seal(g, x, y, 11, live ? rite.color : 0xff938a80);
			seal(g, x, y, 10, INK);
			RiteGlyph.draw(g, rite, x, y, rite.color);
			if (bound == rite) g.centeredText(mc.font, PowersClient.riteKey.getTranslatedKeyMessage(), x, y + 12, GOLD);
			y += 34;
			if (y > mc.getWindow().getGuiScaledHeight() - 26) {
				x += 28;
				y = mc.getWindow().getGuiScaledHeight() / 2;
			}
		}
	}

	public static void handleKeys(Minecraft client) {
		if (ttl > 0 && --ttl == 0) active = 0;
		if (showBound > 0) showBound--;
		if (client.player != null && !client.player.isAlive()) active = 0;
		if (client.player == null || client.getConnection() == null) bound = null;
		if (client.player == null || client.gui.screen() != null || !client.player.isAlive()) {
			held = null;
			pickTicks = 0;
			return;
		}
		// Keep vanilla pick-block on tap. Holding it opens the dial.
		if (!client.options.keyPickItem.isDown()) pickTicks = 0;
		else if (++pickTicks == 7) client.gui.setScreen(new AstrolabeScreen());
		while (PowersClient.astrolabeKey.consumeClick()) {
			if (client.gui.screen() == null) client.gui.setScreen(new AstrolabeScreen());
		}
		while (PowersClient.riteKey.consumeClick()) {
			if (client.gui.screen() != null || held != null) continue;
			if (bound == null) client.gui.setScreen(new AstrolabeScreen());
			else begin(client, bound, PowersClient.riteKey);
		}
		for (var rite : Rite.DIAL) {
			var shortcut = PowersClient.directRites.get(rite);
			while (shortcut.consumeClick()) {
				if (client.gui.screen() == null && held == null) begin(client, rite, shortcut);
			}
		}
		if (held == null) return;
		if (heldKey.isDown()) {
			heldTicks++;
		} else {
			if (heldTicks >= 5) {
				send(client, "release " + held.key);
			}
			held = null;
		}
	}

	private static void begin(Minecraft client, Rite rite, KeyMapping key) {
		boolean live = (active & RitePulse.bit(rite)) != 0;
		if (!live && rite.channelled()) {
			heldKey = key;
			held = rite;
			heldTicks = 0;
		}
		send(client, rite.key);
	}

	private static void send(Minecraft client, String action) {
		client.player.connection.sendCommand("powers rite " + action);
	}

	/** Only capture mouse controls while the server acknowledges the held grip. */
	public static boolean gripInput(Minecraft client, String action, boolean wheel) {
		if (client.player == null || client.gui.screen() != null || client.gui.overlay() != null
				|| held != Rite.GRIP || (active & RitePulse.bit(Rite.GRIP)) == 0) return false;
		int tick = client.player.tickCount;
		if (wheel) {
			if (lastWheel <= tick && tick - lastWheel < 4) return true;
			lastWheel = tick;
		} else held = null;
		send(client, action);
		return true;
	}

	@Override public boolean isPauseScreen() { return false; }
	@Override public void tick() { age++; }

	@Override
	protected void init() {
		cx = width / 2;
		cy = height / 2 - 2;
		radius = Math.clamp(Math.min((height - 88) / 2, (width - 60) / 2), 65, 117);
	}

	private static double angle(int i) { return Math.TAU * i / Rite.DIAL.size(); }
	private int x(int i) { return cx + (int) Math.round(radius * Math.sin(angle(i))); }
	private int y(int i) { return cy - (int) Math.round(radius * Math.cos(angle(i))); }

	private int slot(double mx, double my) {
		int best = -1;
		double distance = 18 * 18;
		for (int i = 0; i < Rite.DIAL.size(); i++) {
			double dx = mx - x(i), dy = my - y(i);
			double d = dx * dx + dy * dy;
			if (d < distance) { best = i; distance = d; }
		}
		return best;
	}

	private void select(int slot) {
		bound = Rite.DIAL.get(slot);
		showBound = 70;
		onClose();
		if (minecraft.player != null) {
			var line = Component.literal(bound.title + "   /   ").withColor(bound.color & 0xffffff)
					.append(PowersClient.riteKey.getTranslatedKeyMessage()).append(" to cast");
			minecraft.player.sendOverlayMessage(line);
			minecraft.getNarrator().saySystemNow(line);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int hit = slot(event.x(), event.y());
		if (event.button() != 0 || hit < 0) return super.mouseClicked(event, doubleClick);
		select(hit);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		switch (event.key()) {
			case InputConstants.KEY_TAB, InputConstants.KEY_RIGHT, InputConstants.KEY_DOWN -> focus++;
			case InputConstants.KEY_LEFT, InputConstants.KEY_UP -> focus--;
			case InputConstants.KEY_RETURN, InputConstants.KEY_SPACE -> { select(focus); return true; }
			default -> { return super.keyPressed(event); }
		}
		mouse = false;
		focus = Math.floorMod(focus, Rite.DIAL.size());
		var rite = Rite.DIAL.get(focus);
		minecraft.getNarrator().saySystemNow(Component.literal(rite.title + ". " + rite.hint));
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, 0xe5060a12);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		int mx = g.mouseX(), my = g.mouseY();
		if (mx != lastX || my != lastY) mouse = true;
		lastX = mx;
		lastY = my;
		int hover = mouse ? slot(mx, my) : -1;
		if (hover >= 0) focus = hover;
		var rite = Rite.DIAL.get(focus);
		int gold = ClientPowerState.darkness() ? 0xffc1bfba : GOLD;
		int accent = rite.color;
		double time = FxAccessibility.reducedMotion(minecraft) ? 0 : age * 0.034;
		int n = Rite.DIAL.size();

		// Two independently precessing bands. The astrolabe itself never moves under the pointer.
		for (int i = 0; i < 144; i++) {
			double a = Math.TAU * i / 144;
			dot(g, a + time * 0.15, radius + 19, i % 6 == 0 ? gold : 0x606e859e, i % 12 == 0 ? 2 : 1);
			if (i % 3 == 0) dot(g, a - time * 0.32, radius - 19, 0x99748397, 1);
			if (i % 8 == 0) dot(g, a + time * 0.08, radius + 23, 0x886b8194, 1);
		}
		for (int i = 0; i < n; i++) {
			RiteGlyph.line(g, x(i), y(i), x(i+1), y(i+1), 0xff84714d);
			RiteGlyph.line(g, x(i), y(i), x(i+3), y(i+3), 0x304c7796);
		}
		for (int i = 0; i < n; i++) {
			var item = Rite.DIAL.get(i);
			int x = x(i), y = y(i);
			boolean selected = i == focus;
			int tint = selected ? item.color : item == bound ? gold : 0xff596578;
			int r = selected ? 16 : 13;
			if (selected) seal(g, x, y, r + 3, item.color & 0xffffff | 0x38000000);
			seal(g, x, y, r, tint);
			seal(g, x, y, r - 1, INK);
			if (selected) seal(g, x, y, r - 2, item.color & 0xffffff | 0x28000000);
			RiteGlyph.draw(g, item, x, y, selected ? 0xffffffff : item.color);
			if ((active & RitePulse.bit(item)) != 0) {
				g.fill(x - 2, y - r - 2, x + 3, y - r + 1, item.color);
			}
			if (bound == item) g.fill(x - 2, y + 9, x + 3, y + 10, gold);
		}
		g.centeredText(font, "T H E   A S T R O L A B E", cx, Math.max(2, cy - radius - 34), gold);
		g.centeredText(font, rite.title, cx, cy - 31, accent);
		g.fill(cx - 25, cy - 18, cx + 26, cy - 17, 0xff586479);
		var lines = font.split(Component.literal(rite.hint), Math.max(78, radius * 2 - 61));
		int baseline = cy - 10;
		for (var line : lines) {
			g.text(font, line, cx - font.width(line) / 2, baseline, 0xffedf2f9, true);
			baseline += 10;
		}
		String data = (active & RitePulse.bit(rite)) != 0 ? (rite == Rite.HORIZON ? "Active   /   Strike with lightning" : "Active   /   Cast again") : "Rank " + rite.rank + "   /   " + rite.cost + " energy   /   " + rite.recovery + "s";
		g.centeredText(font, data, cx, cy + radius + 22, gold);
		var shortcut = PowersClient.directRites.get(rite);
		String key = (shortcut.isUnbound() ? PowersClient.riteKey : shortcut).getTranslatedKeyMessage().getString();
		g.centeredText(font, "Click or arrows + Enter to bind   ·   " + key + " to cast", cx, height - 11, 0xffc6d2df);
	}

	private void dot(GuiGraphicsExtractor g, double a, int d, int color, int size) {
		int x = cx + (int) Math.round(Math.sin(a) * d);
		int y = cy - (int) Math.round(Math.cos(a) * d);
		g.fill(x, y, x + size, y + size, color);
	}

	private static void seal(GuiGraphicsExtractor g, int x, int y, int r, int color) {
		int cut = r / 2;
		g.fill(x - r, y - cut, x + r + 1, y + cut + 1, color);
		for (int i = cut + 1; i <= r; i++) {
			int span = r + cut - i;
			g.fill(x - span, y - i, x + span + 1, y - i + 1, color);
			g.fill(x - span, y + i, x + span + 1, y + i + 1, color);
		}
	}
}
