package com.powers.client.screen;

import com.powers.cooldown.CooldownPresentation;
import com.powers.network.GrimoirePackets;
import com.powers.power.rites.Rite;
import com.powers.spell.SpellIndexEntry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Non-pausing two-page index. A preview never changes the primed spell on the server. */
public final class GrimoireIndexScreen extends Screen {
	private static final Identifier BOOK = Identifier.withDefaultNamespace("textures/gui/book.png");
	private static final int BOOK_HEIGHT = 224;
	private static final int PAGE_SIZE = 4;
	private static final int INK = 0xFF43291E;
	private static final int RED = 0xFF872C22;
	private static final Component OFF_HAND = Component.translatable("screen.powers.grimoire.focus");
	private final String grimoireKey;
	private final long revision;
	private final List<SpellIndexEntry> entries;
	private final List<Line> lines = new ArrayList<>();
	private List<Focus> focuses = List.of();
	private int preview;
	private boolean details;
	private int pageWidth;
	private int top;
	private int left;
	private int right;
	private int textWidth;
	private int first;
	private String bookName;
	private String position;

	public GrimoireIndexScreen(long revision, String grimoireKey, int selected, List<SpellIndexEntry> entries) {
		super(Component.translatable("screen.powers.grimoire.title"));
		this.grimoireKey = grimoireKey;
		this.revision = revision;
		this.entries = List.copyOf(entries);
		this.preview = Math.clamp(selected, 0, Math.max(0, entries.size() - 1));
	}

	@Override
	protected void init() {
		pageWidth = Math.min(178, width / 2 - 3);
		top = (height - BOOK_HEIGHT) / 2;
		left = width / 2 - pageWidth + 16;
		right = width / 2 + 10;
		textWidth = pageWidth - 26;
		bookName = font.plainSubstrByWidth(Component.translatableWithFallback(
				"item.powers.imported_" + grimoireKey, title.getString()).getString(), textWidth);
		if (entries.isEmpty()) {
			addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, ignored -> onClose())
					.bounds(right, top + 182, textWidth, 20).build());
			return;
		}
		first = preview / PAGE_SIZE * PAGE_SIZE;
		for (int i = first; i < Math.min(entries.size(), first + PAGE_SIZE); i++) {
			addRenderableWidget(new SpellRow(i, entries.get(i)));
		}
		if (first > 0) addRenderableWidget(new PageButton(left, top + 188, false,
				ignored -> turnTo(first - PAGE_SIZE), true));
		if (first + PAGE_SIZE < entries.size()) addRenderableWidget(new PageButton(
				left + textWidth - 23, top + 188, true, ignored -> turnTo(first + PAGE_SIZE), true));
		addRenderableWidget(Button.builder(pageLabel(), button -> {
			details = !details;
			button.setMessage(pageLabel());
			measurePage();
		}).bounds(right, top + 158, textWidth, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("screen.powers.grimoire.select"),
				ignored -> select()).bounds(right, top + 182, textWidth, 20).build());
		measurePage();
	}

	private void turnTo(int index) {
		preview = index;
		details = false;
		rebuildWidgets();
	}

	private Component pageLabel() {
		return Component.translatable(details ? "screen.powers.grimoire.overview" : "screen.powers.grimoire.details");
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
		int spine = width / 2;
		// Mirror the outer edge in texture coordinates. Both stitched edges meet at the spine.
		graphics.blit(GuiPipeline.TEXTURED, BOOK, spine - pageWidth, top, 166, 0,
				pageWidth, BOOK_HEIGHT, -140, 181, 256, 256);
		graphics.blit(GuiPipeline.TEXTURED, BOOK, spine, top, 26, 0,
				pageWidth, BOOK_HEIGHT, 140, 181, 256, 256);
		graphics.fill(spine - 1, top + 9, spine + 1, top + BOOK_HEIGHT - 10, 0x80513728);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.text(font, bookName, left, top + 21, RED, false);
		graphics.fill(left, top + 33, left + textWidth, top + 34, 0x705C362B);
		if (entries.isEmpty()) {
			graphics.text(font, Component.translatable("screen.powers.grimoire.empty"), right, top + 21, INK, false);
			return;
		}
		graphics.text(font, position, left + (textWidth - font.width(position)) / 2, top + 192, INK, false);
		for (Line line : lines) graphics.text(font, line.text(), right, top + line.y(), line.color(), false);
		if (focuses.isEmpty()) return;
		int y = top + 185 - 19 * focuses.size();
		graphics.text(font, OFF_HAND, left, y - 12, RED, false);
		for (Focus focus : focuses) {
			graphics.item(focus.item(), left, y);
			graphics.text(font, focus.title(), left + 21, y + 4, INK, false);
			if (graphics.mouseX() >= left && graphics.mouseX() < left + textWidth
					&& graphics.mouseY() >= y && graphics.mouseY() < y + 17) {
				graphics.setTooltipForNextFrame(font, focus.item(), graphics.mouseX(), graphics.mouseY());
			}
			y += 19;
		}
	}

	/** Wrap translated text only when changing page, view or GUI scale. */
	private void measurePage() {
		lines.clear();
		SpellIndexEntry entry = entries.get(preview);
		position = Component.translatable("screen.powers.grimoire.position", preview + 1, entries.size()).getString();
		focuses = switch (entry.id()) {
			case "dimensional_anchor" -> List.of(
					new Focus(new ItemStack(Items.ENDER_PEARL), Component.translatable("spell.powers.falling_orbit")),
					new Focus(Items.NETHER_STAR, Rite.HORIZON), new Focus(Items.COMPASS, Rite.LODESTONE),
					new Focus(Items.ECHO_SHARD, Rite.SILENCE));
			case "hearth_sanctuary" -> List.of(new Focus(Items.BELL, Rite.REFUGE));
			case "verdant_tending" -> List.of(new Focus(Items.MOSS_BLOCK, Rite.RECLAIM));
			default -> List.of();
		};
		int y = append(Component.translatable("spell.powers." + entry.id()), 21, RED);
		if (!details) {
			append(Component.translatable(entry.purposeKey()), y + 7, INK);
			append(Component.translatable("screen.powers.grimoire.energy", entry.energy()), 138, 0xFF275446);
		} else {
			y = append(Component.translatable("screen.powers.grimoire.target",
					Component.translatable(entry.targetKey()), compact(entry.range())), y + 6, INK);
			y = append(Component.translatable("screen.powers.grimoire.cost",
					entry.energy(), ticks(entry.channelTicks()), ticks(entry.cooldownTicks())), y + 4, 0xFF275446);
			append(Component.translatable("screen.powers.grimoire.counter",
					Component.translatable(entry.counterKey())), y + 4, RED);
		}
	}

	private int append(Component text, int y, int color) {
		for (var line : font.split(text, textWidth)) {
			lines.add(new Line(line, y, color));
			y += font.lineHeight + 1;
		}
		return y;
	}

	private record Line(FormattedCharSequence text, int y, int color) {}
	private record Focus(ItemStack item, Component title) {
		Focus(Item item, Rite rite) {
			this(new ItemStack(item), Component.literal(rite.title));
		}
	}

	static ItemStack icon(String id) {
		return new ItemStack(switch (id) {
			case "soul_compass" -> Items.COMPASS;
			case "augury" -> Items.CLOCK;
			case "cartographers_star" -> Items.MAP;
			case "celestial_ruin" -> Items.FIRE_CHARGE;
			case "dimensional_anchor" -> Items.ENDER_EYE;
			case "blood_reading" -> Items.REDSTONE;
			case "grave_recall" -> Items.RECOVERY_COMPASS;
			case "purification_circle" -> Items.GHAST_TEAR;
			case "verdant_tending" -> Items.OAK_SAPLING;
			case "hearth_sanctuary" -> Items.LANTERN;
			case "ward_breaking_ritual" -> Items.AMETHYST_SHARD;
			case "dispel" -> Items.SHEARS;
			default -> Items.ENCHANTED_BOOK;
		});
	}

	private final class SpellRow extends Button {
		private final int index;
		private final List<FormattedCharSequence> name;
		private final ItemStack icon;

		SpellRow(int index, SpellIndexEntry entry) {
			super(left, top + 39 + (index - first) * 29, textWidth, 27,
					Component.translatable("spell.powers." + entry.id()), ignored -> {
						preview = index;
						measurePage();
					}, DEFAULT_NARRATION);
			this.index = index;
			this.name = font.split(getMessage(), textWidth - 26);
			this.icon = icon(entry.id());
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics) {
			boolean current = preview == index;
			int x = getX(), y = getY();
			if (current || isHovered() || isFocused()) {
				graphics.fill(x, y, x + getWidth(), y + getHeight(), current ? 0x36A85B21 : 0x205B4523);
			}
			if (current) graphics.fill(x, y, x + 2, y + getHeight(), RED);
			if (isFocused()) graphics.outline(x, y, getWidth(), getHeight(), INK);
			graphics.item(icon, x + 4, y + 5);
			int count = Math.min(2, name.size());
			for (int i = 0; i < count; i++) {
				graphics.text(font, name.get(i), x + 24, y + 14 - count * 5 + 10 * i, current ? RED : INK, false);
			}
		}
	}

	private static String compact(double value) {
		return value == Math.rint(value) ? Integer.toString((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
	}

	private static String ticks(int ticks) {
		if (ticks == 0) return "instant";
		return CooldownPresentation.tenths(ticks) + "s";
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
