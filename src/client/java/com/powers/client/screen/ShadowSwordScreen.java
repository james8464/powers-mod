package com.powers.client.screen;

import com.powers.client.ClientActionRegistry;
import net.minecraft.client.Minecraft;

import com.powers.client.ClientInteractionPreferences;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactActionSnapshot;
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
	private final ArtifactActionDefinition[] actions;
	private final ArtifactActionSnapshot[] statuses;
	private final ArtifactIcon[] icons;

	public ShadowSwordScreen(long revision, String alignment, String initialKey, int rank,
			int sizeMorphOption, int energy,
			List<String> favourites,
			List<ArtifactActionSnapshot> snapshots) {
		this(revision, alignment, initialKey, rank, sizeMorphOption, energy, favourites,
				List.of(), snapshots);
	}

	public ShadowSwordScreen(long revision, String alignment, String initialKey, int rank,
			int sizeMorphOption, int energy, List<String> favourites, List<String> recents,
			List<ArtifactActionSnapshot> snapshots) {
		this(ArtifactMenuState.fromPacket(revision, alignment, initialKey, rank,
				sizeMorphOption, energy, favourites, recents, snapshots));
	}

	ShadowSwordScreen(ArtifactMenuState state) {
		super(Component.translatable("screen.powers.artifact.wheel.title"));
		this.state = state;
		this.favourites = state.favourites();
		this.actions = new ArtifactActionDefinition[favourites.size()];
		this.statuses = new ArtifactActionSnapshot[favourites.size()];
		this.icons = new ArtifactIcon[favourites.size()];
		for (int i = 0; i < actions.length; i++) {
			actions[i] = state.action(favourites.get(i));
			icons[i] = ArtifactIcon.of(actions[i]);
			if (actions[i] != null) statuses[i] = state.status(actions[i]);
		}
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
		choose(slot, cast, false);
	}

	@Override
	protected void crouchCast(int slot) {
		choose(slot, true, true);
	}

	private void choose(int slot, boolean cast, boolean crouching) {
		if (slot < 0 || slot >= favourites.size()) return;
		ArtifactActionDefinition action = actions[slot];
		if (action == null || statuses[slot].locked()) return;
		ClientPlayNetworking.send(cast
				? new ShadowSwordPackets.CommitPayload(state.revision(), state.alignment().serializedName(),
						action.key(), state.optionFor(action), crouching)
				: new ShadowSwordPackets.SelectPayload(state.revision(), state.alignment().serializedName(),
						action.key(), state.optionFor(action)));
		onClose();
	}

	/** Apply authoritative slots without stealing focus when a late binding arrives. */
	public static void receive(ShadowSwordPackets.OpenMenuPayload payload) {
		if (payload.refreshOnly() ? !ClientActionRegistry.accept(payload.revision())
				: !ClientActionRegistry.acceptArtifact(payload.revision(), payload.alignment(), payload.selectedKey())) return;
		Minecraft minecraft = Minecraft.getInstance();
		ArtifactMenuState state = ArtifactMenuState.fromPacket(payload.revision(),
				payload.alignment(), payload.selectedKey(), payload.rank(),
				payload.sizeMorphOption(), payload.energy(), payload.favourites(),
				payload.recents(), payload.actions());
		if (minecraft.gui.screen() instanceof ArtifactCatalogueScreen catalogue
				&& catalogue.acceptRefresh(state)) return;
		// A late bind reply must not reopen a closed catalogue or replace another screen.
		if (!payload.refreshOnly() || minecraft.gui.screen() instanceof ShadowSwordScreen wheel
				&& wheel.matchesAlignment(payload.alignment())) {
			minecraft.gui.setScreen(new ShadowSwordScreen(state));
		}
	}

	private boolean matchesAlignment(String alignment) {
		return state.alignment().serializedName().equals(alignment);
	}

	public boolean hasAcceptanceBinding(String alignment, String key) {
		return state.alignment().serializedName().equals(alignment)
				&& !favourites.isEmpty() && favourites.getFirst().equals(key)
				&& actions[0] != null && !statuses[0].locked();
	}

	@Override
	protected void center() {
		minecraft.gui.setScreen(new ArtifactCatalogueScreen(state.advanced(openTicks)));
	}

	@Override protected Component centerLabel() {
		return Component.translatable("screen.powers.artifact.wheel.catalogue");
	}

	@Override protected Component hint() {
		return Component.translatable(ClientInteractionPreferences.releaseToCast()
				? "screen.powers.artifact.wheel.hint_cast" : "screen.powers.artifact.wheel.hint");
	}

	@Override protected Component name(int slot) {
		var action = actions[slot];
		return action == null ? Component.empty() : state.actionName(action);
	}

	@Override protected void drawGlyph(GuiGraphicsExtractor graphics, int slot, int x, int y, int tint) {
		icons[slot].draw(graphics, x, y, tint);
	}

	@Override protected String glyph(int slot) {
		var action = actions[slot];
		return action == null ? null : action.abilityId();
	}

	@Override protected boolean selected(int slot) { return favourites.get(slot).equals(state.selectedKey()); }

	@Override protected int color(int slot) {
		var action = actions[slot];
		return action == null || statuses[slot].locked() ? 0xFF666666 : selected(slot) ? 0xFFFFFFFF : accent();
	}

	@Override
	protected String detail(int slot, String name) {
		var action = actions[slot];
		if (action == null) return Component.translatable("screen.powers.artifact.catalogue.empty_favourite").getString();
		var status = statuses[slot];
		if (status.locked()) return name + "  " + Component.translatable(
				"screen.powers.artifact.row.locked", action.requiredRank()).getString();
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
		return name + variant + "  " + Component.translatable("screen.powers.artifact.row.cost", status.cost()).getString();
	}

	@Override
	protected int detailColor(int slot) {
		var status = statuses[slot];
		if (status == null || status.locked()) return 0xFFC0C0C0;
		return status.cost() > state.energy() ? 0xFFFF8888 : 0xFFFFFFFF;
	}

	@Override
	protected void drawStatus(GuiGraphicsExtractor graphics, int slot, int x, int y) {
		var status = statuses[slot];
		if (status == null) return;
		if (status.cooldownTicks() > openTicks && status.cooldownMaximumTicks() > 0) {
			int remaining = ArtifactWheelRules.remainingCooldown(status.cooldownTicks(), openTicks);
			int pips = ArtifactWheelRules.segmentStatus(status.cost(), state.energy(), remaining,
					status.cooldownMaximumTicks(), status.active(), status.locked(), status.variant()).cooldownPips();
			graphics.fill(x - 12, y + 10, x + 12, y + 12, 0xFF201A16);
			graphics.fill(x - 12, y + 10, x - 12 + pips * 3, y + 12, 0xFFE08A6A);
		}
		if (status.active()) graphics.text(font, "◆", x + 10, y - 12, 0xFF7CFFB2, true);
		if (status.locked()) graphics.text(font, "×", x - 3, y - 4, 0xFFFF7777, true);
	}

	@Override
	protected int accent() {
		return state.alignment() == ArtifactAlignment.DARKNESS ? 0xFFCECECE : 0xFFFFE7A0;
	}
}
