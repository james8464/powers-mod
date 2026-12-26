package com.powers.client;

import com.powers.PowersEffects;
import com.powers.PowersMod;
import com.powers.hud.HudEnergyMode;
import com.powers.hud.HudMath;
import com.powers.hud.HudLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/** Renders ten vanilla-scale full/half energy symbols above the hunger row. */
public final class EnergyHudRenderer {
	private static final Identifier SYMBOLS = PowersMod.id("textures/gui/energy_symbols.png");
	private static final Identifier PROCEDURAL_SENTINEL = PowersMod.id("procedural/energy_symbols");
	private static Boolean atlas;

	static void reload(net.minecraft.server.packs.resources.ResourceManager manager) {
		atlas = com.powers.resource.OptionalAssetFallback.resolve(SYMBOLS,
				PROCEDURAL_SENTINEL, id -> manager.getResource(id).isPresent()).equals(SYMBOLS);
	}

	private static final int SYMBOL_SIZE = 9;
	private static final int TEXTURE_WIDTH = 27;
	private static final int TEXTURE_HEIGHT = 45;

	private EnergyHudRenderer() {
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		if (!com.powers.hud.HudVisibility.energy(client.player != null,
				client.player != null && client.player.isSpectator(), false)) return;
		int capacity = ClientPowerState.energyCapacity();
		int energy = Math.max(0, Math.min(capacity, ClientPowerState.energy()));
		HudEnergyMode mode = HudMath.mode(energy,
				client.player.hasEffect(PowersEffects.AMETHYST_POISONING),
				ClientPowerState.darkness(), ClientPowerState.projection());
		int airRows = client.player.getAirSupply() < client.player.getMaxAirSupply() ? 1 : 0;
		int mountRows = client.player.getVehicle() instanceof LivingEntity mount
				? Math.clamp((int) Math.ceil(mount.getMaxHealth() / 20.0), 1, 3) : 0;
		HudLayout.Rect bounds = HudLayout.forScreen(client.getWindow().getGuiScaledWidth(),
				client.getWindow().getGuiScaledHeight(), airRows, mountRows,
				ClientHudPreferences.get()).energy();
		int halfUnits = mode == HudEnergyMode.EMPTY ? 0 : HudMath.energyHalfUnits(energy, capacity);
		int visibleSymbols = Math.min(10, Math.max(0, (bounds.width() + 7) / 8));
		if (atlas == null) reload(client.getResourceManager());
		boolean atlasAvailable = atlas;
		for (int symbol = 0; symbol < visibleSymbols; symbol++) {
			int fill = HudMath.energyFillColumn(halfUnits, symbol);
			int x = HudLayout.energySymbolX(bounds, symbol);
			if (com.powers.hud.EnergyAssetDecision.resolve(atlasAvailable)
					== com.powers.hud.EnergyAssetDecision.AUTHORED_ATLAS) {
				// The authored half has its bright side on the left. Compose the correct
				// half from empty and full pixels so highlights keep their orientation.
				int split = HudMath.energyStart(fill);
				int row = textureRow(mode) * SYMBOL_SIZE;
				int tint = mode == HudEnergyMode.DARKNESS ? 0xFF000000 : 0xFFFFFFFF;
				if (split > 0) graphics.blit(GuiPipeline.TEXTURED, SYMBOLS, x, bounds.y(), 0,
						row, split, SYMBOL_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT, tint);
				if (split < SYMBOL_SIZE) graphics.blit(GuiPipeline.TEXTURED, SYMBOLS, x + split, bounds.y(),
						2 * SYMBOL_SIZE + split, row, SYMBOL_SIZE - split, SYMBOL_SIZE,
						TEXTURE_WIDTH, TEXTURE_HEIGHT, tint);
				if (mode == HudEnergyMode.DARKNESS) drawAshFacets(graphics, x, bounds.y(), fill);
			} else {
				drawProceduralSymbol(graphics, x, bounds.y(), fill, mode);
			}
		}
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		if (mouseX >= bounds.x() && mouseX < bounds.right()
				&& mouseY >= bounds.y() && mouseY < bounds.bottom()) {
			java.util.List<Component> tooltip = new java.util.ArrayList<>();
			tooltip.add(Component.translatable("tooltip.powers.energy_history",
					ClientPowerState.energyConsumed(), ClientPowerState.energyRestored()));
			var sources = ClientPowerState.energySources();
			var names = com.powers.player.EnergyHistorySource.values();
			for (int index = 0; index < Math.min(sources.size(), names.length); index++) {
				if (sources.get(index) > 0L) tooltip.add(Component.translatable(
						"tooltip.powers.energy_source", names[index].name().toLowerCase(java.util.Locale.ROOT),
						sources.get(index)));
			}
			graphics.setComponentTooltipForNextFrame(client.font, tooltip, mouseX, mouseY);
		}
	}

	/** Keep the atlas silhouette. Two ash facets make half units readable in low light. */
	private static void drawAshFacets(GuiGraphicsExtractor graphics, int x, int y, int fill) {
		graphics.fill(x + 3, y + 2, x + 4, y + 7, fill == 2 ? 0xFFBBBBBB : 0xFF343434);
		graphics.fill(x + 2, y + 3, x + 3, y + 6, fill == 2 ? 0xFF797979 : 0xFF343434);
		graphics.fill(x + 5, y + 2, x + 6, y + 7, fill > 0 ? 0xFF888888 : 0xFF343434);
		graphics.fill(x + 6, y + 3, x + 7, y + 6, fill > 0 ? 0xFF5D5D5D : 0xFF343434);
	}

	private static void drawProceduralSymbol(GuiGraphicsExtractor graphics, int x, int y,
			int fill, HudEnergyMode mode) {
		int colour = switch (mode) {
			case NORMAL -> 0xFF33CC66;
			case EMPTY -> 0xFF777777;
			case DAMPENED -> 0xFFAA55CC;
			case DARKNESS -> 0xFF101010;
			case PROJECTION -> 0xFF55CCEE;
		};
		graphics.outline(x, y, SYMBOL_SIZE, SYMBOL_SIZE, 0xFFFFFFFF);
		if (mode == HudEnergyMode.DARKNESS) {
			graphics.fill(x + 1, y + 1, x + 8, y + 8, colour);
			drawAshFacets(graphics, x, y, fill);
		} else if (fill > 0) graphics.fill(x + Math.max(2, HudMath.energyStart(fill)), y + 2, x + 7, y + 7, colour);
	}

	private static int textureRow(HudEnergyMode mode) {
		return switch (mode) {
			case NORMAL -> 0;
			case EMPTY -> 1;
			case DAMPENED -> 2;
			case DARKNESS -> 3;
			case PROJECTION -> 4;
		};
	}

}
