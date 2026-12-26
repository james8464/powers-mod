package com.powers.client.screen;

import com.powers.forge.ArcaneCrucibleMenu;
import com.powers.forge.CrucibleChoice;
import com.powers.forge.CrucibleOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Vanilla-scale two-slot Crucible surface with a server-validated choice selector. */
public final class ArcaneCrucibleScreen extends AbstractContainerScreen<ArcaneCrucibleMenu> {
	private Button previous;
	private Button next;
	private Button transmute;

	public ArcaneCrucibleScreen(ArcaneCrucibleMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
		titleLabelX = 8;
		titleLabelY = 6;
		inventoryLabelX = 8;
		inventoryLabelY = 72;
	}

	@Override
	protected void init() {
		super.init();
		previous = addRenderableWidget(Button.builder(Component.literal("‹"), button -> select(-1))
				.bounds(leftPos + 69, topPos + 34, 18, 20).build());
		next = addRenderableWidget(Button.builder(Component.literal("›"), button -> select(1))
				.bounds(leftPos + 89, topPos + 34, 18, 20).build());
		transmute = addRenderableWidget(Button.builder(
				Component.translatable("screen.powers.arcane_crucible.transmute"), button -> transmute())
				.bounds(leftPos + 55, topPos + 56, 66, 16).build());
		updateButtons();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		updateButtons();
	}

	private void select(int direction) {
		List<CrucibleChoice> choices = menu.choices();
		if (choices.isEmpty()) return;
		int selected = Math.floorMod(menu.selectedIndex() + direction, choices.size());
		menu.clickMenuButton(minecraft.player, 100 + selected);
		minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 100 + selected);
	}

	private void transmute() {
		minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
	}

	private void updateButtons() {
		if (previous == null) return;
		boolean choices = !menu.choices().isEmpty();
		previous.active = choices && !menu.mutating();
		next.active = choices && !menu.mutating();
		transmute.active = choices && !menu.mutating();
		transmute.setMessage(Component.translatable(menu.mutating()
				? "screen.powers.arcane_crucible.weaving" : "screen.powers.arcane_crucible.transmute"));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		// Inventory bevel and slots use vanilla container colours and the active resource pack.
		graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF000000);
		graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xFF555555);
		graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 3, topPos + imageHeight - 3, 0xFFFFFFFF);
		graphics.fill(leftPos + 3, topPos + 3, leftPos + imageWidth - 3, topPos + imageHeight - 3, 0xFFC6C6C6);
		for (var slot : menu.slots) {
			PowersMenuChrome.slot(graphics, leftPos + slot.x, topPos + slot.y);
		}

		List<CrucibleChoice> choices = menu.choices();
		if (!choices.isEmpty()) {
			CrucibleChoice choice = choices.get(menu.selectedIndex());
			if (choice.operation() == CrucibleOperation.DESIGN) {
				var preview = new ItemStack(BuiltInRegistries.ITEM.getValue(choice.targetItem()));
				graphics.item(preview, leftPos + 118, topPos + 38);
				String page = (menu.selectedIndex() + 1) + "/" + choices.size();
				graphics.text(font, page, leftPos + 166 - font.width(page), topPos + 7, 0xFF404040, false);
			}
			Component label = choice.targetItem() != null
					? new ItemStack(BuiltInRegistries.ITEM.getValue(choice.targetItem())).getHoverName()
					: Component.translatable("screen.powers.arcane_crucible.choice." + choice.id());
			String shortName = font.plainSubstrByWidth(label.getString(), 160);
			graphics.text(font, shortName, leftPos + 88 - font.width(shortName) / 2, topPos + 24, 0xFF404040, false);
		} else {
			Component hint = Component.translatable("screen.powers.arcane_crucible.empty");
			graphics.text(font, hint, leftPos + 88 - font.width(hint) / 2, topPos + 25, 0xFF404040, false);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		graphics.text(font, title, titleLabelX, titleLabelY, 0xFF404040, false);
		graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY,
				0xFF404040, false);
	}
}
