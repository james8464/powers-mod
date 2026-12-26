package com.powers.client;

import com.powers.network.VesselControlPackets;
import com.powers.power.PowerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;

/** Private spectator HUD. Only the equipped item, assigned powers, and current energy are shown. */
final class VesselHudRenderer {
	private VesselHudRenderer() { }

	static void render(GuiGraphicsExtractor graphics) {
		var state = VesselControlClient.state();
		if (!state.active()) return;
		var client = Minecraft.getInstance();
		if (client.gui.hud.isHidden() || client.gui.screen() != null
				|| !(client.getCameraEntity() instanceof LivingEntity host) || host.getId() != state.hostId()) return;
		int middle = graphics.guiWidth() / 2, y = graphics.guiHeight() - 12;
		// Spectator mode hides the caster's hearts, even while the abandoned body takes damage.
		var owner = client.player;
		if (owner != null && owner.getHealth() < owner.getMaxHealth()) {
			var body = Component.translatable("hud.powers.vessel.body", health(owner.getHealth()), health(owner.getMaxHealth()));
			label(graphics, body, middle, y - (state.playerHost() ? 42 : 11), graphics.guiWidth() - 8, 0xFFFF6666);
		}
		var use = client.options.keyUse.getTranslatedKeyMessage();
		var hint = state.playerHost()
				? Component.translatable("hud.powers.vessel.return", client.options.keyShift.getTranslatedKeyMessage(), use)
				: Component.translatable("hud.powers.vessel.mob", use);
		label(graphics, hint, middle, y, graphics.guiWidth() - 8, 0xFFCCCCCC);
		if (!state.playerHost()) return;
		int cy = graphics.guiHeight() / 2;
		// Vanilla hides the crosshair while spectating away from interactable blocks.
		graphics.fill(middle - 3, cy, middle + 4, cy + 1, 0xCCFFFFFF);
		graphics.fill(middle, cy - 3, middle + 1, cy + 4, 0xCCFFFFFF);
		drawCharge(graphics, host, middle, cy + 7);
		var stack = host.getMainHandItem();
		var item = stack.isEmpty() ? Component.literal("—") : stack.getHoverName();
		label(graphics, Component.translatable("hud.powers.vessel.hand", state.hotbarSlot() + 1, item, state.energy()),
				middle, y - 11, graphics.guiWidth() - 8, 0xFFFFFFFF);
		int w = Math.min(154, (graphics.guiWidth() - 6) / 3);
		slot(graphics, state.first(), 0, middle - w, y - 30, w);
		slot(graphics, state.second(), 1, middle, y - 30, w);
		slot(graphics, state.third(), 2, middle + w, y - 30, w);
	}

	private static String health(float value) {
		int tenths = Math.round(value * 10);
		return tenths % 10 == 0 ? Integer.toString(tenths / 10) : Float.toString(tenths / 10.0F);
	}

	/** The spectator camera hides the first-person hands, so show the actual draw beneath the reticle. */
	private static void drawCharge(GuiGraphicsExtractor graphics, LivingEntity host, int x, int y) {
		if (!host.isUsingItem()) return;
		var stack = host.getUseItem();
		int ticks = host.getTicksUsingItem();
		float amount = switch (stack.getUseAnimation()) {
			case BOW -> BowItem.getPowerForTime(ticks);
			case CROSSBOW -> (float) ticks / Math.max(1, CrossbowItem.getChargeDuration(stack, host));
			case TRIDENT -> ticks / 10.0F;
			default -> -1.0F;
		};
		if (amount < 0) return;
		graphics.fill(x - 10, y, x + 10, y + 3, 0xAA000000);
		graphics.fill(x - 9, y + 1, x - 9 + Math.round(Math.min(amount, 1.0F) * 18), y + 2,
				amount >= 1.0F ? 0xFFFFFFFF : 0xFFCCCCCC);
	}

	private static void slot(GuiGraphicsExtractor graphics, VesselControlPackets.Slot slot, int number,
			int x, int y, int width) {
		var power = PowerRegistry.get(slot.power());
		var text = Component.empty().append(VesselControlClient.binding(number).getTranslatedKeyMessage()).append(" ");
		if (slot.cooldownSeconds() > 0) text.append(slot.cooldownSeconds() + "s ");
		text.append(power == null ? Component.literal("—") : power.name());
		label(graphics, text, x, y, width - 4, slot.cooldownSeconds() > 0 ? 0xFFAAAAAA : 0xFFFFFFFF);
	}

	private static void label(GuiGraphicsExtractor graphics, Component label, int x, int y, int maxWidth, int color) {
		var font = Minecraft.getInstance().font;
		String line = font.plainSubstrByWidth(label.getString(), maxWidth);
		int width = font.width(line);
		graphics.fill(x - width / 2 - 2, y - 1, x - width / 2 + width + 2, y + 9, 0x99000000);
		graphics.text(font, line, x - width / 2, y, color, true);
	}
}
