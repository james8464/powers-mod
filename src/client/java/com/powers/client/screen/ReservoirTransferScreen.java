package com.powers.client.screen;

import com.powers.network.RelicPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Exact server-authored reservoir balances with direction-only transfer controls. */
public final class ReservoirTransferScreen extends Screen {
	private final RelicPackets.OpenReservoirPayload state;
	private final Component main;
	private final Component auxiliary;
	private final Component pending;

	public ReservoirTransferScreen(RelicPackets.OpenReservoirPayload state) {
		super(Component.translatable("screen.powers.reservoir.title"));
		this.state = state;
		this.main = Component.translatable("screen.powers.reservoir.main", state.mainEnergy(), state.mainCapacity());
		this.auxiliary = Component.translatable("screen.powers.reservoir.auxiliary", state.auxiliaryEnergy(), state.auxiliaryCapacity());
		this.pending = Component.translatable("screen.powers.reservoir.pending", state.pendingCost(), state.pendingShortfall());
	}

	@Override
	protected void init() {
		int left = width / 2 - 104;
		int y = height / 2 + 26;
		Button store = addRenderableWidget(Button.builder(
				Component.translatable("screen.powers.reservoir.store"), ignored -> transfer(false))
				.bounds(left, y, 100, 20).build());
		store.active = state.mainEnergy() > 0 && state.auxiliaryEnergy() < state.auxiliaryCapacity();
		Button release = addRenderableWidget(Button.builder(
				Component.translatable("screen.powers.reservoir.release"), ignored -> transfer(true))
				.bounds(left + 108, y, 100, 20).build());
		release.active = state.auxiliaryEnergy() > 0 && state.mainEnergy() < state.mainCapacity();
		Button done = addRenderableWidget(Button.builder(net.minecraft.network.chat.CommonComponents.GUI_DONE, ignored -> onClose())
				.bounds(left, y + 24, 208, 20).build());
		setInitialFocus(store.active ? store : release.active ? release : done);
	}

	private void transfer(boolean release) {
		ClientPlayNetworking.send(new RelicPackets.TransferReservoirPayload(state.slot(), release));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		PowersMenuChrome.frame(graphics, width / 2 - 120, height / 2 - 80, 240, 160);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		int center = width / 2;
		int top = height / 2 - 70;
		PowersMenuChrome.meter(graphics, center, top + 33, state.mainEnergy(), state.mainCapacity(), 0xFF65D7EA);
		PowersMenuChrome.meter(graphics, center, top + 57, state.auxiliaryEnergy(), state.auxiliaryCapacity(), 0xFFBE91FF);
		graphics.centeredText(font, title, center, top, 0xFFFFFFFF);
		graphics.centeredText(font, main, center, top + 22, 0xFFFFFFFF);
		graphics.centeredText(font, auxiliary, center, top + 46, 0xFFFFFFFF);
		graphics.centeredText(font, pending, center, top + 74,
				state.pendingShortfall() == 0 ? 0xFF9CFFBE : 0xFFFF8C8C);
	}
}
