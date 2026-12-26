package com.powers.client.screen;

import com.powers.client.ClientInteractionPreferences;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.network.ShadowSwordPackets;
import com.powers.power.abilities.SizeMorphRules;
import com.powers.power.crystals.CrystalSizeShiftRules;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Non-pausing eight-favourite artifact wheel backed by server-authored menu state. */
public final class ShadowSwordScreen extends CastingWheelScreen {
	private final ArtifactMenuState state;
	private final List<String> favourites;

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
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		if (com.powers.client.PowersClient.astrolabeKey.matches(event)) {
			minecraft.gui.setScreen(new AstrolabeScreen());
			return true;
		}
		return super.keyPressed(event);
	}

	@Override protected int slots() { return favourites.size(); }
	@Override protected boolean quickCast() { return true; }

	@Override
	protected void choose(int slot, boolean cast) {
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

	@Override
	protected void center() {
		minecraft.gui.setScreen(new ArtifactCatalogueScreen(state));
	}

	@Override protected Component centerLabel() {
		return Component.translatable("screen.powers.artifact.wheel.catalogue");
	}

	@Override protected Component hint() {
		return Component.translatable(ClientInteractionPreferences.releaseToCast()
				? "screen.powers.artifact.wheel.hint_cast" : "screen.powers.artifact.wheel.hint");
	}

	@Override protected Component name(int slot) {
		var action = state.action(favourites.get(slot));
		return action == null ? hint() : state.actionName(action);
	}

	@Override protected String glyph(int slot) {
		var action = state.action(favourites.get(slot));
		return action == null ? null : action.abilityId();
	}

	@Override protected boolean selected(int slot) { return favourites.get(slot).equals(state.selectedKey()); }

	@Override protected int color(int slot) {
		var action = state.action(favourites.get(slot));
		return action == null || state.locked(action) ? 0xFF666666 : selected(slot) ? 0xFFFFFFFF : accent();
	}

	@Override
	protected void drawStatus(GuiGraphicsExtractor graphics, int slot, int glyphX, int glyphY,
			ArtifactWheelRules.Layout layout, boolean details) {
		var action = state.action(favourites.get(slot));
		if (action == null) return;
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
			case "size_shift" -> {
				if (action.key().equals("crystal/size_shift")) {
					yield CrystalSizeShiftRules.valid(status.variant())
							? " " + CrystalSizeShiftRules.SCALES.get(status.variant()) + "×" : "";
				}
				yield SizeMorphRules.isValidOption(status.variant())
						? " " + SizeMorphRules.scale(status.variant()) + "×" : "";
			}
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

	@Override
	protected int accent() {
		return state.alignment() == ArtifactAlignment.DARKNESS ? 0xFFCECECE : 0xFFFFE7A0;
	}
}
