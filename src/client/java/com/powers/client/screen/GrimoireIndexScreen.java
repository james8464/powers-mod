package com.powers.client.screen;

import com.powers.cooldown.CooldownPresentation;
import com.powers.network.GrimoirePackets;
import com.powers.spell.SpellIndexEntry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Non-pausing compact contents page for selecting and understanding one grimoire's rituals. */
public final class GrimoireIndexScreen extends Screen {
	private static final int PANEL_WIDTH = 344;
	private static final int PANEL_HEIGHT = 224;
	private final String grimoireKey;
	private final long revision;
	private final List<SpellIndexEntry> entries;
	private final List<Button> rows = new ArrayList<>();
	private int preview;
	private boolean details;
	private Button pageButton;

	public GrimoireIndexScreen(long revision, String grimoireKey, int selected, List<SpellIndexEntry> entries) {
		super(Component.translatable("screen.powers.grimoire.title"));
		this.grimoireKey = grimoireKey;
		this.revision = revision;
		this.entries = List.copyOf(entries);
		this.preview = Math.clamp(selected, 0, Math.max(0, entries.size() - 1));
	}

	@Override
	protected void init() {
		rows.clear();
		int left = panelX();
		int top = panelY();
		if (entries.isEmpty()) {
			addRenderableWidget(Button.builder(net.minecraft.network.chat.CommonComponents.GUI_DONE,
					ignored -> onClose()).bounds(width / 2 - 68, top + 184, 136, 20).build());
			return;
		}
		for (int index = 0; index < entries.size(); index++) {
			int row = index;
			Button button = Button.builder(Component.translatable("spell.powers." + entries.get(index).id()),
					ignored -> {
						preview = row;
						details = false;
						pageButton.setMessage(pageLabel());
						refreshRows();
					}).bounds(left + 8, top + 38 + index * 28, width / 2 - left - 16, 22).build();
			rows.add(addRenderableWidget(button));
		}
		pageButton = addRenderableWidget(Button.builder(pageLabel(), button -> {
			details = !details;
			button.setMessage(pageLabel());
		}).bounds(width / 2 + 8, top + 157, 136, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("screen.powers.grimoire.select"),
				ignored -> select()).bounds(width / 2 + 8, top + 184, 136, 20).build());
		refreshRows();
	}

	private Component pageLabel() {
		return Component.translatable(details ? "screen.powers.grimoire.overview" : "screen.powers.grimoire.details");
	}

	private void refreshRows() {
		for (int index = 0; index < rows.size(); index++) rows.get(index).active = index != preview;
	}

	/** Exercise the same revision and ID as the visible Prime button. */
	public boolean selectAcceptanceEntry(String key, int slot) {
		if (!grimoireKey.equals(key) || slot < 0 || slot >= entries.size()) return false;
		preview = slot;
		select();
		return true;
	}

	private void select() {
		if (entries.isEmpty()) return;
		ClientPlayNetworking.send(new GrimoirePackets.SelectSpellPayload(
				revision, grimoireKey, entries.get(preview).id()));
		onClose();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int left = panelX();
		int top = panelY();
		graphics.fill(left, top, width - left, top + PANEL_HEIGHT, 0xFF53392A);
		graphics.fill(left + 2, top + 2, width - left - 2, top + PANEL_HEIGHT - 2, 0xFFBA9563);
		graphics.fill(left + 4, top + 4, width - left - 4, top + PANEL_HEIGHT - 5, 0xFFF2E6C2);
		graphics.outline(left, top, width - 2 * left, PANEL_HEIGHT, 0xFF4B2F27);
		if (!entries.isEmpty()) graphics.fill(width / 2 - 1, top + 26, width / 2 + 1, top + 210, 0x884B2F27);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		int left = panelX();
		int top = panelY();
		graphics.text(font, title, (width - font.width(title)) / 2, top + 12, 0xFF3A211C, false);
		if (entries.isEmpty()) {
			Component empty = Component.translatable("screen.powers.grimoire.empty");
			graphics.text(font, empty, (width - font.width(empty)) / 2, top + 100, 0xFF4B2F27, false);
			return;
		}
		SpellIndexEntry entry = entries.get(preview);
		int x = width / 2 + 8;
		int textWidth = width - left - x - 4;
		int y = drawWrapped(graphics, Component.translatable("spell.powers." + entry.id()),
				x, top + 38, textWidth, 0xFF311B17);
		if (!details) {
			drawWrapped(graphics, Component.translatable(entry.purposeKey()), x, y + 10, textWidth, 0xFF4B2F27);
			graphics.text(font, Component.translatable("screen.powers.grimoire.energy", entry.energy()),
					x, top + 135, 0xFF275446, false);
			return;
		}
		y = drawWrapped(graphics, Component.translatable("screen.powers.grimoire.target",
				Component.translatable(entry.targetKey()), compact(entry.range())), x, y + 6, textWidth, 0xFF5C362B);
		y = drawWrapped(graphics, Component.translatable("screen.powers.grimoire.cost",
				entry.energy(), ticks(entry.channelTicks()), ticks(entry.cooldownTicks())), x, y + 4, textWidth, 0xFF5C362B);
		drawWrapped(graphics, Component.translatable("screen.powers.grimoire.counter",
				Component.translatable(entry.counterKey())), x, y + 4, textWidth, 0xFF6A2730);
	}

	private int drawWrapped(GuiGraphicsExtractor graphics, Component text, int x, int y,
			int width, int color) {
		for (var line : font.split(text, width)) {
			graphics.text(font, line, x, y, color, false);
			y += height < 260 ? 9 : 10;
		}
		return y;
	}

	private static String compact(double value) {
		return value == Math.rint(value) ? Integer.toString((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
	}

	private static String ticks(int ticks) {
		if (ticks == 0) return "instant";
		return CooldownPresentation.tenths(ticks) + "s";
	}

	private int panelX() {
		return Math.max(4, (width - PANEL_WIDTH) / 2);
	}

	private int panelY() {
		return Math.max(8, (height - PANEL_HEIGHT) / 2);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
