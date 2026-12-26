package com.powers.client.screen;
import com.mojang.blaze3d.platform.InputConstants;
import com.powers.item.artifact.ArtifactWheelRules;
import com.powers.item.artifact.ArtifactActionDefinition;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.item.artifact.ArtifactCatalogueRules;
import com.powers.item.artifact.ArtifactCatalogueTab;
import com.powers.item.artifact.ArtifactCatalogueViewModel;
import com.powers.item.artifact.ArtifactFavouriteRules;
import com.powers.network.ShadowSwordPackets;
import com.powers.power.abilities.SizeMorphRules;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;
/** Fixed-widget virtual catalogue and server-authoritative eight-slot loadout editor. */
public final class ArtifactCatalogueScreen extends Screen {
	private ArtifactMenuState state;
	private ArtifactCatalogueRules.Layout layout;
	private ArtifactCatalogueViewModel model;
	private List<String> favourites;
	private ArtifactActionDefinition selected;
	private final List<ArtifactCatalogueTab> tabs;
	private ArtifactCatalogueTab tab = ArtifactCatalogueTab.ALL;
	private final List<CatalogueActionButton> actionButtons = new ArrayList<>();
	private final List<Button> tabButtons = new ArrayList<>();
	private final List<CatalogueSlotButton> favouriteButtons = new ArrayList<>();
	private EditBox searchBox;
	private CatalogueHeader header;
	private CycleButton<Integer> sizeMorphControl;
	private CycleButton<Integer> gravityControl;
	private Button selectButton;
	private String query = "";
	private int sizeMorphOption;
	private int gravityOption;
	private int actionWidgetAllocations;
	private int openTicks;
	private boolean lastBindNonOptimistic = true;
	ArtifactCatalogueScreen(ArtifactMenuState state) {
		super(Component.translatable("screen.powers.artifact.catalogue.title"));
		this.state = state;
		this.tabs = ArtifactCatalogueTab.forActions(state.actions());
		this.sizeMorphOption = state.sizeMorphOption();
		this.gravityOption = gravityOption(state);
		this.favourites = state.favourites();
	}
	@Override
	protected void init() {
		layout = ArtifactCatalogueRules.layout(width, height, state.actions().size());
		String preservedSelection = model == null ? state.selectedKey() : model.selectedKey();
		ArtifactCatalogueTab preservedTab = model == null ? tab : model.tab();
		model = new ArtifactCatalogueViewModel(state.revision(), byName(state), favourites,
				state.recents(), preservedSelection, action -> ArtifactMenuState.plainName(action).getString(),
				layout.columns(), layout.rows());
		model.setFilter(preservedTab, query);
		tab = preservedTab;
		int left = layout.panelX();
		int top = layout.panelY();
		EditBox previousSearch = searchBox;
		int searchWidth = Math.min(205, layout.panelWidth() / 2);
		searchBox = addRenderableWidget(new EditBox(font, left + layout.panelWidth() - 8 - searchWidth, top + 8,
				searchWidth, 18, previousSearch,
				Component.translatable("screen.powers.artifact.catalogue.search")));
		if (previousSearch == null) searchBox.setValue(query);
		searchBox.setMaxLength(48);
		searchBox.setHint(Component.translatable("screen.powers.artifact.catalogue.search_hint"));
		tabButtons.clear();
		int tabY = top + 28;
		int tabX = left + 8;
		int gap = layout.panelWidth() >= 400 ? 3 : 1;
		int usable = layout.panelWidth() - 16 - gap * (tabs.size() - 1);
		List<Component> labels = tabs.stream().map(ArtifactCatalogueScreen::tabLabel).toList();
		int extra = usable - labels.stream().mapToInt(label -> font.width(label)).sum();
		for (int index = 0; index < tabs.size(); index++) {
			ArtifactCatalogueTab value = tabs.get(index);
			int tabWidth = extra < 0 ? usable / tabs.size()
					: font.width(labels.get(index)) + extra / tabs.size() + (index < extra % tabs.size() ? 1 : 0);
			Button button = addRenderableWidget(new CatalogueTabButton(font, tabX, tabY, tabWidth,
					labels.get(index), () -> {
				searchBox.setValue("");
				query = "";
				setTab(value);
			}));
			tabX += tabWidth + gap;
			tabButtons.add(button);
		}
		actionButtons.clear();
		actionWidgetAllocations = 0;
		int contentLeft = left + 8;
		int contentTop = top + ArtifactCatalogueRules.LIST_TOP;
		int columnGap = ArtifactCatalogueRules.COLUMN_GAP;
		int columnWidth = layout.columnWidth();
		for (int slot = 0; slot < model.poolSize(); slot++) {
			int column = ArtifactCatalogueRules.columnForSlot(slot, layout.rows());
			int row = ArtifactCatalogueRules.rowForSlot(slot, layout.rows());
			int visibleSlot = slot;
			CatalogueActionButton button = new CatalogueActionButton(font,
					contentLeft + column * (columnWidth + columnGap), contentTop + row * ArtifactCatalogueRules.ROW_STEP,
					columnWidth, accent(), () -> selectSlot(visibleSlot), this::choose);
			actionButtons.add(addRenderableWidget(button));
			actionWidgetAllocations++;
		}
		int favouritesY = top + layout.panelHeight() - 26;
		addSelectionControls(left, favouritesY - 21);
		favouriteButtons.clear();
		int favouriteWidth = (layout.panelWidth() - 30) / ArtifactFavouriteRules.SLOT_COUNT;
		for (int slot = 0; slot < ArtifactFavouriteRules.SLOT_COUNT; slot++) {
			int favouriteSlot = slot;
			favouriteButtons.add(addRenderableWidget(new CatalogueSlotButton(font,
					left + 8 + slot * (favouriteWidth + 2), favouritesY, favouriteWidth, slot + 1,
					() -> assign(favouriteSlot))));
		}
		refreshWidgets();
		setInitialFocus(searchBox);
	}
	@Override
	public boolean isPauseScreen() { return false; }

	@Override
	public void tick() {
		openTicks++;
		for (CatalogueActionButton row : actionButtons) row.updateCooldown(openTicks);
		refreshSearch();
	}

	private void refreshSearch() {
		if (searchBox != null && !searchBox.getValue().equals(query)) {
			query = searchBox.getValue();
			model.setFilter(tab, query);
			refreshWidgets();
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount,
			double verticalAmount) {
		if (verticalAmount != 0.0 && insidePanel(mouseX, mouseY)) {
			int before = model.firstVisibleIndex();
			int step = Math.clamp(Math.round(Math.abs(verticalAmount) * layout.columns()), 1, model.poolSize());
			model.scrollRows(verticalAmount > 0.0 ? -step : step);
			if (model.firstVisibleIndex() != before) refreshWidgets();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}
	@Override
	public boolean keyPressed(KeyEvent event) {
		// Pasting a name and pressing Enter can arrive within the same client tick.
		refreshSearch();
		int slot = ArtifactWheelRules.numberSlot(event.key());
		if (slot >= 0 && !searchBox.isFocused() && !event.repeat() && selected != null) {
			assign(slot);
			return true;
		}
		if (PowersMenuChrome.enter(event)) {
			if (getFocused() instanceof CatalogueActionButton row && row.action != null) {
				if (row.action == selected) choose();
				else selectSlot(actionButtons.indexOf(row));
				return true;
			}
			if (searchBox.isFocused() && model.filteredCount() == 1) {
				selectSlot(0);
				choose();
				return true;
			}
		}
		int delta = switch (event.key()) {
			case InputConstants.KEY_UP -> -1;
			case InputConstants.KEY_DOWN -> 1;
			case InputConstants.KEY_LEFT -> -layout.rows();
			case InputConstants.KEY_RIGHT -> layout.rows();
			case InputConstants.KEY_PAGEUP -> -model.poolSize();
			case InputConstants.KEY_PAGEDOWN -> model.poolSize();
			default -> 0;
		};
		boolean horizontalEditing = searchBox != null && searchBox.isFocused()
				&& (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_RIGHT);
		if (delta != 0 && !horizontalEditing) {
			if (searchBox.isFocused() && Math.abs(delta) == 1 && !model.visible().isEmpty()) {
				selectSlot(delta > 0 ? 0 : model.visible().size() - 1);
			} else {
				model.moveSelection(delta);
				refreshWidgets();
				focusSelectedButton();
			}
			return true;
		}
		return super.keyPressed(event);
	}
	/** Applies a newer server-authored menu without losing a still-valid local catalogue context. */
	public boolean acceptRefresh(ArtifactMenuState next) {
		if (next == null || next.alignment() != state.alignment()) return false;
		state = next;
		openTicks = 0;
		favourites = next.favourites();
		sizeMorphOption = next.sizeMorphOption();
		gravityOption = gravityOption(next);
		if (model != null) {
			model.refresh(next.revision(), byName(next), favourites, next.recents(),
					next.selectedKey(), action -> ArtifactMenuState.plainName(action).getString());
			refreshWidgets();
		}
		return true;
	}

	/** Sort localized names only on open or server refresh. Saved and Recent keep their own ordering. */
	private static List<ArtifactActionDefinition> byName(ArtifactMenuState state) {
		return state.actions().stream().map(action -> Map.entry(action, ArtifactMenuState.plainName(action).getString()))
				.sorted(Map.Entry.comparingByValue(String.CASE_INSENSITIVE_ORDER))
				.map(Map.Entry::getKey).toList();
	}

	private void setTab(ArtifactCatalogueTab value) {
		tab = value;
		model.setFilter(tab, query);
		refreshWidgets();
	}

	private void addSelectionControls(int left, int y) {
		int panelWidth = layout.panelWidth();
		sizeMorphControl = addRenderableWidget(CycleButton.<Integer>builder(
				option -> Component.literal(SizeMorphRules.scale(option) + "×"), () -> sizeMorphOption)
				.withValues(IntStream.range(0, SizeMorphRules.scales().size()).boxed().toList())
				.displayOnlyValue().create(left + 8, y, panelWidth / 2 - 12, 18,
						Component.translatable("screen.powers.shadow_sword.variant"),
						(button, option) -> sizeMorphOption = option));
		gravityControl = addRenderableWidget(CycleButton.<Integer>builder(
				option -> Component.translatable(switch (option) {
					case 0 -> "ability.powers.gravity_displacement.mode.pull";
					case 1 -> "ability.powers.gravity_displacement.mode.orbit";
					default -> "ability.powers.gravity_displacement.mode.repel";
				}), () -> gravityOption).withValues(List.of(0, 1, 2)).displayOnlyValue()
				.create(left + 8, y, panelWidth / 2 - 12, 18,
						Component.translatable("screen.powers.shadow_sword.variant"),
						(button, option) -> gravityOption = option));
		selectButton = addRenderableWidget(Button.builder(
				Component.translatable("screen.powers.artifact.catalogue.select"), ignored -> choose())
				.bounds(left + panelWidth - 8 - CatalogueHeader.EQUIP_WIDTH, y, CatalogueHeader.EQUIP_WIDTH, 18).build());
	}

	private void selectSlot(int slot) {
		model.selectVisible(slot);
		refreshWidgets();
		focusSelectedButton();
	}

	private void assign(int slot) {
		ArtifactCatalogueViewModel.BindingIntent binding = model.bind(slot);
		if (binding == null || selected == null || state.locked(selected)) return;
		List<String> beforeSend = favourites;
		ClientPlayNetworking.send(new ShadowSwordPackets.BindFavouritePayload(
				state.revision(), state.alignment().serializedName(), binding.slot(), binding.actionKey()));
		lastBindNonOptimistic = favourites.equals(beforeSend);
	}

	private void choose() {
		if (selected == null || state.locked(selected)) return;
		int option = switch (selected.abilityId()) {
			case "size_shift" -> selected.key().equals("crystal/size_shift") ? -1 : sizeMorphOption;
			case "gravity_displacement" -> gravityOption;
			default -> -1;
		};
		ClientPlayNetworking.send(new ShadowSwordPackets.SelectPayload(
				state.revision(), state.alignment().serializedName(), selected.key(), option));
		minecraft.gui.setScreen(null);
	}

	private void refreshWidgets() {
		selected = model.selected();
		refreshActionWidgets();
		for (int index = 0; index < tabButtons.size(); index++) {
			tabButtons.get(index).active = !query.isBlank()
					|| tabs.get(index) != tab;
		}
		boolean selectable = selected != null && !state.locked(selected);
		if (selectButton != null) selectButton.active = selectable;
		if (sizeMorphControl != null) sizeMorphControl.setVisible(selected != null
				&& selected.key().equals("innate/size_shift"));
		if (gravityControl != null) gravityControl.setVisible(selected != null
				&& selected.abilityId().equals("gravity_displacement"));
		for (var slot : favouriteButtons) slot.refresh(state, selected, selectable);
	}

	private void refreshActionWidgets() {
		if (model == null) return;
		List<ArtifactActionDefinition> visible = model.visible();
		header = CatalogueHeader.measure(font, layout, state, model, searchBox.getX());
		for (int slot = 0; slot < actionButtons.size(); slot++) {
			ArtifactActionDefinition action = slot < visible.size() ? visible.get(slot) : null;
			actionButtons.get(slot).bind(state, action, action != null && action == selected, openTicks);
		}
		if (getFocused() instanceof CatalogueActionButton focused && (!focused.isVisible() || focused.action == null
				|| !focused.action.key().equals(model.selectedKey()))) {
			setFocused(searchBox);
		}
	}

	private void focusSelectedButton() {
		for (CatalogueActionButton button : actionButtons) {
			if (button.isVisible() && button.action != null
					&& button.action.key().equals(model.selectedKey())) {
				setFocused(button);
				return;
			}
		}
		setFocused(searchBox);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(new ShadowSwordScreen(state.advanced(openTicks)));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int left = layout.panelX(), top = layout.panelY();
		PowersMenuChrome.frame(graphics, left, top, layout.panelWidth(), layout.panelHeight());
		graphics.fill(left + 6, top + ArtifactCatalogueRules.LIST_TOP - 2, left + layout.panelWidth() - 6,
				top + layout.panelHeight() - ArtifactCatalogueRules.FOOTER + 1, 0xFF171717);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		header.draw(graphics, font, layout, model);
	}

	int actionWidgetCount() { return actionButtons.size(); }

	int actionWidgetAllocations() { return actionWidgetAllocations; }

	int filteredCount() { return model == null ? 0 : model.filteredCount(); }

	String firstActionLabel() {
		return actionButtons.isEmpty() || !actionButtons.getFirst().isVisible()
				? "" : actionButtons.getFirst().getMessage().getString();
	}

	void verificationQuery(String value, ArtifactCatalogueTab filter) {
		query = value == null ? "" : value;
		if (searchBox != null) searchBox.setValue(query);
		setTab(filter);
	}

	void verificationSearchValue(String value) {
		if (searchBox != null) searchBox.setValue(value == null ? "" : value);
	}

	String selectedKey() { return model == null ? state.selectedKey() : model.selectedKey(); }

	String focusedActionKey() {
		return getFocused() instanceof CatalogueActionButton button && button.action != null
				? button.action.key() : "";
	}

	String focusedNarrationText() {
		return getFocused() instanceof CatalogueActionButton button ? button.getMessage().getString() : "";
	}

	boolean hiddenActionHasFocus() {
		return getFocused() instanceof CatalogueActionButton button && !button.isVisible();
	}

	String favouriteKey(int slot) { return slot >= 0 && slot < favourites.size() ? favourites.get(slot) : ""; }

	int firstVisibleIndex() { return model == null ? 0 : model.firstVisibleIndex(); }

	boolean lastBindNonOptimistic() { return lastBindNonOptimistic; }

	boolean noCategoryTabSelected() {
		return !tabButtons.isEmpty() && tabButtons.stream().allMatch(button -> button.active);
	}

	String selectedCategoryTab() {
		for (int index = 0; index < tabButtons.size(); index++) {
			if (!tabButtons.get(index).active) return tabs.get(index).name();
		}
		return "";
	}

	void verificationKey(int key) {
		keyPressed(new KeyEvent(key, 0, 0, false));
	}

	ArtifactMenuState verificationState() { return state; }

	private boolean insidePanel(double x, double y) {
		return x >= layout.panelX() && x < layout.panelX() + layout.panelWidth()
				&& y >= layout.panelY() + ArtifactCatalogueRules.LIST_TOP
				&& y < layout.panelY() + layout.panelHeight() - ArtifactCatalogueRules.FOOTER;
	}

	private int accent() {
		return state.alignment() == ArtifactAlignment.DARKNESS ? 0xFFCECECE : 0xFFFFE7A0;
	}

	private static Component tabLabel(ArtifactCatalogueTab value) {
		return Component.translatable("screen.powers.artifact.catalogue.tab."
				+ value.name().toLowerCase(Locale.ROOT));
	}

	private static int gravityOption(ArtifactMenuState state) {
		ArtifactActionDefinition gravity = state.actions().stream()
				.filter(action -> action.abilityId().equals("gravity_displacement"))
				.findFirst().orElse(null);
		return gravity == null ? 1 : com.powers.item.artifact.ArtifactMenuRules
				.normalizeGravityOption(state.variant(gravity));
	}

}
