package com.powers.client.screen;

import com.powers.client.AbilityGlyphRenderer;
import com.powers.client.ClientInteractionPreferences;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.network.ShadowSwordPackets;
import com.powers.power.abilities.SizeMorphRules;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Non-pausing eight-favourite artifact wheel backed by server-authored menu state. */
public final class ShadowSwordScreen extends Screen {
	private final ArtifactMenuState state;
	private List<String> favourites;
	private int hovered = ArtifactWheelRules.NONE;
	private int openTicks;

	public ShadowSwordScreen(long revision, String alignment, String initialKey, int rank,
			int sizeMorphOption, int energy,
			List<String> favourites,
			List<com.powers.item.artifact.ArtifactActionSnapshot> snapshots) {
		this(revision, alignment, initialKey, rank, sizeMorphOption, energy, favourites,
				List.of(), snapshots);
	}

	public ShadowSwordScreen(long revision, String alignment, String initialKey, int rank,
			int sizeMorphOption, int energy, List<String> favourites, List<String> recents,
			List<com.powers.item.artifact.ArtifactActionSnapshot> snapshots) {
		this(ArtifactMenuState.fromPacket(revision, alignment, initialKey, rank,
				sizeMorphOption, energy, favourites, recents, snapshots));
	}

	ShadowSwordScreen(ArtifactMenuState state) {
		super(Component.translatable("screen.powers.artifact.wheel.title"));
		this.state = state;
		this.favourites = state.favourites();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		openTicks++;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		// The wheel deliberately leaves gameplay visible and unpaused.
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		ArtifactWheelRules.Layout layout = ArtifactWheelRules.layout(width, height);
		int target = ArtifactWheelRules.targetAt(width / 2, wheelCenterY(), event.x(), event.y(),
				layout.outerRadius());
		if (target == ArtifactWheelRules.CENTER) {
			openCatalogue();
			return true;
		}
		if (target >= 0) {
			choose(target);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int slot = ArtifactWheelRules.numberSlot(event.key());
		if (slot >= 0) {
			choose(slot);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		ArtifactWheelRules.ReleaseAction release = ArtifactWheelRules.releaseAction(
				ClientInteractionPreferences.releaseToCast(), event.key(), hovered);
		if (release != ArtifactWheelRules.ReleaseAction.NONE) {
			choose(hovered, release == ArtifactWheelRules.ReleaseAction.CAST);
			return true;
		}
		return super.keyReleased(event);
	}

	private void choose(int slot) {
		choose(slot, false);
	}

	private void choose(int slot, boolean cast) {
		if (slot < 0 || slot >= favourites.size()) return;
		ArtifactActionDefinition action = state.action(favourites.get(slot));
		if (action == null || state.locked(action)) return;
		ClientPlayNetworking.send(cast
				? new ShadowSwordPackets.CommitPayload(state.revision(), state.alignment().serializedName(),
						action.key(), state.optionFor(action))
				: new ShadowSwordPackets.SelectPayload(state.revision(), state.alignment().serializedName(),
						action.key(), state.optionFor(action)));
		onClose();
	}

	/** Confirm that the server acknowledged a scripted library binding on this wheel. */
	public boolean hasAcceptanceBinding(String alignment, String key) {
		return state.alignment().serializedName().equals(alignment)
				&& !favourites.isEmpty() && favourites.getFirst().equals(key)
				&& state.action(key) != null && !state.locked(state.action(key));
	}

	private void openCatalogue() {
		minecraft.gui.setScreen(new ArtifactCatalogueScreen(state));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int centerX = width / 2;
		int centerY = wheelCenterY();
		ArtifactWheelRules.Layout layout = ArtifactWheelRules.layout(width, height);
		hovered = ArtifactWheelRules.targetAt(centerX, centerY, graphics.mouseX(), graphics.mouseY(),
				layout.outerRadius());
		drawWheel(graphics, centerX, centerY, layout);
		int titleY = Math.max(8, centerY - layout.outerRadius() - 19);
		graphics.fill(centerX - 80, titleY - 3, centerX + 80, titleY + 10, 0xDF101010);
		graphics.centeredText(font, title, centerX, titleY, accent());
		Component secondary = Component.translatable(ClientInteractionPreferences.releaseToCast()
				? "screen.powers.artifact.wheel.hint_cast" : "screen.powers.artifact.wheel.hint");
		if (hovered >= 0) {
			ArtifactActionDefinition action = state.action(favourites.get(hovered));
			if (action != null) secondary = state.actionName(action);
		}
		PowersMenuChrome.heading(graphics, font, secondary, centerX, titleY + 13,
				Math.min(width - 8, font.width(secondary) + 12));
	}

	private void drawWheel(GuiGraphicsExtractor graphics, int centerX, int centerY,
			ArtifactWheelRules.Layout layout) {
		for (int slot = 0; slot < ArtifactWheelRules.SLOT_COUNT; slot++) {
			double angle = -Math.PI / 2.0 + slot * Math.PI * 2.0 / ArtifactWheelRules.SLOT_COUNT;
			int glyphX = centerX + (int) Math.round(Math.cos(angle) * layout.glyphRadius());
			int glyphY = centerY + (int) Math.round(Math.sin(angle) * layout.verticalGlyphRadius());
			drawSegment(graphics, glyphX, glyphY, slot == hovered);
			ArtifactActionDefinition action = state.action(favourites.get(slot));
			int color = action == null || state.locked(action)
					? 0xFF666666 : action.key().equals(state.selectedKey()) ? 0xFFFFFFFF : accent();
			AbilityGlyphRenderer.draw(graphics, action == null ? null : action.abilityId(),
					glyphX, glyphY, color);
			graphics.text(font, Integer.toString(slot + 1), glyphX - 14, glyphY - 13,
					slot == hovered ? 0xFFFFFFFF : 0xFFAAAAAA, true);
			if (action != null) drawLiveStatus(graphics, action, glyphX, glyphY, layout, slot == hovered);
		}
		int centerColor = hovered == ArtifactWheelRules.CENTER ? 0xE0545454 : 0xD0101010;
		graphics.fill(centerX - 31, centerY - 11, centerX + 31, centerY + 11, centerColor);
		graphics.fill(centerX - 28, centerY - 8, centerX + 28, centerY + 8, 0xEE080808);
		graphics.centeredText(font, Component.translatable("screen.powers.artifact.wheel.catalogue"),
				centerX, centerY - 4, hovered == ArtifactWheelRules.CENTER ? 0xFFFFFFFF : accent());
	}

	private void drawLiveStatus(GuiGraphicsExtractor graphics, ArtifactActionDefinition action,
			int glyphX, int glyphY, ArtifactWheelRules.Layout layout, boolean details) {
		ArtifactWheelRules.SegmentStatus status = ArtifactWheelRules.segmentStatus(
				state.cost(action), state.energy(),
				ArtifactWheelRules.remainingCooldown(state.cooldown(action), openTicks),
				state.cooldownMaximum(action),
				state.active(action), state.locked(action), state.variant(action));
		String fullName = state.actionName(action).getString();
		String name = font.width(fullName) <= layout.nameWidth() ? fullName
				: ArtifactWheelRules.compactLabel(fullName, Math.max(4, layout.nameWidth() / 6));
		int halfWidth = Math.max(14, (font.width(name) + 1) / 2 + 2);
		graphics.fill(glyphX - halfWidth, glyphY + 8, glyphX + halfWidth, glyphY + (details ? 28 : 19), 0xC0000000);
		graphics.centeredText(font, name, glyphX, glyphY + 9,
				status.locked() ? 0xFFADADAD : 0xFFE8E8E8);
		int costY = glyphY + 18;
		String variant = switch (action.abilityId()) {
			case "size_shift" -> status.variant() >= 0 && SizeMorphRules.isValidOption(status.variant())
					? " " + SizeMorphRules.scale(status.variant()) + "×" : "";
			case "gravity_displacement" -> status.variant() >= 0
					? " " + Component.translatable(switch (com.powers.item.artifact.ArtifactMenuRules
							.normalizeGravityOption(status.variant())) {
						case 0 -> "ability.powers.gravity_displacement.mode.pull";
						case 1 -> "ability.powers.gravity_displacement.mode.orbit";
						default -> "ability.powers.gravity_displacement.mode.repel";
					}).getString() : "";
			default -> "";
		};
		if (details) graphics.centeredText(font, status.cost() + "E" + variant, glyphX, costY,
				status.locked() ? 0xFFADADAD
						: status.energySufficient() ? 0xFFBDBDBD : 0xFFFF7777);
		int barLeft = glyphX - 12;
		int barY = details ? costY + 9 : costY + 1;
		if (status.cooldownPips() > 0) {
			graphics.fill(barLeft, barY, barLeft + 24, barY + 2, 0xB0202020);
			graphics.fill(barLeft, barY, barLeft + status.cooldownPips() * 3,
					barY + 2, 0xFFE08A6A);
		}
		if (status.active()) {
			graphics.text(font, "◆", glyphX + 10, glyphY - 14, 0xFF7CFFB2, true);
		}
		if (status.locked()) {
			graphics.text(font, "×", glyphX - 3, glyphY - 4, 0xFFFF7777, true);
		}
	}

	private void drawSegment(GuiGraphicsExtractor graphics, int glyphX, int glyphY,
			boolean highlighted) {
		int fill = highlighted ? 0xE0545454 : 0xC0202020;
		graphics.fill(glyphX - 12, glyphY - 12, glyphX + 12, glyphY + 12, fill);
		graphics.fill(glyphX - 10, glyphY - 10, glyphX + 10, glyphY + 10, 0xD0080808);
	}

	private int wheelCenterY() {
		return height / 2 - Math.min(25, height / 12);
	}

	private int accent() {
		return state.alignment() == ArtifactAlignment.DARKNESS ? 0xFFCECECE : 0xFFFFE7A0;
	}
}
