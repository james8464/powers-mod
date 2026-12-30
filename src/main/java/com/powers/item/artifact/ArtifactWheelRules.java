package com.powers.item.artifact;

/** Pure hit-testing and keyboard rules for the eight-segment quick wheel. */
public final class ArtifactWheelRules {
	public enum ReleaseAction { NONE, SELECT, CAST }
	public static final int NONE = -1;
	public static final int CENTER = -2;
	public static final int SLOT_COUNT = 8;
	public static final int INNER_RADIUS = 32;
	public static final int OUTER_RADIUS = 82;

	private ArtifactWheelRules() {
	}

	public static int targetAt(int centerX, int centerY, double mouseX, double mouseY) {
		return targetAt(centerX, centerY, mouseX, mouseY, OUTER_RADIUS);
	}

	public static int targetAt(int centerX, int centerY, double mouseX, double mouseY,
			int outerRadius) {
		double dx = mouseX - centerX;
		double dy = mouseY - centerY;
		double distanceSquared = dx * dx + dy * dy;
		if (distanceSquared <= INNER_RADIUS * INNER_RADIUS) return CENTER;
		int boundedOuter = Math.max(INNER_RADIUS + 1, outerRadius);
		if (distanceSquared > boundedOuter * boundedOuter) return NONE;
		double clockwiseFromNorth = Math.atan2(dx, -dy);
		if (clockwiseFromNorth < 0.0) clockwiseFromNorth += Math.PI * 2.0;
		return (int) Math.floor((clockwiseFromNorth + Math.PI / SLOT_COUNT)
				/ (Math.PI * 2.0 / SLOT_COUNT)) % SLOT_COUNT;
	}

	/** Match the actual ellipse and glyph extents, including on high GUI scale. */
	public static int wheelTarget(int width, int height, double mouseX, double mouseY, int slots) {
		if (slots <= 0 || slots > SLOT_COUNT || !Double.isFinite(mouseX) || !Double.isFinite(mouseY)) return NONE;
		double dx = mouseX - width / 2;
		double dy = mouseY - height / 2;
		if (Math.abs(dx) <= 31 && Math.abs(dy) <= 11) return CENTER;
		var layout = layout(width, height);
		double nx = dx / layout.glyphRadius();
		double ny = dy / layout.verticalGlyphRadius();
		double distance = Math.hypot(nx, ny);
		if (distance < 0.38) return CENTER;
		if (distance > 1 + 20.0 / layout.verticalGlyphRadius()) return NONE;
		double angle = Math.atan2(nx, -ny);
		return Math.floorMod((int) Math.round(angle * slots / (2 * Math.PI)), slots);
	}

	/** Fits the information-rich wheel inside both standard and compact GUI canvases. */
	public static Layout layout(int width, int height) {
		int outer = Math.clamp(Math.min(width, height) / 2 - 25, 72, 120);
		int glyph = Math.max(45, outer - 6);
		int verticalGlyph = Math.max(42, outer - 38);
		int nameWidth = outer >= 110 ? 86 : 62;
		boolean showSegmentNames = width >= 520 && height >= 300
				&& 2.0 * glyph * Math.sin(Math.PI / SLOT_COUNT) > nameWidth;
		return new Layout(outer, glyph, verticalGlyph, nameWidth, showSegmentNames);
	}

	public static double adjacentGlyphDistance(Layout layout) {
		return 2.0 * layout.glyphRadius() * Math.sin(Math.PI / SLOT_COUNT);
	}

	/** Spread a crystal catalogue across the fewest wheels, keeping page sizes within one slot. */
	public record Pages(int entries) {
		public int count() { return Math.max(1, Math.ceilDiv(entries, SLOT_COUNT)); }
		public int start(int page) { return Math.ceilDiv(page * entries, count()); }
		public int slots(int page) { return start(page + 1) - start(page); }
		public int containing(int index) { return entries == 0 ? 0 : index * count() / entries; }
	}

	/** SDL keyboard scancodes for digits one through eight and their keypad equivalents. */
	public static int numberSlot(int key) {
		if (key >= 30 && key <= 37) return key - 30;
		if (key >= 89 && key <= 96) return key - 89;
		return NONE;
	}

	public static boolean isShift(int key) {
		return key == 225 || key == 229;
	}

	public static int releasedSelection(int key, int hoveredTarget) {
		return isShift(key) && hoveredTarget >= 0 && hoveredTarget < SLOT_COUNT
				? hoveredTarget : NONE;
	}

	public static ReleaseAction releaseAction(boolean releaseToCast, int key,
			int hoveredTarget) {
		if (releasedSelection(key, hoveredTarget) == NONE) return ReleaseAction.NONE;
		return releaseToCast ? ReleaseAction.CAST : ReleaseAction.SELECT;
	}

	/** Normalizes live server state into the compact indicators drawn on one segment. */
	public static SegmentStatus segmentStatus(int cost, int energy, int cooldownTicks, int cooldownMaximumTicks,
			boolean active, boolean locked, int variant) {
		int safeCost = Math.max(0, cost);
		int pips = cooldownTicks <= 0 || cooldownMaximumTicks <= 0 ? 0
				: (int) Math.clamp(((long) cooldownTicks * SLOT_COUNT
						+ cooldownMaximumTicks - 1L) / cooldownMaximumTicks, 1L, (long) SLOT_COUNT);
		return new SegmentStatus(safeCost, Math.max(0, energy) >= safeCost,
				pips, active, locked, variant);
	}

	/** Advances an authenticated cooldown snapshot without letting client time underflow it. */
	public static int remainingCooldown(int initialTicks, int elapsedTicks) {
		return Math.max(0, Math.max(0, initialTicks) - Math.max(0, elapsedTicks));
	}

	/** Chooses a recognisable whole-word label for space-constrained combat wheels. */
	public static String compactLabel(String label, int maximumCharacters) {
		if (label == null || label.isBlank()) return "?";
		int limit = Math.max(1, maximumCharacters);
		String trimmed = label.trim();
		if (trimmed.length() <= limit) return trimmed;
		String best = "";
		for (String word : trimmed.split("\\s+")) {
			if (word.equalsIgnoreCase("the") || word.equalsIgnoreCase("of")) continue;
			if (word.length() <= limit && word.length() > best.length()) best = word;
		}
		if (!best.isEmpty()) return best;
		return limit == 1 ? "…" : trimmed.substring(0, limit - 1) + "…";
	}

	/** All status information needed for a quick combat decision without opening the library. */
	public record SegmentStatus(int cost, boolean energySufficient, int cooldownPips, boolean active,
			boolean locked, int variant) {
	}

	public record Layout(int outerRadius, int glyphRadius, int verticalGlyphRadius, int nameWidth,
			boolean showSegmentNames) {
	}
}
