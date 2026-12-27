package com.powers.item.artifact;

import java.util.Comparator;

/** Fixed-window responsive catalogue geometry. */
public final class ArtifactCatalogueRules {
	/** Menu order is independent of server toggle execution and the player's saved wheel. */
	static final Comparator<ArtifactActionDefinition> STRONGEST_FIRST =
			Comparator.comparingInt(ArtifactCatalogueRules::priority).reversed()
					.thenComparing(Comparator.comparingInt(ArtifactActionDefinition::energyCost).reversed());

	// World-scale effects lead both catalogues. Baseline cost breaks ties, never the player's current discount.
	private static int priority(ArtifactActionDefinition action) {
		return switch (action.abilityId()) {
			case "horizon" -> 6;
			case "celestial_ruin" -> 5;
			case "nightfall_dominion", "host_heaven", "solar_firmament" -> 4;
			case "darkness_infusion", "purification", "second_dawn", "sundering", "time_freeze",
					"stormheart", "silence", "rewind", "chrono_stop", "rewrite" -> 3;
			case "fireball", "lightning_strike", "energy_beam", "starfall", "void_beam",
					"telekinesis", "ice_manipulation", "thunderclap", "forcefield", "vessel_possession",
					"inferno", "sunder", "effigy", "daybreak_wave", "grip", "gaze" -> 2;
			default -> 1;
		};
	}

	/** Retains the released column-major mapping: fill a column before advancing right. */
	public static int columnForSlot(int slot, int rows) {
		return Math.max(0, slot) / Math.max(1, rows);
	}

	public static int rowForSlot(int slot, int rows) {
		return Math.max(0, slot) % Math.max(1, rows);
	}
	private ArtifactCatalogueRules() {
	}

	public static final int ROW_STEP = 19;
	public static final int COLUMN_GAP = 4;
	public static final int LIST_TOP = 30;
	public static final int FOOTER = 52;

	public static Layout layout(int screenWidth, int screenHeight) {
		return layout(screenWidth, screenHeight, Integer.MAX_VALUE);
	}

	public static Layout layout(int screenWidth, int screenHeight, int actionCount) {
		int panelWidth = Math.max(1, Math.min(700, screenWidth - 16));
		int columns = Math.clamp((panelWidth - 16) / 142, 1, 4);
		int listHeight = Math.min(480, screenHeight - 16) - LIST_TOP - FOOTER;
		int rows = Math.max(1, Math.min(Math.ceilDiv(actionCount, columns), listHeight / ROW_STEP));
		int panelHeight = LIST_TOP + rows * ROW_STEP + FOOTER;
		return new Layout((screenWidth - panelWidth) / 2, (screenHeight - panelHeight) / 2,
				panelWidth, panelHeight, columns, rows);
	}

	public record Layout(int panelX, int panelY, int panelWidth, int panelHeight,
			int columns, int rows) {
		public int columnWidth() {
			return (panelWidth - 16 - COLUMN_GAP * (columns - 1)) / columns;
		}

		public int visibleCapacity() {
			return columns * rows;
		}
	}
}
