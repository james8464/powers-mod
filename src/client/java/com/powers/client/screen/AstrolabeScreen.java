package com.powers.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.powers.client.ClientPowerState;
import com.powers.client.PowersClient;
import com.powers.power.rites.Rite;
import com.powers.power.rites.RitePulse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** An unpaused instrument case. Looking at a glyph never fires a destructive cast. */
public final class AstrolabeScreen extends Screen {
	private static final int GOLD = 0xffe9c88a;
	// Real inventory models follow resource packs, the time of day and the player's dimension.
	private static final java.util.EnumMap<Rite, ItemStack> ICONS = new java.util.EnumMap<>(Rite.class);
	private static ItemStack icon(Rite rite) {
		return ICONS.computeIfAbsent(rite, r -> new ItemStack(switch (r) {
			case QUICKENING -> Items.CLOCK;
			case REWIND -> Items.RECOVERY_COMPASS;
			case REWRITE -> Items.CHERRY_SAPLING;
			case STILLSTRIDE -> Items.FEATHER;
			case STORMHEART -> Items.TRIDENT;
			case GRIP -> Items.LEAD;
			case GAZE -> Items.BLAZE_POWDER;
			case SUNDER -> Items.GUNPOWDER;
			case EFFIGY -> Items.INK_SAC;
			case HORIZON -> Items.NETHER_STAR;
			case SUNDERING -> Items.POINTED_DRIPSTONE;
			case RECLAIM -> Items.GRASS_BLOCK;
			case TREMOR -> Items.SCULK_SENSOR;
			case LODESTONE -> Items.LODESTONE;
			case REFUGE -> Items.BELL;
			case SILENCE -> Items.AMETHYST_BLOCK;
		}));
	}
	private static Rite bound, held;
	private static KeyMapping heldKey;
	private static int heldTicks, pickTicks, lastWheel;
	private static int active;
	private static int ttl;
	private static boolean dark;
	private static int showBound;
	private int focus = bound == null ? 0 : bound.ordinal();
	private int left, top;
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
		ICONS.clear();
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
			g.fill(x - 10, y - 10, x + 10, y + 10, 0x99000000);
			g.fill(x - 9, y + 9, x + 9, y + 10, live ? rite.color : 0xff938a80);
			g.item(icon(rite), x - 8, y - 8);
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
			if (held != null && heldTicks >= 5 && client.player != null && client.player.isAlive()
					&& client.getConnection() != null) send(client, "release " + held.key);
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
	private static final int WIDTH = 278, HEIGHT = 152, STEP = 24;

	@Override protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - HEIGHT) / 2;
	}

	private int x(int i) { return left + 14 + i % 4 * STEP; }
	private int y(int i) { return top + 27 + i / 4 * STEP; }

	private int slot(double mx, double my) {
		for (int i = 0; i < Rite.DIAL.size(); i++) {
			if (mx >= x(i)-3 && mx < x(i)+19 && my >= y(i)-3 && my < y(i)+19) return i;
		}
		return -1;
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
			case InputConstants.KEY_TAB -> focus += event.hasShiftDown() ? -1 : 1;
			case InputConstants.KEY_RIGHT -> focus++;
			case InputConstants.KEY_DOWN -> focus += 4;
			case InputConstants.KEY_LEFT -> focus--;
			case InputConstants.KEY_UP -> focus -= 4;
			case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER, InputConstants.KEY_SPACE -> { select(focus); return true; }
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
		g.fill(0, 0, width, height, 0x73000000);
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
		PowersMenuChrome.frame(g, left, top, WIDTH, HEIGHT);
		g.text(font, "The Astrolabe", left + 12, top + 10, 0xffffffff, true);
		int rank = minecraft.player != null && minecraft.player.isCreative() ? 10 : ClientPowerState.rankDepth();
		boolean live = (active & RitePulse.bit(rite)) != 0;
		boolean locked = !live && rank < rite.rank;
		String status = live ? "Active" : locked ? "Needs rank " + rite.rank : rite == bound ? "Selected" : "";
		g.text(font, status, left + WIDTH - 12 - font.width(status), top + 10,
				live ? 0xffb9ef88 : locked ? 0xffffb6a1 : GOLD, true);
		for (int i = 0; i < Rite.DIAL.size(); i++) {
			var item = Rite.DIAL.get(i);
			int x = x(i), y = y(i);
			if (focus == i) g.fill(x - 3, y - 3, x + 19, y + 19, 0xfffafafa);
			PowersMenuChrome.slot(g, x, y);
			g.item(icon(item), x, y);
			boolean running = (active & RitePulse.bit(item)) != 0;
			if (!running && rank < item.rank) g.fill(x, y, x + 16, y + 16, 0x880b0c11);
			if (item == bound) g.fill(x, y + 16, x + 16, y + 18, GOLD);
			if (running) {
				g.fill(x + 11, y - 1, x + 17, y + 5, 0xff27361b);
				g.fill(x + 12, y, x + 16, y + 4, 0xffb9ef88);
			}
		}
		int details = left + 119;
		g.fill(details - 5, top + 23, left + WIDTH - 10, top + 117, 0x99000000);
		g.text(font, rite.title, details, top + 30, rite.color, true);
		g.text(font, "Rank " + rite.rank + "   " + rite.cost + " energy   " + rite.recovery + "s",
				details, top + 44, GOLD, true);
		int baseline = top + 60;
		for (var line : font.split(Component.literal(rite.hint), 141)) {
			g.text(font, line, details, baseline, 0xffeeeeee, true);
			baseline += 10;
		}
		var shortcut = PowersClient.directRites.get(rite);
		String key = (shortcut.isUnbound() ? PowersClient.riteKey : shortcut).getTranslatedKeyMessage().getString();
		String help = live && rite == Rite.HORIZON ? "Aim Lightning Strike at the core"
				: "Click or Enter to select    " + key + (live ? " to recast" : rite.channelled() ? " to hold" : " to cast");
		PowersMenuChrome.title(g, font, Component.literal(help), width / 2, top + 130, WIDTH - 20);
	}
}
