package com.powers.client.screen;

import com.powers.item.artifact.ArtifactCatalogueRules.Layout;
import com.powers.item.artifact.ArtifactCatalogueRules;
import com.powers.item.artifact.ArtifactCatalogueViewModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Measured when the visible rows change, so the render loop never rebuilds the result list. */
record CatalogueHeader(String summary, String position, int positionX, String selection, String slots,
		int slotX, String hint, Component empty) {
	static CatalogueHeader measure(Font font, Layout layout, ArtifactMenuState state,
			ArtifactCatalogueViewModel model, int visibleCount) {
		int count = model.filteredCount();
		String position = count == 0 ? "" : Component.translatable("screen.powers.artifact.catalogue.position",
				model.firstVisibleIndex() + 1, model.firstVisibleIndex() + visibleCount, count).getString();
		int right = layout.panelX() + layout.panelWidth() - 8;
		int positionX = right - font.width(position);
		String summary = Component.translatable("screen.powers.artifact.catalogue.summary",
				Component.translatable("screen.powers.artifact.alignment."
						+ state.alignment().serializedName()), state.rank(), state.energy()).getString();
		var selected = model.selected();
		String selection = selected == null ? Component.translatable("screen.powers.artifact.catalogue.pick").getString()
				: ArtifactMenuState.plainName(selected).getString();
		String slots = Component.translatable("screen.powers.artifact.catalogue.favourites").getString();
		int slotX = right - font.width(slots);
		boolean variant = selected != null && (selected.key().equals("innate/size_shift")
				|| selected.abilityId().equals("gravity_displacement"));
		String hint = variant ? "" : Component.translatable("screen.powers.artifact.catalogue.shortcut").getString();
		return new CatalogueHeader(font.plainSubstrByWidth(summary, Math.max(0, positionX - layout.panelX() - 14)),
				position, positionX, font.plainSubstrByWidth(selection, Math.max(0, slotX - layout.panelX() - 14)),
				slots, slotX, font.plainSubstrByWidth(hint, layout.panelWidth() / 2 - 12),
				count == 0 ? Component.translatable("screen.powers.artifact.catalogue.empty") : null);
	}

	void draw(GuiGraphicsExtractor graphics, Font font, Layout layout, ArtifactCatalogueViewModel model) {
		int left = layout.panelX() + 8;
		int lineY = layout.panelY() + 20;
		int footer = layout.panelY() + layout.panelHeight() - 59;
		graphics.text(font, summary, left, lineY, 0xFFE0E0E0, false);
		graphics.text(font, position, positionX, lineY, 0xFFE0E0E0, false);
		graphics.text(font, selection, left, footer, 0xFFFFDF91, false);
		graphics.text(font, slots, slotX, footer, 0xFFE0E0E0, false);
		graphics.text(font, hint, left, footer + 17, 0xFFCCCCCC, false);
		if (empty != null) {
			PowersMenuChrome.heading(graphics, font, empty, layout.panelX() + layout.panelWidth() / 2,
					layout.panelY() + 82, layout.panelWidth() - 16);
		} else if (model.filteredCount() > model.poolSize()) {
			int x = layout.panelX() + layout.panelWidth() - 6;
			int y = layout.panelY() + 76;
			int track = layout.rows() * ArtifactCatalogueRules.ROW_STEP - 2;
			int thumb = Math.max(6, track * model.poolSize() / model.filteredCount());
			int start = y + (track - thumb) * model.firstVisibleIndex() / (model.filteredCount() - model.poolSize());
			graphics.fill(x, y, x + 2, y + track, 0xFF171717);
			graphics.fill(x, start, x + 2, start + thumb, 0xFFE0E0E0);
		}
	}
}
