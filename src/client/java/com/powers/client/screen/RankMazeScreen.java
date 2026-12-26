package com.powers.client.screen;

import com.powers.PowersMod;
import com.powers.client.ClientPowerState;
import com.powers.network.RankPackets;
import com.powers.progression.RankGraph;
import com.powers.progression.RankGraphRegistry;
import com.powers.progression.RankMazeLayout;
import com.powers.progression.RankNode;
import com.powers.progression.RankPresentation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Interactive, server-authoritative view of the player's non-exclusive title maze. */
public final class RankMazeScreen extends Screen {
	private static final int PANEL_WIDTH = 304;
	private static final int PANEL_HEIGHT = 232;
	private static final int GRAPH_WIDTH = 280;
	private static final int GRAPH_HEIGHT = 138;
	private static final Identifier LIGHT_PANEL =
			PowersMod.id("textures/gui/rank_maze/light_panel.png");
	private static final Identifier DARK_PANEL =
			PowersMod.id("textures/gui/rank_maze/dark_panel.png");

	private RankGraph graph;
	private RankMazeLayout layout;
	private final Map<String, RankMazeLayout.NodeBox> boxes = new HashMap<>();
	private Set<String> completed = Set.of();
	private Set<String> unlockable = Set.of();
	private RankNode selected;
	private int pageStart = -1;
	private int maximum;
	private Component rangeLabel;
	private String selectedTitle;
	private String selectedSummary;
	private Button earlier;
	private Button later;
	private final Map<String, RankNodeButton> buttons = new HashMap<>();
	private Button unlockButton;
	private Button focusButton;

	public RankMazeScreen() {
		super(Component.translatable("screen.powers.rank.title"));
	}

	@Override
	protected void init() {
		boolean darkness = ClientPowerState.darkness();
		graph = darkness ? RankGraphRegistry.darkness() : RankGraphRegistry.light();
		completed = Set.copyOf(ClientPowerState.rankNodes());
		unlockable = graph.unlockable(completed, ClientPowerState.rankDepth());
		layout = RankMazeLayout.arrange(graph, GRAPH_WIDTH, GRAPH_HEIGHT);
		maximum = graph.nodes().stream().mapToInt(RankNode::depth).max().orElse(0);
		buttons.clear();
		boxes.clear();
		int left = panelX() + 12;
		int top = panelY() + 26;
		for (RankMazeLayout.NodeBox box : layout.nodes()) {
			boxes.put(box.id(), box);
			RankNode node = graph.node(box.id());
			if (node == null) continue;
			RankNodeButton button = new RankNodeButton(left + box.x(), top + box.y(),
					box.width(), box.height(), node);
			button.setTooltip(Tooltip.create(Component.literal(node.title() + " · " + perkSummary(node)
					+ RankPresentation.requirements(node, graph, completed, ClientPowerState.rankDepth(), darkness))));
			buttons.put(node.id(), addRenderableWidget(button));
		}

		unlockButton = addRenderableWidget(Button.builder(Component.translatable("screen.powers.rank.unlock"),
				button -> act(false)).bounds(panelX() + 72, panelY() + 207, 76, 18).build());
		focusButton = addRenderableWidget(Button.builder(Component.translatable("screen.powers.rank.focus"),
				button -> act(true)).bounds(panelX() + 156, panelY() + 207, 76, 18).build());
		earlier = addRenderableWidget(Button.builder(Component.literal("<"), button -> showPage(pageStart - 3))
				.bounds(panelX() + 12, panelY() + 27, 24, 18).build());
		later = addRenderableWidget(Button.builder(Component.literal(">"), button -> showPage(pageStart + 3))
				.bounds(panelX() + PANEL_WIDTH - 36, panelY() + 27, 24, 18).build());
		if (selected == null || graph.node(selected.id()) == null) selected = focusedNode();
		showPage(pageStart < 0 ? selected.depth() - 1 : pageStart);
	}

	private void showPage(int start) {
		pageStart = Math.clamp(start, 0, Math.max(0, maximum - 3));
		rangeLabel = Component.translatable("screen.powers.rank.range", pageStart, Math.min(pageStart + 3, maximum));
		earlier.active = pageStart > 0;
		later.active = pageStart + 3 < maximum;
		for (RankNodeButton button : buttons.values()) {
			int row = button.node.depth() - pageStart;
			button.setVisible(row >= 0 && row < 4);
			button.setY(panelY() + 53 + row * 32);
			button.setHeight(18);
		}
		if (selected.depth() < pageStart || selected.depth() > pageStart + 3) {
			selected = graph.nodes().stream().filter(node -> node.depth() >= pageStart && node.depth() <= pageStart + 3)
					.min(java.util.Comparator.comparingInt(RankNode::depth).thenComparing(RankNode::id)).orElseThrow();
		}
		select(selected);
		if (getFocused() instanceof RankNodeButton button && !button.isVisible()) {
			setFocused(buttons.get(selected.id()));
		}
	}

	private RankNode focusedNode() {
		RankNode focused = graph.node(ClientPowerState.rankFocus());
		if (focused != null) return focused;
		return graph.nodes().stream().sorted(java.util.Comparator.comparingInt(RankNode::depth)
				.thenComparing(RankNode::id)).findFirst().orElseThrow();
	}

	private void select(RankNode node) {
		selected = node;
		String status = node.id().equals(ClientPowerState.rankFocus()) ? "focused"
				: completed.contains(node.id()) ? "unlocked"
				: unlockable.contains(node.id()) ? "available" : "locked";
		selectedTitle = node.title() + " · " + Component.translatable("screen.powers.rank." + status).getString();
		selectedSummary = perkSummary(node);
		if (unlockButton == null) return;
		unlockButton.active = unlockable.contains(node.id());
		focusButton.active = completed.contains(node.id()) && !node.id().equals(ClientPowerState.rankFocus());
	}

	private void act(boolean focus) {
		if (selected == null) return;
		ClientPlayNetworking.send(new RankPackets.RankActionPayload(selected.id(), focus));
		onClose();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		int left = panelX();
		int top = panelY();
		Identifier panel = ClientPowerState.darkness() ? DARK_PANEL : LIGHT_PANEL;
		graphics.blit(GuiPipeline.TEXTURED, panel, left, top, 0, 0,
				PANEL_WIDTH, PANEL_HEIGHT, 512, 256, 512, 256, panel == DARK_PANEL ? 0xFF303C22 : 0xFFFFFFFF);
		if (panel == DARK_PANEL) graphics.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF555555);
		graphics.fill(left + 10, top + 48, left + PANEL_WIDTH - 10, top + 172, 0x70101010);
		drawEdges(graphics, left + 12, top + 62);
	}

	private void drawEdges(GuiGraphicsExtractor graphics, int left, int top) {
		if (layout == null) return;
		for (RankMazeLayout.Edge edge : layout.edges()) {
			RankMazeLayout.NodeBox parent = boxes.get(edge.parent());
			RankMazeLayout.NodeBox child = boxes.get(edge.child());
			if (parent == null || child == null) continue;
			int from = graph.node(edge.parent()).depth() - pageStart;
			int to = graph.node(edge.child()).depth() - pageStart;
			if (from < 0 || to > 3) continue;
			int color = completed.contains(edge.parent()) && completed.contains(edge.child())
					? (ClientPowerState.darkness() ? 0xE8CCCCCC : 0xE8FFF0B0) : 0x80525252;
			drawLine(graphics, left + parent.centerX(), top + from * 32,
					left + child.centerX(), top + to * 32, color);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		PowersMenuChrome.heading(graphics, font, title, width / 2, panelY() + 9, PANEL_WIDTH - 24);
		PowersMenuChrome.heading(graphics, font, rangeLabel, width / 2, panelY() + 32, 148);
		if (selected != null) {
			graphics.fill(panelX() + 7, panelY() + 177, panelX() + PANEL_WIDTH - 7, panelY() + 203, 0xF0101010);
			drawScaledCentered(graphics, selectedTitle,
					width / 2, panelY() + 180, PANEL_WIDTH - 18, 0xFFFFFFFF);
			drawScaledCentered(graphics, selectedSummary, width / 2,
					panelY() + 191, PANEL_WIDTH - 18, 0xFFC7C7C7);
		}
	}

	private void drawScaledCentered(GuiGraphicsExtractor graphics, String text, int centerX,
			int y, int availableWidth, int color) {
		float scale = RankPresentation.readableScale(availableWidth, font.width(text));
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(centerX, y);
		pose.scale(scale, scale);
		graphics.centeredText(font, text, 0, 0, color);
		pose.popMatrix();
	}

	private String perkSummary(RankNode node) {
		return RankPresentation.summary(node);
	}

	private int panelX() {
		return Math.max(8, (width - PANEL_WIDTH) / 2);
	}

	private int panelY() {
		return Math.max(4, (height - PANEL_HEIGHT) / 2);
	}

	/** Stepped advancement connectors. Keep each branch in the gap between adjacent rows. */
	private static void drawLine(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
		int middle = (y1 + y2) / 2;
		graphics.fill(x1, y1 + 9, x1 + 1, middle, color);
		graphics.fill(Math.min(x1, x2), middle, Math.max(x1, x2) + 1, middle + 1, color);
		graphics.fill(x2, middle + 1, x2 + 1, y2 - 9, color);
	}

	/** Rune node button with status conveyed through both border shape and colour. */
	private final class RankNodeButton extends Button {
		private final RankNode node;

		private RankNodeButton(int x, int y, int width, int height, RankNode node) {
			super(x, y, width, height, Component.literal(node.title()), button -> select(node), DEFAULT_NARRATION);
			this.node = node;
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics) {
			boolean earned = completed.contains(node.id());
			boolean available = unlockable.contains(node.id());
			boolean focused = node.id().equals(ClientPowerState.rankFocus());
			int fill = focused ? 0xE0AE7D24 : earned ? 0xD02A6370 : available ? 0xD04D3265 : 0xC4141720;
			int border = focused ? 0xFFFFFFA8 : earned ? 0xFF9EF2FF : available ? 0xFFD7A4FF : 0xFF575B66;
			if (ClientPowerState.darkness()) {
				fill = focused ? 0xF0555555 : earned ? 0xEE333333 : available ? 0xEE141414 : 0xD0080808;
				border = focused ? 0xFFFFFFFF : earned ? 0xFFDCDCDC : available ? 0xFF999999 : 0xFF484848;
			}
			if (node.equals(selected)) border = 0xFFFFD85C;
			if (isHovered() || isFocused()) border = 0xFFFFFFFF;
			graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), fill);
			graphics.outline(getX(), getY(), getWidth(), getHeight(), border);
			drawScaledCentered(graphics, node.title(), getX() + getWidth() / 2,
					getY() + 5, getWidth() - 5,
					earned || available ? 0xFFFFFFFF : 0xFFBBBBBB);
		}
	}
}
