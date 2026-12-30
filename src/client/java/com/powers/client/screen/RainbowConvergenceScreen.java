package com.powers.client.screen;

import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.network.CrystalSelectorPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Set;

/** One shared control scheme for the seven forces, the Yellow forms and the Orange plans. */
public final class RainbowConvergenceScreen extends CastingWheelScreen {
	private static final int[] HUES = {0xFFFF7465, 0xFFFFAD50, 0xFFFFE558, 0xFF7BFA88,
			0xFF6CE0FF, 0xFFE791FF, 0xFFB2ADFF};
	private final List<String> modes;
	private final long revision;
	private final int selected;
	private final Set<String> discovered;
	private final CrystalSelectorPackets.OptionsPayload options;
	private final List<ItemStack> planIcons;
	private final ArtifactWheelRules.Pages pages;
	private int page;

	public RainbowConvergenceScreen(long revision, List<String> modes, int selected) {
		this(revision, modes, modes, selected);
	}

	public RainbowConvergenceScreen(CrystalSelectorPackets.OpenPayload payload) {
		this(payload.revision(), payload.modes(), payload.discovered(), payload.selected());
		source = WheelSource.RAINBOW;
	}

	public RainbowConvergenceScreen(long revision, List<String> modes,
			List<String> discovered, int selected) {
		super(Component.translatable("screen.powers.crystal_selector.title"));
		this.modes = List.copyOf(modes);
		this.revision = revision;
		this.discovered = Set.copyOf(discovered);
		this.selected = Math.clamp(selected, 0, Math.max(0, modes.size() - 1));
		this.pages = new ArtifactWheelRules.Pages(this.modes.size());
		this.page = pages.containing(this.selected);
		this.options = null;
		this.planIcons = List.of();
	}

	public RainbowConvergenceScreen(CrystalSelectorPackets.OptionsPayload payload) {
		super(Component.translatable("ability.powers." + payload.action()));
		this.options = payload;
		source = payload.action().equals("size_shift") ? WheelSource.SIZE : WheelSource.CREATION;
		this.revision = payload.revision();
		this.modes = payload.keys();
		this.discovered = Set.of();
		this.selected = payload.selected();
		this.pages = new ArtifactWheelRules.Pages(this.modes.size());
		this.page = pages.containing(this.selected);
		this.planIcons = options.action().equals("creativity_manifestation")
				? modes.stream().map(RainbowConvergenceScreen::icon).toList() : List.of();
	}

	private int index(int slot) { return pages.start(page) + slot; }

	@Override protected int slots() { return pages.slots(page); }
	@Override protected long revision() { return revision; }
	@Override protected int accent() { return options == null ? 0xFFF9D3F8 : 0xFFFFCB6F; }

	@Override protected int color(int slot) {
		if (options != null) return selected(slot) ? 0xFFFFFFFF : accent();
		return discovered.contains(modes.get(index(slot))) ? HUES[(index(slot)) % HUES.length] : 0xFFB0A8B0;
	}

	@Override protected boolean selected(int slot) { return index(slot) == selected; }

	@Override protected Component centerLabel() {
		return pages.count() > 1 ? Component.literal((page + 1) + " / " + pages.count() + " ›")
				: net.minecraft.network.chat.CommonComponents.GUI_DONE;
	}

	@Override protected void center() {
		if (pages.count() == 1) onClose();
		else turnPage(1);
	}

	private void turnPage(int delta) {
		page = Math.floorMod(page + delta, pages.count());
		rebuildWidgets();
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		if (vertical == 0 || pages.count() == 1) return super.mouseScrolled(x, y, horizontal, vertical);
		turnPage(vertical > 0 ? -1 : 1);
		return true;
	}

	@Override protected Component hint() {
		return Component.translatable("screen.powers.crystal_selector.hint", slots());
	}

	private static ItemStack icon(String key) {
		return new ItemStack(switch (key) {
			case "powers:orange_chamber" -> Items.CRAFTING_TABLE;
			case "powers:orange_redoubt" -> Items.SHIELD;
			case "powers:pilgrims_crossing" -> Items.SPRUCE_FENCE;
			case "powers:plains_shelter" -> Items.OAK_DOOR;
			case "powers:desert_shelter" -> Items.CHISELED_SANDSTONE;
			case "powers:scriptorium" -> Items.BOOKSHELF;
			case "powers:sun_court" -> Items.SUNFLOWER;
			case "powers:watchtower" -> Items.SPYGLASS;
			case "powers:wintergarden" -> Items.ROSE_BUSH;
			default -> Items.MAP;
		});
	}

	@Override protected void drawGlyph(GuiGraphicsExtractor graphics, int slot, int x, int y, int tint) {
		if (!planIcons.isEmpty()) {
			graphics.item(planIcons.get(index(slot)), x - 8, y - 8);
		} else if (options != null) {
			// Relative silhouettes show the size order, even when reading through the wheel quickly.
			int height = 5 + (slot * 11 + 3) / 7;
			int top = y + 8 - height;
			int half = Math.max(1, height / 5);
			graphics.fill(x - half, top, x + half, top + half * 2, tint);
			graphics.fill(x - half - 1, top + half * 2 + 1, x + half + 1, y + 8 - half, tint);
			graphics.fill(x - half, y + 8 - half, x, y + 8, tint);
			graphics.fill(x + 1, y + 8 - half, x + half + 1, y + 8, tint);
		} else super.drawGlyph(graphics, slot, x, y, tint);
	}

	@Override protected String glyph(int slot) {
		if (options != null) return options.action();
		String abilityId = modes.get(index(slot));
		return discovered.contains(abilityId) ? abilityId : "unknown";
	}

	@Override protected String shortName(int slot, String full) {
		if (options == null) return super.shortName(slot, full);
		if (planIcons.isEmpty()) return full;
		String key = "screen.powers.wheel.short.blueprint." + modes.get(index(slot)).replace(':', '.');
		return Component.translatableWithFallback(key, full).getString();
	}

	@Override protected Component name(int slot) {
		if (options != null) return Component.literal(options.names().get(index(slot)));
		String id = modes.get(index(slot));
		if (!discovered.contains(id)) return Component.translatable("screen.powers.crystal_selector.unknown", index(slot) + 1);
		return Component.translatableWithFallback("ability.powers." + id, id);
	}

	/** Resolve a scripted position against the modes actually sent by the server. */
	public boolean selectAcceptanceMode(int index) {
		if (index < 0 || index >= modes.size()) return false;
		int targetPage = pages.containing(index);
		if (targetPage != page) turnPage(targetPage - page);
		choose(index - pages.start(page), false);
		return true;
	}

	@Override protected void choose(int slot, boolean cast) {
		if (!available()) {
			onClose();
			return;
		}
		if (slot < 0 || slot >= slots()) return;
		String key = modes.get(index(slot));
		if (options != null) key = options.action() + "#" + key;
		ClientPlayNetworking.send(new CrystalSelectorPackets.SelectPayload(revision, key));
		onClose();
	}
}
