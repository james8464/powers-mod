package com.powers.realm;

import com.powers.PowersMod;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/** Generated bounded piece catalogue for the twelve authored realm structures. */
public final class RealmLandmarkTemplates {
	public static final int MAX_SITE_BLOCKS = 2_048;
	public static final int MAX_PIECE_BLOCKS = 128;
	private static final Map<String, List<Piece>> PIECES = Map.ofEntries(
		Map.entry("light_memory_1", List.of(
				new Piece(PowersMod.id("realm/light/archive/piece_00"), 128, -9, 0, -9),
				new Piece(PowersMod.id("realm/light/archive/piece_01"), 128, -1, 0, -9),
				new Piece(PowersMod.id("realm/light/archive/piece_02"), 128, -7, 0, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_03"), 128, -7, 2, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_04"), 128, -8, 3, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_05"), 128, -7, 5, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_06"), 128, -7, 6, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_07"), 128, -7, 8, -6),
				new Piece(PowersMod.id("realm/light/archive/piece_08"), 128, -7, 10, -5),
				new Piece(PowersMod.id("realm/light/archive/piece_09"), 49, -3, 13, -3))),
		Map.entry("light_memory_2", List.of(
				new Piece(PowersMod.id("realm/light/labyrinth/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_01"), 128, -4, 0, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_02"), 128, 2, 0, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_03"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_04"), 128, -10, 1, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_05"), 128, -10, 2, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_06"), 128, -10, 3, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_07"), 128, -10, 3, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_08"), 128, -10, 5, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_09"), 128, -10, 8, -10),
				new Piece(PowersMod.id("realm/light/labyrinth/piece_10"), 20, -10, 14, -10))),
		Map.entry("light_memory_3", List.of(
				new Piece(PowersMod.id("realm/light/shrine/piece_00"), 128, -8, 0, -8),
				new Piece(PowersMod.id("realm/light/shrine/piece_01"), 128, -5, 0, -8),
				new Piece(PowersMod.id("realm/light/shrine/piece_02"), 128, -6, 1, -6),
				new Piece(PowersMod.id("realm/light/shrine/piece_03"), 128, -6, 7, -6),
				new Piece(PowersMod.id("realm/light/shrine/piece_04"), 128, -6, 10, -6),
				new Piece(PowersMod.id("realm/light/shrine/piece_05"), 128, -6, 13, -6),
				new Piece(PowersMod.id("realm/light/shrine/piece_06"), 56, -6, 16, -6))),
		Map.entry("light_memory_4", List.of(
				new Piece(PowersMod.id("realm/light/settlement/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/light/settlement/piece_01"), 128, -2, 0, -10),
				new Piece(PowersMod.id("realm/light/settlement/piece_02"), 128, -9, 0, -9),
				new Piece(PowersMod.id("realm/light/settlement/piece_03"), 128, -9, 1, -8),
				new Piece(PowersMod.id("realm/light/settlement/piece_04"), 128, -9, 2, -8),
				new Piece(PowersMod.id("realm/light/settlement/piece_05"), 128, -9, 4, -8),
				new Piece(PowersMod.id("realm/light/settlement/piece_06"), 128, -8, 5, -8),
				new Piece(PowersMod.id("realm/light/settlement/piece_07"), 128, -7, 6, -8),
				new Piece(PowersMod.id("realm/light/settlement/piece_08"), 128, -6, 9, -9),
				new Piece(PowersMod.id("realm/light/settlement/piece_09"), 106, -3, 15, -9))),
		Map.entry("light_memory_5", List.of(
				new Piece(PowersMod.id("realm/light/font/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/light/font/piece_01"), 128, -2, 0, -10),
				new Piece(PowersMod.id("realm/light/font/piece_02"), 128, -7, 0, -9),
				new Piece(PowersMod.id("realm/light/font/piece_03"), 128, -7, 1, -7),
				new Piece(PowersMod.id("realm/light/font/piece_04"), 128, -6, 7, -6),
				new Piece(PowersMod.id("realm/light/font/piece_05"), 128, -6, 13, -6),
				new Piece(PowersMod.id("realm/light/font/piece_06"), 128, -7, 19, -7),
				new Piece(PowersMod.id("realm/light/font/piece_07"), 84, -7, 21, -7))),
		Map.entry("light_memory_6", List.of(
				new Piece(PowersMod.id("realm/light/herald_court/piece_00"), 128, -12, 0, -11),
				new Piece(PowersMod.id("realm/light/herald_court/piece_01"), 128, -5, 0, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_02"), 128, 0, 0, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_03"), 128, -12, 0, -10),
				new Piece(PowersMod.id("realm/light/herald_court/piece_04"), 128, -10, 1, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_05"), 128, -12, 1, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_06"), 128, -12, 2, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_07"), 128, -11, 8, -11),
				new Piece(PowersMod.id("realm/light/herald_court/piece_08"), 128, -12, 10, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_09"), 128, -12, 12, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_10"), 128, -12, 14, -12),
				new Piece(PowersMod.id("realm/light/herald_court/piece_11"), 5, -8, 21, -8))),
		Map.entry("dark_memory_1", List.of(
				new Piece(PowersMod.id("realm/dark/archive/piece_00"), 128, -9, 0, -9),
				new Piece(PowersMod.id("realm/dark/archive/piece_01"), 128, -1, 0, -9),
				new Piece(PowersMod.id("realm/dark/archive/piece_02"), 128, -7, 0, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_03"), 128, -7, 2, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_04"), 128, -8, 3, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_05"), 128, -7, 5, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_06"), 128, -7, 6, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_07"), 128, -7, 8, -6),
				new Piece(PowersMod.id("realm/dark/archive/piece_08"), 128, -7, 10, -5),
				new Piece(PowersMod.id("realm/dark/archive/piece_09"), 61, -7, 13, -5))),
		Map.entry("dark_memory_2", List.of(
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_01"), 128, -4, 0, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_02"), 128, 2, 0, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_03"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_04"), 128, -10, 1, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_05"), 128, -10, 2, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_06"), 128, -10, 3, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_07"), 128, -10, 3, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_08"), 128, -10, 5, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_09"), 128, -10, 8, -10),
				new Piece(PowersMod.id("realm/dark/labyrinth/piece_10"), 36, -10, 13, -10))),
		Map.entry("dark_memory_3", List.of(
				new Piece(PowersMod.id("realm/dark/shrine/piece_00"), 128, -8, 0, -8),
				new Piece(PowersMod.id("realm/dark/shrine/piece_01"), 128, -5, 0, -8),
				new Piece(PowersMod.id("realm/dark/shrine/piece_02"), 128, -6, 1, -6),
				new Piece(PowersMod.id("realm/dark/shrine/piece_03"), 128, -6, 7, -6),
				new Piece(PowersMod.id("realm/dark/shrine/piece_04"), 128, -6, 10, -6),
				new Piece(PowersMod.id("realm/dark/shrine/piece_05"), 128, -6, 13, -6),
				new Piece(PowersMod.id("realm/dark/shrine/piece_06"), 76, -6, 16, -6))),
		Map.entry("dark_memory_4", List.of(
				new Piece(PowersMod.id("realm/dark/settlement/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/dark/settlement/piece_01"), 128, -2, 0, -10),
				new Piece(PowersMod.id("realm/dark/settlement/piece_02"), 128, -9, 0, -9),
				new Piece(PowersMod.id("realm/dark/settlement/piece_03"), 128, -9, 1, -8),
				new Piece(PowersMod.id("realm/dark/settlement/piece_04"), 128, -9, 2, -8),
				new Piece(PowersMod.id("realm/dark/settlement/piece_05"), 128, -9, 4, -8),
				new Piece(PowersMod.id("realm/dark/settlement/piece_06"), 128, -8, 5, -8),
				new Piece(PowersMod.id("realm/dark/settlement/piece_07"), 128, -7, 6, -8),
				new Piece(PowersMod.id("realm/dark/settlement/piece_08"), 128, -6, 9, -9),
				new Piece(PowersMod.id("realm/dark/settlement/piece_09"), 103, -3, 15, -9))),
		Map.entry("dark_memory_5", List.of(
				new Piece(PowersMod.id("realm/dark/font/piece_00"), 128, -10, 0, -10),
				new Piece(PowersMod.id("realm/dark/font/piece_01"), 128, -2, 0, -10),
				new Piece(PowersMod.id("realm/dark/font/piece_02"), 128, -7, 0, -9),
				new Piece(PowersMod.id("realm/dark/font/piece_03"), 128, -7, 1, -7),
				new Piece(PowersMod.id("realm/dark/font/piece_04"), 128, -6, 7, -6),
				new Piece(PowersMod.id("realm/dark/font/piece_05"), 128, -6, 13, -6),
				new Piece(PowersMod.id("realm/dark/font/piece_06"), 128, -7, 19, -7),
				new Piece(PowersMod.id("realm/dark/font/piece_07"), 88, -7, 21, -7))),
		Map.entry("dark_memory_6", List.of(
				new Piece(PowersMod.id("realm/dark/herald_court/piece_00"), 128, -12, 0, -11),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_01"), 128, -5, 0, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_02"), 128, 0, 0, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_03"), 128, -12, 0, -10),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_04"), 128, -10, 1, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_05"), 128, -12, 1, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_06"), 128, -12, 2, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_07"), 128, -11, 8, -11),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_08"), 128, -12, 10, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_09"), 128, -12, 12, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_10"), 128, -12, 15, -12),
				new Piece(PowersMod.id("realm/dark/herald_court/piece_11"), 65, -12, 18, -12)))
	);

	private RealmLandmarkTemplates() {
	}

	/** Ordered pieces for one stable MemorySite identifier. */
	public static List<Piece> pieces(String siteId) {
		return PIECES.getOrDefault(siteId, List.of());
	}

	/** One structure-template piece and its placement offset from site centre/floor. */
	public record Piece(Identifier template, int blocks, int offsetX, int offsetY, int offsetZ) {
		public Piece {
			if (template == null || blocks < 1 || blocks > MAX_PIECE_BLOCKS) {
				throw new IllegalArgumentException("Invalid realm template piece");
			}
		}
	}
}
