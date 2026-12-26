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
	private String detail;
	private int detailX;
	private long seconds;

	CatalogueActionButton(Font font, int x, int y, int width, int accent, Runnable select, Runnable equip) {
		super(x, y, width, 20, Component.empty(), ignored -> select.run(), DEFAULT_NARRATION);
		this.font = font;
		this.accent = accent;
		this.equip = equip;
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
		detail = status.locked() ? Component.translatable("screen.powers.artifact.row.locked", action.requiredRank()).getString()
				: current > 0 ? current + "s"
				: status.active() ? Component.translatable("screen.powers.artifact.row.active").getString()
				: Component.translatable("screen.powers.artifact.row.cost", status.cost()).getString();
		detailX = getWidth() - font.width(detail) - 6;
		String name = ArtifactMenuState.plainName(action).getString();
		label = font.width(name) <= detailX - 30 ? name
				: font.plainSubstrByWidth(name, detailX - 30 - font.width("…")) + "…";
		setTooltip(Tooltip.create(state.tooltip(action, remaining)));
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
		int fill = selected ? 0xFF393939 : hover ? 0xFF303030 : 0xFF191919;
		graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), fill);
		if (selected || hover) graphics.outline(getX(), getY(), getWidth(), getHeight(), hover ? 0xFFFFFFFF : accent);
		graphics.text(font, detail, getX() + detailX, getY() + 6,
				status.locked() ? 0xFFAAAAAA : status.cost() > state.energy() ? 0xFFFF8888 : 0xFFAAEEEE, false);
		icon.draw(graphics, getX() + 12, getY() + 10, status.locked() ? 0xFF686868 : accent);
		graphics.text(font, label, getX() + 23, getY() + 6, status.locked() ? 0xFFAAAAAA : 0xFFF1F1F1, false);
	}
}
