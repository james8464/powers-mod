package com.powers.client.screen;

import com.powers.client.AbilityGlyphRenderer;
import com.powers.network.CrystalSelectorPackets;
import com.powers.power.crystals.CrystalSelectorRules;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Set;

/** Combat-safe six-force Rainbow selector using the artifact glyph language. */
public final class RainbowConvergenceScreen extends Screen {
	private final List<String> modes;
	private final long revision;
	private final int selected;
	private final Set<String> discovered;

	public RainbowConvergenceScreen(long revision, List<String> modes, int selected) {
		this(revision, modes, modes, selected);
	}

	public RainbowConvergenceScreen(long revision, List<String> modes,
			List<String> discovered, int selected) {
		super(Component.translatable("screen.powers.crystal_selector.title"));
		this.modes = List.copyOf(modes);
		this.revision = revision;
		this.discovered = Set.copyOf(discovered);
		this.selected = Math.clamp(selected, 0, Math.max(0, modes.size() - 1));
	}

	@Override
	protected void init() {
		CrystalSelectorRules.Layout layout = CrystalSelectorRules.layout(width, height);
		for (int slot = 0; slot < modes.size(); slot++) {
			double angle = -Math.PI / 2.0 + slot * Math.PI * 2.0 / modes.size();
			int x = layout.centerX() + (int) Math.round(Math.cos(angle)
					* layout.horizontalRadius()) - layout.buttonWidth() / 2;
			int y = layout.centerY() + (int) Math.round(Math.sin(angle)
					* layout.verticalRadius()) - 10;
			int target = slot;
			String abilityId = modes.get(slot);
			boolean known = discovered.contains(abilityId);
			String translation = abilityId.equals("middleworld")
					? "ability.powers.middleworld.short" : "ability.powers." + abilityId;
			Component label = known
					? Component.literal((slot + 1) + ". ").append(
							Component.translatableWithFallback(translation, abilityId))
					: Component.translatable("screen.powers.crystal_selector.unknown", slot + 1);
			addRenderableWidget(Button.builder(label,
					ignored -> choose(target)).bounds(x, y, layout.buttonWidth(), 20).build());
		}
	}

	@Override public boolean isPauseScreen() { return false; }

	@Override
	public boolean keyPressed(KeyEvent event) {
		int slot = CrystalSelectorRules.numberSlot(event.key(), modes.size());
		if (slot >= 0) {
			choose(slot);
			return true;
		}
		return super.keyPressed(event);
	}

	/** Resolve a scripted position against the modes actually sent by the server. */
	public boolean selectAcceptanceMode(int slot) {
		if (slot < 0 || slot >= modes.size()) return false;
		choose(slot);
		return true;
	}

	private void choose(int slot) {
		ClientPlayNetworking.send(new CrystalSelectorPackets.SelectPayload(revision, modes.get(slot)));
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		CrystalSelectorRules.Layout layout = CrystalSelectorRules.layout(width, height);
		PowersMenuChrome.heading(graphics, font, title, layout.centerX(), layout.titleY(), 208);
		for (int slot = 0; slot < modes.size(); slot++) {
			double angle = -Math.PI / 2.0 + slot * Math.PI * 2.0 / modes.size();
			int x = layout.centerX() + (int) Math.round(Math.cos(angle)
					* layout.horizontalRadius() * 0.39);
			int y = layout.centerY() + (int) Math.round(Math.sin(angle)
					* layout.verticalRadius() * 0.39);
			String abilityId = modes.get(slot);
			AbilityGlyphRenderer.draw(graphics, discovered.contains(abilityId) ? abilityId : "unknown", x, y,
					slot == selected ? 0xFFFFFFFF : 0xFFFF9CEB);
		}
		PowersMenuChrome.heading(graphics, font, Component.translatable("screen.powers.crystal_selector.hint"),
				layout.centerX(), layout.hintY(), Math.min(width - 8, 320));
	}
}
