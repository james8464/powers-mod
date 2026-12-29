package com.powers.client.screen;

import com.powers.PowersItems;
import com.powers.client.ClientPowerState;
import com.powers.network.PowersPackets;
import com.powers.network.ShadowSwordPackets;
import com.powers.power.abilities.DelayedTravelRules;
import com.powers.power.travel.TeleportDimensionMenu;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Responsive, texture-backed destination ritual for time-shift travel. */
public final class TeleportInputScreen extends Screen {
	public enum OwnerSurface { INNATE, ARTIFACT }

	private record DimEntry(String id, Component label) {
	}

	private static final int PANEL_WIDTH = 256;
	private static final int PANEL_HEIGHT = 192;
	private static final List<String> FALLBACK_DIMENSIONS = List.of(
			"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end",
			"powers:dark_realm", "powers:light_realm");

	private final int slot;
	private final String artifactAlignment;
	private final long actionRevision;
	private final String artifactActionKey;
	private final OwnerSurface ownerSurface;
	private List<DimEntry> available = List.of();
	private EditBox xField;
	private EditBox yField;
	private EditBox zField;
	private EditBox targetNameField;
	private CycleButton<Integer> dimensionButton;
	private int dimensionIndex;
	private int mode;
	private Component error;
	private Vec3 preview;

	public TeleportInputScreen(int slot) {
		this(slot, null, 0L, "", OwnerSurface.INNATE);
	}

	private TeleportInputScreen(int slot, String artifactAlignment, long actionRevision,
			String artifactActionKey, OwnerSurface ownerSurface) {
		super(Component.translatable("screen.powers.teleport"));
		this.slot = slot;
		this.artifactAlignment = artifactAlignment;
		this.actionRevision = actionRevision;
		this.artifactActionKey = artifactActionKey;
		this.ownerSurface = ownerSurface;
	}

	public static TeleportInputScreen shadowSword() {
		return artifact("darkness");
	}

	public static TeleportInputScreen artifact(String alignment) {
		return artifact(com.powers.client.ClientActionRegistry.revision(), alignment,
				com.powers.client.ClientActionRegistry.artifactActionKey(
						com.powers.item.artifact.ArtifactAlignment.fromSerialized(alignment)));
	}

	public static TeleportInputScreen artifact(long revision, String alignment, String actionKey) {
		return new TeleportInputScreen(-1, alignment, revision, actionKey, OwnerSurface.ARTIFACT);
	}

	public OwnerSurface ownerSurface() {
		return ownerSurface;
	}

	/** Drives the production validation state during renderer acceptance. */
	public boolean submitAcceptanceCoordinates(String x, String y, String z) {
		if (xField == null || yField == null || zField == null) return false;
		xField.setValue(x);
		yField.setValue(y);
		zField.setValue(z);
		confirm();
		return error != null;
	}

	@Override
	protected void init() {
		int left = panelX();
		int top = panelY();
		String previousId = available.isEmpty() ? "" : available.get(dimensionIndex).id();
		available = TeleportDimensionMenu.visibleIds(serverDimensionIds(), ClientPowerState.canSeeDarkRealm())
				.stream().map(this::dimensionEntry).toList();
		dimensionIndex = 0;
		for (int i = 0; i < available.size(); i++) {
			if (previousId.equals(available.get(i).id())) dimensionIndex = i;
		}
		List<Integer> dimensionValues = java.util.stream.IntStream.range(0, available.size()).boxed().toList();

		addRenderableWidget(CycleButton.<Integer>builder(this::modeName, () -> mode)
				.withValues(artifactAlignment == null ? List.of(0, 1) : List.of(0)).displayOnlyValue()
				.create(left + 20, top + 32, 216, 20,
						Component.translatable("screen.powers.teleport.mode"), (button, value) -> {
							mode = value;
							error = null;
							updateModeWidgets();
						})).active = artifactAlignment == null;

		xField = coordinateField(xField, left + 20, top + 70, "screen.powers.teleport.x", 68);
		yField = coordinateField(yField, left + 94, top + 70, "screen.powers.teleport.y", 68);
		zField = coordinateField(zField, left + 168, top + 70, "screen.powers.teleport.z", 68);
		dimensionButton = addRenderableWidget(CycleButton.<Integer>builder(
				index -> available.get(index).label(), () -> dimensionIndex)
				.withValues(dimensionValues).displayOnlyValue()
				.create(left + 20, top + 98, 216, 20,
						Component.translatable("screen.powers.teleport.dimension"),
						(button, value) -> {
							dimensionIndex = value;
							button.setTooltip(Tooltip.create(Component.literal(available.get(value).id())));
						}));
		dimensionButton.setTooltip(Tooltip.create(Component.literal(available.get(dimensionIndex).id())));

		targetNameField = addRenderableWidget(new EditBox(font, left + 20, top + 76, 216, 20, targetNameField,
				Component.translatable("screen.powers.teleport.target")));
		targetNameField.setHint(Component.translatable("screen.powers.teleport.target_hint"));
		targetNameField.setMaxLength(64);
		targetNameField.setResponder(value -> error = null);
		addRenderableWidget(Button.builder(Component.translatable("screen.powers.teleport.go"),
				button -> confirm()).bounds(left + 20, top + 146, 106, 20).build());
		addRenderableWidget(Button.builder(net.minecraft.network.chat.CommonComponents.GUI_CANCEL, button -> onClose())
				.bounds(left + 130, top + 146, 106, 20).build());
		updateModeWidgets();
	}

	private EditBox coordinateField(EditBox previous, int x, int y, String narrationKey, int width) {
		EditBox field = addRenderableWidget(new EditBox(font, x, y, width, 20, previous,
				Component.translatable(narrationKey)));

		field.setMaxLength(24);
		field.setResponder(value -> {
			error = null;
			preview = coordinates();
		});
		return field;
	}

	private Vec3 coordinates() {
		try {
			double x = Double.parseDouble(xField.getValue().trim());
			double y = Double.parseDouble(yField.getValue().trim());
			double z = Double.parseDouble(zField.getValue().trim());
			return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z) ? new Vec3(x, y, z) : null;
		} catch (NumberFormatException incomplete) {
			return null;
		}
	}

	private Component crossingHint() {
		var player = Minecraft.getInstance().player;
		if (preview != null && player != null && !available.isEmpty()) {
			boolean local = player.level().dimension().identifier().toString().equals(available.get(dimensionIndex).id());
			double distance = player.distanceToSqr(preview);
			if (DelayedTravelRules.quiet(true, local, player.getOffhandItem().is(PowersItems.RED_CRYSTAL), distance))
				return Component.translatable("screen.powers.teleport.quiet", (int) Math.ceil(Math.sqrt(distance)));
		}
		return Component.translatable("screen.powers.teleport.quiet_hint", DelayedTravelRules.QUIET_RANGE);
	}

	private List<String> serverDimensionIds() {
		var connection = Minecraft.getInstance().getConnection();
		return connection == null || connection.levels().isEmpty() ? FALLBACK_DIMENSIONS
				: connection.levels().stream().map(key -> key.identifier().toString()).toList();
	}

	private DimEntry dimensionEntry(String id) {
		Identifier parsed = Identifier.tryParse(id);
		if (parsed == null) return new DimEntry(id, Component.literal(id));
		String key = "dimension." + parsed.getNamespace() + "." + parsed.getPath();
		return new DimEntry(id, Component.translatableWithFallback(key, id));
	}

	private Component modeName(int value) {
		return Component.translatable(value == 0
				? "screen.powers.teleport.mode_self" : "screen.powers.teleport.mode_player");
	}

	private void updateModeWidgets() {
		if (xField == null) return;
		boolean coordinates = mode == 0;
		xField.setVisible(coordinates);
		yField.setVisible(coordinates);
		zField.setVisible(coordinates);
		dimensionButton.setVisible(coordinates);
		targetNameField.setVisible(mode == 1);
		setInitialFocus(coordinates ? xField : targetNameField);
	}

	private void confirm() {
		error = null;
		String target = targetNameField.getValue().trim();
		if (mode != 0 && target.isEmpty()) {
			error = Component.translatable("screen.powers.teleport.target_required");
			return;
		}
		if (mode == 1) {
			ClientPowerState.markingSlot = slot;
			ClientPowerState.markingTicks = 200;
			ClientPlayNetworking.send(new PowersPackets.TeleportRequestPayload(
					slot, 0, 0, 0,
					ResourceKey.create(Registries.DIMENSION,
							Identifier.fromNamespaceAndPath("minecraft", "overworld")), target, true));
		} else {
			Vec3 point = coordinates();
			if (point == null) {
				error = Component.translatable("screen.powers.teleport.invalid");
				return;
			}
			Identifier id = Identifier.tryParse(available.get(dimensionIndex).id());
			if (id == null) throw new IllegalStateException("Registered dimension ID became invalid");
			ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
			if (artifactAlignment != null) {
				ClientPlayNetworking.send(new ShadowSwordPackets.TeleportPayload(
						actionRevision, artifactAlignment, artifactActionKey,
						point.x, point.y, point.z, key, ""));
			} else {
				ClientPlayNetworking.send(new PowersPackets.TeleportRequestPayload(
						slot, point.x, point.y, point.z, key, "", false));
			}
		}
		onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (getFocused() instanceof EditBox && PowersMenuChrome.enter(event)) {
			confirm();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		PowersMenuChrome.frame(graphics, panelX(), panelY(), PANEL_WIDTH, PANEL_HEIGHT);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		PowersMenuChrome.title(graphics, font, title, width / 2, panelY() + 14, 200);
		if (mode == 0) {
			if (error == null) PowersMenuChrome.title(graphics, font, crossingHint(), width / 2, panelY() + 128, 234);
			for (EditBox field : List.of(xField, yField, zField)) {
				graphics.centeredText(font, field.getMessage(), field.getX() + 34, panelY() + 57, 0xFFFFFFFF);
			}
		}
		if (error != null) graphics.centeredText(font, error, width / 2, panelY() + 128, 0xFFFF7777);
	}

	private int panelX() {
		return (width - PANEL_WIDTH) / 2;
	}

	private int panelY() {
		return Math.max(8, (height - PANEL_HEIGHT) / 2);
	}
}
