package com.powers.client.screen;

import com.powers.cooldown.CooldownPresentation;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactActionSnapshot;
import com.powers.item.artifact.ArtifactWheelRules;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Reusable visible row. Selection and equipping are separate from casting. */
final class CatalogueActionButton extends Button {
	private final Font font;
	private final int accent;
	private final Runnable equip;
	ArtifactActionDefinition action;
	private ArtifactActionSnapshot status;
	private ArtifactMenuState state;
	private ArtifactIcon icon;
	private boolean selected;
	private String label;
	private long seconds;

	CatalogueActionButton(Font font, int x, int y, int width, int accent, Runnable select, Runnable equip) {
		super(x, y, width, 18, Component.empty(), ignored -> select.run(), DEFAULT_NARRATION);
		this.font = font;
		this.accent = accent;
		this.equip = equip;
		setTooltipDelay(java.time.Duration.ofMillis(600));
	}

	void bind(ArtifactMenuState nextState, ArtifactActionDefinition next, boolean selected, int openTicks) {
		this.selected = selected;
		if (state == nextState && action == next) return;
		state = nextState;
		action = next;
		setVisible(next != null);
		active = next != null;
		if (next == null) {
			status = null;
			setMessage(Component.empty());
			setTooltip(null);
			return;
		}
		icon = ArtifactIcon.of(next);
		status = state.status(next);
		seconds = -1;
		updateCooldown(openTicks);
	}

	void updateCooldown(int openTicks) {
		if (status == null || seconds == 0) return;
		int remaining = ArtifactWheelRules.remainingCooldown(status.cooldownTicks(), openTicks);
		long current = CooldownPresentation.wholeSeconds(remaining);
		if (seconds == current) return;
		seconds = current;
		setMessage(state.rowLabel(action, status, remaining));
		Component name = ArtifactMenuState.plainName(action);
		int space = getWidth() - 25;
		label = font.width(name) <= space ? name.getString()
				: font.plainSubstrByWidth(name.getString(), space - font.width("…")).stripTrailing() + "…";
		setTooltip(Tooltip.create(name.copy().append("\n").append(state.tooltip(action, remaining))));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (doubleClick && event.button() == 0 && selected && active && isMouseOver(event.x(), event.y())) {
			equip.run();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics) {
		if (action == null) return;
		boolean hover = isHovered() || isFocused();
		int x = getX(), y = getY();
		if (selected || hover) {
			graphics.fill(x, y, x + getWidth(), y + getHeight(), hover ? 0xFF393939 : 0xFF2E2E2E);
			if (selected) graphics.fill(x, y, x + 2, y + getHeight(), accent);
			if (isFocused()) graphics.outline(x, y, getWidth(), getHeight(), accent);
		}
		icon.draw(graphics, x + 11, y + 9, status.locked() ? 0xFF686868 : accent);
		graphics.text(font, label, x + 22, y + 5, status.locked() ? 0xFF909090 : 0xFFF1F1F1, false);
	}
}
