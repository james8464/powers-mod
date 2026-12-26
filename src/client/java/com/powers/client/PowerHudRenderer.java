package com.powers.client;

import com.powers.client.screen.ArcaneCrucibleScreen;
import com.powers.client.screen.RainbowConvergenceScreen;
import com.powers.client.screen.ShadowSwordScreen;
import com.powers.cooldown.CooldownPresentation;
import com.powers.PowersMod;
import com.powers.hud.HudMath;
import com.powers.hud.HudLayout;
import com.powers.power.Power;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/** Renders the compact, icon-first vertical power rail. */
public final class PowerHudRenderer {
	private static final Identifier SLOT = PowersMod.id("textures/gui/power_slot.png");
	private static final Identifier ACTIVE_SLOT = PowersMod.id("textures/gui/power_slot_active.png");
	private static final int SIZE = HudLayout.POWER_SLOT_SIZE;
	private static final int COOLDOWN_RUNES = 12;
	private static final int[] DX = new int[COOLDOWN_RUNES], DY = new int[COOLDOWN_RUNES];
	static {
		for (int i = 0; i < COOLDOWN_RUNES; i++) {
			double angle = -Math.PI / 2.0 + i * Math.PI * 2.0 / COOLDOWN_RUNES;
			DX[i] = (int) Math.round(Math.cos(angle) * 12.0);
			DY[i] = (int) Math.round(Math.sin(angle) * 12.0);
		}
	}

	private PowerHudRenderer() {
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.player.isSpectator()) return;
		// The horizontal rail would cover wheel choices and the edge of the crucible.
		var screen = client.gui.screen();
		if (screen instanceof com.powers.client.screen.AstrolabeScreen
				|| screen instanceof com.powers.client.screen.GrimoireIndexScreen
				|| screen instanceof ShadowSwordScreen || screen instanceof RainbowConvergenceScreen
				|| screen instanceof ArcaneCrucibleScreen) {
			drawHealthRowPulse(graphics, client);
			return;
		}
		HudLayout layout = HudLayout.forScreen(client.getWindow().getGuiScaledWidth(),
				client.getWindow().getGuiScaledHeight(), 0, 0, ClientHudPreferences.get());
		int animationTick = com.powers.client.fx.FxAccessibility.reducedMotion(client)
				? 0 : client.player.tickCount;
		for (int slot = 0; slot < 3; slot++) {
			HudLayout.Rect bounds = layout.powerSlots().get(slot);
			drawSlot(graphics, client.font, slot, bounds.x() + SIZE / 2,
					bounds.y() + SIZE / 2, animationTick, layout.compactPowers());
		}
		drawHealthRowPulse(graphics, client);
	}

	private static void drawHealthRowPulse(GuiGraphicsExtractor graphics, Minecraft client) {
		int ticks = ClientPowerState.doubleHealthPulseTicks();
		if (ticks <= 0) return;
		boolean reduced = com.powers.client.fx.FxAccessibility.reducedMotion(client);
		int visible = reduced ? 10 : Math.clamp((20 - ticks + 1) / 2, 1, 10);
		String hearts = "♥".repeat(visible);
		int center = client.getWindow().getGuiScaledWidth() / 2;
		int y = client.getWindow().getGuiScaledHeight() - 54;
		graphics.text(client.font, hearts, center - client.font.width(hearts) / 2, y,
				reduced ? 0xFFD85858 : 0xFFFF5A68, true);
	}

	private static void drawSlot(GuiGraphicsExtractor graphics, Font font, int slot,
			int centerX, int centerY, int tick, boolean compact) {
		Power power = ClientPowerState.getPower(slot);
		int color = power == null ? 0xFF626874
				: ClientPowerState.darkness() ? 0xFFC0C0C0 : 0xFF000000 | power.color();
		boolean ward = power != null && power.id().getPath().equals("forcefield");
		boolean activeToggle = power != null && power.ability() != null && (power.ability().isToggle() || ward)
				&& ClientPowerState.isToggleActive(power.id().toString());
		Identifier texture = activeToggle ? ACTIVE_SLOT : SLOT;
		graphics.blit(GuiPipeline.TEXTURED, texture, centerX - SIZE / 2, centerY - SIZE / 2,
				0, 0, SIZE, SIZE, SIZE, SIZE);
		AbilityGlyphRenderer.draw(graphics, power == null ? null : power.id().getPath(), centerX, centerY,
				activeToggle ? 0xFFF5FDFF : color);

		int remaining = ward && activeToggle ? 0 : ClientPowerState.cooldownTicks(slot);
		int reactivation = ClientPowerState.reactivationTicks(slot);
		int maximum = Math.max(1, ClientPowerState.cooldownMaximum(slot));
		int blockedRunes = HudMath.cooldownSegments(remaining, maximum, COOLDOWN_RUNES);
		// The frame already marks a ready slot. The clock only appears while it has work to show.
		if (remaining > 0 || reactivation > 0 || activeToggle) for (int rune = 0; rune < COOLDOWN_RUNES; rune++) {
			int runeX = centerX + DX[rune], runeY = centerY + DY[rune];
			int runeColor = reactivation > 0 ? HudMath.secondStepRuneColor(rune, tick)
					: rune < blockedRunes ? 0xDD424752 : activeToggle ? 0xFFFFFFFF : color;
			graphics.fill(runeX - 1, runeY - 1, runeX + 1, runeY + 1, runeColor);
		}
		if (reactivation > 0) {
			AbilityGlyphRenderer.diamond(graphics, centerX - 3, centerY, 2, 0xFFD7F8FF);
			AbilityGlyphRenderer.diamond(graphics, centerX + 3, centerY, 2, 0xFFFFD166);
		}

		String key = keyLabel(slot);
		if (compact) {
			String label = font.plainSubstrByWidth(key, 51);
			graphics.text(font, label, centerX - font.width(label) / 2, centerY + 17, 0xFFFFFFFF, true);
		} else {
			String label = font.plainSubstrByWidth(key, 51);
			graphics.text(font, label, centerX - SIZE / 2 - font.width(label) - 3,
					centerY - 4, 0xFFFFFFFF, true);
		}
		if (reactivation > 0) {
			String marker = net.minecraft.network.chat.Component.translatable(
					"hud.powers.second_step").getString();
			graphics.text(font, marker, centerX - font.width(marker) / 2,
					centerY + 6, 0xFFFFE6A3, true);
		} else if (remaining > 0) {
			String seconds = Long.toString(CooldownPresentation.wholeSeconds(remaining));
			graphics.text(font, seconds, centerX - font.width(seconds) / 2,
					centerY + 6, 0xFFE7EBF2, true);
		}
		if (activeToggle && power.id().getPath().equals("size_shift")) {
			String feedback = net.minecraft.network.chat.Component.translatable(
					"hud.powers.size_morph_feedback",
					decimal(ClientPowerState.sizeMorphAppliedScale()),
					decimal(ClientPowerState.sizeMorphBlockReach()),
					decimal(ClientPowerState.sizeMorphEntityReach()),
					ClientPowerState.sizeMorphDrainPerSecond()).getString();
			int right = compact ? graphics.guiWidth() - 4 : centerX - SIZE / 2 - 3;
			graphics.text(font, feedback, Math.max(0, right - font.width(feedback)),
					centerY + (compact ? 29 : 6), 0xFFE7F8FF, true);
		}
	}

	private static String decimal(double value) {
		return String.format(java.util.Locale.ROOT, "%.1f", value);
	}

	private static String keyLabel(int slot) {
		return switch (slot) {
			case 0 -> PowersClient.slotKey1.getTranslatedKeyMessage().getString();
			case 1 -> PowersClient.slotKey2.getTranslatedKeyMessage().getString();
			default -> PowersClient.slotKey3.getTranslatedKeyMessage().getString();
		};
	}

}
