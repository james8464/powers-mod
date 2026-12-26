package com.powers.client.screen;

import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactCatalogueRules.Layout;
import com.powers.item.artifact.ArtifactCatalogueRules;
import com.powers.item.artifact.ArtifactCatalogueViewModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Measured when the visible rows change, so the render loop never rebuilds the result list. */
record CatalogueHeader(String title, String hint, Component empty) {
	static final int EQUIP_WIDTH = 88;

	static CatalogueHeader measure(Font font, Layout layout, ArtifactMenuState state,
			ArtifactCatalogueViewModel model, int searchX) {
		String title = Component.translatable(state.alignment() == ArtifactAlignment.DARKNESS
				? "item.powers.lycanbane" : "item.powers.heavenly_partisan").getString();
		var selected = model.selected();
		boolean variant = selected != null && (selected.key().equals("innate/size_shift")
				|| selected.abilityId().equals("gravity_displacement"));
		String save = Component.translatable("screen.powers.artifact.catalogue.favourites").getString();
		String equip = Component.translatable("screen.powers.artifact.catalogue.shortcut").getString();
		int space = layout.panelWidth() - 24 - EQUIP_WIDTH;
		String hint = equip + "   ·   " + save;
		if (font.width(hint) > space) hint = save;
		if (variant || font.width(hint) > space) hint = "";
		return new CatalogueHeader(font.plainSubstrByWidth(title, searchX - layout.panelX() - 14),
				hint, model.filteredCount() == 0 ? Component.translatable("screen.powers.artifact.catalogue.empty") : null);
	}

	void draw(GuiGraphicsExtractor graphics, Font font, Layout layout, ArtifactCatalogueViewModel model) {
		int left = layout.panelX() + 8;
		int top = layout.panelY();
		graphics.text(font, title, left, top + 13, 0xFFFFFFFF);
		graphics.text(font, hint, left, top + layout.panelHeight() - 42, 0xFFDDDDDD);
		int y = top + ArtifactCatalogueRules.LIST_TOP;
		if (empty != null) {
			PowersMenuChrome.heading(graphics, font, empty, layout.panelX() + layout.panelWidth() / 2,
					y + 6, layout.panelWidth() - 16);
		} else if (model.filteredCount() > model.poolSize()) {
			int x = layout.panelX() + layout.panelWidth() - 6;
			int track = layout.rows() * ArtifactCatalogueRules.ROW_STEP - 1;
			int thumb = Math.max(6, track * model.poolSize() / model.filteredCount());
			int start = y + (track - thumb) * model.firstVisibleIndex() / (model.filteredCount() - model.poolSize());
			graphics.fill(x, y, x + 2, y + track, 0xFF171717);
			graphics.fill(x, start, x + 2, start + thumb, 0xFFE0E0E0);
		}
	}
}
