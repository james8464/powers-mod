package com.powers.client.screen;

import com.powers.item.artifact.ArtifactCatalogueRules.Layout;
import com.powers.item.artifact.ArtifactCatalogueViewModel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Measured when the visible rows change, so the render loop never rebuilds the result list. */
record CatalogueHeader(String summary, String position, int positionX, Component favourites, Component empty) {
	static CatalogueHeader measure(Font font, Layout layout, ArtifactMenuState state,
			ArtifactCatalogueViewModel model, int visibleCount) {
		int count = model.filteredCount();
		String position = count == 0 ? "" : Component.translatable("screen.powers.artifact.catalogue.position",
				model.firstVisibleIndex() + 1, model.firstVisibleIndex() + visibleCount, count).getString();
		int right = layout.panelX() + layout.panelWidth() - 8 - font.width(position);
		String summary = Component.translatable("screen.powers.artifact.catalogue.summary",
				Component.translatable("screen.powers.artifact.alignment."
						+ state.alignment().serializedName()), state.rank(), state.energy()).getString();
		return new CatalogueHeader(font.plainSubstrByWidth(summary, Math.max(0, right - layout.panelX() - 14)),
				position, right, Component.translatable("screen.powers.artifact.catalogue.favourites"),
				count == 0 ? Component.translatable("screen.powers.artifact.catalogue.empty") : null);
	}

	void draw(GuiGraphicsExtractor graphics, Font font, Layout layout) {
		int left = layout.panelX() + 8;
		int lineY = layout.panelY() + 20;
		graphics.text(font, summary, left, lineY, 0xFFE0D9EB, false);
		graphics.text(font, position, positionX, lineY, 0xFFD8D1DF, false);
		graphics.text(font, favourites, left, layout.panelY() + layout.panelHeight() - 53, 0xFFD8D1DF, false);
		if (empty != null) {
			PowersMenuChrome.heading(graphics, font, empty, layout.panelX() + layout.panelWidth() / 2,
					layout.panelY() + 82, layout.panelWidth() - 16);
		}
	}
}
