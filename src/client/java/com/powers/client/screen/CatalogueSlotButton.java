package com.powers.client.screen;

import com.powers.item.artifact.ArtifactActionDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Reflect the server's current slot even while a replacement request is awaiting acknowledgement. */
final class CatalogueSlotButton extends Button {
	private final Font font;
	private final int number;
	private ArtifactMenuState state;
	private ArtifactIcon icon;
	private String key;
	private boolean selected;

	CatalogueSlotButton(Font font, int x, int y, int width, int number, Runnable assign) {
		super(x, y, width, 18, Component.literal(Integer.toString(number)), ignored -> assign.run(), DEFAULT_NARRATION);
		this.font = font;
		this.number = number;
	}

	void refresh(ArtifactMenuState next, ArtifactActionDefinition selection, boolean canAssign) {
		if (next != state) {
			state = next;
			key = number <= state.favourites().size() ? state.favourites().get(number - 1) : "";
			var action = state.action(key);
			icon = ArtifactIcon.of(action);
			setTooltip(Tooltip.create(action == null
					? Component.translatable("screen.powers.artifact.catalogue.empty_favourite")
					: Component.translatable("screen.powers.artifact.catalogue.favourite", number, state.actionName(action))));
		}
		selected = selection != null && selection.key().equals(key);
		active = canAssign;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics) {
		extractDefaultSprite(graphics);
		if (selected) graphics.outline(getX(), getY(), getWidth(), getHeight(), 0xFFFFDC7A);
		graphics.text(font, getMessage(), getX() + 4, getY() + 5, 0xFFFFFFFF);
		if (icon != null && getWidth() >= 28) {
			icon.draw(graphics, getX() + getWidth() / 2 + 5, getY() + 9, 0xFFFFFFFF);
		}
	}
}
